package com.base.modules.mes.wms.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 入库单实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsInbound extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 入库 ID */
    private Long inboundId;

    /** 入库单号 */
    private String inboundCode;

    /** 入库类型 */
    private String inboundType;

    /** 供应商 ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 源单类型 */
    private String sourceType;

    /** 源单号 */
    private String sourceCode;

    /** 仓库 ID */
    private Long warehouseId;

    /** 仓库编码 */
    private String warehouseCode;

    /** 仓库名称 */
    private String warehouseName;

    /** 物料 ID */
    private Long itemId;

    /** 物料编码 */
    private String itemCode;

    /** 物料名称 */
    private String itemName;

    /** 规格型号 */
    private String specModel;

    /** 应入数量 */
    private BigDecimal planQty;

    /** 实入数量 */
    private BigDecimal actualQty;

    /** 不合格数量 */
    private BigDecimal rejectQty;

    /** 单位 */
    private String unit;

    /** 批次号 */
    private String batchNo;

    /** 入库日期 */
    private String inDate;

    /** 入库状态 */
    private String status;

    /** 检验员 ID */
    private Long inspectorId;

    /** 检验员姓名 */
    private String inspectorName;

    /** 保管员 ID */
    private Long keeperId;

    /** 保管员姓名 */
    private String keeperName;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
