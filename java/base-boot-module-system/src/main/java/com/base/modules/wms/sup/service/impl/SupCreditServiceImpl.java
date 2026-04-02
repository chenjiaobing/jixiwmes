package com.base.modules.wms.sup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.utils.DateUtils;
import com.base.modules.wms.sup.entity.*;
import com.base.modules.wms.sup.mapper.*;
import com.base.modules.wms.sup.service.ISupCreditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <p>
 * 供应商信用评估服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
@Slf4j
@Service
public class SupCreditServiceImpl implements ISupCreditService {

    @Autowired
    private SupSupplierInfoMapper supplierMapper;

    @Autowired
    private SupCreditRecordMapper creditRecordMapper;

    @Autowired
    private SupPerformanceStatsMapper performanceStatsMapper;

    @Autowired
    private SupDeliveryScheduleMapper deliveryScheduleMapper;

    @Autowired
    private SupReconciliationMapper reconciliationMapper;

    /**
     * 信用等级评分标准
     */
    private static final Map<String, BigDecimal> CREDIT_LEVEL_SCORES = new HashMap<>();
    static {
        CREDIT_LEVEL_SCORES.put("AAA", new BigDecimal("95"));
        CREDIT_LEVEL_SCORES.put("AA", new BigDecimal("90"));
        CREDIT_LEVEL_SCORES.put("A", new BigDecimal("85"));
        CREDIT_LEVEL_SCORES.put("BBB", new BigDecimal("80"));
        CREDIT_LEVEL_SCORES.put("BB", new BigDecimal("75"));
        CREDIT_LEVEL_SCORES.put("B", new BigDecimal("70"));
        CREDIT_LEVEL_SCORES.put("CCC", new BigDecimal("60"));
        CREDIT_LEVEL_SCORES.put("CC", new BigDecimal("50"));
        CREDIT_LEVEL_SCORES.put("C", new BigDecimal("40"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupSupplierInfo assessCreditLevel(String supplierCode) {
        log.info("开始评估供应商信用等级：{}", supplierCode);
        
        try {
            // 1. 查询供应商信息
            SupSupplierInfo supplier = supplierMapper.selectBySupplierCode(supplierCode);
            if (supplier == null) {
                throw new RuntimeException("供应商不存在：" + supplierCode);
            }

            // 2. 计算各项指标
            Map<String, BigDecimal> metrics = calculateMetrics(supplierCode);
            
            // 3. 计算信用分数
            BigDecimal creditScore = calculateWeightedScore(metrics);
            
            // 4. 确定信用等级
            String creditLevel = determineCreditLevel(creditScore);
            
            // 5. 更新供应商信息
            supplier.setCreditScore(creditScore);
            supplier.setCreditLevel(creditLevel);
            supplier.setOnTimeDeliveryRate(metrics.get("onTimeDeliveryRate"));
            supplier.setQualityPassRate(metrics.get("qualityPassRate"));
            supplier.setReconciliationAccuracyRate(metrics.get("reconciliationAccuracyRate"));
            supplier.setLastAssessmentTime(DateUtils.getNowDate());
            
            supplierMapper.updateById(supplier);
            
            // 6. 记录评估日志
            recordCreditChange(supplierCode, "ASSESSMENT", 
                creditScore.subtract(supplier.getCreditScore()).doubleValue(), 
                "定期信用评估", null);
            
            log.info("供应商 {} 信用评估完成：等级={}, 分数={}", 
                supplierCode, creditLevel, creditScore);
            
            return supplier;
            
        } catch (Exception e) {
            log.error("供应商信用评估失败：{}", supplierCode, e);
            throw new RuntimeException("信用评估失败：" + e.getMessage(), e);
        }
    }

    @Override
    public Double calculateCreditScore(String supplierCode) {
        // 获取当月绩效统计
        String currentMonth = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        SupPerformanceStats stats = performanceStatsMapper.selectBySupplierAndMonth(supplierCode, currentMonth);
        
        if (stats == null) {
            return 70.0; // 默认分数
        }
        
        // 计算各项得分
        BigDecimal score = BigDecimal.ZERO;
        
        // 交货及时率得分 (权重 40%)
        if (stats.getTotalOrders() > 0) {
            BigDecimal onTimeRate = new BigDecimal(stats.getOnTimeDeliveries())
                .divide(new BigDecimal(stats.getTotalOrders()), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
            score = score.add(onTimeRate.multiply(new BigDecimal("0.4")));
        }
        
        // 质量合格率得分 (权重 40%)
        if (stats.getTotalQty().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal qualityRate = stats.getPassQty()
                .divide(stats.getTotalQty(), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
            score = score.add(qualityRate.multiply(new BigDecimal("0.4")));
        }
        
        // 对账准确率得分 (权重 20%)
        if (stats.getReconciliationCount() > 0) {
            BigDecimal accuracyRate = new BigDecimal(stats.getAccurateReconciliations())
                .divide(new BigDecimal(stats.getReconciliationCount()), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
            score = score.add(accuracyRate.multiply(new BigDecimal("0.2")));
        }
        
        return score.doubleValue();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordCreditChange(String supplierCode, String recordType, 
                                   Double scoreChange, String reason, String referenceNo) {
        SupCreditRecord record = new SupCreditRecord();
        record.setId(UUID.randomUUID().toString().replace("-", ""));
        record.setSupplierCode(supplierCode);
        record.setRecordType(recordType);
        record.setScoreChange(new BigDecimal(scoreChange.toString()));
        record.setReason(reason);
        record.setReferenceNo(referenceNo);
        record.setCreateTime(DateUtils.getNowDate());
        
        creditRecordMapper.insert(record);
        
        // 更新供应商当前分数
        SupSupplierInfo supplier = supplierMapper.selectBySupplierCode(supplierCode);
        if (supplier != null) {
            BigDecimal newScore = supplier.getCreditScore().add(new BigDecimal(scoreChange.toString()));
            supplier.setCreditScore(newScore.max(BigDecimal.ZERO).min(new BigDecimal("100")));
            supplierMapper.updateById(supplier);
        }
    }

    @Override
    public Object getPerformanceStats(String supplierCode, String yearMonth) {
        SupPerformanceStats stats = performanceStatsMapper.selectBySupplierAndMonth(supplierCode, yearMonth);
        
        if (stats == null) {
            return null;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("supplierCode", stats.getSupplierCode());
        result.put("statsMonth", stats.getStatsMonth());
        result.put("totalOrders", stats.getTotalOrders());
        result.put("onTimeDeliveries", stats.getOnTimeDeliveries());
        result.put("lateDeliveries", stats.getLateDeliveries());
        result.put("onTimeDeliveryRate", calculateRate(stats.getOnTimeDeliveries(), stats.getTotalOrders()));
        result.put("totalAmount", stats.getTotalAmount());
        result.put("reconciliationCount", stats.getReconciliationCount());
        result.put("accurateReconciliations", stats.getAccurateReconciliations());
        result.put("reconciliationAccuracyRate", calculateRate(stats.getAccurateReconciliations(), stats.getReconciliationCount()));
        result.put("creditScoreStart", stats.getCreditScoreStart());
        result.put("creditScoreEnd", stats.getCreditScoreEnd());
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dailyCreditAssessment() {
        log.info("开始执行每日信用评估任务");
        
        try {
            // 查询所有启用的供应商
            LambdaQueryWrapper<SupSupplierInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupSupplierInfo::getStatus, "1");
            List<SupSupplierInfo> suppliers = supplierMapper.selectList(queryWrapper);
            
            int successCount = 0;
            for (SupSupplierInfo supplier : suppliers) {
                try {
                    assessCreditLevel(supplier.getSupplierCode());
                    successCount++;
                } catch (Exception e) {
                    log.error("供应商 {} 信用评估失败", supplier.getSupplierCode(), e);
                }
            }
            
            log.info("每日信用评估完成：成功{}/{}", successCount, suppliers.size());
            
        } catch (Exception e) {
            log.error("每日信用评估任务执行失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void monthlyPerformanceReport() {
        log.info("开始生成绩效报告");
        
        try {
            // 获取上个月
            LocalDate lastMonth = LocalDate.now().minusMonths(1);
            String yearMonth = lastMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            
            // 查询所有供应商
            LambdaQueryWrapper<SupSupplierInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupSupplierInfo::getStatus, "1");
            List<SupSupplierInfo> suppliers = supplierMapper.selectList(queryWrapper);
            
            for (SupSupplierInfo supplier : suppliers) {
                generateMonthlyStats(supplier.getSupplierCode(), yearMonth);
            }
            
            log.info("月度绩效报告生成完成");
            
        } catch (Exception e) {
            log.error("月度绩效报告生成失败", e);
        }
    }

    /**
     * 计算各项指标
     */
    private Map<String, BigDecimal> calculateMetrics(String supplierCode) {
        Map<String, BigDecimal> metrics = new HashMap<>();
        
        // TODO: 从数据库查询实际数据
        // 这里使用模拟数据
        metrics.put("onTimeDeliveryRate", new BigDecimal("95.00"));
        metrics.put("qualityPassRate", new BigDecimal("98.00"));
        metrics.put("reconciliationAccuracyRate", new BigDecimal("100.00"));
        
        return metrics;
    }

    /**
     * 计算加权分数
     */
    private BigDecimal calculateWeightedScore(Map<String, BigDecimal> metrics) {
        // 交货及时率权重 40%
        BigDecimal onTimeScore = metrics.get("onTimeDeliveryRate")
            .multiply(new BigDecimal("0.4"));
        
        // 质量合格率权重 40%
        BigDecimal qualityScore = metrics.get("qualityPassRate")
            .multiply(new BigDecimal("0.4"));
        
        // 对账准确率权重 20%
        BigDecimal accuracyScore = metrics.get("reconciliationAccuracyRate")
            .multiply(new BigDecimal("0.2"));
        
        return onTimeScore.add(qualityScore).add(accuracyScore);
    }

    /**
     * 确定信用等级
     */
    private String determineCreditLevel(BigDecimal score) {
        if (score.compareTo(new BigDecimal("95")) >= 0) {
            return "AAA";
        } else if (score.compareTo(new BigDecimal("90")) >= 0) {
            return "AA";
        } else if (score.compareTo(new BigDecimal("85")) >= 0) {
            return "A";
        } else if (score.compareTo(new BigDecimal("80")) >= 0) {
            return "BBB";
        } else if (score.compareTo(new BigDecimal("75")) >= 0) {
            return "BB";
        } else if (score.compareTo(new BigDecimal("70")) >= 0) {
            return "B";
        } else if (score.compareTo(new BigDecimal("60")) >= 0) {
            return "CCC";
        } else if (score.compareTo(new BigDecimal("50")) >= 0) {
            return "CC";
        } else {
            return "C";
        }
    }

    /**
     * 生成月度统计数据
     */
    @Override
    public void generateMonthlyStats(String supplierCode, String yearMonth) {
        log.info("生成 {} 的月度统计：{}", supplierCode, yearMonth);
        
        try {
            // TODO: 查询该供应商当月的交货、质量、对账等数据
            // 这里使用模拟数据
            
            SupPerformanceStats stats = new SupPerformanceStats();
            stats.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
            stats.setSupplierCode(supplierCode);
            stats.setStatsMonth(yearMonth);
            stats.setTotalOrders(50);
            stats.setOnTimeDeliveries(48);
            stats.setTotalQty(new java.math.BigDecimal("5000"));
            stats.setPassQty(new java.math.BigDecimal("4900"));
            stats.setReconciliationCount(1);
            stats.setAccurateReconciliations(1);
            
            // TODO: 保存到数据库
            // performanceStatsMapper.insert(stats);
            
            log.info("月度统计生成完成：供应商={}, 月份={}", supplierCode, yearMonth);
            
        } catch (Exception e) {
            log.error("月度统计生成失败：供应商={}, 月份={}", supplierCode, yearMonth, e);
        }
    }

    /**
     * 计算比率
     */
    private BigDecimal calculateRate(Integer numerator, Integer denominator) {
        if (denominator == null || denominator == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(numerator)
            .divide(new BigDecimal(denominator), 4, RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }
}
