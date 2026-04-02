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
 * 销售预测结果表实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rpt_sales_forecast")
public class SalesForecast implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 预测单号
     */
    private String forecastNo;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 预测日期
     */
    private Date forecastDate;

    /**
     * 预测数量
     */
    private BigDecimal forecastQty;

    /**
     * 实际数量
     */
    private BigDecimal actualQty;

    /**
     * 预测准确率 (%)
     */
    private BigDecimal forecastAccuracy;

    /**
     * 算法类型 (ARIMA/PROPHET/LSTM/COMBINED)
     */
    private String algorithmType;

    /**
     * 置信度 (%)
     */
    private BigDecimal confidenceLevel;

    /**
     * 预测类型 (DAILY/WEEKLY/MONTHLY)
     */
    private String forecastType;

    /**
     * 预测周期 (天)
     */
    private Integer forecastHorizon;

    /**
     * 状态 (ACTIVE/HISTORICAL)
     */
    private String status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
