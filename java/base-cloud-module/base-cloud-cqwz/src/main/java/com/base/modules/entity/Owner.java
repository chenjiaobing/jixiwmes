package com.base.modules.entity;

import lombok.Data;

/**
 * 货主信息
 */
@Data
public class Owner {
    private String OWNER_ID; // 货主编码

    private String OWNER_NAME; // 货主名称

    private String OWNER_TYPE; // 货主类型 00:商业,10:工业

    private String IS_MRB; // 是否使用 1：是，0：否
}
