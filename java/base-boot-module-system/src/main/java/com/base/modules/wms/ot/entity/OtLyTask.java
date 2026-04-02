package com.base.modules.wms.ot.entity;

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
 * @Description: 领用任务表
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Data
@TableName("ot_ly_task")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ot_ly_task对象", description="领用任务表")
public class OtLyTask implements Serializable {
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
	/**来料类型*/
	@Excel(name = "来料类型", width = 15)
   	@ApiModelProperty(value = "来料类型")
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
   	@ApiModelProperty(value = "源托盘")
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
	/**子任务单号*/
	@Excel(name = "子任务单号", width = 15)
    @ApiModelProperty(value = "子任务单号")
    private java.lang.String itemTaskNo;
	/**子任务类型*/
	@Excel(name = "子任务类型", width = 15)
    @ApiModelProperty(value = "子任务类型")
	@Dict(dicCode = "operation")
    private java.lang.String itemTaskType;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
	/**关联类型*/
	@Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    private java.lang.String linkType;
	/**关联行项目号*/
	@Excel(name = "关联行项目号", width = 15)
    @ApiModelProperty(value = "关联行项目号")
    private java.lang.String linkLineItemNo;
	/**请求人*/
	@Excel(name = "请求人", width = 15)
    @ApiModelProperty(value = "请求人")
    private java.lang.String reqUser;
	/**请求人名称*/
	@Excel(name = "请求人名称", width = 15)
    @ApiModelProperty(value = "请求人名称")
    private java.lang.String reqUserName;
	/**操作人*/
	@Excel(name = "操作人", width = 15)
    @ApiModelProperty(value = "操作人")
    private java.lang.String operUser;
	/**操作人名称*/
	@Excel(name = "操作人名称", width = 15)
    @ApiModelProperty(value = "操作人名称")
    private java.lang.String operUserName;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
	/**生产日期*/
	@Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String imBatchNo;
	/**供应商总库存*/
	@Excel(name = "供应商总库存", width = 15)
    @ApiModelProperty(value = "供应商总库存")
    private java.math.BigDecimal supStock;
	/**批次数量*/
	@Excel(name = "批次数量", width = 15)
    @ApiModelProperty(value = "批次数量")
    private java.math.BigDecimal batchStock;
	/**总数量*/
	@Excel(name = "总数量", width = 15)
    @ApiModelProperty(value = "总数量")
    private java.math.BigDecimal orderSum;
	/**不合格数量*/
	@Excel(name = "不合格数量", width = 15)
    @ApiModelProperty(value = "不合格数量")
    private java.math.BigDecimal ngNum;
	/**需回收数量*/
	@Excel(name = "需回收数量", width = 15)
    @ApiModelProperty(value = "需回收数量")
    private java.math.BigDecimal returnSum;
	/**回收仓位*/
	@Excel(name = "回收仓位", width = 15)
    @ApiModelProperty(value = "回收仓位")
    private java.lang.String returnBinNo;
	/**责任单位编码*/
	@Excel(name = "责任单位编码", width = 15   )
//	@Dict(dictTable = "ot_ly_reldep", dicText = "rel_dep_name", dicCode = "rel_dep_no")
    @ApiModelProperty(value = "责任单位编码")
    private java.lang.String relDepNo;
	/**责任单位名称*/
	@Excel(name = "责任单位名称", width = 15)
    @ApiModelProperty(value = "责任单位名称")
    private java.lang.String relDepName;
	/**不良原因编码*/
	@Excel(name = "不良原因编码", width = 15 )
//	@Dict(dictTable = "ot_ly_ngreason", dicText = "ng_desc", dicCode = "ng_no")
    @ApiModelProperty(value = "不良原因编码")
    private java.lang.String ngNo;
	/**不良原因名称*/
	@Excel(name = "不良原因名称", width = 15)
    @ApiModelProperty(value = "不良原因名称")
    private java.lang.String ngDesc;
	/**处理建议编码*/
	@Excel(name = "处理建议编码", width = 15 )
//	@Dict(dictTable = "ot_ly_oper", dicText = "oper_desc", dicCode = "oper_no")
    @ApiModelProperty(value = "处理建议编码")
    private java.lang.String operNo;
	/**处理建议名称*/
	@Excel(name = "处理建议名称", width = 15)
    @ApiModelProperty(value = "处理建议名称")
    private java.lang.String operDesc;
	/**不合格描述*/
	@Excel(name = "不合格描述", width = 15)
    @ApiModelProperty(value = "不合格描述")
    private java.lang.String ngOperDesc;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**工废还是料废*/
	@Excel(name = "工废还是料废", width = 15)
    @ApiModelProperty(value = "工废还是料废")
    private java.lang.String scrapStatus;
	/**领用类型*/
	@Excel(name = "领用类型", width = 15)
	@ApiModelProperty(value = "领用类型")
	private java.lang.String lyType;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
	@ApiModelProperty(value = "仓库编号")
	private java.lang.String warehouseCode;
	/**确认数量*/
	@Excel(name = "确认数量", width = 15)
	@ApiModelProperty(value = "确认数量")
	private java.lang.Integer completeNum;
}
