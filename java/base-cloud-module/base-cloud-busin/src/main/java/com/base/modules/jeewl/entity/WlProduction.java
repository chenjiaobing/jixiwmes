package com.base.modules.jeewl.entity;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 产品表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Data
@TableName("wl_production")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="wl_production对象", description="产品表")
public class WlProduction implements Serializable {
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
	/**引擎编号*/
	@Excel(name = "引擎编号", width = 15)
    @ApiModelProperty(value = "引擎编号")
    private String engineCode;
	/**引擎名称*/
	@Excel(name = "引擎名称", width = 15)
    @ApiModelProperty(value = "引擎名称")
    private String engineName;
	/**排序*/
	@Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private String sort;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**规格*/
	@Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private String zundart;
	/**包装大小*/
	@Excel(name = "包装大小", width = 15)
    @ApiModelProperty(value = "包装大小")
    private String baugrobe;
	/**包装长度*/
	@Excel(name = "包装长度", width = 15)
    @ApiModelProperty(value = "包装长度")
    private String paketlange;
	/**极数*/
	@Excel(name = "极数", width = 15)
    @ApiModelProperty(value = "极数")
    private String polzahl;
	/**ie类*/
	@Excel(name = "ie类", width = 15)
    @ApiModelProperty(value = "ie类")
    private String ieKlasse;
	/**发动机基本型*/
	@Excel(name = "发动机基本型", width = 15)
    @ApiModelProperty(value = "发动机基本型")
    private String motorgrundtyp;
	/**证书*/
	@Excel(name = "证书", width = 15)
    @ApiModelProperty(value = "证书")
    private String zertificate;
	/**特别系列*/
	@Excel(name = "特别系列", width = 15)
    @ApiModelProperty(value = "特别系列")
    private String sondereihe;
	/**设计*/
	@Excel(name = "设计", width = 15)
    @ApiModelProperty(value = "设计")
    private String bauform;
	/**法兰*/
	@Excel(name = "法兰", width = 15)
    @ApiModelProperty(value = "法兰")
    private String flange;
	/**电压*/
	@Excel(name = "电压", width = 15)
    @ApiModelProperty(value = "电压")
    private String spannung;
	/**电路*/
	@Excel(name = "电路", width = 15)
    @ApiModelProperty(value = "电路")
    private String schaltung;
	/**频率*/
	@Excel(name = "频率", width = 15)
    @ApiModelProperty(value = "频率")
    private String frequenzUmrichter;
	/**特殊型号*/
	@Excel(name = "特殊型号", width = 15)
    @ApiModelProperty(value = "特殊型号")
    private String sonderausfuhrung;
	/**发动机名称*/
	@Excel(name = "发动机名称", width = 15)
    @ApiModelProperty(value = "发动机名称")
    private String motorbezeichnung;
	/**设计表单数字查询    未使用*/
	@Excel(name = "设计表单数字查询", width = 15)
    @ApiModelProperty(value = "设计表单数字查询")
    private String digicatInquiryId;
    /**图片*/
    @Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    private String productionPicture;
}
