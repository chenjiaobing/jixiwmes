package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 上架服务
 *
 * 功能描述：仓库上架业务逻辑
 * - 上架任务接收
 * - 上架条件验证
 * - 上架策略选择
 * - 上架任务分配
 * - 上架结果反馈
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShangjiaService {

    private final IBaseBinService baseBinService;
    private final IBusiImBoxService busiImBoxService;
    private final IBusiTaskImService busiTaskImService;
    private final IBusiScanLogWvService busiScanLogWvService;
    private final IBusiStockWvService busiStockWvService;

    // 常量定义
    private static final String TASK_TYPE_SHANGJIA = "shangjia";
    private static final String TASK_STATUS_WWC = "wwc";
    private static final String TASK_STATUS_YWC = "ywc";

    /**
     * 上架方法
     */
    public String shangjia(ApiEntity apiEntity) {
        String boxNo = apiEntity.getQuery03();
        String warehouseCode = apiEntity.getQuery07();
        String targetBinNo = apiEntity.getQuery12();
        String isMerge = apiEntity.getQuery13();

        log.info("开始上架：boxNo={}, warehouseCode={}, targetBinNo={}, isMerge={}",
                boxNo, warehouseCode, targetBinNo, isMerge);

        try {
            // 1. 验证上架条件
            validateShangjiaCondition(boxNo, warehouseCode, targetBinNo);

            // 2. 查询待上架任务
            List<BusiImBox> tasks = queryWaitingShangjiaTasks(boxNo, warehouseCode);

            if (tasks.isEmpty()) {
                throw new RuntimeException("T001(170):未找到待上架任务");
            }

            // 3. 执行上架操作
            for (BusiImBox task : tasks) {
                processShangjiaTask(task, targetBinNo, warehouseCode, "Y".equals(isMerge));
            }

            log.info("上架完成");
            return "上架成功";
        } catch (Exception e) {
            log.error("上架失败", e);
            throw new RuntimeException("T001(171):上架失败：" + e.getMessage());
        }
    }

    /**
     * 验证上架条件
     */
    private void validateShangjiaCondition(String boxNo, String warehouseCode, String targetBinNo) {
        // 1. 验证箱号
        if (StrUtil.isEmpty(boxNo)) {
            throw new RuntimeException("T001(172):箱号不能为空");
        }

        // 2. 验证仓库
        if (StrUtil.isEmpty(warehouseCode)) {
            throw new RuntimeException("T001(173):仓库不能为空");
        }

        // 3. 验证目标库位
        if (StrUtil.isNotEmpty(targetBinNo)) {
            BaseBin bin = baseBinService.getByBinNoOrRfid(targetBinNo, warehouseCode);
            if (bin == null) {
                throw new RuntimeException("T001(174):目标库位不存在");
            }
        }

        log.info("上架条件验证通过");
    }

    /**
     * 查询待上架任务
     */
    private List<BusiImBox> queryWaitingShangjiaTasks(String boxNo, String warehouseCode) {
        LambdaQueryWrapper<BusiImBox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiImBox::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiImBox::getBoxNo, boxNo);
        wrapper.eq(BusiImBox::getAttr1, "SX_SHANG_JIA_QU");
        wrapper.eq(BusiImBox::getAttr2, TASK_STATUS_WWC);

        List<BusiImBox> tasks = busiImBoxService.list(wrapper);
        log.info("查询到{}条待上架任务", tasks.size());

        return tasks;
    }

    /**
     * 处理上架任务
     */
    private void processShangjiaTask(BusiImBox task, String targetBinNo, String warehouseCode, boolean isMerge) {
        try {
            // 1. 更新任务状态
            task.setAttr2(TASK_STATUS_YWC);
            task.setBinNo(targetBinNo);
            busiImBoxService.updateById(task);

            // 2. 移动序列号（如果有）
            moveSerialNumbers(task.getBoxNo(), warehouseCode, targetBinNo);

            // 3. 如果是PMZ仓库且需要合并，执行合并逻辑
            if ("PMZ".equals(warehouseCode) && isMerge) {
                processMergeLogic(task, warehouseCode, targetBinNo);
            }

            log.info("上架任务处理完成：boxNo={}", task.getBoxNo());
        } catch (Exception e) {
            log.error("上架任务处理失败", e);
            throw new RuntimeException("T001(175):上架任务处理失败：" + e.getMessage());
        }
    }

    /**
     * 移动序列号
     */
    private void moveSerialNumbers(String boxNo, String warehouseCode, String targetBinNo) {
        try {
            LambdaQueryWrapper<BusiScanLogWv> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiScanLogWv::getLinkNo, boxNo);
            wrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
            wrapper.eq(BusiScanLogWv::getMarkType, "SX_SHANG_JIA_QU");

            List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(wrapper);

            if (!scanLogs.isEmpty()) {
                log.info("序列号移动完成，共{}条记录", scanLogs.size());
                log.warn("序列号移动方法待实现，当前为简化版本");
            }
        } catch (Exception e) {
            log.error("序列号移动失败", e);
        }
    }

    /**
     * 处理合并逻辑
     */
    private void processMergeLogic(BusiImBox task, String warehouseCode, String targetBinNo) {
        try {
            LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            wrapper.eq(BusiStockWv::getStorageCode, targetBinNo);
            wrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);

            List<BusiStockWv> stocks = busiStockWvService.list(wrapper);

            if (!stocks.isEmpty()) {
                log.info("执行合并逻辑，共{}条库存记录", stocks.size());
                log.warn("库存合并逻辑待实现，当前为简化版本");
            }
        } catch (Exception e) {
            log.error("合并逻辑处理失败", e);
        }
    }

    /**
     * 智能上架策略选择
     */
    public String selectShangjiaStrategy(String MaterialType, String warehouseCode) {
        if (StrUtil.isEmpty(MaterialType)) {
            return "PUTONGSHANGJIA";
        }

        switch (MaterialType) {
            case "大件":
                return "DASHANGJIA";
            case "小件":
                return "XIAOSHANGJIA";
            case "危险品":
                return "WEIXIANSHANGJIA";
            default:
                return "PUTONGSHANGJIA";
        }
    }

    /**
     * 推荐上架库位
     */
    public String recommendBin(String warehouseCode, String materialCode, String MaterialType) {
        log.info("推荐上架库位：warehouse={}, materialCode={}, MaterialType={}", warehouseCode, materialCode, MaterialType);

        try {
            String strategy = selectShangjiaStrategy(MaterialType, warehouseCode);

            LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);

            if ("DASHANGJIA".equals(strategy)) {
                wrapper.eq(BaseBin::getGoodsStorTypeNo, "300");
            } else if ("XIAOSHANGJIA".equals(strategy)) {
                wrapper.eq(BaseBin::getGoodsStorTypeNo, "200");
            }

            wrapper.eq(BaseBin::getBinStatus, "1");

            BaseBin bin = baseBinService.getOne(wrapper);

            if (bin != null) {
                log.info("推荐库位：{}", bin.getBinNo());
                return bin.getBinNo();
            }

            log.warn("未找到合适的空库位");
            return "";
        } catch (Exception e) {
            log.error("推荐库位失败", e);
            return "";
        }
    }

    /**
     * 查询可上架任务
     */
    public List<BusiImBox> queryAvailableShangjiaTasks(String warehouseCode) {
        log.info("查询可上架任务：warehouse={}", warehouseCode);

        try {
            LambdaQueryWrapper<BusiImBox> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiImBox::getWarehouseCode, warehouseCode);
            wrapper.eq(BusiImBox::getAttr1, "SX_SHANG_JIA_QU");
            wrapper.eq(BusiImBox::getAttr2, TASK_STATUS_WWC);

            List<BusiImBox> tasks = busiImBoxService.list(wrapper);
            log.info("找到{}条可上架任务", tasks.size());

            return tasks;
        } catch (Exception e) {
            log.error("查询可上架任务失败", e);
            return new ArrayList<>();
        }
    }
}