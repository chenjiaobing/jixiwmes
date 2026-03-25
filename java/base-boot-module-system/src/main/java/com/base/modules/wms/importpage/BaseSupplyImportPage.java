package com.base.modules.wms.importpage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 供应商信息
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
public class BaseSupplyImportPage implements Serializable {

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
	/**供应商属性*/
	@Excel(name = "供应商属性", width = 15)
    @ApiModelProperty(value = "供应商属性")
    private String supplyAttr;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
	/**中文名称*/
	@Excel(name = "中文名称", width = 15)
    @ApiModelProperty(value = "中文名称")
    private String supplyZhName;
	/**合同号*/
	@Excel(name = "合同号", width = 15)
    @ApiModelProperty(value = "合同号")
    private String contractNo;
	/**地址*/
	@Excel(name = "地址", width = 15)
    @ApiModelProperty(value = "地址")
    private String addr;
	/**联系人1*/
	@Excel(name = "联系人1", width = 15)
    @ApiModelProperty(value = "联系人1")
    private String contacts1;
	/**手机1*/
	@Excel(name = "手机1", width = 15)
    @ApiModelProperty(value = "手机1")
    private String phoneNum1;
	/**座机1*/
	@Excel(name = "座机1", width = 15)
    @ApiModelProperty(value = "座机1")
    private String landlineNum1;
	/**联系人2*/
	@Excel(name = "联系人2", width = 15)
    @ApiModelProperty(value = "联系人2")
    private String contacts2;
	/**手机2*/
	@Excel(name = "手机2", width = 15)
    @ApiModelProperty(value = "手机2")
    private String phoneNum2;
	/**座机2*/
	@Excel(name = "座机2", width = 15)
    @ApiModelProperty(value = "座机2")
    private String landlineNum2;
	/**邮箱*/
	@Excel(name = "邮箱", width = 15)
    @ApiModelProperty(value = "邮箱")
    private String email;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;

}
