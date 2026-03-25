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
import java.util.Date;

/**
 * @Description: 操作指引
 * @Author: base-boot
 * @Date:   2022-04-27
 * @Version: V1.0
 */
@Data
@TableName("comconf_wf")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="comconf_wf对象", description="操作指引")
public class ComconfWf implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**租户*/
	//	@Excel(name = "租户", width = 15)
    @ApiModelProperty(value = "租户")
    private String tenantId;
	/**是否删除*/
	//@Excel(name = "是否删除", width = 15)
    @ApiModelProperty(value = "是否删除")
    private String isDel;
	/**模块编号*/
	@Excel(name = "模块编号", width = 15)
    @ApiModelProperty(value = "模块编号")
    private String moduleCode;
	/**模块名称*/
	@Excel(name = "模块名称", width = 15)
    @ApiModelProperty(value = "模块名称")
    private String moduleName;
	/**操作指引*/
	@Excel(name = "操作指引", width = 15)
    @ApiModelProperty(value = "操作指引")
    private String wfUrl;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;


    @Excel(name = "角色", width = 15)
    @ApiModelProperty(value = "角色")
    private String role;

    @Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String type;


}
