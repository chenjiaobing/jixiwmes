package com.base.modules.wms.sup.service;

import com.base.modules.wms.sup.entity.SupSupplierInfo;

/**
 * <p>
 * 供应商信用评估服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
public interface ISupCreditService {

    /**
     * 评估供应商信用等级
     * @param supplierCode 供应商编码
     * @return 更新后的供应商信息
     */
    SupSupplierInfo assessCreditLevel(String supplierCode);

    /**
     * 计算信用分数
     * @param supplierCode 供应商编码
     * @return 信用分数 (0-100)
     */
    Double calculateCreditScore(String supplierCode);

    /**
     * 记录信用变化
     * @param supplierCode 供应商编码
     * @param recordType 记录类型
     * @param scoreChange 分数变化
     * @param reason 原因
     * @param referenceNo 关联单号
     */
    void recordCreditChange(String supplierCode, String recordType, 
                           Double scoreChange, String reason, String referenceNo);

    /**
     * 获取供应商绩效统计
     * @param supplierCode 供应商编码
     * @param yearMonth 年月 (yyyy-MM)
     * @return 绩效统计数据
     */
    Object getPerformanceStats(String supplierCode, String yearMonth);

    /**
     * 定时任务：每日评估供应商信用
     */
    void dailyCreditAssessment();

    /**
     * 定时任务：每月生成绩效报告
     */
    void monthlyPerformanceReport();

    /**
     * 生成月度绩效统计
     * @param supplierCode 供应商编码
     * @param yearMonth 年月 (yyyy-MM)
     */
    void generateMonthlyStats(String supplierCode, String yearMonth);
}
