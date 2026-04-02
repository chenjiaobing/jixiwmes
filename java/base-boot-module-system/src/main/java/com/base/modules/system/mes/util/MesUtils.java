package com.base.modules.system.mes.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;

import java.text.DecimalFormat;
import java.util.Date;

/**
 * MES 工具类
 * 
 * @author jixiwmes
 * @date 2026-03-28
 */
public class MesUtils {

    /**
     * 生成工单编码规则
     * 格式：WO + 年月日 + 4 位序列号
     * 示例：WO202603280001
     * 
     * @param sequence 序列号
     * @return 工单编码
     */
    public static String generateWorkorderCode(int sequence) {
        String dateStr = DateUtil.format(new Date(), "yyyyMMdd");
        DecimalFormat df = new DecimalFormat("0000");
        return "WO" + dateStr + df.format(sequence);
    }

    /**
     * 生成任务编码
     * 格式：TASK + 工单编码 + 工序序号
     * 
     * @param workorderCode 工单编码
     * @param processSeq 工序序号
     * @return 任务编码
     */
    public static String generateTaskCode(String workorderCode, int processSeq) {
        if (StrUtil.isBlank(workorderCode)) {
            return null;
        }
        return "TASK" + workorderCode + String.format("%02d", processSeq);
    }

    /**
     * 计算生产时长（分钟）
     * 
     * @param quantity 数量
     * @param unitTime 单位产品时间（分钟）
     * @param setupTime 准备时间（分钟）
     * @return 总生产时长（分钟）
     */
    public static int calculateProductionTime(double quantity, double unitTime, int setupTime) {
        return (int) Math.ceil(quantity * unitTime) + setupTime;
    }

    /**
     * 判断工单状态是否可编辑
     * 
     * @param status 工单状态
     * @return true-可编辑，false-不可编辑
     */
    public static boolean isWorkorderEditable(String status) {
        return "PREPARE".equals(status) || "CANCELLED".equals(status);
    }

    /**
     * 判断工单状态是否可执行
     * 
     * @param status 工单状态
     * @return true-可执行，false-不可执行
     */
    public static boolean isWorkorderExecutable(String status) {
        return "CONFIRMED".equals(status) || "RUNNING".equals(status);
    }

    /**
     * 判断工单是否已完成
     * 
     * @param status 工单状态
     * @return true-已完成，false-未完成
     */
    public static boolean isWorkorderFinished(String status) {
        return "FINISHED".equals(status);
    }

    /**
     * 计算完成率
     * 
     * @param produced 已完成数量
     * @param total 总数量
     * @return 完成率（0-100）
     */
    public static double calculateProgress(double produced, double total) {
        if (total <= 0) {
            return 0;
        }
        return Math.min(100.0, (produced / total) * 100);
    }

    /**
     * 格式化进度百分比
     * 
     * @param progress 进度值（0-100）
     * @return 格式化后的字符串（如：85.5%）
     */
    public static String formatProgress(double progress) {
        DecimalFormat df = new DecimalFormat("0.0");
        return df.format(progress) + "%";
    }

    /**
     * 获取状态描述
     * 
     * @param statusCode 状态编码
     * @return 状态描述
     */
    public static String getStatusDescription(String statusCode) {
        switch (statusCode) {
            case "PREPARE":
                return "准备";
            case "CONFIRMED":
                return "已确认";
            case "RUNNING":
                return "生产中";
            case "FINISHED":
                return "已完成";
            case "CANCELLED":
                return "已取消";
            default:
                return "未知";
        }
    }
}
