package com.base.common.aspect.annotation;

import com.base.common.constant.CommonConstant;
import com.base.common.constant.enums.ModuleType;

import java.lang.annotation.*;

/**
 * 【自动系统日志注解】
 * 作用：标记Controller方法，自动记录操作日志、登录日志、定时任务日志
 * 使用场景：所有需要记录日志的接口方法
 * 配合AOP切面 AutoLogAspect 生效
 *
 * @author base-boot
 * @email baseos@163.com
 * @date 2019年1月14日
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AutoApiLog {

	/**
	 * 日志内容（描述）
	 * 示例：用户登录、新增字典、删除部门
	 */
	String value() default "";

	/**
	 * 请求来源系统
	 */
	String reqSystem() default "";

	/**
	 * 日志类型
	 * 0：操作日志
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
	 * 模块类型
	 * 默认：common 公共模块
	 */
	ModuleType module() default ModuleType.COMMON;

}