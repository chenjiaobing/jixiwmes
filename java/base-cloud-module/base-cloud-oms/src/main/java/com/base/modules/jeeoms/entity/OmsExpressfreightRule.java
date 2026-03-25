package com.base.modules.jeeoms.entity;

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
 * @Description: 快递运费规则表
 * @Author: base-boot
 * @Date:   2022-06-21
 * @Version: V1.0
 */
@Data
@TableName("oms_expressfreight_rule")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="oms_expressfreight_rule对象", description="快递运费规则表")
public class OmsExpressfreightRule implements Serializable {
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
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
	/**系统组织编码*/
    @ApiModelProperty(value = "系统组织编码")
    private String sysOrgCode;
	/**快递平台*/
	@Excel(name = "快递平台", width = 15)
    @ApiModelProperty(value = "快递平台")
    private String omsExpressCode;
	/**地区代码*/
	@Excel(name = "地区代码", width = 15)
    @ApiModelProperty(value = "地区代码")
    private String omsAreaCode;
	/**重量*/
	@Excel(name = "重量", width = 15)
    @ApiModelProperty(value = "重量")
    private String omsExpressWeight;
	/**体积*/
	@Excel(name = "体积", width = 15)
    @ApiModelProperty(value = "体积")
    private String omsExpressVolume;
	/**运费*/
	@Excel(name = "运费", width = 15)
    @ApiModelProperty(value = "运费")
    private String omsExpressFreight;
    /**货币*/
    @Excel(name = "货币", width = 15)
    @ApiModelProperty(value = "货币")
    private String omsCurrency;
    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;
}
