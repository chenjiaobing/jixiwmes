package com.base.modules.quartz.job;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.service.impl.SupplyPlanServiceImpl;
import com.base.modules.Hl.utils.EntityConverterUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.IBusiOmInfoService;
import com.base.modules.wms.busi.service.IBusiStockHisService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.impl.BusiOmServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiTaskImServiceImpl;
import com.base.modules.wms.util.StoredProcedureCallerUtil;
import com.base.modules.wms.util.WmsGenerateTaskUtil;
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
public class SupplyPlanJob implements Job {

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

    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;


    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" Base-Boot  --FJCK - DBCK2B-- 实时生成分拣出库单移库发料任务 --FJCK - DBCK2B-- SupplyPlanJob !  时间:" + DateUtils.getTimestamp()));
        try {
            this.s();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void s() throws Exception {
        log.info(" --FJCK - DBCK2B-- 实时生成分拣出库单移库发料任务 --FJCK - DBCK2B--");
        //查询需要实时补货的移库单
        LambdaQueryWrapper<BusiOm> busiOmLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiOmLambdaQueryWrapper.eq(BusiOm::getContAct, "PH2");
        busiOmLambdaQueryWrapper.eq(BusiOm::getOmType, "DBCK2B");
        busiOmLambdaQueryWrapper.eq(BusiOm::getIsGenerate, "1");
        busiOmLambdaQueryWrapper.orderByAsc(BusiOm::getCreateTime);
        List<BusiOm> list = busiOmService.list(busiOmLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                BusiOm om = list.get(i);
                List<BusiOmInfo> omInfoList = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, om.getOmNo()).list();
                log.info("补货任务 data：" + JSON.toJSONString(om));
                int planNumSum1 = omInfoList.stream().map(BusiOmInfo::getPlanNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                int genNumSum1 = omInfoList.stream().map(BusiOmInfo::getGenNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                if (planNumSum1 != genNumSum1) {
                    for (BusiOmInfo busiOmInfo : omInfoList) {
                        //查询当前立库某物料库存
                        List<BusiStock> stockList = busiStockService.getMergeStock1(StringUtil.isNotEmpty(om.getWarehouseCode()) ? om.getWarehouseCode() : "A0000001",
                                busiOmInfo.getMaterialCode(), null, "K", "300", null, "O00000000001487", null);
                        stockList = stockList.stream().filter(item -> item.getUseableNum().intValue() >= busiOmInfo.getPlanNum().intValue()).collect(Collectors.toList());
                        if (CollectionUtil.isNotEmpty(stockList)) {
                            boolean generateFaliaobyOmBol = wmsGenerateTaskUtil.generateFaliaobyOm(om.getOmNo());
                            log.info("移库补货单 生成发料任务结果：" + generateFaliaobyOmBol);
                        } else {
                            log.info(om.getLinkNo() + ":" + busiOmInfo.getMaterialCode() + "立库暂无库存:" + LocalDateTime.now());
                        }
                    }
                }
            }
        }

    }
}
