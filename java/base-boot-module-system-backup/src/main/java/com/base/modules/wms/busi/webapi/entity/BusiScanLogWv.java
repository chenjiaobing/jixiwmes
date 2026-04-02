package com.base.modules.wms.busi.webapi.entity;

import com.baomidou.mybatisplus.annotation.*;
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
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 序列号库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("v_busi_scan_log_stock")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="busi_scan_log对象", description="库存表")
public class BusiScanLogWv implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
//    /**创建人*/
//    @ApiModelProperty(value = "创建人")
//    private java.lang.String createBy;
//    /**创建日期*/
//    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
//    @ApiModelProperty(value = "创建日期")
//    private java.util.Date createTime;
//    /**更新人*/
//    @ApiModelProperty(value = "更新人")
//    private java.lang.String updateBy;
//    /**更新日期*/
//    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
//    //	 @ApiModelProperty(value = "更新日期")
//    private java.util.Date updateTime;
//    /**所属部门*/
//    //	@ApiModelProperty(value = "所属部门")
//    private java.lang.String sysOrgCode;
//    /**逻辑删除*/
    @TableLogic
    	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
    /**加工单号*/
    @Excel(name = "加工单号", width = 15)
    @ApiModelProperty(value = "加工单号")
     private java.lang.String attr1;
    /**页面路径*/
    @Excel(name = "页面路径", width = 15)
    @ApiModelProperty(value = "页面路径")
    private java.lang.String attr2;
    /**备用3*/
    //	@Excel(name = "备用3", width = 15)
    //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
    /**备用4*/
    //	@Excel(name = "备用4", width = 15)
    //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
    /**备用5*/
    //	@Excel(name = "备用5", width = 15)
    //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
    /**租户字段*/
    //	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
//    private java.lang.String tenantId;
//    /**扫描类型*/
//    @Excel(name = "扫描类型", width = 15)
//    @ApiModelProperty(value = "扫描类型")
//    @Dict(dicCode = "scan_type")
//    private java.lang.String scanType;
    /**标签类型*/
    @Excel(name = "标签类型", width = 15)
    @ApiModelProperty(value = "标签类型")
    @Dict(dicCode = "tag_type")
    private java.lang.String markType;
    /**标签编码*/
    @Excel(name = "标签编码", width = 15)
    @ApiModelProperty(value = "标签编码")
    private java.lang.String markNo;
//    /**硬件设备ID*/
//    @Excel(name = "硬件设备ID", width = 15)
//    @ApiModelProperty(value = "硬件设备ID")
//    private java.lang.String macId;
    /**关联单号*/
    @Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
//    /**关联类型*/
//    @Excel(name = "关联类型", width = 15)
//    @ApiModelProperty(value = "关联类型")
//    @Dict(dicCode = "link_type")
//    private java.lang.String linkType;
//    /**关联行项目号*/
//    @Excel(name = "关联行项目号", width = 15)
//    @ApiModelProperty(value = "关联行项目号")
//    private java.lang.String linkLineItemNo;
}
