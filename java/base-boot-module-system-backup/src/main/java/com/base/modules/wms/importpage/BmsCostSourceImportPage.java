package com.base.modules.wms.importpage;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 计费来源
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Data
public class BmsCostSourceImportPage implements Serializable {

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
	/**来源编号*/
	@Excel(name = "来源编号", width = 15)
    @ApiModelProperty(value = "来源编号")
    private String costSoNo;
	/**来源名称*/
	@Excel(name = "来源名称", width = 15)
    @ApiModelProperty(value = "来源名称")
    private String costSoName;
	/**来源类型编号*/
	@Excel(name = "来源类型编号", width = 15)
    @ApiModelProperty(value = "来源类型编号")
    private String costSNo;
	/**来源类型名称*/
	@Excel(name = "来源类型名称", width = 15)
    @ApiModelProperty(value = "来源类型名称")
    private String costSName;
	/**来源类型描述*/
	@Excel(name = "来源类型描述", width = 15)
    @ApiModelProperty(value = "来源类型描述")
    private String costSDesc;
	/**计费对象类型*/
	@Excel(name = "计费对象类型", width = 15)
    @ApiModelProperty(value = "计费对象类型")
    private String costObjType;
	/**计费对象编号*/
	@Excel(name = "计费对象编号", width = 15)
    @ApiModelProperty(value = "计费对象编号")
    private String costObjNo;
	/**计费对象名称*/
	@Excel(name = "计费对象名称", width = 15)
    @ApiModelProperty(value = "计费对象名称")
    private String costObjName;
	/**来源数量*/
	@Excel(name = "来源数量", width = 15)
    @ApiModelProperty(value = "来源数量")
    private BigDecimal costSoSum;
	/**来源单位*/
	@Excel(name = "来源单位", width = 15)
    @ApiModelProperty(value = "来源单位")
    private String costSoUnit;
	/**来源日期*/
	@Excel(name = "来源日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "来源日期")
    private Date costSoDate;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String status;
}
