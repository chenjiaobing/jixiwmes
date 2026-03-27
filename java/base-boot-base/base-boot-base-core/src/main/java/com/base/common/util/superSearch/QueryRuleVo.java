package com.base.common.util.superSearch;

import lombok.Data;

/**
 * 查询规则参数对象
 * 用于接收前端传递的动态查询条件
 *
 * @author base-boot
 */
@Data
public class QueryRuleVo {

	/**
	 * 数据库字段名
	 */
	private String field;

	/**
	 * 查询规则（=、>、<、like 等）
	 * 对应 QueryRuleEnum 中的 value
	 */
	private String rule;

	/**
	 * 查询值
	 */
	private String val;
}