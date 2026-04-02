package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsBudget;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * @Description: 预算管理 Service 接口
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
public interface IBmsBudgetService extends IService<BmsBudget> {

    /**
     * 查询预算执行情况
     * @param deptCode 部门编码
     * @param year 年份
     * @param month 月份
     * @return 预算实体
     */
    BmsBudget queryBudget(String deptCode, Integer year, Integer month);

    /**
     * 更新实际发生金额
     * @param budgetId 预算 ID
     * @param actualAmount 实际金额
     * @return 是否成功
     */
    boolean updateActualAmount(Long budgetId, BigDecimal actualAmount);

    /**
     * 检查是否超预算
     * @param deptCode 部门编码
     * @param amount 申请金额
     * @return true=未超预算，false=已超预算
     */
    boolean checkBudget(String deptCode, BigDecimal amount);
}
