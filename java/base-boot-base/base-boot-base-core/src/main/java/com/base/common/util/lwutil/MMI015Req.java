package com.base.common.util.lwutil;

import lombok.Data;

import java.util.List;

/**
 * SAP 接口 MMI015 请求参数实体
 * 功能：交货单发货过账 / 冲销接口
 *
 * @author base-boot
 */
@Data
public class MMI015Req {

    /**
     * 交货单号
     */
    private String vbeln;

    /**
     * 冲销标识
     * D = 冲销
     * 空 = 正常发货
     */
    private String zflag;

    /**
     * 过账日期
     */
    private String budat;

    /**
     * 凭证日期
     */
    private String bldat;

    /**
     * 交货单行项目
     */
    private List<MMI015ItemReq> item;
}