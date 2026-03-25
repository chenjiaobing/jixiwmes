package com.base.common.util.lwutil;

import lombok.Data;

import java.util.List;

@Data
public class ReqSrmHeadBO {

    private String arriveDate;

    private String deliveryNumber;

    private String supplierName;

    private String factory;

    private String checkStartDate;

    private String checkNumber;

    private String checkStatus;

    private String sourceType;

    private String responsible;

    private String storageLocation;

    private String company;

    private List<ReqSrmZhiJianListBO> itemList;

    private String supplierCode;

    private String checkEndDate;
}
