package com.base.modules.wms.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 仓位定义
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("base_bin")
//@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="base_bin对象", description="仓位定义")
public class BaseBin implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
    /**租户字段*/
    //	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**排序*/
    @Excel(name = "排序", width = 15)
   	@ApiModelProperty(value = "排序")
    private java.lang.String attr1;
	/**是否占用*/
    @Excel(name = "是否占用", width = 15)
   	@ApiModelProperty(value = "是否占用")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
//    @Excel(name = "备用4", width = 15)
//   	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**扫描设备码*/
    @Excel(name = "扫描设备码", width = 15)
    @ApiModelProperty(value = "扫描设备码")
    private java.lang.String attr5;

	/**仓库编码*/
	@Excel(name = "仓库编码", width = 15, dictTable = "conf_wh", dicText = "warehouse_code", dicCode = "warehouse_code")
	@Dict(dictTable = "conf_wh", dicText = "warehouse_code", dicCode = "warehouse_code")
    @ApiModelProperty(value = "仓库编码")
    private java.lang.String warehouseCode;
	/**存储类型*/
	@Excel(name = "存储类型", width = 15, dictTable = "conf_stor_type", dicText = "stor_type_no", dicCode = "stor_type_no")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @ApiModelProperty(value = "存储类型")
    private java.lang.String goodsStorTypeNo;
	/**库位编码*/
	@Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private java.lang.String binNo;
	/**库位条码*/
	@Excel(name = "库位条码", width = 15)
    @ApiModelProperty(value = "库位条码")
    private java.lang.String binBarCode;
	/**库位类型*/
	@Excel(name = "库位类型", width = 15)
    @ApiModelProperty(value = "库位类型")
    private java.lang.String binType;
	/**库位属性*/
	@Excel(name = "库位属性", width = 15)
    @ApiModelProperty(value = "库位属性")
    private java.lang.String binAttr;
	/**产品属性*/
	@Excel(name = "产品属性", width = 15)
    @ApiModelProperty(value = "产品属性")
    private java.lang.String prodAttr;
	/**最大重量*/
	@Excel(name = "最大重量", width = 15,type = 4)
    @ApiModelProperty(value = "最大重量")
    private java.lang.String maxWeight;
	/**最大托盘*/
	@Excel(name = "最大托盘", width = 15,type = 4)
    @ApiModelProperty(value = "最大托盘")
    private java.lang.String maxTray;
	/**长*/
	@Excel(name = "长", width = 15,type = 4)
    @ApiModelProperty(value = "长")
    private java.math.BigDecimal longs;
	/**宽*/
	@Excel(name = "宽", width = 15,type = 4)
    @ApiModelProperty(value = "宽")
    private java.math.BigDecimal widths;
	/**高*/
	@Excel(name = "高", width = 15,type = 4)
    @ApiModelProperty(value = "高")
    private java.math.BigDecimal heighs;
	/**最大体积*/
	@Excel(name = "最大体积", width = 15,type = 4)
    @ApiModelProperty(value = "最大体积")
    private java.lang.String maxVolume;
	/**停用*/
	@Excel(name = "停用", width = 15)
    @ApiModelProperty(value = "停用")
    private java.lang.Integer stopUsing;
	/**动线*/
	@Excel(name = "动线", width = 15)
    @ApiModelProperty(value = "动线")
    private java.lang.String moveLine;
	/**电子标签ID*/
	@Excel(name = "电子标签ID", width = 15)
    @ApiModelProperty(value = "电子标签ID")
    private java.lang.String rfid;
	/**最小批量*/
	@Excel(name = "最小批量", width = 15,type = 4)
    @ApiModelProperty(value = "最小批量")
    private java.lang.String minBatch;
	/**最大批量*/
	@Excel(name = "最大批量", width = 15,type = 4)
    @ApiModelProperty(value = "最大批量")
    private java.lang.String maxBatch;
	/**入库口*/
	@Excel(name = "入库口", width = 15)
    @ApiModelProperty(value = "入库口")
    private java.lang.String grEntrance;
	/**出库口*/
	@Excel(name = "出库口", width = 15)
    @ApiModelProperty(value = "出库口")
    private java.lang.String giExit;
	/**仓位组别*/
	@Excel(name = "仓位组别", width = 15)
    @ApiModelProperty(value = "仓位组别")
    private java.lang.String binGroup;
	/**X坐标*/
	@Excel(name = "X坐标", width = 15)
    @ApiModelProperty(value = "X坐标")
    private java.lang.String axisX;
	/**Y坐标*/
	@Excel(name = "Y坐标", width = 15)
    @ApiModelProperty(value = "Y坐标")
    private java.lang.String axisY;
	/**Z坐标*/
	@Excel(name = "Z坐标", width = 15)
    @ApiModelProperty(value = "Z坐标")
    private java.lang.String axisZ;
    /**Z坐标*/
    @Excel(name = "定位id", width = 15)
    @ApiModelProperty(value = "定位id")
    private java.lang.String gpsId;
    /**Z坐标*/
    @Excel(name = "Z坐标", width = 15)
    @ApiModelProperty(value = "Z坐标")
    private java.lang.String positionInfo;
    /**X坐标*/
    @Excel(name = "X0坐标", width = 15)
    @ApiModelProperty(value = "X0坐标")
    private String axisX0;
    /**Y坐标*/
    @Excel(name = "Y0坐标", width = 15)
    @ApiModelProperty(value = "Y0坐标")
    private String axisY0;
    /**Z坐标*/
    @Excel(name = "Z0坐标", width = 15)
    @ApiModelProperty(value = "Z0坐标")
    private String axisZ0;
    /**X坐标*/
    @Excel(name = "X1坐标", width = 15)
    @ApiModelProperty(value = "X1坐标")
    private String axisX1;
    /**Y坐标*/
    @Excel(name = "Y1坐标", width = 15)
    @ApiModelProperty(value = "Y1坐标")
    private String axisY1;
    /**Z坐标*/
    @Excel(name = "Z1坐标", width = 15)
    @ApiModelProperty(value = "Z1坐标")
    private String axisZ1;

    public Object getBinStatus() {
        if (this.stopUsing != null && this.stopUsing == 1) {
            return "停用";
        } else {
            return "启用";
        }
    }
}
