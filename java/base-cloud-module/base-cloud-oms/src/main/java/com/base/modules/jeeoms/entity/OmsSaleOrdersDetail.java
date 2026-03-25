package com.base.modules.jeeoms.entity;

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
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: oms_sale_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@ApiModel(value="oms_sale_orders_detail对象", description="oms_sale_orders_detail")
@Data
@TableName("oms_sale_orders_detail")
public class OmsSaleOrdersDetail implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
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
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
	/**系统组织编码*/
    @ApiModelProperty(value = "系统组织编码")
    private String sysOrgCode;
	/**订单编号*/
    @ApiModelProperty(value = "订单编号")
    private String omsOrderCode;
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
	@Excel(name = "下单数量", width = 15)
    @ApiModelProperty(value = "下单数量")
    private String omsBuyorderNumber;
	/**发货数量*/
	@Excel(name = "发货数量", width = 15)
    @ApiModelProperty(value = "发货数量")
    private String omsShipmentsNumber;
	/**退货数量*/
	@Excel(name = "退货数量", width = 15)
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

    //配置表数量
    @TableField(exist = false)
    private String busi;

    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;

    /**是否免检*/
    @Excel(name = "免检类型", width = 15)
    @ApiModelProperty(value = "免检类型")
    @Dict(dicCode = "is_mianjian")
    private String mianjianType;

    /**箱数*/
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private BigDecimal boxNum;

}
