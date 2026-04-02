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
 * 预测特征配置表实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cfg_forecast_feature")
public class ForecastFeature implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 特征名称
     */
    private String featureName;

    /**
     * 特征类型 (TIME/TREND/SEASONAL/PROMOTION)
     */
    private String featureType;

    /**
     * 特征权重
     */
    private BigDecimal featureWeight;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 数据来源表
     */
    private String dataSource;

    /**
     * 计算逻辑
     */
    private String calculationLogic;

    /**
     * 特征描述
     */
    private String description;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
