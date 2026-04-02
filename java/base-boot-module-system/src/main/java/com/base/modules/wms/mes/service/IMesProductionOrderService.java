package com.base.modules.wms.mes.service;

import com.base.modules.wms.mes.entity.MesProductionOrder;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: MES 生产工单
 * @Author: jeecg-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
public interface IMesProductionOrderService extends IService<MesProductionOrder> {

    /**
     * 下达生产工单
     * @param orderNo 工单编号
     * @return 是否成功
     */
    boolean releaseOrder(String orderNo);

    /**
     * 开始生产
     * @param orderNo 工单编号
     * @return 是否成功
     */
    boolean startProduction(String orderNo);

    /**
     * 完工汇报
     * @param orderNo 工单编号
     * @param completedQty 完成数量
     * @param rejectQty 不合格数量
     * @return 是否成功
     */
    boolean finishReport(String orderNo, Integer completedQty, Integer rejectQty);

    /**
     * 关闭工单
     * @param orderNo 工单编号
     * @return 是否成功
     */
    boolean closeOrder(String orderNo);

    /**
     * 获取工单进度
     * @param orderNo 工单编号
     * @return 进度信息
     */
    Map<String, Object> getOrderProgress(String orderNo);

    /**
     * 批量创建工单
     * @param orders 工单列表
     * @return 是否成功
     */
    boolean batchCreateOrders(List<MesProductionOrder> orders);
}
