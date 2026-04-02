package com.base.modules.wms.config.entity;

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
 * @Description: 配置表-策略-仓库策略
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Data
@TableName("conf_strategy_wh")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="conf_strategy_wh对象", description="配置表-策略-仓库策略")
public class ConfStrategyWh implements Serializable {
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
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15, dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
	@Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
	/**操作*/
	@Excel(name = "操作", width = 15)
    @ApiModelProperty(value = "操作")
    @Dict(dicCode = "operation")
    private java.lang.String taskOp;
	/**仓储类型标识编号*/
	@Excel(name = "仓储类型标识编号", width = 15, dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
	@Dict(dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
    @ApiModelProperty(value = "仓储类型标识编号")
    private java.lang.String matStorTypeNo;
	/**库存类型*/
	@Excel(name = "库存类型", width = 15)
    @ApiModelProperty(value = "库存类型")
    private java.lang.String stockType;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
    @Dict(dicCode = "priority_level")
    @ApiModelProperty(value = "优先级")
    private java.lang.String priority;
    /**订单类型*/
    @Excel(name = "订单类型", width = 15)
    @ApiModelProperty(value = "订单类型")
    @Dict(dicCode = "order_type_all")
    private java.lang.String orderType;
	/**1*/
	@Excel(name = "1", width = 15)
    @ApiModelProperty(value = "1")
    private java.lang.String storType1;
	/**2*/
	@Excel(name = "2", width = 15)
    @ApiModelProperty(value = "2")
    private java.lang.String storType2;
	/**3*/
	@Excel(name = "3", width = 15)
    @ApiModelProperty(value = "3")
    private java.lang.String storType3;
	/**4*/
	@Excel(name = "4", width = 15)
    @ApiModelProperty(value = "4")
    private java.lang.String storType4;
	/**5*/
	@Excel(name = "5", width = 15)
    @ApiModelProperty(value = "5")
    private java.lang.String storType5;
	/**6*/
	@Excel(name = "6", width = 15)
    @ApiModelProperty(value = "6")
    private java.lang.String storType6;
	/**7*/
	@Excel(name = "7", width = 15)
    @ApiModelProperty(value = "7")
    private java.lang.String storType7;
	/**8*/
	@Excel(name = "8", width = 15)
    @ApiModelProperty(value = "8")
    private java.lang.String storType8;
	/**9*/
	@Excel(name = "9", width = 15)
    @ApiModelProperty(value = "9")
    private java.lang.String storType9;
	/**10*/
	@Excel(name = "10", width = 15)
    @ApiModelProperty(value = "10")
    private java.lang.String storType10;
}
