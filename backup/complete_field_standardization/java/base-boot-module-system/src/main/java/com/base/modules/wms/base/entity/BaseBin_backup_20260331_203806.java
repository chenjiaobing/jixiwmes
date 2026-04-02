package com.base.modules.wms.base.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @Description: 仓位定义
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("base_bin")
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "base_bin对象", description = "仓位定义")
public class BaseBin implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    /**
     * 创建人
     */
    @Excel(name = "创建人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    private String createBy;

    /**
     * 创建日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private String updateBy;

    /**
     * 更新日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;

    /**
     * 所属部门
     */
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;

    /**
     * 逻辑删除
     */
    @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;

    /**
     * 租户字段
     */
    @ApiModelProperty(value = "租户字段")
    private String tenantId;

    /**
     * 排序
     */
    @Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private String attr1;

    /**
     * 是否占用
     */
    @Excel(name = "是否占用", width = 15)
    @ApiModelProperty(value = "是否占用")
    private String attr2;

    /**
     * 备用3
     */
    @ApiModelProperty(value = "备用3")
    private String attr3;

    /**
     * 备用4
     */
    @ApiModelProperty(value = "备用4")
    private String attr4;

    /**
     * 扫描设备码
     */
    @Excel(name = "扫描设备码", width = 15)
    @ApiModelProperty(value = "扫描设备码")
    private String attr5;

    /**
     * 仓库编码
     */
    @Excel(name = "仓库编码", width = 15, dictTable = "conf_wh", dicText = "warehouseCode", dicCode = "warehouseCode")
    @Dict(dictTable = "conf_wh", dicText = "warehouseCode", dicCode = "warehouseCode")
    @ApiModelProperty(value = "仓库编码")
    private String whNo;

    /**
     * 存储类型
     */
    @Excel(name = "存储类型", width = 15, dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    @ApiModelProperty(value = "存储类型")
    private String goodsStorTypeNo;

    /**
     * 库位编码
     */
    @Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private String binNo;

    /**
     * 库位条码
     */
    @Excel(name = "库位条码", width = 15)
    @ApiModelProperty(value = "库位条码")
    private String binBarCode;

    /**
     * 库位类型
     */
    @Excel(name = "库位类型", width = 15)
    @ApiModelProperty(value = "库位类型")
    private String binType;

    /**
     * 库位属性
     */
    @Excel(name = "库位属性", width = 15)
    @ApiModelProperty(value = "库位属性")
    private String binAttr;

    /**
     * 产品属性
     */
    @Excel(name = "产品属性", width = 15)
    @ApiModelProperty(value = "产品属性")
    private String prodAttr;

    /**
     * 最大重量
     */
    @Excel(name = "最大重量", width = 15, type = 4)
    @ApiModelProperty(value = "最大重量")
    private String maxWeight;

    /**
     * 最大托盘
     */
    @Excel(name = "最大托盘", width = 15, type = 4)
    @ApiModelProperty(value = "最大托盘")
    private String maxTray;

    /**
     * 长
     */
    @Excel(name = "长", width = 15, type = 4)
    @ApiModelProperty(value = "长")
    private BigDecimal longs;

    /**
     * 宽
     */
    @Excel(name = "宽", width = 15, type = 4)
    @ApiModelProperty(value = "宽")
    private BigDecimal widths;

    /**
     * 高
     */
    @Excel(name = "高", width = 15, type = 4)
    @ApiModelProperty(value = "高")
    private BigDecimal heighs;

    /**
     * 最大体积
     */
    @Excel(name = "最大体积", width = 15, type = 4)
    @ApiModelProperty(value = "最大体积")
    private String maxVolume;

    /**
     * 停用
     */
    @Excel(name = "停用", width = 15)
    @ApiModelProperty(value = "停用")
    private Integer stopUsing;

    /**
     * 库位状态（1-可用）
     */
    @ApiModelProperty(value = "库位状态")
    private Integer binStatus;

    /**
     * 动线
     */
    @Excel(name = "动线", width = 15)
    @ApiModelProperty(value = "动线")
    private String moveLine;

    /**
     * 电子标签ID
     */
    @Excel(name = "电子标签ID", width = 15)
    @ApiModelProperty(value = "电子标签ID")
    private String rfid;

    /**
     * 最小批量
     */
    @Excel(name = "最小批量", width = 15, type = 4)
    @ApiModelProperty(value = "最小批量")
    private String minBatch;

    /**
     * 最大批量
     */
    @Excel(name = "最大批量", width = 15, type = 4)
    @ApiModelProperty(value = "最大批量")
    private String maxBatch;

    /**
     * 入库口
     */
    @Excel(name = "入库口", width = 15)
    @ApiModelProperty(value = "入库口")
    private String grEntrance;

    /**
     * 出库口
     */
    @Excel(name = "出库口", width = 15)
    @ApiModelProperty(value = "出库口")
    private String giExit;

    /**
     * 仓位组别
     */
    @Excel(name = "仓位组别", width = 15)
    @ApiModelProperty(value = "仓位组别")
    private String binGroup;

    /**
     * X坐标
     */
    @Excel(name = "X坐标", width = 15)
    @ApiModelProperty(value = "X坐标")
    private String axisX;

    /**
     * Y坐标
     */
    @Excel(name = "Y坐标", width = 15)
    @ApiModelProperty(value = "Y坐标")
    private String axisY;

    /**
     * Z坐标
     */
    @Excel(name = "Z坐标", width = 15)
    @ApiModelProperty(value = "Z坐标")
    private String axisZ;

    /**
     * 定位id
     */
    @Excel(name = "定位id", width = 15)
    @ApiModelProperty(value = "定位id")
    private String gpsId;

    /**
     * 位置信息
     */
    @Excel(name = "位置信息", width = 15)
    @ApiModelProperty(value = "位置信息")
    private String positionInfo;

    /**
     * X0坐标
     */
    @Excel(name = "X0坐标", width = 15)
    @ApiModelProperty(value = "X0坐标")
    private String axisX0;

    /**
     * Y0坐标
     */
    @Excel(name = "Y0坐标", width = 15)
    @ApiModelProperty(value = "Y0坐标")
    private String axisY0;

    /**
     * Z0坐标
     */
    @Excel(name = "Z0坐标", width = 15)
    @ApiModelProperty(value = "Z0坐标")
    private String axisZ0;

    /**
     * X1坐标
     */
    @Excel(name = "X1坐标", width = 15)
    @ApiModelProperty(value = "X1坐标")
    private String axisX1;

    /**
     * Y1坐标
     */
    @Excel(name = "Y1坐标", width = 15)
    @ApiModelProperty(value = "Y1坐标")
    private String axisY1;

    /**
     * Z1坐标
     */
    @Excel(name = "Z1坐标", width = 15)
    @ApiModelProperty(value = "Z1坐标")
    private String axisZ1;
}