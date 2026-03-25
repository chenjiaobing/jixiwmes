package com.base.modules.jeeoms.upsEntity;

import lombok.Data;

import java.util.List;

/**
 * @Description: ups地址验证
 * @author: lee
 * @date: 2022年09月06日 15:07
 */
@Data
public class AddrAuthParams {
    //收货人姓名
    private String ConsigneeName;
    //建筑名称
    private String BuildingName;
    //地址栏
    private List<String> AddressLine;
    //地区
    private String Region;
    //政治部门
    private String PoliticalDivision2;
    //政治部门
    private String PoliticalDivision1;
    //邮政编码初级低
    private String PostcodePrimaryLow;
    //邮政编码扩展低
    private String PostcodeExtendedLow;
    //城市化
    private String Urbanization;
    //国家代码
    private String CountryCode;

}
