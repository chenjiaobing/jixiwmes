package com.base.common.aspect.annotation;

import java.lang.annotation.*;

/**
 * 【在线表单请求拦截注解】
 * 功能：JeecgBoot Online 在线开发专用，用于接口权限校验拦截
 * 使用位置：Controller类 / 接口方法
 *
 * @author base-boot
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Documented
public @interface OnlineAuth {

    /**
     * 请求路径关键字（用于匹配权限的唯一标识）
     * 取值规则：在 /code 之前的字符串
     * 示例：online/form 、 demo/test
     */
    String value();

}