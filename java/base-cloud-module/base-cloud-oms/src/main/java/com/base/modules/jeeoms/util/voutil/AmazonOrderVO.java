package com.base.modules.jeeoms.util.voutil;

import com.google.gson.annotations.SerializedName;
import io.swagger.client.model.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class AmazonOrderVO {
    @SerializedName("AmazonOrderId")
    private String amazonOrderId = null;
    @SerializedName("SellerOrderId")
    private String sellerOrderId = null;
    @SerializedName("PurchaseDate")
    private String purchaseDate = null;
    @SerializedName("LastUpdateDate")
    private String lastUpdateDate = null;
    @SerializedName("OrderStatus")
    private Order.OrderStatusEnum orderStatus = null;
    @SerializedName("FulfillmentChannel")
    private Order.FulfillmentChannelEnum fulfillmentChannel = null;
    @SerializedName("SalesChannel")
    private String salesChannel = null;
    @SerializedName("OrderChannel")
    private String orderChannel = null;
    @SerializedName("ShipServiceLevel")
    private String shipServiceLevel = null;
    @SerializedName("OrderTotal")
    private Money orderTotal = null;
    @SerializedName("NumberOfItemsShipped")
    private Integer numberOfItemsShipped = null;
    @SerializedName("NumberOfItemsUnshipped")
    private Integer numberOfItemsUnshipped = null;
    @SerializedName("PaymentExecutionDetail")
    private PaymentExecutionDetailItemList paymentExecutionDetail = null;
    @SerializedName("PaymentMethod")
    private Order.PaymentMethodEnum paymentMethod = null;
    @SerializedName("PaymentMethodDetails")
    private PaymentMethodDetailItemList paymentMethodDetails = null;
    @SerializedName("MarketplaceId")
    private String marketplaceId = null;
    @SerializedName("ShipmentServiceLevelCategory")
    private String shipmentServiceLevelCategory = null;
    @SerializedName("EasyShipShipmentStatus")
    private String easyShipShipmentStatus = null;
    @SerializedName("CbaDisplayableShippingLabel")
    private String cbaDisplayableShippingLabel = null;
    @SerializedName("OrderType")
    private Order.OrderTypeEnum orderType = null;
    @SerializedName("EarliestShipDate")
    private String earliestShipDate = null;
    @SerializedName("LatestShipDate")
    private String latestShipDate = null;
    @SerializedName("EarliestDeliveryDate")
    private String earliestDeliveryDate = null;
    @SerializedName("LatestDeliveryDate")
    private String latestDeliveryDate = null;
    @SerializedName("IsBusinessOrder")
    private Boolean isBusinessOrder = null;
    @SerializedName("IsPrime")
    private Boolean isPrime = null;
    @SerializedName("IsPremiumOrder")
    private Boolean isPremiumOrder = null;
    @SerializedName("IsGlobalExpressEnabled")
    private Boolean isGlobalExpressEnabled = null;
    @SerializedName("ReplacedOrderId")
    private String replacedOrderId = null;
    @SerializedName("IsReplacementOrder")
    private Boolean isReplacementOrder = null;
    @SerializedName("PromiseResponseDueDate")
    private String promiseResponseDueDate = null;
    @SerializedName("IsEstimatedShipDateSet")
    private Boolean isEstimatedShipDateSet = null;
    @SerializedName("IsSoldByAB")
    private Boolean isSoldByAB = null;
    @SerializedName("IsIBA")
    private Boolean isIBA = null;
    @SerializedName("DefaultShipFromLocationAddress")
    private Address defaultShipFromLocationAddress = null;
    @SerializedName("BuyerInvoicePreference")
    private Order.BuyerInvoicePreferenceEnum buyerInvoicePreference = null;
    @SerializedName("BuyerTaxInformation")
    private BuyerTaxInformation buyerTaxInformation = null;
    @SerializedName("FulfillmentInstruction")
    private FulfillmentInstruction fulfillmentInstruction = null;
    @SerializedName("IsISPU")
    private Boolean isISPU = null;
    @SerializedName("IsAccessPointOrder")
    private Boolean isAccessPointOrder = null;
    @SerializedName("MarketplaceTaxInfo")
    private MarketplaceTaxInfo marketplaceTaxInfo = null;
    @SerializedName("SellerDisplayName")
    private String sellerDisplayName = null;
    @SerializedName("ShippingAddress")
    private Address shippingAddress = null;
    @SerializedName("BuyerInfo")
    private BuyerInfo buyerInfo = null;
    @SerializedName("AutomatedShippingSettings")
    private AutomatedShippingSettings automatedShippingSettings = null;
    @SerializedName("HasRegulatedItems")
    private Boolean hasRegulatedItems = null;
    @SerializedName("orderitems")
    private List<OrderItem> orderitems = new ArrayList<>();
}
