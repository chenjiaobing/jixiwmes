package com.base.modules.wms.sup.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商交货管理服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-01
 */
public interface ISupDeliveryService {

    /**
     * 创建交货计划
     * @param supplierCode 供应商编码
     * @param deliveryNo 交货单号
     * @param planDeliveryDate 计划交货日期
     * @param warehouseCode 仓库编码
     * @return 交货计划 ID
     */
    String createDeliverySchedule(String supplierCode, String deliveryNo, 
                                   String planDeliveryDate, String warehouseCode);

    /**
     * 更新交货状态
     * @param scheduleId 交货计划 ID
     * @param status 新状态
     * @param actualDeliveryDate 实际交货日期
     * @return 是否成功
     */
    boolean updateDeliveryStatus(String scheduleId, String status, String actualDeliveryDate);

    /**
     * 查询交货通知列表
     * @param supplierCode 供应商编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交货通知列表
     */
    List<Map<String, Object>> queryDeliveryNotices(String supplierCode, 
                                                     String startDate, String endDate);

    /**
     * 确认交货
     * @param deliveryNo 交货单号
     * @param actualQty 实际收货数量
     * @param passQty 合格数量
     * @param rejectQty 不合格数量
     * @return 是否成功
     */
    boolean confirmDelivery(String deliveryNo, Integer actualQty, 
                            Integer passQty, Integer rejectQty);

    /**
     * 取消交货计划
     * @param scheduleId 交货计划 ID
     * @param cancelReason 取消原因
     * @return 是否成功
     */
    boolean cancelDeliverySchedule(String scheduleId, String cancelReason);

    /**
     * 查询交货计划详情
     * @param scheduleId 交货计划 ID
     * @return 交货计划详情
     */
    Map<String, Object> getDeliveryScheduleDetail(String scheduleId);

    /**
     * 批量创建交货计划
     * @param schedules 交货计划列表
     * @return 创建的 ID 列表
     */
    List<String> batchCreateDeliverySchedules(List<Map<String, Object>> schedules);
}
