package com.base.modules.wms.busi.entity;

import java.io.Serializable;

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
 * @Description: 下线扫描表
 * @Author: base-boot
 * @Date:   2022-06-27
 * @Version: V1.0
 */
@Data
@TableName("busi_xx_scan_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_xx_scan_log对象", description="下线扫描表")
public class BusiXxScanLog implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**是否已读*/
	@Excel(name = "是否已读", width = 15)
    @ApiModelProperty(value = "是否已读")
    private java.lang.String attr1;
	/**设备号*/
	@Excel(name = "设备号", width = 15)
    @ApiModelProperty(value = "设备号")
    private java.lang.String attr2;
	/**天线*/
	@Excel(name = "天线", width = 15)
    @ApiModelProperty(value = "天线")
    private java.lang.String attr3;
	/**MES号*/
	@Excel(name = "MES号", width = 15)
    @ApiModelProperty(value = "MES号")
    private java.lang.String attr4;
	/**仓位*/
	@Excel(name = "仓位", width = 15)
    @ApiModelProperty(value = "仓位")
    private java.lang.String attr5;
	/**租户字段*/
	//@Excel(name = "租户字段", width = 15))
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**扫描类型*/
	@Excel(name = "扫描类型", width = 15)
    @ApiModelProperty(value = "扫描类型")
    @Dict(dicCode = "scan_type")
    private java.lang.String scanType;
	/**盛具编码*/
	@Excel(name = "盛具编码", width = 15)
    @ApiModelProperty(value = "盛具编码")
    private java.lang.String stackNo;
	/**vin*/
	@Excel(name = "vin", width = 15)
    @ApiModelProperty(value = "vin")
    private java.lang.String vin;
	/**设备号*/
	@Excel(name = "设备号", width = 15)
    @ApiModelProperty(value = "设备号")
    private java.lang.String binNo;
	/**下线数量*/
	@Excel(name = "下线数量", width = 15)
    @ApiModelProperty(value = "下线数量")
    private java.lang.String num;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
	/**关联类型*/
	@Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    @Dict(dicCode = "link_type")
    private java.lang.String linkType;
	/**关联行项目号*/
	@Excel(name = "关联行项目号", width = 15)
    @ApiModelProperty(value = "关联行项目号")
    private java.lang.String linkLineItemNo;
	/**加工编号*/
	@Excel(name = "加工编号", width = 15)
    @ApiModelProperty(value = "加工编号")
    private java.lang.String workNo;
}
