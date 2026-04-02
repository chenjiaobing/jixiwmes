package com.base.modules.wms.busi.util;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Date;

/**
 * MRP 运算结果
 */
@Data
public class MRPResult implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 计划 ID */
    private String planId;
    
    /** 缺料列表 */
    private List<MaterialShortage> shortages;
    
    /** 缺料总数 */
    private Integer shortageTotal;
    
    /** 运算时间 */
    private Date calculateTime;
    
    /** 状态：0-成功，1-失败 */
    private Integer status;
    
    /** 错误信息 */
    private String errorMsg;
}
