package com.base.modules.jeeoms.fedexEntity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 * @Description: fedex下单
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
@ApiModel(value="fedex下单", description="fedex下单")
@Data
public class PlaceAnOrder implements Serializable {
    //  快递下单信息-start
    @TableField(exist = false)
    @ApiModelProperty(value = "发货姓名")
    private String FHPersonName;
    @TableField(exist = false)
    @ApiModelProperty(value = "发货公司名称")
    private String FHCompanyName;
    @TableField(exist = false)
    @ApiModelProperty(value = "发货手机号")
    private String FHPhoneNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "发货详细地址")
    private String FHStreetLines;
    @TableField(exist = false)
    @ApiModelProperty(value = "发货城市")
    private String FHCity;
    @TableField(exist = false)
    @ApiModelProperty(value = "发货洲代码")
    private String FHStateOrProvinceCode;
    @TableField(exist = false)
    @ApiModelProperty(value = "发货邮政编码")
    private String FHPostalCode;
    @TableField(exist = false)
    @ApiModelProperty(value = "发货国家代码")
    private String FHCountryCode;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货姓名")
    private String SHPersonName;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货公司名称")
    private String SHCompanyName;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货手机号")
    private String SHPhoneNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货详细地址")
    private String SHStreetLines;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货城市")
    private String SHCity;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货洲代码")
    private String SHStateOrProvinceCode;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货邮政编码")
    private String SHPostalCode;
    @TableField(exist = false)
    @ApiModelProperty(value = "收货国家代码")
    private String SHCountryCode;


    @TableField(exist = false)
    @ApiModelProperty(value = "DropoffType")
    private String DropoffType; // 可选值 BUSINESS_SERVICE_CENTER DROP_BOX REGULAR_PICKUP REQUEST_COURIER STATION
    @TableField(exist = false)
    @ApiModelProperty(value = "服务类型")
    private String ServiceType; // 可选值 STANDARD_OVERNIGHT, PRIORITY_OVERNIGHT, FEDEX_GROUND
    @TableField(exist = false)
    @ApiModelProperty(value = "包装类型")
    private String PackagingType; // 可选值 FEDEX_BOX, FEDEX_PAK, FEDEX_TUBE, YOUR_PACKAGING


    @TableField(exist = false)
    @ApiModelProperty(value = "付款账户")
    private String PayorAccountNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "客户发货账号")
    private String ClientAccountNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "客户Meter账号")
    private String ClientMeterNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "客户key")
    private String ClientKey;
    @TableField(exist = false)
    @ApiModelProperty(value = "客户密码")
    private String ClientPassword;



    @TableField(exist = false)
    @ApiModelProperty(value = "序列号")
    private String SequenceNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "包裹数量")
    private String GroupPackageCount;
    @TableField(exist = false)
    @ApiModelProperty(value = "重量")
    private String Weight;
    @TableField(exist = false)
    @ApiModelProperty(value = "重量单位")
    private String WeightUnit;
    @TableField(exist = false)
    @ApiModelProperty(value = "尺寸长")
    private String DimensionsLong;
    @TableField(exist = false)
    @ApiModelProperty(value = "尺寸高")
    private String DimensionsHigh;
    @TableField(exist = false)
    @ApiModelProperty(value = "尺寸宽")
    private String DimensionsWide;
    @TableField(exist = false)
    @ApiModelProperty(value = "尺寸单位")
    private String DimensionUnit;
    @TableField(exist = false)
    @ApiModelProperty(value = "REF")
    private String REF;
    @TableField(exist = false)
    @ApiModelProperty(value = "INV")
    private String INV;
    @TableField(exist = false)
    @ApiModelProperty(value = "PO")
    private String PO;

    // 下单信息-end

    // 配置信息
    @TableField(exist = false)
    @ApiModelProperty(value = "标签文件地址")
    private String upLoadPath;

    @TableField(exist = false)
    @ApiModelProperty(value = "请求地址")
    private String url;
}
