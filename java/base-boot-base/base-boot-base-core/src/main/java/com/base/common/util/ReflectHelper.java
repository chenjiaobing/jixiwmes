package com.base.common.util;

import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.Map.Entry;
import java.util.regex.Pattern;

/**
 * 反射工具类
 * 动态调用对象的 getter/setter 方法，实现 Map 与实体类的互相转换、属性获取/设置
 *
 * @author 张代浩
 */
@Slf4j
public class ReflectHelper {

    /**
     * 目标对象的 Class 类型
     */
    private Class<?> cls;

    /**
     * 被反射操作的目标对象
     */
    private final Object obj;

    /**
     * 缓存目标对象的所有 getter 方法（key：属性名小写，value：get 方法）
     */
    private Hashtable<String, Method> getMethods = null;

    /**
     * 缓存目标对象的所有 setter 方法（key：属性名小写，value：set 方法）
     */
    private Hashtable<String, Method> setMethods = null;

    /**
     * 构造方法：传入需要反射操作的实体对象
     *
     * @param o 目标实体对象
     */
    public ReflectHelper(Object o) {
        obj = o;
        // 初始化方法缓存
        initMethods();
    }

    /**
     * 初始化方法：扫描对象的所有方法，提取 getter/setter 并缓存
     * 使用正则匹配 getXXX / setXXX 方法
     */
    public void initMethods() {
        getMethods = new Hashtable<>();
        setMethods = new Hashtable<>();
        cls = obj.getClass();
        Method[] methods = cls.getMethods();

        // 正则匹配 getter 方法：getXxx
        String gs = "get(\\w+)";
        Pattern getPattern = Pattern.compile(gs);
        // 正则匹配 setter 方法：setXxx
        String ss = "set(\\w+)";
        Pattern setPattern = Pattern.compile(ss);

        // 替换规则：去掉 get/set 前缀，剩余部分转小写作为 key
        String replaceRule = "$1";
        String propertyName;

        for (Method method : methods) {
            String methodName = method.getName();
            // 匹配并缓存 getter 方法
            if (Pattern.matches(gs, methodName)) {
                propertyName = getPattern.matcher(methodName).replaceAll(replaceRule).toLowerCase();
                getMethods.put(propertyName, method);
            }
            // 匹配并缓存 setter 方法
            else if (Pattern.matches(ss, methodName)) {
                propertyName = setPattern.matcher(methodName).replaceAll(replaceRule).toLowerCase();
                setMethods.put(propertyName, method);
            }
        }
    }

    /**
     * 调用对象的 setter 方法，为指定属性赋值
     *
     * @param property 属性名（不区分大小写）
     * @param value    要设置的值
     * @return 赋值成功返回 true，失败返回 false
     */
    public boolean setMethodValue(String property, Object value) {
        Method method = setMethods.get(property.toLowerCase());
        if (method != null) {
            try {
                // 反射调用 set 方法
                method.invoke(obj, value);
                return true;
            } catch (Exception ex) {
                log.info("invoke setter on [{}] error: {}", property, ex);
                return false;
            }
        }
        return false;
    }

    /**
     * 调用对象的 getter 方法，获取指定属性的值
     *
     * @param property 属性名（不区分大小写）
     * @return 属性值，获取失败返回 null
     */
    public Object getMethodValue(String property) {
        Object value = null;
        Method method = getMethods.get(property.toLowerCase());
        if (method != null) {
            try {
                // 反射调用 get 方法
                value = method.invoke(obj);
            } catch (Exception ex) {
                log.info("invoke getter on [{}] error: {}", property, ex);
            }
        }
        return value;
    }

    /**
     * 将 Map 中的所有键值对，批量注入到当前对象中
     *
     * @param data 键值对数据（key=属性名，value=属性值）
     * @return 赋值后的目标对象
     */
    public Object setAll(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        for (Entry<String, Object> entry : data.entrySet()) {
            this.setMethodValue(entry.getKey(), entry.getValue());
        }
        return obj;
    }

    /**
     * 静态方法：将 Map 数据批量注入到指定对象中
     *
     * @param obj  目标对象
     * @param data 键值对数据
     * @return 赋值后的对象
     */
    public static Object setAll(Object obj, Map<String, Object> data) {
        ReflectHelper reflectHelper = new ReflectHelper(obj);
        reflectHelper.setAll(data);
        return obj;
    }

    /**
     * 静态方法：根据 Class 创建实例，并将 Map 数据注入到新实例中
     *
     * @param clazz 目标实体类
     * @param data  键值对数据
     * @return 填充后的实体对象
     */
    public static <T> T setAll(Class<T> clazz, Map<String, Object> data) {
        T instance = null;
        try {
            instance = clazz.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return (T) setAll(instance, data);
    }

    /**
     * 将 Map 列表转换为指定实体类的列表
     *
     * @param mapList Map 数据列表
     * @param clazz   目标实体类型
     * @return 实体对象列表
     */
    public static <T> List<T> transList2Entrys(List<Map<String, Object>> mapList, Class<T> clazz) {
        List<T> resultList = new ArrayList<>();
        if (mapList != null && !mapList.isEmpty()) {
            for (Map<String, Object> dataMap : mapList) {
                resultList.add(ReflectHelper.setAll(clazz, dataMap));
            }
        }
        return resultList;
    }

    /**
     * 根据属性名，调用 getter 方法获取属性值
     *
     * @param fieldName 属性名
     * @param obj       目标对象
     * @return 属性值
     */
    public static Object getFieldValueByName(String fieldName, Object obj) {
        try {
            String firstLetter = fieldName.substring(0, 1).toUpperCase();
            String getterMethodName = "get" + firstLetter + fieldName.substring(1);
            Method method = obj.getClass().getMethod(getterMethodName);
            return method.invoke(obj);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 暴力反射：直接获取对象的属性值（绕过 private 限制）
     * 不需要 getter 方法
     *
     * @param fieldName 属性名
     * @param obj       目标对象
     * @return 属性值
     */
    public static Object getFieldVal(String fieldName, Object obj) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            // 取消访问检查，允许访问私有属性
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取对象的所有属性名称（包括私有属性）
     *
     * @param obj 目标对象
     * @return 属性名数组
     */
    public static String[] getFiledName(Object obj) {
        Field[] fields = obj.getClass().getDeclaredFields();
        String[] fieldNames = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            fieldNames[i] = fields[i].getName();
        }
        return fieldNames;
    }

    /**
     * 获取对象所有属性的详细信息：
     * 属性类型、属性名、属性值，封装为 Map 列表返回
     *
     * @param obj 目标对象
     * @return 属性信息列表
     */
    public static List<Map> getFiledsInfo(Object obj) {
        Field[] fields = obj.getClass().getDeclaredFields();
        List<Map> infoList = new ArrayList<>();
        Map<String, Object> infoMap;

        for (Field field : fields) {
            infoMap = new HashMap<>();
            infoMap.put("type", field.getType().toString());
            infoMap.put("name", field.getName());
            infoMap.put("value", getFieldValueByName(field.getName(), obj));
            infoList.add(infoMap);
        }
        return infoList;
    }

    /**
     * 获取对象所有属性的值，返回对象数组
     *
     * @param obj 目标对象
     * @return 属性值数组
     */
    public static Object[] getFiledValues(Object obj) {
        String[] fieldNames = getFiledName(obj);
        Object[] valueArray = new Object[fieldNames.length];
        for (int i = 0; i < fieldNames.length; i++) {
            valueArray[i] = getFieldValueByName(fieldNames[i], obj);
        }
        return valueArray;
    }

}