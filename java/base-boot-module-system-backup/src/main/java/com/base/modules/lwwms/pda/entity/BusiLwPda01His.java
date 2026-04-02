package com.base.modules.lwwms.pda.entity;

import java.io.Serializable;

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
 * @Description: busi_lw_pda01_his
 * @Author: base-boot
 * @Date:   2023-06-09
 * @Version: V1.0
 */
@Data
@TableName("busi_lw_pda01_his")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_lw_pda01_his对象", description="busi_lw_pda01_his")
public class BusiLwPda01His implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private java.lang.String id;
	/**创建人*/
    @Excel(name = "创建人", width = 15)
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
    @Excel(name = "创建时间", width = 15)
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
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
	/**扫描内容01*/
	@Excel(name = "扫描内容01", width = 15)
    @ApiModelProperty(value = "扫描内容01")
    private java.lang.String query01;
	/**扫描内容02*/
	@Excel(name = "扫描内容02", width = 15)
    @ApiModelProperty(value = "扫描内容02")
    private java.lang.String query02;
	/**扫描内容03*/
	@Excel(name = "扫描内容03", width = 15)
    @ApiModelProperty(value = "扫描内容03")
    private java.lang.String query03;
	/**扫描内容04*/
	@Excel(name = "扫描内容04", width = 15)
    @ApiModelProperty(value = "扫描内容04")
    private java.lang.String query04;
	/**扫描内容05*/
	@Excel(name = "扫描内容05", width = 15)
    @ApiModelProperty(value = "扫描内容05")
    private java.lang.String query05;
	/**扫描内容06*/
	@Excel(name = "扫描内容06", width = 15)
    @ApiModelProperty(value = "扫描内容06")
    private java.lang.String query06;
	/**扫描内容07*/
	@Excel(name = "扫描内容07", width = 15)
    @ApiModelProperty(value = "扫描内容07")
    private java.lang.String query07;
	/**扫描内容08*/
	@Excel(name = "扫描内容08", width = 15)
    @ApiModelProperty(value = "扫描内容08")
    private java.lang.String query08;
	/**扫描内容09*/
	@Excel(name = "扫描内容09", width = 15)
    @ApiModelProperty(value = "扫描内容09")
    private java.lang.String query09;
	/**扫描内容10*/
	@Excel(name = "扫描内容10", width = 15)
    @ApiModelProperty(value = "扫描内容10")
    private java.lang.String query10;
	/**扫描内容11*/
	@Excel(name = "扫描内容11", width = 15)
    @ApiModelProperty(value = "扫描内容11")
    private java.lang.String query11;
	/**扫描内容12*/
	@Excel(name = "扫描内容12", width = 15)
    @ApiModelProperty(value = "扫描内容12")
    private java.lang.String query12;
	/**扫描内容13*/
	@Excel(name = "扫描内容13", width = 15)
    @ApiModelProperty(value = "扫描内容13")
    private java.lang.String query13;
	/**扫描内容14*/
	@Excel(name = "扫描内容14", width = 15)
    @ApiModelProperty(value = "扫描内容14")
    private java.lang.String query14;
	/**扫描内容15*/
	@Excel(name = "扫描内容15", width = 15)
    @ApiModelProperty(value = "扫描内容15")
    private java.lang.String query15;
	/**扫描内容16*/
	@Excel(name = "扫描内容16", width = 15)
    @ApiModelProperty(value = "扫描内容16")
    private java.lang.String query16;
	/**扫描内容17*/
	@Excel(name = "扫描内容17", width = 15)
    @ApiModelProperty(value = "扫描内容17")
    private java.lang.String query17;
	/**扫描内容18*/
	@Excel(name = "扫描内容18", width = 15)
    @ApiModelProperty(value = "扫描内容18")
    private java.lang.String query18;
	/**扫描内容19*/
	@Excel(name = "扫描内容19", width = 15)
    @ApiModelProperty(value = "扫描内容19")
    private java.lang.String query19;
	/**扫描内容20*/
	@Excel(name = "扫描内容20", width = 15)
    @ApiModelProperty(value = "扫描内容20")
    private java.lang.String query20;
	/**扫描内容21*/
	@Excel(name = "扫描内容21", width = 15)
    @ApiModelProperty(value = "扫描内容21")
    private java.lang.String query21;
	/**扫描内容22*/
	@Excel(name = "扫描内容22", width = 15)
    @ApiModelProperty(value = "扫描内容22")
    private java.lang.String query22;
	/**扫描内容23*/
	@Excel(name = "扫描内容23", width = 15)
    @ApiModelProperty(value = "扫描内容23")
    private java.lang.String query23;
	/**扫描内容24*/
	@Excel(name = "扫描内容24", width = 15)
    @ApiModelProperty(value = "扫描内容24")
    private java.lang.String query24;
	/**扫描内容25*/
	@Excel(name = "扫描内容25", width = 15)
    @ApiModelProperty(value = "扫描内容25")
    private java.lang.String query25;
	/**扫描内容26*/
	@Excel(name = "扫描内容26", width = 15)
    @ApiModelProperty(value = "扫描内容26")
    private java.lang.String query26;
	/**扫描内容27*/
	@Excel(name = "扫描内容27", width = 15)
    @ApiModelProperty(value = "扫描内容27")
    private java.lang.String query27;
	/**扫描内容28*/
	@Excel(name = "扫描内容28", width = 15)
    @ApiModelProperty(value = "扫描内容28")
    private java.lang.String query28;
	/**扫描内容29*/
	@Excel(name = "扫描内容29", width = 15)
    @ApiModelProperty(value = "扫描内容29")
    private java.lang.String query29;
	/**扫描内容30*/
	@Excel(name = "扫描内容30", width = 15)
    @ApiModelProperty(value = "扫描内容30")
    private java.lang.String query30;
	/**数值01*/
	@Excel(name = "数值01", width = 15)
    @ApiModelProperty(value = "数值01")
    private java.math.BigDecimal num01;
	/**数值02*/
	@Excel(name = "数值02", width = 15)
    @ApiModelProperty(value = "数值02")
    private java.math.BigDecimal num02;
	/**数值03*/
	@Excel(name = "数值03", width = 15)
    @ApiModelProperty(value = "数值03")
    private java.math.BigDecimal num03;
	/**数值04*/
	@Excel(name = "数值04", width = 15)
    @ApiModelProperty(value = "数值04")
    private java.math.BigDecimal num04;
	/**数值05*/
	@Excel(name = "数值05", width = 15)
    @ApiModelProperty(value = "数值05")
    private java.math.BigDecimal num05;
	/**数值06*/
	@Excel(name = "数值06", width = 15)
    @ApiModelProperty(value = "数值06")
    private java.math.BigDecimal num06;
	/**数值07*/
	@Excel(name = "数值07", width = 15)
    @ApiModelProperty(value = "数值07")
    private java.math.BigDecimal num07;
	/**数值08*/
	@Excel(name = "数值08", width = 15)
    @ApiModelProperty(value = "数值08")
    private java.math.BigDecimal num08;
	/**数值09*/
	@Excel(name = "数值09", width = 15)
    @ApiModelProperty(value = "数值09")
    private java.math.BigDecimal num09;
	/**数值10*/
	@Excel(name = "数值10", width = 15)
    @ApiModelProperty(value = "数值10")
    private java.math.BigDecimal num10;
	/**tenantId*/
	@Excel(name = "tenantId", width = 15)
    @ApiModelProperty(value = "tenantId")
    private java.lang.String tenantId;
}
