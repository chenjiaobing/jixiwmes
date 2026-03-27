package com.base.common.aspect.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 【数据权限注解】
 * 作用：标记接口方法，AOP切面自动拦截并拼接数据权限SQL
 * 用途：根据用户角色、部门、数据规则，自动过滤查询数据
 *
 * @author taoyan
 * @date 2019年4月11日
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Documented
public @interface PermissionData {

	/**
	 * 备用字段（暂未使用）
	 */
	String value() default "";

	/**
	 * 页面组件路径
	 * 作用：用于匹配【数据权限规则】的唯一标识
	 * 示例：modules/sys/user/userList
	 */
	String pageComponent() default "";

}