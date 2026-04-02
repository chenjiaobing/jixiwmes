package com.base.modules.wms.busi.util;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 物料短缺信息
 */
@Data
public class MaterialShortage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 物料编码 */
    private String materialCode;
    
    /** 物料名称 */
    private String materialName;
    
    /** 规格型号 */
    private String specification;
    
    /** 单位 */
    private String unit;
    
    /** 需求数量 */
    private BigDecimal requiredQty;
    
    /** 可用数量 */
    private BigDecimal availableQty;
    
    /** 短缺数量 */
    private BigDecimal shortageQty;
    
    /** 类型：RAW-原材料，SEMI-半成品 */
    private String type;
    
    /** 建议处理方式：PURCHASE-采购，PRODUCED-生产 */
    private String suggestStrategy;
}
