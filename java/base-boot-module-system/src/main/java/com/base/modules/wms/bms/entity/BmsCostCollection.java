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
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 成本归集
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Data
@TableName("bms_cost_collection")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="bms_cost_collection 对象", description="成本归集")
public class BmsCostCollection implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.Long collectionId;
    
	/**归集编号*/
	@Excel(name = "归集编号", width = 15)
    @ApiModelProperty(value = "归集编号")
    private java.lang.String collectionNo;
    
	/**归集日期*/
	@Excel(name = "归集日期", width = 20, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "归集日期")
    private java.util.Date collectionDate;
    
	/**成本对象类型（WORK_ORDER/SALES_ORDER/PROJECT）*/
	@Excel(name = "成本对象类型", width = 15, dicCode = "cost_obj_type")
    @ApiModelProperty(value = "成本对象类型")
    private java.lang.String costObjType;
    
	/**成本对象编号*/
	@Excel(name = "成本对象编号", width = 15)
    @ApiModelProperty(value = "成本对象编号")
    private java.lang.String costObjNo;
    
	/**成本对象名称*/
	@Excel(name = "成本对象名称", width = 15)
    @ApiModelProperty(value = "成本对象名称")
    private java.lang.String costObjName;
    
	/**材料成本*/
	@Excel(name = "材料成本", width = 15)
    @ApiModelProperty(value = "材料成本")
    private java.math.BigDecimal materialCost;
    
	/**人工成本*/
	@Excel(name = "人工成本", width = 15)
    @ApiModelProperty(value = "人工成本")
    private java.math.BigDecimal laborCost;
    
	/**制造费用*/
	@Excel(name = "制造费用", width = 15)
    @ApiModelProperty(value = "制造费用")
    private java.math.BigDecimal manufacturingCost;
    
	/**总成本*/
	@Excel(name = "总成本", width = 15)
    @ApiModelProperty(value = "总成本")
    private java.math.BigDecimal totalCost;
    
	/**数量*/
	@Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private java.math.BigDecimal qty;
    
	/**单位成本*/
	@Excel(name = "单位成本", width = 15)
    @ApiModelProperty(value = "单位成本")
    private java.math.BigDecimal unitCost;
    
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
    
	/**部门编码*/
	@Excel(name = "部门编码", width = 15)
    @ApiModelProperty(value = "部门编码")
    private java.lang.String deptCode;
    
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "collection_status")
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
    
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
