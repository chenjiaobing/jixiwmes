package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseBom;
import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.entity.vo.SpsPlanReport;
import com.base.modules.wms.busi.mapper.BusiPlanMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.base.modules.wms.util.*;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 计划管理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class BusiPlanServiceImpl extends ServiceImpl<BusiPlanMapper, BusiPlan> implements IBusiPlanService {

    @Autowired
    private IBusiPlanService busiPlanService;
    @Autowired
    private IBaseBomService baseBomService;
    @Autowired
    private IBaseBomChildrenService baseBomChildrenService;

    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiWorkService busiWorkService;
    @Autowired
    private IBusiWorkInfoService busiWorkInfoService;

    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private BusiPlanMapper planMapper;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBusiMesJoinEpcService mesJoinEpcService;
    @Autowired
    private IBusiPlanInfoService planInfoService;
    @Override
    public void cancelPlan(String id, Integer cancelNum) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BigDecimal malCancelNum = new BigDecimal(cancelNum);
        // 复制保存一份负数量的计划
        BusiPlan plan = busiPlanService.getById(id);
        BusiPlan cancelPlan = new BusiPlan();
        BeanUtils.copyProperties(plan,cancelPlan);
        cancelPlan.setId(null);
        cancelPlan.setCreateBy(null);
        cancelPlan.setCreateTime(null);
        cancelPlan.setUpdateBy(null);
        cancelPlan.setUpdateTime(null);
        cancelPlan.setPlanNo(generateCodeUtil.generateCode(TABLE_NAME_BUSI_PLAN,PLAN_TYPE_CANCEL));
        cancelPlan.setPlanNum(malCancelNum);
        cancelPlan.setActualNum(malCancelNum);
        cancelPlan.setArriveTime(new Date());
        cancelPlan.setPlanUser(login.getWorkNo());
        cancelPlan.setLinkPlanNo(plan.getPlanNo());
        busiPlanService.save(cancelPlan);

        // 查询BOM开始取消计划
        //判断是否存在BOM

       BaseBom  baseBom = wmsGoodsUtil.getBOM("",cancelPlan.getVsnCode());

        BigDecimal big = malCancelNum.negate(); // 转正整数

        if(baseBom != null  ){
             List<BaseBomChildren> baseBomChildrenList = baseBomChildrenService.selectByMainId(baseBom.getMotherNo1());

            LambdaQueryWrapper<BusiWork> qwWork = new LambdaQueryWrapper<>();
            qwWork.eq(BusiWork::getLinkNo,cancelPlan.getPlanNo());
            qwWork.eq(BusiWork::getLinkType,cancelPlan.getPlanType());
            qwWork.eq(BusiWork::getPlanId,cancelPlan.getPlanId());
            BusiWork work = busiWorkService.getOne(qwWork,false);
            if (work != null){

                String linkNo = work.getWorkNo();
                String linkType = work.getWorkType();

                for (BaseBomChildren bomChildren : baseBomChildrenList) {

                    BigDecimal big1 = big.multiply( new BigDecimal(bomChildren.getBomNum()));

                    LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
                    qwWorkInfo.eq(BusiWorkInfo::getWorkNo,linkNo);
                    qwWorkInfo.eq(BusiWorkInfo::getMaterialCode,bomChildren.getSonNo1());
                    BusiWorkInfo workInfo = busiWorkInfoService.getOne(qwWorkInfo,false);

                    String lineItemNo = workInfo.getLineItemNo();
                    String materialCode = workInfo.getMaterialCode();

                    cancelTask(linkNo,linkType,lineItemNo,materialCode,login.getWorkNo(),big1);

                }

            }
        }else{
            // 没有bom直接通过计划查询任务物料
            String materialCode = cancelPlan.getVsnCode();
            String linkNo = cancelPlan.getPlanNo();
            String linkType = cancelPlan.getPlanType();
            cancelTask(linkNo,linkType,null,materialCode,login.getWorkNo(),big);
        }

    }


    public void cancelTask(String linkNo,String linkType,String linkItemNo,String materialCode,String workNo,BigDecimal big){
        // 查询到所有未完成的任务
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getLinkNo,linkNo);
        qwTask.eq(BusiTaskIm::getLinkType,linkType);
        qwTask.eq(BusiTaskIm::getMaterialCode,materialCode);
        qwTask.eq(BusiTaskIm::getCompleteNum,0);
        if (StringUtils.isNotBlank(linkItemNo)){
            qwTask.eq(BusiTaskIm::getLinkLineItemNo,linkItemNo);
        }
        qwTask.and(q -> {
            q.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC)
                    .or()
                    .isNull(BusiTaskIm::getTaskStatus);
        });
        qwTask.last("for update");
        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTask);

        // 转为正数好计数
        for (BusiTaskIm taskIm : taskIms) {
            BigDecimal taskNum = taskIm.getTaskNum();
            if (big.subtract(taskNum).compareTo(BigDecimal.ZERO) > 0){
                // 直接完成当前任务 修改任务目的仓位为源仓位 相当于当前任务已完成源仓位zy库存减少，源仓位lp库存增加
                taskIm.setCompleteNum(taskNum);
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskIm.setOperUser(workNo);
                taskIm.setOperTime(new Date());
                taskIm.setTarType(taskIm.getSourceType());
                taskIm.setTarStorage(taskIm.getSourceStorage());
                busiTaskImService.updateById(taskIm);
                // 任务完成后插入 正负库存
                if (TASK_TYPE_FALIAO.equals(taskIm.getTaskType())){
                    // 发料任务只插入正库存即可
                    stockService.saveStock(null,taskIm,STOCK_STATUS_ZY,taskNum.negate(),taskNum.negate());
                    stockService.saveStock(null,taskIm,STOCK_STATUS_LP,taskNum,taskNum);
                }else{
                    stockService.saveStock(null,taskIm,STOCK_STATUS_ZY,taskNum.negate(),taskNum.negate());
                    stockService.saveStock(null,taskIm,STOCK_STATUS_LP,taskNum,taskNum);
                }
                big = big.subtract(taskNum);
            }else{
                // 修改当前任务的数量 源仓位zy库存减少，源仓位lp库存增加
                BigDecimal big1 = taskNum.subtract(big);
                taskIm.setTaskNum(big1); // 剩余任务数量
                busiTaskImService.updateById(taskIm);
                // 任务完成后插入 正负库存
                BusiTaskIm taskIm1 = new BusiTaskIm();
                BeanUtils.copyProperties(taskIm,taskIm1);
                taskIm1.setTarType(taskIm1.getSourceType());
                taskIm1.setTarStorage(taskIm1.getSourceStorage());
                if (TASK_TYPE_FALIAO.equals(taskIm1.getTaskType())){
                    // 发料任务只插入正库存即可
                    stockService.saveStock(null,taskIm1,STOCK_STATUS_ZY,taskNum.negate(),taskNum.negate());
                    stockService.saveStock(null,taskIm1,STOCK_STATUS_LP,big,big);
                }else{
                    stockService.saveStock(null,taskIm1,STOCK_STATUS_ZY,big.negate(),big.negate());
                    stockService.saveStock(null,taskIm1,STOCK_STATUS_LP,big,big);
                }
                break;
            }
        }
        if (big.compareTo(BigDecimal.ZERO) > 0){
            throw new JeecgBootException(String.format("S014(01):操作失败数量：%s" , big.intValue()));
        }
    }

    /**
     * 通过领用任务生成紧急计划
     */
    @Override
    public void generatePlanByLy(OtLyTask ly){
        BusiDayPlan busiPlan = new BusiDayPlan();
        busiPlan.setPlanId(ly.getTaskNo());
        busiPlan.setPlanType(ly.getLyType());
        busiPlan.setTypeoforder(ly.getScrapStatus());
        busiPlan.setProDate(new Date());
        busiPlan.setIsPrint(BUSI_DEFAULT_STATUS_0);
        busiPlan.setIsRefuse(BUSI_DEFAULT_STATUS_0);
        busiPlan.setNeedTime(new Date());
        busiPlan.setDatee(new Date());

        busiPlan.setXuHao(BASE_DEFAULT_LINE_ITEM_START_10);
        busiPlan.setFacName("");
        busiPlan.setImGoodsType(ly.getAttr1());
        busiPlan.setNoo(ly.getImBatchNo());
        busiPlan.setPartCode(ly.getMaterialCode());
        busiPlan.setPartName(ly.getMaterialName());
        busiPlan.setMeaUnit(ly.getUnit());
        busiPlan.setArriDate(new Date());
        busiPlan.setArriTime("");
        busiPlan.setNum(ly.getNgNum().intValue());
        busiPlan.setSupCusCode(ly.getSupplierCode());
        busiPlan.setSupCusName(ly.getSupplierName());
        busiPlan.setPlanXu(BASE_DEFAULT_LINE_ITEM_START_10);
        busiPlan.setNeedTime(new Date());
        busiPlan.setFaliaoDate(new Date());
        busiPlan.setPlanMen(ly.getReqUser());
        busiPlan.setExplainDes("");
        busiPlan.setRemark("");
        busiPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_0);
        busiPlan.setIsInvalid(BUSI_DEFAULT_STATUS_0);
        busiPlan.setRefuReas("");
        LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
        qwGoods.eq(BaseGoods::getMaterialCode,ly.getMaterialCode());
        busiPlan.setStatus(TASK_DAYPLAN_STATUS_WWC);
        busiPlan.setWarehouseCode(ly.getWarehouseCode());
        busiPlan.setWhCusCode(ly.getWarehouseCode());
        busiPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
        busiPlan.setPriority(TASK_PRIPORTY_100);

        dayPlanService.save(busiPlan);

        Map<String,List<BusiDayPlan>> map = new HashMap<>();
        List<BusiDayPlan> busiDayPlans = new ArrayList<>();
        busiDayPlans.add(busiPlan);
        map.put("",busiDayPlans);

        //生成出库和加工
        wmsGenerateTaskUtil.generateBcNo(map);
        wmsGenerateTaskUtil.generateOm(map,BUSI_OM_TYPE_WAVE_CK);
    }

    @Override
    public Map<String, String> getJhpccl(String type) {
        return planMapper.getJhpccl(type);
    }

    @Override
    public Map<String, String> getDdzs(String type) {
        return planMapper.getDdzs(type);
    }

    @Override
    public Map<String, String> getStatusTotal() {
        return planMapper.getStatusTotal();
    }

    @Override
    public BusiPlan getByMesNo(String mesNo) {
        LambdaQueryWrapper<BusiPlan> qwPlan = new LambdaQueryWrapper<>();
        qwPlan.eq(BusiPlan::getMesNo,mesNo);
        return getOne(qwPlan,false);
    }

    @Override
    public void planCheck(List<BusiPlanInfo> checks) {
        if (CollectionUtils.isEmpty(checks)){
            return;
        }
        List<String> vins = checks.stream().map(BusiPlanInfo::getVin).collect(Collectors.toList());
        List<String> mesNos = checks.stream().map(BusiPlanInfo::getPlanNo).collect(Collectors.toList());
        LambdaQueryWrapper<BusiMesJoinEpc> qwEpc = new LambdaQueryWrapper<>();
        if (!CollectionUtils.isEmpty(vins) && vins.size() < 1200) {
            qwEpc.in(BusiMesJoinEpc::getVin,vins);
        }
        List<BusiMesJoinEpc> mesJoinEpcs = mesJoinEpcService.list(qwEpc);
        List<BusiMesJoinEpc> upEpcs = new ArrayList<>();
        Map<String, List<BusiMesJoinEpc>> mesMap = mesJoinEpcs.stream().collect(Collectors.groupingBy(BusiMesJoinEpc::getVin, Collectors.toList()));

        LambdaQueryWrapper<BusiPlan> qwPlan = new LambdaQueryWrapper<>();
        qwPlan.in(BusiPlan::getPlanNo,mesNos);
        List<BusiPlan> plans = this.list(qwPlan);
        Map<String, List<BusiPlan>> planMap = plans.stream().collect(Collectors.groupingBy(BusiPlan::getPlanNo, Collectors.toList()));

        for (BusiPlanInfo planInfo : checks) {
            List<BusiMesJoinEpc> epcs = mesMap.get(planInfo.getVin());
            // 是否允许变更操作
            boolean flag = false;
            BusiMesJoinEpc epc = null;
            if (!CollectionUtils.isEmpty(epcs)){
                epc = epcs.get(0);
                String attr5 = epc.getAttr5();
                if (!TASK_STATUS_YWC.equals(attr5)){
                    flag = true;
                }
            }

            List<BusiPlan> plans1 = planMap.get(planInfo.getPlanNo());
            if (CommonConstant.PLAN_VIN_TYPE_ZY.equals(planInfo.getStatus())) {
                // 调整生产时间
                if (!CollectionUtils.isEmpty(plans1)){
                    BusiPlan plan = plans1.get(0);
                    plan.setNeedDate(planInfo.getAttr2());
                }
            }

            if (flag){
                if (CommonConstant.PLAN_VIN_TYPE_ZY.equals(planInfo.getStatus())) {
                    // 调整生产时间
                    epc.setAttr2(planInfo.getAttr2());
                    upEpcs.add(epc);
                }else if (CommonConstant.PLAN_VIN_TYPE_STOP.equals(planInfo.getStatus())) {
                    epc.setAttr5(CommonConstant.TASK_STATUS_STOP);
                    upEpcs.add(epc);
                }else if (CommonConstant.PLAN_VIN_TYPE_START.equals(planInfo.getStatus())) {
                    epc.setAttr5(TASK_STATUS_WSC);
                    upEpcs.add(epc);
                }else if (CommonConstant.PLAN_VIN_TYPE_TX.equals(planInfo.getStatus())) {
                    epc.setSeq(planInfo.getSeq());
                    upEpcs.add(epc);
                    if (!CollectionUtils.isEmpty(plans1)){
                        BusiPlan plan = plans1.get(0);
                        plan.setSeq(planInfo.getSeq()+"");
                    }
                }else if (CommonConstant.PLAN_VIN_TYPE_DEL.equals(planInfo.getStatus())) {
                    mesJoinEpcService.removeById(epc.getId());
                }
            }
        }
        this.updateBatchById(plans);
        mesJoinEpcService.updateBatchById(upEpcs);
    }

    @Override
    public IPage<SpsPlanReport> listspsPlan(Page<SpsPlanReport> page, String mesNo, String vsn, String xqsj) {
        return planMapper.listspsPlan(page,mesNo,vsn,xqsj);
    }
}
