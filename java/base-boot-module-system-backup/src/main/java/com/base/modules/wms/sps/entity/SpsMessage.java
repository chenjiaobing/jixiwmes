package com.base.modules.wms.sps.entity;

import com.baomidou.mybatisplus.annotation.IdType;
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

/**
 * @Description: sps通知表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Data
@TableName("sps_message")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sps_message对象", description="sps通知表")
public class SpsMessage implements Serializable {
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
	/**任务id*/
	@Excel(name = "任务id", width = 15)
    @ApiModelProperty(value = "任务id")
    private java.lang.String attr5;
	/**租户字段*/
	@Excel(name = "租户字段", width = 15)
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**接口路径*/
	@Excel(name = "接口路径", width = 15)
    @ApiModelProperty(value = "接口路径")
    private java.lang.String interfacePath;
	/**任务编码*/
	@Excel(name = "任务编码", width = 15)
    @ApiModelProperty(value = "任务编码")
    private java.lang.String taskCode;
	/**任务类型*/
	@Excel(name = "任务类型", width = 15)
    @ApiModelProperty(value = "任务类型")
    private java.lang.String mainTaskType;
	/**AGV小车号*/
	@Excel(name = "AGV小车号", width = 15)
    @ApiModelProperty(value = "AGV小车号")
    private java.lang.String agvCode;
	/**AGV绑定的产品编号*/
	@Excel(name = "AGV绑定的产品编号", width = 15)
    @ApiModelProperty(value = "AGV绑定的产品编号")
    private java.lang.String productCode;
	/**产品类型*/
	@Excel(name = "产品类型", width = 15)
    @ApiModelProperty(value = "产品类型")
    private java.lang.String productType;
	/**绑定/解绑*/
	@Excel(name = "绑定/解绑", width = 15)
    @ApiModelProperty(value = "绑定/解绑")
    private java.lang.String bindingType;
	/**放行类型*/
	@Excel(name = "放行类型", width = 15)
    @ApiModelProperty(value = "放行类型")
    private java.lang.String releaseType;
	/**站点编号*/
	@Excel(name = "站点编号", width = 15)
    @ApiModelProperty(value = "站点编号")
    private java.lang.String stationName;
	/**放行的目标站点*/
	@Excel(name = "放行的目标站点", width = 15)
    @ApiModelProperty(value = "放行的目标站点")
    private java.lang.String targetstation;
	/**小车当前地标*/
	@Excel(name = "小车当前地标", width = 15)
    @ApiModelProperty(value = "小车当前地标")
    private java.lang.String currentNodeCode;
	/**任务线路*/
	@Excel(name = "任务线路", width = 15)
    @ApiModelProperty(value = "任务线路")
    private java.lang.String taskLine;
	/**AGV到站时间*/
	@Excel(name = "AGV到站时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "AGV到站时间")
    private java.util.Date time;
	/**请求内容*/
	@Excel(name = "请求内容", width = 15)
    @ApiModelProperty(value = "请求内容")
    private java.lang.String jsonContent;

    /**调用结果字符串*/
    @Excel(name = "调用结果字符串", width = 15)
    @ApiModelProperty(value = "调用结果字符串")
    private String jsonResutl;
    /**调用状态*/
    @Excel(name = "调用状态", width = 15)
    @ApiModelProperty(value = "调用状态")
    private Integer isSuccess;
}
