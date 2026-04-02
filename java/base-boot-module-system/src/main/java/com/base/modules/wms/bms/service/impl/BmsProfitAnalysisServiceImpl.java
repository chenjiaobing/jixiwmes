package com.base.modules.wms.bms.service.impl;

import com.base.modules.wms.bms.entity.BmsProfitAnalysis;
import com.base.modules.wms.bms.mapper.BmsProfitAnalysisMapper;
import com.base.modules.wms.bms.service.IBmsProfitAnalysisService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @Description: 毛利分析 Service 实现
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Service
@Slf4j
public class BmsProfitAnalysisServiceImpl extends ServiceImpl<BmsProfitAnalysisMapper, BmsProfitAnalysis> implements IBmsProfitAnalysisService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BmsProfitAnalysis calculateGrossProfit(String saleNo, Date saleDate) {
        log.info("开始计算销售订单毛利：saleNo={}, date={}", saleNo, saleDate);
        
        // 检查是否已计算
        BmsProfitAnalysis existing = getExistingAnalysis(saleNo, saleDate);
        if (existing != null) {
            log.warn("毛利已计算：{}", saleNo);
            return existing;
        }
        
        // 创建毛利分析记录
        BmsProfitAnalysis analysis = new BmsProfitAnalysis();
        analysis.setSaleNo(saleNo);
        analysis.setSaleDate(saleDate);
        analysis.setProfitMonth(extractProfitMonth(saleDate));
        
        // TODO: 从财务系统获取销售收入
        // TODO: 从 BMS/WMS 获取销售成本
        analysis.setSalesRevenue(BigDecimal.ZERO);
        analysis.setCogsAmount(BigDecimal.ZERO);
        
        // 计算毛利
        BigDecimal grossProfit = analysis.getSalesRevenue().subtract(analysis.getCogsAmount());
        analysis.setGrossProfit(grossProfit);
        
        // 计算毛利率
        if (analysis.getSalesRevenue().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal grossProfitRate = grossProfit.divide(analysis.getSalesRevenue(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            analysis.setGrossProfitRate(grossProfitRate);
        } else {
            analysis.setGrossProfitRate(BigDecimal.ZERO);
        }
        
        this.save(analysis);
        log.info("销售订单毛利计算完成：{}, 毛利率：{}%", saleNo, analysis.getGrossProfitRate());
        
        return analysis;
    }

    @Override
    public List<BmsProfitAnalysis> listByPeriod(Date startDate, Date endDate) {
        log.info("查询期间毛利分析：start={}, end={}", startDate, endDate);
        
        LambdaQueryWrapper<BmsProfitAnalysis> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.between(BmsProfitAnalysis::getSaleDate, startDate, endDate)
                    .orderByDesc(BmsProfitAnalysis::getSaleDate);
        
        return this.list(queryWrapper);
    }

    @Override
    public Map<String, Object> summarizeByCustomer(String customerCode, String profitMonth) {
        log.info("汇总客户毛利：customerCode={}, month={}", customerCode, profitMonth);
        
        // 查询该客户的所有毛利记录
        LambdaQueryWrapper<BmsProfitAnalysis> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsProfitAnalysis::getCustomerCode, customerCode)
                    .eq(BmsProfitAnalysis::getProfitMonth, profitMonth);
        
        List<BmsProfitAnalysis> list = this.list(queryWrapper);
        
        // 汇总计算
        Map<String, Object> result = new HashMap<>();
        result.put("customerCode", customerCode);
        
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCogs = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;
        
        for (BmsProfitAnalysis analysis : list) {
            totalRevenue = totalRevenue.add(analysis.getSalesRevenue());
            totalCogs = totalCogs.add(analysis.getCogsAmount());
            totalProfit = totalProfit.add(analysis.getGrossProfit());
        }
        
        result.put("totalSalesRevenue", totalRevenue);
        result.put("totalCogsAmount", totalCogs);
        result.put("totalGrossProfit", totalProfit);
        
        // 计算平均毛利率
        if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal avgRate = totalProfit.divide(totalRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            result.put("averageGrossProfitRate", avgRate);
        } else {
            result.put("averageGrossProfitRate", BigDecimal.ZERO);
        }
        
        result.put("orderCount", list.size());
        
        return result;
    }

    @Override
    public Map<String, Object> summarizeByProduct(String materialCode, String profitMonth) {
        log.info("汇总产品毛利：materialCode={}, month={}", materialCode, profitMonth);
        
        // 查询该产品的所有毛利记录
        LambdaQueryWrapper<BmsProfitAnalysis> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsProfitAnalysis::getMaterialCode, materialCode)
                    .eq(BmsProfitAnalysis::getProfitMonth, profitMonth);
        
        List<BmsProfitAnalysis> list = this.list(queryWrapper);
        
        // 汇总计算（类似客户汇总）
        Map<String, Object> result = new HashMap<>();
        result.put("materialCode", materialCode);
        
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCogs = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;
        
        for (BmsProfitAnalysis analysis : list) {
            totalRevenue = totalRevenue.add(analysis.getSalesRevenue());
            totalCogs = totalCogs.add(analysis.getCogsAmount());
            totalProfit = totalProfit.add(analysis.getGrossProfit());
        }
        
        result.put("totalSalesRevenue", totalRevenue);
        result.put("totalCogsAmount", totalCogs);
        result.put("totalGrossProfit", totalProfit);
        
        if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal avgRate = totalProfit.divide(totalRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            result.put("averageGrossProfitRate", avgRate);
        } else {
            result.put("averageGrossProfitRate", BigDecimal.ZERO);
        }
        
        result.put("orderCount", list.size());
        
        return result;
    }
    
    /**
     * 检查是否已存在分析记录
     */
    private BmsProfitAnalysis getExistingAnalysis(String saleNo, Date saleDate) {
        LambdaQueryWrapper<BmsProfitAnalysis> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsProfitAnalysis::getSaleNo, saleNo)
                    .eq(BmsProfitAnalysis::getSaleDate, saleDate);
        return this.getOne(queryWrapper);
    }
    
    /**
     * 提取利润月份
     */
    private String extractProfitMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        return String.format("%d-%02d", year, month);
    }
}
