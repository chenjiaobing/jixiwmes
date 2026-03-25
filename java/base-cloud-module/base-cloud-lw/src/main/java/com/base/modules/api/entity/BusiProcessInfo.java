package com.base.modules.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 工艺详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_process_info对象", description="工艺详细")
@Data
public class BusiProcessInfo implements Serializable {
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
   //	 @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query01;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query02;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query03;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query04;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query05;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query06;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query07;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query08;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query09;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query10;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query11;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query12;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query13;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query14;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query15;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query16;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query17;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query18;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query19;

    @Excel(name = "", width = 15)
    @ApiModelProperty(value = "")
    private String query20;
}
