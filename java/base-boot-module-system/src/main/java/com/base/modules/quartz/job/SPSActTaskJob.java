package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsBindingAgvService;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import com.base.modules.wms.sps.service.ISpsTaskService;
import com.base.modules.wms.sps.util.SpsToAgvUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 激活分拣任务定时器
 */
@Slf4j
@Component
public class SPSActTaskJob implements Job {
    @Autowired
    private SpsToAgvUtil spsToAgvUtil;
    @Autowired
    private ISpsBindingAgvService bindingAgvService;
    @Autowired
    private ISpsDeviceService spsDeviceService;
    @Autowired
    private ISpsTaskService spsTaskService;
    @Autowired
    private RedisUtil redisUtil;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        // 寻找一个分拣任务点亮
        String key = "wms:seqcode:SPSActTaskJob";
        if (redisUtil.hasKey(key)) {
            return;
        }else{
            //设置redis
            redisUtil.set(key,"1",10);
        }
        try {
            belongLine1("1");
            belongLine1("2");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            redisUtil.del(key);
        }
        log.info(String.format(" Base-Boot 激活分拣任务定时器  !  时间:" + DateUtils.getTimestamp()));
    }

    private void belongLine1(String belongLine){
        QueryWrapper<SpsBindingAgv> qwBinding = new QueryWrapper<>();
        qwBinding.select("agv_code,belong_line");
        qwBinding.eq("status", CommonConstant.TASK_STATUS_WWC);
        qwBinding.eq("belong_line", belongLine);
        qwBinding.groupBy("agv_code,belong_line,attr1");
        qwBinding.orderByAsc("attr1,max(create_time)");
        List<SpsBindingAgv> bindingAgvs = bindingAgvService.list(qwBinding);
        if (bindingAgvs != null && !bindingAgvs.isEmpty()){
            SpsBindingAgv per = null;
            int lsat = bindingAgvs.size() - 1;
            for (int i = 0; i < bindingAgvs.size(); i++){
                SpsBindingAgv bindingAgv = bindingAgvs.get(i);
                if (per == null) {
                    List<Map<String, String>> map = spsDeviceService.getCountByAgvCode(bindingAgv.getAgvCode(),belongLine);
                    if (map == null || map.isEmpty()) {
                        String msg = spsTaskService.mspSwitch(bindingAgv.getAgvCode(), null, null, "100",null);
                        log.info("激活分拣任务,小车号:" + bindingAgv.getAgvCode()+" 线路:"+bindingAgv.getBelongLine() + " "+msg);
                    }else{
                        for (Map<String, String> stringMap : map) {
                            Object count = stringMap.get("counta");
                            String binGroup = stringMap.get("binGroup");
                            if ((Integer) count == 0){
                                String msg = spsTaskService.mspSwitch(bindingAgv.getAgvCode(), null, null, "100",binGroup);
                                log.info("激活分拣任务,小车号:" + bindingAgv.getAgvCode()+" 线路:"+binGroup + " "+msg);
                            }else{
                                log.info("当前任务无需激活分拣中数量:"+count + " 小车号:" + bindingAgv.getAgvCode()+" 线路:"+binGroup);
                            }
                        }
                    }
                }else{
                    // 前一个小车有任务才激活下一个
                    List<Map<String, String>> map = spsDeviceService.getCountByAgvCode(per.getAgvCode(),belongLine);
                    if (map != null && !map.isEmpty()){
                        for (Map<String, String> m : map) {
                            Object count1 = m.get("counta");
                            String binGroup = m.get("binGroup");
                            if ((Integer) count1 > 0 || lsat == i){
                                Integer count = spsDeviceService.getCountByAgvCodeAndBinGroup(bindingAgv.getAgvCode(),binGroup);
                                if (count == 0){
                                    String msg = spsTaskService.mspSwitch(bindingAgv.getAgvCode(), null, null, "100",binGroup);
                                    log.info("激活分拣任务,小车号:" + bindingAgv.getAgvCode()+" 线路:"+binGroup + " "+msg);
                                }else{
                                    log.info("当前任务无需激活分拣中数量:"+count + " 小车号:" + bindingAgv.getAgvCode()+" 线路:"+binGroup);
                                }
                            }else{
                                log.info("上一小车未激活不激活当前小车 小车号:" + bindingAgv.getAgvCode()+" 线路:"+bindingAgv.getBelongLine());
                            }
                        }
                    }else{
                        String msg = spsTaskService.mspSwitch(bindingAgv.getAgvCode(), null, null, "100",null);
                        log.info("激活分拣任务,小车号:" + bindingAgv.getAgvCode()+" 线路:"+bindingAgv.getBelongLine() + " "+msg);
                    }
                }
                per = bindingAgv;
            }
        }
    }
}
