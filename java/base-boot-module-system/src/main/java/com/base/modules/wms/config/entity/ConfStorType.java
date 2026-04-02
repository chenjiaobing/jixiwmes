package com.base.modules.wms.config.entity;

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

/**
 * @Description: 配置表-组织定义-存储类型
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Data
@TableName("conf_stor_type")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="conf_stor_type对象", description="配置表-组织定义-存储类型")
public class ConfStorType implements Serializable {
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
	/**是否允许重复使用托盘*/
	@Excel(name = "是否允许重复使用托盘", width = 15)
   	@ApiModelProperty(value = "是否允许重复使用托盘")
    private java.lang.String attr1;
	/**备用3*/
//	@Excel(name = "备用3", width = 15)
//   	@ApiModelProperty(value = "备用3")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "x轴", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "y轴", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**排序字段*/
	@Excel(name = "排序字段", width = 15)
   	@ApiModelProperty(value = "排序字段")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15, dictTable = "conf_wh", dicText = "warehouse_code", dicCode = "warehouse_code")
	@Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
	/**存储类型编号*/
	@Excel(name = "存储类型编号", width = 15)
    @ApiModelProperty(value = "存储类型编号")
	@Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String storTypeNo;
	/**存储类型名称*/
	@Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private java.lang.String storTypeName;
	/**是否启用容器管理*/
	@Excel(name = "是否启用容器管理", width = 15)
    @ApiModelProperty(value = "是否启用容ConfStrategyWh器管理")
    private java.lang.Integer conManIs;
	/**存储类型是标识点*/
	@Excel(name = "存储类型是标识点", width = 15)
    @ApiModelProperty(value = "存储类型是标识点")
    private java.lang.Integer logicStorTypeIs;
	/**堆放策略*/
	@Excel(name = "堆放策略", width = 15, dicCode = "stor_df_type")
	@Dict(dicCode = "stor_df_type")
    @ApiModelProperty(value = "堆放策略")
    private java.lang.String dfType;
	/**是否需要入库确认*/
	@Excel(name = "是否需要入库确认", width = 15)
    @ApiModelProperty(value = "是否需要入库确认")
    private java.lang.Integer chkGr;
	/**确认时检测目标仓位*/
	@Excel(name = "确认时检测目标仓位", width = 15, dicCode = "stor_chk_gr_bin")
	@Dict(dicCode = "stor_chk_gr_bin")
    @ApiModelProperty(value = "确认时检测目标仓位")
    private java.lang.String chkGrBin;
	/**混储*/
	@Excel(name = "混储", width = 15, dicCode = "stor_mixed_type")
	@Dict(dicCode = "stor_mixed_type")
    @ApiModelProperty(value = "混储")
    private java.lang.String mixedStor;
	/**增加库存*/
	@Excel(name = "增加库存", width = 15, dicCode = "stor_add_type")
	@Dict(dicCode = "stor_add_type")
    @ApiModelProperty(value = "增加库存")
    private java.lang.String addStock;
	/**保留过量交货*/
	@Excel(name = "保留过量交货", width = 15)
    @ApiModelProperty(value = "保留过量交货")
    private java.lang.Integer ovAllow;
	/**能力检测方法*/
	@Excel(name = "能力检测方法", width = 15, dicCode = "stor_chk_ol_type")
	@Dict(dicCode = "stor_chk_ol_type")
    @ApiModelProperty(value = "能力检测方法")
    private java.lang.String chkOlType;
	/**作业能力*/
	@Excel(name = "作业能力", width = 15)
    @ApiModelProperty(value = "作业能力")
    private java.lang.Integer opAbility;
	/**容器检测激活*/
	@Excel(name = "容器检测激活", width = 15)
    @ApiModelProperty(value = "容器检测激活")
    private java.lang.Integer conChk;
	/**存储区检测激活*/
	@Excel(name = "存储区检测激活", width = 15)
    @ApiModelProperty(value = "存储区检测激活")
    private java.lang.Integer stoAreaChk;
	/**入库冻结*/
	@Excel(name = "入库冻结", width = 15, dicCode = "stor_gr_gi_frozen")
	@Dict(dicCode = "stor_gr_gi_frozen")
    @ApiModelProperty(value = "入库冻结")
    private java.lang.String grFrozenType;
	/**分配标识点存储类型*/
	@Excel(name = "分配标识点存储类型", width = 15, dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
	@Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @ApiModelProperty(value = "分配标识点存储类型")
    private java.lang.String logicStorType;
	/**入库触发事件类型*/
	@Excel(name = "入库触发事件类型", width = 15, dicCode = "stor_gr_trg_event")
	@Dict(dicCode = "stor_gr_trg_event")
    @ApiModelProperty(value = "入库触发事件类型")
    private java.lang.String grTrgEvent;
	/**移动策略*/
	@Excel(name = "移动策略", width = 15, dicCode = "stor_moving_type")
	@Dict(dicCode = "stor_moving_type")
    @ApiModelProperty(value = "移动策略")
    private java.lang.String movingType;
	/**需要出库确认*/
	@Excel(name = "需要出库确认", width = 15)
    @ApiModelProperty(value = "需要出库确认")
    private java.lang.Integer giConfirm;
	/**允许负库存*/
	@Excel(name = "允许负库存", width = 15)
    @ApiModelProperty(value = "允许负库存")
    private java.lang.Integer lossStock;
	/**全出库激活*/
	@Excel(name = "全出库激活", width = 15)
    @ApiModelProperty(value = "全出库激活")
    private java.lang.Integer qckAct;
	/**返回库存到相同仓位*/
	@Excel(name = "返回库存到相同仓位", width = 15)
    @ApiModelProperty(value = "返回库存到相同仓位")
    private java.lang.Integer returnSameBin;
	/**执行零库存检查*/
	@Excel(name = "执行零库存检查", width = 15)
    @ApiModelProperty(value = "执行零库存检查")
    private java.lang.Integer zeroStockChk;
	/**整个存储单元数量*/
	@Excel(name = "整个存储单元数量", width = 15)
    @ApiModelProperty(value = "整个存储单元数量")
    private java.lang.Integer allGi;
	/**存储单元整数转移*/
	@Excel(name = "存储单元整数转移", width = 15)
    @ApiModelProperty(value = "存储单元整数转移")
    private java.lang.Integer allGiMove;
	/**出库冻结*/
	@Excel(name = "出库冻结", width = 15, dicCode = "stor_gr_gi_frozen")
	@Dict(dicCode = "stor_gr_gi_frozen")
    @ApiModelProperty(value = "出库冻结")
    private java.lang.String giFrozen;
	/**分配捡配点存储类型*/
	@Excel(name = "分配捡配点存储类型", width = 15, dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
	@Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @ApiModelProperty(value = "分配捡配点存储类型")
    private java.lang.String pickStorType;
	/**退回仓库类型*/
	@Excel(name = "退回仓库类型", width = 15, dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
	@Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @ApiModelProperty(value = "退回仓库类型")
    private java.lang.String returnStorType;
	/**出库触发事件类型*/
	@Excel(name = "出库触发事件类型", width = 15, dicCode = "stor_gr_trg_event")
	@Dict(dicCode = "stor_gr_trg_event")
    @ApiModelProperty(value = "出库触发事件类型")
    private java.lang.String giTrgEvent;
	/**库存类型*/
	@Excel(name = "库存类型", width = 15)
    @ApiModelProperty(value = "库存类型")
    private java.lang.String stockType;
	/**入库任务类型*/
	@Excel(name = "入库任务类型", width = 15)
	@ApiModelProperty(value = "入库任务类型")
	private java.lang.String imTaskType;
	/**出库任务类型*/
	@Excel(name = "出库任务类型", width = 15)
	@ApiModelProperty(value = "出库任务类型")
	private java.lang.String omTaskType;
	/**流程类型*/
	@Excel(name = "流程类型", width = 15)
	@ApiModelProperty(value = "流程类型")
	private java.lang.String actType;
}
