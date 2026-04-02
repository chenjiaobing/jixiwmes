package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * BOM 成本明细对象 base_bom_cost
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom_cost")
public class BaseBomCost extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 成本 ID */
    @TableId(value = "cost_id", type = IdType.AUTO)
    private Long costId;

    /** BOM ID */
    private Long bomId;

    /** 物料 ID */
    private Long itemId;

    /** 物料编码 */
    private String itemCode;

    /** 物料名称 */
    private String itemName;

    /** 物料成本 */
    private BigDecimal materialCost;

    /** 人工成本 */
    private BigDecimal laborCost;

    /** 制造费用 */
    private BigDecimal manufacturingCost;

    /** 总成本 */
    private BigDecimal totalCost;

    /** 单位成本 */
    private BigDecimal unitCost;

    /** 成本日期 */
    private Date costDate;

    /** 成本类型（MATERIAL-物料，LABOR-人工，MANUFACTURING-制造费用，TOTAL-总成本） */
    private String costType;

    /** 备注 */
    private String remark;
}
