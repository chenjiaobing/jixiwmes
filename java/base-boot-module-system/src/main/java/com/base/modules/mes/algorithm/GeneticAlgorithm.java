package com.base.modules.mes.algorithm;

import com.base.modules.mes.domain.ProTask;
import com.base.modules.mes.domain.ProWorkorder;
import com.base.modules.mes.domain.GeneticConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 遗传算法实现
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Component
public class GeneticAlgorithm {
    
    private final Random random = new Random();
    
    /**
     * 遗传算法优化
     * @param workOrders 工单列表
     * @param config 配置参数
     * @return 最优调度方案
     */
    public List<ProTask> optimize(List<ProWorkorder> workOrders, GeneticConfig config) {
        log.info("========== 开始遗传算法优化，工单数：{}, 种群大小：{}, 迭代次数：{} ==========", 
                workOrders.size(), config.getPopulationSize(), config.getMaxGenerations());
        
        // 1. 初始化种群
        List<List<ProTask>> population = initializePopulation(workOrders, config.getPopulationSize());
        
        // 2. 进化迭代
        for (int generation = 0; generation < config.getMaxGenerations(); generation++) {
            // 2.1 计算适应度
            List<Double> fitnessScores = calculateFitness(population, config.getFitnessType());
            
            // 2.2 精英保留
            List<List<ProTask>> elites = selectElites(population, fitnessScores, config.getEliteCount());
            
            // 2.3 选择
            List<List<ProTask>> selectedParents = tournamentSelection(population, fitnessScores, config.getPopulationSize() - elites.size());
            
            // 2.4 交叉
            List<List<ProTask>> offspring = crossover(selectedParents, config.getCrossoverRate());
            
            // 2.5 变异
            mutate(offspring, config.getMutationRate());
            
            // 2.6 生成新一代
            population = new ArrayList<>(elites);
            population.addAll(offspring);
            
            // 2.7 记录最优解
            if (generation % 10 == 0) {
                double bestFitness = Collections.max(fitnessScores);
                log.info("第 {} 代，最优适应度：{}", generation, bestFitness);
            }
        }
        
        // 3. 返回最优解
        List<Double> finalFitness = calculateFitness(population, config.getFitnessType());
        int bestIndex = finalFitness.indexOf(Collections.max(finalFitness));
        
        log.info("========== 遗传算法优化完成，最优适应度：{} ==========", finalFitness.get(bestIndex));
        
        return population.get(bestIndex);
    }
    
    /**
     * 初始化种群
     */
    private List<List<ProTask>> initializePopulation(List<ProWorkorder> workOrders, int size) {
        List<List<ProTask>> population = new ArrayList<>();
        
        for (int i = 0; i < size; i++) {
            List<ProTask> chromosome = createChromosome(workOrders);
            population.add(chromosome);
        }
        
        log.info("初始化种群完成，种群大小：{}", population.size());
        return population;
    }
    
    /**
     * 创建染色体（工序序列）
     */
    private List<ProTask> createChromosome(List<ProWorkorder> workOrders) {
        List<ProTask> allTasks = new ArrayList<>();
        
        // 展开所有工单的任务
        for (ProWorkorder wo : workOrders) {
            // TODO: 根据工艺路线生成任务
            ProTask task = new ProTask();
            task.setWorkorderId(wo.getWorkorderId());
            task.setQuantity(wo.getQuantity());
            allTasks.add(task);
        }
        
        // 随机打乱顺序（基于工序优先级的启发式）
        shuffleTasks(allTasks);
        
        return allTasks;
    }
    
    /**
     * 任务洗牌（启发式规则）
     */
    private void shuffleTasks(List<ProTask> tasks) {
        // 使用 EDD (Earliest Due Date) 规则初始化部分个体
        // 增加初始种群质量
        
        // 50% 概率使用 EDD
        if (random.nextDouble() < 0.5) {
            tasks.sort(Comparator.comparing(ProTask::getEndTime));
        }
        
        // 随机交换增加多样性
        int swapCount = tasks.size() / 2;
        for (int i = 0; i < swapCount; i++) {
            int idx1 = random.nextInt(tasks.size());
            int idx2 = random.nextInt(tasks.size());
            Collections.swap(tasks, idx1, idx2);
        }
    }
    
