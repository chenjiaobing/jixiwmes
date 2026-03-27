package com.base.common.util;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 浏览器识别工具类
 * 功能：判断浏览器类型、版本、是否移动端、是否IE、获取语言等
 *
 * @author 张代浩
 */
public class BrowserUtils {

	// IE 浏览器标识
	private static final String IE11 = "rv:11.0";
	private static final String IE10 = "MSIE 10.0";
	private static final String IE9 = "MSIE 9.0";
	private static final String IE8 = "MSIE 8.0";
	private static final String IE7 = "MSIE 7.0";
	private static final String IE6 = "MSIE 6.0";

	// 其他浏览器标识
	private static final String MAXTHON = "Maxthon";
	private static final String QQ = "QQBrowser";
	private static final String GREEN = "GreenBrowser";
	private static final String SE360 = "360SE";
	private static final String FIREFOX = "Firefox";
	private static final String OPERA = "Opera";
	private static final String CHROME = "Chrome";
	private static final String SAFARI = "Safari";
	private static final String OTHER = "其它";

	// 语言映射
	private static final Map<String, String> LANG_MAP = new HashMap<>();
	private static final String ZH = "zh";
	private static final String ZH_CN = "zh-cn";
	private static final String EN = "en";
	private static final String EN_US = "en";

	static {
		LANG_MAP.put(ZH, ZH_CN);
		LANG_MAP.put(EN, EN_US);
	}

	/**
	 * 判断是否为IE浏览器
	 */
	public static boolean isIE(HttpServletRequest request) {
		String ua = request.getHeader("USER-AGENT").toLowerCase();
		return ua.contains("msie") || ua.contains("rv:11.0");
	}

	/**
	 * 获取IE浏览器版本
	 */
	public static Double getIEversion(HttpServletRequest request) {
		if (getBrowserType(request, IE11)) {
			return 11.0;
		}
		if (getBrowserType(request, IE10)) {
			return 10.0;
		}
		if (getBrowserType(request, IE9)) {
			return 9.0;
		}
		if (getBrowserType(request, IE8)) {
			return 8.0;
		}
		if (getBrowserType(request, IE7)) {
			return 7.0;
		}
		if (getBrowserType(request, IE6)) {
			return 6.0;
		}
		return 0.0;
	}

	/**
	 * 获取浏览器类型枚举
	 */
	public static BrowserType getBrowserType(HttpServletRequest request) {
		if (getBrowserType(request, IE11)) {
			return BrowserType.IE11;
		}
		if (getBrowserType(request, IE10)) {
			return BrowserType.IE10;
		}
		if (getBrowserType(request, IE9)) {
			return BrowserType.IE9;
		}
		if (getBrowserType(request, IE8)) {
			return BrowserType.IE8;
		}
		if (getBrowserType(request, IE7)) {
			return BrowserType.IE7;
		}
		if (getBrowserType(request, IE6)) {
			return BrowserType.IE6;
		}
		if (getBrowserType(request, FIREFOX)) {
			return BrowserType.Firefox;
		}
		if (getBrowserType(request, SAFARI)) {
			return BrowserType.Safari;
		}
		if (getBrowserType(request, CHROME)) {
			return BrowserType.Chrome;
		}
		if (getBrowserType(request, OPERA)) {
			return BrowserType.Opera;
		}
		if (getBrowserType(request, "Camino")) {
			return BrowserType.Camino;
		}
		return null;
	}

	/**
	 * 内部判断浏览器类型
	 */
	private static boolean getBrowserType(HttpServletRequest request, String browserType) {
		return request.getHeader("USER-AGENT").toLowerCase().contains(browserType);
	}

	/**
	 * 检测浏览器名称
	 */
	public static String checkBrowse(HttpServletRequest request) {
		String userAgent = request.getHeader("USER-AGENT");
		if (regex(OPERA, userAgent)) {
			return OPERA;
		}
		if (regex(CHROME, userAgent)) {
			return CHROME;
		}
		if (regex(FIREFOX, userAgent)) {
			return FIREFOX;
		}
		if (regex(SAFARI, userAgent)) {
			return SAFARI;
		}
		if (regex(SE360, userAgent)) {
			return SE360;
		}
		if (regex(GREEN, userAgent)) {
			return GREEN;
		}
		if (regex(QQ, userAgent)) {
			return QQ;
		}
		if (regex(MAXTHON, userAgent)) {
			return MAXTHON;
		}
		if (regex(IE11, userAgent)) {
			return IE11;
		}
		if (regex(IE10, userAgent)) {
			return IE10;
		}
		if (regex(IE9, userAgent)) {
			return IE9;
		}
		if (regex(IE8, userAgent)) {
			return IE8;
		}
		if (regex(IE7, userAgent)) {
			return IE7;
		}
		if (regex(IE6, userAgent)) {
			return IE6;
		}
		return OTHER;
	}

	/**
	 * 正则匹配
	 */
	public static boolean regex(String regex, String str) {
		Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);
		Matcher matcher = pattern.matcher(str);
		return matcher.find();
	}

	/**
	 * 获取浏览器语言
	 */
	public static String getBrowserLanguage(HttpServletRequest request) {
		String browserLang = request.getLocale().getLanguage();
		return LANG_MAP.getOrDefault(browserLang, EN_US);
	}

	/**
	 * 判断是否为电脑端
	 */
	public static boolean isDesktop(HttpServletRequest request) {
		return !isMobile(request);
	}

	/**
	 * 判断是否为移动端
	 */
	public static boolean isMobile(HttpServletRequest request) {
		String ua = request.getHeader("User-Agent").toLowerCase();
		Pattern pattern = Pattern.compile("(phone|pad|pod|iphone|ipod|ios|ipad|android|mobile|blackberry|iemobile|mqqbrowser|juc|fennec|wosbrowser|browserng|webos|symbian|windows phone)");
		return pattern.matcher(ua).find();
	}
}