package com.base.common.util;

import org.apache.commons.lang3.StringUtils;

/**
 * 阿里云短信模板枚举
 * 统一管理系统内所有短信模板编码、签名、参数
 *
 * @author base-boot
 */
public enum DySmsEnum {

	/**
	 * 登录短信模板
	 */
	LOGIN_TEMPLATE_CODE("SMS_175435174", "BASE", "code"),

	/**
	 * 忘记密码短信模板
	 */
	FORGET_PASSWORD_TEMPLATE_CODE("SMS_175435174", "BASE", "code"),

	/**
	 * 注册短信模板
	 */
	REGISTER_TEMPLATE_CODE("SMS_175430166", "BASE", "code"),

	/**
	 * 会议通知短信模板
	 * 参数：username,title,minute,time
	 */
	MEET_NOTICE_TEMPLATE_CODE("SMS_201480469", "H5活动之家", "username,title,minute,time"),

	/**
	 * 计划通知短信模板
	 * 参数：username,title,time
	 */
	PLAN_NOTICE_TEMPLATE_CODE("SMS_201470515", "H5活动之家", "username,title,time");

	/**
	 * 短信模板编码
	 */
	private final String templateCode;

	/**
	 * 短信签名
	 */
	private final String signName;

	/**
	 * 短信模板必需参数（多个以逗号分隔）
	 */
	private final String keys;

	DySmsEnum(String templateCode, String signName, String keys) {
		this.templateCode = templateCode;
		this.signName = signName;
		this.keys = keys;
	}

	public String getTemplateCode() {
		return templateCode;
	}

	public String getSignName() {
		return signName;
	}

	public String getKeys() {
		return keys;
	}

	/**
	 * 根据模板编码获取枚举
	 */
	public static DySmsEnum toEnum(String templateCode) {
		if (StringUtils.isEmpty(templateCode)) {
			return null;
		}
		for (DySmsEnum item : DySmsEnum.values()) {
			if (item.getTemplateCode().equals(templateCode)) {
				return item;
			}
		}
		return null;
	}
}