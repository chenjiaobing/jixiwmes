package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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

import static org.bouncycastle.asn1.x500.style.RFC4519Style.serialNumber;

/**
 * @Description: 入库箱标
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
@ApiModel(value="busi_im_box对象", description="入库箱标")
@Data
@TableName("busi_im_box")
public class BusiImBox implements Serializable {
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
    @Excel(name = "创建日期", width = 15)
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "入库日期")
    private java.util.Date createTime;
	/**更新人*/
    @Excel(name = "更新人", width = 15)

    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
    @Excel(name = "更新日期", width = 15)
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
	@Excel(name = "箱号", width = 15)
    @ApiModelProperty(value = "箱号")//1、2、3
    private java.lang.String attr1;
	/**收货状态*/
	@Excel(name = "收货状态", width = 15)
    @ApiModelProperty(value = "收货状态")
    private java.lang.String attr2;
	/**库存标识*/
	@Excel(name = "库存标识", width = 15)
    @ApiModelProperty(value = "库存标识")
    private java.lang.String attr3;
	/**供应商编码*/
	@Excel(name = "客户编码/供应商编码", width = 15)
    @ApiModelProperty(value = "客户编码/供应商编码")
    private java.lang.String attr4;
	/**备用5*/
	@Excel(name = "主机图号", width = 15)
    @ApiModelProperty(value = "主机图号")
    private java.lang.String attr5;
	/**租户字段*/
	//@Excel(name = "租户字段", width = 15))
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**箱号*/
	@Excel(name = "箱码", width = 15)
    @ApiModelProperty(value = "箱码")
    private java.lang.String boxNo;
	/**箱数量*/
	@Excel(name = "箱数量", width = 15)
    @ApiModelProperty(value = "箱数量")
    private java.math.BigDecimal boxNum;
	/**托盘号*/
//	@Excel(name = "托盘号", width = 15)
    @ApiModelProperty(value = "托盘号")
    private java.lang.String stackNo;
	/**托盘数量*/
//	@Excel(name = "托盘数量", width = 15)
    @ApiModelProperty(value = "托盘数量")
    private java.math.BigDecimal stackNum;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
	/**关联类型*/
//	@Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    private java.lang.String linkType;
	/**关联行项目号*/
	@Excel(name = "关联行项目号", width = 15)
    @ApiModelProperty(value = "关联行项目号")
    private java.lang.String lineLinkItemNo;
	/**imInfoId*/
    @ApiModelProperty(value = "imInfoId")
    private java.lang.String imInfoId;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**物料件号*/
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String MaterialCode;
    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String MaterialName;
    /**物料单位*/
    @Excel(name = "物料单位", width = 15)
    @ApiModelProperty(value = "物料单位")
    private java.lang.String unit;
    /**状态*/
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String statusitem;
    /**生产批次号*/
    @Excel(name = "生产批次号", width = 15)
    @ApiModelProperty(value = "生产批次号")
    private java.lang.String procharg;
    /**批次号*/
    @Excel(name = "批次号", width = 15)
    @ApiModelProperty(value = "批次号")
    private java.lang.String charg;
    /**生产订单*/
    @Excel(name = "生产订单", width = 15)
    @ApiModelProperty(value = "生产订单")
    private java.lang.String procode;
    /**类型*/
    @Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private java.lang.String type;
    /**源数据*/
    @Excel(name = "发货库存地点", width = 15)
    @ApiModelProperty(value = "发货库存地点")
    private java.lang.String source;
    /**规格*/
    @Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private java.lang.String scft;
    /**品种*/  //1成品半成品 2产线退料
    @Excel(name = "是否投料", width = 15)
    @ApiModelProperty(value = "是否投料")
    private java.lang.String breed;
    @Excel(name = "关联箱码", width = 15)
    @ApiModelProperty(value = "关联箱码")
    private java.lang.String assboxno;
    /**imInfoId*/
    @ApiModelProperty(value = "infoId")
    private java.lang.String  infoId;
    @Excel(name = "bin值", width = 15)
    @ApiModelProperty(value = "bin值")
    private String binv;
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
    @Excel(name = "库存地点", width = 15)
    @ApiModelProperty(value = "库存地点")
    private String lgort;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String WarehouseCode;
//    @Excel(name = "箱号", width = 15)
    @ApiModelProperty(value = "箱号")
    private String qrCode;
    @Excel(name = "储位", width = 15)
    @ApiModelProperty(value = "储位")
    private String  binNo;
    @Excel(name = "盘点数量", width = 15)
    @ApiModelProperty(value = "盘点数量")
    private java.math.BigDecimal pdNum;
    /**预留*/
    @Excel(name = "预留", width = 15)
    @ApiModelProperty(value = "预留")
    private java.lang.String rsnum;
    /**预留行*/
    @Excel(name = "预留行", width = 15)
    @ApiModelProperty(value = "预留行")
    private java.lang.String rspos;
    @Excel(name = "入库日期", width = 15)
    @ApiModelProperty(value = "入库日期")
    private java.lang.String rkrq;
    @Excel(name = "导入标识", width = 15)
    @ApiModelProperty(value = "导入标识")
    private java.lang.String drbs;

    @ApiModelProperty(value = "删除标识")
    @TableField(exist = false)
    private java.lang.String loekz;
    @ApiModelProperty(value = "导入状态")
    @TableField(exist = false)
    private java.lang.String drzt;
    @ApiModelProperty(value = "临时字段")
    @TableField(exist = false)
    private java.lang.String tempField1;

    public Object getSerialNumber() {
        return serialNumber;
    }
}
