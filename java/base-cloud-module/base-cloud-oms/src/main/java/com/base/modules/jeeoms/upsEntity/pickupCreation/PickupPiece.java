package com.base.modules.jeeoms.upsEntity.pickupCreation;

import lombok.Data;

/**
 * @Description: 发运信息
 * @author: lee
 * @date: 2022年09月06日 16:34
 */
@Data
public class PickupPiece {
    //服务代码
    private String ServiceCode;
    //数量
    private String Quantity;
    //目的国家代码
    private String DestinationCountryCode;
    //运送代码
    private String ContainerCode;
}
