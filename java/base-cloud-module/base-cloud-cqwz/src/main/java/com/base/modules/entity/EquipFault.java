package com.base.modules.entity;

import lombok.Data;

/**
 * 设备故障信息
 */
@Data
public class EquipFault {

    private String FAULT_ID; // 故障流水号

    private String FALT_CODE; // 故障编码

    private String EQUIP_ID; // 设备编码

    private String FAULT_LEVEL; // 故障级别，10:轻微故障,20:一般故障,30:严重故障

    private String FAULT_DESC; // 故障描述信息

    private String FAULT_BEGIN_TIME; // 故障发生时间 格式：yyyyMMddHHmmss

    private String FAULT_END_TIME; // 故障解除时间 格式：yyyyMMddHHmmss

    private String STATUS; // 故障状态，10:未处理,20:已处理,30:不做处理
}
