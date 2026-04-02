package com.base.modules.wms.sup.service;

import java.util.Map;

/**
 * <p>
 * ERP 集成服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
public interface IErpIntegrationService {

    /**
     * 同步供应商信息到 ERP
     * @param supplierCode 供应商编码
     * @return 同步结果
     */
    Map<String, Object> syncSupplierToErp(String supplierCode);

    /**
     * 从 ERP 获取供应商信息
     * @param supplierCode 供应商编码
     * @return 供应商信息
     */
    Map<String, Object> getSupplierFromErp(String supplierCode);

    /**
     * 同步采购订单到 ERP
     * @param orderNo 订单号
     * @return 同步结果
     */
    Map<String, Object> syncPurchaseOrderToErp(String orderNo);

    /**
     * 从 ERP 获取发票信息
     * @param invoiceNo 发票号
     * @return 发票信息
     */
    Map<String, Object> getInvoiceFromErp(String invoiceNo);

    /**
     * 同步付款申请到 ERP
     * @param paymentNo 付款申请号
     * @return 同步结果
     */
    Map<String, Object> syncPaymentToErp(String paymentNo);

    /**
     * 定时任务：同步基础数据到 ERP
     */
    void scheduledSyncBasicData();

    /**
     * 定时任务：从 ERP 同步财务数据
     */
    void scheduledSyncFinancialData();
}
