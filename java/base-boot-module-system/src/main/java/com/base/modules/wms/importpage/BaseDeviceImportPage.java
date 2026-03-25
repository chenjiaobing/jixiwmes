package com.base.modules.wms.importpage;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.util.Date;

@Data
public class BaseDeviceImportPage implements Serializable {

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
	/**设备编号*/
	@Excel(name = "设备编号", width = 15)
    @ApiModelProperty(value = "设备编号")
    private String macNo;
	/**设备名称*/
	@Excel(name = "设备名称", width = 15)
    @ApiModelProperty(value = "设备名称")
    private String macName;
	/**设备类型*/
	@Excel(name = "设备类型", width = 15)
    @ApiModelProperty(value = "设备类型")
    private String macType;
	/**设备描述*/
	@Excel(name = "设备描述", width = 15)
    @ApiModelProperty(value = "设备描述")
    private String macDesc;
	/**是否有效*/
	@Excel(name = "是否有效", width = 15)
    @ApiModelProperty(value = "是否有效")
    private Integer isActive;
	/**责任人*/
	@Excel(name = "责任人", width = 15)
    @ApiModelProperty(value = "责任人")
    private String macCharge;
	/**录入时间*/
	@Excel(name = "录入时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "录入时间")
    private Date inTime;
	/**归属单位*/
	@Excel(name = "归属单位", width = 15)
    @ApiModelProperty(value = "归属单位")
    private String belongOrg;
	/**设备用途*/
	@Excel(name = "设备用途", width = 15)
    @ApiModelProperty(value = "设备用途")
    private String macUse;
	/**使用说明*/
	@Excel(name = "使用说明", width = 15)
    @ApiModelProperty(value = "使用说明")
    private String useDesc;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**附件*/
	@Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    private String macFileId;
    /**存储类型*/
    @Excel(name = "存储类型", width = 15)
    @ApiModelProperty(value = "存储类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private String storeType;
	/**设备价值*/
	@Excel(name = "设备价值", width = 15)
    @ApiModelProperty(value = "设备价值")
    private String devicePrice;
    /**购买时间*/
    @Excel(name = "购买时间", width = 15)
    @ApiModelProperty(value = "购买时间")
    private String buyDate;
    /**生命周期(月)*/
    @Excel(name = "生命周期(月)", width = 15)
    @ApiModelProperty(value = "生命周期(月)")
    private String cycle;
}
