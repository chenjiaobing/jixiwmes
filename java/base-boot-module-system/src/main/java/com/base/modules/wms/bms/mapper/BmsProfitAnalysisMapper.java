package com.base.modules.wms.bms.mapper;

import com.base.modules.wms.bms.entity.BmsProfitAnalysis;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 毛利分析 Mapper
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Mapper
public interface BmsProfitAnalysisMapper extends BaseMapper<BmsProfitAnalysis> {

    /**
     * 查询客户毛利汇总
     * @param customerCode 客户代码
     * @param profitMonth 利润月份
     * @return 汇总数据
     */
    @Select("SELECT " +
            "customer_code, " +
            "SUM(sales_revenue) AS total_revenue, " +
            "SUM(cogs_amount) AS total_cogs, " +
            "SUM(gross_profit) AS total_profit, " +
            "CASE WHEN SUM(sales_revenue) > 0 " +
            "THEN SUM(gross_profit) / SUM(sales_revenue) * 100 ELSE 0 END AS avg_profit_rate, " +
            "COUNT(*) AS order_count " +
            "FROM bms_profit_analysis " +
            "WHERE customer_code = #{customerCode} " +
            "AND profit_month = #{profitMonth} " +
            "GROUP BY customer_code")
    Map<String, Object> selectCustomerSummary(
            @Param("customerCode") String customerCode,
            @Param("profitMonth") String profitMonth);

    /**
     * 查询产品毛利汇总
     * @param materialCode 物料编号
     * @param profitMonth 利润月份
     * @return 汇总数据
     */
    @Select("SELECT " +
            "materialCode, " +
            "SUM(sales_revenue) AS total_revenue, " +
            "SUM(cogs_amount) AS total_cogs, " +
            "SUM(gross_profit) AS total_profit, " +
            "CASE WHEN SUM(sales_revenue) > 0 " +
            "THEN SUM(gross_profit) / SUM(sales_revenue) * 100 ELSE 0 END AS avg_profit_rate, " +
            "COUNT(*) AS order_count " +
            "FROM bms_profit_analysis " +
            "WHERE materialCode = #{materialCode} " +
            "AND profit_month = #{profitMonth} " +
            "GROUP BY materialCode")
    Map<String, Object> selectProductSummary(
            @Param("materialCode") String materialCode,
            @Param("profitMonth") String profitMonth);

    /**
     * 查询期间毛利率趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 毛利率趋势数据
     */
    @Select("SELECT " +
            "profit_month, " +
            "SUM(sales_revenue) AS total_revenue, " +
            "SUM(cogs_amount) AS total_cogs, " +
            "SUM(gross_profit) AS total_profit, " +
            "CASE WHEN SUM(sales_revenue) > 0 " +
            "THEN SUM(gross_profit) / SUM(sales_revenue) * 100 ELSE 0 END AS profit_rate " +
            "FROM bms_profit_analysis " +
            "WHERE sale_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY profit_month " +
            "ORDER BY profit_month")
    List<Map<String, Object>> selectProfitTrend(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    /**
     * 查询 Top N 盈利产品
     * @param profitMonth 利润月份
     * @param limit 数量限制
     * @return Top N 产品列表
     */
    @Select("SELECT TOP #{limit} " +
            "materialCode, " +
            "SUM(gross_profit) AS total_profit, " +
            "SUM(sales_revenue) AS total_revenue, " +
            "CASE WHEN SUM(sales_revenue) > 0 " +
            "THEN SUM(gross_profit) / SUM(sales_revenue) * 100 ELSE 0 END AS profit_rate " +
            "FROM bms_profit_analysis " +
            "WHERE profit_month = #{profitMonth} " +
            "GROUP BY materialCode " +
            "ORDER BY total_profit DESC")
    List<Map<String, Object>> selectTopProfitProducts(
            @Param("profitMonth") String profitMonth,
            @Param("limit") Integer limit);

    /**
     * 查询 Top N 盈利客户
     * @param profitMonth 利润月份
     * @param limit 数量限制
     * @return Top N 客户列表
     */
    @Select("SELECT TOP #{limit} " +
            "customer_code, " +
            "SUM(gross_profit) AS total_profit, " +
            "SUM(sales_revenue) AS total_revenue, " +
            "CASE WHEN SUM(sales_revenue) > 0 " +
            "THEN SUM(gross_profit) / SUM(sales_revenue) * 100 ELSE 0 END AS profit_rate " +
            "FROM bms_profit_analysis " +
            "WHERE profit_month = #{profitMonth} " +
            "GROUP BY customer_code " +
            "ORDER BY total_profit DESC")
    List<Map<String, Object>> selectTopProfitCustomers(
            @Param("profitMonth") String profitMonth,
            @Param("limit") Integer limit);
}
