package com.base.modules.entity;

import lombok.Data;

/**
 * 子表物料信息
 */
@Data
public class DATALINE{
    /**
     * 故障流水号
     */
    private String FAULT_ID;

    /**
     * 故障编码
     */
    private String FAULT_CODE;

    /**
     * 设备编码
     */
    private String EQUIP_ID;

    /**
     * 故障级别，10:轻微故障,20:一般故障,30:严重故障
     */
    private String FAULT_LEVEL;

    /**
     * 故障描述信息
     */
    private String FAULT_DESC;

    /**
     * 故障发生时间
     */
    private String FAULT_BEGIN_TIME;

    /**
     * 故障解除时间
     */
    private String FAULT_END_TIME;

    //物料编码
    private String ITEM_ID;
    //入库数量（条）
    private String QTY;
    // 已入库量（条）
    private String QTY_OVER;

    // 入库分配流水号
    private String PLAN_NUM;

    // 入库单编号
    private String STORE_IN_NUM;

    // 货位编码
    private String CELL_ID;

    // 货位作业完成后的库存量（条）
    private String QTY_WHSE;

    // 托盘RFID
    private String TRAY_RFID;

    // 作业状态 00:未处理,10:正在处理,20:已处理
    //故障状态，10:未处理,20:已处理,30:不做处理
    private String STATUS;

    // 作业人员
    private String DEAL_USER_ID;

    // 单位
    private String ITEM_UNIT;

    // 数量
    private String ITEM_QTY;
}
