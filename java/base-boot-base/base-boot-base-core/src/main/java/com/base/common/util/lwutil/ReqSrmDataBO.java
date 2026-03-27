package com.base.common.util.lwutil;

import lombok.Data;

import java.util.List;

/**
 * SRM 接口请求数据实体
 * 封装单据头列表，用于发送到 SRM 系统
 *
 * @author base-boot
 */
@Data
public class ReqSrmDataBO {

    /**
     * 单据头信息列表
     */
    private List<ReqSrmHeadBO> headList;
}