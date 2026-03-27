package com.base.common.system.query;

import java.io.Serializable;

/**
 * 动态查询条件模型
 * <p>
 * 用于接收前端传递的查询参数，配合 QueryGenerator 使用
 *
 * @author base-boot
 */
public class QueryCondition implements Serializable {

	private static final long serialVersionUID = 4740166316629191651L;

	/**
	 * 字段名（Java 属性名）
	 */
	private String field;

	/**
	 * 组件类型（input/select/radio 等）
	 */
	private String type;

	/**
	 * 数据库字段类型
	 * 支持：int、bigDecimal、short、long、float、double、boolean
	 */
	private String dbType;

	/**
	 * 查询规则（eq、ne、like、gt 等）
	 */
	private String rule;

	/**
	 * 查询值
	 */
	private String val;

	// ==================== GETTER / SETTER ====================
	public String getField() {
		return field;
	}

	public void setField(String field) {
		this.field = field;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getDbType() {
		return dbType;
	}

	public void setDbType(String dbType) {
		this.dbType = dbType;
	}

	public String getRule() {
		return rule;
	}

	public void setRule(String rule) {
		this.rule = rule;
	}

	public String getVal() {
		return val;
	}

	public void setVal(String val) {
		this.val = val;
	}

	@Override
	public String toString() {
		if (field == null || field.isEmpty()) {
			return "";
		}
		return field + " " + rule + " " + type + " " + dbType + " " + val;
	}
}