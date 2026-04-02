package com.base.modules.wms.bms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @Description: 计费规则主
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Data
@ApiModel(value="bms_cost_rule_hPage对象", description="计费规则主")
public class BmsCostRuleHPageExcel {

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
	//	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
	@ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
	/**备用1*/
	//	@Excel(name = "备用1", width = 15)
	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
	//	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**合同编号*/
	@Excel(name = "合同编号", width = 15)
	@ApiModelProperty(value = "合同编号")
    private String contNo;
	/**合同名称*/
	@Excel(name = "合同名称", width = 15)
	@ApiModelProperty(value = "合同名称")
    private String contName;
	/**规则编号*/
	@Excel(name = "规则编号", width = 15)
	@ApiModelProperty(value = "规则编号")
    private String costRuleNo;
	/**规则名称*/
	@Excel(name = "规则名称", width = 15)
	@ApiModelProperty(value = "规则名称")
    private String costRuleName;
	/**费用编号*/
	@Excel(name = "费用编号", width = 15)
	@ApiModelProperty(value = "费用编号")
    private String costNo;
	/**费用名称*/
	@Excel(name = "费用名称", width = 15)
	@ApiModelProperty(value = "费用名称")
    private String costName;
	/**来源类型编号*/
	@Excel(name = "来源类型编号", width = 15)
	@ApiModelProperty(value = "来源类型编号")
    private String costSNo;
	/**来源类型名称*/
	@Excel(name = "来源类型名称", width = 15)
	@ApiModelProperty(value = "来源类型名称")
    private String costSName;
	/**计费对象类型*/
	@Excel(name = "计费对象类型", width = 15)
	@ApiModelProperty(value = "计费对象类型")
    private String costObjType;
	/**计费对象编号*/
	@Excel(name = "计费对象编号", width = 15)
	@ApiModelProperty(value = "计费对象编号")
    private String costObjNo;
	/**计费对象名称*/
	@Excel(name = "计费对象名称", width = 15)
	@ApiModelProperty(value = "计费对象名称")
    private String costObjName;
	/**最低收费*/
	@Excel(name = "最低收费", width = 15)
	@ApiModelProperty(value = "最低收费")
    private java.math.BigDecimal costMin;
	/**最高收费*/
	@Excel(name = "最高收费", width = 15)
	@ApiModelProperty(value = "最高收费")
    private java.math.BigDecimal costMax;
	/**计费周期*/
	@Excel(name = "计费周期", width = 15)
	@ApiModelProperty(value = "计费周期")
    private String costPeriod;
	/**有效开始时间*/
	@Excel(name = "有效开始时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "有效开始时间")
    private Date costValidBegin;
	/**有效结束时间*/
	@Excel(name = "有效结束时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "有效结束时间")
    private Date costValidEnd;
	/**单号*/
	@Excel(name = "折扣率", width = 15)
	@ApiModelProperty(value = "折扣率")
	private java.lang.String zhekouLv;
	/**单号*/
	@Excel(name = "折扣时间", width = 15)
	@ApiModelProperty(value = "折扣时间")
	private java.lang.String zhekouTime;
	/**单号*/
	@Excel(name = "折扣类型", width = 15)
	@ApiModelProperty(value = "折扣类型")
	private java.lang.String zhekouType;
	/**计费类型*/
	@Excel(name = "计费类型", width = 15)
	@ApiModelProperty(value = "计费类型")
	private java.lang.String costTypeNo;
	/**计费类型*/
	@Excel(name = "计费类型名称", width = 15)
	@ApiModelProperty(value = "计费类型名称")
	private java.lang.String costTypeName;
	/**开始数量*/
	@Excel(name = "开始数量", width = 15)
	@ApiModelProperty(value = "开始数量")
	private java.math.BigDecimal beginSum;
	/**结束数量*/
	@Excel(name = "结束数量", width = 15)
	@ApiModelProperty(value = "结束数量")
	private java.math.BigDecimal endSum;
	/**单位*/
	@Excel(name = "单位", width = 15)
	@ApiModelProperty(value = "单位")
	private java.lang.String unit;
	/**不含税价*/
	@Excel(name = "不含税价", width = 15)
	@ApiModelProperty(value = "不含税价")
	private java.math.BigDecimal costUnit;
	/**税率*/
	@Excel(name = "税率", width = 15)
	@ApiModelProperty(value = "税率")
	private java.math.BigDecimal costSl;
	/**含税价*/
	@Excel(name = "含税价", width = 15)
	@ApiModelProperty(value = "含税价")
	private java.math.BigDecimal costHsj;
	/**原含税价*/
	@Excel(name = "原含税价", width = 15)
	@ApiModelProperty(value = "原含税价")
	private java.math.BigDecimal costYhsj;
	/**货币*/
	@Excel(name = "货币", width = 15)
	@ApiModelProperty(value = "货币")
	private java.lang.String costHb;


	/**区间开始数量*/
	@Excel(name = "区间开始数量", width = 15)
	@ApiModelProperty(value = "区间开始数量")
	private java.math.BigDecimal qjbeginSum;
	/**结束数量*/
	@Excel(name = "区间结束数量", width = 15)
	@ApiModelProperty(value = "区间结束数量")
	private java.math.BigDecimal qjendSum;

	/**单位数量*/
	@Excel(name = "单位数量", width = 15)
	@ApiModelProperty(value = "单位数量")
	private java.math.BigDecimal unitnumber;


	/**区间价格*/
	@Excel(name = "区间价格", width = 15)
	@ApiModelProperty(value = "区间价格")
	private java.math.BigDecimal qjPrice;

}
