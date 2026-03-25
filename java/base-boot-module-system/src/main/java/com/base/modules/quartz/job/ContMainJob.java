package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.wms.cont.entity.ContMain;
import com.base.modules.wms.cont.entity.ContYjRule;
import com.base.modules.wms.cont.service.IContMainService;
import com.base.modules.wms.cont.service.IContYjRuleService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 合同管理定时任务，检查合同预警 发起工作流审批
 */
@Slf4j
@Component
public class ContMainJob implements Job {
    @Autowired
    private IContMainService contMainService;
    @Autowired
    private IContYjRuleService contYjRuleService;
    @Autowired
    private IActBusinessService actBusinessService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        LambdaQueryWrapper<ContMain> qwCont = new LambdaQueryWrapper<>();
        qwCont.eq(ContMain::getActStatus, CommonConstant.ACT_STATUS_SPTG);
        List<ContMain> contMains = contMainService.list(qwCont);
        Map<String, List<ContMain>> contRuleNoMap = contMains.stream().collect(Collectors.groupingBy(ContMain::getContRuleNo, Collectors.toList()));

        for (Map.Entry<String, List<ContMain>> entry : contRuleNoMap.entrySet()) {
            String contRuleNo = entry.getKey();
            LambdaQueryWrapper<ContYjRule> qwYj = new LambdaQueryWrapper<>();
            qwYj.eq(ContYjRule::getContYj,contRuleNo);
            ContYjRule contYjRule = contYjRuleService.getOne(qwYj, false);
            Integer dayNum = contYjRule.getDayNum();
            for (ContMain contMain : entry.getValue()) {
                Date contDualdate = contMain.getContDualdate();
                if (contDualdate == null) {
                    continue;
                }
                Calendar cal = Calendar.getInstance();
                cal.setTime(contDualdate);
                int diff = DateUtils.dateDiff('d', cal, Calendar.getInstance());
                if (diff < dayNum){
                    // 发起预警  启动工作流
                    actBusinessService.startAct(CommonConstant.ACT_LC_KEY_HTYJ,CommonConstant.TABLE_NAME_CONT_MAIN,contMain.getId(),0,null);
                }
            }
        }

        log.info(String.format(" Base-Boot 合同预警定时任务 SampleJob !  时间:" + DateUtils.getTimestamp()));
    }
}
