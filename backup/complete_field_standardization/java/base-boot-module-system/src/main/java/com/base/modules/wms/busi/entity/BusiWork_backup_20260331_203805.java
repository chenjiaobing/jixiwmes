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
 * @Description: 加工主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_work对象", description="加工主表")
@Data
@TableName("busi_work")
public class BusiWork implements Serializable {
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
	@Excel(name = "盛具码", width = 15)
   	@ApiModelProperty(value = "盛具码")
    private java.lang.String attr1;
	/**备用2*/
	@Excel(name = "成品入库仓库", width = 15)
   	@ApiModelProperty(value = "成品入库仓库")
    private java.lang.String attr2;
	/**来料类型*/
    @Excel(name = "来料类型", width = 15)
   	@ApiModelProperty(value = "来料类型")
    private java.lang.String attr3;
	/**备用4*/
		@Excel(name = "预留号", width = 15)
   	@ApiModelProperty(value = "预留号")
    private java.lang.String attr4;
	/**备用5*/
		@Excel(name = "是否已生成", width = 15)
   	@ApiModelProperty(value = "是否已生成")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**加工编号*/
	@Excel(name = "加工编号", width = 15)
    @ApiModelProperty(value = "加工编号")
    private java.lang.String workNo;
	/**计划编号*/
	@Excel(name = "计划编号", width = 15)
    @ApiModelProperty(value = "计划编号")
    private java.lang.String planNo;
	/**计划行项目*/
	@Excel(name = "计划行项目", width = 15)
    @ApiModelProperty(value = "计划行项目")
    private java.lang.String planId;
	/**计划生产时间*/
	@Excel(name = "计划生产时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划生产时间")
    private java.util.Date planTime;
	/**生产线*/
	@Excel(name = "生产线", width = 15)
    @ApiModelProperty(value = "生产线")
    private java.lang.String workLine;
	/**班次*/
	@Excel(name = "班次", width = 15)
    @ApiModelProperty(value = "班次")
    @Dict(dictTable = "comconf_shift", dicText = "shift_name", dicCode = "shift_code")
    private java.lang.String workClass;
	/**加工车间*/
	@Excel(name = "加工车间", width = 15)
    @ApiModelProperty(value = "加工车间")
    private java.lang.String workFarm;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String workGoodsNo;
    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**加工数量*/
	@Excel(name = "加工数量", width = 15)
    @ApiModelProperty(value = "加工数量")
    private java.math.BigDecimal planNum;

	/**完成数量*/
	@Excel(name = "完成数量", width = 15)
    @ApiModelProperty(value = "完成数量")
    private java.math.BigDecimal conpleteNum;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
	/**加工完成时间*/
	@Excel(name = "加工完成时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "加工完成时间")
    private java.util.Date endTime;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**加工类型*/
	@Excel(name = "加工类型", width = 15)
    @ApiModelProperty(value = "加工类型")
    @Dict(dicCode = "process_type")
    private java.lang.String workType;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
    @ApiModelProperty(value = "优先级")
    @Dict(dicCode = "priority_level")
    private java.lang.String priority;
    /**仓库编号*/
    @Excel(name = "投料仓库编号", width = 15)
    @ApiModelProperty(value = "投料仓库编号")
    private java.lang.String whNo;
    /**关联单号*/
    @Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
    /**关联类型*/
    @Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    private java.lang.String linkType;
    /**是否逆向*/
    @Excel(name = "是否逆向", width = 15)
    @ApiModelProperty(value = "是否逆向")
    private java.lang.Integer isReverse;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**取消数量*/
     @Excel(name = "未配料数量", width = 15)
    @ApiModelProperty(value = "未配料数量")
    private BigDecimal clearNum;
    /**波次*/
    // @Excel(name = "波次", width = 15)
    @ApiModelProperty(value = "波次")
    private String bcNo;

    /**收货计划单号Oms*/
    @TableField(exist = false)
    @Excel(name = "未收货数量", width = 15)
    @ApiModelProperty(value = "未收货数量")
    private java.math.BigDecimal wqImNum;
    /**收货计划单号Oms*/
    @TableField(exist = false)
    @Excel(name = "本次收货数量", width = 15)
    @ApiModelProperty(value = "本次收货数量")
    private java.math.BigDecimal imNum;
    /**收货计划单号Oms*/
    @TableField(exist = false)
    @Excel(name = "本次收货箱数", width = 15)
    @ApiModelProperty(value = "本次收货箱数")
    private java.math.BigDecimal boxNum;
    @TableField(exist = false)
    @Excel(name = "箱规", width = 15)
    @ApiModelProperty(value = "箱规")
    private java.math.BigDecimal everyBoxNum;

    @TableField(exist = false)
    @Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String imBatchNo;
    @TableField(exist = false)
    @Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String proBatchNo;
    @TableField(exist = false)
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private java.lang.String factory;
    @TableField(exist = false)
    @Excel(name = "库存地点", width = 15)
    @ApiModelProperty(value = "库存地点")
    private java.lang.String lgort;

    /**销售计划号*/
    @Excel(name = "销售计划号", width = 15)
    @ApiModelProperty(value = "销售计划号")
    private java.lang.String salesPlanNo;

    /**排程编号*/
    @Excel(name = "排程编号", width = 15)
    @ApiModelProperty(value = "排程编号")
    private java.lang.String scheduleNo;

    /**BOM ID*/
    @Excel(name = "BOM ID", width = 15)
    @ApiModelProperty(value = "BOM ID")
    private java.lang.Long bomId;

    /**加工触发类型：MANUAL-手动，AUTO-SYSTEM 自动*/
    @Excel(name = "加工触发类型", width = 15)
    @ApiModelProperty(value = "加工触发类型")
    private java.lang.String triggerType;

}
