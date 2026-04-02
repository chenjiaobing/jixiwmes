package com.base.modules.wms.sps.entity;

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
 * @Description: AGV小车绑定表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Data
@TableName("sps_binding_agv")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sps_binding_agv对象", description="AGV小车绑定表")
public class SpsBindingAgv implements Serializable {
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
	@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**当前站点*/
	@Excel(name = "当前站点", width = 15)
    @ApiModelProperty(value = "当前站点")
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
	/**AGV小车号*/
	@Excel(name = "AGV小车号", width = 15)
    @ApiModelProperty(value = "AGV小车号")
    private java.lang.String agvCode;
	/**MES计划号*/
	@Excel(name = "MES计划号", width = 15)
    @ApiModelProperty(value = "MES计划号")
    private java.lang.String mesNo;
	/**料车号*/
	@Excel(name = "料车号", width = 15)
    @ApiModelProperty(value = "料车号")
    private java.lang.String lcNo;
	/**料车名称*/
	@Excel(name = "料车名称", width = 15)
    @ApiModelProperty(value = "料车名称")
    private java.lang.String lcName;
	/**出库单号*/
	@Excel(name = "出库单号", width = 15)
    @ApiModelProperty(value = "出库单号")
    private java.lang.String omNo;
	/**VIN号*/
	@Excel(name = "VIN号", width = 15)
    @ApiModelProperty(value = "VIN号")
    private java.lang.String vin;
	/**所属线路*/
	@Excel(name = "所属线路", width = 15)
    @ApiModelProperty(value = "所属线路")
    private java.lang.String belongLine;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "binding_agv_status")
	@Dict(dicCode = "binding_agv_status")
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
    /**进站时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "进站时间")
    private java.util.Date inTime;
    /**出站时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "出站时间")
    private java.util.Date outTime;
}
