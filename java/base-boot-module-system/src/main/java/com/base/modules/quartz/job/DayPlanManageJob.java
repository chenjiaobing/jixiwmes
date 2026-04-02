package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;

import com.base.modules.wms.busi.entity.BusiDayPlan;

import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.util.WmsGenerateTaskUtil;
import com.base.modules.wms.util.WmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.BUSI_DEFAULT_STATUS_0;
import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_WSC;

/**
 * 计划管理定时任务，查询所有未上线计划，根据生产时间提前时间确定上线任务触发时间
 */
@Slf4j
@Component
public class DayPlanManageJob implements Job {


    @Autowired
    private IBusiDayPlanService dayPlanService;

    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private RedissonClient redissonClient;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        String key = CommonConstant.REDIS_WMS_GEN_DAY_PLAN;
        RLock lock = redissonClient.getLock(key);
        try {
            boolean b = lock.tryLock(0, 3600, TimeUnit.SECONDS);
            if (b) {
                LambdaQueryWrapper<BusiDayPlan> qwPlan = new LambdaQueryWrapper<>();
                qwPlan.eq(BusiDayPlan::getStatus, TASK_DAYPLAN_STATUS_WSC);
                qwPlan.eq(BusiDayPlan::getIsGenerate, BUSI_DEFAULT_STATUS_0);
                qwPlan.eq(BusiDayPlan::getIsInvalid, BUSI_DEFAULT_STATUS_0);
                qwPlan.eq(BusiDayPlan::getIsRefuse, BUSI_DEFAULT_STATUS_0);
                String sql = "SELECT 1 FROM BASE_GOODS_SUPPLY a WHERE busi_day_plan.part_code = a.material_code and busi_day_plan.sup_cus_code = a.SUPPLY_NO";
                qwPlan.exists(sql);
                Page<BusiDayPlan> page = new Page<>(1, 99999);
                page = dayPlanService.page(page, qwPlan);

                List<BusiDayPlan> plans = page.getRecords();

                log.info(String.format("日计划生成发料开始:" + DateUtils.getTimestamp()));

                Map<String, List<BusiDayPlan>> listMap = plans.stream().collect(Collectors.groupingBy(item -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append(DateUtils.date2Str(item.getArriDate(), DateUtils.yyyymmddhhmmss.get()));
                    String bc = WmsUtil.getBc(item.getArriDate());
                    if ("dayTime".equals(bc)) {
                        sb.append("1");
                    } else {
                        sb.append("2");
                    }
                    return sb.toString();
                }));
                TreeMap<String, List<BusiDayPlan>> treeMap = new TreeMap<>(listMap);
                for (Map.Entry<String, List<BusiDayPlan>> entry : treeMap.entrySet()) {
                    wmsGenerateTaskUtil.generateBuisOmByDayPLanList(entry.getValue(),null);
                }

                log.info(String.format("日计划生成发料结束:" + DateUtils.getTimestamp()));
            }else {
                log.info("日计划生成发料已锁定跳过执行！");
            }
        } catch (Exception e) {
        }finally {
            if (lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }


    }
}
