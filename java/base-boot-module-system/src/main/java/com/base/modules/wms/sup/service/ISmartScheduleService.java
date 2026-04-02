package com.base.modules.wms.sup.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 智能排程服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
public interface ISmartScheduleService {

    /**
     * 推荐最优送货时间
     * @param supplierCode 供应商编码
     * @param deliveryDate 期望送货日期
     * @return 推荐的送货时间段
     */
    Map<String, Object> recommendDeliveryTime(String supplierCode, String deliveryDate);

    /**
     * 分析仓库繁忙度
     * @param warehouseCode 仓库编码
     * @param date 日期
     * @return 繁忙度信息
     */
    Map<String, Object> analyzeWarehouseLoad(String warehouseCode, String date);

    /**
     * 获取可用时间段列表
     * @param warehouseCode 仓库编码
     * @param date 日期
     * @return 可用时间段列表
     */
    List<Map<String, Object>> getAvailableTimeSlots(String warehouseCode, String date);

    /**
     * 智能排程算法
     * @param deliveries 送货请求列表
     * @return 排程结果
     */
    Map<String, Object> smartScheduling(List<Map<String, Object>> deliveries);

    /**
     * 预测送货时间 (基于历史数据)
     * @param supplierCode 供应商编码
     * @param MaterialType 货物类型
     * @param quantity 数量
     * @return 预计所需时间 (分钟)
     */
    Integer predictDeliveryTime(String supplierCode, String MaterialType, Integer quantity);
}
