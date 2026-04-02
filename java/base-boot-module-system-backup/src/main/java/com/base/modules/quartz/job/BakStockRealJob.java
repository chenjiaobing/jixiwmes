package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.DateUtils;
/*import com.base.modules.wms.base.entity.BaseBom;
import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseBomChildrenService;
import com.base.modules.wms.base.service.IBaseBomService;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import com.base.modules.wms.busi.entity.BusiPlan;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiImService;
import com.base.modules.wms.busi.service.IBusiPlanService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;*/
import com.base.modules.wms.busi.entity.BusiStockHis;
import com.base.modules.wms.busi.service.IBusiStockHisService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.util.StoredProcedureCallerUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 计划管理定时任务，查询所有未上线计划，根据生产时间提前时间确定上线任务触发时间
 */
@Slf4j
@Component
public class BakStockRealJob implements Job {

    @Autowired
    private StoredProcedureCallerUtil storedProcedureCallerUtil;
    @Autowired
    private IBusiStockHisService stockHisService;
    @Autowired
    private IBusiStockService stockService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" Base-Boot 库存结转定时任务开始 SampleJob !  时间:" + DateUtils.getTimestamp()));
        String toDay = DateUtils.getDataString(DateUtils.date_sdf.get());
        int stockBegin = stockService.count();
        log.info(String.format("实时库存结转前数量:%s", stockBegin));

        LambdaQueryWrapper<BusiStockHis> qwStockHisBegin = new LambdaQueryWrapper<>();
        qwStockHisBegin.eq(BusiStockHis::getBakDate,toDay);
        int stockHisBegin = stockHisService.count(qwStockHisBegin);
        log.info(String.format("库存备份结转前数量:%s", stockHisBegin));

        storedProcedureCallerUtil.callerBakStockReal(toDay);
        int stockAfter = stockService.count();
        log.info(String.format("实时库存结转后数量:%s", stockAfter));

        LambdaQueryWrapper<BusiStockHis> qwStockHisAfter = new LambdaQueryWrapper<>();
        qwStockHisAfter.eq(BusiStockHis::getBakDate,toDay);
        int stockHisAfter = stockHisService.count(qwStockHisAfter);
        log.info(String.format("库存备份结转后数量:%s", stockHisAfter));

        log.info(String.format(" Base-Boot 库存结转定时任务结束 SampleJob !  时间:" + DateUtils.getTimestamp()));
    }
}
