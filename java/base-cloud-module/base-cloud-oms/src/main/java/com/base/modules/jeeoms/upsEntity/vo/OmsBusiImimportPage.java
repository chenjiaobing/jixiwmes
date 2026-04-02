package com.base.modules.jeeoms.upsEntity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @Description: oms_busi_im
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
@Data
@ApiModel(value="oms_busi_imPage对象", description="oms_busi_im")
public class OmsBusiImimportPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
    private String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
	@ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
	/**备用1*/
//	@Excel(name = "备用1", width = 15)
	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
//	@Excel(name = "备用2", width = 15)
	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
//	@Excel(name = "备用3", width = 15)
	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
//	@Excel(name = "备用4", width = 15)
	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
//	@Excel(name = "备用5", width = 15)
	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//@Excel(name = "租户字段", width = 15))
	@ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**收货计划单号*/
//	@Excel(name = "收货计划单号", width = 15)
	@ApiModelProperty(value = "收货计划单号")
    private String imNo;
	/**仓库*/
	@Excel(name = "仓库", width = 15)
	@ApiModelProperty(value = "仓库")
	private String warehouseCode;
	/**订单类型*/
	@Excel(name = "订单类型", width = 15)
	@ApiModelProperty(value = "订单类型")
    private String orderType;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
	@ApiModelProperty(value = "供应商编码")
    private String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
	@ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**客户单号*/
	@Excel(name = "客户单号", width = 15)
	@ApiModelProperty(value = "客户单号")
    private String cusNo;
	/**月台编码*/
	@Excel(name = "月台编码", width = 15)
	@ApiModelProperty(value = "月台编码")
    private String platformCode;
	/**是否预约*/
	@Excel(name = "是否预约", width = 15)
	@ApiModelProperty(value = "是否预约")
    private Integer isYuyue;
	/**预计到货时间*/
	@Excel(name = "预计到货时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "预计到货时间")
    private Date expectTime;
	/**实际到货时间*/
//	@Excel(name = "实际到货时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "实际到货时间")
    private Date actTime;
	/**司机*/
	@Excel(name = "司机", width = 15)
	@ApiModelProperty(value = "司机")
    private String driver;
	/**司机电话*/
	@Excel(name = "司机电话", width = 15)
	@ApiModelProperty(value = "司机电话")
    private String driverTel;
	/**车号*/
	@Excel(name = "车号", width = 15)
	@ApiModelProperty(value = "车号")
    private String carNo;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private String remark;
	/**是否盛具回空*/
//	@Excel(name = "是否盛具回空", width = 15)
	@ApiModelProperty(value = "是否盛具回空")
    private Integer isEmptyContainer;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
	@ApiModelProperty(value = "优先级")
    private String priority;

	/**需求时间*/
	@Excel(name = "需求时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "需求时间")
    private Date needTime;
	/**存储类型*/
//	@Excel(name = "存储类型", width = 15)
	@ApiModelProperty(value = "存储类型")
    private String status;
	/**关联单号*/
//	@Excel(name = "关联单号", width = 15)
	@ApiModelProperty(value = "关联单号")
    private String linkNo;
	/**关联类型*/
//	@Excel(name = "关联类型", width = 15)
	@ApiModelProperty(value = "关联类型")
    private String linkType;
	/**fileId*/
//	@Excel(name = "fileId", width = 15)
	@ApiModelProperty(value = "fileId")
    private String fileId;
	/**审批状态*/
//	@Excel(name = "审批状态", width = 15)
	@ApiModelProperty(value = "审批状态")
    private String actStatus;
	/**是否生成收货任务*/
//	@Excel(name = "是否生成收货任务", width = 15)
	@ApiModelProperty(value = "是否生成收货任务")
    private String isGenerate;
	/**打印次数*/
//	@Excel(name = "打印次数", width = 15)
	@ApiModelProperty(value = "打印次数")
    private Integer printNum;
	/**送货单位*/
	@Excel(name = "货物来源", width = 15)
	@ApiModelProperty(value = "货物来源")
    private String shPlace;
	/**入厂时间*/
	@Excel(name = "入厂时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "入厂时间")
    private Date rcTime;
	/**第三方供应商（数据隔离）*/
	@Excel(name = "第三方供应商（数据隔离）", width = 15)
	@ApiModelProperty(value = "第三方供应商（数据隔离）")
	private String omsSuplyCode;

	/**订单类型2*/
	@Excel(name = "订单类型2", width = 15)
	@ApiModelProperty(value = "订单类型2")
	private String omsOrderType;
	/**托数*/
//	@Excel(name = "托数", width = 15)
	@ApiModelProperty(value = "托数")
	private String omsNumber;
	/**箱数*/
//	@Excel(name = "箱数", width = 15)
	@ApiModelProperty(value = "箱数")
	private String omsBoxNumber;
	/**每箱数*/
//	@Excel(name = "每箱数", width = 15)
	@ApiModelProperty(value = "每箱数")
	private String omsEveryBoxNumber;
	/**理货维度*/
	@Excel(name = "理货维度", width = 15)
	@ApiModelProperty(value = "理货维度")
	private String tallyType;


	/**物料件号*/
	@Excel(name = "物料编码", width = 15)
	@ApiModelProperty(value = "物料编码")
	private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
	@ApiModelProperty(value = "物料名称")
	private String materialName;
	/**物料单位*/
//	@Excel(name = "物料单位", width = 15)
	@ApiModelProperty(value = "物料单位")
	private String unit;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
	@ApiModelProperty(value = "计划数量")
	private java.math.BigDecimal planNum;
	/**实际数量*/
//	@Excel(name = "实际数量", width = 15)
	@ApiModelProperty(value = "实际数量")
	private java.math.BigDecimal actNum;
	/**免检类型*/
//	@Excel(name = "免检类型", width = 15)
	@ApiModelProperty(value = "免检类型")
	private String mianjianType;
	/**备注*/
	/**生产日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "生产日期")
	private java.lang.String productionTime;
	/**生产批次*/
	@Excel(name = "生产日期", width = 15)
	@ApiModelProperty(value = "生产日期")
	private String batchNo;
	/**行项目号*/
//	@Excel(name = "行项目号", width = 15)
	@ApiModelProperty(value = "行项目号")
	private String lineItemNo;
	/**送检数量*/
//	@Excel(name = "送检数量", width = 15)
	@ApiModelProperty(value = "送检数量")
	private java.math.BigDecimal songjianNum;
	/**送检比例*/
//	@Excel(name = "送检比例", width = 15)
	@ApiModelProperty(value = "送检比例")
	private java.math.BigDecimal songjianBl;
	/**规格*/
//	@Excel(name = "规格", width = 15)
	@ApiModelProperty(value = "规格")
	private String specs;
	/**箱数*/
//	@Excel(name = "箱数", width = 15)
	@ApiModelProperty(value = "箱数")
	private java.math.BigDecimal boxNum;
	/**箱号*/
//	@Excel(name = "箱号", width = 15)
	@ApiModelProperty(value = "箱号")
	private String boxNo;
	/**状态*/

	/**是否退货*/
//	@Excel(name = "是否退货", width = 15)
	@ApiModelProperty(value = "是否退货")
	private Integer isReturn;
	/**是否送检*/
//	@Excel(name = "是否送检", width = 15)
	@ApiModelProperty(value = "是否送检")
	private Integer isSongjian;
	/**供应商编码*/

	/**每箱数量*/
//	@Excel(name = "每箱数量", width = 15)
	@ApiModelProperty(value = "每箱数量")
	private java.math.BigDecimal boxNumUnit;
	/**来料类型*/
	@Excel(name = "来料类型", width = 15)
	@ApiModelProperty(value = "来料类型")
	private String imGoodsType;
	/**已收数量*/
//	@Excel(name = "已收数量", width = 15)
	@ApiModelProperty(value = "已收数量")
	private java.math.BigDecimal ysNum;
	/**未收数量*/
//	@Excel(name = "未收数量", width = 15)
	@ApiModelProperty(value = "未收数量")
	private java.math.BigDecimal wsNum;
	/**返修标志*/
//	@Excel(name = "返修标志", width = 15)
	@ApiModelProperty(value = "返修标志")
	private String fxFlag;
	/*总共几箱**/
//	@Excel(name = "箱数量", width = 15)
	@ApiModelProperty(value = "箱数量")
	private java.lang.String boxCount;
	/*托数**/
//	@Excel(name = "托数", width = 15)
	@ApiModelProperty(value = "托数")
	private java.lang.String stockCount;

	/*每托数量**/
//	@Excel(name = "每托数量", width = 15)
	@ApiModelProperty(value = "每托数量")
	private java.lang.String stockNum;

	/**三方订单号*/
	@Excel(name = "三方订单号", width = 15)
	@ApiModelProperty(value = "三方订单号")
	private String omsThirdpartyorderCode;



}
