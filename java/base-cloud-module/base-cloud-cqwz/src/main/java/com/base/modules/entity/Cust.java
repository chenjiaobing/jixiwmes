package com.base.modules.entity;

import lombok.Data;

/**
 * 零售户信息
 */
@Data
public class Cust {

    private String CUST_ID;  // 零售户编码

    private String CUST_NAME;  // 零售户名称

    private String CUST_SHORT_NAME;  // 零售户简称

    private String DIST_ADDR;  // 送货地址

    private String RECEIVE_TEL;  // 收货电话

    private String LICENSE_CODE;  // 许可证编号

    private String RECEIVER;  // 签收人

    private String MANAGER;  // 法人名称

    private String WORK_PORT;  // 城乡分类 C:城镇,X:乡村

    private String PAY_TYPE;  // 结算方式 10:现金,11:汇票,20:电子结算,21:网银,22:终端付款 23:POS机刷卡,24:支票,25:B2B网银,26:手机 ,261:手机SIM卡,262:手机SD卡,27:转账
}
