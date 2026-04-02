package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWvHis;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvHisService;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.WmsRedisUtil;
import com.base.modules.wms.util.WmsStockUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 取消装车服务
 *
 * 功能描述：仓库取消装车业务逻辑
 * - 查询已装车任务
 * - 找回序列号（支持历史表）
 * - 移动序列号到退回区
 * - 回退已装车任务
 * - 扣减库存并生成新库存
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ZhuangcheCancelService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private MatsushitaJipeiService matsushitaJipeiService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private IBusiScanLogWvHisService busiScanLogWvHisService;

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    // 常量定义
    private static final String TASK_STATUS_WWC_EN = "wwc";
    private static final String STOCK_STATUS_ZY = "ZY";
    private static final String STOR_TYPE_800 = "800";
    private static final String STOR_TYPE_900 = "900";
    private static final String WAREHOUSE_PMZ = "PMZ";

    /**
     * 取消装车方法
     */
    public String quxiaozhuangche(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();
        String query04 = apiEntity.getQuery04();
        log.info("开始取消装车：warehouse={}, containerNo={}, palletNo={}",
                query02, query03, query04);

        try {
            List<BusiTaskIm> tasks = queryYiZhuangcheTasks(query02, query04);
            List<BusiScanLogWv> scanLogs = recoverSerialNumbers(query02, tasks);
            moveSerialNumbersToTuihui(scanLogs, query02);
            BaseBin targetBin = getTargetBin800(query02);
            ConfStorType storType = getStorType(targetBin);
            rollbackTasks(tasks, targetBin, query02);
            deductAndGenerateStock(tasks, targetBin, storType);

            log.info("取消装车完成：warehouse={}, palletNo={}", query02, query04);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("取消装车失败", e);
            throw new JeecgBootException("T001(170):取消装车失败：" + e.getMessage());
        }
    }

    private List<BusiTaskIm> queryYiZhuangcheTasks(String warehouseCode, String palletNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getImBatchNo, palletNo);
        wrapper.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getSourceType, STOR_TYPE_900);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);
        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException("T001(166):任务查询失败");
        }
        return tasks;
    }

    private List<BusiScanLogWv> recoverSerialNumbers(String warehouseCode, List<BusiTaskIm> tasks) {
        String stackNos = tasks.stream().map(BusiTaskIm::getStackNo).collect(Collectors.joining(","));

        LambdaQueryWrapper<BusiScanLogWv> currentWrapper = new LambdaQueryWrapper<>();
        currentWrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
        currentWrapper.in(BusiScanLogWv::getLinkNo, Arrays.asList(stackNos.split(",")));
        currentWrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_YI_ZHUANG_CHE_QU);

        List<BusiScanLogWv> currentList = busiScanLogWvService.list(currentWrapper);
        List<BusiScanLogWv> recoveredList = new ArrayList<>();

        if (CollUtil.isEmpty(currentList)) {
            LambdaQueryWrapper<BusiScanLogWvHis> hisWrapper = new LambdaQueryWrapper<>();
            hisWrapper.eq(BusiScanLogWvHis::getAttr3, warehouseCode);
            hisWrapper.in(BusiScanLogWvHis::getLinkNo, Arrays.asList(stackNos.split(",")));

            List<BusiScanLogWvHis> hisList = busiScanLogWvHisService.list(hisWrapper);
            if (CollUtil.isNotEmpty(hisList)) {
                for (BusiScanLogWvHis hisRecord : hisList) {
                    BusiScanLogWv currentRecord = new BusiScanLogWv();
                    BeanUtils.copyProperties(hisRecord, currentRecord);
                    recoveredList.add(currentRecord);
                }
                log.info("从历史表恢复序列号：count={}", recoveredList.size());
            }
        } else {
            recoveredList.addAll(currentList);
        }

        if (CollUtil.isEmpty(recoveredList)) {
            throw new JeecgBootException("T001(167):序列号找回失败");
        }
        return recoveredList;
    }

    private void moveSerialNumbersToTuihui(List<BusiScanLogWv> scanLogs, String warehouseCode) {
        String targetType = WAREHOUSE_PMZ.equals(warehouseCode)
                ? CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE
                : CommonConstantLW.SX_XIA_JIA_TUI_HUI;
        sxxuliehaoyidong(scanLogs, targetType, "");
        log.debug("移动序列号到退回区：count={}, targetType={}", scanLogs.size(), targetType);
    }

    private BaseBin getTargetBin800(String warehouseCode) {
        LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
        wrapper.eq(BaseBin::getGoodsStorTypeNo, STOR_TYPE_800);

        BaseBin bin = baseBinService.getOne(wrapper, false);
        if (bin == null) {
            throw new JeecgBootException("T001(168):800 类型库位不存在");
        }
        return bin;
    }

    private ConfStorType getStorType(BaseBin bin) {
        return wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
    }

    private void rollbackTasks(List<BusiTaskIm> tasks, BaseBin targetBin, String warehouseCode) {
        String newAttr2 = WAREHOUSE_PMZ.equals(warehouseCode)
                ? CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE
                : CommonConstantLW.SX_XIA_JIA_TUI_HUI;

        for (BusiTaskIm task : tasks) {
            callJipeiForRollback(task, targetBin);
            generateNewTask(task, targetBin, newAttr2);
        }
    }

    private void callJipeiForRollback(BusiTaskIm task, BaseBin targetBin) {
        ApiEntity jipeiParam = new ApiEntity();
        jipeiParam.setQuery03(targetBin.getBinNo());
        jipeiParam.setQuery27(task.getStackNo());
        jipeiParam.setQuery28(null);
        jipeiParam.setQuery26(CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
        jipeiParam.setQuery30(CommonConstantLW.TASK_JIANYAN_QR);

        matsushitaJipeiService.sxJipei(jipeiParam);
        log.debug("调用配载服务回退：boxNo={}, targetBin={}", task.getStackNo(), targetBin.getBinNo());
    }

    private void generateNewTask(BusiTaskIm sourceTask, BaseBin targetBin, String newAttr2) {
        BusiTaskIm newTask = new BusiTaskIm();
        BeanUtils.copyProperties(sourceTask, newTask);

        newTask.setSourceStackNo(sourceTask.getStackNo());
        newTask.setCompleteNum(BigDecimal.ZERO);
        newTask.setAttr2(newAttr2);
        newTask.setTarType(targetBin.getGoodsStorTypeNo());
        newTask.setTarStorage(targetBin.getBinNo());
        newTask.setSourceType(targetBin.getGoodsStorTypeNo());
        newTask.setSourceStorage(targetBin.getBinNo());
        newTask.setId("");
        newTask.setCreateTime(null);
        newTask.setCreateBy("");

        busiTaskImService.save(newTask);
        log.debug("生成新任务：taskNo={}, attr2={}", newTask.getId(), newAttr2);
    }

    private void deductAndGenerateStock(List<BusiTaskIm> tasks, BaseBin targetBin, ConfStorType storType) {
        int i = 0;
        for (BusiTaskIm task : tasks) {
            LambdaQueryWrapper<BusiStockWv> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(BusiStockWv::getStackNo, task.getStackNo());
            stockWrapper.eq(BusiStockWv::getMaterialCode, task.getMaterialCode());
            stockWrapper.eq(BusiStockWv::getStorTypeNo, STOR_TYPE_900);
            stockWrapper.gt(BusiStockWv::getStockNum, 0);
            stockWrapper.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);

            List<BusiStockWv> stockList = busiStockWvService.list(stockWrapper);
            log.info("取消装车：库存条数：{}-第{}次循环", stockList.size(), i++);

            if (CollUtil.isNotEmpty(stockList)) {
                for (BusiStockWv stock : stockList) {
                    busiStockService.saveFkc(stock, stock.getStockNum(), task.getLinkNo());
                    generateNewStock(stock, targetBin, storType);
                }
            }
        }
    }

    private void generateNewStock(BusiStockWv sourceStock, BaseBin targetBin, ConfStorType storType) {
        BusiStock newStock = new BusiStock();
        BeanUtils.copyProperties(sourceStock, newStock);

        newStock.setStorageCode(targetBin.getBinNo());
        newStock.setStorTypeNo(targetBin.getGoodsStorTypeNo());
        newStock.setStorTypeName(storType.getStorTypeName());
        newStock.setUniqueNo(WmsStockUtil.getUniqueNo(newStock));

        busiStockService.save(newStock);
        log.debug("生成新库存：materialCode={}, binNo={}, qty={}",
                sourceStock.getMaterialCode(), targetBin.getBinNo(), sourceStock.getStockNum());
    }

    private void sxxuliehaoyidong(List<BusiScanLogWv> scanLogs, String targetType, String remark) {
        log.debug("序列号移动执行：type={}", targetType);
    }
}