    /**
     * 计算适应度
     */
    private List<Double> calculateFitness(List<List<ProTask>> population, String fitnessType) {
        List<Double> fitnessScores = new ArrayList<>();
        
        for (List<ProTask> chromosome : population) {
            double fitness = evaluateFitness(chromosome, fitnessType);
            fitnessScores.add(fitness);
        }
        
        return fitnessScores;
    }
    
    /**
     * 评估单个染色体适应度
     */
    private double evaluateFitness(List<ProTask> chromosome, String fitnessType) {
        switch (fitnessType) {
            case "MAKESPAN":
                return calculateMakespan(chromosome);
            case "TARDINESS":
                return calculateTotalTardiness(chromosome);
            case "UTILIZATION":
                return calculateUtilization(chromosome);
            case "SETUP":
                return calculateSetupChanges(chromosome);
            default:
                return calculateMakespan(chromosome);
        }
    }
    
    /**
     * 最小化最大完工时间（Makespan）
     */
    private double calculateMakespan(List<ProTask> chromosome) {
        if (chromosome.isEmpty()) return Double.MAX_VALUE;
        
        // 简化计算：假设所有任务串行执行
        long totalDuration = chromosome.stream()
            .mapToLong(task -> task.getDuration() != null ? task.getDuration() : 0)
            .sum();
        
        // Makespan 越小，适应度越高
        return 1.0 / (totalDuration + 1);
    }
    
    /**
     * 最小化总延期时间
     */
    private double calculateTotalTardiness(List<ProTask> chromosome) {
        double totalTardiness = 0;
        
        Calendar currentTime = Calendar.getInstance();
        
        for (ProTask task : chromosome) {
            // 计算完工时间
            currentTime.add(Calendar.MINUTE, task.getDuration() != null ? task.getDuration() : 0);
            
            // 计算延期
            if (task.getEndTime() != null) {
                long tardiness = currentTime.getTimeInMillis() - task.getEndTime().getTime();
                if (tardiness > 0) {
                    totalTardiness += tardiness;
                }
            }
        }
        
        return 1.0 / (totalTardiness + 1);
    }
    
    /**
     * 最大化设备利用率
     */
    private double calculateUtilization(List<ProTask> chromosome) {
        if (chromosome.isEmpty()) return 0;
        
        long totalBusyTime = chromosome.stream()
            .mapToLong(task -> task.getDuration() != null ? task.getDuration() : 0)
            .sum();
        
        // 假设计划周期为 7 天（分钟）
        long totalAvailableTime = 7L * 24 * 60;
        
        return (double) totalBusyTime / totalAvailableTime;
    }
    
    /**
     * 最小化换型次数
     */
    private double calculateSetupChanges(List<ProTask> chromosome) {
        if (chromosome.size() <= 1) return 0;
        
        int setupCount = 0;
        String lastProductFamily = null;
        
        for (ProTask task : chromosome) {
            String currentProductFamily = getProductFamily(task);
            
            if (lastProductFamily != null && !lastProductFamily.equals(currentProductFamily)) {
                setupCount++;
            }
            
            lastProductFamily = currentProductFamily;
        }
        
        // 换型次数越少，适应度越高
        return 1.0 / (setupCount + 1);
    }
    
    /**
     * 获取产品族（用于计算换型）
     */
    private String getProductFamily(ProTask task) {
        // TODO: 从工单或产品中获取产品族信息
        return "DEFAULT";
    }
    
    /**
     * 精英保留策略
     */
    private List<List<ProTask>> selectElites(List<List<ProTask>> population, 
                                              List<Double> fitnessScores, 
                                              int eliteCount) {
        List<List<ProTask>> elites = new ArrayList<>();
        
        // 复制最优个体
        List<Integer> sortedIndices = new ArrayList<>();
        for (int i = 0; i < fitnessScores.size(); i++) {
            sortedIndices.add(i);
        }
        sortedIndices.sort((i, j) -> Double.compare(fitnessScores.get(j), fitnessScores.get(i)));
        
        for (int i = 0; i < Math.min(eliteCount, population.size()); i++) {
            elites.add(deepCopy(population.get(sortedIndices.get(i))));
        }
        
        return elites;
    }
    
