package com.base.modules.jeeoms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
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
 * @Description: 电商平台账号表
 * @Author: base-boot
 * @Date:   2022-06-21
 * @Version: V1.0
 */
@Data
@TableName("oms_ecommerce_account")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="oms_ecommerce_account对象", description="电商平台账号表")
public class OmsEcommerceAccount implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
	/**系统组织编码*/
    @ApiModelProperty(value = "系统组织编码")
    private String sysOrgCode;
	/**平台类型*/
	@Excel(name = "平台类型", width = 15)
    @ApiModelProperty(value = "平台类型")
    private String omsPlatformType;
	/**账号*/
	@Excel(name = "账号", width = 15)
    @ApiModelProperty(value = "账号")
    private String omsEcommerceCode;
	/**账号类型*/
	@Excel(name = "账号类型", width = 15)
    @ApiModelProperty(value = "账号类型")
    private String omsEcommerceType;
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
    private String omsExpireTime;
	/**责任人*/
	@Excel(name = "责任人", width = 15)
    @ApiModelProperty(value = "责任人")
    private String omsDuty;
	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private String omsDutyTel;
    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;

    /** 销售订单是否确认状态*/
    @Excel(name = "是否确认状态", width = 15)
    @ApiModelProperty(value = "是否确认状态")
    private String confirmStatus;
    /** appid*/
   // @Excel(name = "appid", width = 15)
    @ApiModelProperty(value = "appid")
    private String appid;
    /** devid*/
    //@Excel(name = "devid", width = 15)
    @ApiModelProperty(value = "devid2")
    private String devid;
    /** certid*/
    //@Excel(name = "certid", width = 15)
    @ApiModelProperty(value = "certid")
    private String certid;
    /** runame*/
    //@Excel(name = "runame", width = 15)
    @ApiModelProperty(value = "runame")
    private String runame;
    /** refresh_token*/
   // @Excel(name = "refresh_token", width = 15)
    @ApiModelProperty(value = "refresh_token")
    private String refreshToken;
    /** user_accesskey*/
    //@Excel(name = "user_accesskey", width = 15)
    @ApiModelProperty(value = "user_accesskey")
    private String userAccesskey;
    /** user_secret_accesskey*/
    //@Excel(name = "user_secret_accesskey", width = 15)
    @ApiModelProperty(value = "user_secret_accesskey")
    private String userSecretAccesskey;
    /** client_Secret*/
   // @Excel(name = "client_secret", width = 15)
    @ApiModelProperty(value = "client_secret")
    private String clientSecret;
    /** client_id*/
    //@Excel(name = "client_id", width = 15)
    @ApiModelProperty(value = "client_id")
    private String clientId;
    //三方订单参数配置字段
    //@Excel(name = "token", width = 15)
    @ApiModelProperty(value = "token")
    private String omsQuery1;
    //@Excel(name = "过期时间", width = 15)
    @ApiModelProperty(value = "过期时间")
    private String omsQuery2;
    //@Excel(name = "applicationId", width = 15)
    @ApiModelProperty(value = "applicationId")
    private String omsQuery3;

    //@Excel(name = "授权地址", width = 15)
    @ApiModelProperty(value = "授权地址")
    private String AuthorizeUrl;

    //@Excel(name = "令牌地址", width = 15)
    @ApiModelProperty(value = "令牌地址")
    private String TokenUrl;

    //@Excel(name = "订单地址", width = 15)
    @ApiModelProperty(value = "订单地址")
    private String  UrlTermp;

    //@Excel(name = "authorization_code", width = 15)
    @ApiModelProperty(value = "authorization_code")
    private String  AuthorizationCode;

    @ApiModelProperty(value = "sellerid")
    private String  sellerId;

    @ApiModelProperty(value = "omsQuery4")
    private String omsQuery4;
    @TableField(exist = false)
    private String omsQuery5;
    @TableField(exist = false)
    private String omsQuery6;
    @TableField(exist = false)
    private String omsQuery7;
    @TableField(exist = false)
    private String omsQuery8;
    @TableField(exist = false)
    private String omsQuery9;
    @TableField(exist = false)
    private String omsQuery10;
}
