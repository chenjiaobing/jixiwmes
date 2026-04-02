package com.base.modules.jeeoms.upsEntity.vo.wmsVo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: 物料供应商信息(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_goods_supply对象", description="物料供应商信息(子)")
@Data
@TableName("base_goods_supply")
public class BaseGoodsSupplyVo implements Serializable {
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
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
   //	 @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	@TableLogic
   //	 @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**物料件号*/
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplyNo;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**供应商物料编码*/
	@Excel(name = "供应商物料编码", width = 15)
    @ApiModelProperty(value = "供应商物料编码")
    private String supplyGoodsNo;
	/**堆码层数*/
	@Excel(name = "堆码层数", width = 15)
    @ApiModelProperty(value = "堆码层数")
    private String dmNum;
	/**堆码每层箱数*/
	@Excel(name = "堆码每层箱数", width = 15)
    @ApiModelProperty(value = "堆码每层箱数")
    private String dmBoxNum;
	/**每箱数量*/
	@Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private String eachDBoxNum;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
    @ApiModelProperty(value = "物料分类")
    private String goodsType;
	/**有效开始时间*/
	@Excel(name = "有效开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "有效开始时间")
    private Date actStartDate;
	/**有效结束时间*/
	@Excel(name = "有效结束时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "有效结束时间")
    private Date actEndDate;
	/**物料供应商附件*/
	@Excel(name = "物料供应商附件", width = 15)
    @ApiModelProperty(value = "物料供应商附件")
    private String goodsSupplyFileId;
	/**物料分类描述*/
	@Excel(name = "物料分类描述", width = 15)
    @ApiModelProperty(value = "物料分类描述")
    private String goodsTypeDesc;
	/**物料供应商附件*/
	@Excel(name = "检验类型", width = 15)
    @ApiModelProperty(value = "检验类型")
    @Dict(dicCode = "is_mianjian")
    private String mianjianType;
    /**物料供应商附件*/
    @Excel(name = "是否送检", width = 15)
    @ApiModelProperty(value = "是否送检")
    @Dict(dicCode = "is_select")
    private Integer isSongjian;
    /**物料供应商附件*/
    @Excel(name = "送检数量", width = 15)
    @ApiModelProperty(value = "送检数量")
    private BigDecimal songjianNum;
    /**物料供应商附件*/
    @Excel(name = "送检比例", width = 15)
    @ApiModelProperty(value = "送检比例")
    private BigDecimal songjianBl;
    /**物料供应商附件*/
    @Excel(name = "库存上限", width = 15)
    @ApiModelProperty(value = "库存上限")
    private BigDecimal maxStock;
    /**物料供应商附件*/
    @Excel(name = "库存下限", width = 15)
    @ApiModelProperty(value = "库存下限")
    private BigDecimal minStock;
    /**是否带板*/
    @Excel(name = "是否带板", width = 15)
    @ApiModelProperty(value = "是否带板")
    @Dict(dicCode = "is_select")
    private String isStack;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
}
