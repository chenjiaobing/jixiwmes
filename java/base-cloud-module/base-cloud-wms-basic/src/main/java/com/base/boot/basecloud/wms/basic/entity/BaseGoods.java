package com.base.boot.basecloud.wms.basic.entity;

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

/**
 * @Description: 物料资料(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_goods对象", description="物料资料(主)")
@Data
@TableName("base_goods")
public class BaseGoods implements Serializable {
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
	/**垛型代码*/
    @Excel(name = "垛型代码", width = 15)
   	@ApiModelProperty(value = "垛型代码")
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
	/**所属线路*/
    @Excel(name = "所属线路", width = 15)
   	@ApiModelProperty(value = "所属线路")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料件号外部*/
	@Excel(name = "物料件号外部", width = 15)
    @ApiModelProperty(value = "物料件号外部")
    private java.lang.String materialCodeOut;
	/**物料层次*/
	@Excel(name = "物料层次", width = 15)
    @ApiModelProperty(value = "物料层次")
    private java.lang.String goodsFold;
	/**基本单位*/
	@Excel(name = "基本单位", width = 15)
    @ApiModelProperty(value = "基本单位")
    private java.lang.String basicUnit;
	/**有效期（天）*/
	@Excel(name = "有效期（天）", width = 15)
    @ApiModelProperty(value = "有效期（天）")
    private java.lang.String actDay;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
    @ApiModelProperty(value = "物料分类")
    private java.lang.String MaterialType;
	/**物料属性*/
	@Excel(name = "物料属性", width = 15)
    @ApiModelProperty(value = "物料属性")
    private java.lang.String goodsProperty;
	/**物料组*/

    @Excel(name = "物料组", width = 15, dicCode = "goods_group")
    @Dict(dicCode = "goods_group")
    @ApiModelProperty(value = "物料组")
    private java.lang.String goodsGroup;
	/**适用车型*/
    @Excel(name = "适用车型", width = 15, dicCode = "car_type")
    @Dict(dicCode = "car_type")
    @ApiModelProperty(value = "适用车型")
    private java.lang.String goodsGroupOut;
	/**是否启用效期管理*/
	@Excel(name = "是否启用效期管理", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用效期管理")
    private java.lang.Integer isActDay;
	/**是否启用批次*/
	@Excel(name = "是否启用批次", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用批次")
    private java.lang.Integer isBatch;
	/**是否启用原厂批次*/
	@Excel(name = "是否启用原厂批次", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用原厂批次")
    private java.lang.Integer isSourceBatch;
	/**库存上限*/
	@Excel(name = "库存上限", width = 15)
    @ApiModelProperty(value = "库存上限")
    private java.lang.String maxStock;
	/**库存下限*/
	@Excel(name = "库存下限", width = 15)
    @ApiModelProperty(value = "库存下限")
    private java.lang.String minStock;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
    @Excel(name = "长", width = 15)
    @ApiModelProperty(value = "长")
    private java.math.BigDecimal longs;
    /**宽*/
    @Excel(name = "宽", width = 15)
    @ApiModelProperty(value = "宽")
    private java.math.BigDecimal widths;
    /**高*/
    @Excel(name = "高", width = 15)
    @ApiModelProperty(value = "高")
    private java.math.BigDecimal heighs;
    /**净重*/
    @Excel(name = "净重", width = 15)
    @ApiModelProperty(value = "净重")
    private java.lang.String nw;
    /**毛重*/
    @Excel(name = "毛重", width = 15)
    @ApiModelProperty(value = "毛重")
    private java.lang.String gw;
    /**最大顶部负荷*/
    @Excel(name = "最大顶部负荷", width = 15)
    @ApiModelProperty(value = "最大顶部负荷")
    private java.lang.String maxLoad;
    /**条码*/
//    @Excel(name = "条码", width = 15)
    @ApiModelProperty(value = "条码")
    private java.lang.String barCode;
    /**是否启用序列号管理*/
    @Excel(name = "是否启用序列号管理", width = 15, dicCode = "is_select")
    @ApiModelProperty(value = "是否启用序列号管理")
    @Dict(dicCode = "is_select")
    private java.lang.String isActSeq;
    /**物料分类描述*/
    @Excel(name = "物料分类描述", width = 15)
    @ApiModelProperty(value = "物料分类描述")
    private String MaterialTypeDesc;
    /**是否需要复核数量*/
    @Excel(name = "是否需要复核数量", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否需要复核数量")
    private Integer isConfirm;
    /**是否需要稽核*/
    @Excel(name = "是否需要稽核", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否需要稽核")
    private Integer isRecheck;
    /**近效期（天）*/
    @Excel(name = "近效期（天）", width = 15)
    @ApiModelProperty(value = "近效期（天）")
    private Integer nearDay;
    /**互斥关系*/
    @Excel(name = "互斥关系", width = 15)
    @ApiModelProperty(value = "互斥关系")
    private String hcType;
    /**是否动碰盘*/
    @Excel(name = "是否动碰盘", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否动碰盘")
    private Integer isDpp;
    /**呆滞期（天）*/
    @Excel(name = "呆滞期（天）", width = 15)
    @ApiModelProperty(value = "呆滞期（天）")
    private Integer retenDay;

    /**客户长*/
    @Excel(name = "客户长", width = 15)
    @ApiModelProperty(value = "客户长")
    private java.math.BigDecimal khlongs;

    /**长*/
    @Excel(name = "客户高", width = 15)
    @ApiModelProperty(value = "客户高")
    private java.math.BigDecimal khheighs;

    /**长*/
    @Excel(name = "客户宽", width = 15)
    @ApiModelProperty(value = "客户宽")
    private java.math.BigDecimal khwidths;


    /**净重*/
    @Excel(name = "客户净重", width = 15)
    @ApiModelProperty(value = "客户净重")
    private java.lang.String khnw ;



    /**毛重*/
    @Excel(name = "客户毛重", width = 15)
    @ApiModelProperty(value = "客户毛重")
    private java.lang.String khgw;

    /**体积*/
    @Excel(name = "体积", width = 15)
    @ApiModelProperty(value = "体积")
    private java.lang.String volume;


    /**物料英文名*/
    @Excel(name = "英文货品名称", width = 15)
    @ApiModelProperty(value = "英文货品名称")
    private java.lang.String materialNameEn;
    /**料车位置*/
    @Excel(name = "料车位置", width = 15)
    @ApiModelProperty(value = "料车位置")
    private java.lang.String lcBinNo;

    /**附件*/
    @Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    private java.lang.String goodsSupplyFileId;

    //物料描述
    private String maktx;
    //行业领域
    private String mbrsh;
    //物料组
    private String matkl;
    //旧物料号
    private String bismt;
    //重量单位
    private String gewei;
    //大小/量纲
    @Excel(name = "规格", width = 15)
    private String groes;
    //工业标准描述 (例如 ANSI 或 ISO)
    private String normt;
//    //最小包装数
//    private String bstrf;
//    //保质期
//    private String mhdhb;

    /**视频地址*/
    @Excel(name = "视频地址", width = 15)
    @TableField(exist = false)
    private java.lang.String videoUrl;


    /**图片地址*/
    @Excel(name = "图片地址", width = 15)
    @TableField(exist = false)
    private java.lang.String imgUrl;



    /**理货数量*/
    @Excel(name = "理货数量", width = 15)
    @TableField(exist = false)
    private java.lang.String quantity;



    /**不良品数量*/
    @Excel(name = "不良品数量", width = 15)
    @TableField(exist = false)
    private java.lang.String quantityDefective;


    /**良品数量*/
    @Excel(name = "良品数量", width = 15)
    @TableField(exist = false)
    private java.lang.String quantityGood;


    /**生产日期*/
    @Excel(name = "生产日期", width = 15)
    @TableField(exist = false)
    private java.lang.String productionTime;


    /**生产批次*/
    @Excel(name = "生产批次", width = 15)
    @TableField(exist = false)
    private java.lang.String batchNo;


    // TODO CQWZ字段-start
    /**件码*/
    @Excel(name = "件码", width = 15)
    @ApiModelProperty(value = "件码")
    private java.lang.String jBar;

    /**盒支比率*/
    @Excel(name = "盒支比率", width = 15)
    @ApiModelProperty(value = "盒支比率")
    private java.lang.String hSize;

    /**条支比率*/
    @Excel(name = "条支比率", width = 15)
    @ApiModelProperty(value = "条支比率")
    private java.lang.String tSize;

    /**件支比率*/
    @Excel(name = "件支比率", width = 15)
    @ApiModelProperty(value = "件支比率")
    private java.lang.String jSize;

    /**万支支比率*/
    @Excel(name = "万支支比率", width = 15)
    @ApiModelProperty(value = "万支支比率")
    private java.lang.String wSize;

    /**箱支比率*/
    @Excel(name = "箱支比率", width = 15)
    @ApiModelProperty(value = "箱支比率")
    private java.lang.String xSize;

    /**ABC分类 A:A类,B:B类,C:C类*/
    @Excel(name = "ABC分类", width = 15)
    @ApiModelProperty(value = "ABC分类")
    private java.lang.String abc;

    /**是否异型分拣 1:是,0:否*/
    @Excel(name = "是否异型分拣", width = 15)
    @ApiModelProperty(value = "是否异型分拣")
    private java.lang.String isAbnormal;

    /**批发价格*/
    @Excel(name = "批发价格", width = 15)
    @ApiModelProperty(value = "批发价格")
    private java.lang.String priceTrade;

    /**建议零售价*/
    @Excel(name = "建议零售价", width = 15)
    @ApiModelProperty(value = "建议零售价")
    private java.lang.String priceRetail;

    /**物料简称*/
    @Excel(name = "物料简称", width = 15)
    @ApiModelProperty(value = "物料简称")
    private java.lang.String shortName;

    /**品牌系列编码*/
    @Excel(name = "品牌系列编码", width = 15)
    @ApiModelProperty(value = "品牌系列编码")
    private java.lang.String brandId;

    /**品牌系列名称*/
    @Excel(name = "品牌系列名称", width = 15)
    @ApiModelProperty(value = "品牌系列名称")
    private java.lang.String brandName;

    /**是否短支 1:是,0:否*/
    @Excel(name = "是否短支", width = 15)
    @ApiModelProperty(value = "是否短支")
    private java.lang.String isShort;

    /**是否中支 1:是,0:否*/
    @Excel(name = "是否中支", width = 15)
    @ApiModelProperty(value = "是否中支")
    private java.lang.String isMiddle;

    /**垛型数量*/
    @Excel(name = "垛型数量", width = 15)
    @ApiModelProperty(value = "垛型数量")
    private java.lang.String trayProp;

    /**体积*/
    @Excel(name = "体积", width = 15)
    @ApiModelProperty(value = "体积")
    private  String  Volum;

    /**件烟列数*/
    @Excel(name = "件烟列数", width = 15)
    @ApiModelProperty(value = "件烟列数")
    private java.lang.String columns;

    /**列条数*/
    @Excel(name = "列条数", width = 15)
    @ApiModelProperty(value = "列条数")
    private java.lang.String numofcolumns;

    /**自然件条数*/
    @Excel(name = "自然件条数", width = 15)
    @ApiModelProperty(value = "自然件条数")
    private java.lang.String mtrrateqty;

    /**小车压烟速度*/
    @Excel(name = "小车压烟速度", width = 15)
    @ApiModelProperty(value = "小车压烟速度")
    private java.lang.String pressspeed;

    /**小车行走速度*/
    @Excel(name = "小车行走速度", width = 15)
    @ApiModelProperty(value = "小车行走速度")
    private java.lang.String runspeed;

    /**小车推烟速度*/
    @Excel(name = "小车推烟速度", width = 15)
    @ApiModelProperty(value = "小车推烟速度")
    private java.lang.String pushspeed;



    /**物料规格 10:标准,20:标细,30:特殊异型*/
    @Excel(name = "物料规格 10:标准,20:标细,30:特殊异型", width = 15)
    @ApiModelProperty(value = "物料规格 10:标准,20:标细,30:特殊异型")
    private java.lang.String itemType;
    // TODO CQWZ字段-end
}
