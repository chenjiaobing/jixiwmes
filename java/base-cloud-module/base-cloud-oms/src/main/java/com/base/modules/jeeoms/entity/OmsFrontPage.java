package com.base.modules.jeeoms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: oms_front_page
 * @Author: base-boot
 * @Date:   2022-08-02
 * @Version: V1.0
 */
@ApiModel(value="oms_front_page对象", description="oms_front_page")
@Data
@TableName("oms_front_page")
public class OmsFrontPage implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
//    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
	/**系统组织编码*/
    @ApiModelProperty(value = "系统组织编码")
    private String sysOrgCode;
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private String omsTitile;
	/**主表sql*/
	@Excel(name = "主表sql", width = 15)
    @ApiModelProperty(value = "主表sql")
    private String omsSql;
	/**key*/
	@Excel(name = "key", width = 15)
    @ApiModelProperty(value = "key")
    private String omsKey;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String omsType;
    /**是否停用*/
    @Excel(name = "是否停用", width = 15)
    @ApiModelProperty(value = "是否停用")
    private String omsStatus;

    /**omsValue*/
    @TableField(exist = false)
    private String query01;
    @TableField(exist = false)
    private String query02;
    @TableField(exist = false)
    private String query03;
    @TableField(exist = false)
    private String query04;
    @TableField(exist = false)
    private String query05;
}
