package com.base.modules.wms.di.entity;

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
 * @Description: 数据集成
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Data
@TableName("di_it_method")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="di_it_method对象", description="数据集成")
public class DiItMethod implements Serializable {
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
	//@Excel(name = "逻辑删除", width = 15)
   //	 @ApiModelProperty(value = "逻辑删除")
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
	/**集成编号*/
	@Excel(name = "集成编号", width = 15)
    @ApiModelProperty(value = "集成编号")
    private java.lang.String diItNo;
	/**集成名称*/
	@Excel(name = "集成名称", width = 15)
    @ApiModelProperty(value = "集成名称")
    private java.lang.String diItName;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**采集规则编号*/
	@Excel(name = "采集规则编号", width = 15)
    @ApiModelProperty(value = "采集规则编号")
    private java.lang.String diItRuleNo;
	/**采集规则名称*/
	@Excel(name = "采集规则名称", width = 15)
    @ApiModelProperty(value = "采集规则名称")
    private java.lang.String diItRuleName;
	/**源类型*/
	@Excel(name = "源类型", width = 15)
    @ApiModelProperty(value = "源类型")
    private java.lang.String diDsType;
	/**源数据源*/
	@Excel(name = "源数据源", width = 15)
    @ApiModelProperty(value = "源数据源")
    private java.lang.String diDatasource;
	/**源状态*/
	@Excel(name = "源状态", width = 15)
    @ApiModelProperty(value = "源状态")
    private java.lang.String diSstatus;
	/**源数据*/
	@Excel(name = "源数据", width = 15)
    @ApiModelProperty(value = "源数据")
    private java.lang.String diSdata;
	/**源API*/
	@Excel(name = "源API", width = 15)
    @ApiModelProperty(value = "源API")
    private java.lang.String diSapi;
	/**源SQL*/
	@Excel(name = "源SQL", width = 15)
    @ApiModelProperty(value = "源SQL")
    private java.lang.String diSsql;
	/**目的类型*/
	@Excel(name = "目的类型", width = 15)
    @ApiModelProperty(value = "目的类型")
    private java.lang.String diDdsType;
	/**目的数据源*/
	@Excel(name = "目的数据源", width = 15)
    @ApiModelProperty(value = "目的数据源")
    private java.lang.String diDdatasource;
	/**目的状态*/
	@Excel(name = "目的状态", width = 15)
    @ApiModelProperty(value = "目的状态")
    private java.lang.String diDstatus;
	/**目的数据*/
	@Excel(name = "目的数据", width = 15)
    @ApiModelProperty(value = "目的数据")
    private java.lang.String diDdata;
	/**目的API*/
	@Excel(name = "目的API", width = 15)
    @ApiModelProperty(value = "目的API")
    private java.lang.String diDapi;
	/**目的SQL*/
	@Excel(name = "目的SQL", width = 15)
    @ApiModelProperty(value = "目的SQL")
    private java.lang.String diDsql;
}
