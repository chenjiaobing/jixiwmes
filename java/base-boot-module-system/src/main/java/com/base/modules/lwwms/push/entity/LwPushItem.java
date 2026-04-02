package com.base.modules.lwwms.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 数据推送表
 * @Author: base-boot
 * @Date:   2023-05-24
 * @Version: V1.0
 */
@Data
@TableName("lw_push_item")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="lw_push_item对象", description="数据推送表")
public class LwPushItem implements Serializable {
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
	/**识别码*/
	@Excel(name = "识别码", width = 15)
    @ApiModelProperty(value = "识别码")
    private String smCode;
	/**功能码*/
	@Excel(name = "功能码", width = 15)
    @ApiModelProperty(value = "功能码")
    private String gmCode;
	/**过账日期*/
	@Excel(name = "过账日期", width = 15)
    @ApiModelProperty(value = "过账日期")
    private String budat;
	/**凭证日期*/
	@Excel(name = "凭证日期", width = 15)
    @ApiModelProperty(value = "凭证日期")
    private String bldat;
	/**项目号*/
	@Excel(name = "项目号", width = 15)
    @ApiModelProperty(value = "项目号")
    private String zeile;
	/**移动类型*/
	@Excel(name = "移动类型", width = 15)
    @ApiModelProperty(value = "移动类型")
    private String bwart;
	/**移动标识*/
	@Excel(name = "移动标识", width = 15)
    @ApiModelProperty(value = "移动标识")
    private String kzbew;
	/**物料编号*/
	@Excel(name = "物料编号", width = 15)
    @ApiModelProperty(value = "物料编号")
    private String matnr;
	/**工厂*/
	@Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
	/**存储地点*/
	@Excel(name = "存储地点", width = 15)
    @ApiModelProperty(value = "存储地点")
    private String lgort;
	/**基本数量*/
	@Excel(name = "基本数量", width = 15)
    @ApiModelProperty(value = "基本数量")
    private String menge;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String meins;
	/**特殊库存标识*/
	@Excel(name = "特殊库存标识", width = 15)
    @ApiModelProperty(value = "特殊库存标识")
    private String sobkz;
	/**采购订单号*/
	@Excel(name = "采购订单号", width = 15)
    @ApiModelProperty(value = "采购订单号")
    private String ebeln;
	/**采购订单行号*/
	@Excel(name = "采购订单行号", width = 15)
    @ApiModelProperty(value = "采购订单行号")
    private String ebelp;

	/**订单编号*/
	@Excel(name = "订单编号", width = 15)
    @ApiModelProperty(value = "订单编号")
    private String aufnr;
	/**预留*/
	@Excel(name = "预留", width = 15)
    @ApiModelProperty(value = "预留")
    private String rsnum;
	/**预留行*/
	@Excel(name = "预留行", width = 15)
    @ApiModelProperty(value = "预留行")
    private String rspos;
	/**SRM单号*/
	@Excel(name = "SRM单号", width = 15)
    @ApiModelProperty(value = "SRM单号")
    private String srmdh;
	/**成本中心*/
	@Excel(name = "成本中心", width = 15)
    @ApiModelProperty(value = "成本中心")
    private String kostl;
	/**收货/发货库存地点*/
	@Excel(name = "收货/发货库存地点", width = 15)
    @ApiModelProperty(value = "收货/发货库存地点")
    private String umlgo;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String pushstatus;
	/**回传信息*/
	@Excel(name = "回传信息", width = 15)
    @ApiModelProperty(value = "回传信息")
    private String backmes;
	/**回传状态*/
	@Excel(name = "回传状态", width = 15)
    @ApiModelProperty(value = "回传状态")
    private String backstatus;
	/**回传物料凭证*/
	@Excel(name = "回传物料凭证", width = 15)
    @ApiModelProperty(value = "回传物料凭证")
    private String backwlpz;
	/**回传年份*/
	@Excel(name = "回传年份", width = 15)
    @ApiModelProperty(value = "回传年份")
    private String backyear;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String type;
	/**系统*/
	@Excel(name = "系统", width = 15)
    @ApiModelProperty(value = "系统")
    private String system;
	/**关联id*/
	@Excel(name = "关联id", width = 15)
    @ApiModelProperty(value = "关联id")
    private String otid;
	/**备用1*/
	@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private String query01;
	/**备用2*/
	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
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
}
