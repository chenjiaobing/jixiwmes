package com.base.modules.entity;

import lombok.Data;

/**
 * 库区信息
 */
@Data
public class Area {
    private String AREA_ID; //库区编码

    private String AREA_NAME; //库区名称

    private String AREA_TYPE; //库区类型 00:主存区,10:整件区,20:零条区,30:分拣补货区,40:分拣区,99:残损区

    private String WHSE_ID; //所属仓库编码

    private String IS_MRB; //是否使用 1：是，0：否
}
