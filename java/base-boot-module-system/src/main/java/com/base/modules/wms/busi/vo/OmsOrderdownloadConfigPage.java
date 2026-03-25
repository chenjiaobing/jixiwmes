package com.base.modules.wms.busi.vo;

import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @Description: oms_orderdownload_config
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
@Data
@ApiModel(value="oms_orderdownload_configPage对象", description="oms_orderdownload_config")
public class OmsOrderdownloadConfigPage {

	/**id*/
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
	/**创建人*/
	@ApiModelProperty(value = "创建人")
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

	@ExcelCollection(name="oms_orderdownload_config_detail")
	@ApiModelProperty(value = "oms_orderdownload_config_detail")
	private List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList;

	/**第三方供应商（数据隔离）*/
	@Excel(name = "第三方供应商（数据隔离）", width = 15)
	@ApiModelProperty(value = "第三方供应商（数据隔离）")
	private String omsSuplyCode;

	/**主表表名*/
	@Excel(name = "主表表名", width = 15)
	@ApiModelProperty(value = "主表表名")
	private String primarySurface;

	/**子表表名*/
	@Excel(name = "子表表名", width = 15)
	@ApiModelProperty(value = "子表表名")
	private String sonSurface;

}
