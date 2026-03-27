package com.base.common.util.lwutil;

import lombok.Data;

/**
 * SAP 接口 MMI004 请求参数实体
 * 功能：供应商/业务伙伴数据查询接口参数
 *
 * @author base-boot
 */
@Data
public class MMI004Req {

    /**
     * 查询类型（固定值/业务类型）
     */
    private String zcxlx;

    /**
     * 业务伙伴编码（起始）
     */
    private String begin_partner;

    /**
     * 业务伙伴编码（结束）
     */
    private String end_partner;

    /**
     * 开始日期（格式：YYYYMMDD）
     */
    private String begin_date;

    /**
     * 开始时间（格式：HHMMSS）
     */
    private String begin_time;

    /**
     * 结束日期（格式：YYYYMMDD）
     */
    private String end_date;

    /**
     * 结束时间（格式：HHMMSS）
     */
    private String end_time;
}