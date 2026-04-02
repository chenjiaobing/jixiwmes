package com.base.boot.basecloud.wms.basic.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: BOM子件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_bom_children对象", description="BOM子件管理")
@Data
@TableName("base_bom_children")
public class BaseBomChildren implements Serializable {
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
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**是否排除*/
    @Excel(name = "是否排除", width = 15)
   	@ApiModelProperty(value = "是否排除")
    private java.lang.String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**序号*/
	@Excel(name = "序号", width = 15)
    @ApiModelProperty(value = "序号")
    private java.lang.String seq;
	/**母件号1*/
    @ApiModelProperty(value = "母件号1")
    private java.lang.String motherNo1;
	/**母件号2*/
//	@Excel(name = "母件号2", width = 15)
    @ApiModelProperty(value = "母件号2")
    private java.lang.String motherNo2;
	/**母件号3*/
//	@Excel(name = "母件号3", width = 15)
    @ApiModelProperty(value = "母件号3")
    private java.lang.String motherNo3;
	/**子件号1*/
	@Excel(name = "子件号1", width = 15)
    @ApiModelProperty(value = "子件号1")
    private java.lang.String sonNo1;
	/**子件号2*/
//	@Excel(name = "子件号2", width = 15)
    @ApiModelProperty(value = "子件号2")
    private java.lang.String sonNo2;
	/**来料类型*/
    @Excel(name = "来料类型", width = 15, dicCode = "im_Goods_Type")
    @ApiModelProperty(value = "来料类型")
    @Dict(dicCode = "im_Goods_Type")
    private java.lang.String sonNo3;
	/**物料中文名*/
	@Excel(name = "物料中文名", width = 15)
    @ApiModelProperty(value = "物料中文名")
    private java.lang.String goodsZhName;
	/**物料英文名*/
	@Excel(name = "物料英文名", width = 15)
    @ApiModelProperty(value = "物料英文名")
    private java.lang.String goodsEnName;
	/**数量*/
	@Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private java.lang.String bomNum;
	/**子件供应商代码*/
	@Excel(name = "子件供应商代码", width = 15)
    @ApiModelProperty(value = "子件供应商代码")
    private java.lang.String zjSupplyNo;
	/**子件供应商*/
	@Excel(name = "子件供应商", width = 15)
    @ApiModelProperty(value = "子件供应商")
    private java.lang.String zjSupply;
    /**版本号*/
    @Excel(name = "版本号", width = 15)
    @ApiModelProperty(value = "版本号")
    private java.lang.String version;
    /**子件供应商*/
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
    /**线边工位*/
    @Excel(name = "线边工位", width = 15)
    @ApiModelProperty(value = "线边工位")
    private java.lang.String vspvb;
    /**生产订单号*/
    @Excel(name = "生产订单号", width = 15)
    @ApiModelProperty(value = "生产订单号")
    private java.lang.String aufnr;
}
