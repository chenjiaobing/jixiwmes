package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 下架包装服务
 * 功能说明：仓库下架包装业务
 * - 箱码验证
 * - 发货单板数校验
 * - 袋号智能分配
 * - 任务分组处理
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class XiaJiaService {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiOmService busiOmService;

    /**
     * 下架包装
     */
    public String xiajiaBaocun(ApiEntity apiEntity) {
        String boxCodes = apiEntity.getQuery03();
        String materials = apiEntity.getQuery04();
        String warehouseCode = apiEntity.getQuery05();
        String containerNo = apiEntity.getQuery06();
        String xjQuantity = apiEntity.getQuery07();

        log.info("开始下架包装：boxCodes={}, warehouseCode={}, containerNo={}",
                boxCodes, warehouseCode, containerNo);

        try {
            // 1. 拆分箱码
            String[] boxArray = boxCodes.split(",");

            // 2. PMZ 仓库特殊处理
            if (!"PMZ".equals(warehouseCode)) {
                processNonPMZWarehouse(boxArray, warehouseCode);
            }

            log.info("下架包装完成");
            return "下架成功";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("下架包装失败", e);
            throw new JeecgBootException("T001(130):下架包装失败！" + e.getMessage());
        }
    }

    /**
     * 处理非PMZ仓库的下架逻辑
     */
    private void processNonPMZWarehouse(String[] boxArray, String warehouseCode) {
        List<String> stackNoList = Arrays.asList(boxArray);

        // 1. 查询待下架任务
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BusiTaskIm::getStackNo, stackNoList);
        wrapper.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        if (CollUtil.isEmpty(tasks)) {
            log.warn("未查询到待下架任务");
            return;
        }

        BusiTaskIm firstTask = tasks.get(0);

        // 2. 查询发货单信息
        BusiOm busiOm = queryDeliveryOrder(firstTask.getLinkNo());
        if (busiOm == null) {
            log.warn("发货单不存在：omNo={}", firstTask.getLinkNo());
            return;
        }

        // 3. 验证发货单板数
        int initialNum = validatePrepackagesCount(busiOm);

        // 4. 查询所有相关任务
        List<BusiTaskIm> allTasks = queryAllRelatedTasks(busiOm.getOmNo());

        // 5. 智能分配袋号
        assignSackCodes(allTasks, initialNum);
    }

    /**
     * 查询发货单
     */
    private BusiOm queryDeliveryOrder(String omNo) {
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiOm::getOmNo, omNo);

        BusiOm busiOm = busiOmService.getOne(wrapper, false);
        log.info("查询发货单：omNo={}, result={}", omNo, busiOm != null ? "找到" : "未找到");

        return busiOm;
    }

    /**
     * 验证发货单板数
     */
    private int validatePrepackagesCount(BusiOm busiOm) {
        if (StrUtil.isEmpty(busiOm.getNumberOfPrepackages())) {
            log.info("发货单板数为空，使用默认值");
            return 0;
        }

        // 验证是否为整数
        String numStr = busiOm.getNumberOfPrepackages().trim();
        if (!Pattern.matches("\\d+", numStr)) {
            throw new JeecgBootException("T001(130):发货单板数需要保持为整数");
        }

        int count = Integer.parseInt(numStr);
        log.info("发货单板数：{}", count);

        return count;
    }

    /**
     * 查询所有相关任务
     */
    private List<BusiTaskIm> queryAllRelatedTasks(String omNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
        wrapper.ne(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_YQX);
        wrapper.isNull(BusiTaskIm::getDealStatus);
        wrapper.eq(BusiTaskIm::getLinkNo, omNo);
        wrapper.orderByAsc(BusiTaskIm::getImBatchNo);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);
        log.info("查询到{}条相关任务", tasks.size());

        return tasks;
    }

    /**
     * 智能分配袋号
     */
    private void assignSackCodes(List<BusiTaskIm> tasks, int initialNum) {
        // 1. 分离有袋号和无袋号的任务
        List<BusiTaskIm> withSackCode = tasks.stream()
                .filter(item -> StrUtil.isNotEmpty(item.getSackCode()))
                .collect(Collectors.toList());

        List<BusiTaskIm> withoutSackCode = tasks.stream()
                .filter(item -> StrUtil.isEmpty(item.getSackCode()))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(withoutSackCode)) {
            log.info("所有任务已有袋号，无需分配");
            return;
        }

        // 2. 如果有无袋号任务且有袋号任务，更新初始编号
        if (CollUtil.isNotEmpty(withSackCode)) {
            OptionalInt maxSackCode = tasks.stream()
                    .map(BusiTaskIm::getSackCode)
                    .filter(StrUtil::isNotEmpty)
                    .mapToInt(Integer::parseInt)
                    .max();

            if (maxSackCode.isPresent()) {
                initialNum = maxSackCode.getAsInt();
                log.info("更新初始编号为最大袋号：{}", initialNum);
            }
        }

        // 3. 按物料分组无袋号任务
        Map<String, List<BusiTaskIm>> groupedByMaterial = withoutSackCode.stream()
                .collect(Collectors.groupingBy(BusiTaskIm::getMaterialCode));

        // 4. 为每组分配袋号
        for (Map.Entry<String, List<BusiTaskIm>> entry : groupedByMaterial.entrySet()) {
            List<BusiTaskIm> materialTasks = entry.getValue();

            // 4.1 优先处理 00 / 99 开头的批次
            List<BusiTaskIm> priorityTasks = materialTasks.stream()
                    .filter(item -> item.getImBatchNo().startsWith("00") || item.getImBatchNo().startsWith("99"))
                    .collect(Collectors.toList());

            // 4.2 分配袋号
            for (BusiTaskIm task : priorityTasks) {
                initialNum += 1;
                task.setSackCode(String.valueOf(initialNum));
            }

            // 4.3 处理 88 开头的批次（按批次分组）
            List<BusiTaskIm> normalTasks = materialTasks.stream()
                    .filter(item -> item.getImBatchNo().startsWith("88"))
                    .collect(Collectors.toList());

            Map<String, List<BusiTaskIm>> groupedByBatch = normalTasks.stream()
                    .collect(Collectors.groupingBy(BusiTaskIm::getImBatchNo));

            // 4.4 为每个批次分配袋号
            for (Map.Entry<String, List<BusiTaskIm>> batchEntry : groupedByBatch.entrySet()) {
                List<BusiTaskIm> batchTasks = batchEntry.getValue();
                for (BusiTaskIm task : batchTasks) {
                    initialNum += 1;
                    task.setSackCode(String.valueOf(initialNum));
                }
            }
        }

        // 5. 批量更新任务
        busiTaskImService.updateBatchById(tasks);
        log.info("袋号分配完成，共分配{}个任务，起始编号：{}", tasks.size(), initialNum);
    }
}