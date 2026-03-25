package com.base.modules.jeeoms.fedexEntity;

import lombok.Data;

import java.util.List;

/**
 * @Description: 地址验证
 * @author: lee
 * @date: 2022年09月07日 15:02
 */
@Data
public class Address {
    private List<String> streetLines;
    private String city;
    private String stateOrProvinceCode;
    private String postalCode;
    private String countryCode;
}
