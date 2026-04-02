package com.base.modules.lwwms.document.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 物料资料(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="base_goods对象", description="物料资料(主)")
@Data
public class BaseGoods implements Serializable {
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
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	//	@TableLogic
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
	/**所属线路*/
    @Excel(name = "所属线路", width = 15)
   	@ApiModelProperty(value = "所属线路")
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
	/**物料件号外部*/
	@Excel(name = "物料件号外部", width = 15)
    @ApiModelProperty(value = "物料件号外部")
    private String materialCodeOut;
	/**物料层次*/
	@Excel(name = "物料层次", width = 15)
    @ApiModelProperty(value = "物料层次")
    private String goodsFold;
	/**基本单位*/
	@Excel(name = "基本单位", width = 15)
    @ApiModelProperty(value = "基本单位")
    private String basicUnit;
	/**有效期（天）*/
	@Excel(name = "有效期（天）", width = 15)
    @ApiModelProperty(value = "有效期（天）")
    private String actDay;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
    @ApiModelProperty(value = "物料分类")
    private String goodsType;
	/**物料属性*/
	@Excel(name = "物料属性", width = 15)
    @ApiModelProperty(value = "物料属性")
    private String goodsProperty;
	/**物料组*/

    @Excel(name = "物料组", width = 15, dicCode = "goods_group")
    @Dict(dicCode = "goods_group")
    @ApiModelProperty(value = "物料组")
    private String goodsGroup;
	/**适用车型*/
    @Excel(name = "适用车型", width = 15, dicCode = "car_type")
    @Dict(dicCode = "car_type")
    @ApiModelProperty(value = "适用车型")
    private String goodsGroupOut;
	/**是否启用效期管理*/
	@Excel(name = "是否启用效期管理", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用效期管理")
    private Integer isActDay;
	/**是否启用批次*/
	@Excel(name = "是否启用批次", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用批次")
    private Integer isBatch;
	/**是否启用原厂批次*/
	@Excel(name = "是否启用原厂批次", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用原厂批次")
    private Integer isSourceBatch;
	/**库存上限*/
	@Excel(name = "库存上限", width = 15)
    @ApiModelProperty(value = "库存上限")
    private String maxStock;
	/**库存下限*/
	@Excel(name = "库存下限", width = 15)
    @ApiModelProperty(value = "库存下限")
    private String minStock;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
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
    private String nw;
    /**毛重*/
    @Excel(name = "毛重", width = 15)
    @ApiModelProperty(value = "毛重")
    private String gw;
    /**最大顶部负荷*/
    @Excel(name = "最大顶部负荷", width = 15)
    @ApiModelProperty(value = "最大顶部负荷")
    private String maxLoad;
    /**条码*/
//    @Excel(name = "条码", width = 15)
    @ApiModelProperty(value = "条码")
    private String barCode;
    /**是否启用序列号管理*/
    @Excel(name = "是否启用序列号管理", width = 15, dicCode = "is_select")
    @ApiModelProperty(value = "是否启用序列号管理")
    @Dict(dicCode = "is_select")
    private String isActSeq;
    /**物料分类描述*/
    @Excel(name = "物料分类描述", width = 15)
    @ApiModelProperty(value = "物料分类描述")
    private String goodsTypeDesc;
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
    private String khnw ;



    /**毛重*/
    @Excel(name = "客户毛重", width = 15)
    @ApiModelProperty(value = "客户毛重")
    private String khgw;



    /**物料英文名*/
    @Excel(name = "英文货品名称", width = 15)
    @ApiModelProperty(value = "英文货品名称")
    private String materialNameEn;
    /**料车位置*/
    @Excel(name = "料车位置", width = 15)
    @ApiModelProperty(value = "料车位置")
    private String lcBinNo;

    /**附件*/
    @Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    private String goodsSupplyFileId;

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
    private String videoUrl;


    /**图片地址*/
    @Excel(name = "图片地址", width = 15)
    @TableField(exist = false)
    private String imgUrl;



    /**理货数量*/
    @Excel(name = "理货数量", width = 15)
    @TableField(exist = false)
    private String quantity;



    /**不良品数量*/
    @Excel(name = "不良品数量", width = 15)
    @TableField(exist = false)
    private String quantityDefective;



    /**体积*/
    @Excel(name = "体积", width = 15)
    @ApiModelProperty(value = "体积")
    private  String  Volume;


    /**良品数量*/
    @Excel(name = "良品数量", width = 15)
    @TableField(exist = false)
    private String quantityGood;


    /**生产日期*/
    @Excel(name = "生产日期", width = 15)
    @TableField(exist = false)
    private String productionTime;

    /**体积单位*/
    @Excel(name = "体积单位", width = 15)
    @ApiModelProperty(value = "体积单位")
    private String Voleh;


    /**生产批次*/
    @Excel(name = "生产批次", width = 15)
    @TableField(exist = false)
    private String batchNo;

    /**入库库位*/
    @Excel(name = "入库库位", width = 15)
    @ApiModelProperty(value = "入库库位")
    private String Elpro;


    /**唯一UUid*/
    @Excel(name = "唯一UUid", width = 15)
    @ApiModelProperty(value = "唯一UUid")
    private String MsgId;


    /**每箱数量*/
    @Excel(name = "每箱数量", width = 15)
    @ApiModelProperty(value = "每箱数量")
    private BigDecimal BoxQty;

}
