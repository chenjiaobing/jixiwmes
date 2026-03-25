package com.base.modules.jeewl.entity;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * @Description: 报价费用详情
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Data
@TableName("wl_quotatefee_detail")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="wl_quotatefee_detail对象", description="报价费用详情")
public class WlQuotatefeeDetail implements Serializable {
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

	/**预估直接材料成本*/
	@Excel(name = "预估直接材料成本", width = 15)
    @ApiModelProperty(value = "预估直接材料成本")
    private String mateMaterialCost;
	/**MGK附加费10%*/
	@Excel(name = "MGK附加费10%", width = 15)
    @ApiModelProperty(value = "MGK附加费10%")
    private String mgkFee;
	/**间接材料成本*/
	@Excel(name = "间接材料成本", width = 15)
    @ApiModelProperty(value = "间接材料成本")
    private String materialCost;

    /**材料成本*/
    @Excel(name = "材料成本", width = 15)
    @ApiModelProperty(value = "材料成本")
    private String materialKosten;



	/**预估制造成本*/
	@Excel(name = "预估制造成本", width = 15)
    @ApiModelProperty(value = "预估制造成本")
    private String mateManufactureCost;

	/**FEK Fix35%*/
	@Excel(name = "FEK Fix35%", width = 15)
    @ApiModelProperty(value = "FEK Fix35%")
    private String fekFix;

    /**直接制造公摊成本*/
    @Excel(name = "直接制造公摊成本", width = 15)
    @ApiModelProperty(value = "直接制造公摊成本")
    private String fekFixCost;




	/**直接制造成本*/
	@Excel(name = "直接制造成本", width = 15)
    @ApiModelProperty(value = "直接制造成本")
    private String manufactureCost;
	/**FGK*/
	@Excel(name = "FGK", width = 15)
    @ApiModelProperty(value = "FGK-附加费8%")
    private String fgkFee;

    /**间接制造成本*/
    @Excel(name = "间接制造成本", width = 15)
    @ApiModelProperty(value = "间接制造成本")
    private String fgkFeeCost;

	/**生产成本*/
	@Excel(name = "生产成本", width = 15)
    @ApiModelProperty(value = "生产成本")
    private String productionCost;

	/**SHK*/
	@Excel(name = "SHK", width = 15)
    @ApiModelProperty(value = "SHK")
    private String shkFee;

    /**设计及其他间接费用*/
    @Excel(name = "设计及其他间接费用", width = 15)
    @ApiModelProperty(value = "设计及其他间接费用")
    private String shkFeeCost;

	/**总生产制造成本*/
	@Excel(name = "总生产制造成本", width = 15)
    @ApiModelProperty(value = "总生产制造成本")
    private String itsCost;


	/**利润率*/
	@Excel(name = "利润率", width = 15)
    @ApiModelProperty(value = "利润率")
    private String profitRate;

    /**利润*/
    @Excel(name = "利润", width = 15)
    @ApiModelProperty(value = "利润")
    private String profitCost;

	/**销售价*/
	@Excel(name = "销售价", width = 15)
    @ApiModelProperty(value = "销售价")
    private String sellingPrice;

    /**emea率*/
    @Excel(name = "emea率", width = 15)
    @ApiModelProperty(value = "emea率")
    private String emea;

    /**emeaCost*/
    @Excel(name = "emeaCost", width = 15)
    @ApiModelProperty(value = "emeaCost")
    private String emeaCost;


    /**其他额外率*/
    @Excel(name = "其他额外率", width = 15)
    @ApiModelProperty(value = "其他额外率")
    private String othersRisks;

    /**其他额外费用*/
    @Excel(name = "其他额外费用", width = 15)
    @ApiModelProperty(value = "其他额外费用")
    private String otherRisksCost;

    /**直接材料成本占比*/
    @Excel(name = "直接材料成本占比", width = 15)
    @ApiModelProperty(value = "直接材料成本占比")
    private String matDir;

    /**直接制造成本占比*/
    @Excel(name = "直接制造成本占比", width = 15)
    @ApiModelProperty(value = "直接制造成本占比")
    private String prodDir;

    /**cm1毛利率*/
    @Excel(name = "cm1毛利率", width = 15)
    @ApiModelProperty(value = "cm1毛利率")
    private String cmpre;

    /**销售佣金*/
    @Excel(name = "销售佣金", width = 15)
    @ApiModelProperty(value = "销售佣金")
    private String commission;

    /**其他额外费用*/
    @Excel(name = "其他额外费用", width = 15)
    @ApiModelProperty(value = "其他额外费用")
    private String othertCosts;

    /**间接材料成本占比*/
    @Excel(name = "间接材料成本占比", width = 15)
    @ApiModelProperty(value = "间接材料成本占比")
    private String matind;


    /**间接制造成本占比*/
    @Excel(name = "间接制造成本占比", width = 15)
    @ApiModelProperty(value = "间接制造成本占比")
    private String prodind;


    /**cm2处理率*/
    @Excel(name = "cm2处理率", width = 15)
    @ApiModelProperty(value = "cm2处理率")
    private String cmpres;

    /**固定成本占比*/
    @Excel(name = "固定成本占比", width = 15)
    @ApiModelProperty(value = "固定成本占比")
    private String fixCosts;


    /**税前利润占比*/
    @Excel(name = "税前利润占比", width = 15)
    @ApiModelProperty(value = "税前利润占比")
    private String ebitCosts;



	/**铜价附加费率*/
	@Excel(name = "铜价附加费率", width = 15)
    @ApiModelProperty(value = "铜价附加费率")
    private String cuFee;
    /**铜价附加费*/
    @Excel(name = "铜价附加费", width = 15)
    @ApiModelProperty(value = "铜价附加费")
    private String cuFeeCost;


	/**含附加费单价*/
	@Excel(name = "含附加费单价", width = 15)
    @ApiModelProperty(value = "含附加费单价")
    private String finalQuotation;

	/**报价单id*/
	@Excel(name = "报价单id", width = 15)
    @ApiModelProperty(value = "报价单id")
    private String parentId;

    /**报价单编号*/
    @Excel(name = "报价单编号", width = 15)
    @ApiModelProperty(value = "报价单编号")
    private String quotationCode;

    /**引擎编号*/
    @Excel(name = "引擎编号", width = 15)
    @ApiModelProperty(value = "引擎编号")
    private String emergencyCode;

    /**引擎编号*/
    @TableField(exist = false)
    private String emergencyName;
}
