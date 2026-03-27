package com.base.common.aspect.annotation;

import com.base.common.constant.CommonConstant;
import com.base.common.constant.enums.ModuleType;

import java.lang.annotation.*;

/**
 * 【消息推送日志注解】
 * 作用：标记接口方法，自动记录消息推送相关日志
 * 配合AOP切面自动记录日志（同AutoLog，专用于消息/推送模块）
 *
 * @author base-boot
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PushLog {

    /**
     * 日志描述内容
     * 示例：发送消息通知、推送待办、发送公告
     */
    String value() default "";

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