package com.base.modules.jeeoms.upsEntity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: oms_sale_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Data
@ApiModel(value="oms_sale_ordersPage对象", description="oms_sale_orders")
public class OmsSaleOrdersimportPage {

	/**id*/
	@ApiModelProperty(value = "id")
    private String id;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "创建时间")
    private Date createTime;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "修改时间")
    private Date updateTime;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
    private String createBy;
	/**修改人*/
	@ApiModelProperty(value = "修改人")
    private String updateBy;
	/**系统组织编码*/
	@ApiModelProperty(value = "系统组织编码")
    private String sysOrgCode;
	/**订单编号*/
//	@Excel(name = "订单编号", width = 15)
	@ApiModelProperty(value = "订单编号")
    private String omsOrderCode;
	/**电商平台*/
	@Excel(name = "电商平台", width = 15)
	@ApiModelProperty(value = "电商平台")
    private String omsCommercePlatform;
	/**三方订单号*/
	@Excel(name = "三方订单号", width = 15)
	@ApiModelProperty(value = "三方订单号")
    private String omsThirdpartyorderCode;
	/**订单类型*/
	@Excel(name = "订单类型", width = 15)
	@ApiModelProperty(value = "订单类型")
    private String omsOrderType;
	/**下单时间*/
	@Excel(name = "下单时间", width = 15)
	@ApiModelProperty(value = "下单时间")
    private String omsOrderTime;
	/**下载时间*/
//	@Excel(name = "下载时间", width = 15)
	@ApiModelProperty(value = "下载时间")
    private String omsDownloadTime;
	/**处理人账号*/
//	@Excel(name = "处理人账号", width = 15)
	@ApiModelProperty(value = "处理人账号")
    private String omsHandlerAccount;
	/**处理人*/
//	@Excel(name = "处理人", width = 15)
	@ApiModelProperty(value = "处理人")
    private String omsHandlerName;
	/**分派人账号*/
//	@Excel(name = "分派人账号", width = 15)
	@ApiModelProperty(value = "分派人账号")
    private String omsTaskAccount;
	/**分派人*/
//	@Excel(name = "分派人", width = 15)
	@ApiModelProperty(value = "分派人")
    private String omsTaskName;
	/**客户编码*/
//	@Excel(name = "客户编码", width = 15)
	@ApiModelProperty(value = "客户编码")
    private String omsCustomerCode;
	/**客户名称*/
//	@Excel(name = "客户名称", width = 15)
	@ApiModelProperty(value = "客户名称")
    private String omsCustomerName;
	/**客户账号*/
	@Excel(name = "客户账号", width = 15)
	@ApiModelProperty(value = "客户账号")
    private String omsCustomerAccount;
	/**收件人*/
	@Excel(name = "收件人", width = 15)
	@ApiModelProperty(value = "收件人")
    private String omsReceiverName;
	/**收件人电话*/
	@Excel(name = "收件人电话", width = 15)
	@ApiModelProperty(value = "收件人电话")
    private String omsReceiverPhone;
	/**收件人详细地址*/
	@Excel(name = "收件人详细地址", width = 15)
	@ApiModelProperty(value = "收件人详细地址")
    private String omsReceiverAddr;
	/**收货人国家*/
	@Excel(name = "收货人国家", width = 15)
	@ApiModelProperty(value = "收货人国家")
    private String omsReceiverCountry;
	/**收货人所在州*/
	@Excel(name = "收货人所在州", width = 15)
	@ApiModelProperty(value = "收货人所在州")
    private String omsReceiverProvince;
	/**收货人所在县*/
	@Excel(name = "收货人所在县", width = 15)
	@ApiModelProperty(value = "收货人所在县")
    private String omsReceiverCity;
	/**收货人所在市*/
	@Excel(name = "收货人所在市", width = 15)
	@ApiModelProperty(value = "收货人所在市")
    private String omsReceiverArea;
	/**原订单号*/
	@Excel(name = "原订单号", width = 15)
	@ApiModelProperty(value = "原订单号")
    private String omsOriginalorderNumber;
	/**订单总数*/
	@Excel(name = "订单总数", width = 15)
	@ApiModelProperty(value = "订单总数")
    private String omsOrderTotal;
	/**订单总额*/
//	@Excel(name = "订单总额", width = 15)
	@ApiModelProperty(value = "订单总额")
    private String omsOrderAmount;
	/**订单状态*/
//	@Excel(name = "订单状态", width = 15)
	@ApiModelProperty(value = "订单状态")
    private String omsOrderStatus;
	/**付款状态*/
//	@Excel(name = "付款状态", width = 15)
	@ApiModelProperty(value = "付款状态")
    private String omsPaymentStatus;
	/**付款金额*/
//	@Excel(name = "付款金额", width = 15)
	@ApiModelProperty(value = "付款金额")
    private String omsPaymentAmount;
	/**退款状态*/
//	@Excel(name = "退款状态", width = 15)
	@ApiModelProperty(value = "退款状态")
    private String omsRefundStatus;
	/**退款金额*/
//	@Excel(name = "退款金额", width = 15)
	@ApiModelProperty(value = "退款金额")
    private String omsRefundAmount;
	/**退货状态*/
