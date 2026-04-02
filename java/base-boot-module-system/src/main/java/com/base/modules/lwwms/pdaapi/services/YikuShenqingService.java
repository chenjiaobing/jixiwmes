package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 移库申请服务
 * 功能说明：仓库移库申请业务
 * - 移库申请创建
 * - 移库条件验证
 * - 移库任务生成
 * - 移库审批流程
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class YikuShenqingService {

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 移库申请
     */
    public String yikuShenqing(ApiEntity apiEntity) {
        String warehouseCode = apiEntity.getQuery02();
        String fromBin = apiEntity.getQuery03();
        String toBin = apiEntity.getQuery04();
        String materialCode = apiEntity.getQuery05();
        String moveNum = apiEntity.getQuery06();

        log.info("开始移库申请：warehouse={}, fromBin={}, toBin={}, materialCode={}, moveNum={}",
                warehouseCode, fromBin, toBin, materialCode, moveNum);

        try {
            // 1. 验证移库条件
            validateYikuCondition(warehouseCode, fromBin, toBin, materialCode, new BigDecimal(moveNum));

            // 2. 查询源库存
            List<BusiStockWv> sourceStocks = querySourceStock(warehouseCode, fromBin, materialCode);

            if (sourceStocks.isEmpty()) {
                throw new JeecgBootException("T001(150):源库位无可用库存");
            }

            // 3. 生成移库任务
            String taskNo = generateYikuTask(sourceStocks, toBin, new BigDecimal(moveNum));

            log.info("移库申请完成，任务号：{}", taskNo);
            return taskNo;
        } catch (Exception e) {
            log.error("移库申请失败", e);
            throw new JeecgBootException("T001(151):移库申请失败！" + e.getMessage());
        }
    }

    /**
     * 验证移库条件
     */
    private void validateYikuCondition(String warehouseCode, String fromBin, String toBin,
                                       String materialCode, BigDecimal moveNum) {
        if (StrUtil.isEmpty(warehouseCode)) {
            throw new JeecgBootException("T001(152):仓库不能为空");
        }
        if (StrUtil.isEmpty(fromBin) || StrUtil.isEmpty(toBin)) {
            throw new JeecgBootException("T001(153):源库位和目标库位不能为空");
        }
        if (fromBin.equals(toBin)) {
            throw new JeecgBootException("T001(154):源库位和目标库位不能相同");
        }
        if (StrUtil.isEmpty(materialCode)) {
            throw new JeecgBootException("T001(155):物料不能为空");
        }
        if (moveNum == null || moveNum.compareTo(BigDecimal.ZERO) <= 0) {
            throw new JeecgBootException("T001(156):移库数量必须大于0");
        }

        log.info("移库条件验证通过");
    }

    /**
     * 查询源库存
     */
    private List<BusiStockWv> querySourceStock(String warehouseCode, String fromBin, String materialCode) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiStockWv::getStorageCode, fromBin);
        wrapper.eq(BusiStockWv::getMaterialCode, materialCode);
        wrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);

        List<BusiStockWv> stocks = busiStockWvService.list(wrapper);
        log.info("查询到{}条源库存记录", stocks.size());
        return stocks;
    }

    /**
     * 生成移库任务
     */
    private String generateYikuTask(List<BusiStockWv> sourceStocks, String toBin, BigDecimal moveNum) {
        String taskNo = "YK" + System.currentTimeMillis();

        BigDecimal totalStock = sourceStocks.stream()
                .map(BusiStockWv::getStockNum)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalStock.compareTo(moveNum) < 0) {
            throw new JeecgBootException("T001(157):源库位库存不足，需求：" + moveNum + "，实际：" + totalStock);
        }

        BusiTaskIm task = new BusiTaskIm();
        task.setTaskNo(taskNo);
        task.setTaskType("yiku");
        task.setTaskStatus("wwc");
        task.setWarehouseCode(sourceStocks.get(0).getWarehouseCode());
        task.setLinkNo(sourceStocks.get(0).getStackNo());
        task.setTarStorage(toBin);
        task.setTaskNum(moveNum);

        busiTaskImService.save(task);
        log.info("生成移库任务：taskNo={}, targetBin={}", taskNo, toBin);

        return taskNo;
    }

    /**
     * 查询待审批移库任务
     */
    public List<BusiTaskIm> queryWaitingApprovalTasks(String warehouseCode) {
        log.info("查询待审批移库任务：warehouse={}", warehouseCode);

        try {
            LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
            wrapper.eq(BusiTaskIm::getTaskType, "yiku");
            wrapper.eq(BusiTaskIm::getTaskStatus, "wwc");

            List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);
            log.info("找到{}条待审批移库任务", tasks.size());
            return tasks;
        } catch (Exception e) {
            log.error("查询待审批移库任务失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 审批移库任务
     */
    public void approveYikuTask(String taskNo, boolean approved, String remark) {
        log.info("审批移库任务：taskNo={}, approved={}, remark={}", taskNo, approved, remark);

        try {
            LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiTaskIm::getTaskNo, taskNo);

            BusiTaskIm task = busiTaskImService.getOne(wrapper);

            if (task == null) {
                throw new JeecgBootException("T001(158):移库任务不存在");
            }

            if (approved) {
                task.setTaskStatus("ywc");
                log.info("移库任务已批准");
            } else {
                task.setTaskStatus("rejected");
                log.info("移库任务已拒绝");
            }

            busiTaskImService.updateById(task);
            log.info("移库任务审批完成");
        } catch (Exception e) {
            log.error("移库任务审批失败", e);
            throw new JeecgBootException("T001(159):审批失败！" + e.getMessage());
        }
    }

    /**
     * 执行移库操作
     */
    public void executeYiku(String taskNo) {
        log.info("执行移库操作：taskNo={}", taskNo);

        try {
            LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiTaskIm::getTaskNo, taskNo);

            BusiTaskIm task = busiTaskImService.getOne(wrapper);

            if (task == null) {
                throw new JeecgBootException("T001(160):移库任务不存在");
            }

            if (!"ywc".equals(task.getTaskStatus())) {
                throw new JeecgBootException("T001(161):移库任务未批准，无法执行");
            }

            // 实际移库库存逻辑可在这里扩展
            log.info("移库操作执行完成");
        } catch (Exception e) {
            log.error("移库操作执行失败", e);
            throw new JeecgBootException("T001(162):执行失败！" + e.getMessage());
        }
    }
}