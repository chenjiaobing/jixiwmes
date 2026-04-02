package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.ListUtils;
import com.base.modules.wms.util.WmsContainerUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static com.base.common.constant.CommonConstant.*;

/**
 * 计划管理定时任务，查询所有未上线计划，根据生产时间提前时间确定上线任务触发时间
 */
@Slf4j
@Component
public class TaskShangxianManageJob implements Job {
    @Autowired
    private IBusiTaskImService taskImService;
 @Autowired
  private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        String[] sortNameArr = {"imBatchNo","sourceStorage","taskNum"};
        boolean[] isAscArr = {true,true,false};
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.lt(BusiTaskIm::getWorkClassDate,new Date());
        qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_WWC);
        qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_SHANGXIAN);
        List<BusiTaskIm> taskIms = taskImService.list(qwTask);

        if (taskIms != null && taskIms.size() > 0) {
            String warehouseCode = taskIms.get(0).getWarehouseCode();
            ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(BASE_STORETYPE_JIPEI, warehouseCode);
            ListUtils.movingType(taskIms,confStockTye1,sortNameArr,isAscArr);

            for (BusiTaskIm task : taskIms) {
                // 查询当前物料最大存储类型的仓位上限
                BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(task.getWarehouseCode(),
                        task.getMaterialCode(),task.getSupplierCode(),BASE_STORETYPE_XIANBIAN);
                if (transportStor == null) {
                    log.info("上线排序计划定时器==》》vsn 未找到线边运输类型信息， 物料件号：{}",task.getMaterialCode());
                    continue;
                }
                // 当前盛具在固定仓位上可以存放的数量
                int max = transportStor.getMaxStackNum() != null ? transportStor.getMaxStackNum() : 1; // 仓位上限
                int count = wmsContainerUtil.getCountUse(task.getTarStorage(),task.getMaterialCode(),task.getWarehouseCode());
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getTaskType,TASK_TYPE_SHANGXIAN);
                qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_DSX);
                qwTaskIm.eq(BusiTaskIm::getMaterialCode,task.getMaterialCode());
                qwTaskIm.eq(BusiTaskIm::getTarStorage,task.getTarStorage());
                int count1 = taskImService.count(qwTaskIm);
                int maxBin = max - count - count1;
                if (maxBin > 0){
                    task.setTaskStatus(CommonConstant.TASK_STATUS_DSX);
                    taskImService.updateById(task);
                    log.info("上线计划定时器==》》vsn 生成上线任务：{}, 操作人：{}, 上线工位：{}",task.getTaskNo(),task.getOperUser(),task.getTarStorage());
                }
            }
        }
        log.info(String.format(" Base-Boot 计划管理定时任务 SampleJob !  时间:" + DateUtils.getTimestamp()));
    }
}
