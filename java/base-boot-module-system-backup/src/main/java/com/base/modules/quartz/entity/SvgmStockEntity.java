package com.base.modules.quartz.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class SvgmStockEntity {

    /**
     * 供应商/承运商代码
     */
    private String  carrierId;

    /**
     * 供应商/承运商名称
     */
    private String  carrierName;

    /**
     * 供应商仓库代码
     */
    private  String warehouseId;

    /**
     * 供应商仓库名称
     */
    private  String  warehouseName;

    /**
     * 供应商仓库存储区
     */
    private  String   zoneId;

    /**
     * 供应商代码
     */
    private  String  supplierId;

    /**
     * 供应商名称
     */
    private  String  supplierName;

    /**
     * 零件号
     */
    private  String  partId;

    /**
     * 零件名称
     */
    private  String  partName;

    /**
     * 总库存数量
     */
    private int totalParts;

    /**
     * 可用库存数量
     */
    private  int  availableParts;

    /**
     * 不可用库存数量
     */
    private  String frozenParts;

    /**
     * 已分配库存数量
     */
    private String allocatedParts;

    /**
     * 基本单位
     */
    private String  unit;


    /**
     * 日期
     */
    private String  date;

    /**
     * id
     */
    private String  id;

    /**
     * 类型
     */
    private String  type;


    /**
     * 出入库单号
     */
    private  String sheetNo;

    /**
     * 单据类型
     */
    private  String  sheetType;

    /**
     * 出入库方向
     */
    private  String  isIn;

    /**
     * 出入库数量
     */
    private  int  parts;

    /**
     * 出库客户代码
     */
    private  String  targetId;

    /**
     * 出库客户名称
     */
    private  String targetName;
}
