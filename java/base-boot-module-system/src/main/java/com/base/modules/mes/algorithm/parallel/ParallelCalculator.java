package com.base.modules.mes.algorithm.parallel;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Function;

/**
 * 并行计算工具类
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Component
public class ParallelCalculator {
    
    private final ExecutorService executor;
    
    public ParallelCalculator() {
        // 创建固定大小的线程池（CPU 核心数）
        int cpuCores = Runtime.getRuntime().availableProcessors();
        this.executor = Executors.newFixedThreadPool(cpuCores);
    }
    
    /**
     * 并行计算适应度（遗传算法优化）
     * @param population 种群
     * @param fitnessFunction 适应度函数
     * @return 适应度列表
     */
    public <T> List<Double> parallelFitnessCalculation(
            List<List<T>> population,
            Function<List<T>, Double> fitnessFunction) {
        
        log.info("开始并行适应度计算，种群大小：{}", population.size());
        long startTime = System.currentTimeMillis();
        
        List<Future<Double>> futures = new ArrayList<>();
        
        try {
            // 提交所有适应度计算任务
            for (List<T> chromosome : population) {
                Future<Double> future = executor.submit(() -> 
                    fitnessFunction.apply(chromosome)
                );
                futures.add(future);
            }
            
            // 收集结果
            List<Double> fitnessScores = new ArrayList<>();
            for (Future<Double> future : futures) {
                fitnessScores.add(future.get());
            }
            
            long endTime = System.currentTimeMillis();
            log.info("并行适应度计算完成，耗时：{}ms", (endTime - startTime));
            
            return fitnessScores;
            
        } catch (InterruptedException | ExecutionException e) {
            log.error("并行适应度计算失败", e);
            throw new RuntimeException("并行计算失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 并行交叉操作（遗传算法优化）
     * @param parents 父代列表
     * @param crossoverFunction 交叉函数
     * @param crossoverRate 交叉率
     * @return 子代列表
     */
    public <T> List<List<T>> parallelCrossover(
            List<List<T>> parents,
            Function<List<T>, List<T>> crossoverFunction,
            double crossoverRate) {
        
        log.info("开始并行交叉操作，父代数：{}", parents.size());
        long startTime = System.currentTimeMillis();
        
        List<Future<List<T>>> futures = new ArrayList<>();
        
        try {
            // 两两配对进行交叉
            for (int i = 0; i < parents.size() - 1; i += 2) {
                final int idx = i;
                Future<List<T>> future = executor.submit(() -> {
                    if (Math.random() < crossoverRate) {
                        return crossoverFunction.apply(parents.get(idx));
                    } else {
                        return new ArrayList<>(parents.get(idx));
                    }
                });
                futures.add(future);
                
                // 处理配对的另一个
                if (i + 1 < parents.size()) {
                    final int idx2 = i + 1;
                    Future<List<T>> future2 = executor.submit(() -> {
                        if (Math.random() < crossoverRate) {
                            return crossoverFunction.apply(parents.get(idx2));
                        } else {
                            return new ArrayList<>(parents.get(idx2));
                        }
                    });
                    futures.add(future2);
                }
            }
            
            // 处理奇数个
            if (parents.size() % 2 == 1) {
                futures.add(CompletableFuture.completedFuture(
                    new ArrayList<>(parents.get(parents.size() - 1))
                ));
            }
            
            // 收集结果
            List<List<T>> offspring = new ArrayList<>();
            for (Future<List<T>> future : futures) {
                offspring.add(future.get());
            }
            
            long endTime = System.currentTimeMillis();
            log.info("并行交叉操作完成，耗时：{}ms", (endTime - startTime));
            
            return offspring;
            
        } catch (InterruptedException | ExecutionException e) {
            log.error("并行交叉操作失败", e);
            throw new RuntimeException("并行计算失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 并行变异操作（遗传算法优化）
     * @param population 种群
     * @param mutateFunction 变异函数
     * @param mutationRate 变异率
     */
    public <T> void parallelMutation(
            List<List<T>> population,
            Function<List<T>, List<T>> mutateFunction,
            double mutationRate) {
        
        log.info("开始并行变异操作，种群大小：{}", population.size());
        long startTime = System.currentTimeMillis();
        
        List<Future<Void>> futures = new ArrayList<>();
        
        try {
            for (List<T> chromosome : population) {
                Future<Void> future = executor.submit(() -> {
                    if (Math.random() < mutationRate) {
                        mutateFunction.apply(chromosome);
                    }
                    return null;
                });
                futures.add(future);
            }
            
            // 等待所有任务完成
            for (Future<Void> future : futures) {
                future.get();
            }
            
            long endTime = System.currentTimeMillis();
            log.info("并行变异操作完成，耗时：{}ms", (endTime - startTime));
            
        } catch (InterruptedException | ExecutionException e) {
            log.error("并行变异操作失败", e);
            throw new RuntimeException("并行计算失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 并行评估多个算法配置（参数敏感性分析）
     * @param configurations 配置列表
     * @param evaluationFunction 评估函数
     * @return 评估结果
     */
    public <T, R> List<R> parallelEvaluateConfigurations(
            List<T> configurations,
            Function<T, R> evaluationFunction) {
        
        log.info("开始并行配置评估，配置数：{}", configurations.size());
        long startTime = System.currentTimeMillis();
        
        List<Future<R>> futures = new ArrayList<>();
        
        try {
            // 提交所有配置评估任务
            for (T config : configurations) {
                Future<R> future = executor.submit(() -> 
                    evaluationFunction.apply(config)
                );
                futures.add(future);
            }
            
            // 收集结果
            List<R> results = new ArrayList<>();
            for (Future<R> future : futures) {
                results.add(future.get());
            }
            
            long endTime = System.currentTimeMillis();
            log.info("并行配置评估完成，耗时：{}ms", (endTime - startTime));
            
            return results;
            
        } catch (InterruptedException | ExecutionException e) {
            log.error("并行配置评估失败", e);
            throw new RuntimeException("并行计算失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 关闭线程池
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
