package com.base.modules.jeewl.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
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
 * @Description: 国际化翻译表
 * @Author: jeecg-boot
 * @Date:   2024-05-13
 * @Version: V1.0
 */
@Data
@TableName("base_inter_exp")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_inter_exp对象", description="国际化翻译表")
public class BaseInterExp implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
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
	@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
	@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	@Excel(name = "租户字段", width = 15)
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**中文关键字*/
	@Excel(name = "中文关键字", width = 15)
    @ApiModelProperty(value = "中文关键字")
    private java.lang.String cnMsg;
	/**语言1*/
	@Excel(name = "语言1", width = 15)
    @ApiModelProperty(value = "语言1")
    private java.lang.String lan1;
	/**翻译1*/
	@Excel(name = "翻译1", width = 15)
    @ApiModelProperty(value = "翻译1")
    private java.lang.String exp1;
	/**语言2*/
	@Excel(name = "语言2", width = 15)
    @ApiModelProperty(value = "语言2")
    private java.lang.String lan2;
	/**翻译2*/
	@Excel(name = "翻译2", width = 15)
    @ApiModelProperty(value = "翻译2")
    private java.lang.String exp2;
	/**语言3*/
	@Excel(name = "语言3", width = 15)
    @ApiModelProperty(value = "语言3")
    private java.lang.String lan3;
	/**翻译3*/
	@Excel(name = "翻译3", width = 15)
    @ApiModelProperty(value = "翻译3")
    private java.lang.String exp3;
	/**语言4*/
	@Excel(name = "语言4", width = 15)
    @ApiModelProperty(value = "语言4")
    private java.lang.String lan4;
	/**翻译4*/
	@Excel(name = "翻译4", width = 15)
    @ApiModelProperty(value = "翻译4")
    private java.lang.String exp4;
}
