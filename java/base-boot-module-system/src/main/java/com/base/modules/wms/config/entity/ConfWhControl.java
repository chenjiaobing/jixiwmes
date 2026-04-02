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
 * @Description: 配置表-组织定义-仓库控制参数
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Data
@TableName("conf_wh_control")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="conf_wh_control对象", description="配置表-组织定义-仓库控制参数")
public class 	ConfWhControl implements Serializable {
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
	/**每次分拣车数*/
	@Excel(name = "每次分拣车数", width = 15)
   	@ApiModelProperty(value = "每次分拣车数")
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
	/**重量单位*/
	@Excel(name = "重量单位", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
	@Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "重量单位")
    private java.lang.String weightUnit;
	/**体积单位*/
	@Excel(name = "体积单位", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
	@Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "体积单位")
    private java.lang.String volumeUnit;
	/**第一缺省单位*/
	@Excel(name = "第一缺省单位", width = 15, dicCode = "wh_defalut_unit")
	@Dict(dicCode = "wh_defalut_unit")
    @ApiModelProperty(value = "第一缺省单位")
    private java.lang.String defalutUnit;
	/**第二缺省单位*/
	@Excel(name = "第二缺省单位", width = 15, dicCode = "wh_defalut_unit")
	@Dict(dicCode = "wh_defalut_unit")
    @ApiModelProperty(value = "第二缺省单位")
    private java.lang.String secondUnit;
	/**时间单位/绩效数据*/
	@Excel(name = "时间单位/绩效数据", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
	@Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "时间单位/绩效数据")
    private java.lang.String timeUnit;
	/**冻结方式*/
	@Excel(name = "冻结方式", width = 15, dicCode = "wh_frozen_type")
	@Dict(dicCode = "wh_frozen_type")
    @ApiModelProperty(value = "冻结方式")
    private java.lang.String frozenType;
	/**容量检查*/
	@Excel(name = "容量检查", width = 15, dicCode = "wh_msg")
	@Dict(dicCode = "wh_msg")
    @ApiModelProperty(value = "容量检查")
    private java.lang.String capMsgType;
	/**批量数据（RT）*/
	@Excel(name = "批量数据（RT）", width = 15, dicCode = "wh_msg")
	@Dict(dicCode = "wh_msg")
    @ApiModelProperty(value = "批量数据（RT）")
    private java.lang.String batchMsgType;
	/**作业数据*/
	@Excel(name = "作业数据", width = 15, dicCode = "wh_msg")
	@Dict(dicCode = "wh_msg")
    @ApiModelProperty(value = "作业数据")
    private java.lang.String opMsgType;
	/**部分分拣*/
	@Excel(name = "部分分拣", width = 15, dicCode = "wh_pick")
	@Dict(dicCode = "wh_pick")
    @ApiModelProperty(value = "部分分拣")
    private java.lang.Integer pickType;

	/**理货审批*/
	@Excel(name = "理货审批", width = 15, dicCode = "理货审批")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "理货审批")
	private java.lang.String tallyType;


	/**理货审批*/
	@Excel(name = "批次倒挂", width = 15, dicCode = "批次倒挂")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "批次倒挂")
	private java.lang.String pcFuchsia;

	/**扫码控制数量*/
	@Excel(name = "扫码控制数量", width = 15, dicCode = "扫码控制数量")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "扫码控制数量")
	private java.lang.String EwnCount;
	/**启用SPS*/
	@Excel(name = "启用SPS", width = 15, dicCode = "启用SPS")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "启用SPS")
	private java.lang.String isActSps;
	/**SPS启用双人拣货*/
	@Excel(name = "SPS启用双人拣货", width = 15, dicCode = "SPS启用双人拣货")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "SPS启用双人拣货")
	private java.lang.String isDouble;
	/**启用三方入库控制*/
	@Excel(name = "启用三方入库控制", width = 15, dicCode = "启用三方入库控制")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "启用SPS")
	private java.lang.String isActDsf;
	/**sps亮灯个数*/
	@Excel(name = "sps亮灯个数", width = 15)
	@ApiModelProperty(value = "sps亮灯个数")
	private java.lang.String numd;
	/**是否第三方库*/
	@Excel(name = "是否第三方库", width = 15)
	@ApiModelProperty(value = "是否第三方库")
	private java.lang.String isDsf;
}
