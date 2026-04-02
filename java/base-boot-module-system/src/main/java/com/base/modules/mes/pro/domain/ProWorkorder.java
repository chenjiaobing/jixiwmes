package com.base.modules.mes.pro.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生产工单实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProWorkorder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 工单 ID */
    private Long workorderId;

    /** 工单编码 */
    private String workorderCode;

    /** 工单名称 */
    private String workorderName;

    /** 产品 ID */
    private Long productId;

    /** 产品编码 */
    private String productCode;

    /** 产品名称 */
    private String productName;

    /** 规格型号 */
    private String specModel;

    /** 计划数量 */
    private BigDecimal planQty;

    /** 完成数量 */
    private BigDecimal completedQty;

    /** 不合格数量 */
    private BigDecimal rejectQty;

    /** 单位 */
    private String unit;

    /** BOM ID */
    private Long bomId;

    /** BOM 编码 */
    private String bomCode;

    /** 工艺路线 ID */
    private Long routeId;

    /** 工艺路线编码 */
    private String routeCode;

    /** 工作中心 ID */
    private Long workcenterId;

    /** 工作中心名称 */
    private String workcenterName;

    /** 计划开始日期 */
    private String planStartDate;

    /** 计划结束日期 */
    private String planEndDate;

    /** 实际开始日期 */
    private String actualStartDate;

    /** 实际结束日期 */
    private String actualEndDate;

    /** 工单状态 */
    private String status;

    /** 优先级 */
    private String priority;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
