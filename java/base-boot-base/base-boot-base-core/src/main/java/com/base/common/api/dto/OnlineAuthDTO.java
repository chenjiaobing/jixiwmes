package com.base.common.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 【在线表单（Online）权限认证 DTO】
 * 微服务（Cloud）远程调用专用传输对象
 * 用途：online 表单开发、拦截器权限校验、接口权限判断
 *
 * @author base
 */
@Data
public class OnlineAuthDTO implements Serializable {

    private static final long serialVersionUID = 1771827545416418203L;

    /**
     * 当前登录用户账号（username）
     */
    private String username;

    /**
     * 可能的请求地址列表
     * 用于拦截器匹配、权限校验、URL 白名单判断
     */
    private List<String> possibleUrl;

    /**
     * 在线表单（Online）配置的菜单路由地址
     * 用于定位当前表单所属菜单与权限
     */
    private String onlineFormUrl;

    /**
     * 无参构造函数
     * 序列化、反射、框架自动封装必需
     */
    public OnlineAuthDTO() {
    }

    /**
     * 全参构造函数
     *
     * @param username      登录用户账号
     * @param possibleUrl   可能的请求地址集合
     * @param onlineFormUrl 在线表单菜单地址
     */
    public OnlineAuthDTO(String username, List<String> possibleUrl, String onlineFormUrl) {
        this.username = username;
        this.possibleUrl = possibleUrl;
        this.onlineFormUrl = onlineFormUrl;
    }
}