package com.base.boot.basecloud.wms.basic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 任务配置表子
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@ApiModel(value="base_pda_task_conf_son对象", description="任务配置表子")
@Data
@TableName("base_pda_task_conf_son")
public class BasePdaTaskConfSon implements Serializable {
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
	/**主表ID*/
    @ApiModelProperty(value = "主表ID")
    private java.lang.String pdataskconfid;
	/**操作类型*/
	@Excel(name = "操作类型", width = 15)
    @ApiModelProperty(value = "操作类型")
    private java.lang.String operType;
	/**名称*/
	@Excel(name = "名称", width = 15)
    @ApiModelProperty(value = "名称")
    private java.lang.String operName;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**SQL*/
	@Excel(name = "SQL", width = 15)
    @ApiModelProperty(value = "SQL")
    private java.lang.String querySql;
	/**参数1*/
	@Excel(name = "参数1", width = 15)
    @ApiModelProperty(value = "参数1")
    private java.lang.String query01;
	/**参数2*/
	@Excel(name = "参数2", width = 15)
    @ApiModelProperty(value = "参数2")
    private java.lang.String query02;
	/**参数3*/
	@Excel(name = "参数3", width = 15)
    @ApiModelProperty(value = "参数3")
    private java.lang.String query03;
	/**参数4*/
	@Excel(name = "参数4", width = 15)
    @ApiModelProperty(value = "参数4")
    private java.lang.String query04;
	/**参数5*/
	@Excel(name = "参数5", width = 15)
    @ApiModelProperty(value = "参数5")
    private java.lang.String query05;
	/**参数6*/
	@Excel(name = "参数6", width = 15)
    @ApiModelProperty(value = "参数6")
    private java.lang.String query06;
	/**参数7*/
	@Excel(name = "参数7", width = 15)
    @ApiModelProperty(value = "参数7")
    private java.lang.String query07;
	/**参数8*/
	@Excel(name = "参数8", width = 15)
    @ApiModelProperty(value = "参数8")
    private java.lang.String query08;
	/**参数9*/
	@Excel(name = "参数9", width = 15)
    @ApiModelProperty(value = "参数9")
    private java.lang.String query09;
	/**参数10*/
	@Excel(name = "参数10", width = 15)
    @ApiModelProperty(value = "参数10")
    private java.lang.String query10;
    /**拼接到最后的sql*/
    @Excel(name = "拼接到最后的sql", width = 15)
    @ApiModelProperty(value = "拼接到最后的sql")
    private java.lang.String lastSql;
}
