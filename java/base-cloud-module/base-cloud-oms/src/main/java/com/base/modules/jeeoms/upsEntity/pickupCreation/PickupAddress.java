package com.base.modules.jeeoms.upsEntity.pickupCreation;

import lombok.Data;

import java.util.Map;

/**
 * @Description: 取货地址
 * @author: lee
 * @date: 2022年09月06日 16:38
 */
@Data
public class PickupAddress {
    //公司名称
    private String CompanyName;
    //联系人姓名
    private String ContactName;
    //地址栏
    private String AddressLine;
    //房间
    private String Room;
    //地面
    private String Floor;
    //城市
    private String City;
    //州省
    private String StateProvince;
    //城市化
    private String Urbanization;
    //邮政编码
    private String PostalCode;
    //国家代码
    private String CountryCode;
    //住宅指标
    private String ResidentialIndicator;
    //接送的地点
    private String PickupPoint;
    //电话
    private Map<String, Object> Phone;

}
