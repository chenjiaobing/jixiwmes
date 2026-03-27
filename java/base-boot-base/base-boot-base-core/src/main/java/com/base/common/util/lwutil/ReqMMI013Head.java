package com.base.common.util.lwutil;

import lombok.Data;

/**
 * SAP 接口 MMI013 请求头参数
 * 功能：物料凭证创建/发货过账 表头信息
 *
 * @author base-boot
 */
@Data
public class ReqMMI013Head {

    /**
     * 过账日期
     */
    private String budat;

    /**
     * 凭证日期
     */
    private String bldat;

    /**
     * 参考编号（外部单据号）
     */
    private String xblnr;

    /**
     * 用户名/操作人
     */
    private String uname;

    /**
     * 凭证抬头文本
     */
    private String bktxt;
}