package com.base.modules.jeeoms.upsEntity.pickupCreation;

import lombok.Data;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年09月06日 16:41
 */
@Data
public class PickupDateInfo {
    //关闭时间
    private String CloseTime;
    //准备时间
    private String ReadyTime;
    //发运时间
    private String PickupDate;
}
