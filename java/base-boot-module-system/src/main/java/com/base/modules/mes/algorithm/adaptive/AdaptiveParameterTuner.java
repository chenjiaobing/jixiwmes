package com.base.modules.mes.algorithm.adaptive;

import com.base.modules.mes.domain.GeneticConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 自适应参数调整器
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Component
public class AdaptiveParameterTuner {
    
    /**
     * 基于种群多样性调整变异率
     * @param population 当前种群
     * @param currentMutationRate 当前变异率
     * @param generation 当前代数
     * @return 调整后的变异率
     */
    public double adjustMutationRateByDiversity(
            List<List<?>> population,
            double currentMutationRate,
            int generation) {
        
        double diversity = calculateDiversity(population);
        
        // 多样性过低时提高变异率
        if (diversity < 0.3) {
            double newRate = Math.min(0.3, currentMutationRate * 1.5);
            log.info("第 {} 代：种群多样性过低 ({:.2f})，提高变异率：{:.2f} -> {:.2f}",
                    generation, diversity, currentMutationRate, newRate);
            return newRate;
        }
        // 多样性过高时降低变异率（收敛太快）
        else if (diversity > 0.8) {
            double newRate = Math.max(0.05, currentMutationRate * 0.8);
            log.info("第 {} 代：种群多样性过高 ({:.2f})，降低变异率：{:.2f} -> {:.2f}",
                    generation, diversity, currentMutationRate, newRate);
            return newRate;
        }
        
        return currentMutationRate;
    }
    
    /**
     * 基于收敛速度调整迭代代数
     * @param bestFitnessHistory 最优适应度历史
     * @param currentGeneration 当前代数
     * @param maxGenerations 最大代数
     * @return 建议的剩余代数
     */
    public int adjustGenerationsByConvergence(
            List<Double> bestFitnessHistory,
            int currentGeneration,
            int maxGenerations) {
        
        if (bestFitnessHistory.size() < 5) {
            return maxGenerations - currentGeneration;
        }
        
        // 计算最近 5 代的改进率
        double recentImprovement = calculateImprovementRate(bestFitnessHistory, 5);
        
        // 如果改进已经很慢，提前终止
        if (recentImprovement < 0.001) {
            log.info("第 {} 代：收敛速度过慢 ({:.4f})，建议提前终止",
                    currentGeneration, recentImprovement);
            return Math.min(10, maxGenerations - currentGeneration);
        }
        // 如果仍在快速改进，增加代数
        else if (recentImprovement > 0.01) {
            log.info("第 {} 代：收敛速度良好 ({:.4f})，继续进化",
                    currentGeneration, recentImprovement);
            return maxGenerations - currentGeneration + 20;
        }
        
        return maxGenerations - currentGeneration;
    }
    
    /**
     * 基于早熟检测的参数调整
     * @param bestFitnessHistory 最优适应度历史
     * @param config 当前配置
     * @param generation 当前代数
     * @return 调整后的配置
     */
    public GeneticConfig adjustForPrematureConvergence(
            List<Double> bestFitnessHistory,
            GeneticConfig config,
            int generation) {
        
        if (bestFitnessHistory.size() < 10) {
            return config;
        }
        
        // 检测是否早熟（连续 10 代无改进）
        double currentBest = bestFitnessHistory.get(bestFitnessHistory.size() - 1);
        double oldBest = bestFitnessHistory.get(bestFitnessHistory.size() - 10);
        
        if (Math.abs(currentBest - oldBest) < 0.0001) {
            log.warn("第 {} 代：检测到早熟收敛，调整参数", generation);
            
            // 创建新配置
            GeneticConfig newConfig = new GeneticConfig();
            newConfig.setPopulationSize(config.getPopulationSize());
            newConfig.setMaxGenerations(config.getMaxGenerations() + 20);
            newConfig.setCrossoverRate(config.getCrossoverRate());
            newConfig.setMutationRate(Math.min(0.2, config.getMutationRate() * 2)); // 加倍变异率
            newConfig.setEliteCount(config.getEliteCount());
            newConfig.setFitnessType(config.getFitnessType());
            
            log.info("调整后：变异率={:.2f}, 最大代数={}",
                    newConfig.getMutationRate(), newConfig.getMaxGenerations());
            
            return newConfig;
        }
        
        return config;
    }
    
    /**
     * 推荐初始参数配置
     * @param problemSize 问题规模（工单数）
     * @return 推荐的配置
     */
    public GeneticConfig recommendInitialConfig(int problemSize) {
        GeneticConfig config = new GeneticConfig();
        
        // 根据问题规模推荐
        if (problemSize < 20) {
            // 小规模问题
            config.setPopulationSize(30);
            config.setMaxGenerations(50);
            config.setMutationRate(0.1);
            log.info("小规模问题，推荐配置：种群=30, 代数=50, 变异率=0.1");
        } else if (problemSize < 50) {
            // 中等规模
            config.setPopulationSize(50);
            config.setMaxGenerations(100);
            config.setMutationRate(0.1);
            log.info("中等规模问题，推荐配置：种群=50, 代数=100, 变异率=0.1");
        } else {
            // 大规模问题
            config.setPopulationSize(100);
            config.setMaxGenerations(150);
            config.setMutationRate(0.15);
            log.info("大规模问题，推荐配置：种群=100, 代数=150, 变异率=0.15");
        }
        
        config.setCrossoverRate(0.8);
        config.setEliteCount(5);
        config.setFitnessType("MAKESPAN");
        
        return config;
    }
    
    /**
     * 计算种群多样性
     * @param population 种群
     * @return 多样性指数 [0, 1]
     */
    private double calculateDiversity(List<List<?>> population) {
        if (population.isEmpty()) return 0;
        
        // 简化计算：基于个体差异的多样性
        int totalDifferences = 0;
        int comparisons = 0;
        
        for (int i = 0; i < Math.min(10, population.size()); i++) {
            for (int j = i + 1; j < Math.min(10, population.size()); j++) {
                List<?> ind1 = population.get(i);
                List<?> ind2 = population.get(j);
                
                // 计算差异
                int differences = 0;
                int size = Math.min(ind1.size(), ind2.size());
                for (int k = 0; k < size; k++) {
                    if (!ind1.get(k).equals(ind2.get(k))) {
                        differences++;
                    }
                }
                
                totalDifferences += differences;
                comparisons++;
            }
        }
        
        return comparisons > 0 ? (double) totalDifferences / (comparisons * 10) : 0;
    }
    
    /**
     * 计算改进率
     * @param history 历史数据
     * @param windowSize 窗口大小
     * @return 改进率
     */
    private double calculateImprovementRate(List<Double> history, int windowSize) {
        if (history.size() < windowSize) {
            return 0;
        }
        
        double oldest = history.get(history.size() - windowSize);
        double newest = history.get(history.size() - 1);
        
        if (oldest == 0) return 0;
        
        return Math.abs(newest - oldest) / oldest;
    }
}
