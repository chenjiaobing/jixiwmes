package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.wms.base.entity.BaseAuthMana;
import com.base.modules.wms.base.service.IBaseAuthManaService;
import com.base.modules.wms.cont.service.IContYjRuleService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.List;

/**
 * 授权人管理定时任务，检查授权人到期 发起工作流审批
 */
@Slf4j
@Component
public class AuthManaJob implements Job {
    @Autowired
    private IBaseAuthManaService authManaService;
    @Autowired
    private IContYjRuleService contYjRuleService;
    @Autowired
    private IActBusinessService actBusinessService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        LambdaQueryWrapper<BaseAuthMana> qwMana = new LambdaQueryWrapper<>();
        qwMana.and(q -> {
            q.eq(BaseAuthMana::getActStatus, CommonConstant.ACT_STATUS_SPTG)
                    .or()
                    .isNull(BaseAuthMana::getActStatus);
        });
        List<BaseAuthMana> authManas = authManaService.list(qwMana);

        for (BaseAuthMana authMana : authManas) {
            long endTime = authMana.getAuthExpi().getTime();
            long nowTime = Calendar.getInstance().getTimeInMillis();

            if (endTime >= nowTime){
                // 发起预警  启动工作流
                actBusinessService.startAct(CommonConstant.ACT_LC_KEY_SQRGL,CommonConstant.TABLE_NAME_BASE_AUTH_MANA,authMana.getId(),0,null);
            }
        }

        log.info(String.format(" Base-Boot 授权人预警定时任务 SampleJob !  时间:" + DateUtils.getTimestamp()));
    }
}
