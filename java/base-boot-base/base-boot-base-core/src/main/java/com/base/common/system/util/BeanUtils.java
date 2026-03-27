package com.base.common.system.util;

import org.apache.commons.beanutils.DynaBean;
import org.apache.commons.beanutils.DynaProperty;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.beanutils.PropertyUtilsBean;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

/**
 * @Title: BeanUtils
 * @Description: 自定义对象属性拷贝工具类
 *  1. 支持 Bean → Bean 拷贝
 *  2. 支持 Bean → Map / Map → Bean 拷贝
 *  3. 支持非空拷贝、强制反射赋值
 *  4. 基于 Apache-commons-beanutils 增强
 * @author admin
 * @version 1.0
 */
public class BeanUtils extends PropertyUtilsBean {

    /**
     * 单例实例（用于调用 PropertyUtilsBean 的 setSimpleProperty 等底层方法）
     */
    private static final BeanUtils instance = new BeanUtils();

    /**
     * 获取单例
     */
    public static BeanUtils getInstance() {
        return instance;
    }

    /**
     * 核心属性转换/拷贝方法
     * 支持 DynaBean、Map、普通JavaBean → 目标对象拷贝
     *
     * @param dest 目标对象
     * @param orig 源对象
     */
    private static void convert(Object dest, Object orig) throws IllegalAccessException, InvocationTargetException {
        // 校验目标对象和源对象不能为空
        if (dest == null) {
            throw new IllegalArgumentException("No destination bean specified");
        }
        if (orig == null) {
            throw new IllegalArgumentException("No origin bean specified");
        }

        // 1. 源对象是 DynaBean 类型
        if (orig instanceof DynaBean) {
            DynaProperty[] origDescriptors = ((DynaBean) orig).getDynaClass().getDynaProperties();
            for (DynaProperty origDescriptor : origDescriptors) {
                String name = origDescriptor.getName();
                // 目标对象属性可写才赋值
                if (PropertyUtils.isWriteable(dest, name)) {
                    Object value = ((DynaBean) orig).get(name);
                    try {
                        getInstance().setSimpleProperty(dest, name, value);
                    } catch (Exception e) {
                        // 异常忽略
                    }
                }
            }
        }
        // 2. 源对象是 Map 类型
        else if (orig instanceof Map) {
            for (Object o : ((Map) orig).keySet()) {
                String name = (String) o;
                if (PropertyUtils.isWriteable(dest, name)) {
                    Object value = ((Map) orig).get(name);
                    try {
                        getInstance().setSimpleProperty(dest, name, value);
                    } catch (Exception e) {
                        // 异常忽略
                    }
                }
            }
        }
        // 3. 源对象是普通 JavaBean
        else {
            PropertyDescriptor[] origDescriptors = PropertyUtils.getPropertyDescriptors(orig);
            for (PropertyDescriptor origDescriptor : origDescriptors) {
                String name = origDescriptor.getName();
                // 跳过 class 属性
                if ("class".equals(name)) {
                    continue;
                }
                // 源可读、目标可写才拷贝
                if (PropertyUtils.isReadable(orig, name) && PropertyUtils.isWriteable(dest, name)) {
                    try {
                        Object value = PropertyUtils.getSimpleProperty(orig, name);
                        getInstance().setSimpleProperty(dest, name, value);
                    } catch (Exception e) {
                        // 异常忽略
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // 对外公开方法
    // -------------------------------------------------------------------------

    /**
     * 对象拷贝：源对象非空的值才拷贝到目标对象
     * 常用于：表单更新 → 只覆盖有值的字段，不覆盖 null
     *
     * @param databean 源对象
     * @param tobean   目标对象
     */
    public static void copyBeanNotNull2Bean(Object databean, Object tobean) throws Exception {
        PropertyDescriptor[] origDescriptors = PropertyUtils.getPropertyDescriptors(databean);
        for (PropertyDescriptor origDescriptor : origDescriptors) {
            String name = origDescriptor.getName();
            // 跳过 class 属性
            if ("class".equals(name)) {
                continue;
            }
            // 源可读、目标可写
            if (PropertyUtils.isReadable(databean, name) && PropertyUtils.isWriteable(tobean, name)) {
                try {
                    Object value = PropertyUtils.getSimpleProperty(databean, name);
                    // 【重点】值不为空才拷贝
                    if (value != null) {
                        getInstance().setSimpleProperty(tobean, name, value);
                    }
                } catch (Exception e) {
                    // 忽略异常
                }
            }
        }
    }

    /**
     * 强制获取对象的属性值（无视 private/protected 修饰符）
     *
     * @param obj       目标对象
     * @param fieldName 属性名
     * @return 属性值
     */
    public static Object forceGetFieldValue(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        Object object;
        // 保存原来的访问权限
        boolean accessible = field.isAccessible();
        if (!accessible) {
            // 临时打开访问权限
            field.setAccessible(true);
            object = field.get(obj);
            // 恢复权限
            field.setAccessible(accessible);
            return object;
        }
        object = field.get(obj);
        return object;
    }

    /**
     * 标准 Bean → Bean 拷贝
     * 所有属性全部覆盖（包括 null）
     */
    public static void copyBean2Bean(Object dest, Object orig) throws Exception {
        convert(dest, orig);
    }

    /**
     * Bean → Map 拷贝
     * 属性名 → Map key，属性值 → Map value
     */
    public static void copyBean2Map(Map map, Object bean) {
        PropertyDescriptor[] pds = PropertyUtils.getPropertyDescriptors(bean);
        for (PropertyDescriptor pd : pds) {
            String propname = pd.getName();
            try {
                Object propvalue = PropertyUtils.getSimpleProperty(bean, propname);
                map.put(propname, propvalue);
            } catch (Exception e) {
                // 忽略异常
            }
        }
    }

    /**
     * Map → Bean 拷贝
     * 根据 key 名称匹配 Bean 属性并赋值
     */
    public static void copyMap2Bean(Object bean, Map properties) throws IllegalAccessException, InvocationTargetException {
        if (bean == null || properties == null) {
            return;
        }
        for (Object o : properties.keySet()) {
            String name = (String) o;
            if (name == null) {
                continue;
            }
            Object value = properties.get(name);
            try {
                Class<?> clazz = PropertyUtils.getPropertyType(bean, name);
                if (clazz == null) {
                    continue;
                }
                // 时间类型空值跳过
                String className = clazz.getName();
                if (className.equalsIgnoreCase("java.sql.Timestamp") && (value == null || value.equals(""))) {
                    continue;
                }
                getInstance().setSimpleProperty(bean, name, value);
            } catch (NoSuchMethodException ignored) {
            }
        }
    }

    /**
     * Map → Bean 拷贝（增强版）
     * 1. 自动处理 Date/Timestamp 类型转换
     * 2. null 值跳过不赋值
     * 3. 不自动大写 key
     */
    public static void copyMap2Bean_Nobig(Object bean, Map properties) throws IllegalAccessException, InvocationTargetException {
        if (bean == null || properties == null) {
            return;
        }
        for (Object o : properties.keySet()) {
            String name = (String) o;
            if (name == null) {
                continue;
            }
            Object value = properties.get(name);
            // null 值不赋值
            if (value == null) {
                continue;
            }
            try {
                Class<?> clazz = PropertyUtils.getPropertyType(bean, name);
                if (clazz == null) {
                    continue;
                }
                String className = clazz.getName();
                // 日期类型特殊处理
                if (className.equalsIgnoreCase("java.util.Date") && value instanceof java.sql.Timestamp) {
                    value = new java.util.Date(((java.sql.Timestamp) value).getTime());
                }
                getInstance().setSimpleProperty(bean, name, value);
            } catch (NoSuchMethodException ignored) {
            }
        }
    }

    /**
     * Map → Bean 拷贝（带默认值）
     * String 类型字段为 null 时，使用指定默认值
     */
    public static void copyMap2Bean(Object bean, Map properties, String defaultValue) throws IllegalAccessException, InvocationTargetException {
        if (bean == null || properties == null) {
            return;
        }
        for (Object o : properties.keySet()) {
            String name = (String) o;
            if (name == null) {
                continue;
            }
            Object value = properties.get(name);
            try {
                Class<?> clazz = PropertyUtils.getPropertyType(bean, name);
                if (clazz == null) {
                    continue;
                }
                String className = clazz.getName();
                // 时间类型空值跳过
                if (className.equalsIgnoreCase("java.sql.Timestamp") && (value == null || value.equals(""))) {
                    continue;
                }
                // 字符串空值赋默认值
                if (className.equalsIgnoreCase("java.lang.String") && value == null) {
                    value = defaultValue;
                }
                getInstance().setSimpleProperty(bean, name, value);
            } catch (NoSuchMethodException ignored) {
            }
        }
    }

    public BeanUtils() {
        super();
    }
}