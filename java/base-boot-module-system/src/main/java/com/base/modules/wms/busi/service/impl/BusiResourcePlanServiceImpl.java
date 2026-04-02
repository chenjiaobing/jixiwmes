package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.entity.BaseWorkTime;
import com.base.modules.wms.busi.entity.BusiResourcePlan;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.mapper.BusiResourcePlanMapper;
import com.base.modules.wms.busi.service.IBusiResourcePlanService;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import com.base.modules.wms.util.WmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 资源计划表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
@Slf4j
public class BusiResourcePlanServiceImpl extends ServiceImpl<BusiResourcePlanMapper, BusiResourcePlan> implements IBusiResourcePlanService {

    @Autowired
    private BusiResourcePlanMapper resourcePlanMapper;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    // 生成盛具资源计划表

    @Override
    public void generateStackPlan(BusiTaskIm taskIm){

        log.info("开始生成盛具资源计划表");
        BigDecimal planNum = taskIm.getTaskNum();
        String tarType = taskIm.getTarType();
         BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(),taskIm.getMaterialCode(),taskIm.getSupplierCode(),tarType);
        if(transportStor == null){
            throw new JeecgBootException(String.format("S015(01):未找到物料运输盛具：%s", tarType));
        }
        String transportType = transportStor.getTransportName1();
        String transportNum11 = StringUtils.isNotBlank(transportStor.getTransportNum1()) ? transportStor.getTransportNum1() : "1";
        BigDecimal transportNum1 = new BigDecimal(transportNum11);
        log.info("生成盛具计划数据开始==>>物料对应装运信息：{}",transportStor);
        BigDecimal divide = planNum.divide(transportNum1,BigDecimal.ROUND_UP, RoundingMode.UP);
        BusiResourcePlan resourcePlan = new BusiResourcePlan();
        resourcePlan.setAttr1(CommonConstant.RESOURCE_TYPE_SJ);
        resourcePlan.setResourceType(transportType);
        resourcePlan.setBeginTime(taskIm.getReqTime());
        resourcePlan.setPlanNum(divide);
        resourcePlan.setLinkNo(taskIm.getLinkNo());
        resourcePlan.setLinkType(taskIm.getLinkType());
        resourcePlan.setLinkLineItemNo(taskIm.getLineItemNo());
        resourcePlan.setStatus(TASK_RESOUCE_PLAN_STATUS_JHZ);
        resourcePlanMapper.insert(resourcePlan);
        log.info("生成盛具计划数据结束");
        // 生成盛具计划数据结束
    }
    // 生成工时资源计划表

    @Override
    public void generateWorkPlan(BusiTaskIm taskIm){
        // 生成工时计划开始
        log.info("生成工时计划开始");
        // 入库行项目号
        BigDecimal planNum = taskIm.getTaskNum();
        String materialCode = taskIm.getMaterialCode();
          BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
        if (goods == null) {
            log.info("物料主数据不存在:{}",materialCode);
            return;
        }
        String goodsType = goods.getGoodsType();
        String warehouseCode = goods.getWarehouseCode();

        BaseWorkTime workTime = wmsRedisUtil.queryWorkTime(materialCode, goodsType, taskIm.getTaskType());
        if (workTime == null) {
            log.info("未找到对应工时配置，物料类型：{},操作类型:{}",goodsType,taskIm.getTaskType());
            return;
        }
        log.info("任务总数量:{}",planNum);
        // 每工时能做的基础数量
        BigDecimal hourNum = workTime.getStandardHour();
        // 根据计划数量计算工时数量
        BigDecimal divide = planNum.divide(hourNum,BigDecimal.ROUND_CEILING, RoundingMode.DOWN);
        String defaultUnit = wmsBuisUtil.getDefaultUnit(warehouseCode);
        long time = WmsUtil.computeWorkHours(defaultUnit,divide);
        // 操作类型
        String flowType = workTime.getFlowType();
        BusiResourcePlan resourcePlan = new BusiResourcePlan();
        resourcePlan.setAttr1(CommonConstant.RESOURCE_TYPE_GS);
        resourcePlan.setResourceType(flowType);
        resourcePlan.setBeginTime(taskIm.getReqTime());
        resourcePlan.setEndTime(new Date(taskIm.getReqTime().getTime() + time));
        resourcePlan.setPlanNum(divide);
        resourcePlan.setLinkNo(taskIm.getLinkNo());
        resourcePlan.setLinkType(taskIm.getLinkType());
        resourcePlan.setLinkLineItemNo(taskIm.getLineItemNo());
        resourcePlan.setStatus(TASK_RESOUCE_PLAN_STATUS_JHZ);
        resourcePlanMapper.insert(resourcePlan);
        // 生成工时计划结束
        log.info("生成工时计划结束");
    }


    // 生成仓位资源计划表

    @Override
    public void generateBinPlan(BusiTaskIm taskIm){
        // 生成仓位资源计划表
        log.info("生成仓位资源计划开始");
        String tarType = taskIm.getTarType();
        BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(),taskIm.getMaterialCode(),taskIm.getSupplierCode(),tarType);
        if (transportStor == null){
            log.info("仓位资源计划生成错误！！");
            return;
        }
        // 盛具类型
        String transportName1 = transportStor.getTransportName1();
         String linkNo = taskIm.getLinkNo();

        QueryWrapper<BusiResourcePlan> qw2 = new QueryWrapper<>();
        qw2.select("sum(plan_num) plan_num");
        qw2.eq("resource_type",transportName1);
        qw2.eq("link_no",linkNo);
        BusiResourcePlan plan = resourcePlanMapper.selectOne(qw2);
        BigDecimal num = BigDecimal.ZERO;
        if (plan != null){
            num = plan.getPlanNum();
        }

        // 操作类型
        BusiResourcePlan resourcePlan = new BusiResourcePlan();
        resourcePlan.setAttr1(CommonConstant.RESOURCE_TYPE_CW);
        resourcePlan.setResourceType(taskIm.getTarType());
        resourcePlan.setBeginTime(taskIm.getReqTime());
        resourcePlan.setPlanNum(num);
        resourcePlan.setLinkNo(taskIm.getLinkNo());
        resourcePlan.setLinkType(tarType);
        resourcePlan.setLinkLineItemNo(taskIm.getLineItemNo());
        resourcePlan.setStatus(TASK_RESOUCE_PLAN_STATUS_JHZ);
        resourcePlanMapper.insert(resourcePlan);
        // 生成工时计划结束
        log.info("生成仓位资源计划结束");
    }

    // 生成仓位资源计划表

    @Override
    public void changeResourcePalnStatus(BusiTaskIm taskIm){
        // 生成仓位资源计划表
        log.info("更新仓位资源计划开始");

        String linkNo = taskIm.getLinkNo();
        String linkLineItemNo = taskIm.getLinkLineItemNo();

        QueryWrapper<BusiResourcePlan> qw2 = new QueryWrapper<>();
         qw2.eq("link_no",linkNo);
         qw2.eq("link_Line_Item_No",linkLineItemNo);
         qw2.eq("status",TASK_RESOUCE_PLAN_STATUS_JHZ);
        List<BusiResourcePlan> busiResourcePlans = resourcePlanMapper.selectList(qw2);
        for (BusiResourcePlan busiResourcePlan : busiResourcePlans) {
            busiResourcePlan.setStatus(TASK_RESOUCE_PLAN_STATUS_YWC);
            resourcePlanMapper.updateById(busiResourcePlan);
        }

        log.info("更新仓位资源计划结束");
    }

    @Override
    public void deleteByImNo(String imNo) {
        resourcePlanMapper.deleteByImNo(imNo,null);
    }
    @Override
    public void deleteByImNo(String imNo,String lineItemNo) {
        resourcePlanMapper.deleteByImNo(imNo,lineItemNo);
    }

    @Override
    public List<BusiResourcePlan> getFanbaoResPlan(String linkNo, String linkType,String resourceType,String storageArea) {
        return resourcePlanMapper.getFanbaoResPlan(linkNo,linkType,resourceType,storageArea);
    }
    @Override
    public List<BusiResourcePlan> getFanbaoResPlan1(String linkNo, String linkType,String resourceType,String storageArea) {
        return resourcePlanMapper.getFanbaoResPlan1(linkNo,linkType,resourceType,storageArea);
    }

    @Override
    public List<BusiResourcePlan> getFanbaoResPlan2(String linkNo, String linkType) {
        return resourcePlanMapper.getFanbaoResPlan2(linkNo,linkType);
    }

    @Override
    public List<BusiResourcePlan> getPlanByLinkNo(String linkNo, String userNO, String resType,String materialCode) {
        List<BusiResourcePlan> plans = new ArrayList<>();
        List<BusiResourcePlan> plans1 = new ArrayList<>();
        List<BusiTaskIm> fanbaos = resourcePlanMapper.getPlanByLinkNo1(linkNo, userNO, CommonConstant.TASK_TYPE_FANBAO, TASK_STATUS_WWC);
        for (BusiTaskIm fanbao : fanbaos) {
            BusiResourcePlan resourcePlan = new BusiResourcePlan();
            BigDecimal fanbaoNum = fanbao.getTaskNum();
            BigDecimal stackNum = fanbao.getCompleteNum() != null ? fanbao.getCompleteNum() : BigDecimal.ONE;

            BigDecimal planNum = fanbaoNum.divide(stackNum, BigDecimal.ROUND_UP, RoundingMode.UP);
            resourcePlan.setAttr2(fanbao.getMaterialCode());
            resourcePlan.setResourceType(fanbao.getMaterialName());
            resourcePlan.setPlanNum(planNum);
            if (StringUtils.isBlank(resType)) {
                plans.add(resourcePlan);
            }else{
                if (resType.equals(fanbao.getMaterialName())) {
                    plans.add(resourcePlan);
                }
            }

        }

        Map<String, List<BusiResourcePlan>> listMap = plans.stream().collect(Collectors.groupingBy(BusiResourcePlan::getResourceType, Collectors.toList()));
        for (Map.Entry<String, List<BusiResourcePlan>> entry : listMap.entrySet()) {
            BusiResourcePlan resourcePlan = entry.getValue().get(0);
            int sum = entry.getValue().stream().mapToInt(item -> item.getPlanNum().intValue()).sum();
            resourcePlan.setPlanNum(new BigDecimal(sum));
            plans1.add(resourcePlan);
        }

        return plans1;
    }

}
