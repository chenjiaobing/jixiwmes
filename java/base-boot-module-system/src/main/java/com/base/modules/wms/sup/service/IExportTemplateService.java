package com.base.modules.wms.sup.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 数据导出服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
public interface IExportTemplateService {

    /**
     * 导出订单列表为 Excel
     * @param supplierCode 供应商编码
     * @param params 查询参数
     * @return Excel 文件路径
     */
    String exportOrderListToExcel(String supplierCode, Map<String, Object> params);

    /**
     * 导出送货通知列表为 Excel
     * @param supplierCode 供应商编码
     * @param params 查询参数
     * @return Excel 文件路径
     */
    String exportDeliveryListToExcel(String supplierCode, Map<String, Object> params);

    /**
     * 导出对账单列表为 Excel
     * @param supplierCode 供应商编码
     * @param params 查询参数
     * @return Excel 文件路径
     */
    String exportReconciliationListToExcel(String supplierCode, Map<String, Object> params);

    /**
     * 异步导出数据
     * @param supplierCode 供应商编码
     * @param exportType 导出类型 (ORDER, DELIVERY, RECONCILE)
     * @param params 查询参数
     * @param email 接收邮箱 (可选)
     * @return 导出任务 ID
     */
    String asyncExportData(String supplierCode, String exportType, 
                          Map<String, Object> params, String email);

    /**
     * 获取导出任务状态
     * @param taskId 任务 ID
     * @return 任务状态信息
     */
    Map<String, Object> getExportTaskStatus(String taskId);

    /**
     * 下载导出文件
     * @param taskId 任务 ID
     * @return 文件字节数组
     */
    byte[] downloadExportFile(String taskId);

    /**
     * 清理过期导出文件
     * @param days 保留天数
     */
    void cleanupExpiredFiles(int days);
}
