package com.base.boot.basecloud.wms.basic.util;

import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.List;

public class LaneAllocation {
    public int[] allocatedTasks = new int[3];
    public List<Integer> unavailableLanes = new ArrayList<>(); // 存储不可用的巷道索引

    public void setAllocatedTasks(int[] tasks) {
        if (tasks.length != 3) {
            throw new IllegalArgumentException("The length of tasks should be 3.");
        }

        System.arraycopy(tasks, 0, allocatedTasks, 0, 3);
    }

    public void setLaneAvailability(List<Integer> laneIndexes, boolean available) {
        for (int laneIndex : laneIndexes) {
            if (laneIndex >= 0 && laneIndex < allocatedTasks.length) {
                if (available) {
                    // 巷道可用时，将其任务数量重置为0
                    allocatedTasks[laneIndex] = 0;
                    unavailableLanes.remove(Integer.valueOf(laneIndex)); // 更新不可用巷道列表
                } else {
                    // 巷道不可用时，将其任务数量设为负数，表示已被标记为不可用
                    allocatedTasks[laneIndex] = -1;
                    unavailableLanes.add(laneIndex); // 更新不可用巷道列表
                }
            }
        }
    }

//    public int allocateToLane() {
//        int minTaskCount = Integer.MAX_VALUE;
//        int recommendedLaneIndex = -1;
//
//        // 找到可用的巷道中未被分配任务数量最少的巷道
//        for (int i = 0; i < allocatedTasks.length; i++) {
//            if (isLaneAvailable(i) && allocatedTasks[i] < minTaskCount) {
//                minTaskCount = allocatedTasks[i];
//                recommendedLaneIndex = i;
//            }
//        }
//
//        if (recommendedLaneIndex == -1) {
//            // 如果没有可用的巷道，抛出异常
//            throw new RuntimeException("No lane is available.");
//        } else {
//            // 在未被分配任务数量最少的可用巷道中选择一个进行分配
//            allocatedTasks[recommendedLaneIndex]++;
//            return recommendedLaneIndex + 1; // 巷道索引从1开始
//        }
//    }

    public int allocateToLane(List<Integer> excludedLanes) {
        int minTaskCount = Integer.MAX_VALUE;
        int recommendedLaneIndex = -1;

        // 找到可用的巷道中未被分配任务数量最少的巷道
        for (int i = 0; i < allocatedTasks.length; i++) {
            if (!excludedLanes.contains(i) && isLaneAvailable(i) && allocatedTasks[i] < minTaskCount) {
                minTaskCount = allocatedTasks[i];
                recommendedLaneIndex = i;
            }
        }

        if (recommendedLaneIndex == -1) {
            // 如果没有可用的巷道，抛出异常
            throw new RuntimeException("No lane is available.");
        } else {
            // 在未被分配任务数量最少的可用巷道中选择一个进行分配
            allocatedTasks[recommendedLaneIndex]++;
            return recommendedLaneIndex + 1; // 巷道索引从1开始
        }
    }

    public boolean isLaneAvailable(int laneIndex) {
        return laneIndex >= 0 && laneIndex < allocatedTasks.length && allocatedTasks[laneIndex] >= 0 && allocatedTasks[laneIndex] != -1 && !unavailableLanes.contains(laneIndex);
    }

    public static void main(String[] args) {
        LaneAllocation laneAllocation = new LaneAllocation();
        //不可用的巷道
        List<Integer> unavailableLanesList = new ArrayList<>();

        unavailableLanesList.add(3-1);
        // 设置当前巷道的任务分配情况
        laneAllocation.setAllocatedTasks(new int[]{3, 3, 2});
        // 巷道分配
        int recommendedLane = 0;
        try {
            // 巷道分配
            recommendedLane = laneAllocation.allocateToLane(unavailableLanesList);
            System.out.println("Recommended lane: " + recommendedLane);
        } catch (RuntimeException e) {
            // 如果没有可用的巷道，则重新推荐一个巷道
            System.out.println("All lanes are unavailable.");
        }
        System.out.println("推荐巷道: " + recommendedLane);
    }
}
