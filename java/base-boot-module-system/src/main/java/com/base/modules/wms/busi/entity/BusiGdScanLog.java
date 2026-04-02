package com.base.modules.wms.busi.entity;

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

/**
 * @Description: mes过点信息扫描表
 * @Author: base-boot
 * @Date:   2022-08-16
 * @Version: V1.0
 */
@Data
@TableName("busi_gd_scan_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_gd_scan_log对象", description="mes过点信息扫描表")
public class BusiGdScanLog implements Serializable {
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
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**RFID*/
	@Excel(name = "RFID", width = 15)
    @ApiModelProperty(value = "RFID")
    private java.lang.String attr1;
	/**备用2*/
	@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	@Excel(name = "备用3", width = 15)
    @ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	@Excel(name = "备用4", width = 15)
    @ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	@Excel(name = "备用5", width = 15)
    @ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private java.lang.String tenantId;
	/**外部UUID*/
	@Excel(name = "外部UUID", width = 15)
    @ApiModelProperty(value = "外部UUID")
    private java.lang.String docnr;
	/**扫描点*/
	@Excel(name = "扫描点", width = 15)
    @ApiModelProperty(value = "扫描点")
    private java.lang.String dtype;
	/**订单号*/
	@Excel(name = "订单号", width = 15)
    @ApiModelProperty(value = "订单号")
    private java.lang.String aufnr;
	/**工厂*/
	@Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private java.lang.String factory;
	/**发出库位*/
	@Excel(name = "发出库位", width = 15)
    @ApiModelProperty(value = "发出库位")
    private java.lang.String lgofr;
	/**接收库位*/
	@Excel(name = "接收库位", width = 15)
    @ApiModelProperty(value = "接收库位")
    private java.lang.String lgoto;
	/**物料编码*/
	@Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private java.lang.String matnr;
	/**数量*/
	@Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private java.lang.String menge;
	/**记账日期*/
	@Excel(name = "记账日期", width = 15)
    @ApiModelProperty(value = "记账日期")
    private java.lang.String budat;
	/**序列号*/
	@Excel(name = "序列号", width = 15)
    @ApiModelProperty(value = "序列号")
    private java.lang.String sernr;
	/**发动机型号*/
	@Excel(name = "发动机型号", width = 15)
    @ApiModelProperty(value = "发动机型号")
    private java.lang.String zzfdjxh;
	/**发动机编号*/
	@Excel(name = "发动机编号", width = 15)
    @ApiModelProperty(value = "发动机编号")
    private java.lang.String zzfdjbh;
	/**批次号*/
	@Excel(name = "批次号", width = 15)
    @ApiModelProperty(value = "批次号")
    private java.lang.String zzpbatch;
	/**生产日期*/
	@Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String hgzrq;
	/**特殊需求*/
	@Excel(name = "特殊需求", width = 15)
    @ApiModelProperty(value = "特殊需求")
    private java.lang.String ztsxq;
	/**序号*/
	@Excel(name = "序号", width = 15)
    @ApiModelProperty(value = "序号")
    private java.lang.Integer seq;
	/**标记*/
	@Excel(name = "标记", width = 15)
    @ApiModelProperty(value = "标记")
    private java.lang.String flag;
    /**扫描日期*/
    @Excel(name = "扫描日期", width = 15)
    @ApiModelProperty(value = "扫描日期")
    private java.lang.String cdate;
    /**扫描时间*/
    @Excel(name = "扫描时间", width = 15)
    @ApiModelProperty(value = "扫描时间")
    private java.lang.String ctime;
    /**是否已读*/
    @Excel(name = "是否已读", width = 15)
    @ApiModelProperty(value = "是否已读")
    private java.lang.String isRead;
}
