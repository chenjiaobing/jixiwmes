package com.base.modules.entity;

import lombok.Data;

/**
 * 设备状态信息
 */
@Data
public class WmsEquipStatus {

    private String EQUIP_ID; //设备编码

    private String WORK_STATUS; //工作状态 0:未运行, 1:运行, 2:故障

    private String WORK_STATUS_DESC; //工作状态变更描述

    private String UPDATE_TIME; //状态变更时间 yyyyMMddHHmmss

    private String USER_NAME; //状态变更人
}
