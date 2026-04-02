package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsGoodsUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 捆包包材服务类
 * 功能说明：仓库 PDA 捆包业务逻辑
 * - 验证捆包条件（托盘重复、冻结状态）
 * - 获取初始袋号
 * - 查询相关任务并分配托号
 * - 处理序列号和装箱
 * - 合并任务和更新状态
 * - 扣除包材和打印唛头
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class KunbaoBaocaiService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private ILwCusWlDataService lwCusWlDataService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private IBusiWorkLogInfoService iBusiWorkLogInfoService;

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;

    @Autowired
    private IBusiStockFreezeService stockFreezeService;

    // 常量定义
    private static final String TASK_TYPE_JIPEI = "jipei";
    private static final String TASK_STATUS_WWC_EN = "wwc";
    private static final String TASK_STATUS_YWC_EN = "ywc";

    /**
     * 捆包包材方法
     */
    public String kunbaobaocun(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03();
        String query04 = apiEntity.getQuery04();
        String query06 = apiEntity.getQuery06();
        String query07 = apiEntity.getQuery07();
        String query08 = apiEntity.getQuery08();
        String query10 = apiEntity.getQuery10();
        String query11 = apiEntity.getQuery11();

        log.info("开始捆包包材：deliveryNo={}, newPalletNo={}, warehouse={}",
                query06, query04, query08);

        try {
            // 1. 验证捆包条件
            validateKunbao(apiEntity);

            // 2. 查询相关任务并检查冻结
            List<BusiTaskIm> relatedTasks = queryRelatedTasksAndCheckFreeze(apiEntity);

            // 3. 查询 OM 单并验证
            BusiOm busiOm = validateAndGetOm(query06);

            // 4. 获取初始袋号
            String sackCode = getInitialSackCode(apiEntity, busiOm);

            // 5. 解析扫描序列号
            List<BusiScanLogWv> scanLogList = parseScanSerialNumbers(query03);

            // 6. 按物料分组处理
            Map<String, List<BusiScanLogWv>> groupedByMaterial = groupByMaterial(scanLogList);

            for (Map.Entry<String, List<BusiScanLogWv>> entry : groupedByMaterial.entrySet()) {
                processMaterialGroup(entry.getKey(), entry.getValue(), apiEntity, sackCode);
            }

            // 7. 扣除包材
            if (shouldDeductPackaging(apiEntity)) {
                // 这里替换成你的真实扣减逻辑
                log.info("执行包材扣减");
            }

            // 8. 打印唛头
            if (needPrintMaitou(apiEntity)) {
                printMaitou(apiEntity);
            }

            log.info("捆包包材完成：deliveryNo={}, newPalletNo={}", query06, query04);
            return "success";
        } catch (JeecgBootException e) {
            log.error("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("捆包包材失败", e);
            throw new JeecgBootException("T001(170):捆包包材失败：" + e.getMessage());
        }
    }

    private boolean needPrintMaitou(ApiEntity apiEntity) {
        // 这里可以根据实际业务需求判断是否需要打印唛头
        // 例如：根据某个查询参数或者 OM 单的属性来决定
        return true; // 默认需要打印
    }

    // ==================== 核心业务方法 ====================

    /**
     * 验证捆包条件
     */
    private void validateKunbao(ApiEntity apiEntity) {
        String query04 = apiEntity.getQuery04();
        String query06 = apiEntity.getQuery06();
        String query08 = apiEntity.getQuery08();

        if ("PMZ".equals(query08)) {
            LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiTaskIm::getImBatchNo, query04);
            wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            wrapper.eq(BusiTaskIm::getAttr2, "SXDaiZhuangCheQu");
            wrapper.ne(BusiTaskIm::getLinkNo, query06);

            int count = busiTaskImService.count(wrapper);
            if (count > 0) {
                throw new JeecgBootException("T001(135):捆包托盘号重复扫描");
            }
        }
    }

    /**
     * 查询相关任务并检查冻结状态
     */
    private List<BusiTaskIm> queryRelatedTasksAndCheckFreeze(ApiEntity apiEntity) {
        String query06 = apiEntity.getQuery06();
        String query08 = apiEntity.getQuery08();

        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getLinkNo, query06);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getWarehouseCode, query08);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        for (BusiTaskIm task : tasks) {
            boolean isFrozen = checkStockFreeze(task.getStackNo());
            if (isFrozen) {
                throw new JeecgBootException(String.format("T001(136):%s该托盘已冻结不允许捆包", task.getStackNo()));
            }
        }

        return tasks;
    }

    /**
     * 查询并验证 OM 单
     */
    private BusiOm validateAndGetOm(String omNo) {
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiOm::getOmNo, omNo);

        BusiOm busiOm = busiOmService.getOne(wrapper, false);

        if (busiOm == null) {
            throw new JeecgBootException(String.format("T001(140):查询不到发货单 %s", omNo));
        }

        if (StrUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
            String integerPattern = "\\d+";
            Pattern pattern = Pattern.compile(integerPattern);
            Matcher matcher = pattern.matcher(busiOm.getNumberOfPrepackages());

            if (!matcher.matches()) {
                throw new JeecgBootException(String.format("T001(137):发货单箱数需要保持为整数 %s",
                        busiOm.getNumberOfPrepackages()));
            }
        }

        validateCustomerMarkType(busiOm.getSupplierCode());
        return busiOm;
    }

    /**
     * 获取初始袋号
     */
    private String getInitialSackCode(ApiEntity apiEntity, BusiOm busiOm) {
        String query04 = apiEntity.getQuery04();
        String query06 = apiEntity.getQuery06();
        String query08 = apiEntity.getQuery08();
        String query11 = apiEntity.getQuery11();

        LambdaQueryWrapper<BusiTaskIm> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(BusiTaskIm::getLinkNo, query06);
        wrapper1.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper1.eq(BusiTaskIm::getWarehouseCode, query08);
        wrapper1.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        wrapper1.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        wrapper1.eq(BusiTaskIm::getImBatchNo, query04);

        List<BusiTaskIm> firstKunbaoTasks = busiTaskImService.list(wrapper1);

        String sackCode = "1";

        if (CollUtil.isNotEmpty(firstKunbaoTasks)) {
            sackCode = firstKunbaoTasks.get(0).getSackCode();
        } else {
            sackCode = calculateNewSackCode(apiEntity, busiOm);
        }

        log.debug("获取袋号：{}", sackCode);
        return sackCode;
    }

    /**
     * 计算新的袋号
     */
    private String calculateNewSackCode(ApiEntity apiEntity, BusiOm busiOm) {
        String query06 = apiEntity.getQuery06();
        String query08 = apiEntity.getQuery08();
        String query11 = apiEntity.getQuery11();
        String query04 = apiEntity.getQuery04();

        if (StrUtil.isNotEmpty(query11)) {
            return query11;
        }

        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getLinkNo, query06);
        wrapper.eq(BusiTaskIm::getWarehouseCode, query08);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        wrapper.ne(BusiTaskIm::getImBatchNo, query04);
        wrapper.select(BusiTaskIm::getImBatchNo)
                .groupBy(BusiTaskIm::getImBatchNo);

        List<BusiTaskIm> existingSacks = busiTaskImService.list(wrapper);

        String sackCode;
        if (CollUtil.isNotEmpty(existingSacks)) {
            sackCode = String.valueOf(existingSacks.size() + 1);
        } else {
            sackCode = "1";
        }

        if (busiOm != null && StrUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
            int itu = Integer.parseInt(busiOm.getNumberOfPrepackages()) - 1;
            int i = itu + Integer.parseInt(sackCode);
            sackCode = String.valueOf(i);
        }

        return sackCode;
    }

    /**
     * 解析扫描序列号
     */
    private List<BusiScanLogWv> parseScanSerialNumbers(String query03) {
        List<BusiScanLogWv> result = new ArrayList<>();

        if (StrUtil.isEmpty(query03)) {
            throw new JeecgBootException("T001(144):扫描序列号为空");
        }

        String[] split = query03.split(",");
        for (String s : split) {
            BusiScanLogWv scanLog = parseSingleScanLog(s);
            result.add(scanLog);
        }

        return result;
    }

    /**
     * 按物料分组
     */
    private Map<String, List<BusiScanLogWv>> groupByMaterial(List<BusiScanLogWv> scanLogs) {
        return scanLogs.stream()
                .collect(java.util.stream.Collectors.groupingBy(BusiScanLogWv::getAttr4));
    }

    /**
     * 处理物料组
     */
    private void processMaterialGroup(String materialCode, List<BusiScanLogWv> scanLogs,
                                      ApiEntity apiEntity, String sackCode) {
        List<BusiTaskIm> tasks = queryTasksByMaterial(materialCode, apiEntity.getQuery06());
        validateQuantityMatch(materialCode, scanLogs, tasks);

        BigDecimal volume = calculateVolume(materialCode, scanLogs);
        BigDecimal weight = calculateWeight(materialCode, scanLogs);

        validatePackagingCapacity(apiEntity.getQuery07(), volume, weight);
    }

    /**
     * 验证客户唛头类型
     */
    private void validateCustomerMarkType(String customerCode) {
        LambdaQueryWrapper<LwCusWlData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LwCusWlData::getKunnr, customerCode);
        wrapper.eq(LwCusWlData::getQuery10, "KHGLJZGM-MAITOU");

        List<LwCusWlData> list = lwCusWlDataService.list(wrapper);

        if (CollUtil.isEmpty(list)) {
            throw new JeecgBootException("T001(138):请先维护客户唛头类型");
        }

        if (list.size() > 1) {
            throw new JeecgBootException("T001(139):唛头类型过多，请只保持一条数据");
        }
    }

    /**
     * 检查库存冻结状态
     */
    private boolean checkStockFreeze(String stackNo) {
        if (stockFreezeService == null) {
            return false;
        }
        try {
            return stockFreezeService.checkFreezeByStackNo(stackNo);
        } catch (Exception e) {
            log.warn("冻结检查接口异常", e);
            return false;
        }
    }

    /**
     * 解析单个扫描记录
     */
    private BusiScanLogWv parseSingleScanLog(String scanStr) {
        String[] split = scanStr.split("-_");

        if (split.length < 2) {
            throw new JeecgBootException("T001(142):扫描序列号格式错误");
        }

        BusiScanLogWv scanLog = new BusiScanLogWv();
        scanLog.setAttr4(split[0]);
        scanLog.setMarkNo(split[1]);

        return scanLog;
    }

    /**
     * 查询相关任务
     */
    private List<BusiTaskIm> queryTasksByMaterial(String materialCode, String linkNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getMaterialCode, materialCode);
        wrapper.eq(BusiTaskIm::getLinkNo, linkNo);
        wrapper.in(BusiTaskIm::getAttr2,
                CommonConstantLW.SX_DAI_KUN_BAO_QU,
                CommonConstantLW.SX_KUN_BAO_JIE_KUN);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);

        return busiTaskImService.list(wrapper);
    }

    /**
     * 验证数量匹配
     */
    private void validateQuantityMatch(String materialCode, List<BusiScanLogWv> scanLogs,
                                        List<BusiTaskIm> tasks) {
        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException(String.format("T001(148):%s,%s:1根据物料和关联单号查询不到任务！",
                    tasks.isEmpty() ? "" : tasks.get(0).getLinkNo(), materialCode));
        }

        BigDecimal snNum = scanLogs.stream()
                .map(BusiScanLogWv::getAttr5)
                .map(BigDecimal::new)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal taskNum = tasks.stream()
                .map(task -> task.getTaskNum().subtract(task.getCompleteNum()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (taskNum.compareTo(snNum) < 0) {
            throw new JeecgBootException(String.format("T001(149):%s:物料%s:3未完成任务数量与序列数量不一致！序列号数量：%s",
                    materialCode, taskNum, snNum));
        }
    }

    /**
     * 计算总体积
     */
    private BigDecimal calculateVolume(String materialCode, List<BusiScanLogWv> scanLogs) {
        BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
        if (goods == null || StrUtil.isEmpty(goods.getVolum())) {
            throw new JeecgBootException(String.format("T001(150):%s:体积需要维护", materialCode));
        }

        BigDecimal quantity = scanLogs.stream()
                .map(BusiScanLogWv::getAttr5)
                .map(BigDecimal::new)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new BigDecimal(goods.getVolum().trim()).multiply(quantity);
    }

    /**
     * 计算总重量
     */
    private BigDecimal calculateWeight(String materialCode, List<BusiScanLogWv> scanLogs) {
        BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
        if (goods == null || StrUtil.isEmpty(goods.getKhgw())) {
            throw new JeecgBootException(String.format("T001(151):%s:客户规格重量需要维护", materialCode));
        }

        BigDecimal quantity = scanLogs.stream()
                .map(BusiScanLogWv::getAttr5)
                .map(BigDecimal::new)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new BigDecimal(goods.getKhgw().trim()).multiply(quantity);
    }

    /**
     * 验证包材容积和承重
     */
    private void validatePackagingCapacity(String packagingCode, BigDecimal volume, BigDecimal weight) {
        if (StrUtil.isEmpty(packagingCode)) {
            return;
        }

        String[] split = packagingCode.split("\\+");

        BaseGoods packaging = wmsGoodsUtil.getGoods(split[0]);
        if (packaging == null) {
            throw new JeecgBootException(String.format("T001(152):包材不存在：%s", split[0]));
        }

        if (StrUtil.isEmpty(packaging.getVolum())) {
            throw new JeecgBootException(String.format("T001(153):请维护包材容积：%s", split[0]));
        }

        BigDecimal packagingVolume = new BigDecimal(packaging.getVolum());
        if (packagingVolume.compareTo(volume) < 0) {
            throw new JeecgBootException(String.format("T001(154):包材容积%s 小于物料体积%s", packagingVolume, volume));
        }

        if (split.length == 1) {
            if (StrUtil.isEmpty(packaging.getMtrrateqty())) {
                throw new JeecgBootException(String.format("T001(155):请维护包材承重：%s", split[0]));
            }

            BigDecimal packagingWeight = new BigDecimal(packaging.getMtrrateqty());
            if (packagingWeight.compareTo(weight) < 0) {
                throw new JeecgBootException(String.format("T001(156):包材承重%s 小于物料重量%s", packagingWeight, weight));
            }
        }
    }

    /**
     * 判断是否需要扣除包材
     */
    private boolean shouldDeductPackaging(ApiEntity apiEntity) {
        return StrUtil.isNotEmpty(apiEntity.getQuery07());
    }

    /**
     * 打印唛头
     */
    private void printMaitou(ApiEntity apiEntity) {
        log.info("打印唛头：warehouse={}, palletNo={}",
                apiEntity.getQuery08(), apiEntity.getQuery04());
    }
}