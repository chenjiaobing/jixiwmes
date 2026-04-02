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
 * @Description: oms_goods
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
@ApiModel(value="oms_goods对象", description="oms_goods")
@Data
@TableName("oms_goods")
public class OmsGoods implements Serializable {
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
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String omsGoodsName;
	/**物料编码*/
	@Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private String omsGoodsCode;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
    @ApiModelProperty(value = "物料分类")
    private String omsGoodsType;
	/**物料规格*/
	@Excel(name = "物料规格", width = 15)
    @ApiModelProperty(value = "物料规格")
    private String omsGoodsSize;
	/**物料颜色*/
	@Excel(name = "物料颜色", width = 15)
    @ApiModelProperty(value = "物料颜色")
    private String omsGoodsColour;
	/**物料品牌*/
	@Excel(name = "物料品牌", width = 15)
    @ApiModelProperty(value = "物料品牌")
    private String omsGoodsBrand;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String omsGoodsUnit;
	/**物料分类描述*/
	@Excel(name = "物料分类描述", width = 15)
    @ApiModelProperty(value = "物料分类描述")
    private String omsGoodsDetail;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String omsSupCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String omsSupName;
	/**客户编码*/
	@Excel(name = "客户编码", width = 15)
    @ApiModelProperty(value = "客户编码")
    private String omsCusCode;
	/**客户名称*/
	@Excel(name = "客户名称", width = 15)
    @ApiModelProperty(value = "客户名称")
    private String omsCusName;
	/**长*/
	@Excel(name = "长", width = 15)
    @ApiModelProperty(value = "长")
    private String omsLongs;
	/**宽*/
	@Excel(name = "宽", width = 15)
    @ApiModelProperty(value = "宽")
    private String omsWidths;
	/**高*/
	@Excel(name = "高", width = 15)
    @ApiModelProperty(value = "高")
    private String omsHeighs;
	/**净重*/
	@Excel(name = "净重", width = 15)
    @ApiModelProperty(value = "净重")
    private String omsSuttle;
	/**毛重*/
	@Excel(name = "毛重", width = 15)
    @ApiModelProperty(value = "毛重")
    private String omsRoughWeight;
    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
    /**有效期（天）*/
    @Excel(name = "有效期（天）", width = 15)
    @ApiModelProperty(value = "有效期（天）")
    private String actDay;
    /**是否免检*/
    @Excel(name = "免检类型", width = 15)
    @ApiModelProperty(value = "免检类型")
    @Dict(dicCode = "is_mianjian")
    private String mianjianType;
    /**堆码层数*/
    @Excel(name = "堆码层数", width = 15)
    @ApiModelProperty(value = "堆码层数")
    private String dmNum;
    /**堆码每层箱数*/
    @Excel(name = "堆码每层箱数", width = 15)
    @ApiModelProperty(value = "堆码每层箱数")
    private String dmBox;
    /**每箱数量*/
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private String eachdBox;
}
