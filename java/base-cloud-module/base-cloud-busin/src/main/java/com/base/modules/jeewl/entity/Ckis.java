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
 * @Description: ckis
 * @Author: base-boot
 * @Date:   2022-03-29
 * @Version: V1.0
 */
@Data
@TableName("ckis")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ckis对象", description="ckis")
public class Ckis implements Serializable {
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
   //	 @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**没有数量结构的成本估算的成本估算编号*/
	@Excel(name = "没有数量结构的成本估算的成本估算编号", width = 15)
    @ApiModelProperty(value = "没有数量结构的成本估算的成本估算编号")
    private String kalnr;
	/**成本要素*/
	@Excel(name = "成本要素", width = 15)
    @ApiModelProperty(value = "成本要素")
    private String kstar;
	/**公司代码*/
	@Excel(name = "公司代码", width = 15)
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
	/**工厂*/
	@Excel(name = "工厂", width = 15)
    @ApiModelProperty(value = "工厂")
    private String factory;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String matnr;
	/**以控制范围货币计算的价格*/
	@Excel(name = "以控制范围货币计算的价格", width = 15)
    @ApiModelProperty(value = "以控制范围货币计算的价格")
    private String gpreis;
	/**交易货币*/
	@Excel(name = "交易货币", width = 15)
    @ApiModelProperty(value = "交易货币")
    private String fwaer;
	/**数量*/
	@Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private String menge;
	/**基本计量单位*/
	@Excel(name = "基本计量单位", width = 15)
    @ApiModelProperty(value = "基本计量单位")
    private String meeht;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query01;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query02;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query03;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query04;
	/**备用字段*/
	//	@Excel(name = "备用字段", width = 15)
   //	@ApiModelProperty(value = "备用字段")
    private String query05;
}
