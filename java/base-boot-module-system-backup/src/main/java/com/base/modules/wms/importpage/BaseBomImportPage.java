package com.base.modules.wms.importpage;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class BaseBomImportPage implements Serializable {

	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**序号*/
	@Excel(name = "版本", width = 15)
    @ApiModelProperty(value = "序号")
    private String seq;
	/**母件号1*/
	@Excel(name = "母件号1", width = 15)
    @ApiModelProperty(value = "母件号1")
    private String motherNo1;
	/**母件号2*/
	@Excel(name = "母件号2", width = 15)
    @ApiModelProperty(value = "母件号2")
    private String motherNo2;
	/**母件号3*/
	@Excel(name = "母件号3", width = 15)
    @ApiModelProperty(value = "母件号3")
    private String motherNo3;
	/**总成中文名称*/
	@Excel(name = "总成中文名称", width = 15)
    @ApiModelProperty(value = "总成中文名称")
    private String wholeZhName;
	/**总成英文名称*/
	@Excel(name = "总成英文名称", width = 15)
    @ApiModelProperty(value = "总成英文名称")
    private String wholeEnName;
	/**总成供应商编码*/
	@Excel(name = "总成供应商编码", width = 15)
    @ApiModelProperty(value = "总成供应商编码")
    private String wholeSupplyNo;
	/**总成供应商*/
	@Excel(name = "总成供应商", width = 15)
    @ApiModelProperty(value = "总成供应商")
    private String wholeSupply;
    /**单位*/
    @Excel(name = "总成单位", width = 15)
    @ApiModelProperty(value = "总成单位")
    private String unit;
    /**有效开始时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "有效开始时间")
    private Date actStartDate;
    /**有效结束时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "有效结束时间")
    private Date actEndDate;

    /**BOM组成*/
    /**子件号1*/
    @Excel(name = "子件号1", width = 15)
    @ApiModelProperty(value = "子件号1")
    private java.lang.String sonNo1;
    /**子件号2*/
    @Excel(name = "子件号2", width = 15)
    @ApiModelProperty(value = "子件号2")
    private java.lang.String sonNo2;
    /**子件号3*/
    @Excel(name = "子件号3", width = 15)
    @ApiModelProperty(value = "子件号3")
    private java.lang.String sonNo3;
    /**物料中文名*/
    @Excel(name = "物料中文名", width = 15)
    @ApiModelProperty(value = "物料中文名")
    private java.lang.String goodsZhName;
    /**物料英文名*/
    @Excel(name = "物料英文名", width = 15)
    @ApiModelProperty(value = "物料英文名")
    private java.lang.String goodsEnName;
    /**数量*/
    @Excel(name = "子件数量", width = 15)
    @ApiModelProperty(value = "子件数量")
    private java.lang.String bomNum;
    /**子件供应商代码*/
    @Excel(name = "子件供应商代码", width = 15)
    @ApiModelProperty(value = "子件供应商代码")
    private java.lang.String zjSupplyNo;
    /**子件供应商*/
    @Excel(name = "子件供应商", width = 15)
    @ApiModelProperty(value = "子件供应商")
    private java.lang.String zjSupply;

    /**子件单位 -注意赋值时改变*/
    @Excel(name = "子件单位", width = 15)
    @ApiModelProperty(value = "子件单位")
    private java.lang.String sonunit;

}
