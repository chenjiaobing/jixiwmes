package com.base.modules.jeeoms.upsEntity;

import com.alibaba.fastjson.annotation.JSONField;
import com.base.modules.jeeoms.upsEntity.pickupCreation.PickupPiece;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年09月06日 16:44
 */
@Data
public class PickupCreationRequest {

    //发运费率指标
    @JSONField(name = "RatePickupIndicator")
    private String RatePickupIndicator;
    //超重指标
    @JSONField(name = "OverweightIndicator")
    private String OverweightIndicator;
    //付款方式
    @JSONField(name = "PaymentMethod")
    private String PaymentMethod;
    //特别说明
    @JSONField(name = "SpecialInstruction")
    private String SpecialInstruction;
    //参考编号
    @JSONField(name = "ReferenceNumber")
    private String ReferenceNumber;
    //备用地址指示器
    @JSONField(name = "AlternateAddressIndicator")
    private String AlternateAddressIndicator;
    //托运人
    @JSONField(name = "Shipper")
    private Map<String, Object> Shipper;
    //发运日期信息
    @JSONField(name = "PickupDateInfo")
    private Map<String, Object> PickupDateInfo;
    //发运地址
    @JSONField(name = "PickupAddress")
    private Map<String, Object> PickupAddress;
    //重量
    @JSONField(name = "TotalWeight")
    private Map<String, Object> TotalWeight;
    //通知
    @JSONField(name = "Notification")
    private Map<String, Object> Notification;
    //发运费用
    @JSONField(name = "PickupPiece")
    private List<PickupPiece> PickupPiece;
    @JSONField(name = "Csr")
    private Map<String, Object> Csr;
}
