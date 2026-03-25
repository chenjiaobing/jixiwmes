package com.base.modules.wms.comconf.entity;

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
 * @Description: 模块功能
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Data
@TableName("comconf_modfun")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="comconf_modfun对象", description="模块功能")
public class ComconfModfun implements Serializable {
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
    private java.lang.String tenantId;
	/**是否删除*/
	//@Excel(name = "是否删除", width = 15)
    @ApiModelProperty(value = "是否删除")
    private java.lang.String isDel;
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
    @ApiModelProperty(value = "功能类型")
    private java.lang.String funType;
	/**子功能序号*/
	@Excel(name = "功能序号", width = 15)
    @ApiModelProperty(value = "功能序号")
    private java.lang.String funNo;
	/**子功能名称*/
	@Excel(name = "功能名称", width = 15)
    @ApiModelProperty(value = "功能名称")
    private java.lang.String funName;
	/**图标地址*/
	@Excel(name = "图标地址", width = 15)
    @ApiModelProperty(value = "图标地址")
    private java.lang.String iconUrl;
	/**数据获取方式*/
	@Excel(name = "数据获取方式", width = 15)
    @ApiModelProperty(value = "数据获取方式")
    private java.lang.String dataGetType;
	/**数据地址*/
	@Excel(name = "数据地址", width = 15)
    @ApiModelProperty(value = "数据地址")
    private java.lang.String dataApiSql;
	/**跳转URL*/
	@Excel(name = "跳转URL", width = 15)
    @ApiModelProperty(value = "跳转URL")
    private java.lang.String forwardUrl;
	/**跳转方式*/
	@Excel(name = "跳转方式", width = 15)
    @ApiModelProperty(value = "跳转方式")
    private java.lang.String forwardType;
	/**菜单编号*/
//	@Excel(name = "菜单编号", width = 15)
    @ApiModelProperty(value = "菜单编号")
    private java.lang.String menuNo;
	/**菜单名称*/
//	@Excel(name = "菜单名称", width = 15)
    @ApiModelProperty(value = "菜单名称")
    private java.lang.String menuName;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**输入参数*/
//	@Excel(name = "输入参数", width = 15)
    @ApiModelProperty(value = "输入参数")
    private java.lang.String inputPara;
}
