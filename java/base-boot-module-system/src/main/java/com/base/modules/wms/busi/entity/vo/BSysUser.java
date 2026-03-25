package com.base.modules.wms.busi.entity.vo;

import lombok.Data;

/**
 * 用户
 */

@Data
public class BSysUser {

    /**
     * 序号
     */
    private int serialNumber;

    /**
     * 用户账号
     */
    private String userName;

    /**
     * 用户名
     */
    private String realName;

    /**
     * 角色
     */
    private String roleName;

}
