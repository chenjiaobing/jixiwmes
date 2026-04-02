package com.base.modules.jeeoms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: oms_busi_im_info
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
@ApiModel(value="oms_busi_im_info对象", description="oms_busi_im_info")
@Data
@TableName("oms_busi_im_info")
public class OmsBusiImInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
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
    @ApiModelProperty(value = "收货计划单号")
    private String imNo;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**物料单位*/
	@Excel(name = "物料单位", width = 15)
    @ApiModelProperty(value = "物料单位")
    private String unit;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private java.math.BigDecimal planNum;
	/**实际数量*/
	@Excel(name = "实际数量", width = 15)
    @ApiModelProperty(value = "实际数量")
    private java.math.BigDecimal actNum;
	/**免检类型*/
	@Excel(name = "免检类型", width = 15)
    @ApiModelProperty(value = "免检类型")
    private String mianjianType;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**生产批次*/
	@Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private String batchNo;
	/**行项目号*/
	@Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private String lineItemNo;
	/**送检数量*/
	@Excel(name = "送检数量", width = 15)
    @ApiModelProperty(value = "送检数量")
    private java.math.BigDecimal songjianNum;
	/**送检比例*/
	@Excel(name = "送检比例", width = 15)
    @ApiModelProperty(value = "送检比例")
    private java.math.BigDecimal songjianBl;
	/**规格*/
	@Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private String specs;
	/**箱数*/
	@Excel(name = "箱数", width = 15)
    @ApiModelProperty(value = "箱数")
    private java.math.BigDecimal boxNum;
	/**箱号*/
	@Excel(name = "箱号", width = 15)
    @ApiModelProperty(value = "箱号")
    private String boxNo;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String status;
	/**是否退货*/
	@Excel(name = "是否退货", width = 15)
    @ApiModelProperty(value = "是否退货")
    private Integer isReturn;
	/**是否送检*/
	@Excel(name = "是否送检", width = 15)
    @ApiModelProperty(value = "是否送检")
    private Integer isSongjian;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**每箱数量*/
	@Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private java.math.BigDecimal boxNumUnit;
	/**来料类型*/
	@Excel(name = "来料类型", width = 15)
    @ApiModelProperty(value = "来料类型")
    private String imGoodsType;
	/**已收数量*/
	@Excel(name = "已收数量", width = 15)
    @ApiModelProperty(value = "已收数量")
    private java.math.BigDecimal ysNum;
	/**未收数量*/
	@Excel(name = "未收数量", width = 15)
    @ApiModelProperty(value = "未收数量")
    private java.math.BigDecimal wsNum;
	/**返修标志*/
	@Excel(name = "返修标志", width = 15)
    @ApiModelProperty(value = "返修标志")
    private String fxFlag;
    /*总共几箱**/
    @Excel(name = "箱数量", width = 15)
    @ApiModelProperty(value = "箱数量")
    private java.lang.String boxCount;
    /*托数**/
    @Excel(name = "托数", width = 15)
    @ApiModelProperty(value = "托数")
    private java.lang.String stockCount;

    /*每托数量**/
    @Excel(name = "每托数量", width = 15)
    @ApiModelProperty(value = "每托数量")
    private java.lang.String stockNum;

    /**生产日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "生产日期")
    private java.lang.String productionTime;
}
