package com.base.boot.basecloud.wms.inbound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 计划详细表 mes工单下关联的vin排序表
 * @Author:
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_plan_info对象", description="计划详细表")
@Data
@TableName("busi_plan_info")
public class BusiPlanInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**外部UUID*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "外部UUID")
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
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**班次*/
    @Excel(name = "班次", width = 15)
   	@ApiModelProperty(value = "班次")
    private java.lang.String attr1;
	/**生产日期*/
    @Excel(name = "生产日期", width = 15)
   	@ApiModelProperty(value = "生产日期")
    private java.lang.String attr2;
	/**特殊需求*/
    @Excel(name = "特殊需求", width = 15)
   	@ApiModelProperty(value = "特殊需求")
    private java.lang.String attr3;
	/**操作*/
    @Excel(name = "操作", width = 15)
   	@ApiModelProperty(value = "操作")
    private java.lang.String attr4;
	/**外部id*/
    @Excel(name = "外部id", width = 15)
   	@ApiModelProperty(value = "外部id")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**订单号*/
    @ApiModelProperty(value = "订单号")
    private java.lang.String planNo;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**车间*/
	@Excel(name = "车间", width = 15)
    @ApiModelProperty(value = "车间")
    private java.lang.String materialName;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private java.math.BigDecimal planNum;
	/**是否虚拟件*/
	@Excel(name = "是否虚拟件", width = 15)
    @ApiModelProperty(value = "是否虚拟件")
    private java.lang.Integer isXuni;
	/**是否加工件*/
	@Excel(name = "是否加工件", width = 15)
    @ApiModelProperty(value = "是否加工件")
    private java.lang.Integer isWork;
	/**批次号*/
	@Excel(name = "批次号", width = 15)
    @ApiModelProperty(value = "批次号")
    private java.lang.String station;
	/**产线消耗数量*/
	@Excel(name = "产线消耗数量", width = 15)
    @ApiModelProperty(value = "产线消耗数量")
    private java.math.BigDecimal useNum;
	/**行项目号*/
	@Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
    /**排序*/
    @Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private java.lang.Integer seq;
    /**vin*/
    @Excel(name = "vin", width = 15)
    @ApiModelProperty(value = "vin")
    private java.lang.String vin;
    /**状态*/
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
}
