package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.util.DateUtils;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseGoodsSupplyService;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import com.base.modules.wms.busi.entity.BusiDayPlan;
import com.base.modules.wms.busi.service.IBusiDayPlanService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsContainerUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.base.common.constant.CommonConstant.*;

/**
 * SPS库存管理定时器，根据库存上下限生成对应的发料任务
 */
@Slf4j
@Component
public class SPSStockManageJob implements Job {
    private String parameter;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBaseGoodsTransportStorService transportStorService;
    @Autowired
    private IBaseGoodsSupplyService goodsSupplyService;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getGoodsStorTypeNo,BASE_STORETYPE_SPSFJQ);
        if (StringUtils.isNotBlank(parameter)) {
            qwBin.eq(BaseBin::getWarehouseCode,parameter);
        }
        List<BaseBin> bins = binService.list(qwBin);

        List<BusiDayPlan> dayPlans = new ArrayList<>();

        for (BaseBin bin : bins) {
            String binNo = bin.getBinNo();

            BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(bin.getWarehouseCode(),
                    null,null,BASE_STORETYPE_SPSFJQ,binNo);
            if (transportStor == null) {
                log.info("运输仓位不存在， 仓位：{}",bin.getBinNo());
                continue;
            }
            String materialCode = transportStor.getMaterialCode();
            String supplyNo = transportStor.getSupplyNo();

            BaseGoods baseGoods = wmsGoodsUtil.getGoods(materialCode);
            if (baseGoods == null){
                log.info("SPS补充计划件号不存在:"+materialCode);
                continue;
            }

            LambdaQueryWrapper<BaseGoodsTransportStor> qwTran = new LambdaQueryWrapper<>();
            qwTran.eq(BaseGoodsTransportStor::getMaterialCode,materialCode);
            qwTran.eq(BaseGoodsTransportStor::getStorTypeNo,BASE_STORETYPE_SPSFJQ);
            int count = transportStorService.count(qwTran);
            if (count > 1){
                // 有多个供应商的话就跳过，因为已经用日计划补过货了
                log.info("SPS补充计划有多个供应商的跳过:"+materialCode);
                continue;
            }

            LambdaQueryWrapper<BusiDayPlan> qwDay = new LambdaQueryWrapper<>();
            qwDay.eq(BusiDayPlan::getPlanType,PLAN_TYPE_SPSCK);
            qwDay.eq(BusiDayPlan::getPartCode,materialCode);
            qwDay.eq(BusiDayPlan::getStaCode,binNo);
            qwDay.eq(BusiDayPlan::getOrderStatus,TASK_DAYPLAN_STATUS_WWC);
            int dayCount = dayPlanService.count(qwDay);
            if (dayCount > 0){
                // 有未完成的补货计划就跳过
                log.info("SPS有未完成的补货计划:"+materialCode);
                continue;
            }

            // 先查询当前仓位库存量
            QueryWrapper<BusiStockWv> qwStock = new QueryWrapper<>();
            qwStock.select(" sum(stock_num) stock_num ");
            qwStock.eq("storage_code",binNo);
            qwStock.eq("material_code",materialCode);
            qwStock.eq("suply_code",supplyNo);
            BusiStockWv stockWv = stockWvService.getOne(qwStock, false);
            BigDecimal stockNum = stockWv != null ? stockWv.getStockNum() : BigDecimal.ZERO;

            BigDecimal maxBin = new BigDecimal(StringUtils.isNotBlank(transportStor.getMaxBin()) ? transportStor.getMaxBin() : "100");
            BigDecimal minBin = new BigDecimal(StringUtils.isNotBlank(transportStor.getMinBin()) ? transportStor.getMinBin() : "10");

            BaseGoodsSupply goodsSupply = goodsSupplyService.getByWhNoGoods(bin.getWarehouseCode(), materialCode, supplyNo);
            if (goodsSupply == null) {
                log.info("SPS供应商物料信息不存在:"+materialCode+":"+supplyNo);
                continue;
            }
            double boxNum = Double.parseDouble(StringUtils.isNotBlank(goodsSupply.getEachDBoxNum()) ? goodsSupply.getEachDBoxNum() : "1");

            if (stockNum.compareTo(minBin) > 0){
                log.info("SPS仓位库存充足"+materialCode+":"+bin.getBinNo());
                continue;
            }
            // 应补充箱数
            int bcBoxNum = (int)Math.ceil(maxBin.subtract(stockNum).intValue() / boxNum);

            // 应补充总数量
            int bcNum =(int) (bcBoxNum * boxNum);

            BusiDayPlan dayPlan = new BusiDayPlan();
            dayPlan.setWarehouseCode(bin.getWarehouseCode());
            dayPlan.setSysOrgCode("A01");
            dayPlan.setWhCusCode(bin.getWarehouseCode());
            dayPlan.setFacName("1000");
            String planId = generateCodeUtil.generateCode(TABLE_NAME_BUSI_DAY_PLAN, CODE_TYPE_PLANID);
            dayPlan.setPlanId(planId);
            dayPlan.setSupCusCode(supplyNo);
            dayPlan.setSupCusName(goodsSupply.getSupplierName());
            dayPlan.setXkGoodsNo(goodsSupply.getSupplyGoodsNo());
            dayPlan.setNum(bcNum);
            dayPlan.setPartName(goodsSupply.getMaterialName());
            dayPlan.setPartCode(materialCode);
            dayPlan.setNeedTime(new Date());
            dayPlan.setHyProxy("");
            dayPlan.setHyProxyName("");
            dayPlan.setArriTime(DateUtils.date2Str(new Date(),DateUtils.yyyyMMdd.get()));
            dayPlan.setDatee(new Date());
            dayPlan.setPlanMen("admin");
            dayPlan.setDhTime(DateUtils.date2Str(new Date(),DateUtils.hhmmss.get()));
            dayPlan.setTypeoforder(PLAN_TYPE_SPSCK);
            dayPlan.setOrderStatus(TASK_DAYPLAN_STATUS_WWC);
            dayPlan.setPlanType(PLAN_TYPE_SPSCK);
            dayPlan.setIsDel(0);
            dayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
            dayPlan.setIsEndPlan("0");
            dayPlan.setIsInvalid("0");
            dayPlan.setIsGenerate("0");
            dayPlan.setPriority("0");
            dayPlan.setClearNum(0);
            dayPlan.setRemark("SPS补充计划");
            dayPlan.setArriDate(new Date());
            dayPlan.setFaliaoDate(new Date());
            dayPlan.setTqzbDate("0");
            dayPlan.setIsRefuse("0");
            dayPlan.setProDate(new Date());
            dayPlan.setStaCode(binNo);
            dayPlan.setUnpackNum("0");

            BaseGoods goods = goodsService.getByGoodsNo(materialCode);
            if (goods != null){
                dayPlan.setRefuReas(goods.getGoodsType());
            }

            dayPlans.add(dayPlan);
        }
        dayPlanService.saveBatch(dayPlans);

        log.info(String.format(" Base-Boot 计划管理定时任务 SampleJob !  时间:" + DateUtils.getTimestamp()));
    }

}
