package com.base.modules.wms.sup.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.utils.DateUtils;
import com.base.modules.wms.sup.entity.SupDeliveryNotice;
import com.base.modules.wms.sup.entity.SupReconciliation;
import com.base.modules.wms.sup.mapper.SupDeliveryNoticeMapper;
import com.base.modules.wms.sup.mapper.SupReconciliationMapper;
import com.base.modules.wms.sup.service.IExportTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>
 * 数据导出服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
@Slf4j
@Service
public class ExportTemplateServiceImpl implements IExportTemplateService {

    @Autowired
    private SupDeliveryNoticeMapper deliveryNoticeMapper;

    @Autowired
    private SupReconciliationMapper reconciliationMapper;

    /**
     * 导出任务状态缓存
     */
    private static final Map<String, Map<String, Object>> TASK_STATUS_CACHE = new ConcurrentHashMap<>();

    /**
     * 导出文件目录
     */
    private static final String EXPORT_DIR = System.getProperty("java.io.tmpdir") + "/supplier_export/";

    static {
        // 创建导出目录
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public String exportOrderListToExcel(String supplierCode, Map<String, Object> params) {
        try {
            String fileName = "订单列表_" + supplierCode + "_" + System.currentTimeMillis() + ".xlsx";
            String filePath = EXPORT_DIR + fileName;

            // TODO: 查询订单数据并导出
            // 这里使用 EasyExcel 导出示例
            List<Map<String, Object>> dataList = new ArrayList<>();
            
            EasyExcel.write(filePath, Map.class)
                .sheet("订单列表")
                .doWrite(dataList);

            log.info("订单列表导出成功：{}", filePath);
            return filePath;

        } catch (Exception e) {
            log.error("订单列表导出失败：供应商={}", supplierCode, e);
            throw new RuntimeException("导出失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String exportDeliveryListToExcel(String supplierCode, Map<String, Object> params) {
        try {
            String fileName = "送货通知_" + supplierCode + "_" + System.currentTimeMillis() + ".xlsx";
            String filePath = EXPORT_DIR + fileName;

            // 查询送货通知数据
            LambdaQueryWrapper<SupDeliveryNotice> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupDeliveryNotice::getSupplierCode, supplierCode);
            List<SupDeliveryNotice> dataList = deliveryNoticeMapper.selectList(queryWrapper);

            // 转换为 Excel 格式
            List<Map<String, Object>> excelData = convertToExcelData(dataList);

            EasyExcel.write(filePath, Map.class)
                .sheet("送货通知")
                .doWrite(excelData);

            log.info("送货通知导出成功：{}, 数量={}", filePath, dataList.size());
            return filePath;

        } catch (Exception e) {
            log.error("送货通知导出失败：供应商={}", supplierCode, e);
            throw new RuntimeException("导出失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String exportReconciliationListToExcel(String supplierCode, Map<String, Object> params) {
        try {
            String fileName = "对账单_" + supplierCode + "_" + System.currentTimeMillis() + ".xlsx";
            String filePath = EXPORT_DIR + fileName;

            // 查询对账单数据
            LambdaQueryWrapper<SupReconciliation> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupReconciliation::getSupplierCode, supplierCode);
            List<SupReconciliation> dataList = reconciliationMapper.selectList(queryWrapper);

            // 转换为 Excel 格式
            List<Map<String, Object>> excelData = convertToExcelData(dataList);

            EasyExcel.write(filePath, Map.class)
                .sheet("对账单")
                .doWrite(excelData);

            log.info("对账单导出成功：{}, 数量={}", filePath, dataList.size());
            return filePath;

        } catch (Exception e) {
            log.error("对账单导出失败：供应商={}", supplierCode, e);
            throw new RuntimeException("导出失败：" + e.getMessage(), e);
        }
    }

    @Override
    @Async
    public String asyncExportData(String supplierCode, String exportType, 
                                  Map<String, Object> params, String email) {
        String taskId = UUID.randomUUID().toString().replace("-", "");
        
        Map<String, Object> status = new HashMap<>();
        status.put("taskId", taskId);
        status.put("status", "PROCESSING");
        status.put("progress", 0);
        status.put("createTime", DateUtils.getNowDate());
        status.put("email", email);
        
        TASK_STATUS_CACHE.put(taskId, status);

        try {
            String filePath = null;
            
            switch (exportType) {
                case "ORDER":
                    filePath = exportOrderListToExcel(supplierCode, params);
                    break;
                case "DELIVERY":
                    filePath = exportDeliveryListToExcel(supplierCode, params);
                    break;
                case "RECONCILE":
                    filePath = exportReconciliationListToExcel(supplierCode, params);
                    break;
                default:
                    throw new IllegalArgumentException("未知的导出类型：" + exportType);
            }

            // 更新任务状态
            status.put("status", "COMPLETED");
            status.put("progress", 100);
            status.put("filePath", filePath);
            status.put("completeTime", DateUtils.getNowDate());

            // TODO: 发送邮件通知
            if (email != null && !email.isEmpty()) {
                log.info("导出完成，准备发送邮件通知到：{}", email);
            }

            log.info("异步导出完成：任务 ID={}, 文件={}", taskId, filePath);

        } catch (Exception e) {
            log.error("异步导出失败：任务 ID={}", taskId, e);
            status.put("status", "FAILED");
            status.put("error", e.getMessage());
        }

        return taskId;
    }

    @Override
    public Map<String, Object> getExportTaskStatus(String taskId) {
        return TASK_STATUS_CACHE.get(taskId);
    }

    @Override
    public byte[] downloadExportFile(String taskId) {
        Map<String, Object> status = TASK_STATUS_CACHE.get(taskId);
        if (status == null || !"COMPLETED".equals(status.get("status"))) {
            throw new RuntimeException("任务未完成或不存在：" + taskId);
        }

        String filePath = (String) status.get("filePath");
        File file = new File(filePath);
        
        if (!file.exists()) {
            throw new RuntimeException("文件不存在：" + filePath);
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            fis.read(data);
            return data;
        } catch (IOException e) {
            log.error("文件下载失败：任务 ID={}", taskId, e);
            throw new RuntimeException("下载失败：" + e.getMessage(), e);
        }
    }

    @Override
    public void cleanupExpiredFiles(int days) {
        log.info("开始清理过期导出文件，保留天数：{}", days);
        
        File dir = new File(EXPORT_DIR);
        if (!dir.exists() || !dir.isDirectory()) {
            return;
        }

        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        long expireTime = days * 24 * 60 * 60 * 1000L;
        int deletedCount = 0;

        for (File file : files) {
            if (file.isFile() && (currentTime - file.lastModified()) > expireTime) {
                if (file.delete()) {
                    deletedCount++;
                    log.debug("删除过期文件：{}", file.getAbsolutePath());
                }
            }
        }

        log.info("清理完成，共删除 {} 个文件", deletedCount);
    }

    /**
     * 转换为 Excel 数据格式
     */
    private <T> List<Map<String, Object>> convertToExcelData(List<T> dataList) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (T obj : dataList) {
            if (obj instanceof Map) {
                result.add((Map<String, Object>) obj);
            } else {
                // 对象转 Map
                Map<String, Object> map = new HashMap<>();
                // TODO: 使用反射转换对象属性
                result.add(map);
            }
        }
        return result;
    }
}
