package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;

import java.math.BigDecimal;

/**
 * 产品制程物料 BOM 对象 base_route_bom
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_route_bom")
public class BaseRouteBom extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 记录 ID */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    /** 工艺路线 ID */
    private Long routeId;

    /** 工序 ID */
    private Long processId;

    /** 产品物料 ID */
    private Long productId;

    /** 产品物料 ID */
    private Long itemId;

    /** 产品物料编码 */
    private String itemCode;

    /** 产品物料名称 */
    private String itemName;

    /** 规格型号 */
    private String specification;

    /** 单位 */
    private String unitOfMeasure;

    /** 单位 */
    private String unitName;

    /** 用料比例 */
    private BigDecimal quantity;

    /** 预留字段 1 */
    private String attr1;

    /** 预留字段 2 */
    private String attr2;

    /** 预留字段 3 */
    private Long attr3;

    /** 预留字段 4 */
    private Long attr4;
}
