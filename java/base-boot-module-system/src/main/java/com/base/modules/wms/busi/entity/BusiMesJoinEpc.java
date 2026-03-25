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
 * @Description: busi_mes_join_epc
 * @Author: base-boot
 * @Date:   2022-12-07
 * @Version: V1.0
 */
@Data
@TableName("busi_mes_join_epc")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_mes_join_epc对象", description="busi_mes_join_epc")
public class BusiMesJoinEpc implements Serializable {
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
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
//	@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**VSN*/
	@Excel(name = "VSN", width = 15)
    @ApiModelProperty(value = "VSN")
    private java.lang.String attr1;
	/**生产日期*/
	@Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String attr2;
	/**料车号*/
	@Excel(name = "料车号", width = 15)
    @ApiModelProperty(value = "料车号")
    private java.lang.String attr3;
	/**描述*/
	@Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    private java.lang.String attr4;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String attr5;
	/**租户字段*/
//	@Excel(name = "租户字段", width = 15)
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
    /**MES号*/
    @Excel(name = "MES号", width = 15)
    @ApiModelProperty(value = "MES号")
    private java.lang.String mesNo;
	/**RFID*/
	@Excel(name = "EPC", width = 15)
    @ApiModelProperty(value = "EPC")
    private java.lang.String epc;
	/**VIN*/
	@Excel(name = "VIN", width = 15)
    @ApiModelProperty(value = "VIN")
    private java.lang.String vin;
	/**seq*/
	@Excel(name = "seq", width = 15)
    @ApiModelProperty(value = "seq")
    private java.lang.Integer seq;
	/**打印次数*/
	@Excel(name = "打印次数", width = 15)
    @ApiModelProperty(value = "打印次数")
    private Integer printNum;
	/**进站顺序*/
	@Excel(name = "进站顺序", width = 15)
    @ApiModelProperty(value = "进站顺序")
    private Integer startSeq;
}
