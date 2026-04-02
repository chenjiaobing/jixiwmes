package com.base.modules.lwwms.document.entity;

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
import java.util.Date;
import java.util.List;

/**
 * @Description: 单据表
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
@Data
@TableName("lw_document")
@ApiModel(value="lw_document对象", description="单据表")
public class LwDocument implements Serializable {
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
	/**单号*/
    @Excel(name = "单号", width = 15)
    @ApiModelProperty(value = "单号")
    private String ordercode;
	/**行项目*/
    @Excel(name = "行项目", width = 15)
    @ApiModelProperty(value = "行项目")
    private String line;
	/**工厂*/
    @Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
	/**库存地点*/
    @Excel(name = "库存地点", width = 15)
    @ApiModelProperty(value = "库存地点")
    private String lgort;
	/**交货日期*/
    @Excel(name = "交货日期", width = 15)
    @ApiModelProperty(value = "交货日期")
    private String deliverydate;
	/**工厂日历*/
    @Excel(name = "工厂日历", width = 15)
    @ApiModelProperty(value = "工厂日历")
    private String shopcal;
	/**收货方*/
    @Excel(name = "收货方", width = 15)
    @ApiModelProperty(value = "收货方")
    private String ship;
	/**售达方*/
    @Excel(name = "售达方", width = 15)
    @ApiModelProperty(value = "售达方")
    private String sold;
	/**统计货币*/
    @Excel(name = "统计货币", width = 15)
    @ApiModelProperty(value = "统计货币")
    private String stwae;
	/**更改日期*/
    @Excel(name = "更改日期", width = 15)
    @ApiModelProperty(value = "更改日期")
    private String aedat;
	/**质权人*/
    @Excel(name = "更改人", width = 15)
    @ApiModelProperty(value = "更改人")
    private String aenam;
	/**装货点*/
    @Excel(name = "装货点", width = 15)
    @ApiModelProperty(value = "装货点")
    private String lstel;
	/**运输组*/
    @Excel(name = "运输组", width = 15)
    @ApiModelProperty(value = "运输组")
    private String tragr;
	/**信用状态*/
    @Excel(name = "信用状态", width = 15)
    @ApiModelProperty(value = "信用状态")
    private String cmgst;
	/**总览状态*/
    @Excel(name = "总览状态", width = 15)
    @ApiModelProperty(value = "总览状态")
    private String lfstk;
	/**交货类型*/
    @Excel(name = "交货类型", width = 15)
    @ApiModelProperty(value = "交货类型")
    private String lfart;
	/**采购订单号*/
    @Excel(name = "采购订单号", width = 15)
    @ApiModelProperty(value = "采购订单号")
    private String ebeln;
	/**采购订单行项目*/
    @Excel(name = "采购订单行项目", width = 15)
    @ApiModelProperty(value = "采购订单行项目")
    private String ebelp;
	/**凭证类型*/
    @Excel(name = "凭证类型", width = 15)
    @ApiModelProperty(value = "凭证类型")
    private String bsart;
	/**公司代码*/
    @Excel(name = "公司代码", width = 15)
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
	/**采购组织*/
    @Excel(name = "采购组织", width = 15)
    @ApiModelProperty(value = "采购组织")
    private String ekorg;
	/**采购组*/
    @Excel(name = "采购组", width = 15)
    @ApiModelProperty(value = "采购组")
    private String ekgrp;
	/**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String lifnr;
	/**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String lifnrname;
	/**项目类别*/
    @Excel(name = "项目类别", width = 15)
    @ApiModelProperty(value = "项目类别")
    private String pstyp;
	/**删除标识*/
    @Excel(name = "删除标识", width = 15)
    @ApiModelProperty(value = "删除标识")
    private String loekz;
	/**生产订单号*/
    @Excel(name = "生产订单号", width = 15)
    @ApiModelProperty(value = "生产订单号")
    private String procode;
	/**生产订单行项目*/
    @Excel(name = "生产订单行项目", width = 15)
    @ApiModelProperty(value = "生产订单行项目")
    private String proline;
	/**关联单号*/
    @Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private String asscode;
	/**关联行项目*/
    @Excel(name = "关联行项目", width = 15)
    @ApiModelProperty(value = "关联行项目")
    private String assline;
	/**原因信息*/
    @Excel(name = "原因信息", width = 15)
    @ApiModelProperty(value = "原因信息")
    private String reason;
	/**订单状态*/
    @Excel(name = "订单状态", width = 15)
    @ApiModelProperty(value = "订单状态")
    private String statusorder;
	/**类型*/
    @Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String type;
    /**类型*/
    @Excel(name = "凭证日期", width = 15)
    @ApiModelProperty(value = "凭证日期")
    private String bedat;
    @Excel(name = "供应商电话", width = 15)
    @ApiModelProperty(value = "供应商电话")
    private String telf;
    @Excel(name = "计划到货时间", width = 15)
    @ApiModelProperty(value = "计划到货时间")
    private String plandat;
    @Excel(name = "成本中心", width = 15)
    @ApiModelProperty(value = "成本中心")
    private String kostl;
    @Excel(name = "计划到货日期", width = 15)
    @ApiModelProperty(value = "计划到货日期")
    private String wadat;	//计划到货日期
    @Excel(name = "计划到货时间", width = 15)
    @ApiModelProperty(value = "计划到货时间")
    private String wauhr;	//计划到货时间
    @Excel(name = "实际到货日期", width = 15)
    @ApiModelProperty(value = "实际到货日期")
    private String redat;	//实际到货日期
    @Excel(name = "实际到货时间", width = 15)
    @ApiModelProperty(value = "实际到货时间")
    private String reuhr;	//实际到货时间
    @Excel(name = "装运点", width = 15)
    @ApiModelProperty(value = "装运点")
    private String vstel;	//装运点

	/**备用1*/
    @Excel(name = "优先级", width = 15)
    @ApiModelProperty(value = "优先级")
    private String query01;
	/**备用2*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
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

    @TableField(exist = false)
    @ApiModelProperty(value = "行项目")
    private List<LwDocumentItem> list;

    @TableField(exist = false)
    @ApiModelProperty(value = "冻结信息")
    private List<GoodsStockList> busiOmInfoList;
}
