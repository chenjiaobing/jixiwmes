package com.base.common.util.lwutil;

import lombok.Data;

import java.util.List;

/**
 * SRM 接口 - 单据头请求对象
 * 用于：发货单、质检单等 SRM 业务单据头信息
 *
 * @author base-boot
 */
@Data
public class ReqSrmHeadBO {

    /**
     * 到货日期
     */
    private String arriveDate;

    /**
     * 交货单号
     */
    private String deliveryNumber;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 工厂
     */
    private String factory;

    /**
     * 检验开始日期
     */
    private String checkStartDate;

    /**
     * 检验单号
     */
    private String checkNumber;

    /**
     * 检验状态
     */
    private String checkStatus;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 负责人
     */
    private String responsible;

    /**
     * 库存地点
     */
    private String storageLocation;

    /**
     * 公司
     */
    private String company;

    /**
     * 单据行项目（质检/发货明细）
     */
    private List<ReqSrmZhiJianListBO> itemList;

    /**
     * 供应商编码
     */
    private String supplierCode;

    /**
     * 检验结束日期
     */
    private String checkEndDate;
}