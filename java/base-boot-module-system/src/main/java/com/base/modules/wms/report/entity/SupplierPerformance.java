package com.base.modules.wms.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 供应商绩效统计表实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rpt_supplier_performance")
public class SupplierPerformance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 供应商编码
     */
    private String supplierCode;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 交货评分 (40%)
     */
    private BigDecimal deliveryScore;

    /**
     * 质量评分 (40%)
     */
    private BigDecimal qualityScore;

    /**
     * 服务评分 (20%)
     */
    private BigDecimal serviceScore;

    /**
     * 综合评分
     */
    private BigDecimal totalScore;

    /**
     * 绩效等级 (A/B/C/D)
     */
    private String performanceLevel;

    /**
     * 总订单数
     */
    private Integer totalOrders;

    /**
     * 准时交货订单数
     */
    private Integer onTimeOrders;

    /**
     * 合格批次
     */
    private Integer qualityPassBatches;

    /**
     * 总批次
     */
    private Integer totalBatches;

    /**
     * 投诉次数
     */
    private Integer complaintCount;

    /**
     * 统计月份
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM")
    @DateTimeFormat(pattern = "yyyy-MM")
    private Date statsMonth;

    /**
     * 排名
     */
    private Integer ranking;

    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
