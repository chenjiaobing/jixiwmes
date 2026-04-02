package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;

import java.math.BigDecimal;

/**
 * 产品 BOM 关系对象 base_bom
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_bom")
public class BaseBom extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 流水号 */
    @TableId(value = "bom_id", type = IdType.AUTO)
    private Long bomId;

    /** 物料产品 ID */
    private Long itemId;

    /** BOM 物料 ID */
    private Long bomItemId;

    /** BOM 物料编码 */
    private String bomItemCode;

    /** BOM 物料名称 */
    private String bomItemName;

    /** BOM 物料规格 */
    private String bomItemSpec;

    /** BOM 物料单位 */
    private String unitOfMeasure;

    /** BOM 物料单位名称 */
    private String unitName;

    /** 产品物料标识 */
    private String itemOrProduct;

    /** 物料使用比例 */
    private BigDecimal quantity;

    /** 是否启用 */
    private String enableFlag;

    /** 预留字段 1 */
    private String attr1;

    /** 预留字段 2 */
    private String attr2;

    /** 预留字段 3 */
    private Long attr3;

    /**预留字段 4*/
    private Long attr4;

    /**物料层级：0-成品，1-半成品，2-原材料*/
    private java.lang.Integer materialLevel;

    /**提前期 (天)*/
    private java.lang.Integer leadTime;

    /**安全库存*/
    private java.math.BigDecimal safetyStock;
}
