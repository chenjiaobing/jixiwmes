package com.base.modules.wms.comconf.entity;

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
 * @Description: 模块功能分配
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Data
@TableName("comconf_modfun_as")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="comconf_modfun_as对象", description="模块功能分配")
public class ComconfModfunAs implements Serializable {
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
	/**租户*/
	//	@Excel(name = "租户", width = 15)
    @ApiModelProperty(value = "租户")
    private java.lang.String tenantid;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.String isDel;
	/**角色编码*/
//	@Excel(name = "角色编码", width = 15, dictTable = "sys_role", dicText = "role_name", dicCode = "role_code")
	@Dict(dictTable = "sys_role", dicText = "role_name", dicCode = "role_code")
//    @ApiModelProperty(value = "角色编码")
    private java.lang.String roleCode;
	/**角色名称*/
//	@Excel(name = "角色名称", width = 15)
//    @ApiModelProperty(value = "角色名称")
    private java.lang.String roleName;
	/**用户名*/
	@Excel(name = "用户名", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "用户名")
    private java.lang.String userName;
	/**用户名称*/
//	@Excel(name = "用户名称", width = 15)
//    @ApiModelProperty(value = "用户名称")
    private java.lang.String realName;
	/**模块编号*/
	@Excel(name = "模块编号", width = 15)
    @ApiModelProperty(value = "模块编号")
    private java.lang.String moduleNo;
	/**模块名称*/
	@Excel(name = "模块名称", width = 15)
    @ApiModelProperty(value = "模块名称")
    private java.lang.String moduleName;
	/**子功能类型*/
	@Excel(name = "功能类型", width = 15)
    @ApiModelProperty(value = "子功能类型")
    private java.lang.String funType;
	/**子功能序号*/
	@Excel(name = "功能序号", width = 15)
    @ApiModelProperty(value = "子功能序号")
    private java.lang.String funNo;
	/**子功能名称*/
	@Excel(name = "功能名称", width = 15)
    @ApiModelProperty(value = "子功能名称")
    private java.lang.String funName;
	/**参数*/
	@Excel(name = "参数", width = 15)
    @ApiModelProperty(value = "参数")
    private java.lang.String paraValue;
}
