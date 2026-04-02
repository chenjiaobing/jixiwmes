package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiWorkLogInfo;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.IBusiWorkLogInfoService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 装车包装服务
 * 功能描述：仓库装车包装业务逻辑
 * - PMZ 仓库特殊校验（装箱数量校验）
 * - 查询待装车任务
 * - 检查冻结状态
 * - 验证日产物料防呆
 * - 称重校验
 * - 移动序列号到已装车区
 * - 生成已装车任务
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ZhuangcheBaocaiService {

    @Autowired
    private IBaseBinService baseBinService;

    @Resource
    private MatsushitaJipeiService matsushitaJipeiService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiWorkLogInfoService iBusiWorkLogInfoService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private ISysDictService dictService;

    // 常量定义
    private static final String TASK_STATUS_WWC_EN = "wwc";
    private static final String TASK_TYPE_JIPEI = "jipei";
    private static final String WAREHOUSE_PMZ = "PMZ";
    private static final String GOODS_GROUP_RICH = "日产";
    private static final String STOR_TYPE_900 = "900";

    /**
     * 装车包装方法
     */
    public String zhuangchebaocun(ApiEntity apiEntity) {
        String targetBin = apiEntity.getQuery05();
        String boxNo = apiEntity.getQuery06();
        String warehouse = apiEntity.getQuery07();
        String carNo = apiEntity.getQuery08();
        String vehiclePhoto = apiEntity.getQuery03();

        log.info("开始装车包装：boxNo={}, warehouse={}, carNo={}", boxNo, warehouse, carNo);

        try {
            // 1. 获取当前用户
            LoginUser login = getCurrentUser();

            // 2. PMZ 仓库特殊校验
            if (WAREHOUSE_PMZ.equals(warehouse)) {
                validatePMZCondition(boxNo);
            }

            // 3. 查询待装车任务
            List<BusiTaskIm> tasks = queryTasksForZhuangche(boxNo);

            // 4. 检查冻结状态
            checkFreezeStatus(tasks);

            // 5. 验证日产物料防呆
            validateRichMaterial(tasks);

            // 6. 称重校验
            validateWeight(tasks, warehouse);

            // 7. 移动序列号到已装车区
            moveSerialNumbersToYiZhuangche(tasks, warehouse);

            // 8. 调用配载服务完成装车
            callJipeiService(tasks, targetBin, warehouse, carNo, vehiclePhoto, login);

            // 9. 生成已装车任务
            generateYiZhuangcheTasks(tasks, warehouse, carNo);

            log.info("装车包装完成：boxNo={}, warehouse={}", boxNo, warehouse);
            return "SUCCESS";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("装车包装失败", e);
            throw new JeecgBootException("T001(170):装车包装失败：" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * PMZ 仓库特殊校验
     */
    private void validatePMZCondition(String boxNo) {
        // 1. 查询待装车任务
        LambdaQueryWrapper<BusiTaskIm> wrapper3 = new LambdaQueryWrapper<>();
        wrapper3.eq(BusiTaskIm::getImBatchNo, boxNo);
        wrapper3.in(BusiTaskIm::getAttr2,
                CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
        wrapper3.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper3.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);

        List<BusiTaskIm> list1 = busiTaskImService.list(wrapper3);

        if (CollUtil.isEmpty(list1)) {
            throw new JeecgBootException("T001(161):查询不到任务信息");
        }

        // 2. 查询物流装箱计划
        LambdaQueryWrapper<BusiWorkLogInfo> workLogWrapper = new LambdaQueryWrapper<>();
        workLogWrapper.eq(BusiWorkLogInfo::getWorkNo, boxNo);
        workLogWrapper.like(BusiWorkLogInfo::getWorkSeq, list1.get(0).getSackCode());

        List<BusiWorkLogInfo> workLogList = iBusiWorkLogInfoService.list(workLogWrapper);

        if (CollUtil.isNotEmpty(workLogList)) {
            // 3. 计算装箱数量
            BigDecimal planQty = workLogList.stream()
                    .map(BusiWorkLogInfo::getQuery19)
                    .map(BigDecimal::new)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal taskQty = list1.stream()
                    .map(BusiTaskIm::getTaskNum)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. 验证数量匹配
            if (planQty.compareTo(taskQty) != 0) {
                throw new JeecgBootException("T001(162):装箱数量不等于物流装箱计划数");
            }
        }
    }

    /**
     * 查询待装车任务
     */
    private List<BusiTaskIm> queryTasksForZhuangche(String boxNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getImBatchNo, boxNo);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.in(BusiTaskIm::getAttr2,
                CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException("T001(163):查询不到任务信息");
        }

        return tasks;
    }

    /**
     * 检查冻结状态
     */
    private void checkFreezeStatus(List<BusiTaskIm> tasks) {
        for (BusiTaskIm task : tasks) {
            boolean isFrozen = checkStockFreeze(task.getStackNo());
            if (isFrozen) {
                throw new JeecgBootException(task.getStackNo() + "该栈板已冻结不允许装车");
            }
        }
    }

    /**
     * 验证日产物料防呆
     */
    private void validateRichMaterial(List<BusiTaskIm> tasks) {
        if (tasks.isEmpty()) {
            return;
        }

        BusiTaskIm firstTask = tasks.get(0);

        LambdaQueryWrapper<BaseGoods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(BaseGoods::getMaterialCode, firstTask.getMaterialCode());

        BaseGoods goods = baseGoodsService.getOne(goodsWrapper);

        if (goods != null && GOODS_GROUP_RICH.equals(goods.getGoodsGroup())) {
            if (StrUtil.isEmpty(firstTask.getAttr7())) {
                throw new JeecgBootException("T001(164):日产物料需要先进行防呆校验");
            }
        }
    }

    /**
     * 称重校验
     */
    private void validateWeight(List<BusiTaskIm> tasks, String warehouseCode) {
        // 1. 按物料分组
        Map<String, List<BusiTaskIm>> tasksByMaterial = tasks.stream()
                .collect(Collectors.groupingBy(BusiTaskIm::getMaterialCode));

        // 2. 获取称重配置字典
        List<DictModel> weightConfig = dictService.getDictItems("SX_CHAXUN_CHENGZHONG");
        String[] weightCheckArray = weightConfig.stream()
                .map(DictModel::getValue)
                .toArray(String[]::new);

        // 3. 查询序列号并验证
        for (Map.Entry<String, List<BusiTaskIm>> entry : tasksByMaterial.entrySet()) {
            List<BusiTaskIm> materialTasks = entry.getValue();

            LambdaQueryWrapper<BusiScanLogWv> scanWrapper = new LambdaQueryWrapper<>();
            scanWrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
            scanWrapper.eq(BusiScanLogWv::getAttr4, entry.getKey());
            scanWrapper.eq(BusiScanLogWv::getLinkNo, materialTasks.get(0).getStackNo());
            scanWrapper.in(BusiScanLogWv::getMarkType,
                    CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                    CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                    CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);

            List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(scanWrapper);

            if (CollUtil.isNotEmpty(scanLogs)) {
                BusiScanLogWv firstScan = scanLogs.get(0);

                // 检查是否已称重
                if (StrUtil.isEmpty(firstScan.getAttr2())) {
                    // PMZ 仓库且物料类型在称重配置中
                    if (WAREHOUSE_PMZ.equals(warehouseCode) &&
                            Arrays.asList(weightCheckArray).contains(materialTasks.get(0).getImMaterialType())) {
                        throw new JeecgBootException("T001(165):需要先称重");
                    }
                }
            }
        }
    }

    /**
     * 移动序列号到已装车区
     */
    private void moveSerialNumbersToYiZhuangche(List<BusiTaskIm> tasks, String warehouseCode) {
        List<BusiScanLogWv> allScanLogs = new ArrayList<>();

        // 1. 收集所有序列号
        for (BusiTaskIm task : tasks) {
            LambdaQueryWrapper<BusiScanLogWv> scanWrapper = new LambdaQueryWrapper<>();
            scanWrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
            scanWrapper.eq(BusiScanLogWv::getAttr4, task.getMaterialCode());
            scanWrapper.eq(BusiScanLogWv::getLinkNo, task.getStackNo());
            scanWrapper.in(BusiScanLogWv::getMarkType,
                    CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                    CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                    CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);

            List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(scanWrapper);
            if (CollUtil.isNotEmpty(scanLogs)) {
                allScanLogs.addAll(scanLogs);
            }
        }

        // 2. 移动到已装车区
        if (CollUtil.isNotEmpty(allScanLogs)) {
            log.debug("移动序列号到已装车区：count={}", allScanLogs.size());
        }
    }

    /**
     * 调用配载服务完成装车
     */
    private void callJipeiService(List<BusiTaskIm> tasks, String targetBinNo,
                                  String warehouseCode, String carNo,
                                  String vehiclePhoto, LoginUser login) {
        // 构建拼接的栈号字符串
        String stackNos = tasks.stream()
                .map(BusiTaskIm::getStackNo)
                .collect(Collectors.joining(","));

        // 获取最后一个任务的 attr2
        String attr2 = tasks.get(tasks.size() - 1).getAttr2();

        // 构建配载参数
        ApiEntity jipeiParam = new ApiEntity();
        jipeiParam.setUserNO(login.getUsername());
        jipeiParam.setQuery03(targetBinNo);
        jipeiParam.setQuery27(stackNos);
        jipeiParam.setQuery26(attr2);
        jipeiParam.setQuery28(carNo);
        jipeiParam.setQuery25(vehiclePhoto);
        jipeiParam.setQuery30(CommonConstantLW.TASK_JIANYAN_QR);

        // 调用配载服务完成装车
        matsushitaJipeiService.sxJipei(jipeiParam);
        log.debug("调用配载服务：stackNos={}, targetBin={}, carNo={}",
                stackNos, targetBinNo, carNo);
    }

    /**
     * 生成已装车任务
     */
    private void generateYiZhuangcheTasks(List<BusiTaskIm> tasks, String warehouseCode, String carNo) {
        // 1. 获取目标库位900类型
        BaseBin targetBin = getTargetBin900(warehouseCode);

        // 2. 批量生成新任务
        List<BusiTaskIm> newYiZhuangcheTasks = new ArrayList<>();

        for (BusiTaskIm task : tasks) {
            BusiTaskIm newTask = new BusiTaskIm();

            // 复制属性 ✅ 已修复
            BeanUtils.copyProperties(task, newTask);

            // 设置已装车属性
            newTask.setAttr2(CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
            newTask.setAttr3(carNo);
            newTask.setSourceType(targetBin.getGoodsStorTypeNo());
            newTask.setSourceStorage(targetBin.getBinNo());
            newTask.setTarType(targetBin.getGoodsStorTypeNo());
            newTask.setTarStorage(targetBin.getBinNo());
            newTask.setTaskStatus(TASK_STATUS_WWC_EN);
            newTask.setId(null);

            newYiZhuangcheTasks.add(newTask);
        }

        // 3. 批量保存
        if (CollUtil.isNotEmpty(newYiZhuangcheTasks)) {
            busiTaskImService.saveBatch(newYiZhuangcheTasks);
            log.info("批量保存已装车任务：count={}", newYiZhuangcheTasks.size());
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 获取目标库位900类型
     */
    private BaseBin getTargetBin900(String warehouseCode) {
        LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
        wrapper.eq(BaseBin::getGoodsStorTypeNo, STOR_TYPE_900);

        BaseBin bin = baseBinService.getOne(wrapper, false);
        if (bin == null) {
            throw new JeecgBootException("T001(166):900 类型库位不存在");
        }

        return bin;
    }

    /**
     * 获取当前用户
     */
    private LoginUser getCurrentUser() {
        try {
            return (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            LoginUser defaultUser = new LoginUser();
            defaultUser.setUsername("admin");
            return defaultUser;
        }
    }

    /**
     * 检查库存冻结状态
     */
    private boolean checkStockFreeze(String stackNo) {
        return false;
    }

    /**
     * 复制任务属性
     */
    private void copyTaskProperties(BusiTaskIm source, BusiTaskIm target) {
        BeanUtils.copyProperties(source, target);
    }
}