package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseBom;
import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.IBusiOmInfoService;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiPlanService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * 计划管理定时任务，查询所有未上线计划，根据生产时间提前时间确定上线任务触发时间
 */
@Slf4j
@Component
public class PlanManageJob implements Job {
    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private IBusiStockService stockService;

     @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseBinService binService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        planManageStart();
        log.info(String.format(" Base-Boot 计划管理定时任务  !  时间:" + DateUtils.getTimestamp()));
    }

    public void planManageStart(){

        LambdaQueryWrapper<BusiPlan> qwPlan = new LambdaQueryWrapper<>();
        qwPlan.eq(BusiPlan::getStatus,"已上线");
        qwPlan.lt(BusiPlan::getPlanTime,new Date());
        qwPlan.orderByAsc(BusiPlan::getPlanTime);
//        qwPlan.apply("plan_num > cxxh_num");
        List<BusiPlan> plans = planService.list(qwPlan);

        int i = 0;
        for (BusiPlan plan : plans) {
            // 只操作最后一个，前面的置为已上线
            if (i < plans.size() - 1) {
                i++;
//                plan.setStatus(TASK_DAYPLAN_STATUS_YWC);
//                planService.updateById(plan);
                continue;
            }

            long time = plan.getPlanTime().getTime();
            long beforePlanDate = Integer.parseInt(StringUtils.isNotBlank(plan.getBeforePlanDate()) ? plan.getBeforePlanDate() : "0");

            // 生产时间减提前准备时间为触发时间
            long beforeTime = time - beforePlanDate * 60 * 1000;
            long nowTime = Calendar.getInstance().getTimeInMillis();
            if (nowTime >= time){

                String vsnCode = plan.getVsnCode(); // bom
                //                BigDecimal planNum = plan.getPlanNum();
                BigDecimal planNum = plan.getTheNum();
                if (planNum.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal big = new BigDecimal(plan.getAttr5() != null ? plan.getAttr5() : "0");
                    plan.setAttr5(planNum.intValue()+"");
                    int attr4 = 0;
                    if (StringUtils.isNotBlank(plan.getAttr4())){
                        attr4 = Integer.parseInt(plan.getAttr4());
                    }
                    attr4 += planNum.intValue();
                    plan.setAttr4(attr4+"");
                }
                plan.setTheNum(BigDecimal.ZERO);
                planService.updateById(plan);
                BaseBom bom = wmsGoodsUtil.getBOM(plan.getMesNo(),vsnCode);
                if (bom != null) {
                    String mesNo = plan.getMesNo();
                    LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
                    qwOm.eq(BusiOm::getLinkNo,mesNo);
                    BusiOm om = omService.getOne(qwOm,false);
                    if (om != null) {
                        generateShangxianByOm(om,planNum,plan);
                    }else{
                        if (planNum.compareTo(BigDecimal.ZERO) == 0) {
                            return;
                        }
                        String seq = bom.getSeq();
                        List<BaseBomChildren> childrens = wmsGoodsUtil.getBOMChildren(seq);
                        boolean flag = true;
                        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, "sxck");
                        om = new BusiOm();
                        List<BusiOmInfo> omInfos = new ArrayList<>();
                        om.setOmNo(code);
                        om.setPlanNo(plan.getPlanNo());
                        om.setPlanId(plan.getPlanNo());
                        om.setEndTime(plan.getPlanTime());
                        om.setPlanTime(plan.getPlanTime());
                        om.setPlanUser(plan.getPlanUser());
                        om.setRemark("上线出库");
                        om.setStatus(TASK_DAYPLAN_STATUS_WWC);
                        om.setOmType("sxck");
                        om.setPriority("0");
                        om.setWarehouseCode(plan.getWarehouseCode());
                        om.setLinkNo(plan.getMesNo());
                        om.setLinkType("sxck");
                        om.setFileId("");
                        om.setPrintNum(0);
                        om.setIsGenerate(BUSI_DEFAULT_STATUS_1);
                        om.setOutmType("主机厂");

                        // 合并相同物料相同工位的 bom
                        Map<String, List<BaseBomChildren>> listMap = childrens.stream().collect(Collectors.groupingBy(item -> item.getSonNo1() + item.getVspvb(), Collectors.toList()));
                        for (Map.Entry<String, List<BaseBomChildren>> entry : listMap.entrySet()) {
                            List<BaseBomChildren> childrens1 = entry.getValue();
                            int sum = childrens1.stream().mapToInt(item -> Integer.parseInt(item.getBomNum())).sum();
                            BaseBomChildren children = childrens1.get(0);
                            children.setBomNum(sum+"");
                            // 线边工位为空的是领用件直接跳过
                            if (StringUtils.isBlank(children.getVspvb())){
                                continue;
                            }
                            // 当前生产排序需要的子件数量
                            String bomNum = children.getBomNum();
                            BigDecimal big = planNum.multiply(new BigDecimal(bomNum));

                            BusiOmInfo omInfo = new BusiOmInfo();
                            omInfo.setOmNo(code);
                            omInfo.setMaterialCode(children.getSonNo1());
                            omInfo.setMaterialName(children.getGoodsZhName());
                            omInfo.setPlanNum(big);
                            omInfo.setUnit(children.getUnit());
                            omInfo.setCompleteNum(BigDecimal.ZERO);
                            omInfo.setClearNum(new BigDecimal("0"));
                            omInfo.setStatus(TASK_DAYPLAN_STATUS_WWC);
                            omInfo.setRemark("上线出库");
                            omInfo.setSupplierCode(children.getZjSupplyNo());
                            omInfo.setSupplierName(children.getZjSupply());
                            omInfo.setAttr2(children.getVspvb());
                            omInfo.setAttr3(bomNum);
                            omInfo.setIsGenerate(BUSI_DEFAULT_STATUS_1);

                            omInfos.add(omInfo);

                        }
                        omService.saveMain(om,omInfos);

                        generateShangxianByOm(om,BigDecimal.ZERO,plan);
                    }

                }else{
                    log.info("上线计划定时器==》》vsn 不存在：{}",vsnCode);
                }

            }

        }


    }

    public void generateShangxianByOm(BusiOm om,BigDecimal planNum,BusiPlan plan){
        LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
        qwOmInfo.eq(BusiOmInfo::getOmNo,om.getOmNo());
        qwOmInfo.orderByAsc(BusiOmInfo::getAttr2);
        List<BusiOmInfo> omInfos = omInfoService.list(qwOmInfo);
        boolean flag = true;
        String[] sortNameArr = {"imBatchNo","stockNum","storageCode","updateTime"};
        boolean[] isAscArr = {true,true,true,true};


        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getGoodsStorTypeNo,BASE_STORETYPE_XIANBIAN);
        List<BaseBin> bins = binService.list(qwBin);
        Map<String, List<BaseBin>> binMap = bins.stream().collect(Collectors.groupingBy(item -> StringUtil.replaceLR(item.getBinNo()), Collectors.toList()));

        for (BusiOmInfo omInfo : omInfos) {

            if (planNum.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal big = new BigDecimal(omInfo.getAttr3()).multiply(planNum);
                omInfo.setPlanNum(omInfo.getPlanNum().add(big));
                omInfo.setStatus(TASK_DAYPLAN_STATUS_WWC);
                omInfoService.updateById(omInfo);
            }

            if (TASK_DAYPLAN_STATUS_YWC.equals(omInfo.getStatus())){
                continue;
            }

            // 当前生产排序需要的子件数量
            BigDecimal big = omInfo.getPlanNum().subtract(omInfo.getCompleteNum()).subtract(omInfo.getClearNum());
            String binNo = omInfo.getAttr2();
            BigDecimal completeNum = omInfo.getCompleteNum();

            BigDecimal big1 = big;
            synchronized (this) {
                // 查询到没有生成上线任务的集配区库存开始生成上线任务
                String orderBy = " ORDER BY  gms.storage_code ASC ";
                List<BusiStock> stocks = stockService.getListByStorTypeNo(omInfo.getMaterialCode(),omInfo.getSupplierCode(),BASE_STORETYPE_JIPEI,orderBy);
                // 进行排序
                if (stocks != null && stocks.size() > 0) {
                    ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(BASE_STORETYPE_JIPEI, om.getWarehouseCode());
                    ListUtils.movingType(stocks,confStockTye1,sortNameArr,isAscArr);
                    for (BusiStock stock : stocks) {
                        BusiTaskIm taskIm = wmsGenerateTaskUtil.generateShangxian(stock,binNo,plan.getMesNo(),omInfo,binMap);
                        if (taskIm == null) {
                            continue;
                        }

                        if (stock.getStockNum().compareTo(big1) >= 0){
                            completeNum = completeNum.add(big1);
                            big1 = BigDecimal.ZERO;
                            log.info("上线计划定时器==》》vsn 生成上线任务：{}, 操作人：{}, 上线工位：{}",taskIm.getTaskNo(),taskIm.getOperUser(),binNo);
                            break;
                        }else{
                            big1 = big1.subtract(stock.getStockNum());
                            completeNum = completeNum.add(stock.getStockNum());
                        }

                        log.info("上线计划定时器==》》vsn 生成上线任务：{}, 操作人：{}, 上线工位：{}",taskIm.getTaskNo(),taskIm.getOperUser(),binNo);
                    }
                }
            }
            omInfo.setCompleteNum(completeNum);
            if (completeNum.compareTo(omInfo.getPlanNum()) < 0) {
                flag = false;
            }else{
                omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
            }
            omInfoService.updateById(omInfo);
        }
        if (flag) {
            plan.setStatus(TASK_DAYPLAN_STATUS_YWC);
            om.setStatus(TASK_DAYPLAN_STATUS_YWC);
            omService.updateById(om);
            planService.updateById(plan);
        }
    }

}
