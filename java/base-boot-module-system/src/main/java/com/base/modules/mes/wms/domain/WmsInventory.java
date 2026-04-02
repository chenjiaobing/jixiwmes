package com.base.modules.mes.wms.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存台账实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsInventory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 库存 ID */
    private Long inventoryId;

    /** 物料 ID */
    private Long itemId;

    /** 物料编码 */
    private String itemCode;

    /** 物料名称 */
    private String itemName;

    /** 规格型号 */
    private String specModel;

    /** 仓库 ID */
    private Long warehouseId;

    /** 仓库编码 */
    private String warehouseCode;

    /** 仓库名称 */
    private String warehouseName;

    /** 库区 ID */
    private Long areaId;

    /** 库区编码 */
    private String areaCode;

    /** 库位 ID */
    private Long locationId;

    /** 库位编码 */
    private String locationCode;

    /** 批次号 */
    private String batchNo;

    /** 库存数量 */
    private BigDecimal qty;

    /** 可用数量 */
    private BigDecimal availableQty;

    /** 锁定数量 */
    private BigDecimal lockedQty;

    /** 不合格数量 */
    private BigDecimal unqualifiedQty;

    /** 单位 */
    private String unit;

    /** 库存状态 */
    private String status;

    /** 供应商 ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 入库日期 */
    private String inDate;

    /** 保质期 (天) */
    private Integer shelfLife;

    /** 过期日期 */
    private String expiryDate;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
