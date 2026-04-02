package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.util.StrUtil;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务合并服务类
 * 
 * 功能描述：合并相同任务
 * - 按多个字段分组任务
 * - 合并任务数量
 * - 去重和聚合
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class TaskMerger {

    /**
     * 合并任务列表
     * 合并规则：LinkNo + GoodsNo + ImBatchNo + StackNo + LinkLineItemNo 相同
     * 
     * @param taskList 待合并的任务列表
     * @return 合并后的任务列表
     */
    public List<BusiTaskIm> mergeTasks(List<BusiTaskIm> taskList) {
        if (taskList == null || taskList.isEmpty()) {
            return new ArrayList<>();
        }

        log.debug("开始合并任务，原始任务数：{}", taskList.size());

        // 使用 Map 进行分组和合并
        Map<String, BusiTaskIm> mergedMap = new HashMap<>();

        for (BusiTaskIm task : taskList) {
            String key = generateMergeKey(task);
            
            mergedMap.merge(key, task, this::combineTasks);
        }

        List<BusiTaskIm> result = new ArrayList<>(mergedMap.values());
        log.info("任务合并完成：原始{}个 -> 合并后{}个", taskList.size(), result.size());

        return result;
    }

    /**
     * 生成合并 key
     */
    private String generateMergeKey(BusiTaskIm task) {
        // 组合关键字段作为唯一标识
        return StrUtil.join("-",
            task.getLinkNo() != null ? task.getLinkNo() : "",
            task.getMaterialCode() != null ? task.getMaterialCode() : "",
            task.getImBatchNo() != null ? task.getImBatchNo() : "",
            task.getStackNo() != null ? task.getStackNo() : "",
            task.getLinkLineItemNo() != null ? task.getLinkLineItemNo() : ""
        );
    }

    /**
     * 合并两个任务
     */
    private BusiTaskIm combineTasks(BusiTaskIm existingTask, BusiTaskIm newTask) {
        BusiTaskIm mergedTask = new BusiTaskIm();
        BeanUtils.copyProperties(existingTask, mergedTask);
        
        // 合并任务数量
        BigDecimal existingNum = existingTask.getTaskNum() != null ? 
            existingTask.getTaskNum() : BigDecimal.ZERO;
        BigDecimal newNum = newTask.getTaskNum() != null ? 
            newTask.getTaskNum() : BigDecimal.ZERO;
        
        mergedTask.setTaskNum(existingNum.add(newNum));
        
        log.trace("合并任务：key={}, num={}", generateMergeKey(mergedTask), mergedTask.getTaskNum());
        
        return mergedTask;
    }

    /**
     * 按物料号分组任务
     */
    public Map<String, List<BusiTaskIm>> groupByMaterial(List<BusiTaskIm> taskList) {
        if (taskList == null || taskList.isEmpty()) {
            return new HashMap<>();
        }

        return taskList.stream()
            .collect(Collectors.groupingBy(BusiTaskIm::getMaterialCode));
    }

    /**
     * 按批次号分组任务
     */
    public Map<String, List<BusiTaskIm>> groupByBatch(List<BusiTaskIm> taskList) {
        if (taskList == null || taskList.isEmpty()) {
            return new HashMap<>();
        }

        return taskList.stream()
            .collect(Collectors.groupingBy(BusiTaskIm::getImBatchNo));
    }
}
