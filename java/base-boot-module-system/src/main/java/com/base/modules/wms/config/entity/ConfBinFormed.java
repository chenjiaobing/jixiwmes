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
 * @Description: 配置表-仓位-仓位结构
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Data
@TableName("conf_bin_formed")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="conf_bin_formed对象", description="配置表-仓位-仓位结构")
public class ConfBinFormed implements Serializable {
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
	/**存储类型编号*/
	@Excel(name = "存储类型编号", width = 15, dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
	@Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @ApiModelProperty(value = "存储类型编号")
    private java.lang.String storTypeNo;
	/**仓位类型*/
	@Excel(name = "仓位类型", width = 15, dictTable = "conf_bin_type", dicText = "bin_type_desc", dicCode = "bin_type")
	@Dict(dictTable = "conf_bin_type", dicText = "bin_type_desc", dicCode = "bin_type")
    @ApiModelProperty(value = "仓位类型")
    private java.lang.String binType;
	/**模板*/
	@Excel(name = "模板", width = 15)
    @ApiModelProperty(value = "模板")
    private java.lang.String tempNo;
	/**结构*/
	@Excel(name = "结构", width = 15)
    @ApiModelProperty(value = "结构")
    private java.lang.String binStru;
	/**开始值*/
	@Excel(name = "开始值", width = 15)
    @ApiModelProperty(value = "开始值")
    private java.lang.String binStartNo;
	/**终止值*/
	@Excel(name = "终止值", width = 15)
    @ApiModelProperty(value = "终止值")
    private java.lang.String binEndNo;
	/**增量*/
	@Excel(name = "增量", width = 15)
    @ApiModelProperty(value = "增量")
    private java.lang.String binInc;
}
