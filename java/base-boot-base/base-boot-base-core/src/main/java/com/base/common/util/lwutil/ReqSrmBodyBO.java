package com.base.common.util.lwutil;

import lombok.Data;

/**
 * SRM 接口请求体 BO
 * 功能：封装 SRM 接口调用的请求体数据
 *
 * @author base-boot
 */
@Data
public class ReqSrmBodyBO {

    /**
     * 业务数据（单据头+行项目）
     */
    private ReqSrmDataBO data;

    /**
     * 业务账号/客户编码
     */
    private String busAccount;

    /**
     * 简化标识（0-否 1-是）
     */
    private String simpleFlag;

    /**
     * 接口编码（如 saveQualityCheck 等）
     */
    private String interfaceCode;
}