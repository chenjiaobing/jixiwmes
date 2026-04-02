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

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;

    @ApiModelProperty(value = "更新人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;

    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;

    @TableLogic
    @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;

    @Excel(name = "加工单号", width = 15)
    @ApiModelProperty(value = "加工单号")
    private String attr1;

    @Excel(name = "页面路径", width = 15)
    @ApiModelProperty(value = "页面路径")
    private String attr2;

    @ApiModelProperty(value = "备用3")
    private String attr3;

    @ApiModelProperty(value = "备用4")
    private String attr4;

    @ApiModelProperty(value = "备用5")
    private String attr5;

    @ApiModelProperty(value = "租户字段")
    private String tenantId;

    @Excel(name = "扫描类型", width = 15)
    @ApiModelProperty(value = "扫描类型")
    @Dict(dicCode = "scan_type")
    private String scanType;

    @Excel(name = "标签类型", width = 15)
    @ApiModelProperty(value = "标签类型")
    @Dict(dicCode = "tag_type")
    private String markType;

    @Excel(name = "标签编码", width = 15)
    @ApiModelProperty(value = "标签编码")
    private String markNo;

    @Excel(name = "硬件设备ID", width = 15)
    @ApiModelProperty(value = "硬件设备ID")
    private String macId;

    @Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private String linkNo;

    @Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    @Dict(dicCode = "link_type")
    private String linkType;

    @Excel(name = "关联行项目号", width = 15)
    @ApiModelProperty(value = "关联行项目号")
    private String linkLineItemNo;

    // ===================== 以下是补全字段，解决所有 set 方法报错 =====================
    @Excel(name = "任务单号", width = 15)
    @ApiModelProperty(value = "任务单号")
    private String taskNo;

    @Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private String goodsNo;

    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    @Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private String binNo;

    @Excel(name = "批次号", width = 15)
    @ApiModelProperty(value = "批次号")
    private String batchNo;

    @Excel(name = "箱号/托盘号", width = 15)
    @ApiModelProperty(value = "箱号/托盘号")
    private String stackNo;

    @Excel(name = "存储位置", width = 15)
    @ApiModelProperty(value = "存储位置")
    private String storageCode;

    @Excel(name = "序列号", width = 20)
    @ApiModelProperty(value = "序列号")
    private String serialNumber;

    @Excel(name = "扫描时间", width = 20)
    @ApiModelProperty(value = "扫描时间")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date scanTime;
}