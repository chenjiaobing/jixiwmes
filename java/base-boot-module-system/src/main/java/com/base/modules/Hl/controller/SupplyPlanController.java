package com.base.modules.Hl.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.SupplyPlan;
import com.base.modules.Hl.entity.VSortingLineOne;
import com.base.modules.Hl.entity.VSortingLineTwo;
import com.base.modules.Hl.service.VSortingLineOneService;
import com.base.modules.Hl.service.VSortingLineTwoService;
import com.base.modules.Hl.service.impl.SupplyPlanServiceImpl;
import com.base.modules.Hl.utils.EntityConverterUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.controller.BusiOmController;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.IBusiOmInfoService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.impl.BusiImInfoServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiOmServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiTaskImServiceImpl;
import com.base.modules.wms.busi.vo.BusiOmPage;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsGenerateTaskUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant2022.TASK_TYPE_XIAJIA;
import static com.base.common.constant.CommonConstantHL.*;

@Api(tags = "分拣出库 SupplyPlanController")
@RestController
@RequestMapping("/Hl/supplyPlan")
@Slf4j
public class SupplyPlanController {
    @Autowired
    private SupplyPlanServiceImpl supplyPlanService;

    @Autowired
    private BusiOmServiceImpl busiOmService;

    @Autowired
    private BusiOmController busiOmController;

    @Autowired
    private com.base.modules.wms.busi.webapi.webApiPostControler webApiPostControler;

    @Autowired
    private BusiTaskImServiceImpl busiTaskImService;

    @Autowired
    private IBusiOmInfoService busiOmInfoService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private EntityConverterUtil entityConverterUtil;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;

    @Autowired
    private VSortingLineOneService sortingLineOneService;

    @Autowired
    private VSortingLineTwoService sortingLineTwoService;


