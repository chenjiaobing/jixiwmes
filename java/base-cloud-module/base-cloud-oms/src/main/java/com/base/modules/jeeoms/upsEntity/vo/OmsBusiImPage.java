package com.base.modules.jeeoms.upsEntity.vo;

import com.base.modules.jeeoms.entity.OmsBusiImInfo;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @Description: oms_busi_im
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
@Data
@ApiModel(value="oms_busi_imPage对象", description="oms_busi_im")
public class OmsBusiImPage {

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
	@Excel(name = "备用1", width = 15)
	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	@Excel(name = "备用2", width = 15)
	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	@Excel(name = "备用3", width = 15)
	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	@Excel(name = "备用4", width = 15)
	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
	@Excel(name = "备用5", width = 15)
	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//@Excel(name = "租户字段", width = 15))
	@ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**收货计划单号*/
	@Excel(name = "收货计划单号", width = 15)
	@ApiModelProperty(value = "收货计划单号")
    private String imNo;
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
	@Excel(name = "实际到货时间", width = 15, format = "yyyy-MM-dd")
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
	@Excel(name = "是否盛具回空", width = 15)
	@ApiModelProperty(value = "是否盛具回空")
    private Integer isEmptyContainer;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
	@ApiModelProperty(value = "优先级")
    private String priority;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
	@ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
	/**需求时间*/
	@Excel(name = "需求时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "需求时间")
    private Date needTime;
	/**存储类型*/
	@Excel(name = "存储类型", width = 15)
	@ApiModelProperty(value = "存储类型")
    private String status;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
	@ApiModelProperty(value = "关联单号")
    private String linkNo;
	/**关联类型*/
	@Excel(name = "关联类型", width = 15)
	@ApiModelProperty(value = "关联类型")
    private String linkType;
	/**fileId*/
	@Excel(name = "fileId", width = 15)
	@ApiModelProperty(value = "fileId")
    private String fileId;
	/**审批状态*/
	@Excel(name = "审批状态", width = 15)
	@ApiModelProperty(value = "审批状态")
    private String actStatus;
	/**是否生成收货任务*/
	@Excel(name = "是否生成收货任务", width = 15)
	@ApiModelProperty(value = "是否生成收货任务")
    private String isGenerate;
	/**打印次数*/
	@Excel(name = "打印次数", width = 15)
	@ApiModelProperty(value = "打印次数")
    private Integer printNum;
	/**送货单位*/
	@Excel(name = "送货单位", width = 15)
	@ApiModelProperty(value = "送货单位")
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
	@ExcelCollection(name="oms_busi_im_info")
	@ApiModelProperty(value = "oms_busi_im_info")
	private List<OmsBusiImInfo> omsBusiImInfoList;
	/**订单类型*/
	@Excel(name = "订单类型", width = 15)
	@ApiModelProperty(value = "订单类型")
	private String omsOrderType;
	/**托数*/
	@Excel(name = "托数", width = 15)
	@ApiModelProperty(value = "托数")
	private String omsNumber;
	/**箱数*/
	@Excel(name = "箱数", width = 15)
	@ApiModelProperty(value = "箱数")
	private String omsBoxNumber;
	/**每箱数*/
	@Excel(name = "每箱数", width = 15)
	@ApiModelProperty(value = "每箱数")
	private String omsEveryBoxNumber;
	/**理货维度*/
	@Excel(name = "理货维度", width = 15)
	@ApiModelProperty(value = "理货维度")
	private java.lang.String tallyType;
}
