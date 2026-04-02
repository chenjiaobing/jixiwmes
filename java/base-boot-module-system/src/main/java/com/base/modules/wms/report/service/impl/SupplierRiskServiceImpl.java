package com.base.modules.wms.report.service.impl;

import com.base.modules.wms.report.entity.SupplierRiskAssessment;
import com.base.modules.wms.report.mapper.SupplierRiskMapper;
import com.base.modules.wms.report.service.ISupplierRiskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * <p>
 * 供应商风险评估服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Slf4j
@Service
public class SupplierRiskServiceImpl implements ISupplierRiskService {

    @Autowired
    private SupplierRiskMapper supplierRiskMapper;

    /**
     * 风险等级阈值配置
     */
    private static final Map<String, BigDecimal> RISK_THRESHOLDS = new HashMap<>();

    static {
        RISK_THRESHOLDS.put("LOW", new BigDecimal("30"));      // 低风险：< 30 分
        RISK_THRESHOLDS.put("MEDIUM", new BigDecimal("50"));   // 中风险：30-50 分
        RISK_THRESHOLDS.put("HIGH", new BigDecimal("70"));     // 高风险：50-70 分
        RISK_THRESHOLDS.put("CRITICAL", new BigDecimal("70")); // 严重风险：> 70 分
    }

