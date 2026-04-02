package com.base.boot.basecloud.wms.inbound.entity;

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
 * @Description: 计划管理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Data
@TableName("busi_plan")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_plan对象", description="计划管理")
public class BusiPlan implements Serializable {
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
	//@Excel(name = "逻辑删除", width = 15)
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
	/**已上线数量*/
    @Excel(name = "已上线数量", width = 15)
   	@ApiModelProperty(value = "已上线数量")
    private java.lang.String attr4;
	/**本次上线数量前端展示*/
    @Excel(name = "本次上线数量", width = 15)
   	@ApiModelProperty(value = "本次上线数量前端展示")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**生产单号*/
	@Excel(name = "生产单号", width = 15)
    @ApiModelProperty(value = "生产单号")
    private java.lang.String mesNo;
	/**计划编号*/
	@Excel(name = "计划编号", width = 15)
    @ApiModelProperty(value = "计划编号")
    private java.lang.String planNo;
	/**计划行项目*/
	@Excel(name = "计划行项目", width = 15)
    @ApiModelProperty(value = "计划行项目")
    private java.lang.String planId;
	/**排班顺序*/
	@Excel(name = "排班顺序", width = 15)
    @ApiModelProperty(value = "排班顺序")
    private java.lang.String seq;
	/**计划类型*/
	@Excel(name = "计划类型", width = 15)
    @ApiModelProperty(value = "计划类型")
    private java.lang.String planType;
	/**单据方向*/
	@Excel(name = "单据方向", width = 15)
    @ApiModelProperty(value = "单据方向")
    private java.lang.String planDire;
	/**成品编码*/
	@Excel(name = "成品编码", width = 15)
    @ApiModelProperty(value = "成品编码")
    private java.lang.String vsnCode;
    /**成品名称*/
    @Excel(name = "成品名称", width = 15)
    @ApiModelProperty(value = "成品名称")
    private java.lang.String fulfilProd;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private java.math.BigDecimal planNum;
    /**单位*/
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
	/**计划生产时间*/
	@Excel(name = "计划生产时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划生产时间")
    private java.util.Date planTime;
	/**生产线*/
	@Excel(name = "生产线", width = 15)
    @ApiModelProperty(value = "生产线")
    private java.lang.String workLine;
	/**班次*/
	@Excel(name = "班次", width = 15, dicCode = "bc")
	@Dict(dicCode = "bc")
    @ApiModelProperty(value = "班次")
    private java.lang.String workClass;
	/**计划人*/
	@Excel(name = "计划人", width = 15)
    @ApiModelProperty(value = "计划人")
    private java.lang.String planUser;
	/**计划下达时间*/
	@Excel(name = "计划下达时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划下达时间")
    private java.util.Date arriveTime;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**关联计划编号*/
	@Excel(name = "关联计划编号", width = 15)
    @ApiModelProperty(value = "关联计划编号")
    private java.lang.String linkPlanNo;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
    @ApiModelProperty(value = "优先级")
    private java.lang.String priority;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;

	/**实际数量*/
	@Excel(name = "实际数量", width = 15)
    @ApiModelProperty(value = "实际数量")
    private java.math.BigDecimal actualNum;
	/**是否虚拟件*/
	@Excel(name = "是否虚拟件", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否虚拟件")
    private java.lang.Integer isXuni;
	/**工位*/
	@Excel(name = "工位", width = 15)
    @ApiModelProperty(value = "工位")
    private java.lang.String workSeat;
	/**提前准备时间*/
	@Excel(name = "提前准备时间", width = 15)
    @ApiModelProperty(value = "提前准备时间")
    private java.lang.String beforePlanDate;
	/**是否逆向*/
	@Excel(name = "是否逆向", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否逆向")
    private java.lang.Integer isReverse;
	/**产线消耗数量*/
	@Excel(name = "产线消耗数量", width = 15)
    @ApiModelProperty(value = "产线消耗数量")
    private java.math.BigDecimal cxxhNum;

    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
    /**订单开始时间*/
    @Excel(name = "订单开始时间", width = 15)
    @ApiModelProperty(value = "订单开始时间")
    private java.lang.String middleId;
    /**组件需求日期*/
    @Excel(name = "组件需求日期", width = 15)
    @ApiModelProperty(value = "组件需求日期")
    private java.lang.String needDate;
    /**本次上线数量临时记录*/
    @Excel(name = "本次上线数量临时记录", width = 15)
    @ApiModelProperty(value = "本次上线数量临时记录")
    private java.math.BigDecimal theNum;
}