    /**
     * 将分拣信息转换成系统内分拣出库单
     */
    @AutoLog(value = "将分拣信息转换成系统内分拣出库单")
    @ApiOperation(value = "将分拣信息转换成系统内分拣出库单", notes = "将分拣信息转换成系统内分拣出库单")
    @PostMapping(value = "/transitionOm")
    public Result<?> transitionOm(@RequestBody SupplyPlan supplyPlan) throws Exception {
        //倍速链
        List<SupplyPlan> supplyPlans = new ArrayList<>();
        //小品规
        List<SupplyPlan> supplyPlans1 = new ArrayList<>();
        //一号分拣线
        List<VSortingLineOne> sortingLineOneList = new ArrayList<>();
        //二号分拣线
        List<VSortingLineTwo> sortingLineTwoList = new ArrayList<>();

        //出库类型：1小品规出库，2一号分拣线出库，3,二号分拣线出库
        String manualautosupply = supplyPlan.getManualautosupply();
        String pickdate = supplyPlan.getPickdate();
        String batchno = supplyPlan.getBatchno();

        Result<?> result = new Result<>();

        //分拣日期
        if (StringUtil.isEmpty(pickdate)) {
            return Result.error("C014(01):分拣日期不能为空");
        }
        if (StringUtil.isEmpty(batchno)) {
            return Result.error("C014(02):分拣批次不能为空");
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(pickdate);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (StringUtil.isNotEmpty(manualautosupply)) {
            if (manualautosupply.equals(TASK_TY_0) || manualautosupply.equals(TASK_TY_1)) {
                LambdaQueryWrapper<SupplyPlan> planLambdaQueryWrapper = new LambdaQueryWrapper<>();
                planLambdaQueryWrapper.eq(SupplyPlan::getManualautosupply, manualautosupply);
                planLambdaQueryWrapper.eq(SupplyPlan::getPickdate, zonedDateTime.format(formatter));
                planLambdaQueryWrapper.eq(SupplyPlan::getBatchno, batchno);
                List<SupplyPlan> planList = supplyPlanService.list(planLambdaQueryWrapper);
                if (CollectionUtils.isEmpty(planList)) {
                    return Result.error("C014(03):暂无分拣出库数据");
                }
                //校验是否已生成出库单
                LambdaQueryWrapper<BusiOm> omLambdaQueryWrapper = new LambdaQueryWrapper<>();
                omLambdaQueryWrapper.eq(BusiOm::getOutmType,"小品规出库");
                omLambdaQueryWrapper.eq(BusiOm::getAttr4,batchno);
                List<BusiOm> omList = busiOmService.list(omLambdaQueryWrapper);
                if (CollectionUtil.isNotEmpty(omList)){
                    return Result.error("C014(04):%s:已生成分拣出库数据，请勿重复点击！",zonedDateTime.format(formatter)+":"+batchno);
                }
                //合并后的数据
                planList = this.mergeSupplyPlans(planList);
                Map<String, List<SupplyPlan>> groupedPlans = planList.stream().collect(Collectors.groupingBy(SupplyPlan::getManualautosupply));
                for (Map.Entry<String, List<SupplyPlan>> entry : groupedPlans.entrySet()) {
                    String key = entry.getKey();
                    List<SupplyPlan> group = entry.getValue();
                    System.out.println(group);
                    if (key.equals(TASK_TY_0)) {
                        supplyPlans.addAll(group);
                    }
                    if (key.equals(TASK_TY_1)) {
                        supplyPlans1.addAll(group);
                    }
                }
            } else if (manualautosupply.equals(TASK_TY_2)) {
                LambdaQueryWrapper<VSortingLineOne> planLambdaQueryWrapper = new LambdaQueryWrapper<>();
                planLambdaQueryWrapper.eq(VSortingLineOne::getPickdate, zonedDateTime.format(formatter));
                planLambdaQueryWrapper.eq(VSortingLineOne::getBatchno, batchno);
                planLambdaQueryWrapper.gt(VSortingLineOne::getNeedqtytiao,"0");
                List<VSortingLineOne> lineOneList = sortingLineOneService.list(planLambdaQueryWrapper);
                if (CollectionUtils.isEmpty(lineOneList)) {
                    return Result.error("C014(05):暂无一号分拣出库数据");
                }
                //校验是否已生成出库单
                LambdaQueryWrapper<BusiOm> omLambdaQueryWrapper = new LambdaQueryWrapper<>();
                omLambdaQueryWrapper.eq(BusiOm::getOutmType,"一号分拣线出库");
                omLambdaQueryWrapper.eq(BusiOm::getAttr4,batchno);
                List<BusiOm> omList = busiOmService.list(omLambdaQueryWrapper);
                if (CollectionUtil.isNotEmpty(omList)){
                    return Result.error("C014(06):%s:已生成一号分拣出库数据，请勿重复点击！",zonedDateTime.format(formatter)+":"+batchno);
                }
                sortingLineOneList.addAll(lineOneList);
            } else if (manualautosupply.equals(TASK_TY_3)) {
                LambdaQueryWrapper<VSortingLineTwo> planLambdaQueryWrapper = new LambdaQueryWrapper<>();
                planLambdaQueryWrapper.eq(VSortingLineTwo::getPickdate, zonedDateTime.format(formatter));
                planLambdaQueryWrapper.eq(VSortingLineTwo::getBatchno, batchno);
                planLambdaQueryWrapper.gt(VSortingLineTwo::getNeedqtytiao,"0");
                List<VSortingLineTwo> lineTwoList = sortingLineTwoService.list(planLambdaQueryWrapper);
                if (CollectionUtils.isEmpty(lineTwoList)) {
                    return Result.error("C014(07):暂无二号分拣出库数据");
                }
                //校验是否已生成出库单
                LambdaQueryWrapper<BusiOm> omLambdaQueryWrapper = new LambdaQueryWrapper<>();
                omLambdaQueryWrapper.eq(BusiOm::getOutmType,"二号分拣线出库");
                omLambdaQueryWrapper.eq(BusiOm::getAttr4,batchno);
                List<BusiOm> omList = busiOmService.list(omLambdaQueryWrapper);
                if (CollectionUtil.isNotEmpty(omList)){
                    return Result.error("C014(08):%s:已生成二号分拣出库数据，请勿重复点击！",zonedDateTime.format(formatter)+":"+batchno);
                }
                sortingLineTwoList.addAll(lineTwoList);
            }else {
                return Result.error("C014(09):%s:未知分拣出库类型",manualautosupply);
            }
        } else {
            return Result.error("C014(10):分拣类型不能为空");
        }

        BusiOmPage busiOm = new BusiOmPage();
        //仓库
        busiOm.setWarehouseCode(TASK_warehouse_code);
        //优先级
        busiOm.setPriority(TASK_TY_0);
        try {
            //交货时间
            String format = dateFormat.format(new Date());
            busiOm.setPlanTime(dateFormat.parse(format));
            //发料时间
            busiOm.setEndTime(dateFormat.parse(format));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        //小品规，一号，二号
        if (CollectionUtil.isNotEmpty(supplyPlans1) || CollectionUtil.isNotEmpty(sortingLineOneList) || CollectionUtil.isNotEmpty(sortingLineTwoList)) {
            BusiOmPage omPage1 = new BusiOmPage();
            BeanUtils.copyProperties(busiOm, omPage1);
            //订单类型
            omPage1.setOmType("FJCK");
            List<BusiOmInfo> busiOmInfoList1 = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(supplyPlans1)){
                omPage1.setOutmType("小品规出库");
                //批次
                omPage1.setAttr4(batchno);
                for (int i = 0; i < supplyPlans1.size(); i++) {
                    SupplyPlan plan = supplyPlans1.get(i);
                    BusiOmInfo busiOmInfo = new BusiOmInfo();
                    //物料编码
                    busiOmInfo.setMaterialCode(plan.getProductcode());
                    //collect
                    busiOmInfo.setMaterialName(plan.getProductname());
                    //计划数量
                    busiOmInfo.setPlanNum(new BigDecimal(plan.getQuantity()));
                    busiOmInfoList1.add(busiOmInfo);
                }
            }

            if (CollectionUtil.isNotEmpty(sortingLineOneList)){
                //批次
                omPage1.setAttr4(batchno);
                omPage1.setOutmType("一号分拣线出库");
                for (int i = 0; i < sortingLineOneList.size(); i++) {
                    VSortingLineOne plan = sortingLineOneList.get(i);
                    BusiOmInfo busiOmInfo = new BusiOmInfo();
                    //物料编码
                    busiOmInfo.setMaterialCode(plan.getProductcode());
                    //collect
                    busiOmInfo.setMaterialName(plan.getProductname());
                    //计划数量
                    busiOmInfo.setPlanNum(new BigDecimal(plan.getNeedqtytiao()));
                    busiOmInfoList1.add(busiOmInfo);
                }
            }

            if (CollectionUtil.isNotEmpty(sortingLineTwoList)){
                //批次
                omPage1.setAttr4(batchno);
                omPage1.setOutmType("二号分拣线出库");
                for (int i = 0; i < sortingLineTwoList.size(); i++) {
                    VSortingLineTwo plan = sortingLineTwoList.get(i);
                    BusiOmInfo busiOmInfo = new BusiOmInfo();
                    //物料编码
                    busiOmInfo.setMaterialCode(plan.getProductcode());
                    //collect
                    busiOmInfo.setMaterialName(plan.getProductname());
                    //计划数量
                    busiOmInfo.setPlanNum(new BigDecimal(plan.getNeedqtytiao()));
                    busiOmInfoList1.add(busiOmInfo);
                }
            }

            omPage1.setBusiOmInfoList(busiOmInfoList1);

            if (Objects.nonNull(omPage1)) {
                try {
                    Result<?> addResult1 = busiOmController.add(omPage1);
                    Integer code1 = addResult1.getCode();
                    result.setCode(addResult1.getCode());
                    result.setMessage(addResult1.getMessage());
                    if (code1.toString().equals("200")) {
//                        Map<String, Integer> stringIntegerMap = new HashMap<>();
//                        //不管小品规有没有库存先生成一次发料任务
//                        //生成发料任务
//                        List<BusiOmInfo> infoList2 = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omPage1.getOmNo()).list();
//                        boolean generateFaliaobyOm = wmsGenerateTaskUtil.generateFaliaobyOm(omPage1.getOmNo());
//                        if (generateFaliaobyOm) {
//                            for (int j = 0; j < infoList2.size(); j++) {
//                                BusiOmInfo busiOmInfo = infoList2.get(j);
//                                //下架
//                                LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
//                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, omPage1.getOmNo());
//                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, "faliao");
//                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
//                                taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
//                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiOmInfo.getMaterialCode());
//                                taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkLineItemNo, busiOmInfo.getLineItemNo());
//                                List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
//                                if (CollectionUtil.isNotEmpty(busiImList)) {
//                                    for (BusiTaskIm busiTaskIm : busiImList) {
//                                        //执行下架
//                                        ApiEntity apiEntity = new ApiEntity();
//                                        apiEntity.setQuery01(busiTaskIm.getLinkNo());
//                                        apiEntity.setQuery02(busiTaskIm.getSupplierCode());
//                                        apiEntity.setQuery03(busiTaskIm.getSupplierName());
//                                        apiEntity.setQuery04(busiTaskIm.getMaterialCode());
//                                        apiEntity.setQuery05(busiTaskIm.getMaterialName());
//                                        apiEntity.setQuery06(busiTaskIm.getSourceStorage());
//                                        apiEntity.setQuery07(String.valueOf(busiTaskIm.getTaskNum()));
//                                        apiEntity.setQuery08(busiTaskIm.getTaskUnit());
//                                        apiEntity.setQuery10(busiTaskIm.getImBatchNo());
//                                        apiEntity.setQuery30("确认");
//                                        apiEntity.setListType(TASK_TYPE_XIAJIA);
//                                        apiEntity.setQuery11(busiTaskIm.getStackNo());
//                                        Result<?> xiajiaResult = entityConverterUtil.xiajia2(apiEntity);
//                                        log.info("类型："+manualautosupply+":"+omPage1.getOmNo() + ":" + busiOmInfo.getMaterialCode() + ":" + busiOmInfo.getLineItemNo() + "：下架结果：" + JSON.toJSONString(xiajiaResult));
//                                    }
//                                }
//                            }
//                        } else {
//                            log.info("类型："+manualautosupply+":"+omPage1.getOmNo() + "：分拣出库直接生成发料任务失败");
//                        }
//
//                        List<BusiOmInfo> omInfos = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omPage1.getOmNo()).list();
//                        //库存差数
//                        for (int i = 0; i < omInfos.size(); i++) {
//                            BusiOmInfo info = omInfos.get(i);
//                            int num = info.getPlanNum().intValue() - info.getGenNum().intValue();
//                            stringIntegerMap.put(info.getMaterialCode(), num);
//                        }
//                        //判断是否要生成调拨单并
//                        if (!stringIntegerMap.isEmpty()) {
//                            log.info("类型："+manualautosupply+":"+omPage1.getOmNo() + "：小品规出库生成移库单中：" + JSON.toJSONString(stringIntegerMap));
//                            //需要移库补货的物料
//                            List<BusiOmInfo> omInfoList = new ArrayList<>();
//                            for (BusiOmInfo omInfo : omInfos) {
//                                Integer planNum = stringIntegerMap.get(omInfo.getMaterialCode());
//                                if (planNum > 0) {
//                                    BusiOmInfo info = new BusiOmInfo();
//                                    info.setMaterialCode(omInfo.getMaterialCode());
//                                    info.setMaterialName(omInfo.getMaterialName());
//                                    info.setSupplierCode(omInfo.getSupplierCode());
//                                    info.setSupplierName(omInfo.getSupplierName());
//                                    info.setPlanNum(new BigDecimal(planNum));
//
//                                    omInfoList.add(info);
//                                }
//                            }
//                            if (CollectionUtil.isNotEmpty(omInfoList)) {
//                                BusiOm om = new BusiOm();
//                                //单号
//                                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, TASK_OM_DBCK2B);
//                                om.setOmNo(code);
//                                om.setOmType(TASK_OM_DBCK2B);
//                                om.setWarehouseCode(TASK_warehouse_code);
//                                //关联调拨出库单
//                                om.setLinkNo(omPage1.getOmNo());
//                                om.setEndTime(new Date());
//                                om.setPlanTime(new Date());
//                                om.setPriority("0");
//                                om.setIsGenerate(BUSI_DEFAULT_STATUS_0);
//                                //从立库下来的目标地址
//                                om.setAttr1("L");
//                                //该订单标记为PH2,需实时生成发料任务
//                                om.setContAct("PH2");
//
//                                busiOmService.saveMain(om, omInfoList);
//                                //立库有库存就生成发料任务
//                                boolean generateFaliaobyOmBol = wmsGenerateTaskUtil.generateFaliaobyOm(om.getOmNo());
//                                log.info("类型："+manualautosupply+":"+om.getOmNo() + "：分拣出库单移库发料结果：" + generateFaliaobyOmBol);
//                            }
//                        } else {
//                            log.info("类型："+manualautosupply+":"+omPage1.getOmNo() + "：小品规库存足够不需要生成移库补货任务");
//                        }
                    } else {
                        return Result.error("C014(11):类型:%s:分拣出库单生成失败",manualautosupply);
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        /*//倍速链
        if (CollectionUtil.isNotEmpty(supplyPlans)) {
            BusiOmPage omPage = new BusiOmPage();
            BeanUtils.copyProperties(busiOm, omPage);
            //订单类型
            omPage.setOmType("FJCK2");
            //订单总数
            omPage.setNumberOfOrder(String.valueOf(supplyPlans.stream().mapToInt(SupplyPlan::getQuantity).sum()));
            List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
            List<BusiStock> listtemp1 = new ArrayList<>();
            for (int i = 0; i < supplyPlans.size(); i++) {
                SupplyPlan plan = supplyPlans.get(i);
                BusiOmInfo busiOmInfo = new BusiOmInfo();
                //物料编码
                busiOmInfo.setMaterialCode(plan.getProductcode());
                //物料名称
                busiOmInfo.setMaterialName(plan.getProductname());
                //计划数量
                busiOmInfo.setPlanNum(new BigDecimal(plan.getQuantity()));
                busiOmInfoList.add(busiOmInfo);

                listtemp1 = busiStockService.getMergeStock1(busiOm.getWarehouseCode(), busiOmInfo.getMaterialCode(), null, "K", "400,300", null, "O00000000001487", null);
                System.out.println("小品规 L：" + JSON.toJSONString(listtemp1));
                if (CollectionUtil.isNotEmpty(listtemp1)) {
                    //倍速链库存
                    List<BusiStock> collectL = listtemp1.stream().filter(item -> item.getStorTypeNo().equals("400")).collect(Collectors.toList());

                    if (CollectionUtil.isNotEmpty(collectL)) {
                        //倍速链某物料总库存
                        BigDecimal totalUseableNumL = collectL.stream().map(BusiStock::getUseableNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                        if (busiOmInfo.getPlanNum().intValue() <= totalUseableNumL.intValue()) {
                            //可直接生成发料任务
                            busiOmInfo.setAttr3("1");
                            omPage.setContAct("PH1");
                        } else {
                            busiOmInfo.setAttr3("2");
                            omPage.setContAct("PH2");
                        }
                    } else {
                        busiOmInfo.setAttr3("2");
                        omPage.setContAct("PH2");
                    }

                } else {
                    //可直接生成发料任务
                    busiOmInfo.setAttr3("2");
                    omPage.setContAct("PH2");
                }

            }
            omPage.setBusiOmInfoList(busiOmInfoList);

            if (Objects.nonNull(omPage)) {
                try {
                    Result<?> addResult = busiOmController.add(omPage);
                    Integer code = addResult.getCode();
                    result.setCode(addResult.getCode());
                    result.setMessage(addResult.getMessage());
                    if (code.toString().equals("200")) {
                        Map<String, Integer> stringIntegerMap = new HashMap<>();
                        //如果倍速链库存都足够则生成发料任务
                        List<BusiOmInfo> infoList = omPage.getBusiOmInfoList().stream().filter(item -> item.getAttr3().equals("1")).collect(Collectors.toList());
                        if (omPage.getBusiOmInfoList().size() == infoList.size()) {
                            //生成发料任务
                            ApiPostPage apiPostPage1 = new ApiPostPage();
                            apiPostPage1.setSourceType("faliao");
                            List<com.base.modules.wms.busi.pdaapi.entity.ApiEntity> list011 = new ArrayList<>();
                            com.base.modules.wms.busi.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.wms.busi.pdaapi.entity.ApiEntity();
                            apiEntity1.setId(omPage.getOmNo());
                            list011.add(apiEntity1);
                            apiPostPage1.setList01(list011);
                            log.info("生成发料任务 - faliao - 参数:" + JSON.toJSONString(apiPostPage1));

                            Result<?> postdata1 = webApiPostControler.postdata(apiPostPage1, null);
                            log.info("生成发料任务 结果 ： " + JSON.toJSONString(postdata1));
                            int planNumSum = omPage.getBusiOmInfoList().stream().map(BusiOmInfo::getPlanNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                            List<BusiOmInfo> infoList2 = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omPage.getOmNo()).list();
                            //生成数量
                            int genNumSum = infoList2.stream().map(BusiOmInfo::getGenNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                            if (planNumSum == genNumSum) {
                                log.info(omPage.getOmNo() + "：生成成功");
                                result.setCode(200);
                                result.setMessage("生成成功");
                                for (int j = 0; j < infoList2.size(); j++) {
                                    BusiOmInfo busiOmInfo = infoList2.get(j);
                                    //下架
                                    LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, omPage.getOmNo());
                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, "faliao");
                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
                                    taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiOmInfo.getMaterialCode());
                                    taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkLineItemNo, busiOmInfo.getLineItemNo());
                                    List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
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
                                            log.info(omPage.getOmNo() + ":" + busiOmInfo.getMaterialCode() + ":" + busiOmInfo.getLineItemNo() + "：下架结果：" + JSON.toJSONString(xiajiaResult));
                                        }
                                    }
                                }
                            } else {
                                log.info(omPage.getOmNo() + "：生成失败");
                                result.setCode(500);
                                result.setMessage("生成失败,库存不足");
                            }
                        } else {
                            //倍速链库存，非满足计划数
                            if (CollectionUtil.isNotEmpty(listtemp1.stream().filter(item -> item.getStorTypeNo().equals("400")).collect(Collectors.toList()))) {
                                //生成发料任务
                                ApiPostPage apiPostPage1 = new ApiPostPage();
                                apiPostPage1.setSourceType("faliao");
                                List<com.base.modules.wms.busi.pdaapi.entity.ApiEntity> list011 = new ArrayList<>();
                                com.base.modules.wms.busi.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.wms.busi.pdaapi.entity.ApiEntity();
                                apiEntity1.setId(omPage.getOmNo());
                                list011.add(apiEntity1);
                                apiPostPage1.setList01(list011);
                                log.info("生成发料任务 - faliao - 参数:" + JSON.toJSONString(apiPostPage1));

                                Result<?> postdata1 = webApiPostControler.postdata(apiPostPage1, null);
                                log.info("生成发料任务 结果 ： " + JSON.toJSONString(postdata1));
                                int planNumSum = omPage.getBusiOmInfoList().stream().map(BusiOmInfo::getPlanNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                                List<BusiOmInfo> infoList2 = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omPage.getOmNo()).list();
                                //生成数量
                                int genNumSum = infoList2.stream().map(BusiOmInfo::getGenNum).reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
                                log.info("补货库存 非满足计划数：" + (planNumSum - genNumSum));
                                if (planNumSum != genNumSum) {
                                    log.info(omPage.getOmNo() + "：生成成功");
                                    for (int j = 0; j < infoList2.size(); j++) {
                                        BusiOmInfo busiOmInfo = infoList2.get(j);
                                        //下架
                                        LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, omPage.getOmNo());
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, "faliao");
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
                                        taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiOmInfo.getMaterialCode());
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkLineItemNo, busiOmInfo.getLineItemNo());
                                        List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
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
                                                log.info(omPage.getOmNo() + ":" + busiOmInfo.getMaterialCode() + ":" + busiOmInfo.getLineItemNo() + "：下架结果：" + JSON.toJSONString(xiajiaResult));
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        return Result.error("分拣出库单生成失败");
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }*/
        return result;
    }

    /**
     * 合并小品规出库
     *
     * @param planList
     * @return
     */
    public List<SupplyPlan> mergeSupplyPlans(List<SupplyPlan> planList) {
        Map<String, SupplyPlan> mergedMap = new HashMap<>();

        for (SupplyPlan supplyPlan : planList) {
            String key = supplyPlan.getPickdate() + "-" + supplyPlan.getPiecebitcode() + "-" + supplyPlan.getManualautosupply();
            mergedMap.merge(key, supplyPlan, (existingPlan, newPlan) -> {
                existingPlan.setQuantity(existingPlan.getQuantity() + newPlan.getQuantity());
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    /**
     * 合并分拣线1
     *
     * @param planList
     * @return
     */
    public List<VSortingLineOne> mergeSortingLineOne(List<VSortingLineOne> planList) {
        Map<String, VSortingLineOne> mergedMap = new HashMap<>();
        for (VSortingLineOne supplyPlan : planList) {
            String key = supplyPlan.getPickdate() + "-" + supplyPlan.getProductcode();
            mergedMap.merge(key, supplyPlan, (existingPlan, newPlan) -> {
                existingPlan.setNeedqtytiao(existingPlan.getNeedqtytiao() + newPlan.getNeedqtytiao());
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    /**
     * 合并分拣线2
     *
     * @param planList
     * @return
     */
    public List<VSortingLineTwo> mergeSortingLineTwo(List<VSortingLineTwo> planList) {
        Map<String, VSortingLineTwo> mergedMap = new HashMap<>();
        for (VSortingLineTwo supplyPlan : planList) {
            String key = supplyPlan.getPickdate() + "-" + supplyPlan.getProductcode();
            mergedMap.merge(key, supplyPlan, (existingPlan, newPlan) -> {
                existingPlan.setNeedqtytiao(existingPlan.getNeedqtytiao() + newPlan.getNeedqtytiao());
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    /**
     * 根据日期查询出当前所有批次
     */
    @AutoLog(value = "根据日期查询出当前所有批次")
    @ApiOperation(value = "根据日期查询出当前所有批次", notes = "根据日期查询出当前所有批次")
    @PostMapping(value = "/queryBatchNo")
    public Result<?> queryBatchNo(@RequestBody SupplyPlan supplyPlan) throws ParseException {
        String pickdate = supplyPlan.getPickdate();
        //分拣日期
        if (StringUtil.isEmpty(pickdate)) {
            return Result.error("C014(12):分拣日期不能为空");
        }
        // 将UTC时间字符串解析为ZonedDateTime对象
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(pickdate);
        // 定义日期时间格式化器，用于输出日期字符串
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        String manualautosupply = supplyPlan.getManualautosupply();
        if (StringUtil.isNotEmpty(manualautosupply)) {
            if (manualautosupply.equals(TASK_TY_0) || manualautosupply.equals(TASK_TY_1)) {
                QueryWrapper<SupplyPlan> queryWrapper = new QueryWrapper<>();
                queryWrapper.select(" DISTINCT batchno ");
                //分拣日期
                queryWrapper.lambda().eq(SupplyPlan::getPickdate, zonedDateTime.format(formatter));
                List<SupplyPlan> planList = supplyPlanService.list(queryWrapper);
                if (CollectionUtil.isEmpty(planList)){
                    return Result.error("C014(13):%s该日期暂无分拣批次信息",zonedDateTime.format(formatter));
                }
                return Result.OK(planList);
            } else if (manualautosupply.equals(TASK_TY_2)) {
                QueryWrapper<VSortingLineOne> planLambdaQueryWrapper = new QueryWrapper<>();
                planLambdaQueryWrapper.select(" DISTINCT batchno ");
                planLambdaQueryWrapper.lambda().eq(VSortingLineOne::getPickdate, zonedDateTime.format(formatter));
                List<VSortingLineOne> lineOneList = sortingLineOneService.list(planLambdaQueryWrapper);
                if (CollectionUtils.isEmpty(lineOneList)) {
                    return Result.error("C014(14):暂无一号分拣出库批次数据");
                }
                return Result.OK(lineOneList);
            } else if (manualautosupply.equals(TASK_TY_3)) {
                QueryWrapper<VSortingLineTwo> planLambdaQueryWrapper = new QueryWrapper<>();
                planLambdaQueryWrapper.select(" DISTINCT batchno ");
                planLambdaQueryWrapper.lambda().eq(VSortingLineTwo::getPickdate, zonedDateTime.format(formatter));
                List<VSortingLineTwo> lineTwoList = sortingLineTwoService.list(planLambdaQueryWrapper);
                if (CollectionUtils.isEmpty(lineTwoList)) {
                    return Result.error("C014(15):暂无二号分拣出库数据");
                }
                return Result.OK(lineTwoList);
            }else {
                return Result.error("C014(16):%s未知分拣出库类型",manualautosupply);
            }
        } else {
            return Result.error("C014(17):分拣类型不能为空");
        }
    }


}
