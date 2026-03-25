package com.base.modules.jeewl.entity;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: csku
 * @Author: base-boot
 * @Date:   2022-03-29
 * @Version: V1.0
 */
@Data
@TableName("csku")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="csku对象", description="csku")
public class Csku implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
   //	 @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**科目表*/
	@Excel(name = "科目表", width = 15)
    @ApiModelProperty(value = "科目表")
    private String ktopl;
	/**成本要素*/
	@Excel(name = "成本要素", width = 15)
    @ApiModelProperty(value = "成本要素")
    private String kstar;
	/**一般姓名*/
	@Excel(name = "一般姓名", width = 15)
    @ApiModelProperty(value = "一般姓名")
    private String ktext;
	/**描述*/
	@Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    private String ltext;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query01;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query02;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query03;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query04;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query05;
}