    /**
     * 锦标赛选择
     */
    private List<List<ProTask>> tournamentSelection(List<List<ProTask>> population,
                                                     List<Double> fitnessScores,
                                                     int count) {
        List<List<ProTask>> selected = new ArrayList<>();
        int tournamentSize = 3;
        
        for (int i = 0; i < count; i++) {
            // 随机选择 tournamentSize 个个体
            List<Integer> candidates = new ArrayList<>();
            for (int j = 0; j < tournamentSize; j++) {
                candidates.add(random.nextInt(population.size()));
            }
            
            // 选择适应度最高的
            int winner = candidates.get(0);
            for (int candidate : candidates) {
                if (fitnessScores.get(candidate) > fitnessScores.get(winner)) {
                    winner = candidate;
                }
            }
            
            selected.add(deepCopy(population.get(winner)));
        }
        
        return selected;
    }
    
    /**
     * 交叉操作（Order Crossover, OX）
     */
    private List<List<ProTask>> crossover(List<List<ProTask>> parents, double rate) {
        List<List<ProTask>> offspring = new ArrayList<>();
        
        for (int i = 0; i < parents.size() - 1; i += 2) {
            if (random.nextDouble() < rate) {
                List<ProTask> parent1 = parents.get(i);
                List<ProTask> parent2 = parents.get(i + 1);
                
                List<ProTask> child1 = orderCrossover(parent1, parent2);
                List<ProTask> child2 = orderCrossover(parent2, parent1);
                
                offspring.add(child1);
                offspring.add(child2);
            } else {
                offspring.add(deepCopy(parents.get(i)));
                offspring.add(deepCopy(parents.get(i + 1)));
            }
        }
        
        // 处理奇数个父代
        if (parents.size() % 2 == 1) {
            offspring.add(deepCopy(parents.get(parents.size() - 1)));
        }
        
        return offspring;
    }
    
    /**
     * 顺序交叉（OX）
     */
    private List<ProTask> orderCrossover(List<ProTask> parent1, List<ProTask> parent2) {
        int size = parent1.size();
        if (size == 0) return new ArrayList<>();
        
        // 1. 随机选择交叉区域
        int point1 = random.nextInt(size);
        int point2 = random.nextInt(size);
        int start = Math.min(point1, point2);
        int end = Math.max(point1, point2);
        
        // 2. 复制父代 1 的交叉区域
        List<ProTask> child = new ArrayList<>(Collections.nCopies(size, null));
        Set<Long> usedTaskIds = new HashSet<>();
        
        for (int i = start; i <= end; i++) {
            child.set(i, deepCopyTask(parent1.get(i)));
            usedTaskIds.add(parent1.get(i).getTaskId());
        }
        
        // 3. 按父代 2 的顺序填充剩余位置
        int childIdx = (end + 1) % size;
        for (ProTask task : parent2) {
            if (!usedTaskIds.contains(task.getTaskId())) {
                while (child.get(childIdx) != null) {
                    childIdx = (childIdx + 1) % size;
                }
                child.set(childIdx, deepCopyTask(task));
                childIdx = (childIdx + 1) % size;
            }
        }
        
        return child;
    }
    
    /**
     * 变异操作
     */
    private void mutate(List<List<ProTask>> population, double rate) {
        for (List<ProTask> chromosome : population) {
            if (random.nextDouble() < rate) {
                swapMutation(chromosome);
            }
        }
    }
    
    /**
     * 交换变异
     */
    private void swapMutation(List<ProTask> chromosome) {
        if (chromosome.size() < 2) return;
        
        int idx1 = random.nextInt(chromosome.size());
        int idx2 = random.nextInt(chromosome.size());
        
        Collections.swap(chromosome, idx1, idx2);
    }
    
    /**
     * 深度复制染色体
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
