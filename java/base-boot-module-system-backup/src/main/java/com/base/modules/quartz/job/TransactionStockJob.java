package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.DateUtils;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@DisallowConcurrentExecution
public class TransactionStockJob  implements Job {
    @Autowired
    private ILwPushItemService lwPushItemService;

    private String parameter;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private ISysDictService sysDictService;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" stcokjob开始时间:" + DateUtils.getTimestamp()));
        try{
            //获取数据字典中的id
            LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
            query.eq(SysDict::getDictCode, "LWSTWL");
            SysDict sysDict = sysDictService.getOne(query, false);
            if (sysDict != null) {
                LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
                query2.eq(SysDictItem::getDictId, sysDict.getId());
                query2.eq(SysDictItem::getItemValue, "islwlog");
                SysDictItem one = sysDictItemService.getOne(query2);
                lwPushItemService.sgmvStocksf(one.getItemText());
                log.info(String.format(" stcokjob成功结束时间:" + DateUtils.getTimestamp()));
            }
        }catch (Exception e){
            e.printStackTrace();
            log.info(String.format(" stcokjob失败结束时间:" + DateUtils.getTimestamp()));

        }

    }
}
