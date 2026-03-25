package com.base.modules.wms.busi.entity.vo;

import lombok.Data;

/**
 * 中控
 */
@Data
public class BBTotal {

    /**
     * 最终值
     */
    private String value;

    /**
     * 来料总任务
     */
    private int llzrw;

    /**
     * 来料已完成
     */
    private int llywc;

    /**
     * 来料未完成
     */
    private int llwwc;

    /**
     * 来料异常(暂用删除标识为1的)
     */
    private int llyc;

    /**
     * 来料
     */
    private int ll;

}
