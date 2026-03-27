package com.base.common.aspect.annotation;

import com.base.common.constant.CommonConstant;
import com.base.common.constant.enums.ModuleType;

import java.lang.annotation.*;

/**
 * 【系统日志注解】
 * 作用：标记Controller/方法，AOP切面自动记录系统操作日志
 * 支持：操作日志、登录日志、定时任务日志
 *
 * @author base-boot
 * @email baseos@163.com
 * @date 2019年1月14日
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AutoLog {

	/**
	 * 日志描述内容
	 * 示例：用户管理-查询用户列表、部门管理-新增部门
	 */
	String value() default "";

	/**
	 * 日志类型
	 * 0：操作日志（默认）
	 * 1：登录日志
	 * 2：定时任务日志
	 */
	int logType() default CommonConstant.LOG_TYPE_2;

	/**
	 * 操作类型
	 * 1：查询
	 * 2：添加
	 * 3：修改
	 * 4：删除
	 */
	int operateType() default 0;

	/**
	 * 所属模块类型（默认通用模块）
	 */
	ModuleType module() default ModuleType.COMMON;

}