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
 * 供应商风险评估指标配置实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cfg_supplier_risk_indicator")
public class SupplierRiskIndicator implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /** 指标编码 (QUALITY/DELIVERY/COST/SERVICE) */
    private String indicatorCode;

    /** 指标名称 */
    private String indicatorName;

    /** 指标类型 (定量/定性) */
    private String indicatorType;

    /** 权重 (%) */
    private BigDecimal weight;

    /** 计算方法 (公式) */
    private String calculationMethod;

    /** 数据来源表 */
    private String dataSource;

    /** 预警阈值 */
    private BigDecimal thresholdWarning;

    /** 严重预警阈值 */
    private BigDecimal thresholdCritical;

    /** 是否启用 */
    private Boolean isActive;

    /** 优先级 */
    private Integer priority;

    /** 备注 */
    private String remark;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    private Date createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新时间 */
    private Date updateTime;
}
