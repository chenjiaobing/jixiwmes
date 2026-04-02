package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 袋号计算服务
 * 
 * 功能描述：处理袋号的计算和分配逻辑
 * - 通过 OM 单获取初始袋号
 * - 计算最大袋号
 * - 按物料分组分配袋号
 * - 处理特殊批次（0/99/88 开头）
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class SackCodeCalculator {

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 计算并分配袋号
     * 
     * @param taskList 任务列表
     * @return 是否成功分配
     */
    public boolean calculateAndAssignSackCodes(List<BusiTaskIm> taskList) {
        if (taskList == null || taskList.isEmpty()) {
            return false;
        }

        BusiTaskIm firstTask = taskList.get(0);
        
        // 1. 查询 OM 单获取初始袋号
        int initialSackCode = getInitialSackCode(firstTask.getLinkNo());
        
        // 2. 查询所有相关任务
        List<BusiTaskIm> allTasks = queryAllRelatedTasks(firstTask.getLinkNo());
        
        // 3. 分离已分配和未分配的袋号
        List<BusiTaskIm> tasksWithoutSackCode = filterTasksWithoutSackCode(allTasks);
        List<BusiTaskIm> tasksWithSackCode = filterTasksWithSackCode(allTasks);
        
        // 4. 如果有未分配的任务，进行分配
        if (!tasksWithoutSackCode.isEmpty()) {
            // 4.1 如果已有已分配的任务，获取最大袋号
            if (!tasksWithSackCode.isEmpty()) {
                initialSackCode = getMaxSackCode(tasksWithSackCode);
            }
            
            // 4.2 按物料分组并分配袋号
            assignSackCodesByMaterial(tasksWithoutSackCode, initialSackCode);
        }
        
        return true;
    }

    /**
     * 从 OM 单获取初始袋号
     */
    private int getInitialSackCode(String omNo) {
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmNo, omNo);
        BusiOm busiOm = busiOmService.getOne(qwOm, false);
        
        if (busiOm == null) {
            throw new JeecgBootException("T001(131):交货单查询不到");
        }
        
        int sackCode = 0;
        String numberOfPrepackages = busiOm.getNumberOfPrepackages();
        
        if (StrUtil.isNotEmpty(numberOfPrepackages)) {
            // 验证是否为整数
            String integerPattern = "\\d+";
            Pattern pattern = Pattern.compile(integerPattern);
            Matcher matcher = pattern.matcher(numberOfPrepackages);
            
            if (!matcher.matches()) {
                throw new JeecgBootException("T001(130):交货单板数需要维护为整数");
            }
            
            sackCode = Integer.parseInt(numberOfPrepackages);
        }
        
        log.debug("OM 单{}的初始袋号：{}", omNo, sackCode);
        return sackCode;
    }

    /**
     * 查询所有相关任务
     */
    private List<BusiTaskIm> queryAllRelatedTasks(String omNo) {
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
        qwTask.ne(BusiTaskIm::getTaskStatus, "yqx"); // 已取消
        qwTask.isNull(BusiTaskIm::getDealStatus);
        qwTask.eq(BusiTaskIm::getLinkNo, omNo);
        qwTask.orderByAsc(BusiTaskIm::getImBatchNo);
        
        List<BusiTaskIm> allTasks = busiTaskImService.list(qwTask);
        log.debug("OM 单{}的相关任务数：{}", omNo, allTasks.size());
        
        return allTasks;
    }

    /**
     * 过滤未分配袋号的任务
     */
    private List<BusiTaskIm> filterTasksWithoutSackCode(List<BusiTaskIm> tasks) {
        return tasks.stream()
            .filter(task -> StrUtil.isEmpty(task.getSackCode()))
            .collect(Collectors.toList());
    }

    /**
     * 过滤已分配袋号的任务
     */
    private List<BusiTaskIm> filterTasksWithSackCode(List<BusiTaskIm> tasks) {
        return tasks.stream()
            .filter(task -> StrUtil.isNotEmpty(task.getSackCode()))
            .collect(Collectors.toList());
    }

    /**
     * 获取最大袋号
     */
    private int getMaxSackCode(List<BusiTaskIm> tasksWithSackCode) {
        Optional<Integer> maxSackCode = tasksWithSackCode.stream()
            .map(BusiTaskIm::getSackCode)
            .filter(Objects::nonNull)
            .map(Integer::parseInt)
            .max(Comparator.naturalOrder());
        
        return maxSackCode.orElse(0);
    }

    /**
     * 按物料分组并分配袋号
     */
    private void assignSackCodesByMaterial(List<BusiTaskIm> tasks, int initialSackCode) {
        // 1. 按物料号分组
        Map<String, List<BusiTaskIm>> groupByMaterial = tasks.stream()
            .collect(Collectors.groupingBy(BusiTaskIm::getMaterialCode));
        
        int currentSackCode = initialSackCode;
        
        // 2. 遍历每个物料组
        for (Map.Entry<String, List<BusiTaskIm>> entry : groupByMaterial.entrySet()) {
            List<BusiTaskIm> materialTasks = entry.getValue();
            
            // 3. 分类不同批次类型
            List<BusiTaskIm> batch00 = filterByBatchPrefix(materialTasks, "00");
            List<BusiTaskIm> batch99 = filterByBatchPrefix(materialTasks, "99");
            List<BusiTaskIm> batch88 = filterByBatchPrefix(materialTasks, "88");
            
            List<BusiTaskIm> toAssign = new ArrayList<>();
            toAssign.addAll(batch00);
            toAssign.addAll(batch99);
            
            // 4. 分配袋号 00 / 99 批次
            for (BusiTaskIm task : toAssign) {
                currentSackCode++;
                task.setSackCode(String.valueOf(currentSackCode));
            }
            
            // 5. 处理 88 批次（按批次号分组）
            Map<String, List<BusiTaskIm>> groupByBatch88 = batch88.stream()
                .collect(Collectors.groupingBy(BusiTaskIm::getImBatchNo));
            
            for (Map.Entry<String, List<BusiTaskIm>> batchEntry : groupByBatch88.entrySet()) {
                currentSackCode++;
                List<BusiTaskIm> sameBatchTasks = batchEntry.getValue();
                
                for (BusiTaskIm task : sameBatchTasks) {
                    task.setSackCode(String.valueOf(currentSackCode));
                    toAssign.add(task); // 加入总列表
                }
            }
            
            // 6. 批量更新
            log.info("准备更新袋号任务数：{}, 当前袋号：{}", toAssign.size(), currentSackCode);
        }
        
        // 7. 保存所有更新
        busiTaskImService.updateBatchById(tasks);
        log.info("袋号分配完成，最终袋号：{}", currentSackCode);
    }

    /**
     * 按批次前缀过滤任务
     */
    private List<BusiTaskIm> filterByBatchPrefix(List<BusiTaskIm> tasks, String prefix) {
        return tasks.stream()
            .filter(task -> task.getImBatchNo().startsWith(prefix))
            .collect(Collectors.toList());
    }
}