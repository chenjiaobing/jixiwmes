package com.base.modules.lwwms.pda.entity;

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
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: busi_lw_pda01
 * @Author: base-boot
 * @Date:   2023-06-08
 * @Version: V1.0
 */
@Data
@TableName("busi_lw_pda01")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_lw_pda01对象", description="busi_lw_pda01")
public class BusiLwPda01 implements Serializable {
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
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
    private java.lang.String tenantId;
	/**扫描内容01*/
	@Excel(name = "扫描内容01", width = 15)
    @ApiModelProperty(value = "扫描内容01")
    private String query01;
	/**扫描内容02*/
	@Excel(name = "扫描内容02", width = 15)
    @ApiModelProperty(value = "扫描内容02")
    private String query02;
	/**扫描内容03*/
	@Excel(name = "扫描内容03", width = 15)
    @ApiModelProperty(value = "扫描内容03")
    private String query03;
	/**扫描内容04*/
	@Excel(name = "扫描内容04", width = 15)
    @ApiModelProperty(value = "扫描内容04")
    private String query04;
	/**扫描内容05*/
	@Excel(name = "扫描内容05", width = 15)
    @ApiModelProperty(value = "扫描内容05")
    private String query05;
	/**扫描内容06*/
	@Excel(name = "扫描内容06", width = 15)
    @ApiModelProperty(value = "扫描内容06")
    private String query06;
	/**扫描内容07*/
	@Excel(name = "扫描内容07", width = 15)
    @ApiModelProperty(value = "扫描内容07")
    private String query07;
	/**扫描内容08*/
	@Excel(name = "扫描内容08", width = 15)
    @ApiModelProperty(value = "扫描内容08")
    private String query08;
	/**扫描内容09*/
	@Excel(name = "扫描内容09", width = 15)
    @ApiModelProperty(value = "扫描内容09")
    private String query09;
	/**扫描内容10*/
	@Excel(name = "扫描内容10", width = 15)
    @ApiModelProperty(value = "扫描内容10")
    private String query10;
	/**扫描内容11*/
	@Excel(name = "扫描内容11", width = 15)
    @ApiModelProperty(value = "扫描内容11")
    private String query11;
	/**扫描内容12*/
	@Excel(name = "扫描内容12", width = 15)
    @ApiModelProperty(value = "扫描内容12")
    private String query12;
	/**扫描内容13*/
	@Excel(name = "扫描内容13", width = 15)
    @ApiModelProperty(value = "扫描内容13")
    private String query13;
	/**扫描内容14*/
	@Excel(name = "扫描内容14", width = 15)
    @ApiModelProperty(value = "扫描内容14")
    private String query14;
	/**扫描内容15*/
	@Excel(name = "扫描内容15", width = 15)
    @ApiModelProperty(value = "扫描内容15")
    private String query15;
	/**扫描内容16*/
	@Excel(name = "扫描内容16", width = 15)
    @ApiModelProperty(value = "扫描内容16")
    private String query16;
	/**扫描内容17*/
	@Excel(name = "扫描内容17", width = 15)
    @ApiModelProperty(value = "扫描内容17")
    private String query17;
	/**扫描内容18*/
	@Excel(name = "扫描内容18", width = 15)
    @ApiModelProperty(value = "扫描内容18")
    private String query18;
	/**扫描内容19*/
	@Excel(name = "扫描内容19", width = 15)
    @ApiModelProperty(value = "扫描内容19")
    private String query19;
	/**扫描内容20*/
	@Excel(name = "扫描内容20", width = 15)
    @ApiModelProperty(value = "扫描内容20")
    private String query20;
	/**扫描内容21*/
	@Excel(name = "扫描内容21", width = 15)
    @ApiModelProperty(value = "扫描内容21")
    private String query21;
	/**扫描内容22*/
	@Excel(name = "扫描内容22", width = 15)
    @ApiModelProperty(value = "扫描内容22")
    private String query22;
	/**扫描内容23*/
	@Excel(name = "扫描内容23", width = 15)
    @ApiModelProperty(value = "扫描内容23")
    private String query23;
	/**扫描内容24*/
	@Excel(name = "扫描内容24", width = 15)
    @ApiModelProperty(value = "扫描内容24")
    private String query24;
	/**扫描内容25*/
	@Excel(name = "扫描内容25", width = 15)
    @ApiModelProperty(value = "扫描内容25")
    private String query25;
	/**扫描内容26*/
	@Excel(name = "扫描内容26", width = 15)
    @ApiModelProperty(value = "扫描内容26")
    private String query26;
	/**扫描内容27*/
	@Excel(name = "扫描内容27", width = 15)
    @ApiModelProperty(value = "扫描内容27")
    private String query27;
	/**扫描内容28*/
	@Excel(name = "扫描内容28", width = 15)
    @ApiModelProperty(value = "扫描内容28")
    private String query28;
	/**扫描内容29*/
	@Excel(name = "扫描内容29", width = 15)
    @ApiModelProperty(value = "扫描内容29")
    private String query29;
	/**扫描内容30*/
	@Excel(name = "扫描内容30", width = 15)
    @ApiModelProperty(value = "扫描内容30")
    private String query30;
	/**数值01*/
	@Excel(name = "数值01", width = 15)
    @ApiModelProperty(value = "数值01")
    private BigDecimal num01;
	/**数值02*/
	@Excel(name = "数值02", width = 15)
    @ApiModelProperty(value = "数值02")
    private BigDecimal num02;
	/**数值03*/
	@Excel(name = "数值03", width = 15)
    @ApiModelProperty(value = "数值03")
    private BigDecimal num03;
	/**数值04*/
	@Excel(name = "数值04", width = 15)
    @ApiModelProperty(value = "数值04")
    private BigDecimal num04;
	/**数值05*/
	@Excel(name = "数值05", width = 15)
    @ApiModelProperty(value = "数值05")
    private BigDecimal num05;
	/**数值06*/
	@Excel(name = "数值06", width = 15)
    @ApiModelProperty(value = "数值06")
    private BigDecimal num06;
	/**数值07*/
	@Excel(name = "数值07", width = 15)
    @ApiModelProperty(value = "数值07")
    private BigDecimal num07;
	/**数值08*/
	@Excel(name = "数值08", width = 15)
    @ApiModelProperty(value = "数值08")
    private BigDecimal num08;
	/**数值09*/
	@Excel(name = "数值09", width = 15)
    @ApiModelProperty(value = "数值09")
    private BigDecimal num09;
	/**数值10*/
	@Excel(name = "数值10", width = 15)
    @ApiModelProperty(value = "数值10")
    private BigDecimal num10;
}
