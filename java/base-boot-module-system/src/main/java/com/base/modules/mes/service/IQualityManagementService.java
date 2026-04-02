package com.base.modules.mes.service;

import com.base.modules.mes.domain.QualityInspection;

import java.util.List;
import java.util.Map;

/**
 * 质量管理服务接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IQualityManagementService {
    
    /**
     * 创建检验单
     */
    Map<String, Object> createInspection(QualityInspection inspection);
    
    /**
     * 执行检验
     */
    Map<String, Object> performInspection(Long inspectionId, QualityInspection inspectionData);
    
    /**
     * 审核检验单
     */
    Map<String, Object> approveInspection(Long inspectionId, String approvalResult, String remark);
    
    /**
     * 获取检验单详情
     */
    QualityInspection getInspectionDetail(Long inspectionId);
    
    /**
     * 获取工单待检验列表
     */
    List<QualityInspection> getPendingInspections(Long workorderId);
    
    /**
     * 质量统计分析
     */
    Map<String, Object> qualityStatisticsAnalysis(String startDate, String endDate, Long productId);
    
    /**
     * 不合格品处理
     */
    Map<String, Object> handleUnqualifiedProduct(Long inspectionId, String handlingMethod, String remark);
    
    /**
     * 质量追溯查询
     */
    List<QualityInspection> traceQualityHistory(Long productId, String startDate, String endDate);
}
