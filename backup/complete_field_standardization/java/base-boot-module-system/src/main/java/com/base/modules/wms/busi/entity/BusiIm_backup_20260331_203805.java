package com.base.modules.wms.busi.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 入库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_im对象", description="入库主表")
@Data
@TableName("busi_im")
public class BusiIm implements Serializable {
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
//	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
    @Excel(name = "标记", width = 15)
   	@ApiModelProperty(value = "标记")
    private java.lang.String attr1;
	/**库存类型lp或blp*/
    @Excel(name = "库存类型lp或blp", width = 15)
   	@ApiModelProperty(value = "库存类型lp或blp")
    private java.lang.String attr2;
	/**请求任务号：值（1,2） 1：正常分配库区库位 2：只分配立库区2巷道库位*/
    @Excel(name = "请求任务号", width = 15)
   	@ApiModelProperty(value = "请求任务号")
    private java.lang.String attr3;
	/**容器号*/
    @Excel(name = "容器号", width = 15)
   	@ApiModelProperty(value = "容器号")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**收货计划单号*/
	@Excel(name = "收货计划单号", width = 15)
    @ApiModelProperty(value = "收货计划单号")
    private java.lang.String imNo;
	/**订单类型*/
	@Excel(name = "订单类型", width = 15)
    @ApiModelProperty(value = "订单类型")
    @Dict(dicCode = "order_type")
    private java.lang.String orderType;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
	/**客户单号*/
	@Excel(name = "客户单号", width = 15)
    @ApiModelProperty(value = "客户单号")
    private java.lang.String cusNo;
	/**月台编码*/
	@Excel(name = "月台编码", width = 15)
    @ApiModelProperty(value = "月台编码")
    private java.lang.String platformCode;
	/**是否预约*/
	@Excel(name = "是否预约", width = 15)
    @ApiModelProperty(value = "是否预约")
    @Dict(dicCode = "is_select")
    private java.lang.Integer isYuyue;
	/**预计到货时间*/
	@Excel(name = "预计到货时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "预计到货时间")
    private java.util.Date expectTime;
	/**实际到货时间*/
	@Excel(name = "实际到货时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "实际到货时间")
    private java.util.Date actTime;
    /**入厂时间*/
    @Excel(name = "入厂时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "入厂时间")
    private java.util.Date rcTime;
	/**司机*/
	@Excel(name = "司机", width = 15)
    @ApiModelProperty(value = "司机")
    private java.lang.String driver;
	/**司机电话*/
	@Excel(name = "司机电话", width = 15)
    @ApiModelProperty(value = "司机电话")
    private java.lang.String driverTel;
	/**车号*/
	@Excel(name = "车号", width = 15)
    @ApiModelProperty(value = "车号")
    private java.lang.String carNo;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**是否盛具回空*/
	@Excel(name = "是否盛具回空", width = 15)
    @ApiModelProperty(value = "是否盛具回空")
    private java.lang.Integer isEmptyContainer;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
    @Dict(dicCode = "priority_level")
    @ApiModelProperty(value = "优先级")
    private java.lang.String priority;
    /**仓库编号*/
    @Excel(name = "发出仓库", width = 15)
    @ApiModelProperty(value = "发出仓库")
    private java.lang.String fromWhNo;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String whNo;
    /**需求时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "需求时间")
    private java.util.Date needTime;
    /**状态*/
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
    /**是否生成*/
    @Excel(name = "是否生成", width = 15)
    @ApiModelProperty(value = "是否生成")
    private java.lang.String isGenerate;
    /**关联单号*/
    @Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
    /**关联类型*/
    @Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    private java.lang.String linkType;
    /**附件*/
    @Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    private java.lang.String fileId;
    /**审批状态*/
    @Excel(name = "审批状态", width = 15)
    @ApiModelProperty(value = "审批状态")
    private java.lang.String actStatus;
    /**打印次数*/
    @Excel(name = "打印次数", width = 15)
    @ApiModelProperty(value = "打印次数")
    private java.lang.Integer printNum;
    /**货物来源*/
    @Excel(name = "货物来源", width = 15)
    @ApiModelProperty(value = "货物来源")
    @Dict(dicCode = "sh_place")
    private java.lang.String shPlace;
    /**是否同步*/
    @Excel(name = "是否同步", width = 15)
    @ApiModelProperty(value = "是否同步")
    private java.lang.String isSync;


    @Excel(name = "理货维度", width = 15)
    @ApiModelProperty(value = "理货维度")
    private java.lang.String tallyType;

    /**收货计划单号Oms*/
    @TableField(exist = false)
    @Excel(name = "收货计划单号Oms", width = 15)
    @ApiModelProperty(value = "收货计划单号Oms")
    private java.lang.String imNos;

    @Excel(name = "oms订单号", width = 15)
    @ApiModelProperty(value = "oms订单号")
    private java.lang.String omsOrderid;

    /*bdt订单状态**/
    @Excel(name = "bdt订单状态", width = 15)
    @ApiModelProperty(value = "bdt订单状态")
    private java.lang.String state;

    /*bdt订单状态**/
    @Excel(name = "理货数量", width = 15)
    @ApiModelProperty(value = "理货数量")
    private java.lang.String tallyNumber;


    /*订单类型**/
    @Excel(name = "订单类型", width = 15)
    @ApiModelProperty(value = "订单类型")
    private java.lang.String typeoforder;

    /*确认人**/
    @Excel(name = "确认人", width = 15)
    @ApiModelProperty(value = "确认人")
    private java.lang.String qrr;

   /* *//*bdt订单退款状态**//*
    @Excel(name = "bdt订单退款状态", width = 15)
    @ApiModelProperty(value = "bdt订单退款状态")
    private java.lang.String orderTkStatus;

    *//*bdt订单取消状态**//*
    @Excel(name = "bdt订单取消状态", width = 15)
    @ApiModelProperty(value = "bdt订单取消状态")
    private java.lang.String orderQxStatus;*/

    /*订单类型**/
    @Excel(name = "正常理货", width = 15)
    @ApiModelProperty(value = "正常理货")
    private java.lang.String lhSta;

    /*订单类型**/
    @Excel(name = "异常理货", width = 15)
    @ApiModelProperty(value = "异常理货")
    private java.lang.String lhStayc;

    /**jsonBdt*/
    @ApiModelProperty(value = "jsonBdt")
    private java.lang.String jsonBdt;



    /**orderRtStatus*/
    @ApiModelProperty(value = "订单实时状态")
    private java.lang.String orderRtStatus;

    //TODO @TableField(exist = false) 未查询数据库 HL start
    @TableField(exist = false)
    @ApiModelProperty(value = "入库月台")
    private java.lang.String platId;

    @TableField(exist = false)
    @ApiModelProperty(value = "运输车牌号")
    private java.lang.String carNum;

    @TableField(exist = false)
    @ApiModelProperty(value = "准运证号")
    private java.lang.String passId;

    @ApiModelProperty(value = "起始位置")
    private java.lang.String positionFrom;

    @ApiModelProperty(value = "目的区域")
    private java.lang.String areaTo;

    //HL end

    /**仓单状态*/
    @ApiModelProperty(value = "仓单状态")
    private java.lang.String whStatus;

    /**仓单附件*/
    @ApiModelProperty(value = "仓单附件")
    private java.lang.String whAttach;

    /**是否已调度*/
    @TableField(exist = false)
    @ApiModelProperty(value = "是否已调度")
    private java.lang.String isInTaskIm;

    /**采购申请单号*/
    @Excel(name = "采购申请单号", width = 15)
    @ApiModelProperty(value = "采购申请单号")
    private java.lang.String purchaseReqNo;

    /**预约单号*/
    @Excel(name = "预约单号", width = 15)
    @ApiModelProperty(value = "预约单号")
    private java.lang.String appointmentNo;

    /**关联销售计划号*/
    @Excel(name = "关联销售计划号", width = 15)
    @ApiModelProperty(value = "关联销售计划号")
    private java.lang.String salesPlanNo;
}
