package com.base.modules.wms.bms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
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
import java.util.Date;

/**
 * @Description: 成本分摊规则
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Data
@TableName("bms_alloc_rule")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="bms_alloc_rule 对象", description="成本分摊规则")
public class BmsAllocRule implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.Long ruleId;
    
	/**规则编号*/
	@Excel(name = "规则编号", width = 15)
    @ApiModelProperty(value = "规则编号")
    private java.lang.String ruleNo;
    
	/**规则名称*/
	@Excel(name = "规则名称", width = 15)
    @ApiModelProperty(value = "规则名称")
    private java.lang.String ruleName;
    
	/**分摊维度（DEPT/WH/SUPPLIER/MATERIAL_GROUP/ORDER）*/
	@Excel(name = "分摊维度", width = 15, dicCode = "alloc_dimension")
    @ApiModelProperty(value = "分摊维度")
    private java.lang.String allocDimension;
    
	/**分摊基数（LABOR_HOURS/MACHINE_HOURS/QTY/AMOUNT）*/
	@Excel(name = "分摊基数", width = 15)
    @ApiModelProperty(value = "分摊基数")
    private java.lang.String allocBase;
    
	/**费用类型编号*/
	@Excel(name = "费用类型编号", width = 15)
    @ApiModelProperty(value = "费用类型编号")
    private java.lang.String costTypeNo;
    
	/**是否启用*/
	@Excel(name = "是否启用", width = 15, dicCode = "enable_flag")
    @ApiModelProperty(value = "是否启用")
    private java.lang.String enableFlag;
    
	/**备注*/
	@Excel(name = "备注", width = 30)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
    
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
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
    
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
}
