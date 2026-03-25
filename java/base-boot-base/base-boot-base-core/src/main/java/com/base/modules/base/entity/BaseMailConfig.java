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
 * @Description: 邮箱配置表
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Data
@TableName("base_mail_config")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_mail_config对象", description="邮箱配置表")
public class BaseMailConfig implements Serializable {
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
	/**邮箱HOST*/
	@Excel(name = "邮箱HOST", width = 15)
    @ApiModelProperty(value = "邮箱HOST")
    private java.lang.String mailHost;
	/**邮件账户*/
	@Excel(name = "邮件账户", width = 15)
    @ApiModelProperty(value = "邮件账户")
    private java.lang.String mailUser;
	/**邮箱密码*/
	@Excel(name = "邮箱密码", width = 15)
    @ApiModelProperty(value = "邮箱密码")
    private java.lang.String mailPass;
	/**邮箱下载代理组*/
	@Excel(name = "邮箱下载代理组", width = 15)
    @ApiModelProperty(value = "邮箱下载代理组")
    private java.lang.String mailProtrol;
	/**附件保存位置*/
	@Excel(name = "附件保存位置", width = 15)
    @ApiModelProperty(value = "附件保存位置")
    private java.lang.String savepath;
	/**是否保存全部邮箱*/
	@Excel(name = "是否保存全部邮箱", width = 15)
    @ApiModelProperty(value = "是否保存全部邮箱")
    private java.lang.String allSave;
	/**白名单邮箱*/
	@Excel(name = "白名单邮箱", width = 15)
    @ApiModelProperty(value = "白名单邮箱")
    private java.lang.String whiteMail;
	/**是否保存全部邮箱*/
	@Excel(name = "是否保存全部邮箱", width = 15)
    @ApiModelProperty(value = "是否保存全部邮箱")
    private java.lang.String allMail;
	/**白名单文件后缀*/
	@Excel(name = "白名单文件后缀", width = 15)
    @ApiModelProperty(value = "白名单文件后缀")
    private java.lang.String whiteFile;
	/**分组定义*/
	@Excel(name = "分组定义", width = 15)
    @ApiModelProperty(value = "分组定义")
    private java.lang.String configGroup;
}
