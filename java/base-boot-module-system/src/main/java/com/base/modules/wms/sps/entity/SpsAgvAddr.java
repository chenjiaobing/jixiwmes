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
 * @Description: AGV小车位置站点路线表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Data
@TableName("sps_agv_addr")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sps_agv_addr对象", description="AGV小车位置站点路线表")
public class SpsAgvAddr implements Serializable {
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
	/**站点编号*/
	@Excel(name = "站点编号", width = 15)
    @ApiModelProperty(value = "站点编号")
    private java.lang.String stationName;
	/**站点类型*/
	@Excel(name = "站点类型", width = 15, dicCode = "station_type")
	@Dict(dicCode = "station_type")
    @ApiModelProperty(value = "站点类型")
    private java.lang.String stationType;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "device_status")
	@Dict(dicCode = "device_status")
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**站点说明*/
	@Excel(name = "站点说明", width = 15)
    @ApiModelProperty(value = "站点说明")
    private java.lang.String stationDesc;
	/**站点区域*/
	@Excel(name = "站点区域", width = 15)
    @ApiModelProperty(value = "站点区域")
    private java.lang.String stationArea;
	/**所属线路*/
	@Excel(name = "所属线路", width = 15)
    @ApiModelProperty(value = "所属线路")
    private java.lang.String belongLine;
	/**取下料车线路*/
	@Excel(name = "取下料车线路", width = 15)
    @ApiModelProperty(value = "取下料车线路")
    private java.lang.String taskLine;
	/**取下料车类型*/
	@Excel(name = "取下料车类型", width = 15)
    @ApiModelProperty(value = "取下料车类型")
    private java.lang.String mainTaskType;
	/**上一个站点*/
	@Excel(name = "上一个站点", width = 15)
    @ApiModelProperty(value = "上一个站点")
    private java.lang.String stationPrev;
	/**下一个站点*/
	@Excel(name = "下一个站点", width = 15)
    @ApiModelProperty(value = "下一个站点")
    private java.lang.String stationNext;
}
