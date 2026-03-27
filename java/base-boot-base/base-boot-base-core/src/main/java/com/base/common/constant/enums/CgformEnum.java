package com.base.common.constant.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Online 表单类型枚举（代码生成器使用）
 */
@Getter
public enum CgformEnum {

    /**
     * 单表
     */
    ONE(1, "one", "/jeecg/code-template-online", "default.one", "经典风格"),
    /**
     * 多表
     */
    MANY(2, "many", "/jeecg/code-template-online", "default.onetomany", "经典风格"),
    /**
     * 多表 ERP 风格
     */
    ERP(2, "erp", "/jeecg/code-template-online", "erp.onetomany", "ERP风格"),
    /**
     * 多表 JVXE 风格
     */
    JVXE_TABLE(2, "jvxe", "/jeecg/code-template-online", "jvxe.onetomany", "JVXE风格"),
    /**
     * 多表 内嵌子表风格
     */
    INNER_TABLE(2, "innerTable", "/jeecg/code-template-online", "inner-table.onetomany", "内嵌子表风格"),
    /**
     * 多表 Tab 风格
     */
    TAB(2, "tab", "/jeecg/code-template-online", "tab.onetomany", "Tab风格"),
    /**
     * 树形列表
     */
    TREE(3, "tree", "/jeecg/code-template-online", "default.tree", "树形列表");

    /**
     * 类型 1=单表 2=一对多 3=树
     */
    private final int type;
    /**
     * 编码标识
     */
    private final String code;
    /**
     * 代码生成器模板路径
     */
    private final String templatePath;
    /**
     * 代码生成器子路径
     */
    private final String stylePath;
    /**
     * 模板名称
     */
    private final String note;

    CgformEnum(int type, String code, String templatePath, String stylePath, String note) {
        this.type = type;
        this.code = code;
        this.templatePath = templatePath;
        this.stylePath = stylePath;
        this.note = note;
    }

    /**
     * 根据 code 获取模板路径
     */
    public static String getTemplatePathByConfig(String code) {
        CgformEnum en = getCgformEnumByConfig(code);
        return en == null ? null : en.templatePath;
    }

    /**
     * 根据 code 获取枚举
     */
    public static CgformEnum getCgformEnumByConfig(String code) {
        for (CgformEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }

    /**
     * 根据类型获取模板列表
     */
    public static List<Map<String, Object>> getJspModelList(int type) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (CgformEnum e : values()) {
            if (e.type == type) {
                Map<String, Object> map = new HashMap<>();
                map.put("code", e.code);
                map.put("note", e.note);
                list.add(map);
            }
        }
        return list;
    }

}