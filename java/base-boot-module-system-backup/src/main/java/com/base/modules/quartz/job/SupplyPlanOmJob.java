package com.base.modules.quartz.job;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.utils.EntityConverterUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiOmInfoService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.impl.BusiOmServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiTaskImServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant2022.TASK_TYPE_XIAJIA;

/**
 * 计划管理定时任务，查询所有未上线计划，根据生产时间提前时间确定上线任务触发时间
 */
@Slf4j
@Component
public class SupplyPlanOmJob implements Job {

    @Autowired
    private BusiTaskImServiceImpl busiTaskImService;

    @Autowired
    private IBusiOmInfoService busiOmInfoService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private BusiOmServiceImpl busiOmService;

    @Autowired
    private EntityConverterUtil entityConverterUtil;


    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" Base-Boot  --FJCK-- 定时器实时生成分拣出库单 --FJCK-- SupplyPlanOmJob !  时间:" + DateUtils.getTimestamp()));
        try {
            this.generateOm();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void generateOm() throws Exception {
        log.info(" --FJCK-- 定时器实时生成分拣出库单 --FJCK--");
        LambdaQueryWrapper<BusiOm> busiOmLambdaQueryWrapper = new LambdaQueryWrapper<>();
//        busiOmLambdaQueryWrapper.likeRight(BusiOm::getOmType, "FJCK");
        busiOmLambdaQueryWrapper.eq(BusiOm::getOmType, "FJCK");
        busiOmLambdaQueryWrapper.eq(BusiOm::getIsGenerate, "1");
        busiOmLambdaQueryWrapper.eq(BusiOm::getStatus, "未完成");
        List<BusiOm> list = busiOmService.list(busiOmLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                BusiOm om = list.get(i);
                List<BusiOmInfo> list1 = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, om.getOmNo()).list();
                int planNumSum1 = list1.stream().map(BusiOmInfo::getPlanNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                int genNumSum1 = list1.stream().map(BusiOmInfo::getGenNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                System.out.println(planNumSum1 - genNumSum1);
                if (planNumSum1 != genNumSum1) {
                    Result<?> faliaoResult = entityConverterUtil.faliaoResult(om.getOmNo());
                    log.info("移库补货单 生成发料任务结果：" + JSON.toJSONString(faliaoResult));
                    //小品规出库才下架，倍速链暂时也自动下架
                    if ("FJCK".equals(om.getOmType()) || "FJCK2".equals(om.getOmType())) {
                        List<BusiOmInfo> list2 = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, om.getOmNo()).list();
                        for (int j = 0; j < list2.size(); j++) {
                            BusiOmInfo busiOmInfo = list2.get(j);
                            //下架
                            LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, om.getOmNo());
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, "faliao");
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
                            taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiOmInfo.getMaterialCode());
                            taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkLineItemNo, busiOmInfo.getLineItemNo());
                            List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
                            log.info("定时下架任务查询：" + om.getOmNo() + ":" + busiOmInfo.getMaterialCode() + ":" + "下架任务条数 循环数：" + busiImList.size());
                            if (CollectionUtil.isNotEmpty(busiImList)) {
                                for (BusiTaskIm busiTaskIm : busiImList) {
                                    //执行下架
                                    ApiEntity apiEntity = new ApiEntity();
                                    apiEntity.setQuery01(busiTaskIm.getLinkNo());
                                    apiEntity.setQuery02(busiTaskIm.getSupplierCode());
                                    apiEntity.setQuery03(busiTaskIm.getSupplierName());
                                    apiEntity.setQuery04(busiTaskIm.getMaterialCode());
                                    apiEntity.setQuery05(busiTaskIm.getMaterialName());
                                    apiEntity.setQuery06(busiTaskIm.getSourceStorage());
                                    apiEntity.setQuery07(String.valueOf(busiTaskIm.getTaskNum()));
                                    apiEntity.setQuery08(busiTaskIm.getTaskUnit());
                                    apiEntity.setQuery10(busiTaskIm.getImBatchNo());
                                    apiEntity.setQuery30("确认");
                                    apiEntity.setListType(TASK_TYPE_XIAJIA);
                                    apiEntity.setQuery11(busiTaskIm.getStackNo());
                                    Result<?> xiajiaResult = entityConverterUtil.xiajia2(apiEntity);
                                    log.info("定时执行下架任务：" + om.getOmNo() + busiTaskIm.getStackNo() + ":" + busiOmInfo.getMaterialCode() + ":" + busiOmInfo.getLineItemNo() + "：下架结果：" + JSON.toJSONString(xiajiaResult));
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
