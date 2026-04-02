package com.base.boot.basecloud.wms.basic.vo;

import java.util.List;

import com.base.boot.basecloud.wms.basic.entity.BaseSupBinItem;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 供应商签约仓位表
 * @Author: base-boot
 * @Date:   2022-04-21
 * @Version: V1.0
 */
@Data
@ApiModel(value="base_sup_binPage对象", description="供应商签约仓位表")
public class BaseSupBinPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
    private String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**租户*/
	//	@Excel(name = "租户", width = 15)
	@ApiModelProperty(value = "租户")
    private String tenantId;
	/**是否删除*/
	//@Excel(name = "是否删除", width = 15)
	@ApiModelProperty(value = "是否删除")
    private String isDel;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
	@ApiModelProperty(value = "供应商编码")
    private String supplyNo;
	/**中文名称*/
	@Excel(name = "中文名称", width = 15)
	@ApiModelProperty(value = "中文名称")
    private String supplyZhName;
	/**签约仓位数量*/
	@Excel(name = "签约仓位数量", width = 15)
	@ApiModelProperty(value = "签约仓位数量")
    private java.math.BigDecimal binSum;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private String remark;

	@ExcelCollection(name="供应商固定仓位")
	@ApiModelProperty(value = "供应商固定仓位")
	private List<BaseSupBinItem> baseSupBinItemList;

}
