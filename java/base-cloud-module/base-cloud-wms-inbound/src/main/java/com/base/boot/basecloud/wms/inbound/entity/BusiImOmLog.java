package com.base.boot.basecloud.wms.inbound.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: busi_im_om_log
 * @Author: base-boot
 * @Date:   2022-12-20
 * @Version: V1.0
 */
@Data
@TableName("busi_im_om_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_im_om_log对象", description="busi_im_om_log")
public class BusiImOmLog implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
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
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    @TableLogic
    private java.lang.Integer isDel;
	/**备用1*/
	@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	@Excel(name = "租户字段", width = 15)
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**出入库类型*/
	@Excel(name = "出入库类型", width = 15, dicCode = "stype")
	@Dict(dicCode = "stype")
    @ApiModelProperty(value = "出入库类型")
    private java.lang.String stype;
	/**单据类型*/
	@Excel(name = "单据类型", width = 15, dicCode = "order_type_all")
	@Dict(dicCode = "order_type_all")
    @ApiModelProperty(value = "单据类型")
    private java.lang.String orderType;
	/**单据编号*/
	@Excel(name = "单据编号", width = 15)
    @ApiModelProperty(value = "单据编号")
    private java.lang.String orderNo;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
	/**客户号*/
	@Excel(name = "客户号", width = 15)
    @ApiModelProperty(value = "客户号")
    private java.lang.String cusNo;
	/**记录时间*/
	@Excel(name = "记录时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "记录时间")
    private java.util.Date dateTime;
	/**车牌号*/
	@Excel(name = "车牌号", width = 15)
    @ApiModelProperty(value = "车牌号")
    private java.lang.String carNo;
	/**货物来源*/
	@Excel(name = "货物来源", width = 15, dicCode = "sh_place")
	@Dict(dicCode = "sh_place")
    @ApiModelProperty(value = "货物来源")
    private java.lang.String shPlace;
	/**需求部门*/
	@Excel(name = "需求部门", width = 15, dicCode = "need_dept")
	@Dict(dicCode = "need_dept")
    @ApiModelProperty(value = "需求部门")
    private java.lang.String needDept;
	/**出库类型*/
	@Excel(name = "出库类型", width = 15, dicCode = "out_type")
	@Dict(dicCode = "out_type")
    @ApiModelProperty(value = "出库类型")
    private java.lang.String outmType;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15, dicCode = "conf_wh,wh_name,warehouse_code")
	@Dict(dicCode = "conf_wh,wh_name,warehouse_code")
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String whno;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private java.math.BigDecimal planNum;
	/**存储类型编号*/
	@Excel(name = "存储类型编号", width = 15)
    @ApiModelProperty(value = "存储类型编号")
    private java.lang.String storTypeNo;
	/**仓位*/
	@Excel(name = "仓位", width = 15)
    @ApiModelProperty(value = "仓位")
    private java.lang.String binNo;
	/**盛具码*/
	@Excel(name = "盛具码", width = 15)
    @ApiModelProperty(value = "盛具码")
    private java.lang.String stackNo;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
}
