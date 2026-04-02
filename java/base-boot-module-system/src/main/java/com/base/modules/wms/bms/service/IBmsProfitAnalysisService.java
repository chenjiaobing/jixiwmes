package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsProfitAnalysis;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 毛利分析 Service 接口
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
public interface IBmsProfitAnalysisService extends IService<BmsProfitAnalysis> {

    /**
     * 计算销售订单毛利
     * @param saleNo 销售订单号
     * @param saleDate 销售日期
     * @return 毛利分析实体
     */
    BmsProfitAnalysis calculateGrossProfit(String saleNo, Date saleDate);

    /**
     * 查询某期间的毛利分析
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 毛利分析列表
     */
    List<BmsProfitAnalysis> listByPeriod(Date startDate, Date endDate);

    /**
     * 查询客户毛利汇总
     * @param customerCode 客户代码
     * @param profitMonth 利润月份
     * @return 汇总数据（收入、成本、毛利、毛利率）
     */
    Map<String, Object> summarizeByCustomer(String customerCode, String profitMonth);

    /**
     * 查询产品毛利汇总
     * @param materialCode 物料编号
     * @param profitMonth 利润月份
     * @return 汇总数据
     */
    Map<String, Object> summarizeByProduct(String materialCode, String profitMonth);
}
