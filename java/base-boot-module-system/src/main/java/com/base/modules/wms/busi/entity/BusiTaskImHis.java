package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.*;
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
import java.math.BigDecimal;

/**
 * @Description: 历史任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("busi_task_im_his")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_task_im_his对象", description="历史任务-入库")
public class    BusiTaskImHis implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String createBy;
	/**创建日期*/
    @Excel(name = "创建日期", width = 15, format = "yyyy-MM-dd HH:mm:ss")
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
//	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**任务单号*/
	@Excel(name = "任务单号", width = 15)
    @ApiModelProperty(value = "任务单号")
    private java.lang.String taskNo;
	/**任务类型*/
	@Excel(name = "任务类型", width = 15)
    @ApiModelProperty(value = "任务类型")
    @Dict(dicCode = "operation")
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
	/**目标类型*/
	@Excel(name = "目标类型", width = 15)
    @ApiModelProperty(value = "目标类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String tarType;
	/**目标仓位*/
	@Excel(name = "目标仓位", width = 15)
    @ApiModelProperty(value = "目标仓位")
    private java.lang.String tarStorage;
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
	@Excel(name = "单位是否转换", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "单位是否转换")
    private java.lang.Integer isChange;
	/**班次*/
	@Excel(name = "班次", width = 15)
    @ApiModelProperty(value = "班次")
    @Dict(dictTable = "comconf_shift", dicText = "shift_name", dicCode = "shift_code")
    private java.lang.String workClass;
	/**请求人*/
	@Excel(name = "请求人", width = 15)
    @ApiModelProperty(value = "请求人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String reqUser;
	/**请求时间*/
	@Excel(name = "请求时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "请求时间")
    private java.util.Date reqTime;
	/**操作人*/
	@Excel(name = "操作人", width = 15)
    @ApiModelProperty(value = "操作人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String operUser;
	/**最后操作时间*/
	@Excel(name = "最后操作时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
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
    /**计划类型*/
    @Excel(name = "计划类型", width = 15)
    @ApiModelProperty(value = "计划类型")
    private java.lang.String approUser;
    /**上线时间*/
    @Excel(name = "上线时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "上线时间")
    private java.util.Date approTime;
	/**是否已生成动碰盘*/
	@Excel(name = "处理状态", width = 15)
    @ApiModelProperty(value = "处理状态")
//    @Dict(dicCode = "is_select")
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
	@Excel(name = "关联类型", width = 15,dicCode = "task_link_type")
    @ApiModelProperty(value = "关联类型")
    @Dict(dicCode = "task_link_type")
    private java.lang.String linkType;
	/**关联行项目号*/
	@Excel(name = "关联行项目号", width = 15)
    @ApiModelProperty(value = "关联行项目号")
    private java.lang.String linkLineItemNo;
	/**备份时间*/
	@Excel(name = "备份时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "备份时间")
    private java.util.Date bakTime;
    /**关联行项目号*/
    @Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
    /**源托盘码*/
    @Excel(name = "源托盘码", width = 15)
    @ApiModelProperty(value = "源托盘码")
    private java.lang.String sourceStackNo;
    /**托盘码*/
    @Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private java.lang.String stackNo;
    /**是否越库*/
    @Excel(name = "是否越库", width = 15)
    @ApiModelProperty(value = "是否越库")
    private java.lang.String isYueku;
    /**是否越库*/
    @Excel(name = "是否越库", width = 15)
    @ApiModelProperty(value = "是否越库")
    private java.lang.String yuekuId;
    /**物料件号*/
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
    /**托盘码*/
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
    /**复核数量*/
    @Excel(name = "复核数量", width = 15)
    @ApiModelProperty(value = "复核数量")
    private java.math.BigDecimal confirmNum;
    /**关联id*/
    @Excel(name = "关联id", width = 15)
    @ApiModelProperty(value = "关联id")
    private java.lang.String linkId;
    /**送检标记*/
    @Excel(name = "送检标记", width = 15)
    @ApiModelProperty(value = "送检标记")
    private java.lang.String songjianFlag;
    /**来料类型*/
    @Excel(name = "来料类型", width = 15)
    @ApiModelProperty(value = "来料类型")
    private java.lang.String imGoodsType;
    /**返修标志*/
    @Excel(name = "返修标志", width = 15)
    @ApiModelProperty(value = "返修标志")
    private java.lang.String fxFlag;
    /**不良品数量*/
    @Excel(name = "不良品数量", width = 15)
    @ApiModelProperty(value = "不良品数量")
    private java.math.BigDecimal ngNum;
    /**班次日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "班次日期")
    private java.util.Date workClassDate;
    /**是否组单*/
    @Excel(name = "是否组单", width = 15)
    @ApiModelProperty(value = "是否组单")
    private java.lang.String isZd;
    /**每箱数量*/
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private java.lang.Integer boxNum;
    /**箱码*/
    @Excel(name = "箱码", width = 15)
    @ApiModelProperty(value = "箱码")
    private java.lang.String boxCode;
    /**入库日期*/
    @Excel(name = "入库日期", width = 15)
    @ApiModelProperty(value = "入库日期")
    private java.lang.String imDate;
    /**袋子号*/
    @Excel(name = "袋子号", width = 15)
    @ApiModelProperty(value = "袋子号")
    private java.lang.String sackCode;

    /**物流单号*/
    @Excel(name = "物流单号", width = 15)
    @ApiModelProperty(value = "物流单号")
    private java.lang.String expressNo;
    /**扫描数量*/
    @Excel(name = "扫描数量", width = 15)
    @ApiModelProperty(value = "扫描数量")
    private java.math.BigDecimal scanNum;

    /**bdt库存类型*/
    @Excel(name = "bdt库存类型", width = 15)
    @ApiModelProperty(value = "bdt库存类型")
    private java.lang.String bdtKctype;

    /**oms订单号*/
    @Excel(name = "凭证号", width = 15)
    @ApiModelProperty(value = "凭证号")
    private java.lang.String omsOrderid;

    /**使用状态*/
    @Excel(name = "使用状态", width = 15)
    @ApiModelProperty(value = "使用状态")
    private java.lang.String useType;

    /**订单拦截*/
    @ApiModelProperty(value = "订单拦截")
    private java.lang.String orderIntercept;

    /**报关状态*/
    @ApiModelProperty(value = "报关状态")
    private java.lang.String CustomsClearance;
    /**BIN值*/
    @Excel(name = "BIN值", width = 15)
    @ApiModelProperty(value = "BIN值")
    private java.lang.String binv;


    @Excel(name = "调入货主", width = 15)
    @ApiModelProperty(value = "调入货主")
    @TableField(exist = false)
    private java.lang.String huozhu;

    //TODO HL  start
    /**设备编码*/
    @Excel(name = "设备编码", width = 15)
    @ApiModelProperty(value = "设备编码")
    private java.lang.String equipmentcode;

    /**备用字段*/
    /**起始位置*/
    @Excel(name = "起始位置", width = 15)
    @ApiModelProperty(value = "起始位置")
    private java.lang.String attr6;

    /**起始类型*/
    @Excel(name = "起始类型", width = 15)
    @ApiModelProperty(value = "起始类型")
    private java.lang.String attr7;

    /**目的类型*/
    @Excel(name = "目的类型", width = 15)
    @ApiModelProperty(value = "目的类型")
    private java.lang.String attr8;

    /**备用字段*/
    @Excel(name = "attr9", width = 15)
    @ApiModelProperty(value = "attr9")
    private java.lang.String attr9;

    /**备用字段*/
    @Excel(name = "attr10", width = 15)
    @ApiModelProperty(value = "attr10")
    private java.lang.String attr10;

    //end

    /**库存数量(件)*/
    @TableField(exist = false)
    @Excel(name = "库存数量(件)", width = 15)
    @ApiModelProperty(value = "库存数量(件)")
    private BigDecimal jStockNum;

    /**库存数量(万支)*/
    @TableField(exist = false)
    @Excel(name = "库存数量(万支)", width = 15)
    @ApiModelProperty(value = "库存数量(万支)")
    private BigDecimal wStockNum;
}
