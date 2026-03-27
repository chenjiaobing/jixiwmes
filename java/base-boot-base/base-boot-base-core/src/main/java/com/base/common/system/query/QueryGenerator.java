package com.base.common.system.query;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.system.util.BaseDataAutorUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.oConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;
import org.jeecg.common.system.vo.SysPermissionDataRuleModel;
import org.jeecg.common.util.SqlInjectionUtil;

import java.beans.PropertyDescriptor;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class QueryGenerator {
	public static final String SQL_RULES_COLUMN = "SQL_RULES_COLUMN";

	private static final String BEGIN = "_begin";
	private static final String END = "_end";
	private static final String MULTI = "_MultiString";
	private static final String STAR = "*";
	private static final String COMMA = ",";
	public static final String QUERY_COMMA_ESCAPE = "++";
	private static final String NOT_EQUAL = "!";
	private static final String QUERY_SEPARATE_KEYWORD = " ";
	private static final String SUPER_QUERY_PARAMS = "superQueryParams";
	private static final String SUPER_QUERY_MATCH_TYPE = "superQueryMatchType";
	private static final String ORDER_COLUMN = "column";
	private static final String ORDER_TYPE = "order";
	private static final String ORDER_TYPE_ASC = "ASC";

	public static final String LIKE_MYSQL_SPECIAL_CHARS = "_,%";
	private static final ThreadLocal<SimpleDateFormat> local = new ThreadLocal<>();

	private static SimpleDateFormat getTime() {
		SimpleDateFormat time = local.get();
		if (time == null) {
			time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			local.set(time);
		}
		return time;
	}

	public static <T> QueryWrapper<T> initQueryWrapper(T searchObj, Map<String, String[]> parameterMap) {
		long start = System.currentTimeMillis();
		QueryWrapper<T> queryWrapper = new QueryWrapper<>();
		installMybatisPlus(queryWrapper, searchObj, parameterMap);
		log.debug("查询条件构造器初始化完成,耗时:{}毫秒", System.currentTimeMillis() - start);
		return queryWrapper;
	}

	public static void installMybatisPlus(QueryWrapper<?> queryWrapper, Object searchObj, Map<String, String[]> parameterMap) {
		PropertyDescriptor[] origDescriptors = PropertyUtils.getPropertyDescriptors(searchObj);
		Map<String, SysPermissionDataRuleModel> ruleMap = getRuleMap();

		for (String c : ruleMap.keySet()) {
			if (oConvertUtils.isNotEmpty(c) && c.startsWith(SQL_RULES_COLUMN)) {
				queryWrapper.and(i -> i.apply(getSqlRuleValue(ruleMap.get(c).getRuleValue())));
			}
		}

		String name, type, column;
		Map<String, String> fieldColumnMap = new HashMap<>();

		for (PropertyDescriptor origDescriptor : origDescriptors) {
			name = origDescriptor.getName();
			type = origDescriptor.getPropertyType().toString();
			try {
				if (judgedIsUselessField(name) || !PropertyUtils.isReadable(searchObj, name)) {
					continue;
				}

				Object value = PropertyUtils.getSimpleProperty(searchObj, name);
				column = getTableFieldName(searchObj.getClass(), name);
				if (column == null) {
					continue;
				}
				fieldColumnMap.put(name, column);

				if (ruleMap.containsKey(name)) {
					addRuleToQueryWrapper(ruleMap.get(name), column, origDescriptor.getPropertyType(), queryWrapper);
				}

				doIntervalQuery(queryWrapper, parameterMap, type, name, column);

				if (value != null && value.toString().startsWith(COMMA) && value.toString().endsWith(COMMA)) {
					String multiLikeVal = value.toString().replace(",,", COMMA);
					String[] vals = multiLikeVal.substring(1).split(COMMA);
					final String field = oConvertUtils.camelToUnderline(column);
					if (vals.length > 1) {
						queryWrapper.and(j -> {
							j.like(field, vals[0]);
							for (int k = 1; k < vals.length; k++) {
								j.or().like(field, vals[k]);
							}
						});
					} else {
						queryWrapper.and(j -> j.like(field, vals[0]));
					}
				} else {
					QueryRuleEnum rule = convert2Rule(value);
					value = replaceValue(rule, value);
					addEasyQuery(queryWrapper, column, rule, value);
				}

			} catch (Exception e) {
				log.error("查询条件组装异常", e);
			}
		}

		doMultiFieldsOrder(queryWrapper, parameterMap);
		doSuperQuery(queryWrapper, parameterMap, fieldColumnMap);
	}

	private static void doIntervalQuery(QueryWrapper<?> queryWrapper, Map<String, String[]> parameterMap, String type, String filedName, String columnName) throws ParseException {
		String beginValue;
		String endValue;

		if (parameterMap != null && parameterMap.containsKey(filedName + BEGIN)) {
			beginValue = parameterMap.get(filedName + BEGIN)[0].trim();
			addQueryByRule(queryWrapper, columnName, type, beginValue, QueryRuleEnum.GE);
		}
		if (parameterMap != null && parameterMap.containsKey(filedName + END)) {
			endValue = parameterMap.get(filedName + END)[0].trim();
			addQueryByRule(queryWrapper, columnName, type, endValue, QueryRuleEnum.LE);
		}
		if (parameterMap != null && parameterMap.containsKey(filedName + MULTI)) {
			endValue = parameterMap.get(filedName + MULTI)[0].trim();
			addQueryByRule(queryWrapper, columnName.replace(MULTI, ""), type, endValue, QueryRuleEnum.IN);
		}
	}

	public static void doMultiFieldsOrder(QueryWrapper<?> queryWrapper, Map<String, String[]> parameterMap) {
		String column = null;
		String order = null;

		if (parameterMap != null && parameterMap.containsKey(ORDER_COLUMN)) {
			column = parameterMap.get(ORDER_COLUMN)[0];
		}
		if (parameterMap != null && parameterMap.containsKey(ORDER_TYPE)) {
			order = parameterMap.get(ORDER_TYPE)[0];
		}

		log.info("排序规则>>列:{},排序方式:{}", column, order);

		if (oConvertUtils.isNotEmpty(column) && oConvertUtils.isNotEmpty(order)) {
			if (column.endsWith(CommonConstant.DICT_TEXT_SUFFIX)) {
				column = column.substring(0, column.lastIndexOf(CommonConstant.DICT_TEXT_SUFFIX));
			}
			SqlInjectionUtil.filterContent(column);

			if (order.toUpperCase().contains(ORDER_TYPE_ASC)) {
				String[] columnArray = oConvertUtils.camelToUnderline(column).split(",");
				queryWrapper.orderByAsc(Arrays.asList(columnArray));
			} else {
				String[] columnArray = oConvertUtils.camelToUnderline(column).split(",");
				queryWrapper.orderByDesc(Arrays.asList(columnArray));
			}
		}
	}

	public static void doSuperQuery(QueryWrapper<?> queryWrapper, Map<String, String[]> parameterMap, Map<String, String> fieldColumnMap) {
		if (parameterMap == null || !parameterMap.containsKey(SUPER_QUERY_PARAMS)) {
			return;
		}

		String superQueryParams = parameterMap.get(SUPER_QUERY_PARAMS)[0];
		String superQueryMatchType = parameterMap.get(SUPER_QUERY_MATCH_TYPE) != null ? parameterMap.get(SUPER_QUERY_MATCH_TYPE)[0] : MatchTypeEnum.AND.getValue();
		MatchTypeEnum matchType = MatchTypeEnum.getByValue(superQueryMatchType);

		try {
			superQueryParams = URLDecoder.decode(superQueryParams, "UTF-8");
			List<QueryCondition> conditions = JSON.parseArray(superQueryParams, QueryCondition.class);

			if (conditions == null || conditions.isEmpty()) {
				return;
			}

			log.info("高级查询参数-->{}", conditions);
			queryWrapper.and(andWrapper -> {
				for (int i = 0; i < conditions.size(); i++) {
					QueryCondition rule = conditions.get(i);
					if (oConvertUtils.isEmpty(rule.getField()) || oConvertUtils.isEmpty(rule.getRule()) || oConvertUtils.isEmpty(rule.getVal())) {
						continue;
					}

					Object queryValue = rule.getVal();
					if ("date".equals(rule.getType())) {
						queryValue = DateUtils.str2Date(rule.getVal(), DateUtils.date_sdf.get());
					} else if ("datetime".equals(rule.getType())) {
						queryValue = DateUtils.str2Date(rule.getVal(), DateUtils.datetimeFormat.get());
					}

					String dbType = rule.getDbType();
					if (oConvertUtils.isNotEmpty(dbType)) {
						try {
							String valueStr = String.valueOf(queryValue);
							if ("int".equalsIgnoreCase(dbType)) {
								queryValue = Integer.parseInt(valueStr);
							} else if ("bigdecimal".equalsIgnoreCase(dbType)) {
								queryValue = new BigDecimal(valueStr);
							} else if ("short".equalsIgnoreCase(dbType)) {
								queryValue = Short.parseShort(valueStr);
							} else if ("long".equalsIgnoreCase(dbType)) {
								queryValue = Long.parseLong(valueStr);
							} else if ("float".equalsIgnoreCase(dbType)) {
								queryValue = Float.parseFloat(valueStr);
							} else if ("double".equalsIgnoreCase(dbType)) {
								queryValue = Double.parseDouble(valueStr);
							} else if ("boolean".equalsIgnoreCase(dbType)) {
								queryValue = Boolean.parseBoolean(valueStr);
							}
						} catch (Exception e) {
							log.error("高级查询值转换失败", e);
						}
					}

					addEasyQuery(andWrapper, fieldColumnMap.get(rule.getField()), QueryRuleEnum.getByValue(rule.getRule()), queryValue);
					if (MatchTypeEnum.OR == matchType && i < conditions.size() - 1) {
						andWrapper.or();
					}
				}
			});

		} catch (UnsupportedEncodingException e) {
			log.error("高级查询参数转码失败：{}", superQueryParams, e);
		} catch (Exception e) {
			log.error("高级查询拼接失败", e);
		}
	}

	private static QueryRuleEnum convert2Rule(Object value) {
		if (value == null) {
			return QueryRuleEnum.EQ;
		}
		String val = value.toString().trim();
		if (val.isEmpty()) {
			return QueryRuleEnum.EQ;
		}

		QueryRuleEnum rule = null;

		if (val.length() >= 3 && QUERY_SEPARATE_KEYWORD.equals(val.substring(2, 3))) {
			rule = QueryRuleEnum.getByValue(val.substring(0, 2));
		}
		if (rule == null && val.length() >= 2 && QUERY_SEPARATE_KEYWORD.equals(val.substring(1, 2))) {
			rule = QueryRuleEnum.getByValue(val.substring(0, 1));
		}

		if (rule == null && val.contains(STAR)) {
			if (val.startsWith(STAR) && val.endsWith(STAR)) {
				rule = QueryRuleEnum.LIKE;
			} else if (val.startsWith(STAR)) {
				rule = QueryRuleEnum.LEFT_LIKE;
			} else if (val.endsWith(STAR)) {
				rule = QueryRuleEnum.RIGHT_LIKE;
			}
		}

		if (rule == null && val.contains(COMMA)) {
			if (val.contains("yyyy-MM-dd") && val.contains("to_date")) {
				rule = QueryRuleEnum.EQ;
			} else {
				rule = QueryRuleEnum.IN;
			}
		}

		if (rule == null && val.startsWith(NOT_EQUAL)) {
			rule = QueryRuleEnum.NE;
		}
		if (rule == null && val.contains(QUERY_COMMA_ESCAPE)) {
			rule = QueryRuleEnum.EQ_WITH_ADD;
		}

		return rule != null ? rule : QueryRuleEnum.EQ;
	}

	private static Object replaceValue(QueryRuleEnum rule, Object value) {
		if (rule == null || !(value instanceof String)) {
			return value;
		}

		String val = value.toString().trim();
		if (rule == QueryRuleEnum.LIKE) {
			value = specialStrConvert(val.substring(1, val.length() - 1));
		} else if (rule == QueryRuleEnum.LEFT_LIKE || rule == QueryRuleEnum.NE) {
			value = specialStrConvert(val.substring(1));
		} else if (rule == QueryRuleEnum.RIGHT_LIKE) {
			value = specialStrConvert(val.substring(0, val.length() - 1));
		} else if (rule == QueryRuleEnum.IN) {
			value = val.split(",");
		} else if (rule == QueryRuleEnum.EQ_WITH_ADD) {
			value = val.replaceAll("\\+\\+", COMMA);
		} else {
			if (val.startsWith(rule.getValue())) {
				value = val.replaceFirst(rule.getValue(), "").trim();
			} else if (val.startsWith(rule.getCondition() + QUERY_SEPARATE_KEYWORD)) {
				value = val.replaceFirst(rule.getCondition() + QUERY_SEPARATE_KEYWORD, "").trim();
			}
		}
		return value;
	}

	private static void addQueryByRule(QueryWrapper<?> queryWrapper, String name, String type, String value, QueryRuleEnum rule) throws ParseException {
		if (!oConvertUtils.isNotEmpty(value)) {
			return;
		}

		Object temp;
		if (value.contains(COMMA)) {
			addEasyQuery(queryWrapper, name, rule, value);
			return;
		}

		switch (type) {
			case "class java.lang.Integer":
				temp = Integer.parseInt(value);
				break;
			case "class java.math.BigDecimal":
				temp = new BigDecimal(value);
				break;
			case "class java.lang.Short":
				temp = Short.parseShort(value);
				break;
			case "class java.lang.Long":
				temp = Long.parseLong(value);
				break;
			case "class java.lang.Float":
				temp = Float.parseFloat(value);
				break;
			case "class java.lang.Double":
				temp = Double.parseDouble(value);
				break;
			case "class java.util.Date":
				temp = getDateQueryByRule(value, rule);
				break;
			default:
				temp = value;
				break;
		}
		addEasyQuery(queryWrapper, name, rule, temp);
	}

	private static Date getDateQueryByRule(String value, QueryRuleEnum rule) throws ParseException {
		log.info("getDateQueryByRule>>value>{}>>rule>{}", value, rule);
		Date date;

		if (value.length() == 10) {
			if (rule == QueryRuleEnum.GE) {
				date = getTime().parse(value + " 00:00:00");
			} else if (rule == QueryRuleEnum.LE) {
				date = getTime().parse(value + "23:59:59");
			} else {
				date = getTime().parse(value);
			}
		} else {
			date = getTime().parse(value);
		}
		return date;
	}

	private static void addEasyQuery(QueryWrapper<?> queryWrapper, String name, QueryRuleEnum rule, Object value) {
		if (rule == null || !oConvertUtils.isNotEmpty(value)) {
			return;
		}

		name = oConvertUtils.camelToUnderline(name);
		log.info("查询规则-->{} {} {}", name, rule.getValue(), value);

		if (rule == QueryRuleEnum.GT) {
			queryWrapper.gt(name, value);
		} else if (rule == QueryRuleEnum.GE) {
			queryWrapper.ge(name, value);
		} else if (rule == QueryRuleEnum.LT) {
			queryWrapper.lt(name, value);
		} else if (rule == QueryRuleEnum.LE) {
			queryWrapper.le(name, value);
		} else if (rule == QueryRuleEnum.EQ || rule == QueryRuleEnum.EQ_WITH_ADD) {
			queryWrapper.eq(name, value);
		} else if (rule == QueryRuleEnum.NE) {
			queryWrapper.ne(name, value);
		} else if (rule == QueryRuleEnum.IN) {
			if (value instanceof String) {
				queryWrapper.in(name, (Object[]) value.toString().split(","));
			} else if (value.getClass().isArray()) {
				queryWrapper.in(name, (Object[]) value);
			} else {
				queryWrapper.in(name, value);
			}
		} else if (rule == QueryRuleEnum.LIKE) {
			queryWrapper.like(name, value);
		} else if (rule == QueryRuleEnum.LEFT_LIKE) {
			queryWrapper.likeLeft(name, value);
		} else if (rule == QueryRuleEnum.RIGHT_LIKE) {
			queryWrapper.likeRight(name, value);
		}
	}

	private static boolean judgedIsUselessField(String name) {
		return "class".equals(name) || "ids".equals(name) ||
				"page".equals(name) || "rows".equals(name) ||
				"sort".equals(name) || "order".equals(name);
	}

	public static Map<String, SysPermissionDataRuleModel> getRuleMap() {
		Map<String, SysPermissionDataRuleModel> ruleMap = new HashMap<>();
		List<SysPermissionDataRuleModel> list = BaseDataAutorUtils.loadDataSearchConditon();

		if (list != null && !list.isEmpty()) {
			for (SysPermissionDataRuleModel rule : list) {
				String column = rule.getRuleColumn();
				if (QueryRuleEnum.SQL_RULES.getValue().equals(rule.getRuleConditions())) {
					column = SQL_RULES_COLUMN + rule.getId();
				}
				ruleMap.put(column, rule);
			}
		}
		return ruleMap;
	}

	private static void addRuleToQueryWrapper(SysPermissionDataRuleModel dataRule, String name, Class<?> propertyType, QueryWrapper<?> queryWrapper) {
		QueryRuleEnum rule = QueryRuleEnum.getByValue(dataRule.getRuleConditions());
		String ruleValue = dataRule.getRuleValue();

		if (rule == QueryRuleEnum.IN && !String.class.equals(propertyType)) {
			String[] values = ruleValue.split(",");
			List<Object> objs = new ArrayList<>();
			for (String v : values) {
				objs.add(parseNumber(v, propertyType));
			}
			addEasyQuery(queryWrapper, name, rule, objs);
		} else {
			if (String.class.equals(propertyType)) {
				addEasyQuery(queryWrapper, name, rule, convertRuleValue(ruleValue));
			} else if (Date.class.equals(propertyType)) {
				String dateStr = convertRuleValue(ruleValue);
				if (dateStr.length() == 10) {
					addEasyQuery(queryWrapper, name, rule, DateUtils.str2Date(dateStr, DateUtils.date_sdf.get()));
				} else {
					addEasyQuery(queryWrapper, name, rule, DateUtils.str2Date(dateStr, DateUtils.datetimeFormat.get()));
				}
			} else {
				Object val = parseNumber(ruleValue, propertyType);
				addEasyQuery(queryWrapper, name, rule, val);
			}
		}
	}

	private static Object parseNumber(String text, Class<?> targetClass) {
		if (targetClass == Integer.class || targetClass == int.class) {
			return Integer.parseInt(text);
		} else if (targetClass == Long.class || targetClass == long.class) {
			return Long.parseLong(text);
		} else if (targetClass == Short.class || targetClass == short.class) {
			return Short.parseShort(text);
		} else if (targetClass == Float.class || targetClass == float.class) {
			return Float.parseFloat(text);
		} else if (targetClass == Double.class || targetClass == double.class) {
			return Double.parseDouble(text);
		} else if (targetClass == BigDecimal.class) {
			return new BigDecimal(text);
		}
		return text;
	}

	public static String convertRuleValue(String ruleValue) {
        return org.jeecg.common.system.query.QueryGenerator.converRuleValue(ruleValue);
	}

	public static String getSqlRuleValue(String sqlRule) {
		try {
			Set<String> varParams = getSqlRuleParams(sqlRule);
			for (String var : varParams) {
				String tempValue = convertRuleValue(var);
				sqlRule = sqlRule.replace("#{" + var + "}", tempValue);
			}
		} catch (Exception e) {
			log.error("SQL规则解析异常", e);
		}
		return sqlRule;
	}

	public static Set<String> getSqlRuleParams(String sql) {
		Set<String> varParams = new HashSet<>();
		if (oConvertUtils.isEmpty(sql)) {
			return varParams;
		}
		String regex = "#\\{(\\w+)}";
		Pattern p = Pattern.compile(regex);
		Matcher m = p.matcher(sql);
		while (m.find()) {
			varParams.add(m.group(1));
		}
		return varParams;
	}

	private static List<Field> getClassFields(Class<?> clazz) {
		List<Field> list = new ArrayList<>();
		Field[] fields;
		do {
			fields = clazz.getDeclaredFields();
			Collections.addAll(list, fields);
			clazz = clazz.getSuperclass();
		} while (clazz != Object.class && clazz != null);
		return list;
	}

	private static String getTableFieldName(Class<?> clazz, String name) {
		try {
			Field field = null;
			try {
				field = clazz.getDeclaredField(name);
			} catch (NoSuchFieldException e) {
				List<Field> allFields = getClassFields(clazz);
				List<Field> searchFields = allFields.stream().filter(a -> a.getName().equals(name)).collect(Collectors.toList());
				if (!searchFields.isEmpty()) {
					field = searchFields.get(0);
				}
			}

			if (field != null) {
				TableField tableField = field.getAnnotation(TableField.class);
				if (tableField != null) {
					if (!tableField.exist()) {
						return null;
					} else {
						String column = tableField.value();
						if (!column.isEmpty()) {
							return column;
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("获取表字段异常", e);
		}
		return name;
	}

	private static String specialStrConvert(String value) {
		for (String s : LIKE_MYSQL_SPECIAL_CHARS.split(",")) {
			if (value.contains(s)) {
				value = value.replace(s, "\\" + s);
			}
		}
		return value;
	}

    public static String installAuthJdbc() {
		return installAuthJdbc("id");
    }

    private static String installAuthJdbc(String id) {
		return installAuthJdbc(id);
    }
}
