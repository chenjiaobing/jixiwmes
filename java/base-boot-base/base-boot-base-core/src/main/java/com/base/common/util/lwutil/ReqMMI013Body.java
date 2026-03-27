package com.base.common.util.lwutil;

import lombok.Data;

import java.util.List;

/**
 * SAP 接口 MMI013 请求体（最外层结构）
 * 功能：用于交货单相关接口请求
 *
 * @author base-boot
 */
@Data
public class ReqMMI013Body {

    /**
     * 表头信息
     */
    ReqMMI013Head head;

    /**
     * 行项目列表
     */
    List<ReqMMI013Item> item;
}