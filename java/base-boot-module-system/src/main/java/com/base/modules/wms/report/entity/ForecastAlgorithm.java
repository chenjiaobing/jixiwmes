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
 * 预测算法配置表实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cfg_forecast_algorithm")
public class ForecastAlgorithm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 算法名称
     */
    private String algorithmName;

    /**
     * 算法类型 (ARIMA/PROPHET/LSTM/COMBINED)
     */
    private String algorithmType;

    /**
     * 算法版本
     */
    private String algorithmVersion;

    /**
     * 算法参数 (JSON 格式)
     */
    private String parameters;

    /**
     * 权重 (组合预测时使用)
     */
    private BigDecimal weight;

    /**
     * 是否启用 (0-否，1-是)
     */
    private Integer isActive;

    /**
     * 是否默认算法
     */
    private Integer isDefault;

    /**
     * 算法描述
     */
    private String description;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
