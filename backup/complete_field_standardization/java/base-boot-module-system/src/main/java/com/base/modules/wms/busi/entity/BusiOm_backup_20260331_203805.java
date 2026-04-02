package com.base.modules.wms.busi.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_om对象", description="出库主表")
@Data
@TableName("busi_om")
public class BusiOm implements Serializable {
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
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
 	@Excel(name = "收货公司", width = 15)
  	@ApiModelProperty(value = "收货公司")
    private java.lang.String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	@Excel(name = "发料储位", width = 15)
   	@ApiModelProperty(value = "发料储位")
    private java.lang.String attr3;
	/**备用4 钢贸 合同编号*/
	//	@Excel(name = "备用4", width = 15)
   	@ApiModelProperty(value = "合同编号")
    private java.lang.String attr4;
	/**sps分拣状态*/
    @Excel(name = "sps分拣状态", width = 15)
   	@ApiModelProperty(value = "sps分拣状态")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**出库单号*/
	@Excel(name = "出库单号", width = 15)
    @ApiModelProperty(value = "出库单号")
    private java.lang.String omNo;
	/**计划编号*/
	@Excel(name = "计划编号", width = 15)
    @ApiModelProperty(value = "计划编号")
    private java.lang.String planNo;
	/**计划行项目*/
	@Excel(name = "计划行项目", width = 15)
    @ApiModelProperty(value = "计划行项目")
    private java.lang.String planId;
	/**要求交货时间*/
	@Excel(name = "要求交货时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "要求交货时间")
    private java.util.Date endTime;
	/**发料时间*/
	@Excel(name = "发料时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "发料时间")
    private java.util.Date planTime;
	/**下达人*/
	@Excel(name = "下达人", width = 15)
    @ApiModelProperty(value = "下达人")
    private java.lang.String planUser;
	/**备注*/
	@Excel(name = "备注(增值服务号)", width = 15)
    @ApiModelProperty(value = "备注(增值服务号)")
    private java.lang.String remark;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**订单类型*/
	@Excel(name = "订单类型", width = 15)
    @ApiModelProperty(value = "订单类型")
    @Dict(dicCode = "order_type_all")
    private java.lang.String omType;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
    @ApiModelProperty(value = "优先级")
    @Dict(dicCode = "priority_level")
    private java.lang.String priority;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15, dictTable = "conf_wh", dicText = "warehouseCode", dicCode = "warehouseCode")
    @Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouseCode")
    private java.lang.String whNo;
    /**关联单号*/
    @Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
    /**关联类型*/
    @Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    private java.lang.String linkType;
    /**附件id*/
    @Excel(name = "附件id", width = 15)
    @ApiModelProperty(value = "附件id")
    private java.lang.String fileId;
    /**打印次数*/
    @Excel(name = "打印次数", width = 15)
    @ApiModelProperty(value = "打印次数")
    private java.lang.Integer printNum;
    /**是否生成发料任务*/
    @Excel(name = "是否生成发料任务", width = 15)
    @ApiModelProperty(value = "是否生成发料任务")
    @Dict(dicCode = "is_select")
    private java.lang.String isGenerate;
    /**出库类型*/
    @Excel(name = "出库类型", width = 15)
    @ApiModelProperty(value = "出库类型")
    @Dict(dicCode = "order_type_fxck")
    private java.lang.String outmType;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**授权人*/
    @Excel(name = "授权人", width = 15)
    @ApiModelProperty(value = "授权人")
    private java.lang.String idCard;
    /**授权人名称*/
    @Excel(name = "授权人名称", width = 15)
    @ApiModelProperty(value = "授权人名称")
    private java.lang.String authName;
    /**需求部门*/
    @Excel(name = "需求部门", width = 15)
    @ApiModelProperty(value = "需求部门")
    private java.lang.String needDept;
    /**班次*/
    @Excel(name = "班次", width = 15)
    @ApiModelProperty(value = "班次")
    private java.lang.String workClass;
    /**物料转移接口是否同步*/
    @Excel(name = "物料转移接口是否同步", width = 15)
    @ApiModelProperty(value = "物料转移接口是否同步")
    private java.lang.String isSync;
    /**成本中心是否同步*/
    @Excel(name = "成本中心是否同步", width = 15)
    @ApiModelProperty(value = "成本中心是否同步")
    private java.lang.String isSync1;

    /**oms订单号*/
    @Excel(name = "oms订单号", width = 15)
    @ApiModelProperty(value = "oms订单号")
    private String omsOrderid;
    /*外部订单类型**/
    @Excel(name = "外部订单类型", width = 15)
    @ApiModelProperty(value = "外部订单类型")
    private java.lang.String typeoforder;
    /*预包数量**/
    @Excel(name = "预包数量", width = 15)
    @ApiModelProperty(value = "预包数量")
    private java.lang.String numberOfPrepackages;
    /*订单实时状态**/
    @ApiModelProperty(value = "订单实时状态")
    private java.lang.String orderRtStatus;
    /*预包数量**/
    @Excel(name = "货品ID数量", width = 15)
    @ApiModelProperty(value = "货品ID数量")
    private java.lang.String numberOfGoods;
    @Excel(name = "订单数量", width = 15)
    @ApiModelProperty(value = "订单数量")
    private java.lang.String numberOfOrder;
    @Excel(name = "产品数量", width = 15)
    @ApiModelProperty(value = "产品数量")
    private java.lang.String numberOfProduct;
    @Excel(name = "产品链路名称", width = 15)
    @ApiModelProperty(value = "产品链路名称")
    private java.lang.String productLink;
    //HL start
    @TableField(exist = false)
    @ApiModelProperty(value = "调换原因 01:存储残损,02:运输残损,03:分拣残损,04:送货残损")
    private java.lang.String changeReason;
    //HL end

    @Excel(name = "车型", width = 15)
    @ApiModelProperty(value = "车型")
    private java.lang.String motorcyCle;

    @Excel(name = "车牌号", width = 15)
    @ApiModelProperty(value = "车牌号")
    private java.lang.String carNumber;


    @Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private java.lang.String contAct;

    /**仓单状态*/
    @ApiModelProperty(value = "仓单状态")
    private java.lang.String whStatus;

    /**仓单附件*/
    @ApiModelProperty(value = "仓单附件")
    private java.lang.String whAttach;

    /**唛头*/
    @ApiModelProperty(value = "唛头")
    private java.lang.String caseMark;

    /**总计划数*/
    @TableField(exist = false)
    @ApiModelProperty(value = "总计划数")
    private BigDecimal sumPlanNum;

    /**总未完成数*/
    @TableField(exist = false)
    @ApiModelProperty(value = "总未完成数")
    private BigDecimal sumWwcPlanNum;

    /**已完成数*/
    @TableField(exist = false)
    @ApiModelProperty(value = "已完成数")
    private BigDecimal sumYwcPlanNum;

    /**已完成数*/
    @TableField(exist = false)
    @ApiModelProperty(value = "已完成数")
    private BigDecimal sumYscPlanNum;

    /**波次单号*/
    @ApiModelProperty(value = "波次单号")
    private java.lang.String bcNo;

    /**物流单号*/
    @ApiModelProperty(value = "物流单号")
    private java.lang.String expressNo;

    /**物料号*/
    @ApiModelProperty(value = "物料号")
    @TableField(exist = false)
    private java.lang.String goodsNoStr;

    /**物料名称*/
    @ApiModelProperty(value = "物料名称")
    @TableField(exist = false)
    private java.lang.String goodsNameStr;

    /**销售计划号*/
    @Excel(name = "销售计划号", width = 15)
    @ApiModelProperty(value = "销售计划号")
    private java.lang.String salesPlanNo;

    /**出库触发类型：MANUAL-手动，AUTO-SYSTEM 自动*/
    @Excel(name = "出库触发类型", width = 15)
    @ApiModelProperty(value = "出库触发类型")
    private java.lang.String triggerType;

    /**关联排程编号*/
    @Excel(name = "关联排程编号", width = 15)
    @ApiModelProperty(value = "关联排程编号")
    private java.lang.String scheduleNo;
}
