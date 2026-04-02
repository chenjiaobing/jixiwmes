package com.base.boot.basecloud.wms.outbound.vo;

import java.util.List;

import com.base.boot.basecloud.wms.outbound.entity.BusiOmInfo;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@ApiModel(value="busi_omPage对象", description="出库主表")
public class BusiOmPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
	//	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
	@ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
	//	@Excel(name = "备用1", width = 15)
	@ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
	//	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**出库单号*/
	@Excel(name = "出库单号", width = 15)
	@ApiModelProperty(value = "出库单号")
    private java.lang.String omNo;
	/**计划编号*/
	@Excel(name = "计划编号", width = 15)
	@ApiModelProperty(value = "计划编号")
    private java.lang.String planNo;
	/**计划行项目*/
	@Excel(name = "计划行项目", width = 15)
	@ApiModelProperty(value = "计划行项目")
    private java.lang.String planId;
	/**要求交货时间*/
	@Excel(name = "要求交货时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "要求交货时间")
    private java.util.Date endTime;
	/**发料时间*/
	@Excel(name = "发料时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "发料时间")
    private java.util.Date planTime;
	/**下达人*/
	@Excel(name = "下达人", width = 15)
	@ApiModelProperty(value = "下达人")
    private java.lang.String planUser;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**状态*/
	@Excel(name = "状态", width = 15)
	@ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**出库类型*/
	@Excel(name = "出库类型", width = 15, dicCode = "order_type_all")
	@ApiModelProperty(value = "出库类型")
	@Dict(dicCode = "order_type_all")
    private java.lang.String omType;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
	@ApiModelProperty(value = "优先级")
    private java.lang.String priority;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
	@ApiModelProperty(value = "仓库编号")
	private java.lang.String warehouseCode;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
	@ApiModelProperty(value = "关联单号")
	private java.lang.String linkNo;
	/**关联类型*/
	@Excel(name = "关联类型", width = 15)
	@ApiModelProperty(value = "关联类型")
	private java.lang.String linkType;
	/**打印次数*/
	@Excel(name = "打印次数", width = 15)
	@ApiModelProperty(value = "打印次数")
	private java.lang.Integer printNum;
	/**是否生成发料任务*/
	@Excel(name = "是否生成发料任务", width = 15, dicCode = "is_select")
	@ApiModelProperty(value = "是否生成发料任务")
	@Dict(dicCode = "is_select")
	private java.lang.String isGenerate;
	/**出库类型*/
	@Excel(name = "出库类型", width = 15)
	@ApiModelProperty(value = "出库类型")
	@Dict(dicCode = "order_type_fxck")
	private java.lang.String outmType;

	@ExcelCollection(name="出库详细表")
	@ApiModelProperty(value = "出库详细表")
	private List<BusiOmInfo> busiOmInfoList;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
	@ApiModelProperty(value = "供应商编码")
	private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
	@ApiModelProperty(value = "供应商名称")
	private java.lang.String supplierName;
	/**授权人*/
	@Excel(name = "授权人", width = 15)
	@ApiModelProperty(value = "授权人")
	private java.lang.String idCard;
	/**授权人名称*/
	@Excel(name = "授权人名称", width = 15)
	@ApiModelProperty(value = "授权人名称")
	private java.lang.String authName;
	/**需求部门*/
	@Excel(name = "需求部门", width = 15)
	@ApiModelProperty(value = "需求部门")
	private java.lang.String needDept;
	/**班次*/
	@Excel(name = "班次", width = 15)
	@ApiModelProperty(value = "班次")
	private java.lang.String workClass;
	/**收件人详细地址*/
	@Excel(name = "收件人详细地址", width = 15)
	@ApiModelProperty(value = "收件人详细地址")
	private String omsReceiverAddr;
	/**发货快递单号*/
	@Excel(name = "发货快递单号", width = 15)
	@ApiModelProperty(value = "发货快递单号")
	private String omsShipmentsTrackingNumber;

	/**oms订单号*/
	@ApiModelProperty(value = "oms订单号")
	private String omsOrderid;


	/*订单类型**/
	@Excel(name = "订单类型", width = 15)
	@ApiModelProperty(value = "订单类型")
	private java.lang.String typeoforder;


	/*预包数量**/
	@Excel(name = "预包数量", width = 15)
	@ApiModelProperty(value = "预包数量")
	private java.lang.String numberOfPrepackages;


	/*预包数量**/
	@Excel(name = "货品ID数量", width = 15)
	@ApiModelProperty(value = "货品ID数量")
	private java.lang.String numberOfGoods;
	@Excel(name = "订单数量", width = 15)
	@ApiModelProperty(value = "订单数量")
	private java.lang.String numberOfOrder;

	@Excel(name = "产品数量", width = 15)
	@ApiModelProperty(value = "产品数量")
	private java.lang.String numberOfProduct;
	@Excel(name = "产品链路名称", width = 15)
	@ApiModelProperty(value = "产品链路名称")
	private java.lang.String productLink;
	@Excel(name = "车型", width = 15)
	@ApiModelProperty(value = "车型")
	private java.lang.String motorcyCle;

	@Excel(name = "车牌号", width = 15)
	@ApiModelProperty(value = "车牌号")
	private java.lang.String carNumber;


	@Excel(name = "联系方式", width = 15)
	@ApiModelProperty(value = "联系方式")
	private java.lang.String contAct;

	/**波次单号*/
	@ApiModelProperty(value = "波次单号")
	private java.lang.String bcNo;

	/**物流单号*/
	@ApiModelProperty(value = "物流单号")
	private java.lang.String expressNo;

	/**仓单状态*/
	@ApiModelProperty(value = "仓单状态")
	private java.lang.String whStatus;

	/**仓单附件*/
	@ApiModelProperty(value = "仓单附件")
	private java.lang.String whAttach;


	/**唯一id*/
	@Excel(name = "唯一id", width = 15)
	@ApiModelProperty(value = "唯一id")
	private String MgsId;

	/**接口编号*/
	@Excel(name = "接口编号", width = 15)
	@ApiModelProperty(value = "接口编号")
	private String NtfId;

	/**CaseMark*/
	@Excel(name = "CaseMark", width = 15)
	@ApiModelProperty(value = "CaseMark")
	private String CaseMark;

	/**每板限重*/
	@Excel(name = "TraId", width = 15)
	@ApiModelProperty(value = "TraId")
	private String TraId;

}
