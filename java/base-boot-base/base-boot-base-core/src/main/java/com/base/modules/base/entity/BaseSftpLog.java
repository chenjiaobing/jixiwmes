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
 * @Description: sftp下载日志
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Data
@TableName("base_sftp_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_sftp_log对象", description="sftp下载日志")
public class BaseSftpLog implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**接收时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "接收时间")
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
	/**IP地址*/
	@Excel(name = "IP地址", width = 15)
    @ApiModelProperty(value = "IP地址")
    private java.lang.String sftpIp;
	/**SFTP端口号*/
	@Excel(name = "SFTP端口号", width = 15)
    @ApiModelProperty(value = "SFTP端口号")
    private java.lang.String sftpPort;
	/**SFTP读取路径*/
	@Excel(name = "SFTP读取路径", width = 15)
    @ApiModelProperty(value = "SFTP读取路径")
    private java.lang.String sftpPath;
	/**SFTP文件名称*/
	@Excel(name = "SFTP文件名称", width = 15)
    @ApiModelProperty(value = "SFTP文件名称")
    private java.lang.String sftpFile;
	/**本地存储路径*/
	@Excel(name = "本地存储路径", width = 15)
    @ApiModelProperty(value = "本地存储路径")
    private java.lang.String localPath;
	/**本地文件名称*/
	@Excel(name = "本地文件名称", width = 15)
    @ApiModelProperty(value = "本地文件名称")
    private java.lang.String localFile;
	/**是否已经读取*/
	@Excel(name = "是否已经读取", width = 15)
    @ApiModelProperty(value = "是否已经读取")
    private java.lang.String isRead;
	/**读取时间*/
	@Excel(name = "读取时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "读取时间")
    private java.util.Date readTime;
	/**读取耗时*/
	@Excel(name = "读取耗时", width = 15)
    @ApiModelProperty(value = "读取耗时")
    private java.lang.String readTotal;
}
