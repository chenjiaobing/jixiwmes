package com.base.modules.wms.report.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 数据可视化大屏核心指标实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class DashboardMetrics implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 指标类型
     */
    private String metricType;

    /**
     * 总数量
     */
    private Integer totalCount;

    /**
     * 已完成数量
     */
    private Integer completedCount;

    /**
     * 待处理数量
     */
    private Integer pendingCount;

    /**
     * 高风险数量
     */
    private Integer highRiskCount;

    /**
     * 其他风险数量
     */
    private Integer otherRiskCount;
}
