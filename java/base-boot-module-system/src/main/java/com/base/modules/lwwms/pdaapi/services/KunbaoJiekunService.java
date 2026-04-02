package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 捆包解捆服务类
 *
 * 功能描述：仓库 PDA 捆包和解捆业务逻辑
 * - 捆包操作
 * - 解捆操作
 * - 状态更新
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class KunbaoJiekunService {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 捆包解捆主方法
     *
     * @param apiEntity API 请求参数
     * @return 空字符串
     */
    public String sxKunbaoJiekun(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03(); // 物料_SN（逗号分隔）
        String query04 = apiEntity.getQuery04(); // 新叉板/托盘号
        String query06 = apiEntity.getQuery06(); // 交货单号
        String query08 = apiEntity.getQuery08(); // 仓库
        
        log.info("捆包解捆开始，query03={}, query04={}, query06={}", query03, query04, query06);
        
        try {
            // 1. 参数验证
            if (StrUtil.isBlank(query03)) {
                throw new JeecgBootException("T001(001): 物料序列号不能为空");
            }
            if (StrUtil.isBlank(query04)) {
                throw new JeecgBootException("T001(002): 新叉板号不能为空");
            }
            if (StrUtil.isBlank(query06)) {
                throw new JeecgBootException("T001(003): 交货单号不能为空");
            }
            
            // 2. 解析序列号（逗号分隔）
            String[] serialNumbers = query03.split(",");
            java.util.List<String> snList = new java.util.ArrayList<>();
            for (String sn : serialNumbers) {
                if (StrUtil.isNotBlank(sn)) {
                    snList.add(sn.trim());
                }
            }
            
            if (CollectionUtil.isEmpty(snList)) {
                throw new JeecgBootException("T001(004): 有效的物料序列号不能为空");
            }
            
            // 3. 查询现有的任务记录（通过叉板号/序列号查询）
            // 注意：BusiTaskIm 没有 serialNumber 字段，这里使用 stackNo 查询
            List<BusiTaskIm> existingTasks = new java.util.ArrayList<>();
            for (String sn : snList) {
                LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(BusiTaskIm::getStackNo, sn); // 使用叉板号查询
                queryWrapper.eq(BusiTaskIm::getLinkNo, query06); // 交货单号
                queryWrapper.eq(BusiTaskIm::getWarehouseCode, query08); // 仓库
                List<BusiTaskIm> tasks = busiTaskImService.list(queryWrapper);
                if (CollectionUtil.isNotEmpty(tasks)) {
                    existingTasks.addAll(tasks);
                }
            }
            
            if (CollectionUtil.isEmpty(existingTasks)) {
                throw new JeecgBootException("T001(005): 未找到对应的任务记录，请检查序列号和交货单号");
            }
            
            // 4. 判断是捆包还是解捆操作
            // 如果当前任务的叉板号与新叉板号相同，则是解捆（清空叉板号）
            // 如果不同，则是捆包（更新叉板号）
            List<BusiTaskIm> updateList = new java.util.ArrayList<>();
            boolean isJiekun = false;
            
            for (BusiTaskIm task : existingTasks) {
                BusiTaskIm newTask = new BusiTaskIm();
                newTask.setId(task.getId());
                
                if (query04.equals(task.getStackNo())) {
                    // 解捆操作：清空叉板号
                    newTask.setStackNo("");
                    newTask.setTaskStatus(CommonConstantLW.TASK_STATUS_WWC_EN); // 恢复为未完成状态
                    isJiekun = true;
                    log.info("解捆操作：taskNo={}, oldStackNo={}", task.getTaskNo(), task.getStackNo());
                } else {
                    // 捆包操作：更新叉板号
                    newTask.setStackNo(query04);
                    newTask.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN); // 设置为已完成
                    log.info("捆包操作：taskNo={}, newStackNo={}", task.getTaskNo(), query04);
                }
                
                updateList.add(newTask);
            }
            
            // 5. 批量更新任务
            if (!updateList.isEmpty()) {
                boolean updateSuccess = busiTaskImService.updateBatchById(updateList);
                if (!updateSuccess) {
                    throw new JeecgBootException("T001(006): 更新任务记录失败");
                }
                
                log.info("{}成功，更新{}条记录", isJiekun ? "解捆" : "捆包", updateList.size());
            }
            
            // 6. 记录操作日志
            log.info("{}完成：deliveryNo={}, palletNo={}, tasks={}", 
                    isJiekun ? "解捆" : "捆包", query06, query04, existingTasks.size());
            
        } catch (JeecgBootException e) {
            log.error("业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("捆包解捆失败", e);
            throw new JeecgBootException("T001(999): 捆包解捆失败：" + e.getMessage());
        }
        
        return "";
    }
}
