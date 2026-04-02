package com.base.boot.basecloud.wms.basic.entity;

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
 * @Description: base_unnormal
 * @Author: base-boot
 * @Date:   2022-04-14
 * @Version: V1.0
 */
@Data
@TableName("base_unnormal")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_unnormal对象", description="base_unnormal")
public class BaseUnnormal implements Serializable {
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
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
	//@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	//@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	//@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//@Excel(name = "租户字段", width = 15))
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**异常编号*/
	@Excel(name = "异常编号", width = 15)
    @ApiModelProperty(value = "异常编号")
    private java.lang.String unnormalNo;
	/**异常名称*/
	@Excel(name = "异常名称", width = 15)
    @ApiModelProperty(value = "异常名称")
    private java.lang.String unnormalName;
	/**任务类型*/
	@Excel(name = "任务类型", width = 15, dicCode = "operation")
	@Dict(dicCode = "operation")
    @ApiModelProperty(value = "任务类型")
    private java.lang.String taskType;
	/**异常说明*/
	@Excel(name = "异常说明", width = 15)
    @ApiModelProperty(value = "异常说明")
    private java.lang.String unnormalDesc;
}
