package com.base.modules.jeeoms.entity;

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
import java.util.Date;

/**
 * @Description: 订单发货记录
 * @Author: base-boot
 * @Date:   2022-06-21
 * @Version: V1.0
 */
@Data
@TableName("oms_order_deliver_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="oms_order_deliver_log对象", description="订单发货记录")
public class OmsOrderDeliverLog implements Serializable {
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
	/**订单编号*/
	@Excel(name = "订单编号", width = 15)
    @ApiModelProperty(value = "订单编号")
    private String omsOrderCode;
	/**发货类型*/
	@Excel(name = "发货类型", width = 15)
    @ApiModelProperty(value = "发货类型")
    private String omsDeliverType;
	/**发货时间*/
	@Excel(name = "发货时间", width = 15)
    @ApiModelProperty(value = "发货时间")
    private String omsDeliverTime;
	/**发货人*/
	@Excel(name = "发货人", width = 15)
    @ApiModelProperty(value = "发货人")
    private String omsDeliverBy;
	/**发货快递单号*/
	@Excel(name = "发货快递单号", width = 15)
    @ApiModelProperty(value = "发货快递单号")
    private String omsShipmentsTrackingNumber;
	/**发货快递商*/
	@Excel(name = "发货快递商", width = 15)
    @ApiModelProperty(value = "发货快递商")
    private String omsShipmentsTrackingName;
    /**附件*/
    @Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    private String omsAttr1;
    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;
}
