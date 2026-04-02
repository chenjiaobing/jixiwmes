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
 * 预测准确率评估表实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rpt_forecast_accuracy_evaluation")
public class ForecastAccuracyEvaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 评估日期
     */
    private Date evaluationDate;

    /**
     * 算法类型
     */
    private String algorithmType;

    /**
     * 平均绝对误差 (MAE)
     */
    private BigDecimal mae;

    /**
     * 均方误差 (MSE)
     */
    private BigDecimal mse;

    /**
     * 均方根误差 (RMSE)
     */
    private BigDecimal rmse;

    /**
     * 平均绝对百分比误差 (MAPE %)
     */
    private BigDecimal mape;

    /**
     * 平均准确率 (%)
     */
    private BigDecimal accuracyRate;

    /**
     * 样本总数
     */
    private Integer totalSamples;

    /**
     * 评估周期 (DAILY/WEEKLY/MONTHLY)
     */
    private String evaluationPeriod;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 创建时间
     */
    private Date createTime;
}
