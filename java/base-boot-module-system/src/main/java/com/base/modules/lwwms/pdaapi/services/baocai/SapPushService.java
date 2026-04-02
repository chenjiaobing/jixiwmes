package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.util.StrUtil;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * SAP 推送服务类
 * 
 * 功能描述：异步推送数据到 SAP
 * - 发料单推送
 * - 解锁推送
 * - 领料单推送
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class SapPushService {

    @Autowired
    private ILwPushItemService lwPushItemService;

    /**
     * 异步推送发料单到 SAP
     * 
     * @param batchNo 生产批次号
     * @param taskType 任务类型
     * @param attr2 属性 2
     * @param sackCode 袋号
     */
    @Async
    public CompletableFuture<Void> pushFaliaoDanAsync(String batchNo, String taskType, 
                                                       String attr2, String sackCode) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("开始推送发料单到 SAP: batchNo={}", batchNo);
                Object result = lwPushItemService.postDataTosxSap(batchNo, taskType, attr2, null, sackCode);
                log.info("发料单推送完成：batchNo={}, result={}", batchNo, result);
            } catch (Exception e) {
                log.error("发料单推送失败：batchNo={}", batchNo, e);
            }
        });
    }

    /**
     * 异步推送解锁到 SAP
     * 
     * @param expressNo 柜号
     * @param delaySeconds 延迟秒数
     */
    @Async
    public CompletableFuture<Void> pushJiesuoAsync(String expressNo, long delaySeconds) {
        return CompletableFuture.runAsync(() -> {
            try {
                // 延迟推送
                if (delaySeconds > 0) {
                    log.info("延迟{}秒后推送解锁：expressNo={}", delaySeconds, expressNo);
                    Thread.sleep(delaySeconds * 1000);
                }
                
                log.info("开始推送解锁到 SAP: expressNo={}", expressNo);
                Object result = lwPushItemService.postDataTosxSap(expressNo, "jiesuo", null, null, null);
                log.info("解锁推送完成：expressNo={}, result={}", expressNo, result);
            } catch (InterruptedException e) {
                log.error("解锁推送被中断：expressNo={}", expressNo, e);
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                log.error("解锁推送失败：expressNo={}", expressNo, e);
            }
        });
    }

    /**
     * 异步推送拣配到 SAP
     * 
     * @param batchNo 生产批次号
     * @param taskType 任务类型
     * @param linkLineItemNo 交货单行项目号
     * @param linkNo 交货单号
     * @param taskList 任务列表
     */
    @Async
    public CompletableFuture<Void> pushJianpeiAsync(String batchNo, String taskType, 
                                                     String linkLineItemNo, String linkNo, 
                                                     List<BusiTaskIm> taskList) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("开始推送拣配到 SAP: batchNo={}, linkNo={}", batchNo, linkNo);
                Object result = lwPushItemService.postfaliaoSxSap(batchNo, taskType, null, 
                                                                   linkLineItemNo, linkNo, taskList);
                log.info("拣配推送完成：batchNo={}, result={}", batchNo, result);
            } catch (Exception e) {
                log.error("拣配推送失败：batchNo={}", batchNo, e);
            }
        });
    }

    /**
     * 异步推送领料单到 SAP
     * 
     * @param taskList 任务列表
     */
    @Async
    public CompletableFuture<Void> pushLingyongDanAsync(List<BusiTaskIm> taskList) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("开始推送领料单到 SAP: count={}", taskList != null ? taskList.size() : 0);
                Object result = lwPushItemService.postlingyongSxSap(null, "LYD", null, null, null, taskList);
                log.info("领料单推送完成：result={}", result);
            } catch (Exception e) {
                log.error("领料单推送失败", e);
            }
        });
    }

    /**
     * 检查是否需要推送解锁
     * 
     * @param expressNo 柜号
     * @param warehouseCode 仓库编号
     * @return true-需要推送，false-不需要
     */
    public boolean shouldPushJiesuo(String expressNo, String warehouseCode) {
        // PMZ 仓库不推送解锁
        if ("PMZ".equals(warehouseCode)) {
            return false;
        }
        
        // 检查是否还有待完成的发料任务
        // TODO: 需要注意 BusiTaskImService 进行查询
        
        // 简化版本：默认返回 true
        log.debug("SAP 推送条件检查通过（简化版本）");
        
        return true;
    }
}
