package com.base.common.aspect.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 【字典翻译注解】
 * 作用：标记实体类字段，AOP自动进行字典翻译（code → text）
 * 支持：普通字典、表字典
 *
 * @author dangzhenghui
 * @date 2019年03月17日
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Dict {

    /**
     * 字典编码（普通字典专用）
     * 示例：sex, user_status
     */
    String dicCode();

    /**
     * 字典显示文本字段（表字典专用）
     * 示例：name, realname
     */
    String dicText() default "";

    /**
     * 字典表名（表字典专用）
     * 示例：sys_user, sys_dict_item
     */
    String dictTable() default "";
}