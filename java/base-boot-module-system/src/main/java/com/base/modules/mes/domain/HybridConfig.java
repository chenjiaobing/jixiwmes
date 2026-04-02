package com.base.modules.mes.domain;

import lombok.Data;

/**
 * 混合算法配置（GA + SA）
 */
@Data
public class HybridConfig {
    
    /**
     * 遗传算法配置
     */
    private GeneticConfig geneticConfig = new GeneticConfig();
    
    /**
     * 模拟退火配置
     */
    private SAConfig saConfig = new SAConfig();
    
    /**
     * 是否启用两阶段优化
     * true: 先用 GA 全局搜索，再用 SA 局部优化
     * false: 只用 GA
     */
    private boolean enableTwoPhase = true;
    
    /**
     * GA 迭代代数（第一阶段）
     */
    private int gaGenerations = 50;
    
    /**
     * SA 初始温度（第二阶段）
     */
    private double saInitialTemp = 100.0;
}
