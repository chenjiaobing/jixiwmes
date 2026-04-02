package com.base.modules.mes.domain;

import lombok.Data;

/**
 * 模拟退火算法配置
 */
@Data
public class SAConfig {
    
    /**
     * 初始温度
     */
    private double initialTemperature = 1000.0;
    
    /**
     * 冷却系数 (0.9-0.99)
     */
    private double coolingRate = 0.95;
    
    /**
     * 终止温度
     */
    private double minTemperature = 1e-6;
    
    /**
     * 每个温度的迭代次数
     */
    private int iterationsPerTemp = 100;
    
    /**
     * 邻域搜索策略
     * SWAP - 交换两个任务
     * INSERT - 插入任务到另一位置
     * REVERSE - 反转任务序列
     */
    private String neighborhoodStrategy = "SWAP";
}
