package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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

import static org.bouncycastle.asn1.x500.style.RFC4519Style.serialNumber;

/**
 * @Description: 任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("busi_task_im")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_task_im对象", description="任务-入库")
public class BusiTaskIm implements Serializable {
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
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @Excel(name = "更新人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "更新人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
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
	/**整托拣货*/
    @Excel(name = "整托拣货", width = 15)
   	@ApiModelProperty(value = "整托拣货")
    private java.lang.String attr1;
	/**整托出库的时候这里记录的是托盘总库存数*/
    @Excel(name = "检验数量", width = 15)
   	@ApiModelProperty(value = "检验数量")
    private java.lang.String attr2;
	/**下一个任务库存唯一编码*/
    @Excel(name = "下一个任务库存唯一编码", width = 15)
   	@ApiModelProperty(value = "下一个任务库存唯一编码")
    private java.lang.String attr3;
	/**当前库存的唯一编号*/
    @Excel(name = "当前库存的唯一编号", width = 15)
   	@ApiModelProperty(value = "当前库存的唯一编号")
    private java.lang.String attr4;
	/**历史任务id*/
    @Excel(name = "历史任务id", width = 15)
   	@ApiModelProperty(value = "历史任务id")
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
	@Excel(name = "任务类型", width = 15,dicCode = "operation")
    @ApiModelProperty(value = "任务类型")
    @Dict(dicCode = "operation")
    private java.lang.String taskType;
    /**行项目号*/
    @Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
	/**关联单据名称*/
	@Excel(name = "关联单据名称", width = 15)
    @ApiModelProperty(value = "关联单据名称")
    private java.lang.String linkName;
	/**源类型*/
	@Excel(name = "源类型", width = 15,dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @ApiModelProperty(value = "源类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String sourceType;
	/**源仓位*/
	@Excel(name = "源仓位", width = 15)
    @ApiModelProperty(value = "源仓位")
    private java.lang.String sourceStorage;
	/**目标类型*/
	@Excel(name = "目标类型", width = 15,dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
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
	@Excel(name = "班次", width = 15,dictTable = "comconf_shift", dicText = "shift_name", dicCode = "shift_code")
    @ApiModelProperty(value = "班次")
    @Dict(dictTable = "comconf_shift", dicText = "shift_name", dicCode = "shift_code")
    private java.lang.String workClass;
	/**请求人*/
	@Excel(name = "请求人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "请求人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String reqUser;
	/**开始时间*/
	@Excel(name = "开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    private java.util.Date reqTime;
	/**操作人*/
	@Excel(name = "操作人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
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
	@Excel(name = "任务优先级", width = 15,dicCode = "priority_level")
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
	/**标记*/
	@Excel(name = "标记", width = 15)
    @ApiModelProperty(value = "标记")
    private java.lang.String dealStatus;
	/**是否异常单*/
	@Excel(name = "是否异常单", width = 15,dicCode = "is_select")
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
	@Excel(name = "任务状态", width = 15,dicCode = "task_status")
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
    private java.lang.String whNo;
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
    /**越库id*/
    @Excel(name = "越库id", width = 15)
    @ApiModelProperty(value = "越库id")
    private java.lang.String yuekuId;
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
    /**来料类型*/
    @Excel(name = "来料类型", width = 15,dicCode = "im_Goods_Type")
    @ApiModelProperty(value = "来料类型")
    @Dict(dicCode = "im_Goods_Type")
    private java.lang.String imGoodsType;
    /**是否组单*/
    @Excel(name = "是否组单", width = 15)
    @ApiModelProperty(value = "是否组单")
    private java.lang.String isZd;
    /**每箱数量*/
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private java.lang.Integer boxNum;
    /**入库日期*/
    @Excel(name = "入库日期", width = 15)
    @ApiModelProperty(value = "入库日期")
    private java.lang.String imDate;

   /* *//**到货审核标识*//*
    @Excel(name = "到货审核标识", width = 15)
    @ApiModelProperty(value = "到货审核标识")
    private java.lang.String imSta;*/


    /**箱码*/
    @Excel(name = "箱码", width = 15)
    @ApiModelProperty(value = "箱码")
    private java.lang.String boxCode;

    /**袋子号*/
    @Excel(name = "袋子号", width = 15)
    @ApiModelProperty(value = "袋子号")
    private java.lang.String sackCode;


    /**物流单号*/
    @Excel(name = "物流单号", width = 15)
    @ApiModelProperty(value = "物流单号")
    private java.lang.String expressNo;


    /**体积*/
    @ApiModelProperty(value = "体积")
    @TableField(exist = false)
    private java.lang.String sumvolume;


    /**重量*/
    @ApiModelProperty(value = "重量")
    @TableField(exist = false)
    private java.lang.String sumztnw;

    /**条数*/
    @ApiModelProperty(value = "条数")
    @TableField(exist = false)
    private java.lang.String ts;



    /**扫描数量*/
    @Excel(name = "扫描数量", width = 15)
    @ApiModelProperty(value = "扫描数量")
    private java.math.BigDecimal scanNum;


    /**oms订单号*/
    @Excel(name = "oms订单号", width = 15)
    @ApiModelProperty(value = "oms订单号")
    private java.lang.String omsOrderid;

    /**使用状态*/
    @Excel(name = "使用状态", width = 15)
    @ApiModelProperty(value = "使用状态")
    private java.lang.String useType;

    /**bdt库存类型*/
    @Excel(name = "bdt库存类型", width = 15)
    @ApiModelProperty(value = "bdt库存类型")
    private java.lang.String bdtKctype;


    /**理货审批*/
    @Excel(name = "理货审批", width = 15)
    @ApiModelProperty(value = "理货审批")
    private java.lang.String examineStatus;


    /**订单拦截*/
    @ApiModelProperty(value = "订单拦截")
    private java.lang.String orderIntercept;

    /**报关状态*/
    @ApiModelProperty(value = "报关状态")
    private java.lang.String CustomsClearance;

    /**物料条码*/
    @ApiModelProperty(value = "物料条码")
    @TableField(exist = false)
    private java.lang.String barCode;


    /**订单类型*/
    @ApiModelProperty(value = "订单类型")
    @TableField(exist = false)
    private java.lang.String typeoforder;


    /**仓库单号*/
    @ApiModelProperty(value = "仓库单号")
//    @TableField(exist = false)
    @Excel(name = "仓库单号", width = 15)
    private java.lang.String warehouseCode;
    /**仓库单号*/
    @ApiModelProperty(value = "产品链路")
    @TableField(exist = false)
    @Excel(name = "产品链路", width = 15)
    private java.lang.String productLink;

    /**BIN值*/
    @Excel(name = "BIN值", width = 15)
    @ApiModelProperty(value = "BIN值")
    private java.lang.String binv;


    //TODO  HL  start
    /**设备编码值*/
    @Excel(name = "设备编码", width = 15)
    @ApiModelProperty(value = "设备编码")
    private java.lang.String equipmentcode;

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

    public Object getSerialNumber() {
        return serialNumber;
    }

    //end

}
