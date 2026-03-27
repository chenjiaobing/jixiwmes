package com.base.common.system.util;

import org.jeecg.common.system.vo.SysPermissionDataRuleModel;
import org.jeecg.common.system.vo.SysUserCacheInfo;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: BaseDataAutorUtils
 * @Description: 数据权限查询规则容器工具类
 *               用于将数据权限规则、用户信息存储到 request 作用域，供查询时使用
 * @Author: 张代浩
 * @Date: 2012-12-15 下午11:27:39
 */
public class BaseDataAutorUtils {

	/**
	 * 数据权限规则列表在request中的key
	 */
	public static final String MENU_DATA_AUTHOR_RULES = "MENU_DATA_AUTHOR_RULES";

	/**
	 * 数据权限SQL片段在request中的key
	 */
	public static final String MENU_DATA_AUTHOR_RULE_SQL = "MENU_DATA_AUTHOR_RULE_SQL";

	/**
	 * 用户缓存信息在request中的key
	 */
	public static final String SYS_USER_INFO = "SYS_USER_INFO";

	/**
	 * 往请求中设置【数据权限查询条件】（增量添加）
	 *
	 * @param request    请求对象
	 * @param dataRules  数据权限规则集合
	 */
	public static synchronized void installDataSearchConditon(HttpServletRequest request, List<SysPermissionDataRuleModel> dataRules) {
		// 1. 先从request获取已有的数据权限规则列表
		List<SysPermissionDataRuleModel> list = loadDataSearchConditon();
		// 2. 如果不存在，则新建一个集合
		if (list == null) {
			list = new ArrayList<SysPermissionDataRuleModel>();
		}
		// 3. 将新的权限规则追加到集合
        list.addAll(dataRules);
		// 4. 将合并后的集合重新设置到request
		request.setAttribute(MENU_DATA_AUTHOR_RULES, list);
	}

	/**
	 * 从当前请求中获取【数据权限规则列表】
	 *
	 * @return 数据权限规则集合
	 */
	@SuppressWarnings("unchecked")
	public static synchronized List<SysPermissionDataRuleModel> loadDataSearchConditon() {
		return (List<SysPermissionDataRuleModel>) SpringContextUtils.getHttpServletRequest().getAttribute(MENU_DATA_AUTHOR_RULES);
	}

	/**
	 * 从当前请求中获取【数据权限SQL片段】
	 *
	 * @return 拼接好的数据权限SQL
	 */
	public static synchronized String loadDataSearchConditonSQLString() {
		return (String) SpringContextUtils.getHttpServletRequest().getAttribute(MENU_DATA_AUTHOR_RULE_SQL);
	}

	/**
	 * 往请求中设置【数据权限SQL片段】（仅当不存在时设置）
	 *
	 * @param request  请求对象
	 * @param sql      数据权限SQL片段
	 */
	public static synchronized void installDataSearchConditon(HttpServletRequest request, String sql) {
		// 获取已有的SQL
		String ruleSql = loadDataSearchConditonSQLString();
		// 为空时才设置，避免覆盖
		if (!StringUtils.hasText(ruleSql)) {
			request.setAttribute(MENU_DATA_AUTHOR_RULE_SQL, sql);
		}
	}

	/**
	 * 将用户缓存信息存入request
	 *
	 * @param request   请求对象
	 * @param userinfo  用户缓存信息
	 */
	public static synchronized void installUserInfo(HttpServletRequest request, SysUserCacheInfo userinfo) {
		request.setAttribute(SYS_USER_INFO, userinfo);
	}

	/**
	 * 将用户缓存信息存入当前请求（自动获取request）
	 *
	 * @param userinfo  用户缓存信息
	 */
	public static synchronized void installUserInfo(SysUserCacheInfo userinfo) {
		SpringContextUtils.getHttpServletRequest().setAttribute(SYS_USER_INFO, userinfo);
	}

	/**
	 * 从当前请求中获取【用户缓存信息】
	 *
	 * @return 用户信息
	 */
	public static synchronized SysUserCacheInfo loadUserInfo() {
		return (SysUserCacheInfo) SpringContextUtils.getHttpServletRequest().getAttribute(SYS_USER_INFO);
	}
}