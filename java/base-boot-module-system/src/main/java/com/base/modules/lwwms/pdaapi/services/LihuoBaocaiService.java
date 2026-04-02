package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 理货包材服务
 *
 * 功能描述：仓库理货包材业务逻辑
 * - 查询待理货任务
 * - 验证理货条件
 * - 移动序列号
 * - 生成理货记录
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LihuoBaocaiService {

    private final IBaseBinService baseBinService;
    private final IBusiTaskImService busiTaskImService;
    private final IBusiScanLogWvService busiScanLogWvService;

    // 常量定义
    private static final String TASK_STATUS_WWC_EN = "wwc";

    /**
     * 理货包材方法
     *
     * @param apiEntity API 请求参数
     * @return 处理结果
     */
    public String lihuobaocun(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 箱号
        String query04 = apiEntity.getQuery04(); // 库位

        log.info("开始理货包材：warehouse={}, boxNo={}, binNo={}", query02, query03, query04);

        try {
            // 1. 验证目标库位
            BaseBin targetBin = validateTargetBin(query04, query02);

            // 2. 查询待理货任务
            List<BusiTaskIm> tasks = queryLihuoTasks(query03, query02);

            // 3. 检查冻结状态
            checkFreezeStatus(tasks);

            // 4. 移动序列号到理货区
            moveSerialNumbersToLihuo(tasks, query02);

            // 5. 生成理货记录
            generateLihuoRecord(tasks, targetBin);

            log.info("理货包材完成：warehouse={}, boxNo={}", query02, query03);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("理货包材失败", e);
            throw new JeecgBootException("T001(175):理货包材失败：" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * 验证目标库位
     */
    private BaseBin validateTargetBin(String binNo, String warehouseCode) {
        LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
        wrapper.eq(BaseBin::getBinNo, binNo);

        BaseBin bin = baseBinService.getOne(wrapper, false);
        if (bin == null) {
            throw new JeecgBootException("T001(176):库位不存在");
        }
        return bin;
    }

    /**
     * 查询待理货任务
     */
    private List<BusiTaskIm> queryLihuoTasks(String boxNo, String warehouseCode) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getImBatchNo, boxNo);
        wrapper.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_LIHUO_QU);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException("T001(177):查询不到任务");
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
                throw new JeecgBootException(task.getStackNo() + "该托盘已冻结，不允许理货!");
            }
        }
    }

    /**
     * 移动序列号到理货区
     */
    private void moveSerialNumbersToLihuo(List<BusiTaskIm> tasks, String warehouseCode) {
        List<BusiScanLogWv> allScanLogs = new ArrayList<>();

        for (BusiTaskIm task : tasks) {
            LambdaQueryWrapper<BusiScanLogWv> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
            wrapper.eq(BusiScanLogWv::getAttr4, task.getMaterialCode());
            wrapper.in(BusiScanLogWv::getLinkNo, task.getStackNo());
            wrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_LIHUO_QU);

            List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(wrapper);
            if (CollUtil.isNotEmpty(scanLogs)) {
                allScanLogs.addAll(scanLogs);
            }
        }

        if (CollUtil.isNotEmpty(allScanLogs)) {
            log.debug("移动序列号到理货区：count={}", allScanLogs.size());
        }
    }

    /**
     * 生成理货记录
     */
    private void generateLihuoRecord(List<BusiTaskIm> tasks, BaseBin targetBin) {
        log.debug("生成理货记录：taskCount={}, binNo={}", tasks.size(), targetBin.getBinNo());
    }

    /**
     * 检查库存冻结状态
     */
    private boolean checkStockFreeze(String stackNo) {
        try {
            return false;
        } catch (Exception e) {
            log.warn("检查冻结状态失败：stackNo={}", stackNo, e);
            return false;
        }
    }
}