    @Override
    public List<Map<String, Object>> queryRiskIndicatorList(Map<String, Object> params) {
        log.info("查询风险评估指标列表：params={}", params);
        try {
            return supplierRiskMapper.selectRiskIndicatorList(params);
        } catch (Exception e) {
            log.error("查询风险评估指标列表失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> calculateSupplierRiskScore(String supplierCode, String startDate, String endDate) {
        log.info("计算供应商风险评分：supplierCode={}, startDate={}, endDate={}",
                supplierCode, startDate, endDate);

        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 调用 Mapper 计算综合得分
            Map<String, Object> scoreData = supplierRiskMapper.calculateRiskScore(supplierCode, startDate, endDate);

            if (scoreData == null || scoreData.isEmpty()) {
                result.put("success", false);
                result.put("message", "未找到该供应商的绩效数据");
                return result;
            }

            // 2. 提取各维度得分
            BigDecimal qualityScore = getBigDecimalValue(scoreData.get("quality_score"));
            BigDecimal deliveryScore = getBigDecimalValue(scoreData.get("delivery_score"));
            BigDecimal costScore = getBigDecimalValue(scoreData.get("cost_score"));
            BigDecimal serviceScore = getBigDecimalValue(scoreData.get("service_score"));

            // 3. 获取权重配置
            Map<String, Object> weights = getIndicatorWeights();
            BigDecimal qualityWeight = (BigDecimal) weights.get("QUALITY");
            BigDecimal deliveryWeight = (BigDecimal) weights.get("DELIVERY");
            BigDecimal costWeight = (BigDecimal) weights.get("COST");
            BigDecimal serviceWeight = (BigDecimal) weights.get("SERVICE");

            // 4. 计算加权综合得分
            BigDecimal totalScore = qualityScore.multiply(qualityWeight)
                    .add(deliveryScore.multiply(deliveryWeight))
                    .add(costScore.multiply(costWeight))
                    .add(serviceScore.multiply(serviceWeight));

            // 5. 判定风险等级
            String riskLevel = determineRiskLevel(totalScore);
            BigDecimal riskScore = BigDecimal.valueOf(100).subtract(totalScore);

            // 6. 构建评估结果
            String assessmentNo = generateAssessmentNo();

            SupplierRiskAssessment assessment = new SupplierRiskAssessment();
            assessment.setAssessmentNo(assessmentNo);
            assessment.setSupplierCode(supplierCode);
            assessment.setAssessmentDate(LocalDate.now());
            assessment.setAssessmentPeriod("MONTHLY");
            assessment.setTotalScore(totalScore.setScale(2, RoundingMode.HALF_UP));
            assessment.setRiskLevel(riskLevel);
            assessment.setRiskScore(riskScore.setScale(2, RoundingMode.HALF_UP));
            assessment.setQualityScore(qualityScore.setScale(2, RoundingMode.HALF_UP));
            assessment.setDeliveryScore(deliveryScore.setScale(2, RoundingMode.HALF_UP));
            assessment.setCostScore(costScore.setScale(2, RoundingMode.HALF_UP));
            assessment.setServiceScore(serviceScore.setScale(2, RoundingMode.HALF_UP));
            assessment.setStatus("PENDING");

            // 7. 生成改进建议
            String suggestion = generateImprovementSuggestion(qualityScore, deliveryScore, costScore, serviceScore);
            assessment.setImprovementSuggestion(suggestion);

            // 8. 返回结果
            result.put("success", true);
            result.put("assessmentNo", assessmentNo);
            result.put("totalScore", totalScore.setScale(2, RoundingMode.HALF_UP));
            result.put("riskLevel", riskLevel);
            result.put("riskScore", riskScore.setScale(2, RoundingMode.HALF_UP));
            result.put("qualityScore", qualityScore.setScale(2, RoundingMode.HALF_UP));
            result.put("deliveryScore", deliveryScore.setScale(2, RoundingMode.HALF_UP));
            result.put("costScore", costScore.setScale(2, RoundingMode.HALF_UP));
            result.put("serviceScore", serviceScore.setScale(2, RoundingMode.HALF_UP));
            result.put("weights", weights);
            result.put("suggestion", suggestion);
            result.put("message", "风险评估完成");

            log.info("供应商 {} 风险评估完成：总分={}, 风险等级={}",
                    supplierCode, totalScore, riskLevel);

        } catch (Exception e) {
            log.error("计算供应商风险评分失败", e);
            result.put("success", false);
            result.put("message", "计算失败：" + e.getMessage());
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> generateRiskWarning(String supplierCode) {
        log.info("生成供应商风险预警：supplierCode={}", supplierCode);

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("supplierCode", supplierCode);

            List<Map<String, Object>> warnings = supplierRiskMapper.generateRiskWarning(params);

            log.info("生成风险预警 {} 条", warnings.size());

            return warnings;

        } catch (Exception e) {
            log.error("生成风险预警失败", e);
            throw new RuntimeException("生成失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> querySupplierRiskOverview(Map<String, Object> params) {
        log.info("查询供应商风险概览：params={}", params);

        try {
            return supplierRiskMapper.selectSupplierRiskOverview(params);
        } catch (Exception e) {
            log.error("查询供应商风险概览失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage());
        }
    }

    @Override
    public boolean handleRiskWarning(String warningId, String status, String handler, String handlePlan) {
        log.info("处理风险预警：warningId={}, status={}, handler={}", warningId, status, handler);

        try {
            int rows = supplierRiskMapper.updateWarningStatus(warningId, status, handler, handlePlan);

            if (rows > 0) {
                log.info("风险预警处理成功：warningId={}", warningId);
                return true;
            } else {
                log.warn("风险预警处理失败，未找到记录：warningId={}", warningId);
                return false;
            }

        } catch (Exception e) {
            log.error("处理风险预警失败", e);
            throw new RuntimeException("处理失败：" + e.getMessage());
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 获取指标权重配置
     */
    private Map<String, Object> getIndicatorWeights() {
        Map<String, Object> weights = new HashMap<>();
        weights.put("QUALITY", new BigDecimal("0.35"));    // 质量 35%
        weights.put("DELIVERY", new BigDecimal("0.30"));   // 交付 30%
        weights.put("COST", new BigDecimal("0.20"));       // 成本 20%
        weights.put("SERVICE", new BigDecimal("0.15"));    // 服务 15%
        return weights;
    }

    /**
     * 判定风险等级
     */
    private String determineRiskLevel(BigDecimal totalScore) {
        if (totalScore.compareTo(new BigDecimal("90")) >= 0) {
            return "LOW";       // 优秀，低风险
        } else if (totalScore.compareTo(new BigDecimal("80")) >= 0) {
            return "MEDIUM";    // 良好，中风险
        } else if (totalScore.compareTo(new BigDecimal("70")) >= 0) {
            return "HIGH";      // 合格，高风险
        } else {
            return "CRITICAL";  // 不合格，严重风险
        }
    }

    /**
     * 生成评估编号
     */
    private String generateAssessmentNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%03d", new Random().nextInt(1000));
        return "RISK-" + dateStr + "-" + random;
    }

    /**
     * 生成改进建议
     */
    private String generateImprovementSuggestion(BigDecimal quality, BigDecimal delivery,
                                                 BigDecimal cost, BigDecimal service) {
        StringBuilder suggestion = new StringBuilder();

        if (quality.compareTo(new BigDecimal("90")) < 0) {
            suggestion.append("1. 加强质量管理，提高来料合格率；");
        }
        if (delivery.compareTo(new BigDecimal("90")) < 0) {
            suggestion.append("2. 优化生产计划，提升交货及时率；");
        }
        if (cost.compareTo(new BigDecimal("95")) < 0) {
            suggestion.append("3. 控制成本波动，保持价格稳定；");
        }
        if (service.compareTo(new BigDecimal("85")) < 0) {
            suggestion.append("4. 改善服务态度，缩短响应时间；");
        }

        if (suggestion.length() == 0) {
            suggestion.append("表现优秀，继续保持当前水平！");
        }

        return suggestion.toString();
    }

    /**
     * 安全获取 BigDecimal 值
     */
    private BigDecimal getBigDecimalValue(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}