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
 * 库存视图实体
 *
 * @author base-boot
 * @date 2022-03-13
 * @version V1.0
 */
@Data
@TableName("v_busi_stock")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "busi_stock对象", description = "库存表")
public class BusiStockWv implements Serializable {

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
    @ApiModelProperty(value = "创建人")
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
    @TableLogic
    @ApiModelProperty(value = "逻辑删除")
    private Integer isDel;

    /**
     * 租户ID
     */
    @ApiModelProperty(value = "租户字段")
    private String tenantId;

    /**
     * 物料件号
     */
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;

    /**
     * 物料名称
     */
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;

    /**
     * 是否虚拟件
     */
    @Excel(name = "是否虚拟件", width = 15)
    @ApiModelProperty(value = "是否虚拟件")
    @Dict(dicCode = "is_select")
    private Integer isXuni;

    /**
     * 库位编码
     */
    @Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private String storageCode;

    /**
     * 库存数量
     */
    @Excel(name = "库存数量", width = 15)
    @ApiModelProperty(value = "库存数量")
    private BigDecimal stockNum;

    /**
     * 可用数量
     */
    @Excel(name = "可用数量", width = 15)
    @ApiModelProperty(value = "可用数量")
    private BigDecimal useableNum;

    /**
     * 冻结状态
     */
    @Excel(name = "冻结状态", width = 15)
    @ApiModelProperty(value = "冻结状态")
    @Dict(dicCode = "freeze_status")
    private String freezeStatus;

    /**
     * 可用类型
     */
    @Excel(name = "可用类型", width = 15)
    @ApiModelProperty(value = "可用类型")
    @Dict(dicCode = "im_Goods_Type")
    private String useType;

    /**
     * 单位
     */
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;

    /**
     * 库位类型
     */
    @Excel(name = "库位类型", width = 15)
    @ApiModelProperty(value = "库位类型")
    @Dict(dicCode = "storage_type")
    private String storageType;

    /**
     * 托盘码
     */
    @Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private String stackNo;

    /**
     * 生产日期
     */
    @Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private String imBatchNo;

    /**
     * 供应商编码
     */
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 存储类型编号
     */
    @Excel(name = "存储类型编号", width = 15)
    @ApiModelProperty(value = "存储类型编号")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private String storTypeNo;

    /**
     * 存储类型名称
     */
    @Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private String storTypeName;

    /**
     * 收货单号
     */
    @Excel(name = "收货单号", width = 15)
    @ApiModelProperty(value = "收货单号")
    @TableField(exist = false)
    private String imNo;

    /**
     * 生产批次
     */
    @Excel(name = "生产批次", width = 15)
    @ApiModelProperty(value = "生产批次")
    private String produceBatchNo;

    /**
     * 库存唯一编号
     */
    @Excel(name = "每个任务库存的唯一编号", width = 15)
    @ApiModelProperty(value = "每个任务库存的唯一编号")
    private String uniqueNo;

    /**
     * 仓库编号
     */
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String whNo;

    /**
     * 入库日期
     */
    @Excel(name = "入库日期", width = 15)
    @ApiModelProperty(value = "入库日期")
    private String imDate;

    /**
     * BIN值
     */
    @Excel(name = "BIN值", width = 15)
    @ApiModelProperty(value = "BIN值")
    private String binv;

    /**
     * 仓库名称
     */
    @Excel(name = "仓库名称", width = 15)
    @ApiModelProperty(value = "仓库名称")
    @TableField(exist = false)
    private String whName;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 最大托盘数
     */
    private String maxTray;

    // ↓ 以下为扩展虚拟字段
    @TableField(exist = false)
    private String remark;
    @TableField(exist = false)
    private String everyBoxNum;
    @TableField(exist = false)
    private String chkBoxNum;
    @TableField(exist = false)
    private String zeroBoxNum;
    @TableField(exist = false)
    private String barCode;
    @TableField(exist = false)
    private String sumOrdetail;
    @TableField(exist = false)
    private String fxFlag;
}