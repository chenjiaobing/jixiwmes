package com.base.modules.base.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 邮箱日志
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Data
@TableName("base_mail_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_mail_log对象", description="邮箱日志")
public class BaseMailLog implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
	@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	@Excel(name = "租户字段", width = 15)
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**分组定义*/
	@Excel(name = "分组定义", width = 15)
    @ApiModelProperty(value = "分组定义")
    private java.lang.String configGroup;
	/**收件邮箱*/
	@Excel(name = "收件邮箱", width = 15)
    @ApiModelProperty(value = "收件邮箱")
    private java.lang.String recMail;
	/**发件邮箱*/
	@Excel(name = "发件邮箱", width = 15)
    @ApiModelProperty(value = "发件邮箱")
    private java.lang.String sendMail;
	/**邮件主题*/
	@Excel(name = "邮件主题", width = 15)
    @ApiModelProperty(value = "邮件主题")
    private java.lang.String mailTitle;
	/**接收时间*/
	@Excel(name = "接收时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "接收时间")
    private java.util.Date recTime;
	/**邮件正文*/
	@Excel(name = "邮件正文", width = 15)
    @ApiModelProperty(value = "邮件正文")
    private java.lang.String mailContent;
	/**邮件附件*/
	@Excel(name = "邮件附件", width = 15)
    @ApiModelProperty(value = "邮件附件")
    private java.lang.String mailAttach;
	/**邮件ID*/
	@Excel(name = "邮件ID", width = 15)
    @ApiModelProperty(value = "邮件ID")
    private java.lang.String mailId;
	/**是否已经读取*/
	@Excel(name = "是否已经读取", width = 15)
    @ApiModelProperty(value = "是否已经读取")
    private java.lang.String isRead;
	/**读取时间*/
	@Excel(name = "读取时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "读取时间")
    private java.util.Date readTime;
	/**读取耗时*/
	@Excel(name = "读取耗时", width = 15)
    @ApiModelProperty(value = "读取耗时")
    private java.lang.String readTotal;
}
