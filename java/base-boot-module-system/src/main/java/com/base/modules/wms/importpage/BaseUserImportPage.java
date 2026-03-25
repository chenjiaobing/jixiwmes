package com.base.modules.wms.importpage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;


@Data
public class BaseUserImportPage implements Serializable {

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
	@Excel(name = "员工编号", width = 15)
    @ApiModelProperty(value = "员工编号")
    private String userNo;
	/**员工姓名*/
	@Excel(name = "员工姓名", width = 15)
    @ApiModelProperty(value = "员工姓名")
    private String userName;
	/**班次*/
	@Excel(name = "班次", width = 15)
    @ApiModelProperty(value = "班次")
    private String workClass;
	/**技能*/
	@Excel(name = "技能", width = 15)
    @ApiModelProperty(value = "技能")
    private String skill;

	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private String phoneNum;
	/**标签ID*/
	@Excel(name = "标签ID", width = 15)
    @ApiModelProperty(value = "标签ID")
    private String rfid;

	/**接收消息方式*/
	@Excel(name = "接收消息方式", width = 15)
    @ApiModelProperty(value = "接收消息方式")
    private String msgType;
	/**员工类型*/
	@Excel(name = "员工类型", width = 15)
    @ApiModelProperty(value = "员工类型")
    private String userType;

    /**定位id*/
    @Excel(name = "定位id", width = 15)
    @ApiModelProperty(value = "定位id")
    private String gpsId;
}
