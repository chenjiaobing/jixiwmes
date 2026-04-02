package com.base.modules.mes.domain;

import lombok.Data;

/**
 * 遗传算法配置
 */
@Data
public class GeneticConfig {
    
    /**
     * 种群大小
     */
    private int populationSize = 50;
    
    /**
     * 最大迭代次数
     */
    private int maxGenerations = 100;
    
    /**
     * 交叉概率
     */
    private double crossoverRate = 0.8;
    
    /**
     * 变异概率
     */
    private double mutationRate = 0.1;
    
    /**
     * 精英保留数量
     */
    private int eliteCount = 5;
    
    /**
     * 适应度函数类型
     * MAKESPAN - 最小化最大完工时间
     * TARDINESS - 最小化总延期时间
     * UTILIZATION - 最大化设备利用率
     * SETUP - 最小化换型次数
     */
    private String fitnessType = "MAKESPAN";
}
