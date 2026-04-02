package com.base.modules.wms.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 库存优化策略配置实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cfg_inventory_optimization_strategy")
public class InventoryOptimizationStrategy implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /** 策略名称 */
    private String strategyName;

    /** 策略类型 (EOQ/ROP/SafetyStock) */
    private String strategyType;

    /** 物料编码 */
    private String materialCode;

    /** 仓库编码 */
    private String warehouseCode;

    /** 年需求量 */
    private BigDecimal annualDemand;

    /** 单次订货成本 */
    private BigDecimal orderingCost;

    /** 单位持有成本 */
    private BigDecimal holdingCost;

    /** 经济订货批量 (EOQ) */
    private BigDecimal eoqQuantity;

    /** 安全库存 */
    private BigDecimal safetyStock;

    /** 再订货点 */
    private BigDecimal reorderPoint;

    /** 提前期 (天) */
    private Integer leadTimeDays;

    /** 服务水平 (%) */
    private BigDecimal serviceLevel;

    /** 最小订货量 */
    private BigDecimal minOrderQty;

    /** 最大订货量 */
    private BigDecimal maxOrderQty;

    /** 订货倍数 */
    private BigDecimal orderMultiple;

    /** 是否启用 */
    private Boolean isActive;

    /** 优先级 */
    private Integer priority;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    private Date createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新时间 */
    private Date updateTime;

    /** 备注 */
    private String remark;
}
