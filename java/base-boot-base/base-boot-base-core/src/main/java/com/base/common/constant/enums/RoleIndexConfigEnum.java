package com.base.common.constant.enums;

/**
 * 角色首页自定义配置枚举
 * 通过角色编码匹配对应的首页组件路径
 */
public enum RoleIndexConfigEnum {

    /**
     * 管理员
     */
    ADMIN("admin1", "dashboard/Analysis2"),
    /**
     * 测试角色
     */
    TEST("test", "dashboard/Analysis"),
    /**
     * HR角色
     */
    HR("hr", "dashboard/Analysis1");

    /**
     * 角色编码
     */
    private final String roleCode;
    /**
     * 首页组件路径
     */
    private final String componentUrl;

    RoleIndexConfigEnum(String roleCode, String componentUrl) {
        this.roleCode = roleCode;
        this.componentUrl = componentUrl;
    }

    /**
     * 根据角色编码获取枚举
     */
    public static RoleIndexConfigEnum getEnumByCode(String roleCode) {
        for (RoleIndexConfigEnum e : values()) {
            if (e.roleCode.equals(roleCode)) {
                return e;
            }
        }
        return null;
    }

    /**
     * 根据角色编码获取首页组件路径
     */
    public static String getIndexByCode(String roleCode) {
        RoleIndexConfigEnum e = getEnumByCode(roleCode);
        return e == null ? null : e.componentUrl;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public String getComponentUrl() {
        return componentUrl;
    }
}