package com.base.modules.lwwms.document.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @Description: lw_document_item
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
@Data
@TableName("lw_document_item")
@ApiModel(value="lw_document_item对象", description="lw_document_item")
public class LwDocumentItem implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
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
	/**项目类别*/
	@Excel(name = "项目类别", width = 15)
    @ApiModelProperty(value = "项目类别")
    @Dict(dicCode = "MATNR_TYPE")
    private String pstyp;
	/**物料编码*/
	@Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private String matnr;
	/**短文本*/
	@Excel(name = "短文本", width = 15)
    @ApiModelProperty(value = "短文本")
    private String txet;
	/**数量*/
	@Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private String menge;
	/**科目分配类别*/
	@Excel(name = "科目分配类别", width = 15)
    @ApiModelProperty(value = "科目分配类别")
    private String knttp;
	/**需求量*/
	@Excel(name = "需求量", width = 15)
    @ApiModelProperty(value = "需求量")
    private String bdmng;
	/**基本单位*/
	@Excel(name = "基本单位", width = 15)
    @ApiModelProperty(value = "基本单位")
    private String lmein;
	/**订单单位*/
	@Excel(name = "订单单位", width = 15)
    @ApiModelProperty(value = "订单单位")
    private String meins;
	/**工厂*/
	@Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
	/**库存地点*/
	@Excel(name = "库存地点", width = 15)
    @ApiModelProperty(value = "库存地点")
    private String lgort;

    /**工厂factory2*/
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    @TableField(exist = false)
    private String factory2;
    /**库存地点lgort2*/
    @Excel(name = "库存地点", width = 15)
    @ApiModelProperty(value = "库存地点lgort2")
    @TableField(exist = false)
    private String lgort2;

    /**库存地点*/
    @Excel(name = "收货库存地点", width = 15)
    @ApiModelProperty(value = "收货库存地点")
    private String ekorg;
	/**交货日期*/
	@Excel(name = "交货日期", width = 15)
    @ApiModelProperty(value = "交货日期")
    private String eindt;
	/**物料组*/
	@Excel(name = "物料组", width = 15)
    @ApiModelProperty(value = "物料组")
    private String matkl;
	/**物料描述*/
	@Excel(name = "物料描述", width = 15)
    @ApiModelProperty(value = "物料描述")
    private String maktx;

	/**客户物料*/
	@Excel(name = "客户物料", width = 15)
    @ApiModelProperty(value = "客户物料")
    private String cuswlname;
	/**参考凭证*/
	@Excel(name = "参考凭证", width = 15)
    @ApiModelProperty(value = "参考凭证")
    private String vgbel;
	/**参考项目*/
	@Excel(name = "参考项目", width = 15)
    @ApiModelProperty(value = "参考项目")
    private String vgpos;
	/**成本中心*/
	@Excel(name = "成本中心", width = 15)
    @ApiModelProperty(value = "成本中心")
    private String kostl;
	/**批次*/
	@Excel(name = "批次", width = 15)
    @ApiModelProperty(value = "批次")
    private String charg;
	/**生产批次号*/
	@Excel(name = "生产批次号", width = 15)
    @ApiModelProperty(value = "生产批次号")
    private String procharg;
	/**审批标识*/
	@Excel(name = "审批标识", width = 15)
    @ApiModelProperty(value = "审批标识")
    private String frgke;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String statusitem;
	/**采购订单号*/
	@Excel(name = "采购订单号", width = 15)
    @ApiModelProperty(value = "采购订单号")
    private String ebeln;
	/**采购订单行项目*/
	@Excel(name = "采购订单行项目", width = 15)
    @ApiModelProperty(value = "采购订单行项目")
    private String ebelp;
	/**生产订单号*/
	@Excel(name = "生产订单号", width = 15)
    @ApiModelProperty(value = "生产订单号")
    private String procode;
	/**生产订单行项目*/
	@Excel(name = "生产订单行项目", width = 15)
    @ApiModelProperty(value = "生产订单行项目")
    private String proline;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String lifnr;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String lifnrname;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private String asscode;
	/**关联行项目*/
	@Excel(name = "关联行项目", width = 15)
    @ApiModelProperty(value = "关联行项目")
    private String assline;
    @Excel(name = "项目号", width = 15)
    @ApiModelProperty(value = "项目号")
    private String posnr;	//项目号
    @Excel(name = "销售订单类型", width = 15)
    @ApiModelProperty(value = "销售订单类型")
    private String auart;	//销售订单类型
    @Excel(name = "销售订单类型描述", width = 15)
    @ApiModelProperty(value = "销售订单类型描述")
    private String bezei;	//销售订单类型描述
    @Excel(name = "项目描述", width = 15)
    @ApiModelProperty(value = "项目描述")
    private String arktx;	//项目描述

	/**箱号*/
	@Excel(name = "箱号", width = 15)
    @ApiModelProperty(value = "箱号")
    private String boxno;
	/**二维码*/
	@Excel(name = "二维码", width = 15)
    @ApiModelProperty(value = "二维码")
    private String qrcode;

	// 1 物料需求 2 箱号
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String type;

	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;


	@Excel(name = "库位", width = 15)
    @ApiModelProperty(value = "库位")
    private String whltn;

	@Excel(name = "bin值", width = 15)
    @ApiModelProperty(value = "bin值")
    private String binv;

    @Excel(name = "订单单位转换基本单位分子", width = 15)
    @ApiModelProperty(value = "订单单位转换基本单位分子")
    private java.lang.String umrez;
    @Excel(name = "退货标识", width = 15)
    @ApiModelProperty(value = "退货标识")
    private java.lang.String retpo;
    @Excel(name = "删除标识", width = 15) //空正常，1删除
    @ApiModelProperty(value = "删除标识")
    private java.lang.String loekz;
    @Excel(name = "交货完成标识", width = 15)
    @ApiModelProperty(value = "交货完成标识")
    private java.lang.String elikz;
    @Excel(name = "已清数量", width = 15)
    @ApiModelProperty(value = "已清数量")
    private String yqmenge;
    @Excel(name = "行项目号", width = 15)
    @ApiModelProperty(value = "行项目号")
    private String line;
    @Excel(name = "未清数量", width = 15)
    @ApiModelProperty(value = "未清数量")
    private String wqmenge;
    @Excel(name = "订单类型", width = 15)
    @ApiModelProperty(value = "订单类型")
    private String ordertype;
    @Excel(name = "关联箱码", width = 15)
    @ApiModelProperty(value = "关联箱码")
    private java.lang.String assboxno;
    /**规格*/
    @Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private java.lang.String scft;
	/**备用1*/
	@Excel(name = "预留", width = 15)
    @ApiModelProperty(value = "预留")
    private String query01;
	/**备用2*/
	@Excel(name = "预留行项目", width = 15)
    @ApiModelProperty(value = "预留行项目")
    private String query02;
	/**备用3*/
	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private String query03;
	/**备用4*/
	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private String query04;
	/**备用5*/
	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private String query05;
	/**备用6*/
	@Excel(name = "备用6", width = 15)
    @ApiModelProperty(value = "备用6")
    private String query06;
	/**备用7*/
	@Excel(name = "备用7", width = 15)
    @ApiModelProperty(value = "备用7")
    private String query07;
	/**备用8*/
	@Excel(name = "备用8", width = 15)
    @ApiModelProperty(value = "备用8")
    private String query08;
	/**备用9*/
	@Excel(name = "备用9", width = 15)
    @ApiModelProperty(value = "备用9")
    private String query09;
	/**备用10*/
	@Excel(name = "备用10", width = 15)
    @ApiModelProperty(value = "备用10")
    private String query10;
	/**关联id*/
    @ApiModelProperty(value = "关联id")
    private String otid;
    /**关联id*/
    @ApiModelProperty(value = "客户编码")
    private String supplierMaterialNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "委外BOM")
    private List<LwDocumentBomItem> bomList;

    @TableField(exist = false)
    private String  baseunit;
}
