package com.base.common.util.superSearch;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * 查询条件解析工具类
 * 根据查询规则自动向 QueryWrapper 中追加查询条件
 *
 * @author base-boot
 * @date 2019-02-14
 */
public class ObjectParseUtil {

	/**
	 * 根据查询规则，向 QueryWrapper 追加查询条件
	 *
	 * @param queryWrapper 查询对象
	 * @param name         数据库字段名
	 * @param rule         查询规则（=、>、<、like 等）
	 * @param value        查询值
	 */
	public static void addCriteria(QueryWrapper<?> queryWrapper, String name, QueryRuleEnum rule, Object value) {
		if (value == null || rule == null) {
			return;
		}
		switch (rule) {
			case GT:
				queryWrapper.gt(name, value);
				break;
			case GE:
				queryWrapper.ge(name, value);
				break;
			case LT:
				queryWrapper.lt(name, value);
				break;
			case LE:
				queryWrapper.le(name, value);
				break;
			case EQ:
				queryWrapper.eq(name, value);
				break;
			case NE:
				queryWrapper.ne(name, value);
				break;
			case IN:
				queryWrapper.in(name, (Object[]) value);
				break;
			case LIKE:
				queryWrapper.like(name, value);
				break;
			case LEFT_LIKE:
				queryWrapper.likeLeft(name, value);
				break;
			case RIGHT_LIKE:
				queryWrapper.likeRight(name, value);
				break;
			default:
				break;
		}
	}
}