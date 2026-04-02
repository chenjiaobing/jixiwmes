package com.base.boot.basecloud.wms.basic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 工厂日历排班表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
@Data
@TableName("base_schedule_info")
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_schedule_info对象", description="工厂日历排班表")
public class BaseScheduleInfo implements Serializable {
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
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
	/**员工编号*/
	@Excel(name = "员工编号", width = 15)
    @ApiModelProperty(value = "员工编号")
    private java.lang.String userNo;
	/**员工姓名*/
	@Excel(name = "员工姓名", width = 15)
    @ApiModelProperty(value = "员工姓名")
    private java.lang.String userName;
	/**员工技能*/
	@Excel(name = "员工技能", width = 15)
    @ApiModelProperty(value = "员工技能")
    private java.lang.String userSkill;
	/**员工部门*/
	@Excel(name = "员工部门", width = 15)
    @ApiModelProperty(value = "员工部门")
    private java.lang.String orgCode;
	/**部门名称*/
	@Excel(name = "部门名称", width = 15)
    @ApiModelProperty(value = "部门名称")
    private java.lang.String orgCodeName;
	/**员工操作优先级*/
	@Excel(name = "员工操作优先级", width = 15)
    @ApiModelProperty(value = "员工操作优先级")
    private java.lang.String priority;
	/**员工关联物料组*/
	@Excel(name = "员工关联物料组", width = 15)
    @ApiModelProperty(value = "员工关联物料组")
    private java.lang.String groupType;
	/**排班日期月份*/
    @Excel(name = "排班日期月份", width = 15)
    @ApiModelProperty(value = "排班日期月份")
    private String planDate;
    /**排班日*/
    @Excel(name = "排班日", width = 20)
    @ApiModelProperty(value = "排班日")
    private Integer planDay;
	/**排班时间(json)*/
	@Excel(name = "排班时间(json)", width = 15)
    @ApiModelProperty(value = "排班时间(json)")
    private java.lang.String planDateTime;
	/**已占用时间(分钟)*/
	@Excel(name = "已占用时间(分钟)", width = 15)
    @ApiModelProperty(value = "已占用时间(分钟)")
    private java.lang.Integer occupyTime;
	/**空闲时间(分钟)*/
	@Excel(name = "空闲时间(分钟)", width = 15)
    @ApiModelProperty(value = "空闲时间(分钟)")
    private java.lang.Integer freeTime;
	/**是否休息*/
	@Excel(name = "是否休息", width = 15)
    @ApiModelProperty(value = "是否休息")
    private java.lang.String isRest;
	/**关联id*/
	@Excel(name = "关联id", width = 15)
    @ApiModelProperty(value = "关联id")
    private java.lang.String linkId;
	/**行项目号*/
	@Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private java.lang.String lineItemNo;
	/**备用字段*/
	@Excel(name = "备用字段", width = 15)
    @ApiModelProperty(value = "备用字段")
    private java.lang.String attr1;
	/**备用字段*/
	@Excel(name = "备用字段", width = 15)
    @ApiModelProperty(value = "备用字段")
    private java.lang.String attr2;
	/**备用字段*/
	@Excel(name = "备用字段", width = 15)
    @ApiModelProperty(value = "备用字段")
    private java.lang.String attr3;
	/**备用字段*/
	@Excel(name = "备用字段", width = 15)
    @ApiModelProperty(value = "备用字段")
    private java.lang.String attr4;
	/**备用字段*/
	@Excel(name = "备用字段", width = 15)
    @ApiModelProperty(value = "备用字段")
    private java.lang.String attr5;
	/**班次*/
	@Excel(name = "班次", width = 15)
    @ApiModelProperty(value = "班次")
    private java.lang.String workClass;
	/**排班类型*/
	@Excel(name = "排班类型", width = 15)
    @ApiModelProperty(value = "排班类型")
    private java.lang.String pbType;
	/**仓位组*/
	@Excel(name = "仓位组", width = 15)
    @ApiModelProperty(value = "仓位组")
    private java.lang.String binGroup;
	/**供应商*/
	@Excel(name = "供应商", width = 15)
    @ApiModelProperty(value = "供应商")
    private java.lang.String supplierCode;
}
