package com.base.modules.jeeoms.fedexEntity;

import lombok.Data;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年09月07日 16:05
 */
@Data
public class Pickups {
    //关联帐号值
    private String associatedAccountNumbervalue;
    //取货地址类型
    private String pickupAddressType;
    //公司名称
    private String companyName;
    //人名
    private String personName;
    //电话
    private String phoneNumber;
    //电话分机
    private String phoneExtension;
    //街道
    private String Street;
    //套房
    private String Suite;
    //城市化代码
    private String urbanizationCode;
    //城市
    private String city;
    //州或省代码
    private String stateOrProvinceCode;
    //邮政编码
    private String postalCode;
    //国家代码
    private String countryCode;
    //住宅
    private String residential;
    //地址分类
    private String addressClassification;
    //帐号值
    private String accountNumbervalue;
    //交货指示
    private String deliveryInstructions;
    //就绪日期时间戳
    private String readyDateTimestamp;
    //客户关门时间
    private String customerCloseTime;
    //取件日期类型
    private String pickupDateType;
    //包裹位置
    private String packageLocation;
    //建筑部分
    private String buildingPart;
    //建筑部分描述
    private String buildingPartDescription;
    //提早取件
    private String earlyPickup;
    //供应要求
    private String suppliesRequested;
    //地理邮政编码
    private String geographicalPostalCode;
    //关联帐号类型
    private String associatedAccountNumberType;
    //总重量单位
    private String totalWeightunits;
    //总重量值
    private String totalWeightvalue;
    //包裹数
    private String packageCount;
    //承运人代码
    private String carrierCode;
    //街道线
    private String streetLines;
    //记录城
    private String ofRecordcity;
    //记录州或省代码
    private String ofRecordstateOrProvinceCode;
    //记录州邮政编码
    private String ofRecordstatepostalCode;
    //记录州国家代码
    private String ofRecordstatecountryCode;
    //记录州住宅
    private String ofRecordstateresidential;
    //记录状态地址分类
    private String ofRecordstateaddressClassification;
    //评论
    private String remarks;
    //国家关系
    private String countryRelationships;
    //取件类型
    private String pickupType;
    //追踪号码
    private String trackingNumber;
    //物料描述
    private String commodityDescription;
    //卡车类型
    private String truckType;
    //服务
    private String service;
    //拖车长度
    private String trailerLength;
    //订单号
    private String bookingNumber;
    //尺寸 长度
    private String dimensionslength;
    //尺寸宽度
    private String dimensionswidth;
    //尺寸高度
    private String dimensionsheight;
    //尺寸单位
    private String dimensionsunits;
    //超大包裹数量
    private String oversizePackageCount;
    //地址
    private String address;
    //当地的
    private String locale;
    //格式
    private String format;
    //用户留言
    private String userMessage;
}
