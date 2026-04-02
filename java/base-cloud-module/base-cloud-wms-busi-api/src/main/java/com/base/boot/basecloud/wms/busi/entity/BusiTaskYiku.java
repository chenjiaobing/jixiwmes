package com.base.boot.basecloud.wms.busi.entity;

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
 * @Description: 移库任务
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Data
@TableName("busi_task_yiku")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_task_yiku对象", description="移库任务")
public class BusiTaskYiku implements Serializable {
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
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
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
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**库存类型*/
	@Excel(name = "库存类型", width = 15)
    @ApiModelProperty(value = "库存类型")
    private java.lang.String attr1;
	/**良品库存数*/
	@Excel(name = "良品库存数", width = 15)
    @ApiModelProperty(value = "良品库存数")
    private java.lang.String attr2;
	/**下一个库存唯一编号*/
	@Excel(name = "下一个库存唯一编号", width = 15)
    @ApiModelProperty(value = "下一个库存唯一编号")
    private java.lang.String attr3;
	/**当前库存唯一编号*/
	@Excel(name = "当前库存唯一编号", width = 15)
    @ApiModelProperty(value = "当前库存唯一编号")
    private java.lang.String attr4;
	/**临时库存数*/
	@Excel(name = "临时库存数", width = 15)
    @ApiModelProperty(value = "临时库存数")
    private java.lang.String attr5;
	/**租户字段*/
	//@Excel(name = "租户字段", width = 15))
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**任务单号*/
	@Excel(name = "任务单号", width = 15)
    @ApiModelProperty(value = "任务单号")
    private java.lang.String taskNo;
	/**任务类型*/
	@Excel(name = "任务类型", width = 15)
    @ApiModelProperty(value = "任务类型")
    private java.lang.String taskType;
	/**关联单据名称*/
	@Excel(name = "关联单据名称", width = 15)
    @ApiModelProperty(value = "关联单据名称")
    private java.lang.String linkName;
	/**源类型*/
	@Excel(name = "源类型", width = 15)
    @ApiModelProperty(value = "源类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String sourceType;
	/**源仓位*/
	@Excel(name = "源仓位", width = 15)
    @ApiModelProperty(value = "源仓位")
    private java.lang.String sourceStorage;

	/**任务数量*/
	@Excel(name = "任务数量", width = 15)
    @ApiModelProperty(value = "任务数量")
    private java.math.BigDecimal taskNum;
	/**任务单位*/
	@Excel(name = "任务单位", width = 15)
    @ApiModelProperty(value = "任务单位")
    private java.lang.String taskUnit;
	/**已完成数量*/
	@Excel(name = "已完成数量", width = 15)
    @ApiModelProperty(value = "已完成数量")
    private java.math.BigDecimal completeNum;
	/**单位是否转换*/
	@Excel(name = "单位是否转换", width = 15)
    @ApiModelProperty(value = "单位是否转换")
    private java.lang.Integer isChange;
	/**班次*/
	@Excel(name = "班次", width = 15)
    @ApiModelProperty(value = "班次")
    private java.lang.String workClass;
	/**请求人*/
	@Excel(name = "请求人", width = 15)
    @ApiModelProperty(value = "请求人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String reqUser;
	/**请求时间*/
	@Excel(name = "请求时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "请求时间")
    private java.util.Date reqTime;
	/**操作人*/
	@Excel(name = "操作人", width = 15)
    @ApiModelProperty(value = "操作人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String operUser;
	/**最后操作时间*/
	@Excel(name = "最后操作时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "最后操作时间")
    private java.util.Date operTime;
	/**标准工时(分)*/
	@Excel(name = "标准工时(分)", width = 15)
    @ApiModelProperty(value = "标准工时(分)")
    private java.math.BigDecimal standardHour;
	/**处理时限（分）*/
	@Excel(name = "处理时限（分）", width = 15)
    @ApiModelProperty(value = "处理时限（分）")
    private java.math.BigDecimal limitHour;
	/**任务优先级*/
	@Excel(name = "任务优先级", width = 15)
    @ApiModelProperty(value = "任务优先级")
    @Dict(dicCode = "priority_level")
    private java.lang.String priority;
	/**审核人*/
	@Excel(name = "审核人", width = 15)
    @ApiModelProperty(value = "审核人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String approUser;
	/**最后审核时间*/
	@Excel(name = "最后审核时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "最后审核时间")
    private java.util.Date approTime;
	/**处理状态*/
	@Excel(name = "处理状态", width = 15)
    @ApiModelProperty(value = "处理状态")
    @Dict(dicCode = "deal_status")
    private java.lang.String dealStatus;
	/**是否异常单*/
	@Excel(name = "是否异常单", width = 15)
    @ApiModelProperty(value = "是否异常单")
    @Dict(dicCode = "is_select")
    private java.lang.Integer isUnnormal;
	/**生产批次*/
	@Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private java.lang.String produceBatchNo;
	/**生产日期*/
	@Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String imBatchNo;
	/**附件ID*/
	@Excel(name = "附件ID", width = 15)
    @ApiModelProperty(value = "附件ID")
    private java.lang.String fileId;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**任务状态*/
	@Excel(name = "任务状态", width = 15)
    @ApiModelProperty(value = "任务状态")
    @Dict(dicCode = "task_status")
    private java.lang.String taskStatus;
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
	/**行项目号*/
	@Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
	/**托盘编号*/
	@Excel(name = "托盘编号", width = 15)
    @ApiModelProperty(value = "托盘编号")
    private java.lang.String stackNo;
	/**是否越库*/
	@Excel(name = "是否越库", width = 15)
    @ApiModelProperty(value = "是否越库")
    private java.lang.Integer isYueku;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**仓库编码*/
	@Excel(name = "仓库编码", width = 15)
    @ApiModelProperty(value = "仓库编码")
    private java.lang.String warehouseCode;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;

    /**移库原因*/
    @Excel(name = "移库原因", width = 15)
    @ApiModelProperty(value = "移库原因")
    private java.lang.String yikuDesc;


    /**bdt增值服务编号*/
    @Excel(name = "bdt增值服务编号", width = 15)
    @ApiModelProperty(value = "bdt增值服务编号")
    private java.lang.String serviceCode;

    /**可用类型*/
    @Excel(name = "可用类型", width = 15)
    @ApiModelProperty(value = "可用类型")
    @Dict(dicCode = "use_type")
    private java.lang.String useType;
    /**物料转移接口是否同步*/
    @Excel(name = "物料转移接口是否同步", width = 15)
    @ApiModelProperty(value = "物料转移接口是否同步")
    private java.lang.String isSync;
    /**订单取消*/
    @ApiModelProperty(value = "订单取消")
    private java.lang.String djqx;



    /**目标生产批次*/
    @Excel(name = "目标生产批次", width = 15)
    @ApiModelProperty(value = "目标生产批次")
    private java.lang.String tarProduceBatchNo;
    /**目标生产日期*/
    @Excel(name = "目标生产日期", width = 15)
    @ApiModelProperty(value = "目标生产日期")
    private java.lang.String tarImBatchNo;
    /**目标物料件号*/
    @Excel(name = "目标物料件号", width = 15)
    @ApiModelProperty(value = "目标物料件号")
    private java.lang.String tarGoodsNo;
    /**目标物料名称*/
    @Excel(name = "目标物料名称", width = 15)
    @ApiModelProperty(value = "目标物料名称")
    private java.lang.String tarGoodsName;
    /**目标仓库编码*/
    @Excel(name = "目标仓库编码", width = 15)
    @ApiModelProperty(value = "目标仓库编码")
    private java.lang.String tarWhNo;
    /**目标供应商编码*/
    @Excel(name = "目标供应商编码", width = 15)
    @ApiModelProperty(value = "目标供应商编码")
    private java.lang.String tarSuplyCode;
    /**目标供应商名称*/
    @Excel(name = "目标供应商名称", width = 15)
    @ApiModelProperty(value = "目标供应商名称")
    private java.lang.String tarSuplyName;



    /**目标类型*/
    @Excel(name = "目标类型", width = 15)
    @ApiModelProperty(value = "目标类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String tarType;
    /**目标仓位*/
    @Excel(name = "目标仓位", width = 15)
    @ApiModelProperty(value = "目标仓位")
    private java.lang.String tarStorage;
    /**确认数量*/
    @Excel(name = "确认数量", width = 15)
    @ApiModelProperty(value = "确认数量")
    private java.math.BigDecimal confirmNum;
    /**目标托盘编号*/
    @Excel(name = "目标托盘编号", width = 15)
    @ApiModelProperty(value = "目标托盘编号")
    private java.lang.String tarStackNo;
}
