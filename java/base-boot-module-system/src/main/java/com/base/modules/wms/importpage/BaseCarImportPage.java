package com.base.modules.wms.importpage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 车辆管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
public class BaseCarImportPage implements Serializable {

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
	/**车牌号*/
	@Excel(name = "车牌号", width = 15)
    @ApiModelProperty(value = "车牌号")
    private String carNo;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**司机姓名*/
	@Excel(name = "司机姓名", width = 15)
    @ApiModelProperty(value = "司机姓名")
    private String driver;
	/**司机电话*/
	@Excel(name = "司机电话", width = 15)
    @ApiModelProperty(value = "司机电话")
    private String driverTel;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**备注*/
	@Excel(name = "车型", width = 15)
    @ApiModelProperty(value = "车型")
    private String carType;
	/**备注*/
	@Excel(name = "体积", width = 15)
    @ApiModelProperty(value = "体积")
    private String volume;
	/**备注*/
	@Excel(name = "容积", width = 15)
    @ApiModelProperty(value = "容积")
    private String capacity;
	/**备注*/
	@Excel(name = "长", width = 15)
    @ApiModelProperty(value = "长")
    private BigDecimal longs;
	/**备注*/
	@Excel(name = "宽", width = 15)
    @ApiModelProperty(value = "宽")
    private BigDecimal widths;
	/**备注*/
	@Excel(name = "高", width = 15)
    @ApiModelProperty(value = "高")
    private BigDecimal heighs;
}
