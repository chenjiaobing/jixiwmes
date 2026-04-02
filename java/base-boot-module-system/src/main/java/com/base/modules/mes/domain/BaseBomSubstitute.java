package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;

import java.math.BigDecimal;

/**
 * BOM 替代料关系对象 base_bom_substitute
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom_substitute")
public class BaseBomSubstitute extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 替代关系 ID */
    @TableId(value = "substitute_id", type = IdType.AUTO)
    private Long substituteId;

    /** BOM ID */
    private Long bomId;

    /** 原物料 ID */
    private Long originalItemId;

    /** 原物料编码 */
    private String originalItemCode;

    /** 原物料名称 */
    private String originalItemName;

    /** 替代物料 ID */
    private Long substituteItemId;

    /** 替代物料编码 */
    private String substituteItemCode;

    /** 替代物料名称 */
    private String substituteItemName;

    /** 替代比例 */
    private BigDecimal substituteRatio;

    /** 优先级（1-最高，数字越大优先级越低） */
    private Integer priority;

    /** 是否启用 */
    private String enableFlag;

    /** 备注 */
    private String remark;
}
