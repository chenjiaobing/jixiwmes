package com.base.modules.wms.bms.controller;

import com.base.common.api.vo.Result;
import com.base.modules.wms.bms.entity.BmsProfitAnalysis;
import com.base.modules.wms.bms.service.IBmsProfitAnalysisService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 毛利分析控制器
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Api(tags = "毛利分析")
@RestController
@RequestMapping("/bms/api/profit")
@Slf4j
public class BmsProfitController {

    @Autowired
    private IBmsProfitAnalysisService profitService;

    /**
     * 计算销售订单毛利
     */
    @PostMapping("/calculate")
    @ApiOperation("计算销售订单毛利")
    public Result<?> calculateGrossProfit(
            @ApiParam("销售订单号") @RequestParam String saleNo,
            @ApiParam("销售日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date saleDate) {
        
        try {
            log.info("计算毛利：saleNo={}, date={}", saleNo, saleDate);
            
            BmsProfitAnalysis analysis = profitService.calculateGrossProfit(saleNo, saleDate);
            return Result.OK(analysis);
        } catch (Exception e) {
            log.error("计算毛利失败", e);
            return Result.error("计算失败：" + e.getMessage());
        }
    }

    /**
     * 查询期间毛利分析
     */
    @GetMapping("/report")
    @ApiOperation("毛利分析报告")
    public Result<?> profitReport(
            @ApiParam("开始日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @ApiParam("结束日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        
        try {
            log.info("查询毛利分析：start={}, end={}", startDate, endDate);
            
            List<BmsProfitAnalysis> list = profitService.listByPeriod(startDate, endDate);
            return Result.OK(list);
        } catch (Exception e) {
            log.error("查询毛利分析失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 客户毛利汇总
     */
    @GetMapping("/summarize/customer")
    @ApiOperation("客户毛利汇总")
    public Result<?> summarizeByCustomer(
            @ApiParam("客户代码") @RequestParam String customerCode,
            @ApiParam("利润月份") @RequestParam String profitMonth) {
        
        try {
            log.info("汇总客户毛利：customer={}, month={}", customerCode, profitMonth);
            
            Map<String, Object> result = profitService.summarizeByCustomer(customerCode, profitMonth);
            return Result.OK(result);
        } catch (Exception e) {
            log.error("汇总客户毛利失败", e);
            return Result.error("汇总失败：" + e.getMessage());
        }
    }

    /**
     * 产品毛利汇总
     */
    @GetMapping("/summarize/product")
    @ApiOperation("产品毛利汇总")
    public Result<?> summarizeByProduct(
            @ApiParam("物料编号") @RequestParam String materialCode,
            @ApiParam("利润月份") @RequestParam String profitMonth) {
        
        try {
            log.info("汇总产品毛利：materialCode={}, month={}", materialCode, profitMonth);
            
            Map<String, Object> result = profitService.summarizeByProduct(materialCode, profitMonth);
            return Result.OK(result);
        } catch (Exception e) {
            log.error("汇总产品毛利失败", e);
            return Result.error("汇总失败：" + e.getMessage());
        }
    }
}
