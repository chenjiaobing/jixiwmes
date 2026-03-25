package com.base.modules.jeeoms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 快递平台账号表
 * @Author: base-boot
 * @Date:   2022-06-21
 * @Version: V1.0
 */
@Data
@TableName("oms_expressplatform_account")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="oms_expressplatform_account对象", description="快递平台账号表")
public class OmsExpressplatformAccount implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**createTime*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date createTime;
	/**updateTime*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private Date updateTime;
	/**createBy*/
    @ApiModelProperty(value = "createBy")
    private String createBy;
	/**updateBy*/
    @ApiModelProperty(value = "updateBy")
    private String updateBy;
	/**sysOrgCode*/
    @ApiModelProperty(value = "sysOrgCode")
    private String sysOrgCode;
	/**快递平台*/
	@Excel(name = "快递平台", width = 15)
    @ApiModelProperty(value = "快递平台")
    private String omsExpressCode;
	/**账号*/
	@Excel(name = "账号", width = 15)
    @ApiModelProperty(value = "账号")
    private String omsExpressAccount;
	/**账号类型*/
	@Excel(name = "账号类型", width = 15)
    @ApiModelProperty(value = "账号类型")
    private String omsAccountType;
	/**appkey*/
	@Excel(name = "appkey", width = 15)
    @ApiModelProperty(value = "appkey")
    private String omsAppkey;
	/**appsecret*/
	@Excel(name = "appsecret", width = 15)
    @ApiModelProperty(value = "appsecret")
    private String omsAppsecret;
	/**到期日*/
	@Excel(name = "到期日", width = 15)
    @ApiModelProperty(value = "到期日")
    private String omsDueDate;
	/**责任人*/
	@Excel(name = "责任人", width = 15)
    @ApiModelProperty(value = "责任人")
    private String omsDutyOfficer;
	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private String omsExpressTel;
	/**所属客户编码*/
	@Excel(name = "所属客户编码", width = 15)
    @ApiModelProperty(value = "所属客户编码")
    private String omsCustomerCode;
	/**所属客户*/
	@Excel(name = "所属客户", width = 15)
    @ApiModelProperty(value = "所属客户")
    private String omsCustomerName;


    /**折扣率*/
    @Excel(name = "折扣率", width = 15)
    @ApiModelProperty(value = "折扣率")
    private String omsDiscountRate;


    /**取整规则*/
    @Excel(name = "取整规则", width = 15)
    @ApiModelProperty(value = "取整规则")
    private String omsRoundingRule;
    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;


    @Excel(name = "平台重量单位", width = 15)
    @ApiModelProperty(value = "平台重量单位")
    private String unitOfMeasurement;


    @TableField(exist = true)
    @Excel(name = "身份认证IP", width = 15)
    @ApiModelProperty(value = "身份认证IP")
    private String omsTokenUrl;
    /**地址验证IP*/
    @TableField(exist = true)
    @Excel(name = "地址验证IP", width = 15)
    @ApiModelProperty(value = "地址验证IP")
    private String omsAddrUrl;
    /**请求头认证参数*/
    @TableField(exist = true)
    @Excel(name = "请求头认证参数", width = 15)
    @ApiModelProperty(value = "请求头认证参数")
    private String omsGrantType;
    /**下单地址IP*/
    @TableField(exist = true)
    @Excel(name = "下单地址IP", width = 15)
    @ApiModelProperty(value = "下单地址IP")
    private String omsPickupUrl;



    @Excel(name = "Fedex账号", width = 15)
    @ApiModelProperty(value = "Fedex账号")
    private String omsAccountNumber;
    @Excel(name = "Fedex仪表盘账号", width = 15)
    @ApiModelProperty(value = "Fedex仪表盘账号")
    private String omsMeterNumber;

    @Excel(name = "Fedex key", width = 15)
    @ApiModelProperty(value = "Fedex key")
    private String omsKey;


    @Excel(name = "Fedex密码", width = 15)
    @ApiModelProperty(value = "Fedex密码")
    private String omsPassword;


    @Excel(name = "Fedex父key", width = 15)
    @ApiModelProperty(value = "Fedex父key")
    private String omsParentKey;

    @Excel(name = "Fedex父密码", width = 15)
    @ApiModelProperty(value = "Fedex父密码")
    private String omsParentPassword;





}
