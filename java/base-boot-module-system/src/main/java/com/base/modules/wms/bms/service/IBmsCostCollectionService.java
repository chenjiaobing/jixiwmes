package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsCostCollection;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 成本归集 Service 接口
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
public interface IBmsCostCollectionService extends IService<BmsCostCollection> {

    /**
     * 归集工单成本
     * @param workOrderNo 工单号
     * @param collectionDate 归集日期
     * @return 成本归集实体
     */
    BmsCostCollection collectWorkOrderCost(String workOrderNo, Date collectionDate);

    /**
     * 归集订单成本
     * @param saleNo 销售订单号
     * @param collectionDate 归集日期
     * @return 成本归集实体
     */
    BmsCostCollection collectSalesOrderCost(String saleNo, Date collectionDate);

    /**
     * 更新单位成本
     * @param collectionId 归集 ID
     * @param totalCost 总成本
     * @param qty 数量
     * @return 是否成功
     */
    boolean updateUnitCost(Long collectionId, BigDecimal totalCost, BigDecimal qty);

    /**
     * 查询某成本对象的归集记录
     * @param costObjType 成本对象类型
     * @param costObjNo 成本对象编号
     * @return 成本归集列表
     */
    List<BmsCostCollection> listByCostObject(String costObjType, String costObjNo);
}
