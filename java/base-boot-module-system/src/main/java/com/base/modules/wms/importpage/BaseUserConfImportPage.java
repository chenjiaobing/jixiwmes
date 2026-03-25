package com.base.modules.wms.importpage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;


@Data
public class BaseUserConfImportPage implements Serializable {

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
	/**员工编号*/
    @ApiModelProperty(value = "员工编号")
    private String userNo;
    /**配置项类型*/
    @Excel(name = "配置项类型", width = 15)
    @ApiModelProperty(value = "配置项类型")
    private String confItemType;
	/**配置编号*/
	@Excel(name = "配置编号", width = 15)
    @ApiModelProperty(value = "配置编号")
    private String confNo;
	/**配置项*/
	@Excel(name = "配置项", width = 15)
    @ApiModelProperty(value = "配置项")
    private String confItem;
	/**配置值*/
	@Excel(name = "配置值", width = 15)
    @ApiModelProperty(value = "配置值")
    private String confVal;
	/**说明*/
	@Excel(name = "说明", width = 15)
    @ApiModelProperty(value = "说明")
    private String confDesc;

}
