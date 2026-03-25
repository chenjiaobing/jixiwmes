package com.base.modules.jeeoms.upsEntity.pickupCreation;

import lombok.Data;

/**
 * @Description: 通知
 * @author: lee
 * @date: 2022年09月06日 16:32
 */
@Data
public class Notification {
    //确认电子邮件地址
    private String ConfirmationEmailAddress;
    //无法送达的电子邮件地址
    private String UndeliverableEmailAddress;
}
