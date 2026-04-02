package com.base.modules.wms.bms.mapper;

import com.base.modules.wms.bms.entity.BmsBudget;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 预算管理 Mapper
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Mapper
public interface BmsBudgetMapper extends BaseMapper<BmsBudget> {

    /**
     * 查询部门预算执行率
     * @param deptCode 部门编码
     * @param year 年份
     * @param month 月份
     * @return 执行率
     */
    @Select("SELECT " +
            "CASE WHEN budget_amount > 0 THEN actual_amount / budget_amount * 100 ELSE 0 END AS execution_rate " +
            "FROM bms_budget " +
            "WHERE dept_code = #{deptCode} " +
            "AND budget_year = #{year} " +
            "AND budget_month = #{month} " +
            "AND status = 'ACTIVE'")
    BigDecimal selectExecutionRate(
            @Param("deptCode") String deptCode,
            @Param("year") Integer year,
            @Param("month") Integer month);

    /**
     * 更新实际发生金额（累加）
     * @param budgetId 预算 ID
     * @param amount 增加金额
     * @return 影响行数
     */
    @Update("UPDATE bms_budget SET " +
            "actual_amount = ISNULL(actual_amount, 0) + #{amount}, " +
            "update_time = GETDATE() " +
            "WHERE budget_id = #{budgetId}")
    int updateActualAmountAdd(
            @Param("budgetId") Long budgetId,
            @Param("amount") BigDecimal amount);

    /**
     * 查询预警预算列表
     * @param warningThreshold 预警阈值
     * @return 预警预算列表
     */
    @Select("SELECT * FROM bms_budget " +
            "WHERE status = 'ACTIVE' " +
            "AND actual_amount / budget_amount * 100 >= #{warningThreshold} " +
            "ORDER BY actual_amount / budget_amount DESC")
    List<BmsBudget> selectWarningBudgets(@Param("warningThreshold") BigDecimal warningThreshold);

    /**
     * 查询超预算列表
     * @return 超预算列表
     */
    @Select("SELECT * FROM bms_budget " +
            "WHERE status = 'ACTIVE' " +
            "AND actual_amount > budget_amount " +
            "ORDER BY actual_amount - budget_amount DESC")
    List<BmsBudget> selectOverBudgets();
}
