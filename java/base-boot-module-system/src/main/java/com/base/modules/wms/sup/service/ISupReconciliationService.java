package com.base.modules.wms.sup.service;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商对账管理服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-01
 */
public interface ISupReconciliationService {

    @Transactional(rollbackFor = Exception.class)
    String createReconciliation(String supplierCode, String reconciliationNo,
                                String reconcileMonth, BigDecimal totalAmount);

    @Transactional(rollbackFor = Exception.class)
    boolean confirmReconciliation(String reconciliationId);

    List<Map<String, Object>> queryReconciliationHistory(String supplierCode, String reconcileMonth);

    /**
     * 创建对账单
     * @param supplierCode 供应商编码
     * @param reconciliationNo 对账单号
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param totalAmount 总金额
     * @return 对账单 ID
     */
    String createReconciliation(String supplierCode, String reconciliationNo,
                                 String startDate, String endDate, Double totalAmount);

    /**
     * 确认对账
     * @param reconciliationId 对账单 ID
     * @param confirmBy 确认人
     * @param confirmDate 确认日期
     * @return 是否成功
     */
    boolean confirmReconciliation(String reconciliationId, String confirmBy, String confirmDate);

    /**
     * 查询对账历史
     * @param supplierCode 供应商编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 对账历史记录
     */
    List<Map<String, Object>> queryReconciliationHistory(String supplierCode,
                                                          String startDate, String endDate);

    /**
     * 导出对账报表
     * @param supplierCode 供应商编码
     * @param yearMonth 年月 (yyyy-MM)
     * @return 对账报表数据
     */
    Map<String, Object> exportReconciliationReport(String supplierCode, String yearMonth);

    /**
     * 对账单详情
     * @param reconciliationId 对账单 ID
     * @return 对账单详情
     */
    Map<String, Object> getReconciliationDetail(String reconciliationId);

    /**
     * 取消对账
     * @param reconciliationId 对账单 ID
     * @param cancelReason 取消原因
     * @return 是否成功
     */
    boolean cancelReconciliation(String reconciliationId, String cancelReason);

    @Transactional(rollbackFor = Exception.class)
    boolean cancelReconciliation(String reconciliationId);

    /**
     * 批量生成对账单
     * @param supplierCodes 供应商编码列表
     * @param yearMonth 年月
     * @return 生成的对账单 ID 列表
     */
    List<String> batchGenerateReconciliations(List<String> supplierCodes, String yearMonth);
}
