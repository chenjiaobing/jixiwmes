package com.base.modules.wms.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.report.entity.PurchaseOrderExecution;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 采购订单执行统计表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Mapper
public interface PurchaseOrderExecutionMapper extends BaseMapper<PurchaseOrderExecution> {

    /**
     * 查询采购订单执行列表
     * @param params 查询参数
     * @return 采购订单执行列表
     */
    List<PurchaseOrderExecution> selectPurchaseOrderList(@Param("params") Map<String, Object> params);

    /**
     * 统计采购订单执行情况
     * @param params 统计参数
     * @return 统计数据
     */
    List<Map<String, Object>> statisticsPurchaseOrder(@Param("params") Map<String, Object> params);

    /**
     * 查询供应商交货月度汇总
     * @param statsMonth 统计月份
     * @param supplierCode 供应商编码
     * @return 供应商交货月度汇总
     */
    List<Map<String, Object>> selectSupplierMonthlyStats(@Param("statsMonth") String statsMonth,
                                                          @Param("supplierCode") String supplierCode);

    /**
     * 分析供应商交货及时率趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 供应商交货及时率趋势数据
     */
    List<Map<String, Object>> analyzeSupplierDeliveryTrend(@Param("startDate") String startDate,
                                                            @Param("endDate") String endDate);

    /**
     * 统计延迟原因分布
     * @param statsMonth 统计月份
     * @return 延迟原因分布
     */
    List<Map<String, Object>> analyzeDelayReasons(@Param("statsMonth") String statsMonth);
}
