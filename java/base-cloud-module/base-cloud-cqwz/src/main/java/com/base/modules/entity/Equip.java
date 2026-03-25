package com.base.modules.entity;

import lombok.Data;

/**
 * 设备信息
 */
@Data
public class Equip {

    private String DIST_CT_ID; // 物流中心编码

    private String EQUIP_ID; // 设备编码

    private String EQUIP_NAME; // 设备名称

    private String EQUIP_MODEL; // 设备型号

    private String EQUIP_CLASS; // 设备分类

    private String EQUIP_STATUS; // 设备状态 01:启用,02:停用,03:报废,04:闲置
}
