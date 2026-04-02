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
 * @Description: sps设备管理表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Data
@TableName("sps_device")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sps_device对象", description="sps设备管理表")
public class SpsDevice implements Serializable {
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
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String attr1;
	/**是否显示标题*/
	@Excel(name = "是否显示标题", width = 15)
    @ApiModelProperty(value = "是否显示标题")
    private java.lang.String attr2;
	/**是否清屏*/
	@Excel(name = "是否清屏", width = 15)
    @ApiModelProperty(value = "是否清屏")
    private java.lang.String attr3;
	/**任务id*/
	@Excel(name = "任务id", width = 15)
    @ApiModelProperty(value = "任务id")
    private java.lang.String attr4;
	/**所属线路*/
	@Excel(name = "所属线路", width = 15)
    @ApiModelProperty(value = "所属线路")
    private java.lang.String attr5;
	/**租户字段*/
	@Excel(name = "租户字段", width = 15)
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**设备类型*/
	@Excel(name = "设备类型", width = 15, dicCode = "device_type")
	@Dict(dicCode = "device_type")
    @ApiModelProperty(value = "设备类型")
    private java.lang.String deviceType;
	/**设备编号*/
	@Excel(name = "设备编号", width = 15)
    @ApiModelProperty(value = "设备编号")
    private java.lang.String deviceNo;
	/**设备名称*/
	@Excel(name = "设备名称", width = 15)
    @ApiModelProperty(value = "设备名称")
    private java.lang.String deviceName;
	/**设备状态*/
	@Excel(name = "设备状态", width = 15, dicCode = "device_status")
	@Dict(dicCode = "device_status")
    @ApiModelProperty(value = "设备状态")
    private java.lang.String status;
	/**是否在线*/
	@Excel(name = "是否在线", width = 15)
    @ApiModelProperty(value = "是否在线")
    private java.lang.Integer isOnline;
	/**设备电量*/
	@Excel(name = "设备电量", width = 15)
    @ApiModelProperty(value = "设备电量")
    private java.lang.String deviceq;
	/**设备位置*/
	@Excel(name = "设备位置", width = 15)
    @ApiModelProperty(value = "设备位置")
    private java.lang.String devicePosition;
	/**是否离站*/
	@Excel(name = "是否离站", width = 15)
    @ApiModelProperty(value = "是否离站")
    private java.lang.String isOut;
	/**设备说明*/
	@Excel(name = "设备说明", width = 15)
    @ApiModelProperty(value = "设备说明")
    private java.lang.String deviceDesc;
	/**设备负责人*/
	@Excel(name = "设备负责人", width = 15)
    @ApiModelProperty(value = "设备负责人")
    private java.lang.String usePerson;
	/**当前执行的产品编号*/
	@Excel(name = "当前执行的产品编号", width = 15)
    @ApiModelProperty(value = "当前执行的产品编号")
    private java.lang.String prodNo;
    /**网关*/
    @Excel(name = "网关", width = 15)
    @ApiModelProperty(value = "网关")
    private java.lang.String wgIp;
    /**标签ID*/
    @Excel(name = "标签ID", width = 15)
    @ApiModelProperty(value = "标签ID")
    private java.lang.String bqId;
    /**查询状态的key*/
    @Excel(name = "查询状态的key", width = 15)
    @ApiModelProperty(value = "查询状态的key")
    private java.lang.String redisKey;
    /**亮灯秒数颜色命令*/
    @Excel(name = "亮灯秒数颜色命令", width = 15)
    @ApiModelProperty(value = "亮灯秒数颜色命令")
    private java.lang.String onLight;
    /**第一行内容*/
    @Excel(name = "第一行内容", width = 15)
    @ApiModelProperty(value = "第一行内容")
    private java.lang.String lineCont1;
    /**第二行内容*/
    @Excel(name = "第二行内容", width = 15)
    @ApiModelProperty(value = "第二行内容")
    private java.lang.String lineCont2;
    /**第三行内容*/
    @Excel(name = "第三行内容", width = 15)
    @ApiModelProperty(value = "第三行内容")
    private java.lang.String lineCont3;
    /**第四行内容*/
    @Excel(name = "第四行内容", width = 15)
    @ApiModelProperty(value = "第四行内容")
    private java.lang.String lineCont4;
    /**第五行内容*/
    @Excel(name = "第五行内容", width = 15)
    @ApiModelProperty(value = "第五行内容")
    private java.lang.String lineCont5;
    /**点亮回调标记*/
    @Excel(name = "点亮回调标记", width = 15)
    @ApiModelProperty(value = "点亮回调标记")
    private java.lang.String attr6;
}
