package com.base.boot.basecloud.wms.basic.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: BOM母件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_bom对象", description="BOM母件管理")
@Data
@TableName("base_bom")
public class BaseBom implements Serializable {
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
	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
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
    /**版本号*/
    @Excel(name = "版本号", width = 15)
    @ApiModelProperty(value = "版本号")
    private java.lang.String version;
	/**母件号1*/
	@Excel(name = "母件号1", width = 15)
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
	/**总成中文名称*/
	@Excel(name = "总成中文名称", width = 15)
    @ApiModelProperty(value = "总成中文名称")
    private java.lang.String wholeZhName;
	/**总成英文名称*/
	@Excel(name = "总成英文名称", width = 15)
    @ApiModelProperty(value = "总成英文名称")
    private java.lang.String wholeEnName;
	/**总成供应商编码*/
	@Excel(name = "总成供应商编码", width = 15, dictTable = "base_supply", dicText = "supply_no", dicCode = "supply_no")
    @Dict(dictTable = "base_supply", dicText = "supply_no", dicCode = "supply_no")
    @ApiModelProperty(value = "总成供应商编码")
    private java.lang.String wholeSupplyNo;
	/**总成供应商*/
	@Excel(name = "总成供应商", width = 15)
    @ApiModelProperty(value = "总成供应商")
    private java.lang.String wholeSupply;
    /**单位*/
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
    /**BOM类型*/
    @Excel(name = "BOM类型", width = 15)
    @ApiModelProperty(value = "BOM类型")
    @Dict(dicCode = "assemby_type")
    private java.lang.String assemblyType;
    /**有效开始时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "有效开始时间")
    private java.util.Date actStartDate;
    /**有效结束时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "有效结束时间")
    private java.util.Date actEndDate;
    /**生产订单号*/
    @Excel(name = "生产订单号", width = 15)
    @ApiModelProperty(value = "生产订单号")
    private java.lang.String aufnr;
}
