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
 * @Description: oms_orderdownload_config
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
@ApiModel(value="oms_orderdownload_config对象", description="oms_orderdownload_config")
@Data
@TableName("oms_orderdownload_config")
public class OmsOrderdownloadConfig implements Serializable {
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
	/**平台账号*/
	@Excel(name = "平台账号", width = 15)
    @ApiModelProperty(value = "平台账号")
    private String omsOrderplatformCode;
	/**平台类型*/
	@Excel(name = "平台类型", width = 15)
    @ApiModelProperty(value = "平台类型")
    private String omsOrderplatformType;
	/**转换方法*/
	@Excel(name = "转换方法", width = 15)
    @ApiModelProperty(value = "转换方法")
    private String omsConvertWay;
	/**订单主键字段*/
	@Excel(name = "订单主键字段", width = 15)
    @ApiModelProperty(value = "订单主键字段")
    private String omsOrderId;
	/**主键重复是否覆盖*/
	@Excel(name = "主键重复是否覆盖", width = 15)
    @ApiModelProperty(value = "主键重复是否覆盖")
    private String omsKeyOverwrites;
    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;
}
