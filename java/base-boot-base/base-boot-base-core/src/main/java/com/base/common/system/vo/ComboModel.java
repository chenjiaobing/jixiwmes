package com.base.common.system.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 下拉框/选择器 通用数据模型
 * 用于：前端下拉框、人员选择器、文档管理表格、角色选择等
 *
 * @author base-boot
 * @date 2025-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ComboModel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 选项ID（主键/编码）
     */
    private String id;

    /**
     * 选项显示标题（名称/标签）
     */
    private String title;

    /**
     * 是否默认选中（用于文档管理、表单表格）
     */
    private boolean checked;

    /**
     * 用户账号（文档管理/用户选择器专用）
     */
    private String username;

    /**
     * 用户邮箱（用户选择器专用）
     */
    private String email;

    /**
     * 角色编码（角色选择专用）
     */
    private String roleCode;

    public ComboModel() {

    }

    /**
     * 构造函数（用于快速创建下拉选项）
     *
     * @param id       选项ID
     * @param title    选项标题
     * @param checked  是否选中
     * @param username 用户账号
     */
    public ComboModel(String id, String title, boolean checked, String username) {
        this.id = id;
        this.title = title;
        this.checked = false;
        this.username = username;
    }
}