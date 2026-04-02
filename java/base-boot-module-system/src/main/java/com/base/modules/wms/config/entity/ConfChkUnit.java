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
 * @Description: 配置表-盘点-定义盘点缺省值
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Data
@TableName("conf_chk_unit")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="conf_chk_unit对象", description="配置表-盘点-定义盘点缺省值")
public class ConfChkUnit implements Serializable {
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

    @Excel(name = "是否自动确认", width = 15)
    @ApiModelProperty(value = "是否自动确认")
    @Dict(dicCode = "is_select")
    private java.lang.String attr1;

    @Excel(name = "是否输入数量", width = 15)
    @ApiModelProperty(value = "是否输入数量")
    @Dict(dicCode = "is_select")
    private java.lang.String attr2;

    @Excel(name = "是否扫描序列号", width = 15)
    @ApiModelProperty(value = "是否扫描序列号")
    @Dict(dicCode = "is_select")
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
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
	/**存储类型编号*/
	@Excel(name = "存储类型编号", width = 15)
    @ApiModelProperty(value = "存储类型编号")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String storTypeNo;
	/**物料数量*/
	@Excel(name = "物料数量", width = 15)
    @ApiModelProperty(value = "物料数量")
    @Dict(dicCode = "is_select")
    private java.lang.Integer matCount;
	/**无仓位*/
	@Excel(name = "无仓位", width = 15)
    @ApiModelProperty(value = "无仓位")
    @Dict(dicCode = "is_select")
    private java.lang.Integer noBin;
	/**物料号*/
	@Excel(name = "物料号", width = 15)
    @ApiModelProperty(value = "物料号")
    @Dict(dicCode = "is_select")
    private java.lang.Integer matNo;
	/**盘点类型*/
	@Excel(name = "盘点类型", width = 15)
    @ApiModelProperty(value = "盘点类型")
    @Dict(dicCode = "chk_type")
    private java.lang.String chkType;
	/**盘点周期*/
	@Excel(name = "盘点周期", width = 15)
    @ApiModelProperty(value = "盘点周期")
    private java.lang.String chkCycle;
	/**是否动碰盘*/
	@Excel(name = "是否动碰盘", width = 15)
    @ApiModelProperty(value = "是否动碰盘")
    @Dict(dicCode = "is_select")
    private java.lang.String isMovePlate;
	/**物料组*/
//    @Excel(name = "物料组", width = 15, dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
//    @Dict(dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
    @Excel(name = "物料组", width = 15)
    @ApiModelProperty(value = "物料组")
    @Dict(dicCode = "goods_group")
    private java.lang.String goodsGroup;
	/**盘点负责人*/
    @Excel(name = "盘点组", width = 15, dictTable = "v_busi_chk_user_group", dicText = "conf_item", dicCode = "conf_item")
    @Dict(dictTable = "v_busi_chk_user_group", dicText = "conf_item", dicCode = "conf_item")
    private java.lang.String chkUser;
    /**本次执行结果*/
    @Excel(name = "本次执行结果", width = 15)
    @ApiModelProperty(value = "本次执行结果")
    private java.lang.String curExecResult;
    /**下次执行时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "下次执行时间")
    private java.util.Date nextExecTime;
}