//	@Excel(name = "退货状态", width = 15)
	@ApiModelProperty(value = "退货状态")
    private String omsSalereturnStatus;
	/**退货快递单号*/
//	@Excel(name = "退货快递单号", width = 15)
	@ApiModelProperty(value = "退货快递单号")
    private String omsSalereturnTrackingNumber;
	/**退货快递商*/
//	@Excel(name = "退货快递商", width = 15)
	@ApiModelProperty(value = "退货快递商")
    private String omsSalereturnTrackingName;
	/**结算币种*/
//	@Excel(name = "结算币种", width = 15)
	@ApiModelProperty(value = "结算币种")
    private String omsSettlementCurrency;
	/**发货状态*/
//	@Excel(name = "发货状态", width = 15)
	@ApiModelProperty(value = "发货状态")
    private String omsShipmentsStatus;
	/**发货时间*/
//	@Excel(name = "发货时间", width = 15)
	@ApiModelProperty(value = "发货时间")
    private String omsShipmentsTime;
	/**发货人*/
	@Excel(name = "发货人", width = 15)
	@ApiModelProperty(value = "发货人")
    private String omsShipmentsPerson;
	/**发货快递单号*/
//	@Excel(name = "发货快递单号", width = 15)
	@ApiModelProperty(value = "发货快递单号")
    private String omsShipmentsTrackingNumber;
	/**发货快递商*/
	@Excel(name = "发货快递商", width = 15)
	@ApiModelProperty(value = "发货快递商")
    private String omsShipmentsTrackingName;
	/**合单标志*/
//	@Excel(name = "合单标志", width = 15)
	@ApiModelProperty(value = "合单标志")
    private String omsMergeorderMark;
	/**拆单标志*/
//	@Excel(name = "拆单标志", width = 15)
	@ApiModelProperty(value = "拆单标志")
    private String omsApartorderMark;
	/**快递备注*/
	@Excel(name = "快递备注", width = 15)
	@ApiModelProperty(value = "快递备注")
    private String omsExpressRemark;
	/**单据备注*/
	@Excel(name = "单据备注", width = 15)
	@ApiModelProperty(value = "单据备注")
    private String omsOrderRemark;
	/**oms_jud_sept*/
//	@Excel(name = "是否拆单", width = 15)
	@ApiModelProperty(value = "是否拆单")
	private String omsJudSept;

	/**第三方供应商（数据隔离）*/
	@Excel(name = "第三方供应商（数据隔离）", width = 15)
	@ApiModelProperty(value = "第三方供应商（数据隔离）")
	private String omsSuplyCode;
	/**单据类型（退货，补货，换货）*/
	@Excel(name = "单据类型", width = 15)
	@ApiModelProperty(value = "单据类型")
	private String omsDocumentType;
//	@Excel(name = "预计到货时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "预计到货时间")
	private Date expectTime;
	@Excel(name = "仓库", width = 15)
	@ApiModelProperty(value = "仓库")
	private String warehouseCode;

	/**物料编码*/
	@Excel(name = "物料编码", width = 15)
	@ApiModelProperty(value = "物料编码")
	private String omsGoodsCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
	@ApiModelProperty(value = "物料名称")
	private String omsGoodsName;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
	@ApiModelProperty(value = "物料分类")
	private String omsGoodsType;
	/**下单数量*/
	@Excel(name = "计划数量", width = 15)
	@ApiModelProperty(value = "计划数量")
	private String omsBuyorderNumber;
	/**发货数量*/
	@Excel(name = "发货数量", width = 15)
	@ApiModelProperty(value = "发货数量")
	private String omsShipmentsNumber;
	/**退货数量*/
//	@Excel(name = "退货数量", width = 15)
	@ApiModelProperty(value = "退货数量")
	private String omsSalesreturnNumber;
	/**物料规格*/
	@Excel(name = "物料规格", width = 15)
	@ApiModelProperty(value = "物料规格")
	private String omsGoodsSpecification;
	/**是否赠品*/
	@Excel(name = "是否赠品", width = 15)
	@ApiModelProperty(value = "是否赠品")
	private String omsWhetherGift;
	/**物料包装*/
	@Excel(name = "物料包装", width = 15)
	@ApiModelProperty(value = "物料包装")
	private String omsGoodsPackage;
	/**包装体积*/
	@Excel(name = "包装体积", width = 15)
	@ApiModelProperty(value = "包装体积")
	private String omsPackageVolume;
	/**物料重量*/
	@Excel(name = "物料重量", width = 15)
	@ApiModelProperty(value = "物料重量")
	private String omsGoodsWeight;
	/**物料单位*/
	@Excel(name = "物料单位", width = 15)
	@ApiModelProperty(value = "物料单位")
	private String omsGoodsUnit;
	/**是否单独运输*/
	@Excel(name = "是否单独运输", width = 15)
	@ApiModelProperty(value = "是否单独运输")
	private String omsShippedSeparately;
	/**箱数*/
	@Excel(name = "每箱数量", width = 15)
	@ApiModelProperty(value = "每箱数量")
	private BigDecimal boxNum;
}
