package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.QualityInspection;
import com.base.modules.mes.mapper.QualityInspectionMapper;
import com.base.modules.mes.service.IQualityManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 质量管理服务实现
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class QualityManagementServiceImpl implements IQualityManagementService {
    

    private QualityInspectionMapper qualityInspectionMapper;
    
    /**
     * 创建检验单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createInspection(QualityInspection inspection) {
        log.info("开始创建检验单，工单号：{}", inspection.getWorkorderCode());
        
        try {
            // 1. 生成检验单号
            String inspectionCode = generateInspectionCode();
            inspection.setInspectionCode(inspectionCode);
            
            // 2. 设置默认状态
            inspection.setStatus(0); // 待检验
            
            // 3. 计算合格率（初始为 0）
            inspection.setPassRate(BigDecimal.ZERO);
            
            // 4. 保存到数据库
            qualityInspectionMapper.insertQualityInspection(inspection);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "检验单创建成功");
            result.put("inspectionId", inspection.getInspectionId());
            result.put("inspectionCode", inspectionCode);
            
            return result;
            
        } catch (Exception e) {
            log.error("创建检验单失败", e);
            throw new RuntimeException("创建检验单失败：" + e.getMessage());
        }
    }
    
    /**
     * 执行检验
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> performInspection(Long inspectionId, QualityInspection inspectionData) {
        log.info("开始执行检验，检验单 ID: {}", inspectionId);
        
        try {
            // 1. 查询原检验单
            QualityInspection original = qualityInspectionMapper.selectQualityInspectionById(inspectionId);
            if (original == null) {
                throw new RuntimeException("检验单不存在");
            }
            
            // 2. 更新检验数据
            original.setQuantity(inspectionData.getQuantity());
            original.setQualifiedQuantity(inspectionData.getQualifiedQuantity());
            original.setUnqualifiedQuantity(inspectionData.getUnqualifiedQuantity());
            original.setInspectionResult(inspectionData.getInspectionResult());
            original.setInspectorId(inspectionData.getInspectorId());
            original.setInspectorName(inspectionData.getInspectorName());
            original.setInspectionDate(new Date());
            original.setInspectionRemark(inspectionData.getInspectionRemark());
            original.setDefectDescription(inspectionData.getDefectDescription());
            
            // 3. 计算合格率
            if (inspectionData.getQuantity() != null && inspectionData.getQuantity().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal passRate = inspectionData.getQualifiedQuantity()
                    .divide(inspectionData.getQuantity(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
                original.setPassRate(passRate);
            }
            
            // 4. 更新状态
            original.setStatus(1); // 已检验
            
            // 5. 保存更新
            qualityInspectionMapper.updateQualityInspection(original);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "检验完成");
            result.put("passRate", original.getPassRate());
            result.put("inspectionResult", original.getInspectionResult());
            
            return result;
            
        } catch (Exception e) {
            log.error("执行检验失败", e);
            throw new RuntimeException("执行检验失败：" + e.getMessage());
        }
    }
    
    /**
     * 审核检验单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> approveInspection(Long inspectionId, String approvalResult, String remark) {
        log.info("开始审核检验单，ID: {}", inspectionId);
        
        try {
            QualityInspection inspection = qualityInspectionMapper.selectQualityInspectionById(inspectionId);
            if (inspection == null) {
                throw new RuntimeException("检验单不存在");
            }
            
            if (inspection.getStatus() != 1) {
                throw new RuntimeException("检验单未执行检验，不能审核");
            }
            
            // 更新审核状态
            inspection.setStatus(2); // 已审核
            inspection.setInspectionRemark(remark);
            
            qualityInspectionMapper.updateQualityInspection(inspection);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "审核完成");
            result.put("approvalResult", approvalResult);
            
            return result;
            
        } catch (Exception e) {
            log.error("审核失败", e);
            throw new RuntimeException("审核失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取检验单详情
     */
    @Override
    public QualityInspection getInspectionDetail(Long inspectionId) {
        return qualityInspectionMapper.selectQualityInspectionById(inspectionId);
    }
    
    /**
     * 获取工单待检验列表
     */
    @Override
    public List<QualityInspection> getPendingInspections(Long workorderId) {
        Map<String, Object> params = new HashMap<>();
        params.put("workorderId", workorderId);
        params.put("status", 0); // 待检验
        
        return qualityInspectionMapper.selectQualityInspectionList(params);
    }
    
    /**
     * 质量统计分析
     */
    @Override
    public Map<String, Object> qualityStatisticsAnalysis(String startDate, String endDate, Long productId) {
        log.info("开始质量统计分析，时间范围：{} - {}", startDate, endDate);
        
        Map<String, Object> params = new HashMap<>();
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        params.put("productId", productId);
        
        List<QualityInspection> inspections = qualityInspectionMapper.selectQualityInspectionList(params);
        
        // 统计数据
        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal qualifiedQuantity = BigDecimal.ZERO;
        BigDecimal unqualifiedQuantity = BigDecimal.ZERO;
        int passCount = 0;
        int failCount = 0;
        
        for (QualityInspection inspection : inspections) {
            if (inspection.getQuantity() != null) {
                totalQuantity = totalQuantity.add(inspection.getQuantity());
            }
            if (inspection.getQualifiedQuantity() != null) {
                qualifiedQuantity = qualifiedQuantity.add(inspection.getQualifiedQuantity());
            }
            if (inspection.getUnqualifiedQuantity() != null) {
                unqualifiedQuantity = unqualifiedQuantity.add(inspection.getUnqualifiedQuantity());
            }
            
            if ("PASS".equals(inspection.getInspectionResult())) {
                passCount++;
            } else if ("FAIL".equals(inspection.getInspectionResult())) {
                failCount++;
            }
        }
        
        // 计算合格率
        BigDecimal overallPassRate = BigDecimal.ZERO;
        if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
            overallPassRate = qualifiedQuantity.divide(totalQuantity, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        }
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalQuantity", totalQuantity);
        statistics.put("qualifiedQuantity", qualifiedQuantity);
        statistics.put("unqualifiedQuantity", unqualifiedQuantity);
        statistics.put("overallPassRate", overallPassRate);
        statistics.put("passCount", passCount);
        statistics.put("failCount", failCount);
        statistics.put("inspectionCount", inspections.size());
        
        return statistics;
    }
    
    /**
     * 不合格品处理
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> handleUnqualifiedProduct(Long inspectionId, String handlingMethod, String remark) {
        log.info("处理不合格品，检验单 ID: {}, 处理方式：{}", inspectionId, handlingMethod);
        
        try {
            QualityInspection inspection = qualityInspectionMapper.selectQualityInspectionById(inspectionId);
            if (inspection == null) {
                throw new RuntimeException("检验单不存在");
            }
            
            if (inspection.getInspectionResult() == null || !"FAIL".equals(inspection.getInspectionResult())) {
                throw new RuntimeException("该检验单不是不合格品");
            }
            
            // 更新处理方式
            inspection.setHandlingMethod(handlingMethod);
            inspection.setInspectionRemark(remark);
            
            qualityInspectionMapper.updateQualityInspection(inspection);
            
            // TODO: 根据处理方式触发后续流程
            // - 返工：创建返工工单
            // - 报废：更新库存
            // - 特采：走审批流程
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "处理完成");
            result.put("handlingMethod", handlingMethod);
            
            return result;
            
        } catch (Exception e) {
            log.error("不合格品处理失败", e);
            throw new RuntimeException("不合格品处理失败：" + e.getMessage());
        }
    }
    
    /**
     * 质量追溯查询
     */
    @Override
    public List<QualityInspection> traceQualityHistory(Long productId, String startDate, String endDate) {
        Map<String, Object> params = new HashMap<>();
        params.put("productId", productId);
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        
        return qualityInspectionMapper.selectQualityInspectionList(params);
    }
    
    /**
     * 生成检验单号
     */
    private String generateInspectionCode() {
        String prefix = "QI";
        String dateStr = new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
        String randomStr = String.format("%04d", new Random().nextInt(10000));
        return prefix + dateStr + randomStr;
    }
}
