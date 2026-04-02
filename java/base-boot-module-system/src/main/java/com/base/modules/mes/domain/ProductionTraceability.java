package com.base.modules.mes.domain;

import com.base.common.core.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 生产追溯记录
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
public class ProductionTraceability extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 追溯 ID
     */
    private Long traceId;
    
    /**
     * 追溯码/批次号
     */
    private String traceCode;
    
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
     * 工单 ID
     */
    private Long workorderId;
    
    /**
     * 工单号
     */
    private String workorderCode;
    
    /**
     * 生产数量
     */
    private BigDecimal quantity;
    
    /**
     * 生产日期
     */
    private Date productionDate;
    
    /**
     * 生产线 ID
     */
    private Long productionLineId;
    
    /**
     * 生产线名称
     */
    private String productionLineName;
    
    /**
     * 班组 ID
     */
    private Long teamId;
    
    /**
     * 班组名称
     */
    private String teamName;
    
    /**
     * 操作员 ID
     */
    private Long operatorId;
    
    /**
     * 操作员姓名
     */
    private String operatorName;
    
    /**
     * 关键物料批次（JSON 格式）
     */
    private String materialBatch;
    
    /**
     * 工艺参数（JSON 格式）
     */
    private String processParameters;
    
    /**
     * 质量检验结果
     */
    private String qualityResult;
    
    /**
     * 设备编号列表
     */
    private String equipmentCodes;
    
    /**
     * 环境数据（温度/湿度等）
     */
    private String environmentData;
    
    /**
     * 包装信息
     */
    private String packagingInfo;
    
    /**
     * 入库仓库 ID
     */
    private Long warehouseId;
    
    /**
     * 入库库位
     */
    private String locationCode;
    
    /**
     * 发货日期
     */
    private Date shipmentDate;
    
    /**
     * 客户 ID
     */
    private Long customerId;
    
    /**
     * 客户编码
     */
    private String customerCode;
    
    /**
     * 客户名称
     */
    private String customerName;
    
    /**
     * 销售订单号
     */
    private String salesOrderCode;
    
    /**
     * 状态（0 生产中 1 已完工 2 已入库 3 已发货）
     */
    private Integer status;
}
