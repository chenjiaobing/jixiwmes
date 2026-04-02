package com.base.boot.basecloud.wms.outbound.vo;

import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;

/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@ApiModel(value="busi_omPage对象", description="出库主表")
public class BusiOmImportRbPage {

	/**仓库编号*/
//	@Excel(name = "仓库编号", width = 15, dictTable = "conf_wh", dicText = "warehouse_code", dicCode = "warehouse_code")
	@Excel(name = "仓库编号")
	@Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
	private java.lang.String warehouseCode;
	@Excel(name = "出库单号", width = 15)
	@ApiModelProperty(value = "出库单号")
	private String omNo;
	/**计划类型*/
	@Excel(name = "计划类型", width = 15)
	@ApiModelProperty(value = "计划类型")
	@Dict(dicCode = "order_type_all")
	private java.lang.String omType;
	/**需求部门*/
	@Excel(name = "需求部门", width = 15)
	@ApiModelProperty(value = "需求部门")
	private java.lang.String needDept;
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
	/**优先级*/
	@Excel(name = "优先级", width = 15)
	@ApiModelProperty(value = "优先级")
	@Dict(dicCode = "priority_level")
	private java.lang.String priority;
	/**体积*/
	@Excel(name = "体积", width = 15)
	@ApiModelProperty(value = "体积")
	private java.lang.String attr2;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
	private java.lang.String remark;
	/**状态*/
//	@Excel(name = "状态", width = 15)
	@ApiModelProperty(value = "状态")
	private java.lang.String status;
	@ExcelCollection(name="出库详细表")
	@ApiModelProperty(value = "出库详细表")
	private List<BusiOmImportInfoRb> busiOmInfoList;

	/**车型*/
	@Excel(name = "车型", width = 15)
	@ApiModelProperty(value = "车型")
	private String motorcyCle;
	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
	@ApiModelProperty(value = "联系方式")
	private String contAct;
}
