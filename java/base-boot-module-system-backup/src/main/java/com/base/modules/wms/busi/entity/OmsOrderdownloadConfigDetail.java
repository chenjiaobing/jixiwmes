package com.base.modules.wms.busi.entity;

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
 * @Description: oms_orderdownload_config_detail
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
@ApiModel(value="oms_orderdownload_config_detail对象", description="oms_orderdownload_config_detail")
@Data
// TODO 之前表名叫 oms_orderdownload_config_detail 因为oracle表名长度有限制 改为了orderdownload_config_detail 有哪些使用了这个表的需要对应到数据库修改表名
@TableName("orderdownload_config_detail")
public class OmsOrderdownloadConfigDetail implements Serializable {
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
	/**主表id*/
    @ApiModelProperty(value = "主表id")
    private String omsConfigId;
	/**字段对应订单表类型*/
	@Excel(name = "字段对应订单表类型", width = 15)
    @ApiModelProperty(value = "字段对应订单表类型")
    private String omsOrderType;
	/**系统字段*/
	@Excel(name = "系统字段", width = 15)
    @ApiModelProperty(value = "系统字段")
    private String omsSystem;
	/**平台字段*/
	@Excel(name = "平台字段", width = 15)
    @ApiModelProperty(value = "平台字段")
    private String omsPlatform;
	/**字段转换字典*/
	@Excel(name = "字段转换字典", width = 15)
    @ApiModelProperty(value = "字段转换字典")
    private String omsConvertDict;

    /**层级*/
    @Excel(name = "层级", width = 15)
    @ApiModelProperty(value = "层级")
    private String omsHierarchy;
    /**第三方供应商（数据隔离）*/
    @Excel(name = "第三方供应商（数据隔离）", width = 15)
    @ApiModelProperty(value = "第三方供应商（数据隔离）")
    private String omsSuplyCode;

    /**子表集合*/
    @Excel(name = "子表集合", width = 15)
    @ApiModelProperty(value = "子表集合")
    private String gather;

}
