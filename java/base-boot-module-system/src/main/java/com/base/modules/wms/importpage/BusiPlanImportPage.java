package com.base.modules.wms.importpage;


import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Data
public class BusiPlanImportPage implements Serializable {

	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**生产单号*/
	@Excel(name = "生产单号", width = 15)
    @ApiModelProperty(value = "生产单号")
    private String mesNo;
	/**计划编号*/
	@Excel(name = "计划编号", width = 15)
    @ApiModelProperty(value = "计划编号")
    private String planNo;
	/**计划行项目*/
	@Excel(name = "计划行项目", width = 15)
    @ApiModelProperty(value = "计划行项目")
    private String planId;
	/**排班顺序*/
	@Excel(name = "排班顺序", width = 15)
    @ApiModelProperty(value = "排班顺序")
    private String seq;
	/**计划类型*/
	@Excel(name = "计划类型", width = 15)
    @ApiModelProperty(value = "计划类型")
    private String planType;
	/**单据方向*/
	@Excel(name = "单据方向", width = 15)
    @ApiModelProperty(value = "单据方向")
    private String planDire;
	/**成品编码*/
	@Excel(name = "成品编码", width = 15)
    @ApiModelProperty(value = "成品编码")
    private String vsnCode;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private BigDecimal planNum;
	/**计划生产时间*/
	@Excel(name = "计划生产时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划生产时间")
    private Date planTime;
	/**生产线*/
	@Excel(name = "生产线", width = 15)
    @ApiModelProperty(value = "生产线")
    private String workLine;
	/**班次*/
	@Excel(name = "班次", width = 15, dicCode = "bc")
	@Dict(dicCode = "bc")
    @ApiModelProperty(value = "班次")
    private String workClass;
	/**计划人*/
	@Excel(name = "计划人", width = 15)
    @ApiModelProperty(value = "计划人")
    private String planUser;
	/**计划下达时间*/
	@Excel(name = "计划下达时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划下达时间")
    private Date arriveTime;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String status;
	/**关联计划编号*/
	@Excel(name = "关联计划编号", width = 15)
    @ApiModelProperty(value = "关联计划编号")
    private String linkPlanNo;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
    @ApiModelProperty(value = "优先级")
    private String priority;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
	/**成品名称*/
	@Excel(name = "成品名称", width = 15)
    @ApiModelProperty(value = "成品名称")
    private String fulfilProd;
	/**工位*/
	@Excel(name = "工位", width = 15)
    @ApiModelProperty(value = "工位")
    private String workSeat;
	/**提前准备时间*/
	@Excel(name = "提前准备时间", width = 15)
    @ApiModelProperty(value = "提前准备时间")
    private String beforePlanDate;
	/**是否逆向*/
	@Excel(name = "是否逆向", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否逆向")
    private Integer isReverse;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
}
