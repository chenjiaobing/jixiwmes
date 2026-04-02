package com.base.modules.system.mes.utils;

import java.util.*;

/**
 * BOM 闭环检测工具类（基于图结构的环检测）
 * 
 * @author MES
 * @date 2026-03-28
 */
public class MapCircleUtils {

    /**
     * 图的邻接表表示
     */
    private final Map<Long, List<Long>> graph;

    /**
     * 私有构造函数，使用 createInstance() 创建实例
     */
    private MapCircleUtils() {
        this.graph = new HashMap<>();
    }

    /**
     * 创建实例
     * 
     * @return MapCircleUtils 实例
     */
    public static MapCircleUtils createInstance() {
        return new MapCircleUtils();
    }

    /**
     * 添加边（物料依赖关系）
     * 
     * @param from 父物料 ID
     * @param to   子物料 ID
     */
    public void addEdge(Long from, Long to) {
        if (from == null || to == null) {
            return;
        }
        
        graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
        
        // 确保目标节点也在图中
        graph.computeIfAbsent(to, k -> new ArrayList<>());
    }

    /**
     * 检测图中是否存在环
     * 
     * @return true-存在环，false-不存在环
     */
    public boolean hasCycle() {
        Set<Long> visited = new HashSet<>();
        Set<Long> recStack = new HashSet<>();

        for (Long node : graph.keySet()) {
            if (!visited.contains(node)) {
                if (hasCycleUtil(node, visited, recStack)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * DFS 检测环的工具方法
     * 
     * @param node     当前节点
     * @param visited  已访问节点集合
     * @param recStack 递归栈中的节点集合
     * @return true-存在环，false-不存在环
     */
    private boolean hasCycleUtil(Long node, Set<Long> visited, Set<Long> recStack) {
        if (recStack.contains(node)) {
            return true;
        }

        if (visited.contains(node)) {
            return false;
        }

        visited.add(node);
        recStack.add(node);

        List<Long> neighbors = graph.get(node);
        if (neighbors != null) {
            for (Long neighbor : neighbors) {
                if (hasCycleUtil(neighbor, visited, recStack)) {
                    return true;
                }
            }
        }

        recStack.remove(node);
        return false;
    }

    /**
     * 清空图数据
     */
    public void clear() {
        graph.clear();
    }
}
