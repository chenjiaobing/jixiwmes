package com.base.modules.mes.domain;

import com.base.common.core.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 质量检验单
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
public class QualityInspection extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 检验单 ID
     */
    private Long inspectionId;
    
    /**
     * 检验单号
     */
    private String inspectionCode;
    
    /**
     * 工单 ID
     */
    private Long workorderId;
    
    /**
     * 工单号
     */
    private String workorderCode;
    
    /**
     * 产品 ID
     */
    private Long productId;
    
    /**
     * 产品编码
     */
    private String productCode;
    
    /**
     * 产品名称
     */
    private String productName;
    
    /**
     * 检验数量
     */
    private BigDecimal quantity;
    
    /**
     * 合格数量
     */
    private BigDecimal qualifiedQuantity;
    
    /**
     * 不合格数量
     */
    private BigDecimal unqualifiedQuantity;
    
    /**
     * 合格率
     */
    private BigDecimal passRate;
    
    /**
     * 检验类型（IQC/IPQC/FQC/OQC）
     */
    private String inspectionType;
    
    /**
     * 检验结果（PASS/FAIL/HOLD）
     */
    private String inspectionResult;
    
    /**
     * 检验员 ID
     */
    private Long inspectorId;
    
    /**
     * 检验员姓名
     */
    private String inspectorName;
    
    /**
     * 检验日期
     */
    private Date inspectionDate;
    
    /**
     * 检验说明
     */
    private String inspectionRemark;
    
    /**
     * 缺陷描述
     */
    private String defectDescription;
    
    /**
     * 处理方式（返工/报废/特采）
     */
    private String handlingMethod;
    
    /**
     * 状态（0 待检验 1 已检验 2 已审核）
     */
    private Integer status;
}
