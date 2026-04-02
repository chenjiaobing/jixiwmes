package com.base.modules.mes.algorithm;

import com.base.modules.mes.domain.ProTask;
import com.base.modules.mes.domain.SAConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 模拟退火算法实现
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Component
public class SimulatedAnnealing {
    
    private final Random random = new Random();
    
    /**
     * 模拟退火优化
     * @param initialSolution 初始解
     * @param config 配置参数
     * @return 优化后的解
     */
    public List<ProTask> optimize(List<ProTask> initialSolution, SAConfig config) {
        log.info("========== 开始模拟退火优化，任务数：{}, 初始温度：{}, 冷却系数：{} ==========", 
                initialSolution.size(), config.getInitialTemperature(), config.getCoolingRate());
        
        // 1. 初始化
        List<ProTask> currentSolution = deepCopy(initialSolution);
        double currentEnergy = evaluateEnergy(currentSolution);
        
        List<ProTask> bestSolution = deepCopy(currentSolution);
        double bestEnergy = currentEnergy;
        
        double temperature = config.getInitialTemperature();
        int iteration = 0;
        int noImprovementCount = 0;
        
        // 2. 退火过程
        while (temperature > config.getMinTemperature()) {
            // 2.1 在该温度下迭代
            for (int i = 0; i < config.getIterationsPerTemp(); i++) {
                // 2.2 生成邻域解
                List<ProTask> neighborSolution = generateNeighbor(currentSolution, config.getNeighborhoodStrategy());
                double neighborEnergy = evaluateEnergy(neighborSolution);
                
                // 2.3 Metropolis 准则
                double energyDiff = neighborEnergy - currentEnergy;
                
                if (energyDiff < 0 || Math.exp(-energyDiff / temperature) > random.nextDouble()) {
                    // 接受新解
                    currentSolution = neighborSolution;
                    currentEnergy = neighborEnergy;
                    
                    // 更新最优解
                    if (currentEnergy < bestEnergy) {
                        bestSolution = deepCopy(currentSolution);
                        bestEnergy = currentEnergy;
                        noImprovementCount = 0;
                        
                        if (iteration % 50 == 0) {
                            log.info("迭代 {}, 当前最优能量：{}", iteration, bestEnergy);
                        }
                    }
                } else {
                    noImprovementCount++;
                }
                
                iteration++;
            }
            
            // 2.4 降温
            temperature *= config.getCoolingRate();
            
            // 2.5 检查是否过早收敛
            if (noImprovementCount > config.getIterationsPerTemp() * 5) {
                log.info("过早收敛，提前终止");
                break;
            }
        }
        
        log.info("========== 模拟退火优化完成，迭代次数：{}, 最优能量：{} ==========", 
                iteration, bestEnergy);
        
        return bestSolution;
    }
    
    /**
     * 评估解的能量（目标函数值，越小越好）
     */
    private double evaluateEnergy(List<ProTask> solution) {
        if (solution.isEmpty()) return Double.MAX_VALUE;
        
        // 使用 Makespan 作为能量函数
        long makespan = calculateMakespan(solution);
        
        return (double) makespan;
    }
    
    /**
     * 计算最大完工时间
     */
    private long calculateMakespan(List<ProTask> solution) {
        if (solution.isEmpty()) return 0;
        
        // 简化计算：假设所有任务串行执行
        return solution.stream()
            .mapToLong(task -> task.getDuration() != null ? task.getDuration() : 0)
            .sum();
    }
    
    /**
     * 生成邻域解
     */
    private List<ProTask> generateNeighbor(List<ProTask> solution, String strategy) {
        List<ProTask> neighbor = deepCopy(solution);
        
        switch (strategy) {
            case "SWAP":
                swapNeighbor(neighbor);
                break;
            case "INSERT":
                insertNeighbor(neighbor);
                break;
            case "REVERSE":
                reverseNeighbor(neighbor);
                break;
            default:
                swapNeighbor(neighbor);
        }
        
        return neighbor;
    }
    
    /**
     * 交换邻域操作
     */
    private void swapNeighbor(List<ProTask> solution) {
        if (solution.size() < 2) return;
        
        int idx1 = random.nextInt(solution.size());
        int idx2 = random.nextInt(solution.size());
        
        Collections.swap(solution, idx1, idx2);
    }
    
    /**
     * 插入邻域操作
     */
    private void insertNeighbor(List<ProTask> solution) {
        if (solution.size() < 2) return;
        
        int fromIdx = random.nextInt(solution.size());
        int toIdx = random.nextInt(solution.size());
        
        if (fromIdx != toIdx) {
            ProTask task = solution.remove(fromIdx);
            solution.add(toIdx, task);
        }
    }
    
    /**
     * 反转邻域操作
     */
    private void reverseNeighbor(List<ProTask> solution) {
        if (solution.size() < 2) return;
        
        int start = random.nextInt(solution.size());
        int end = random.nextInt(solution.size());
        
        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }
        
        // 反转子序列
        while (start < end) {
            Collections.swap(solution, start, end);
            start++;
            end--;
        }
    }
    
    /**
     * 深度复制
     */
    private List<ProTask> deepCopy(List<ProTask> original) {
        List<ProTask> copy = new ArrayList<>();
        for (ProTask task : original) {
            copy.add(deepCopyTask(task));
        }
        return copy;
    }
    
    /**
     * 深度复制任务
     */
    private ProTask deepCopyTask(ProTask task) {
        ProTask copy = new ProTask();
        copy.setTaskId(task.getTaskId());
        copy.setWorkorderId(task.getWorkorderId());
        copy.setProcessId(task.getProcessId());
        copy.setQuantity(task.getQuantity());
        copy.setStartTime(task.getStartTime());
        copy.setEndTime(task.getEndTime());
        copy.setDuration(task.getDuration());
        copy.setStatus(task.getStatus());
        return copy;
    }
}
