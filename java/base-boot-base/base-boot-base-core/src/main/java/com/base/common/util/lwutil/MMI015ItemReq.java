package com.base.common.util.lwutil;

import lombok.Data;

/**
 * SAP 接口 MMI015 子项请求参数（行项目）
 * 用于：交货单/发货单 明细行参数
 *
 * @author base-boot
 */
@Data
public class MMI015ItemReq {

    /**
     * 行项目号
     */
    private String posnr;

    /**
     * 实际发货数量
     */
    private String lfimg;

    /**
     * 库存地点
     */
    private String lgort;

    /**
     * 批次号
     */
    private String zwmspc;
}