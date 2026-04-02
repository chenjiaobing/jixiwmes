package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.*;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Description: 日计划
 * @Author: base-boot
 * @Date:   2022-04-26
 * @Version: V1.0
 */
public interface IBusiDayPlanService extends IService<BusiDayPlan> {

    void generateOmByDayPlan(HttpServletRequest request, BusiDayPlan busiDayPlan,String bcid);

    void generateOmByDayPlan2(HttpServletRequest request, BusiDayPlan busiDayPlan,String bcid);

    void cancelPlan(String id, Integer cancelNum);
    String cancelOmInfo(List<BusiOmInfo> omInfos, BigDecimal big, String workNo, BusiDayPlan plan, String storTypeNo);
    BigDecimal checkCancelOmInfo(List<BusiOmInfo> omInfos, BigDecimal big, String storTypeNo);

    void updateDayPlanStatus(String taskNo);

    Map<String, String> getStatusTotal(String auth);

    Map<String, String> getStatusTotal2(String auth);

    void saveMain(BusiDayPlan busiDayPlan, List<BusiOmInfo> busiOmInfoList);

    List<BusiDayPlan> getByBcNo(String bcNo, String goodsNo);

    List<BusiDayPlan> getSfzList();

    // ==================== 销售计划驱动的新增方法 ====================

    /**
     * 根据销售计划生成生产排程
     * @param salesPlanNo 销售计划号
     * @param scheduleType 排程类型 (MONTHLY/WEEKLY/DAILY)
     * @return 生成的排程列表
     */
    List<BusiDayPlan> generateScheduleFromSalesPlan(String salesPlanNo, String scheduleType);

    /**
     * 执行 MRP 运算
     * @param dayPlanId 日计划 ID
     * @return MRP 运算结果
     */
    com.base.modules.wms.busi.util.MRPResult executeMRP(String dayPlanId);

    /**
     * 下达排程
     * @param dayPlanId 日计划 ID
     * @return 结果
     */
    void releaseSchedule(String dayPlanId);
}
