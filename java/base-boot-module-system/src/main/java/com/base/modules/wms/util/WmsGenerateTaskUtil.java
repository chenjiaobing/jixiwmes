package com.base.modules.wms.util;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.boot.starter.lock.client.RedissonLockClient;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstant2022;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.Equipment;
import com.base.modules.Hl.entity.VHlBinGoodsStock;
import com.base.modules.Hl.service.EquipmentService;
import com.base.modules.Hl.service.IHlBinGoodsStockService;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.entity.SysUser;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysUserService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.mapper.BaseBinMapper;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.bms.controller.BmsApiController;
import com.base.modules.wms.busi.async.WmsPdaAsyncUtil;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import com.base.modules.wms.busi.vo.BusiOmPage;
import com.base.modules.wms.busi.vo.BusiWorkPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfStrategyWh;
import com.base.modules.wms.config.entity.ConfWave;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.config.service.IConfWaveService;
import com.base.modules.wms.config.service.IConfWhService;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant2022.BDTSTATE_FJZ_EN;
import static com.base.common.constant.CommonConstantHL.*;
import static com.base.modules.wms.util.WmsUtil.getBinStrategy;


/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
@Slf4j
public class WmsGenerateTaskUtil {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private BaseBinMapper binMapper;
    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private IBusiOmInfoService busiOmInfoService;
    @Autowired
    private IBusiWorkService busiWorkService;

    @Autowired
    private ILwPushItemService lwPushItemService;

    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private IBusiResourcePlanService resourcePlanService;
    @Autowired
    private IBaseYukuConfService yukuConfService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IConfWaveService confWaveService;
    @Autowired
    private IConfWhService whService;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private IBusiStockFreezeService stockFreezeService;

    @Autowired
    private IBusiResourseUseService resourseUseService;
    @Autowired
    private IBaseSupplyService supplyService;
    @Autowired
    private IBusiImInfoService imInfoService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private BdtPushInterface bdtPushInterface;

    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseGoodsSupplyService goodsSupplyService;

    @Autowired
    private BmsApiController bmsApiController;
    @Autowired
    private WmsPdaAsyncUtil pdaAsyncUtil;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private IHlBinGoodsStockService binGoodsStockService;

    @Autowired
    private ILWWmsPdaService ilwWmsPdaService;
    @Autowired
    private RedissonLockClient redissonClient;

    @Autowired
    private IConfStorTypeService storTypeService;

    /**
     * @param warehouseCode     仓库编号
     * @param storType 存储类型
     * @return
     */

    public String getBinNo(String warehouseCode, String storType) {
        /**
         * 在通过仓库编码，存储类型，关联查询仓位表和库存表获取到所有空仓位信息，
         * // TODO 后续进行判断仓位是否装满，现在先只查询空仓位
         *
         * 根据仓库编号存储类型找到对应的入库排序策略
         * 根据入库排序策略对空仓位进行排序
         */


        List<BaseBin> bins = null;


        if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
        ) {
            bins = binMapper.selectBlankBinList(warehouseCode, storType, null);

        } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
            bins = binMapper.selectBlankBinListmysql(warehouseCode, storType);

        }

        TreeMap<Integer, Integer> orderMap = getBinStrategy(warehouseCode, storType);
        TreeMap<String, String> binTreeMap = binOrderBy(bins, orderMap);

        String binNo = "";

        for (Map.Entry<String, String> entry : binTreeMap.entrySet()) {
            binNo = entry.getValue();
            break;
        }

        return binNo;
    }

    /**
     * 根据配置的第几位进行排序
     *
     * @param bins     待排序
     * @param orderMap key 代表取binNo第几位，value 代表 排第几位
     */
    public TreeMap<String, String> binOrderBy(List<BaseBin> bins, TreeMap<Integer, Integer> orderMap) {

        TreeMap<String, String> binTreeMap = new TreeMap<>();
        for (BaseBin bin : bins) {
            String binNo = bin.getBinNo();
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Integer, Integer> next : orderMap.entrySet()) {
                sb.append(binNo.charAt(next.getValue() - 1));
            }
            binTreeMap.put(sb.toString(), binNo);
        }
        return binTreeMap;
    }


    public String getWhStrategy(String warehouseCode, String operType, String goodsType, String stockType, String priority, String orderType) {
        ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("conf_strategy_wh", warehouseCode, operType, goodsType, stockType, priority, orderType, null, null, null, null);
        // TODO 策略逻辑后续完成
        return strategyWh != null ? strategyWh.getStorType1() : "";
    }


    public void generateBuisOmByDayPLanList(List<BusiDayPlan> dayPlans1, String bcid) {
        LoginUser loginUser1 = null;
        try {
            loginUser1 = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            SysUser userByName = sysUserService.getUserByName(USER_DATA_AUTH_ADMIN);
            loginUser1 = new LoginUser();
            BeanUtils.copyProperties(userByName, loginUser1);
        }
        if (loginUser1 == null) {
            loginUser1 = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, loginUser1);
        }
        LoginUser loginUser = loginUser1;
        //1，先排除没有仓库的，没有仓库的不生成
        List<BusiDayPlan> dayPlans = new ArrayList<>();
        for (BusiDayPlan dayPlan : dayPlans1) {
            System.out.println("---->" + dayPlan.getSupCusCode());
            System.out.println(JSON.toJSONString(dayPlans1));
            if (StringUtils.isBlank(dayPlan.getWhCusCode())) {
                log.info("波次合并-采购计划号或仓库编号为空！");
                continue;
            }
            if (StringUtils.isBlank(dayPlan.getPlanId())) {
                dayPlan.setPlanId(CommonConstant.DEFAULT_PLAN_ID);
            }
            if (StringUtil.isEmpty(dayPlan.getExpressNo())) {
                dayPlan.setExpressNo(DateUtils.date2Str(dayPlan.getFaliaoDate(), DateUtils.yymmddhhmmss.get()) + dayPlan.getBcNo());
            }
            if (StringUtils.isBlank(dayPlan.getSupCusCode())) {
                dayPlan.setSupCusCode(CommonConstant.BUSI_COMT_TYPE_SUP_NAME);
            }
            dayPlans.add(dayPlan);
        }


        //2， 根据仓库编号区分出不同的日计划
        Map<String, List<BusiDayPlan>> groupDayPlans = dayPlans.stream().collect(Collectors.groupingBy(BusiDayPlan::getWhCusCode, Collectors.toList()));
        Map<String, List<BusiDayPlan>> groupDayPlansByPlanid = dayPlans.stream().collect(Collectors.groupingBy(BusiDayPlan::getPlanId, Collectors.toList()));

        for (Map.Entry<String, List<BusiDayPlan>> entry : groupDayPlans.entrySet()) {
            String warehouseCode = entry.getKey();
            ConfWh wh = whService.getByWhNo(warehouseCode);
            if (wh == null) {
                log.info(String.format("仓库:%s不存在", warehouseCode));
                continue;
            }

            ConfWave confWave = null;
            if (StringUtils.isEmpty(bcid)) {
                // 通过波次编号查询波次配置
                confWave = confWaveService.getByBcNo(wh.getBcNo());
            } else {
                // 通过波次id查询
                confWave = confWaveService.getById(bcid);
            }
            if (confWave == null) {

                log.info(String.format("波次配置:%s不存在", wh.getBcNo()));
                confWave = confWaveService.getOne(new LambdaQueryWrapper<>(), false);
            }
            // 第一步 排除条件
            // 无物流单号 1 是   0 否  单个计划单
            String paichuWwldh = confWave.getPaichuWjhdh();

            // 无计划单号 1 是   0 否  单个计划单
            String paichujhdh = confWave.getPaichuWjhdh();
            // 物料分类      单个计划单
            String paichuSpfl = confWave.getPaichuSpfl();

            // 货品种类超过  单个计划单
            Integer paichuHpzl = confWave.getPaichuHpzl();
            // 货品总数超过  单个计划单
            BigDecimal paichuHpzs = confWave.getPaichuHpzs();

            //第二部排除
            // 相同货品的订单数小于等于   所有订单根据物料件号分类 订单数量小于n的被排除
            Integer paichuXthpdds = confWave.getPaichuXthpdds();


            List<BusiDayPlan> alllist = new ArrayList<>(); // 所有的计划单
            alllist = entry.getValue();
            List<BusiDayPlan> hblist = new ArrayList<>(); // 所有的计划单
            List<BusiDayPlan> pclist = new ArrayList<>(); // 临时不进入波次的计划单
            List<BusiDayPlan> pcalllist = new ArrayList<>(); // 不进入波次的计划单

            for (BusiDayPlan plan : entry.getValue()) {
                boolean ispaichu = false;
                //先计算排除的无物流单号
                if (BUSI_DEFAULT_STATUS_1.equals(paichuWwldh)) {
                    if (StringUtils.isBlank(plan.getExpressNo())) {
                        pclist.add(plan);
                        ispaichu = true;
                        continue;
                    }
                } else {
                    if (!StringUtils.isBlank(plan.getExpressNo())) {
                        pclist.add(plan);
                        ispaichu = true;
                        continue;
                    }
                }
                //先计算排除的无计划单号
                if (BUSI_DEFAULT_STATUS_1.equals(paichujhdh)) {
                    if (StringUtils.isBlank(plan.getPlanId())) {
                        pclist.add(plan);
                        ispaichu = true;
                        continue;
                    }
                } else {
                    if (!StringUtils.isBlank(plan.getPlanId())) {
                        pclist.add(plan);
                        ispaichu = true;
                        continue;
                    }
                }
                // 排除物料分类
                if (StringUtils.isNotBlank(paichuSpfl)) {
                    BaseGoods goods = wmsGoodsUtil.getGoods(plan.getPartCode());
                    if (goods == null) {
                        throw new JeecgBootException(String.format("T005(01):%s件号不存在" , plan.getPartCode()));
                    }
                    if (StringUtils.indexOf(paichuSpfl, goods.getGoodsType()) != -1) {
                        pclist.add(plan);
                        ispaichu = true;
                        continue;
                    }
                }
                //当计划号和物流号都不为空
                BigDecimal goddsnumCount = new BigDecimal("0");
                int goodsCount = 0;
                // 货品种类超过  单个计划单
                // 货品总数超过  单个计划单
                if (StringUtil.isNotEmpty(plan.getExpressNo())) {
                    List<BusiDayPlan> busiDayPlans = groupDayPlansByPlanid.get(plan.getPlanId());
                    Map<String, List<BusiDayPlan>> groupDayPlansByGoodsNo = busiDayPlans.stream().collect(Collectors.groupingBy(BusiDayPlan::getPartCode, Collectors.toList()));
                    goddsnumCount = new BigDecimal("0");
                    for (BusiDayPlan busiDayPlan : busiDayPlans) {
                        goddsnumCount = goddsnumCount.add(new BigDecimal(busiDayPlan.getNum()));
                    }
                    goodsCount = groupDayPlansByGoodsNo.size();
                }

                if (goodsCount > paichuHpzl || goddsnumCount.compareTo(paichuHpzs) > 0) {
                    pclist.add(plan);
                    ispaichu = true;
                    continue;
                }
            }
            for (BusiDayPlan pc : pclist) {
                //根据expressno获取
                String planid = pc.getPlanId();
                if (StringUtil.isNotEmpty(planid)) {
                    List<BusiDayPlan> busiDayPlans = groupDayPlansByPlanid.get(planid);
                    if (!CollectionUtils.isEmpty(busiDayPlans)) {
                        pcalllist.addAll(busiDayPlans);
                        alllist.removeAll(busiDayPlans);
                        groupDayPlansByPlanid.remove(planid);
                    }

                } else {
                    pcalllist.add(pc);
                    alllist.remove(pc);
                }
            }
            // 相同货品的订单数小于等于   所有订单根据物料件号分类 订单数量小于n的被排除
            pclist.clear();
            Map<String, List<BusiDayPlan>> groupDayPlansBygoodsno = alllist.stream().collect(Collectors.groupingBy(BusiDayPlan::getPartCode, Collectors.toList()));
            for (String s : groupDayPlansBygoodsno.keySet()) {
                List<BusiDayPlan> listplan = groupDayPlansBygoodsno.get(s);
                Map<String, List<BusiDayPlan>> groupDayPlanstemp = listplan.stream().collect(Collectors.groupingBy(BusiDayPlan::getExpressNo, Collectors.toList()));
                if (groupDayPlanstemp.size() <= paichuXthpdds) {
                    pclist.addAll(listplan);
                }
            }
            for (BusiDayPlan pc : pclist) {
                //根据planid获取 todo
                String planid = pc.getPlanId();
                if (StringUtil.isNotEmpty(planid)) {
                    List<BusiDayPlan> busiDayPlans = groupDayPlansByPlanid.get(planid);
                    if (!CollectionUtils.isEmpty(busiDayPlans)) {
                        pcalllist.addAll(busiDayPlans);
                        alllist.removeAll(busiDayPlans);
                        groupDayPlansByPlanid.remove(planid);
                    }

                } else {
                    pcalllist.add(pc);
                    alllist.remove(pc);
                }
            }
            //一个仓库一个仓库的操作
            hblist = alllist;
            //生成
            // 是否区分一单一品

            Map<String, List<BusiDayPlan>> pcMap = pcalllist.stream().collect(Collectors.groupingBy(BusiDayPlan::getPlanId, Collectors.toList()));
            // 被排除的

            String orderOne = confWave.getOrderOne();
            Map<String, List<BusiDayPlan>> hbMap1 = alllist.stream().collect(Collectors.groupingBy(BusiDayPlan::getPlanId, Collectors.toList()));

            Map<String, List<BusiDayPlan>> oneMap = new HashMap<>();  // 单品
            Map<String, List<BusiDayPlan>> oneMaprun = new HashMap<>();  // 单品
            Map<String, List<BusiDayPlan>> hbMap = new HashMap<>();  // 不分单品和多品
            Map<String, List<BusiDayPlan>> multiMap = new HashMap<>();  //  多品
            Map<String, List<BusiDayPlan>> multiMaprun = new HashMap<>();  //  多品
            int yidanyipin = confWave.getRongliangDanpin();
            int yidanduopin = confWave.getRongliangDuopin();
            //区分一单一品
            if ("1".equals(orderOne)) {
                for (Map.Entry<String, List<BusiDayPlan>> plan : hbMap1.entrySet()) {
                    Map<String, List<BusiDayPlan>> goodsG = plan.getValue().stream().collect(Collectors.groupingBy(BusiDayPlan::getPartCode));
                    if (goodsG.size() == 1) {
                        oneMap.put(plan.getKey(), plan.getValue());
                    } else {
                        multiMap.put(plan.getKey(), plan.getValue());
                    }
                }
                List<BusiDayPlan> list = new ArrayList<>();
                Map<String, List<BusiDayPlan>> m = list.stream().collect(Collectors.groupingBy(BusiDayPlan::getExpressNo, Collectors.toList()));
                int i = 0;
                for (Map.Entry<String, List<BusiDayPlan>> plans : oneMap.entrySet()) {
                    list.addAll(plans.getValue());
                    i++;
                    if (i == yidanyipin) {
                        int i1 = countByExpreeNo(list);
                        if (i1 == 1) {
                            oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, warehouseCode);
                            generateOm(oneMaprun, BUSI_OM_TYPE_WAVE_CK);
                        } else {
                            oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVEO, warehouseCode);
                            generateOm(oneMaprun, BUSI_OM_TYPE_WAVEO);
                        }
                        list.clear();
                        oneMaprun.clear();
                        i = 0;
                    }
                }
                if (list.size() > 0) {
                    int i1 = countByExpreeNo(list);
                    if (i1 == 1) {
                        oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, warehouseCode);
                        generateOm(oneMaprun, BUSI_OM_TYPE_WAVE_CK);
                    } else {
                        oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVEO, warehouseCode);
                        generateOm(oneMaprun, BUSI_OM_TYPE_WAVEO);
                    }

                }
                i = 0;
                List<BusiDayPlan> list1 = new ArrayList<>();
                for (Map.Entry<String, List<BusiDayPlan>> plans : multiMap.entrySet()) {
                    list1.addAll(plans.getValue());
                    i++;
                    if (i == yidanduopin) {
                        int i1 = countByExpreeNo(list);
                        if (i1 == 1) {
                            multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVE_CK, warehouseCode);
                            generateOm(multiMaprun, BUSI_OM_TYPE_WAVE_CK);
                        } else {
                            multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVEM, warehouseCode);
                            generateOm(multiMaprun, BUSI_OM_TYPE_WAVEM);
                        }

                        list1.clear();
                        multiMaprun.clear();
                        i = 0;
                    }
                }

                if (list1.size() > 0) {
                    int i1 = countByExpreeNo(list1);
                    if (i1 == 1) {
                        multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVE_CK, warehouseCode);
                        generateOm(multiMaprun, BUSI_OM_TYPE_WAVE_CK);
                    } else {
                        multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVEM, warehouseCode);
                        generateOm(multiMaprun, BUSI_OM_TYPE_WAVEM);
                    }

                }

            } else {
                List<BusiDayPlan> list = new ArrayList<>();
                int i = 0;
                for (Map.Entry<String, List<BusiDayPlan>> plans : hbMap1.entrySet()) {
                    list.addAll(plans.getValue());
                    i++;
                    if (i == yidanduopin) {
                        int i1 = countByExpreeNo(list);
                        if (i1 == 1) {
                            hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, warehouseCode);
                            generateOm(hbMap, BUSI_OM_TYPE_WAVE_CK);
                        } else {
                            hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVEM, warehouseCode);
                            generateOm(hbMap, BUSI_OM_TYPE_WAVEM);
                        }

                        list.clear();
                        hbMap.clear();
                        i = 0;
                    }
                }
                if (list.size() > 0) {
                    int i1 = countByExpreeNo(list);
                    if (i1 == 1) {
                        hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, warehouseCode);
                        generateOm(hbMap, BUSI_OM_TYPE_WAVE_CK);
                    } else {
                        hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVEM, warehouseCode);
                        generateOm(hbMap, BUSI_OM_TYPE_WAVEM);
                    }

                }

            }
            Map<String, List<BusiDayPlan>> maps = hbMap;
            // 排除计划生成出库
            generateBcNo(pcMap); // 排除的也生成一个波次编号用于关联出库单
            generateOm(pcMap, BUSI_OM_TYPE_WAVE_CK);
            try {
                Thread.sleep(7000);
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        //查询项目区分字典
                        if (wmsCheckUtil.getZdjy()) {
                            List<BusiDayPlan> busiDayPlanList = new ArrayList<>();
                            for (Map.Entry<String, List<BusiDayPlan>> e : maps.entrySet()) {
                                for (BusiDayPlan plan : e.getValue()) {
                                    busiDayPlanList.add(plan);
                                }
                            }
                            //波次合并时将篮子编号放入源计划中
                            List<BusiDayPlan> BusiDayPlanqc = busiDayPlanList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(BusiDayPlan::getBcNo))), ArrayList::new));
                            for (BusiDayPlan plan : BusiDayPlanqc) {
                                List<BusiDayPlan> getxgecfj = wmsCheckUtil.getxgecfj(plan.getBcNo());
                                dayPlanService.updateBatchById(getxgecfj);
                            }
                            //回传二次分拣单
                            Map<String, List<BusiDayPlan>> map = busiDayPlanList.stream().collect(Collectors.groupingBy(BusiDayPlan::getOmsOrderid));
                            for (Map.Entry<String, List<BusiDayPlan>> e : map.entrySet()) {
                                for (BusiDayPlan plan : e.getValue()) {
                                    //回传分拣中状态
                                    //下架状态回传
                                    BdtState bdtState = new BdtState();
                                    bdtState.setOpDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                                    bdtState.setOpManCode(loginUser.getUsername());
                                    bdtState.setOpManName(loginUser.getUsername());
                                    bdtState.setOpType(String.valueOf(CommonConstant2022.DATATYPE_ZERO));
                                    bdtState.setOrderCode(plan.getOmsOrderid());
                                    bdtState.setOrderStatus(CommonConstant2022.BDTSTATE_FJZ);
                                    bdtState.setOrderType(plan.getTypeoforder());
                                    bdtState.setInoutType("出库");
                                    bdtState.setDataFrom("分拣中");
                                    bdtState.setTypes(CommonConstant2022.TASK_TYPE_XIAJIA);
                                    if (loginUser != null) {
                                        //登录人id
                                        bdtState.setOpManCode(loginUser.getId());
                                        //登录人名称
                                        bdtState.setOpManName(loginUser.getUsername());
                                    } else {
                                        //登录人id
                                        bdtState.setOpManCode("");
                                        //登录人名称
                                        bdtState.setOpManName("");
                                    }
                                    //流水号
                                    bdtState.setReqNo(String.valueOf(System.currentTimeMillis()));
                                    //订单状态中文描述
                                    bdtState.setOrderStatusCn(CommonConstant2022.BDTSTATE_FJZ);
                                    //订单状态英文
                                    bdtState.setOrderStatusEn(BDTSTATE_FJZ_EN);
                                    bdtState.setRemark("");
                                    JSONObject pashlihuo = bdtPushInterface.pashlihuo(bdtState);
                                    System.out.println("----------" + pashlihuo);
                                    //推送报关费费用详情
                                    HashMap<String, String> maps = new HashMap();
                                    maps.put("{query1}", plan.getBcNo());
                                    bmsApiController.bmsrun("2", "", maps);
                                    //分拣打包
                                    bmsApiController.bmsrun("", "fjdb-" + plan.getTypeoforder(), maps);

                                }
                            }
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public int countByExpreeNo(List<BusiDayPlan> list) {
        int i = 1;
        try {
            Map<String, List<BusiDayPlan>> hbMap1 = list.stream().collect(Collectors.groupingBy(BusiDayPlan::getExpressNo, Collectors.toList()));
            i = hbMap1.size();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return i;

    }

    // TODO 生成出库单

    public boolean generateOm(Map<String, List<BusiDayPlan>> planMap, String type) {
        String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
        if (StringUtils.isBlank(taskTypeCheck)) {
            taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
        }
        boolean isgen = true;
        for (Map.Entry<String, List<BusiDayPlan>> planEntry : planMap.entrySet()) {
            BusiOmPage busiOmPage = new BusiOmPage();
            List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
            String planType = "";
            List<BusiDayPlan> plans = planEntry.getValue();
            BusiDayPlan plan = plans.get(0);
            busiOmPage.setPlanNo(plan.getPlanId());//计划单号
            busiOmPage.setPlanId(plan.getPlanId());//计划项目
            busiOmPage.setLinkNo(plan.getPlanId());//关联单号
            busiOmPage.setSupplierCode(plan.getSupCusCode());//供应商
            busiOmPage.setSupplierName(plan.getSupCusName());//供应商
            busiOmPage.setLinkType(plan.getPlanType());//关联类型
            busiOmPage.setPriority(StringUtils.isNotBlank(plan.getPriority()) ? plan.getPriority() : BUSI_DEFAULT_STATUS_0);//优先级
//               busiOmPage.setPlanTime(plan.getDatee());//计划时间
            busiOmPage.setNeedDept(TASK_BUSIOM_NEED_ZZ);//需求部门
            busiOmPage.setOutmType(TASK_BUSIOM_NEED_ZJC);//出库类型
            busiOmPage.setPlanTime(plan.getFaliaoDate());//计划时间
            busiOmPage.setEndTime(plan.getArriDate());//上线时间
            busiOmPage.setStatus(TASK_DAYPLAN_STATUS_WWC);//计划时间
//            String BUSI_OM_TYPE_WAVEO = "waveo";
//            String BUSI_OM_TYPE_WAVEM = "wavem";
//            String BUSI_OM_TYPE_WAVE_CK = "ck";
            busiOmPage.setOmType(BUSI_OM_TYPE_BCCK);//订单类型
            if (type.equals(BUSI_OM_TYPE_WAVE_CK)) {
                busiOmPage.setOmType(BUSI_OM_TYPE_1);//订单类型
            }
            if (PLAN_TYPE_YHJH.equals(plan.getPlanType())) {
                busiOmPage.setOmType(PLAN_TYPE_YHJH);//订单类型
            }
            if (TASK_TYPE_LL.equals(plan.getPlanType())) {
                if (OT_LY_TYPE_GF.equals(plan.getTypeoforder())) {
                    busiOmPage.setOmType(BUSI_OM_TYPE_GFLL);//订单类型
                } else {
                    busiOmPage.setOmType(BUSI_OM_TYPE_LFLL);//订单类型
                }
            }
            if (OT_LY_TYPE_LY.equals(plan.getPlanType())) {
                busiOmPage.setOmType("5");//订单类型
            }
            if (PLAN_TYPE_SPSCK.equals(plan.getPlanType())) {
                busiOmPage.setOmType(PLAN_TYPE_SPSCK);//订单类型
            }
            if (BUSI_OM_TYPE_1.equals(plan.getTypeoforder())) {
                busiOmPage.setOmType(BUSI_OM_TYPE_2BCK);//订单类型
            }
            if (BUSI_OM_TYPE_1.equals(plan.getIsmiaosha())) {
                busiOmPage.setOmType(BUSI_OM_TYPE_MSCK);//订单类型
            }
            busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_0);//计划时间
            busiOmPage.setWarehouseCode(plan.getWhCusCode());//计划时间
            busiOmPage.setOmsOrderid(plan.getOmsOrderid());//oms出库预约关联
            busiOmPage.setTypeoforder(plan.getTypeoforder());//bat订单类型
            int i = 10;
            List<BusiDayPlan> planrun = new ArrayList<>();
            for (BusiDayPlan busiFactoryemp : plans) {
                if (StringUtils.isBlank(busiFactoryemp.getPlanType())) {
                    busiFactoryemp.setPlanType("10");
                }

                boolean ishas = false;
                for (BusiDayPlan busiPlanrun : planrun) {
                    if (busiFactoryemp.getPartCode().equals(busiPlanrun.getPartCode())
                            && busiFactoryemp.getSupCusCode().equals(busiPlanrun.getSupCusCode())
                            && busiFactoryemp.getPlanType().equals(busiPlanrun.getPlanType())) {
                        if (StringUtil.isEmpty(busiFactoryemp.getNoo())
                                && StringUtil.isEmpty(busiPlanrun.getNoo())) {
                            ishas = true;
                        }
                        if (!StringUtil.isEmpty(busiFactoryemp.getNoo())
                                && !StringUtil.isEmpty(busiPlanrun.getNoo())
                                && busiFactoryemp.getNoo().equals(busiPlanrun.getNoo())) {
                            ishas = true;
                        }
                    }
                    if (ishas) {
                        int plannum = busiPlanrun.getNum() + busiFactoryemp.getNum();
                        planrun.remove(busiPlanrun);
                        BusiDayPlan busiPlanadd = new BusiDayPlan();
                        BeanUtils.copyProperties(busiPlanrun, busiPlanadd);
                        busiPlanadd.setNum(plannum);
                        planrun.add(busiPlanadd);
                        break;
                    }
                }
                if (!ishas) {
                    planrun.add(busiFactoryemp);
                }

            }
            String omNo = "";


            HashMap<String, BigDecimal> numberOfGoods = new HashMap<>();
            HashMap<String, String> numberOfOrder = new HashMap<>();
            HashMap<String, String> numberOfProduct = new HashMap<>();
            HashMap<String, String> productLink = new HashMap<>();
            for (BusiDayPlan busiPlan : planrun) {

                boolean ishavebom = generateBuisWorkbyDayPlan(busiPlan);//生成加工
//                   if(ishavebom){//如果有加工则虚拟件为1
//                    busiPlan.setIsXuni(BUSI_DEFAULT_STATUS_1);
//                       dayPlanService.updateById(busiPlan);
//                   }
                BusiOmInfo busiOmInfo = new BusiOmInfo();
                //子表
                busiOmInfo.setMaterialCode(busiPlan.getPartCode());//物料件号
                busiOmInfo.setMaterialName(busiPlan.getPartName());//成品名称
                busiOmInfo.setPlanNum(new BigDecimal(busiPlan.getNum()));//数量
                if (busiOmInfo.getPlanNum().compareTo(BigDecimal.ZERO) == 0) {
                    continue;
                }
                busiOmInfo.setUnit(busiPlan.getMeaUnit());//单位
                busiOmInfo.setSupplierCode(busiPlan.getSupCusCode());//供应商编码
                busiOmInfo.setSupplierName(busiPlan.getSupCusName());//供应商名称
                busiOmInfo.setBatchNo(busiPlan.getNoo());// 生产批次
                omNo = busiPlan.getBcNo();
                busiOmInfo.setLineItemNo(Integer.toString(i));//行项目
                busiOmInfo.setBcNo(busiPlan.getBcNo());//波次编号
                busiOmInfo.setAttr1(busiPlan.getId());//关联到计划表
                busiOmInfo.setIsXuni(busiPlan.getIsXuni());//关联到计划表
                //物流单号
                if (StringUtils.isNotEmpty(busiPlan.getExpressNo())) {
                    busiOmInfo.setExpressNo(busiPlan.getExpressNo());
                }
                //oms订单号
                if (StringUtils.isNotEmpty(busiPlan.getOmsOrderid())) {
                    busiOmInfo.setOmsOrderid(busiPlan.getOmsOrderid());
                }

                if (StringUtils.isNotEmpty(busiPlan.getImGoodsType())) {
                    busiOmInfo.setKclx(busiPlan.getImGoodsType());
                }
                //库存组
                if (StringUtils.isNotEmpty(busiPlan.getImGoodsTypes())) {
                    busiOmInfo.setImGoodsType(busiPlan.getImGoodsTypes());
                } else {
                    if ("no".equals(taskTypeCheck)) {
                        busiOmInfo.setImGoodsType(busiPlan.getImGoodsType());
                    } else {
                        busiOmInfo.setImGoodsType("bdtlx");
                    }
                }
                try {
                    numberOfGoods.put(busiPlan.getId(), busiOmInfo.getPlanNum());
                    numberOfOrder.put(busiPlan.getOmsOrderid(), busiPlan.getOmsOrderid());
                    numberOfProduct.put(busiPlan.getPartCode(), busiPlan.getPartCode());
                    productLink.put(busiPlan.getProductLink(), busiPlan.getProductLink());

                } catch (Exception e) {

                }

                busiOmInfoList.add(busiOmInfo);
                i = i + 10;
            }
            busiOmPage.setOmNo(omNo);
            busiOmPage.setBusiOmInfoList(busiOmInfoList);
            BusiOm busiOm = new BusiOm();
            BeanUtils.copyProperties(busiOmPage, busiOm);
            try {
                busiOm.setNumberOfProduct(Integer.toString(numberOfProduct.size()));
                busiOm.setNumberOfOrder(Integer.toString(numberOfOrder.size()));
                String productlink = "";
                for (String s : productLink.keySet()) {
                    if (StringUtil.isEmpty(productlink)) {
                        productlink = s;
                    } else {
                        productlink = productlink + "," + s;
                    }
                }
                busiOm.setProductLink(productlink);
                BigDecimal numofgoods = new BigDecimal("0");
                for (BigDecimal s : numberOfGoods.values()) {
                    numofgoods = numofgoods.add(s);
                }
                busiOm.setNumberOfGoods(numofgoods.toString());
            } catch (Exception e) {

            }
            if (busiOmPage.getBusiOmInfoList() == null || busiOmPage.getBusiOmInfoList().size() == 0) {
                return isgen;
            }
            busiOmService.saveMain(busiOm, busiOmPage.getBusiOmInfoList());

            try {
                generateFaliaobyOm(busiOm.getOmNo());
                List<BusiDayPlan> list = planEntry.getValue();
                for (BusiDayPlan dayPlan : list) {
                    dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
                    dayPlan.setStatus(TASK_DAYPLAN_STATUS_WWC);
                    dayPlanService.updateById(dayPlan);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }


        }
        // 生成
        return isgen;

    }


    /**
     * 返修出库等发料任务生成
     *
     * @return
     */

    public synchronized boolean generateFaliaobyOmCk(String omNo) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (login == null) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }
        boolean isgen = true;

        //1,查找计划  生成直接发料任务
//        List<BusiOmInfo> listOm = busiOmInfoService.selectByMainId(omNo);
        LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
        qwOmInfo.eq(BusiOmInfo::getOmNo, omNo);
        qwOmInfo.eq(BusiOmInfo::getIsGenerate, BUSI_DEFAULT_STATUS_0);
        List<BusiOmInfo> listOm = busiOmInfoService.list(qwOmInfo);

        // 同时生成计划管理

        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmNo, omNo);
        BusiOm om = busiOmService.getOne(qwOm, false);

        if (BUSI_DEFAULT_STATUS_1.equals(om.getIsGenerate())) {
            throw new JeecgBootException("T005(02):当前出库已生成发料！");
        }

        String warehouseCode = om.getWarehouseCode();
        boolean flag = true;
        StringBuilder sb = new StringBuilder();
        int i = 10;
        for (BusiOmInfo busiPlan : listOm) {
            try {
                BigDecimal actualNum = new BigDecimal("0");
                BigDecimal planNum = busiPlan.getPlanNum();//数量
                BigDecimal temp = busiPlan.getPlanNum();

                String materialCode = busiPlan.getMaterialCode();//物料编码
                //库存分配
                List<BusiStock> list = busiStockService.getMergeStockByUnique(busiPlan.getUniqueNo());

                if (CollectionUtils.isEmpty(list)) {
                    throw new JeecgBootException("T005(03):退货库存不足");
                } else {
                    BigDecimal menge = list.stream().map(BusiStock::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (planNum.compareTo(menge) > 0) {
                        throw new JeecgBootException(String.format("T005(04):退货库存不能大于:%s" , menge));
                    }
                }

                String goodsType = "";

                BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
                goodsType = goods.getGoodsType();

                for (BusiStock busiStock : list) {

                    temp = planNum.subtract(busiStock.getStockNum());
                    BigDecimal tasknum = new BigDecimal("0");
                    BigDecimal UseableNum = new BigDecimal("0");
                    //                int a = bigdemical.compareTo(bigdemical2)
                    //                a = -1,表示bigdemical小于bigdemical2；a = 0,表示bigdemical等于bigdemical2；a = 1,表示bigdemical大于bigdemical2；
                    int a = temp.compareTo(BigDecimal.ZERO);
                    Boolean isbreak = false;
                    if (a == -1 || a == 0) {
                        isbreak = true;
                        actualNum = planNum;
                        UseableNum = busiStock.getUseableNum().subtract(planNum);
                        tasknum = planNum;
                    } else {
                        actualNum = actualNum.add(busiStock.getUseableNum());
                        UseableNum = BigDecimal.ZERO;
                        tasknum = busiStock.getUseableNum();
                        planNum = planNum.subtract(tasknum);
                    }

                    BusiTaskIm busiTaskIm = new BusiTaskIm();
                    busiTaskIm.setLinkNo(busiPlan.getOmNo());
                    busiTaskIm.setLinkLineItemNo(busiPlan.getLineItemNo());
                    busiTaskIm.setLinkType(om.getOmType());
                    busiTaskIm.setMaterialCode(busiStock.getMaterialCode());
                    busiTaskIm.setMaterialName(busiStock.getMaterialName());
                    busiTaskIm.setTaskNum(tasknum);
                    busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                    busiTaskIm.setSupplierCode(busiStock.getSupplierCode());
                    busiTaskIm.setSupplierName(busiStock.getSupplierName());
                    busiTaskIm.setStackNo(busiStock.getStackNo());
                    busiTaskIm.setSourceStackNo(busiStock.getStackNo());

                    //计划数量小于等于可用数量 直接取计划数量，更新可用数量
                    //计划数量大于可用数量，取可用数量，更新可用数量。
                    String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
                    busiTaskIm.setTaskNo(taskNo);

                    busiTaskIm.setSourceStorage(busiStock.getStorageCode());
                    busiTaskIm.setSourceType(busiStock.getStorTypeNo());
                    busiTaskIm.setAttr1(UseableNum.compareTo(BigDecimal.ZERO) == 0 ? FALIAO_IS_FULFILL_JH : "");

                    busiTaskIm.setTaskUnit(busiStock.getUnit());
                    busiTaskIm.setReqUser(login.getWorkNo());
                    busiTaskIm.setImBatchNo(busiStock.getImBatchNo());
                    busiTaskIm.setProduceBatchNo(busiStock.getProduceBatchNo());

                    busiTaskIm.setTaskType(TASK_TYPE_FALIAO);
                    busiTaskIm.setReqTime(DateUtils.getDate());
                    busiTaskIm.setPriority(StringUtils.isBlank(om.getPriority()) ? BUSI_DEFAULT_STATUS_0 : om.getPriority());
                    busiTaskIm.setOperTime(new Date());
                    busiTaskIm.setWarehouseCode(warehouseCode);
                    busiTaskIm.setImDate(busiStock.getImDate());
                    busiTaskIm.setImGoodsType(busiStock.getUseType());
                    busiTaskIm.setApproTime(om.getEndTime());
                    if (!wmsCheckUtil.getProdLw()) {
                        busiTaskIm.setApproUser(sysDictService.getTextByCode(CommonConstant.DICT_CODE_OM_TYPE, om.getOmType()));
                    } else {
                        busiTaskIm.setApproUser(om.getOmType());
                    }

                    String tarStorageType = "";
                    // 获取存储类型方法
                    String tarStorType = "";
                    tarStorType = getWhStrategy(warehouseCode, TASK_TYPE_FALIAO, goodsType, busiStock.getStorageType(), om.getPriority(), om.getOmType());

                    ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, tarStorType, null, null, null, null, null, null, null, null);
                    if (confStockTye == null) {
                        throw new JeecgBootException(String.format("T005(31):%s:%s:%s:%s:%s:%s:未找到当前任务存储类型",warehouseCode,TASK_TYPE_FALIAO,goodsType,busiStock.getStorageType(),om.getPriority(),om.getOmType()));
                    }
                    tarStorageType = confStockTye.getStockType();

                    String binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType, materialCode, busiTaskIm.getSupplierCode(), null, null, null);
                    if (StringUtils.isBlank(binNo)) {
                        // 获取仓位方法
                        binNo = getBinNo(warehouseCode, tarStorType);
                        if (StringUtils.isBlank(binNo)) {
                            throw new JeecgBootException(String.format("T005(05):存储类型：%s未找到对应仓位！",tarStorType));
                        }
                    }
                    busiTaskIm.setTarType(tarStorType);
                    busiTaskIm.setTarStorage(binNo);
                    busiTaskIm.setFxFlag(om.getOmType());
                    busiTaskIm.setTaskStatus(TASK_STATUS_WWC);

                    busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);
                    String bc = WmsUtil.getBc(om.getPlanTime());
                    busiTaskIm.setWorkClass(bc);
                    busiTaskIm.setWorkClassDate(om.getPlanTime());

                    BaseWorkTime workTime = (BaseWorkTime) wmsRedisUtil.queryConfTableType("base_work_time", materialCode, goodsType, TASK_TYPE_FALIAO, null, null, null, null, null, null, null);

                    // 每工时能做的基础数量
                    BigDecimal hour = workTime.getStandardHour();
                    busiTaskIm.setStandardHour(hour);
                    // 根据计划数量计算工时数量
                    BigDecimal divide = imService.getWorkTime(busiTaskIm.getTaskNum(), busiTaskIm.getMaterialCode(), busiTaskIm.getWarehouseCode(), busiTaskIm.getTaskType());

                    busiTaskIm.setLimitHour(divide);

                    String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), busiTaskIm.getLinkType());
                    busiTaskIm.setLineItemNo(lineItemNo);
                    i += 10;

                    busiStockService.saveFkc(busiStock.getUniqueNo(), tasknum, busiTaskIm.getLinkNo());
                    pdaAsyncUtil.updateLinkTask(busiStock.getWarehouseCode(), busiStock.getStorageCode(), busiStock.getStackNo(), busiStock.getMaterialCode(), busiStock.getSupplierCode(), tasknum);

                    BusiTaskIm taskIm1 = new BusiTaskIm();
                    BeanUtils.copyProperties(busiTaskIm, taskIm1);
                    taskIm1.setTarType(taskIm1.getSourceType());
                    taskIm1.setTarStorage(taskIm1.getSourceStorage());
                    // 插入占用库存
                    String stockNo = busiStockService.saveStock(null, taskIm1, tarStorageType, tasknum, tasknum);

                    LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
                    qwImInfo.eq(BusiImInfo::getBatchNo, busiStock.getProduceBatchNo());
                    qwImInfo.eq(BusiImInfo::getMaterialCode, busiStock.getMaterialCode());
                    qwImInfo.eq(BusiImInfo::getSupplierCode, busiStock.getSupplierCode());
                    BusiImInfo iminfo = imInfoService.getOne(qwImInfo, false);
                    if (iminfo != null && iminfo.getBoxNum() != null) {
                        busiTaskIm.setBoxNum(iminfo.getBoxNum().intValue());
                    } else {
                        BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(taskIm1.getWarehouseCode(), busiStock.getMaterialCode(), busiStock.getSupplierCode());
                        if (goodsSupply != null && goodsSupply.getEachDBoxNum() != null) {
                            try {
                                busiTaskIm.setBoxNum((int) Double.parseDouble(goodsSupply.getEachDBoxNum()));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            busiTaskIm.setBoxNum(1);
                        }
                    }
                    String operuser = imService.getOperUser(new Date(), bc, TASK_TYPE_FALIAO, busiPlan.getOmNo(), materialCode, om.getPriority(), divide, busiTaskIm.getWarehouseCode(), busiTaskIm.getSourceStorage(), busiTaskIm.getSupplierCode());
                    busiTaskIm.setOperUser(operuser);
                    busiTaskIm.setAttr4(stockNo);
                    busiTaskImService.save(busiTaskIm);
                    // 生成盛具计划
                    resourcePlanService.generateStackPlan(busiTaskIm);
                    // 生成任务工时计划
                    resourcePlanService.generateWorkPlan(busiTaskIm);
                    // 生成仓位计划
                    resourcePlanService.generateBinPlan(busiTaskIm);

                    if (isbreak) {
                        break;
                    }
                }
                busiPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
                busiOmInfoService.updateById(busiPlan);
            } catch (Exception e) {
                isgen = false;
                flag = false;
                String message = e.getMessage();
                sb.append(String.format("T005(06):物料件号：%s供应商编码：%s失败原因：%s<br>",busiPlan.getMaterialCode(),busiPlan.getSupplierCode(),message));
                e.printStackTrace();
            }
        }
//        wmsRedisUtil.del("get_oper_user",null,null,om.getOmNo());

        if (flag) {
            om.setIsGenerate(BUSI_DEFAULT_STATUS_1);
            busiOmService.updateById(om);
        } else {
            String message = String.format("T005(32):出库单号：%s<br>%s",omNo, sb);
            sysBaseAPI.sendMessage("", login, login, "T005(07):生成发料任务失败！",
                    message, true);
        }
        return isgen;
    }

    /**
     * 主流程发料任务生产
     *
     * @return
     */

    public boolean generateFaliaobyOm(String omNo) {
        String rediskey1 = CommonConstant.REDIS_WMS_GENFALIAO + omNo;
        RLock lock1 = redissonClient.getLock(rediskey1);
        boolean isgen = false;
        try {
            boolean b = lock1.tryLock(0, 600, TimeUnit.SECONDS);
            if (b) {
                if (wmsCheckUtil.getProdHL()) {
                    isgen = generateFaliaobyOmHl(omNo);
                } else if (wmsCheckUtil.getProdLwFaliao()) {
                    isgen = generateFaliaobyOmLw(omNo);
                } else {
                    isgen = generateFaliaobyOmOld(omNo);
                }
            } else {
                isgen = true;
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (lock1.isHeldByCurrentThread()) {
                lock1.unlock();
            }
        }
        return isgen;
    }

    /**
     * 主流程发料任务生产
     *
     * @return
     */

    public synchronized boolean generateFaliaobyOmOld(String omNo) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {

        }
        if (login == null) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }
        boolean isgen = false;
        //1,查找出库 生成直接发料任务
        LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
        qwOmInfo.eq(BusiOmInfo::getOmNo, omNo);
        if (!wmsCheckUtil.getProdHL()) {
            if (!wmsCheckUtil.getProdLw()) {
                qwOmInfo.eq(BusiOmInfo::getIsGenerate, BUSI_DEFAULT_STATUS_0);
            }
        }
        List<BusiOmInfo> listOm = busiOmInfoService.list(qwOmInfo);
        Integer count = 0;
        //判断面单号是否为空
        if (StringUtils.isNotEmpty(listOm.get(0).getExpressNo())) {
            //按照物流单号分组查询
            count = busiOmInfoService.getExpressNoGroupBy(omNo);
        }
        String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
        if (StringUtils.isBlank(taskTypeCheck)) {
            taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
        }
        // 同时生成计划管理
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmNo, omNo);
        BusiOm om = busiOmService.getOne(qwOm, false);
        String seqFlag = sysDictService.queryDictTextByKey(DICT_SXSEQ_TYPE, om.getWarehouseCode());
        // 是否排除冻结库存数据字典
        String isDongJie = sysDictService.queryDictTextByKey(SX_IS_DONGJIE, om.getOmType());
        Date planTime = om.getPlanTime();
        if (planTime == null) {
            planTime = new Date();
        }
        String bc = WmsUtil.getBc(planTime);
        String warehouseCode = om.getWarehouseCode();
        String omType = om.getOmType();
        String macBIn = om.getAttr3();
        boolean flag = true;
        StringBuilder sb = new StringBuilder();
        int i = 10;
        for (BusiOmInfo busiPlan : listOm) {
            boolean isnotgoodsztfaliao = true;

            String imGoodsType = busiPlan.getImGoodsType();
            if (wmsCheckUtil.getProdHL()) {
                imGoodsType = "K";
                busiPlan.setImGoodsType(imGoodsType);
            }
            try {
                if (!"DBCK".equals(om.getOmType())) {
                    if (StringUtils.isBlank(busiPlan.getImGoodsType())) {
                        if (StringUtils.isBlank(busiPlan.getBatchNo())) {
                            if (!wmsCheckUtil.getProdLw()) {
                                imGoodsType = CommonConstant.STOCK_USE_TYPE_LCJ;
                                busiPlan.setImGoodsType(imGoodsType);
                            }
                        }
                    }
                }

                if ("bdtlx".equals(busiPlan.getImGoodsType())) {
                    imGoodsType = "";
                }

                if (StringUtils.isNotEmpty(imGoodsType)) {
                    if ("Z".equalsIgnoreCase(imGoodsType)) {
                        imGoodsType = "";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            BigDecimal genNum = BigDecimal.ZERO;
            BigDecimal temp = BigDecimal.ZERO;
            try {
                BigDecimal actualNum = new BigDecimal("0");
                BigDecimal planNum = null;//数量
                if (wmsCheckUtil.getProdHL()) {
                    BigDecimal big = busiPlan.getGenNum() != null ? busiPlan.getGenNum() : BigDecimal.ZERO;
                    planNum = busiPlan.getPlanNum().subtract(big);
                    if (planNum.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                } else {
                    if (!wmsCheckUtil.getProdLw()) {
                        planNum = busiPlan.getPlanNum();
                        temp = planNum;
                    } else {
                        BigDecimal big = busiPlan.getGenNum() != null ? busiPlan.getGenNum() : BigDecimal.ZERO;
                        planNum = busiPlan.getPlanNum().subtract(big);
                        if (planNum.compareTo(BigDecimal.ZERO) <= 0) {
                            continue;
                        }
                    }
                }
                log.info("开始生成发料数量:{} 单号:{} 行项目:{}", planNum, omNo, busiPlan.getLineItemNo());

//                BigDecimal temp = new BigDecimal("0");
                String materialCode = busiPlan.getMaterialCode();//物料编码

                String goodsType = "";
                BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
                if (goods == null) {
                    throw new JeecgBootException(String.format("T005(08):%s物料主数据不存在！",materialCode));
                }
                if (!"A".equals(goods.getLcBinNo())) {
                    try {
//                料车位置非A 工位发料的物料采用整托发料
                        isnotgoodsztfaliao = false;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }

                String property = StringUtils.isNotBlank(goods.getGoodsProperty()) ? goods.getGoodsProperty() : "";
                // 根据不同的出库类型区分要从哪些存储类型出库
                String storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + property);
                if (StringUtils.isBlank(storTypeNos)) {
                    storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + goods.getGoodsType());
                }
                List<BusiStock> list = new ArrayList<>();
                List<BusiStock> listtemp = new ArrayList<>();

                if (StringUtils.isNotEmpty(busiPlan.getKclx())) {
                    if ("blp".equals(busiPlan.getKclx())) {
                        listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, busiPlan.getKclx(), storTypeNos);
                    } else if ("ybck".equals(om.getOmType())) {
                        listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), null, "yb", storTypeNos);
                    } else {
                        if ("no".equals(taskTypeCheck)) {
                            listtemp = busiStockService.getMergeStock1(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, storTypeNos, busiPlan.getBinv(), busiPlan.getSupplierCode(), macBIn);
                        } else {
                            listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, "lp", storTypeNos);
                        }
                    }
                } else {
                    if ("no".equals(taskTypeCheck)) {
                        listtemp = busiStockService.getMergeStock1(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, storTypeNos, busiPlan.getBinv(), busiPlan.getSupplierCode(), macBIn);
                    } else {
                        listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, "lp", storTypeNos);
                    }
                }

                for (BusiStock busiStock : listtemp) {
                    if (StringUtil.isEmpty(isDongJie)) {
                        boolean stockFlag = stockFreezeService.checkStockFreeze(busiStock.getStackNo());
                        if (stockFlag) {
                            continue;
                        }
                    }
                    list.add(busiStock);
                }
                goodsType = goods.getGoodsType();
                String supplierCode = busiPlan.getSupplierCode();
                List<BusiStock> stocks = new ArrayList<>();
                // 这里启用出库排序策略
                if (!list.isEmpty()) {
                    if (StringUtils.isNotBlank(seqFlag)) {
                        List<BusiStock> stocks00 = new ArrayList<>();
                        Map<String, List<BusiStock>> listMap = list.stream().collect(Collectors.groupingBy(item -> {
                            return item.getImBatchNo().substring(0, 2);
                        }, Collectors.toList()));
                        List<BusiStock> full = listMap.get("00"); // 00开头的代表满托
                        BigDecimal remainder = BigDecimal.ZERO;
                        if (full != null && !full.isEmpty()) {
                            stocks00 = full;
                            ListUtils.movingType(stocks00, null, null, null);
                            // 使用满托数量计算出库单的数量是否有散托
                            BusiStock stock = stocks00.get(0);
                            BigDecimal stockNum = stock.getStockNum();
                            remainder = planNum.remainder(stockNum);
                        }
                        List<BusiStock> notFull = listMap.get("99"); // 99开头的代表散托
                        List<BusiStock> stocks99 = new ArrayList<>();
                        if (notFull != null && !notFull.isEmpty()) {
                            ListUtils.movingType(notFull, null, null, null);
                            boolean aa = true;
                            for (BusiStock stock : notFull) {
                                // 匹配散托余数
                                if (aa && (stock.getStockNum().compareTo(remainder) == 0)) {
                                    stocks.add(stock);
                                    aa = false;
                                } else {
                                    stocks99.add(stock);
                                }
                            }
                        }
                        if (!stocks00.isEmpty()) {
                            stocks.addAll(stocks00);
                        }
                        // 不匹配的余数放到最后
                        if (!stocks99.isEmpty()) {
                            stocks.addAll(stocks99);
                        }
                    } else {
                        stocks = list;
                        String[] sortNameArr = null;
                        boolean[] isAscArr = null;
                        if ("PMZ".equals(om.getWarehouseCode())) {
                            sortNameArr = new String[]{"imDate", "imBatchNo"};
                            isAscArr = new boolean[]{true, true};
                        }
                        ListUtils.movingType(stocks, null, sortNameArr, isAscArr);
                        BusiStock stock1 = stocks.get(0);
                        // 匹配可以整托出库的物料
                        for (BusiStock stock : list) {
                            if (stock.getImBatchNo().equals(stock1.getImBatchNo()) && (stock.getStockNum().compareTo(planNum) == 0)) {
                                List<BusiStock> arr = new ArrayList<>();
                                arr.add(stock);
                                stocks = arr;
                                break;
                            }
                        }
                    }
                }
                List<String> zts = new ArrayList<>();
                List<DictModel> ztfaliaos = sysDictService.queryEnableDictItemsByCode("faliaoZT");
                if (ztfaliaos != null && ztfaliaos.size() > 0) {
                    for (DictModel dict : ztfaliaos) {
                        zts.add(dict.getValue());
                    }
                }
                outer:
                for (BusiStock busiStock : stocks) {
                    BigDecimal tranNum = BigDecimal.ZERO;
                    if (BASE_GOODS_PROPERTY_TYPE.equals(goods.getGoodsProperty())) {
                        BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(warehouseCode, materialCode, supplierCode, BASE_STORETYPE_JIPEI);
                        tranNum = new BigDecimal(goodsTrans.getTransportNum1());
                    }
                    ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(busiStock.getStorTypeNo(), warehouseCode);
                    String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + busiStock.getStackNo();
                    RLock lock = redissonClient.getLock(rediskey1);
                    try {
                        boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
                        if (b) {
                            // 生成之前在查询一次防止库存不存在或变动
                            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                            qwStockWv.eq(BusiStockWv::getUniqueNo, busiStock.getUniqueNo());
                            qwStockWv.gt(BusiStockWv::getStockNum, 0);
                            List<BusiStockWv> uniques = stockWvService.list(qwStockWv);
                            if (uniques == null || uniques.isEmpty()) {
                                continue;
                            } else {
                                BusiStockWv stockWv = uniques.get(0);
                                if (stockWv.getStockNum().compareTo(busiStock.getStockNum()) != 0) {
                                    continue;
                                }
                            }


                            BigDecimal useableNum = busiStock.getStockNum();
                            while (useableNum.compareTo(BigDecimal.ZERO) > 0) {

                                BigDecimal trNum = BigDecimal.ZERO;
//                                if (!"PLD".equals(om.getOmType())) {
//                                if (!wmsCheckUtil.getProdLw() ) {
                                if (!zts.contains(om.getOmType()) || !isnotgoodsztfaliao) {
                                    if (useableNum.compareTo(tranNum) >= 0 && tranNum.compareTo(BigDecimal.ONE) > 0) {
                                        trNum = tranNum;
                                        useableNum = useableNum.subtract(tranNum);
                                    } else {
                                        trNum = useableNum;
                                        useableNum = BigDecimal.ZERO;
                                    }

                                } else {
                                    trNum = useableNum;
                                    useableNum = BigDecimal.ZERO;
                                }

                                String taskType;
                                temp = planNum.subtract(trNum);
                                BigDecimal tasknum = new BigDecimal("0");
                                BigDecimal UseableNum = new BigDecimal("0");
                                //                int a = bigdemical.compareTo(bigdemical2)
                                //                a = -1,表示bigdemical小于bigdemical2；a = 0,表示bigdemical等于bigdemical2；a = 1,表示bigdemical大于bigdemical2；
                                int a = temp.compareTo(BigDecimal.ZERO);
                                Boolean isbreak = false;
                                if (a == -1 || a == 0) {
                                    isbreak = true;
//                                    if (!"PLD".equals(om.getOmType())) {
//                                    if (!wmsCheckUtil.getProdLw()) {
                                    if (!zts.contains(om.getOmType()) || isnotgoodsztfaliao) {
                                        actualNum = planNum;
                                        UseableNum = trNum.subtract(planNum);
                                        tasknum = planNum;
                                    } else {
                                        actualNum = trNum;
                                        tasknum = trNum;
                                    }
                                } else {
                                    actualNum = actualNum.add(trNum);
                                    UseableNum = BigDecimal.ZERO;
                                    tasknum = trNum;
                                    planNum = planNum.subtract(tasknum);
                                }
                                //计划数量小于等于可用数量 直接取计划数量，更新可用数量
                                //计划数量大于可用数量，取可用数量，更新可用数量。
                                BusiTaskIm busiTaskIm = new BusiTaskIm();
                                busiTaskIm.setFxFlag(om.getOmType());
                                busiTaskIm.setLinkNo(busiPlan.getOmNo());
                                busiTaskIm.setLinkLineItemNo(busiPlan.getLineItemNo());
                                busiTaskIm.setLinkType(om.getOmType());
                                busiTaskIm.setMaterialCode(busiStock.getMaterialCode());
                                busiTaskIm.setMaterialName(busiStock.getMaterialName());
                                busiTaskIm.setTaskNum(tasknum);
                                BigDecimal stackNum = tasknum;
                                if (BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(goods.getGoodsProperty())) {
                                    stackNum = busiStockService.getSumStockNumByStackNo(null, null, busiStock.getStackNo());
                                    busiTaskIm.setAttr2(stackNum.intValue() + "");
                                }
                                busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                                busiTaskIm.setSupplierCode(busiStock.getSupplierCode());
                                busiTaskIm.setSupplierName(busiStock.getSupplierName());
                                busiTaskIm.setStackNo(busiStock.getStackNo());
                                busiTaskIm.setSourceStackNo(busiStock.getStackNo());

                                String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
                                busiTaskIm.setTaskNo(taskNo);
                                busiTaskIm.setSourceStorage(busiStock.getStorageCode());
                                busiTaskIm.setSourceType(busiStock.getStorTypeNo());
                                taskType = getTaskType(busiStock, goodsType, goods.getGoodsProperty(), omType);
                                if (!BASE_GOODS_PROPERTY_TYPE.equals(goods.getGoodsProperty())) {
                                    busiTaskIm.setAttr1(UseableNum.compareTo(BigDecimal.ZERO) == 0 ? FALIAO_IS_FULFILL_JH : "");
                                }
                                busiTaskIm.setFxFlag(om.getOmType());
                                busiTaskIm.setTaskUnit(busiStock.getUnit());
                                busiTaskIm.setReqUser(login.getWorkNo());
                                busiTaskIm.setImBatchNo(busiStock.getImBatchNo());
                                busiTaskIm.setProduceBatchNo(busiStock.getProduceBatchNo());

                                busiTaskIm.setTaskType(taskType);
                                busiTaskIm.setReqTime(DateUtils.getDate());
                                busiTaskIm.setPriority(StringUtils.isBlank(om.getPriority()) ? "0" : om.getPriority());
                                busiTaskIm.setOperTime(new Date());
                                busiTaskIm.setImGoodsType(busiStock.getUseType());
                                busiTaskIm.setWarehouseCode(warehouseCode);
                                busiTaskIm.setImDate(busiStock.getImDate());
                                if (!wmsCheckUtil.getProdLw()) {
                                    busiTaskIm.setDealStatus("111");
                                }
                                String storTypeNo = busiStock.getStorTypeNo();
                                if ("no".equals(taskTypeCheck)) {
                                    if ((BASE_STORETYPE_JIPEI.equals(storTypeNo)
                                            || BASE_STORETYPE_XIANBIAN.equals(storTypeNo)
                                            || "900".equals(storTypeNo)) && 0 == confStockTye1.getLogicStorTypeIs()) {
                                        busiStockService.saveFkc(busiStock.getUniqueNo(), tasknum, busiTaskIm.getLinkNo());
                                        busiTaskIm.setTarType(busiStock.getStorTypeNo());
                                        busiTaskIm.setTarStorage(busiStock.getStorageCode());
                                        busiTaskIm.setApproTime(om.getEndTime());
                                        //                                    busiTaskIm.setTaskType(TASK_TYPE_FALIAO);
                                        String stock = busiStockService.saveStock(null, busiTaskIm, STOCK_STATUS_ZY, tasknum, tasknum);
                                        // 如果是线边库存的话判断一下对应的盛具上是否还有占用库存，没有的话就直接下线
                                        if (BASE_STORETYPE_XIANBIAN.equals(storTypeNo)) {
                                            List<BusiStockWv> binStockNum = stockWvService.getByStackNo(busiStock.getStackNo(), STOCK_STATUS_ZY);
                                            if (binStockNum != null && binStockNum.size() > 0) {
                                                busiStockService.saveFkc(stock, tasknum, busiTaskIm.getLinkNo());
                                                BusiStock stockXX = new BusiStock();
                                                BeanUtils.copyProperties(busiStock, stockXX);
                                                stockXX.setStockNum(tasknum);
                                                stockXX.setUseableNum(BigDecimal.ZERO);
                                                stockXX.setStackNo(null);
                                                stockXX.setStorageType(STOCK_STATUS_XX);
                                                stockXX.setStackNo("xx00001");
                                                String stockNo = WmsStockUtil.getUniqueNo(stockXX);
                                                stockXX.setUniqueNo(stockNo);
                                                busiStockService.save(stockXX); // 实际下线的数量和供应商
                                            }
                                        }
                                        busiTaskIm.setAttr3(stock);
                                        busiTaskIm.setAttr5("111");
                                        taskImHisService.saveTaskImHis(busiTaskIm, tasknum);
                                        log.info("集配区生成数量:{} 单号:{} 行项目:{}", busiTaskIm.getTaskNum(), omNo, busiPlan.getLineItemNo());
                                        busiTaskIm.setCompleteNum(tasknum);
                                        this.completeOmInfo(busiTaskIm);
                                        if (isbreak) {
                                            break outer;
                                        }
                                        continue;
                                    }
                                }
                                if (StringUtils.isNotEmpty(busiPlan.getExpressNo())) {
                                    busiTaskIm.setExpressNo(busiPlan.getExpressNo());
                                }
                                //松下的赋值
                                if (StringUtil.isEmpty(busiTaskIm.getExpressNo())) {
                                    busiTaskIm.setExpressNo(om.getPlanNo());
                                }
                                if (StringUtils.isNotEmpty(busiPlan.getOmsOrderid())) {
                                    busiTaskIm.setOmsOrderid(busiPlan.getOmsOrderid());
                                } else if (StringUtils.isNotEmpty(om.getOmsOrderid())) {
                                    busiTaskIm.setOmsOrderid(om.getOmsOrderid());
                                }
                                String tarStorageType = "";
                                // 获取存储类型方法
                                String tarStorType = "";
                                String priority = om.getPriority();
                                if (CommonConstant.IM_TYPE_FXCK.equals(om.getOmType()) || CommonConstant.IM_TYPE_GYSTH.equals(om.getOmType())) {
                                    tarStorType = getWhStrategy(warehouseCode, TASK_TYPE_FALIAO, goodsType, STOCK_STATUS_TH, priority, om.getOmType());
                                } else {
                                    tarStorType = getWhStrategy(warehouseCode, taskType, goodsType, busiStock.getStorageType(), priority, om.getOmType());
                                }
                                ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, tarStorType, null, null, null, null, null, null, null, null);
                                if (StringUtils.isBlank(tarStorType)) {
                                    throw new JeecgBootException(String.format("T005(09):%s:%s:%s:%s:%s:%s:未找到当前任务存储类型",warehouseCode,taskType,goodsType,busiStock.getStorageType(),priority,om.getOmType()));
                                }
                                tarStorageType = confStockTye.getStockType();
                                if (STOCK_STATUS_XX.equals(tarStorageType) || STOCK_STATUS_LP.equals(tarStorageType)) {
                                    tarStorageType = STOCK_STATUS_ZY;
                                }

                                String binNo = "";
                                //HL binType 仓位类型，reqCode 请求任务号
                                if (wmsCheckUtil.getProdHL()) {
                                    binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType, materialCode, busiTaskIm.getSupplierCode(), "H", "1", null);
                                } else {
                                    binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType, materialCode, busiTaskIm.getSupplierCode(), null, null, null);
                                }
                                if (StringUtils.isBlank(binNo)) {
                                    // 获取仓位方法
                                    binNo = imService.getOmBinNo(warehouseCode, tarStorType);
                                }
                                if (TASK_TYPE_FANBAO.equals(taskType)) {
                                    busiTaskIm.setTarType(busiTaskIm.getSourceType());
                                    busiTaskIm.setTarStorage(busiTaskIm.getSourceStorage());
                                } else {
                                    busiTaskIm.setTarType(tarStorType);
                                    if (wmsCheckUtil.getProdHL()) {
                                        busiTaskIm.setTarStorage(om.getAttr5());
                                    } else {
                                        busiTaskIm.setTarStorage(binNo);
                                    }
                                }
                                busiTaskIm.setTaskStatus(TASK_STATUS_WWC);

                                busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);
                                busiTaskIm.setWorkClass(bc);
                                busiTaskIm.setWorkClassDate(om.getPlanTime());
                                busiTaskIm.setBinv(busiStock.getBinv());
                                BaseWorkTime workTime = (BaseWorkTime) wmsRedisUtil.queryConfTableType("base_work_time", materialCode, goodsType, taskType, null, null, null, null, null, null, null);
                                if (workTime == null) {
                                    throw new JeecgBootException(String.format("T005(10):%s工时未配",goodsType));
                                }
                                // 每工时能做的基础数量
                                BigDecimal hour = workTime.getStandardHour();
                                busiTaskIm.setStandardHour(hour);
                                // 根据计划数量计算工时数量
                                BigDecimal divide = imService.getWorkTime(busiTaskIm.getTaskNum(), busiTaskIm.getMaterialCode(), busiTaskIm.getWarehouseCode(), busiTaskIm.getTaskType());

                                busiTaskIm.setLimitHour(divide);
                                String operuser = imService.getOperUser(om.getPlanTime(), bc, taskType, busiPlan.getOmNo(), materialCode, om.getPriority(), divide, busiTaskIm.getWarehouseCode(), busiTaskIm.getSourceStorage(), busiTaskIm.getSupplierCode());
                                busiTaskIm.setOperUser(operuser);

                                String isfupan = sysDictService.getTextByCode("TaskImPeizhi", "isChuangJianRen");
                                if ("Y".equals(isfupan)) {
                                    busiTaskIm.setOperUser(login.getUsername());
                                }

                                String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), busiTaskIm.getLinkType());
                                busiTaskIm.setLineItemNo(lineItemNo);
                                i += 10;

                                busiStockService.saveFkc(busiStock, tasknum, busiTaskIm.getLinkNo());

                                pdaAsyncUtil.updateLinkTask(busiStock.getWarehouseCode(), busiStock.getStorageCode(), busiStock.getStackNo(), busiStock.getMaterialCode(), busiStock.getSupplierCode(), stackNum);

                                BusiTaskIm taskIm1 = new BusiTaskIm();
                                BeanUtils.copyProperties(busiTaskIm, taskIm1);
                                taskIm1.setTarType(taskIm1.getSourceType());
                                taskIm1.setTarStorage(taskIm1.getSourceStorage());
                                // 插入占用库存
                                String stockNo = busiStockService.saveStock(null, taskIm1, tarStorageType, tasknum, tasknum);
                                busiTaskIm.setAttr4(stockNo);
                                busiTaskIm.setApproTime(om.getEndTime());
                                if (!wmsCheckUtil.getProdLw()) {
                                    busiTaskIm.setApproUser(sysDictService.getTextByCode(CommonConstant.DICT_CODE_OM_TYPE, om.getOmType()));
                                } else {
                                    busiTaskIm.setApproUser(om.getOmType());
                                }
                                LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
                                qwImInfo.eq(BusiImInfo::getBatchNo, busiStock.getProduceBatchNo());
                                qwImInfo.eq(BusiImInfo::getMaterialCode, busiStock.getMaterialCode());
                                qwImInfo.eq(BusiImInfo::getSupplierCode, busiStock.getSupplierCode());
                                BusiImInfo iminfo = imInfoService.getOne(qwImInfo, false);
                                if (iminfo != null && iminfo.getBoxNum() != null) {
                                    busiTaskIm.setBoxNum(iminfo.getBoxNum().intValue());
                                } else {
                                    BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(taskIm1.getWarehouseCode(), busiStock.getMaterialCode(), busiStock.getSupplierCode());
                                    if (goodsSupply != null && StringUtils.isNotBlank(goodsSupply.getEachDBoxNum())) {
                                        System.out.println("输出11111" + goodsSupply.getEachDBoxNum());
                                        try {
                                            busiTaskIm.setBoxNum((int) Double.parseDouble(goodsSupply.getEachDBoxNum()));
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    } else {
                                        busiTaskIm.setBoxNum(1);
                                    }
                                }
                                isgen = true;
                                busiTaskImService.save(busiTaskIm);
                                busiTaskYikuService.cancelYiku(busiTaskIm.getLinkNo(), busiTaskIm.getStackNo(), busiTaskIm.getTaskNum());
                                log.info("任务类型:{} 发料生成数量:{} 单号:{} 行项目:{}", taskType, busiTaskIm.getTaskNum(), omNo, busiPlan.getLineItemNo());
                                genNum = genNum.add(busiTaskIm.getTaskNum());
                                // 生成仓位资源使用表
                                resourseUseService.generateResourceBin(busiTaskIm);
                                // 生成盛具计划
                                resourcePlanService.generateStackPlan(busiTaskIm);
                                // 生成任务工时计划
                                resourcePlanService.generateWorkPlan(busiTaskIm);
                                // 生成仓位计划
                                resourcePlanService.generateBinPlan(busiTaskIm);
                                if (isbreak) {
                                    break outer;
                                }
                            }
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    } finally {
                        // 确保锁最终被释放
                        if (lock.isHeldByCurrentThread()) {
                            lock.unlock(); // 解锁
                        }
                    }
                }

                // 库存不足生成越库任务
                if (temp.compareTo(BigDecimal.ZERO) > 0 && !wmsCheckUtil.getProdLw() && !wmsCheckUtil.getProdHL()) {
                    log.info("越库生成数量:{} 单号:{} 行项目:{}", temp, omNo, busiPlan.getLineItemNo());
                    String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, om.getOmType());
                    BusiTaskIm busiTaskIm = new BusiTaskIm();
                    busiTaskIm.setTaskNo(taskNo);
                    busiTaskIm.setLinkNo(busiPlan.getOmNo());
                    busiTaskIm.setLinkType(om.getOmType());
                    busiTaskIm.setLinkLineItemNo(busiPlan.getLineItemNo());
                    busiTaskIm.setMaterialCode(materialCode);
                    busiTaskIm.setMaterialName(busiPlan.getMaterialName());
                    busiTaskIm.setTaskNum(temp);
                    busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                    busiTaskIm.setConfirmNum(BigDecimal.ZERO);
                    busiTaskIm.setSupplierCode(busiPlan.getSupplierCode());
                    busiTaskIm.setSupplierName(busiPlan.getSupplierName());
                    busiTaskIm.setWorkClassDate(om.getPlanTime());
                    busiTaskIm.setStackNo("");
                    busiTaskIm.setTaskUnit(busiPlan.getUnit());
                    busiTaskIm.setReqUser(login.getWorkNo());
                    busiTaskIm.setImBatchNo("");
                    busiTaskIm.setApproTime(om.getEndTime());
                    busiTaskIm.setApproUser(sysDictService.getTextByCode(CommonConstant.DICT_CODE_OM_TYPE, om.getOmType()));
                    busiTaskIm.setTaskType(TASK_TYPE_YUEKU);
                    busiTaskIm.setTaskStatus(TASK_STATUS_WWC);
                    busiTaskIm.setReqTime(DateUtils.getDate());
                    busiTaskIm.setWorkClass(bc);
                    busiTaskIm.setImGoodsType(imGoodsType);

                    // 根据需求时间查询越库任务的优先级
                    busiTaskIm.setPriority(om.getPriority());
                    busiTaskIm.setOperTime(om.getEndTime());
                    busiTaskIm.setIsYueku("1");
                    busiTaskIm.setWarehouseCode(warehouseCode);
                    busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);
                    String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), busiTaskIm.getLinkType());
                    busiTaskIm.setLineItemNo(lineItemNo);
                    i += 10;
                    isgen = true;

                    busiTaskImService.save(busiTaskIm);
                }
                busiPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
                busiPlan.setGenNum(busiPlan.getGenNum() != null ? busiPlan.getGenNum().add(genNum) : genNum);
                busiPlan.setCompleteNum(null);
                busiPlan.setStatus(null);
                busiOmInfoService.updateById(busiPlan);
                //
                log.info("计划数量：" + planNum, "已生成数量：" + genNum);
                if ((planNum.intValue() - genNum.intValue()) != 0) {
                    LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(BusiOm::getOmNo, omNo).set(BusiOm::getAttr5, "补货");
                    busiOmService.update(updateWrapper);
                }
            } catch (Exception e) {
                isgen = false;
                flag = false;
                String message = e.getMessage();
                e.printStackTrace();
                sb.append(String.format("T005(11):物料件号：%s 供应商编码：%s 失败原因：%s<br>",busiPlan.getMaterialCode(),busiPlan.getSupplierCode(),message));
            }
        }
        if (flag) {
            om.setIsGenerate(BUSI_DEFAULT_STATUS_1);
            busiOmService.updateById(om);
        } else {
            String message = String.format("T005(12):出库单号：%s<br>%s",omNo,sb.toString());
            sysBaseAPI.sendMessage("", login, login, "T005(13):生成发料任务失败！",
                    message, true);
        }
        //sx锁定
        String isfupan = sysDictService.getTextByCode("busipandianconf", "issuodin");
        if ("L".equals(isfupan)) {
            QueryWrapper<BusiTaskIm> busiTaskImQueryWrapper = new QueryWrapper<>();
            busiTaskImQueryWrapper.lambda().eq(BusiTaskIm::getLinkNo, omNo);
            busiTaskImQueryWrapper.lambda().eq(BusiTaskIm::getTaskType, "faliao");
            busiTaskImQueryWrapper.lambda().eq(BusiTaskIm::getTaskStatus, "wwc");
            busiTaskImQueryWrapper.lambda().eq(BusiTaskIm::getLinkType, "DBCK2B");
            List<BusiTaskIm> sdlist = busiTaskImService.list(busiTaskImQueryWrapper);
            if (CollectionUtil.isNotEmpty(sdlist)) {
                try {
                    Result<?> result = lwPushItemService.postDataTosxSap(om.getOmNo(), "suodin", null, null, null);
                    Object result1 = result.getResult();
                    JsonParser jsonParser = new JsonParser();
                    JsonObject jsonObject = jsonParser.parse(result1.toString()).getAsJsonObject();
                    JsonObject controlObject = jsonObject.getAsJsonObject("CONTROL");
                    JsonObject msgtyObject = controlObject.getAsJsonObject("MSGTY");
                    String msgtyValue = msgtyObject.get("MSGTY").getAsString();
                    if (msgtyValue.equals("E")) {
                        throw new JeecgBootException(String.format("T005(14):交货单已锁定，生成失败",om.getOmNo()));
                    }
                } catch (Exception e) {
                    System.out.println(e);
                }
            }
        }
        //2,查找加工  生成分装发料任务，同时生成分装区收货任务
// TODO: 2022/4/11
        return isgen;
    }

    /**
     * 主流程发料任务生产
     *
     * @return
     */

    public boolean generateFaliaobyOmLw(String omNo) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {

        }
        if (login == null) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }
        boolean isgen = false;
        //1,查找出库 生成直接发料任务
        LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
        qwOmInfo.eq(BusiOmInfo::getOmNo, omNo);
        List<BusiOmInfo> listOm = busiOmInfoService.list(qwOmInfo);
        // 同时生成计划管理
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmNo, omNo);
        BusiOm om = busiOmService.getOne(qwOm, false);
        Date planTime = om.getPlanTime();
        if (planTime == null) {
            planTime = new Date();
        }
        String seqFlag = sysDictService.queryDictTextByKey(DICT_SXSEQ_TYPE, om.getWarehouseCode());
        String isDongJie = sysDictService.queryDictTextByKey(SX_IS_DONGJIE, om.getOmType());
        String bc = WmsUtil.getBc(planTime);
        String warehouseCode = om.getWarehouseCode();
        String omType = om.getOmType();
        String macBIn = om.getAttr3();
        boolean flag = true;
        StringBuilder sb = new StringBuilder();
        int i = 10;
        for (BusiOmInfo busiPlan : listOm) {
            String imGoodsType = busiPlan.getImGoodsType();
            if (StringUtils.isNotEmpty(imGoodsType)) {
                if ("Z".equalsIgnoreCase(imGoodsType)) {
                    imGoodsType = "";
                }
            }
            String rediskey2 = CommonConstant.REDIS_WMS_GENFALIAO + warehouseCode + busiPlan.getMaterialCode() + imGoodsType;
            RLock lock2 = redissonClient.getLock(rediskey2);
            try {
                boolean b1 = lock2.tryLock(0, 300, TimeUnit.SECONDS);
                if (!b1) {
                    continue;
                }
                BigDecimal genNum = BigDecimal.ZERO;
                BigDecimal planNum = null;//数量
                BigDecimal big = busiPlan.getGenNum() != null ? busiPlan.getGenNum() : BigDecimal.ZERO;
                planNum = busiPlan.getPlanNum().subtract(big);
                if (planNum.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                log.info("开始生成发料数量:{} 单号:{} 行项目:{}", planNum, omNo, busiPlan.getLineItemNo());
                String materialCode = busiPlan.getMaterialCode();//物料编码
                String goodsType = "";
                BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
                if (goods == null) {
                    throw new JeecgBootException(String.format("T005(15):%s:物料主数据不存在！",materialCode));
                }
                String property = StringUtils.isNotBlank(goods.getGoodsProperty()) ? goods.getGoodsProperty() : "";
                // 根据不同的出库类型区分要从哪些存储类型出库
                String storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + property);
                if (StringUtils.isBlank(storTypeNos)) {
                    storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + goods.getGoodsType());
                }
                long start2 = System.currentTimeMillis();
                // 是否排除冻结库存数据字典
                List<BusiStock> listtemp = new ArrayList<>();
                if(StringUtils.isNotBlank(isDongJie)){
                    listtemp = busiStockService.getMergeStockSX(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, storTypeNos, busiPlan.getBinv(), busiPlan.getSupplierCode(), macBIn);
                }else {
                    listtemp = busiStockService.getMergeStockLw(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, storTypeNos, busiPlan.getBinv(), busiPlan.getSupplierCode(), macBIn);
                }
                long end2 = System.currentTimeMillis();
                log.info("查库存耗时:" + (end2 - start2) + " 单号:" + omNo + " 行号:" + busiPlan.getLineItemNo());
                if (listtemp == null || listtemp.isEmpty()) {
                    log.info("单号:" + omNo + " 行项目:" + busiPlan.getLineItemNo() + " 未找到库存:" + warehouseCode + ":" + materialCode + ":" + busiPlan.getBatchNo() + ":" + imGoodsType + ":" + storTypeNos + ":" + busiPlan.getBinv() + ":" + busiPlan.getSupplierCode() + ":" + macBIn);
                    continue;
                }

                List<BusiStock> stocks = new ArrayList<>();
                if (StringUtils.isNotBlank(seqFlag)) {
                    List<BusiStock> stocks00 = new ArrayList<>();
                    Map<String, List<BusiStock>> listMap = listtemp.stream().collect(Collectors.groupingBy(item -> {
                        return item.getImBatchNo().substring(0, 2);
                    }, Collectors.toList()));
                    List<BusiStock> full = listMap.get("00"); // 00开头的代表满托
                    BigDecimal remainder = BigDecimal.ZERO;
                    if (full != null && !full.isEmpty()) {
                        stocks00 = full;
                        ListUtils.movingType(stocks00, null, null, null);
                        // 使用满托数量计算出库单的数量是否有散托
                        BusiStock stock = stocks00.get(0);
                        BigDecimal stockNum = stock.getStockNum();
                        remainder = planNum.remainder(stockNum);
                    }
                    List<BusiStock> notFull = listMap.get("99"); // 99开头的代表散托
                    List<BusiStock> stocks99 = new ArrayList<>();
                    if (notFull != null && !notFull.isEmpty()) {
                        ListUtils.movingType(notFull, null, null, null);
                        boolean aa = true;
                        for (BusiStock stock : notFull) {
                            // 匹配散托余数
                            if (aa && (stock.getStockNum().compareTo(remainder) == 0)) {
                                stocks.add(stock);
                                aa = false;
                            } else {
                                stocks99.add(stock);
                            }
                        }
                    }
                    if (!stocks00.isEmpty()) {
                        stocks.addAll(stocks00);
                    }
                    // 不匹配的余数放到最后
                    if (!stocks99.isEmpty()) {
                        stocks.addAll(stocks99);
                    }
                } else if ("PMZ".equals(om.getWarehouseCode())) {
                    stocks = listtemp;
                    String[] sortNameArr = new String[]{"imDate", "imBatchNo"};
                    boolean[] isAscArr = new boolean[]{true, true};
                    ListUtils.movingType(stocks, null, sortNameArr, isAscArr);
                }else{
                    stocks = listtemp;
                }

                goodsType = goods.getGoodsType();
                for (BusiStock busiStock : stocks) {
                    long start1 = System.currentTimeMillis();
                    String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + busiStock.getStackNo();
                    RLock lock = redissonClient.getLock(rediskey1);
                    try {
                        boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
                        if (b) {
                            // 生成之前在查询一次防止库存不存在或变动
                            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                            qwStockWv.eq(BusiStockWv::getUniqueNo, busiStock.getUniqueNo());
                            qwStockWv.gt(BusiStockWv::getStockNum, 0);
                            List<BusiStockWv> uniques = stockWvService.list(qwStockWv);
                            if (uniques == null || uniques.isEmpty()) {
                                continue;
                            } else {
                                BusiStockWv stockWv = uniques.get(0);
                                if (stockWv.getStockNum().compareTo(busiStock.getStockNum()) != 0) {
                                    continue;
                                }
                            }

                            BigDecimal trNum = busiStock.getStockNum();
                            String taskType;
                            BigDecimal tasknum = new BigDecimal("0");
                            Boolean isbreak = false;
                            if (planNum.subtract(trNum).compareTo(BigDecimal.ZERO) <= 0) {
                                isbreak = true;
                                tasknum = planNum;
                            } else {
                                tasknum = trNum;
                                planNum = planNum.subtract(tasknum);
                            }
                            BusiTaskIm busiTaskIm = new BusiTaskIm();
                            busiTaskIm.setFxFlag(om.getOmType());
                            busiTaskIm.setLinkNo(busiPlan.getOmNo());
                            busiTaskIm.setLinkLineItemNo(busiPlan.getLineItemNo());
                            busiTaskIm.setLinkType(om.getOmType());
                            busiTaskIm.setMaterialCode(busiStock.getMaterialCode());
                            busiTaskIm.setMaterialName(busiStock.getMaterialName());
                            busiTaskIm.setTaskNum(tasknum);
                            BigDecimal stackNum = tasknum;
                            busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                            busiTaskIm.setSupplierCode(busiStock.getSupplierCode());
                            busiTaskIm.setSupplierName(busiStock.getSupplierName());
                            busiTaskIm.setStackNo(busiStock.getStackNo());
                            busiTaskIm.setSourceStackNo(busiStock.getStackNo());

                            String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
                            busiTaskIm.setTaskNo(taskNo);
                            busiTaskIm.setSourceStorage(busiStock.getStorageCode());
                            busiTaskIm.setSourceType(busiStock.getStorTypeNo());
                            taskType = TASK_TYPE_FALIAO;
                            busiTaskIm.setFxFlag(om.getOmType());
                            busiTaskIm.setTaskUnit(busiStock.getUnit());
                            busiTaskIm.setReqUser(login.getWorkNo());
                            busiTaskIm.setImBatchNo(busiStock.getImBatchNo());
                            busiTaskIm.setProduceBatchNo(busiStock.getProduceBatchNo());

                            busiTaskIm.setTaskType(taskType);
                            busiTaskIm.setReqTime(DateUtils.getDate());
                            busiTaskIm.setPriority(StringUtils.isBlank(om.getPriority()) ? "0" : om.getPriority());
                            busiTaskIm.setOperTime(new Date());
                            busiTaskIm.setImGoodsType(busiStock.getUseType());
                            busiTaskIm.setWarehouseCode(warehouseCode);
                            busiTaskIm.setImDate(busiStock.getImDate());
                            if (StringUtils.isNotEmpty(busiPlan.getExpressNo())) {
                                busiTaskIm.setExpressNo(busiPlan.getExpressNo());
                            }
                            //松下的赋值
                            if (StringUtil.isEmpty(busiTaskIm.getExpressNo())) {
                                busiTaskIm.setExpressNo(om.getPlanNo());
                            }
                            if (StringUtils.isNotEmpty(busiPlan.getOmsOrderid())) {
                                busiTaskIm.setOmsOrderid(busiPlan.getOmsOrderid());
                            } else if (StringUtils.isNotEmpty(om.getOmsOrderid())) {
                                busiTaskIm.setOmsOrderid(om.getOmsOrderid());
                            }
                            String tarStorageType = "";
                            // 获取存储类型方法
                            String priority = om.getPriority();
                            String tarStorType = getWhStrategy(warehouseCode, taskType, goodsType, busiStock.getStorageType(), priority, om.getOmType());
                            if (StringUtils.isBlank(tarStorType)) {
                                throw new JeecgBootException(String.format("T005(16):%s:%s:%s:%s:%s:%s:未找到当前任务存储类型",warehouseCode,taskType,goodsType,busiStock.getStorageType(),priority,om.getOmType()));
                            }
                            tarStorageType = STOCK_STATUS_ZY;
                            busiTaskIm.setTarType(tarStorType);
                            busiTaskIm.setTarStorage("");
                            busiTaskIm.setTaskStatus(TASK_STATUS_WWC);
                            busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);
                            busiTaskIm.setWorkClass(bc);
                            busiTaskIm.setWorkClassDate(om.getPlanTime());
                            busiTaskIm.setBinv(busiStock.getBinv());
                            busiTaskIm.setStandardHour(BigDecimal.ONE);
                            // 根据计划数量计算工时数量
                            busiTaskIm.setLimitHour(BigDecimal.ONE);
                            busiTaskIm.setOperUser("admin");
                            String isfupan = sysDictService.getTextByCode("TaskImPeizhi", "isChuangJianRen");
                            if ("Y".equals(isfupan)) {
                                busiTaskIm.setOperUser(login.getUsername());
                            }

                            String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), busiTaskIm.getLinkType());
                            busiTaskIm.setLineItemNo(lineItemNo);
                            i += 10;

                            busiStockService.saveFkc(busiStock, tasknum, busiTaskIm.getLinkNo());

                            BusiTaskIm taskIm1 = new BusiTaskIm();
                            BeanUtils.copyProperties(busiTaskIm, taskIm1);
                            taskIm1.setTarType(taskIm1.getSourceType());
                            taskIm1.setTarStorage(taskIm1.getSourceStorage());
                            // 插入占用库存
                            String stockNo = busiStockService.saveStock(null, taskIm1, tarStorageType, tasknum, tasknum);
                            busiTaskIm.setAttr4(stockNo);
                            busiTaskIm.setApproTime(om.getEndTime());
                            busiTaskIm.setApproUser(om.getOmType());
                            busiTaskIm.setBoxNum(1);
                            isgen = true;
                            busiTaskImService.save(busiTaskIm);
                            log.info("任务类型:{} 发料生成数量:{} 单号:{} 行项目:{}", taskType, busiTaskIm.getTaskNum(), omNo, busiPlan.getLineItemNo());
                            genNum = genNum.add(busiTaskIm.getTaskNum());
                            if (isbreak) {
                                break;
                            }
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    } finally {
                        // 确保锁最终被释放
                        if (lock.isHeldByCurrentThread()) {
                            lock.unlock(); // 解锁
                        }
                    }
                    long end1 = System.currentTimeMillis();
                    log.info("生成一条任务耗时:" + (end1 - start1) + " 单号:" + omNo + " 行号:" + busiPlan.getLineItemNo());
                }
                busiPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
                busiPlan.setGenNum(big.add(genNum));
                busiPlan.setCompleteNum(null);
                busiPlan.setStatus(null);
                busiOmInfoService.updateById(busiPlan);
                if ((planNum.intValue() - genNum.intValue()) != 0) {
                    LambdaUpdateWrapper<BusiOm> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(BusiOm::getOmNo, omNo).set(BusiOm::getAttr5, "补货");
                    busiOmService.update(updateWrapper);
                }
            } catch (Exception e) {
                isgen = false;
                flag = false;
                String message = e.getMessage();
                e.printStackTrace();
                sb.append(String.format("T005(19):物料件号：%s 供应商编码：%s 失败原因：%s<br>",busiPlan.getMaterialCode(),busiPlan.getSupplierCode(),message));
            } finally {
                if (lock2.isHeldByCurrentThread()) {
                    lock2.unlock();
                }
            }
        }
        if (flag) {
            om.setIsGenerate(BUSI_DEFAULT_STATUS_1);
            busiOmService.updateById(om);
        } else {
            String message = String.format("T005(18):出库单号：%s<br>%s",omNo,sb.toString());
            sysBaseAPI.sendMessage("", login, login, "T005(20):生成发料任务失败！",
                    message, true);
        }
        return isgen;
    }


    /**
     * 主流程发料任务生产HL
     *
     * @return
     */

    public synchronized boolean generateFaliaobyOmHl(String omNo) {
        String isnousegoodslcbin = sysDictService.getTextByCode("busigenfaliaogoods", "isnousegoodslcbin");

        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {

        }
        if (login == null) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }
        boolean isgen = true;
        //1,查找出库 生成直接发料任务
        LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
        qwOmInfo.eq(BusiOmInfo::getOmNo, omNo);
        if (!wmsCheckUtil.getProdHL()) {
            if (!wmsCheckUtil.getProdLw()) {
                qwOmInfo.eq(BusiOmInfo::getIsGenerate, BUSI_DEFAULT_STATUS_0);
            }
        }
        List<BusiOmInfo> listOm = busiOmInfoService.list(qwOmInfo);
        Integer count = 0;
        //判断面单号是否为空
        if (StringUtils.isNotEmpty(listOm.get(0).getExpressNo())) {
            //按照物流单号分组查询
            count = busiOmInfoService.getExpressNoGroupBy(omNo);
        }
        String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
        if (StringUtils.isBlank(taskTypeCheck)) {
            taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
        }
        // 同时生成计划管理
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmNo, omNo);
        BusiOm om = busiOmService.getOne(qwOm, false);
        Date planTime = om.getPlanTime();
        if (planTime == null) {
            planTime = new Date();
        }
        String bc = WmsUtil.getBc(planTime);
        String warehouseCode = om.getWarehouseCode();
        String omType = om.getOmType();
        String macBIn = om.getAttr3();
        boolean flag = true;
        StringBuilder sb = new StringBuilder();
        int i = 10;
        List<String> zts = new ArrayList<>();
        List<DictModel> ztfaliaos = sysDictService.queryEnableDictItemsByCode("faliaoZT");
        if (ztfaliaos != null && !ztfaliaos.isEmpty()) {
            for (DictModel dict : ztfaliaos) {
                zts.add(dict.getValue());
            }
        }
        for (BusiOmInfo busiPlan : listOm) {
            boolean isnotgoodsztfaliao = true;

            String imGoodsType = busiPlan.getImGoodsType();
            if (wmsCheckUtil.getProdHL()) {
                imGoodsType = "K";
                busiPlan.setImGoodsType(imGoodsType);
            }
            try {
                if (!"DBCK".equals(om.getOmType())) {
                    if (StringUtils.isBlank(busiPlan.getImGoodsType())) {
                        if (StringUtils.isBlank(busiPlan.getBatchNo())) {
                            if (!wmsCheckUtil.getProdLw()) {
                                imGoodsType = CommonConstant.STOCK_USE_TYPE_LCJ;
                                busiPlan.setImGoodsType(imGoodsType);
                            }
                        }
                    }
                }

                if ("bdtlx".equals(busiPlan.getImGoodsType())) {
                    imGoodsType = "";
                }

                if ("Z".equalsIgnoreCase(imGoodsType)) {
                    imGoodsType = "";
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            BigDecimal genNum = BigDecimal.ZERO;
            BigDecimal temp = BigDecimal.ZERO;
            try {
                BigDecimal actualNum = new BigDecimal("0");
                BigDecimal planNum = null;//数量
                if (wmsCheckUtil.getProdHL()) {
                    BigDecimal big = busiPlan.getGenNum() != null ? busiPlan.getGenNum() : BigDecimal.ZERO;
                    planNum = busiPlan.getPlanNum().subtract(big);
                    if (planNum.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                } else {
                    if (!wmsCheckUtil.getProdLw()) {
                        planNum = busiPlan.getPlanNum();
                        temp = planNum;
                    } else {
                        BigDecimal big = busiPlan.getGenNum() != null ? busiPlan.getGenNum() : BigDecimal.ZERO;
                        planNum = busiPlan.getPlanNum().subtract(big);
                        if (planNum.compareTo(BigDecimal.ZERO) <= 0) {
                            continue;
                        }
                    }
                }
                log.info("开始生成发料数量:{} 单号:{} 行项目:{}", planNum, omNo, busiPlan.getLineItemNo());

//                BigDecimal temp = new BigDecimal("0");
                String materialCode = busiPlan.getMaterialCode();//物料编码

                String goodsType = "";
                BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
                if (goods == null) {
                    throw new JeecgBootException(String.format("T005(21):%s:物料主数据不存在！",materialCode));
                }
                if (!"A".equals(goods.getLcBinNo()) && !"Y".equals(isnousegoodslcbin)) {
                    isnotgoodsztfaliao = false;

                }
                String property = StringUtils.isNotBlank(goods.getGoodsProperty()) ? goods.getGoodsProperty() : "";
                if (wmsCheckUtil.getProdHL()) {
                    property = "";
                }
                log.info("生成发料，排除设备成功！");
                // 根据不同的出库类型区分要从哪些存储类型出库
                String storTypeNos = null;
                if ("no".equals(taskTypeCheck)) {
                    storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + property);
                } else {
                    storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + goodsType);
                }
                log.info("根据不同的出库类型区分要从哪些存储类型出库:{}",storTypeNos);
                List<BusiStock> list = new ArrayList<>();
                List<BusiStock> listtemp = new ArrayList<>();

                if (StringUtils.isNotEmpty(busiPlan.getKclx())) {
                    if ("blp".equals(busiPlan.getKclx())) {
                        listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, busiPlan.getKclx(), storTypeNos);
                    } else if ("ybck".equals(om.getOmType())) {
                        listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), null, "yb", storTypeNos);
                    } else {
                        if ("no".equals(taskTypeCheck)) {
                            listtemp = busiStockService.getMergeStock1(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, storTypeNos, busiPlan.getBinv(), busiPlan.getSupplierCode(), macBIn);
                        } else {
                            listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, "lp", storTypeNos);
                        }
                    }
                } else {
                    if ("no".equals(taskTypeCheck)) {
                        listtemp = busiStockService.getMergeStock1(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, storTypeNos, busiPlan.getBinv(), busiPlan.getSupplierCode(), macBIn);
                    } else {
                        listtemp = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, "lp", storTypeNos);
                    }
                }
                log.info("生成发料，库存查询结果：{}",listtemp);
                for (BusiStock busiStock : listtemp) {
                    boolean stockFlag = stockFreezeService.checkStockFreeze(busiStock.getStackNo());
                    if (stockFlag) {
                        continue;
                    }
                    list.add(busiStock);
                }
                //排除设备禁用的 list storageCode
                if (storTypeNos.contains(TASK_300) && CollectionUtil.isNotEmpty(list)) {
                    LambdaQueryWrapper<Equipment> equipmentLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    equipmentLambdaQueryWrapper.eq(Equipment::getEquipmentstatus, TASK_TY_0);
                    equipmentLambdaQueryWrapper.eq(Equipment::getStatecode, EQUIPMENT_EQ_OK);
                    List<Equipment> equipmentList = equipmentService.list(equipmentLambdaQueryWrapper);
                    if (CollectionUtil.isEmpty(equipmentList)) {
                        log.info(omNo + ":设备暂无可用！");
                        return false;
                    }
                    //过滤掉设备异常内的库位库存
                    List<BusiStock> stockList = new ArrayList<>();
                    for (Equipment equipment : equipmentList) {
                        String attr2 = equipment.getAttr2();
                        if (StringUtils.isNotEmpty(attr2)) {
                            String[] split = attr2.split(",");
                            for (String s : split) {
                                for (BusiStock stock : list) {
                                    String substring = stock.getStorageCode().substring(0, 3);
                                    System.out.println(s + ":" + substring + ":" + s.equals(substring));
                                    if (s.equals(substring)) {
                                        stockList.add(stock);
                                    }
                                }
                            }
                        }
                    }
                    list.clear();
                    list.addAll(stockList);
                } else if (storTypeNos.contains(TASK_500) && CollectionUtil.isNotEmpty(list)) {
                    List<String> list1 = list.stream().map(BusiStock::getStackNo).collect(Collectors.toList());
                    if (list1.size() > 1) {
                        String stackNo = String.join(",", list1);
                        System.out.println(JSON.toJSONString(list1));
                        //合托 从小品规移到立库合成一个箱码
                        BigDecimal reduce = list.stream().map(BusiStock::getStockNum).collect(Collectors.toList()).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                        ApiEntity apiEntity = new ApiEntity();
                        apiEntity.setListType("chaibao");
                        apiEntity.setQuery01("拆包");
                        //扫描数量
                        apiEntity.setQuery02(String.valueOf(list1.size()));
                        //库存数量
                        apiEntity.setQuery03(String.valueOf(reduce));
                        //合并数量
                        apiEntity.setQuery04(String.valueOf(reduce));
                        //库位编码
                        apiEntity.setQuery05(list.get(0).getStorageCode());
                        apiEntity.setQuery06("");
                        //箱码
                        apiEntity.setQuery27(stackNo);
                        String uniqueNo = WmsStockUtil.getUniqueNo(list.get(0));
                        //库存唯一标识
                        apiEntity.setQuery28(uniqueNo);
                        apiEntity.setQuery30("确认");
                        Result<?> updaeTaskType01 = ilwWmsPdaService.updaeTaskType01(apiEntity);
                        log.info("小品规和包结果：" + JSON.toJSONString(updaeTaskType01));
                        Integer code = updaeTaskType01.getCode();
                        if (code == 200) {
                            if ("no".equals(taskTypeCheck)) {
                                list = busiStockService.getMergeStock1(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, storTypeNos, busiPlan.getBinv(), busiPlan.getSupplierCode(), macBIn);
                            } else {
                                list = busiStockService.getMergeStock2(warehouseCode, materialCode, busiPlan.getBatchNo(), imGoodsType, "lp", storTypeNos);
                            }
                        } else {
                            log.info("小品规和包失败！！！！");
                            return false;
                        }
                    }
                }
                log.info("生成发料，排除设备成功！");
                goodsType = goods.getGoodsType();
                List<String> list1 = new ArrayList<>();
                Map<String, List<BusiStock>> storTypeMap = new HashMap<>();
                String supplierCode = busiPlan.getSupplierCode();
                if (!CollectionUtils.isEmpty(list)) {
                    storTypeMap = list.stream().collect(Collectors.groupingBy(BusiStock::getStorTypeNo, Collectors.toList()));

                    Set<String> strings = storTypeMap.keySet();
                    list1 = strings.stream().sorted(((o1, o2) -> Integer.parseInt(o2) - Integer.parseInt(o1)))
                            .collect(Collectors.toList());

                    supplierCode = list.get(0).getSupplierCode();
                }
                outer:
                for (String s : list1) {
                    ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(s, warehouseCode);
                    BigDecimal tranNum = BigDecimal.ZERO;
                    if (BASE_GOODS_PROPERTY_TYPE.equals(goods.getGoodsProperty())) {
                        BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(warehouseCode, materialCode, supplierCode, BASE_STORETYPE_JIPEI);
                        tranNum = new BigDecimal(goodsTrans.getTransportNum1());
                    }
                    List<BusiStock> stocks = storTypeMap.get(s);
                    stocks.stream().filter(listtemp::contains).collect(Collectors.toList());
                    Map<String, List<BusiStock>> listMap = new HashMap<>();
                    if ("300".equals(s)) {
                        listMap = stocks.stream().collect(Collectors.groupingBy(item -> {
                            String substring = item.getStorageCode().substring(0, 3);
                            String str = "";
                            if ("001".equals(substring) || "002".equals(substring)) {
                                str = "1";
                            } else if ("003".equals(substring) || "004".equals(substring)) {
                                str = "2";
                            } else if ("005".equals(substring) || "006".equals(substring)) {
                                str = "3";
                            }
                            return str;
                        }));
                    } else {
                        listMap.put("1", stocks);
                    }
                    // 通过行统计库存条数多的先出
                    Map<String, List<BusiStock>> storageCodeMap = stocks.stream().collect(Collectors.groupingBy(BusiStock::getStorageCode, Collectors.toList()));
                    Comparator<Double> keyComparator = new Comparator<Double>() {
                        @Override
                        public int compare(Double o1, Double o2) {
                            return o2.compareTo(o1);
                        }
                    };
                    Map<Double, List<BusiStock>> treeMap = new TreeMap<>(keyComparator);
                    for (Map.Entry<String, List<BusiStock>> entry : listMap.entrySet()) {
                        String key = entry.getKey();
                        Double size = Double.parseDouble(entry.getValue().size() + "");
                        if ("2".equals(key)) {
                            size = size * 0.68;
                        }
                        if (treeMap.containsKey(size)) {
                            List<BusiStock> list2 = treeMap.get(size);
                            list2.addAll(entry.getValue());
                            treeMap.put(size, list2);
                        } else {
                            treeMap.put(size, entry.getValue());
                        }
                    }
                    LocalDate now = LocalDate.now();
                    for (Map.Entry<Double, List<BusiStock>> entry : treeMap.entrySet()) {
                        stocks = entry.getValue();
                        if (storTypeNos.equals(TASK_300)) {
                            LambdaQueryWrapper<ConfStorType> queryWrapper = new LambdaQueryWrapper<>();
                            queryWrapper.eq(ConfStorType::getStorTypeNo, storTypeNos);
                            List<ConfStorType> typeList = storTypeService.list(queryWrapper);
                            Comparator<BusiStock> comparator = Comparator.comparing(stock -> stock.getStockNum());
                            if (CollectionUtil.isNotEmpty(typeList)) {
                                ConfStorType storType = typeList.get(0);
                                if (StringUtils.isNotEmpty(storType.getAttr3())) {
                                    switch (storType.getAttr3()) {
                                        case "A":
                                            // 这里启用出库排序策略，先入先出
                                            ListUtils.movingType(stocks, confStockTye1, null, null);
                                            Collections.sort(stocks, (stock1, stock2) -> Optional.ofNullable(stock1.getProduceBatchNo()).orElse(now.toString()).compareTo(Optional.ofNullable(stock2.getProduceBatchNo()).orElse(now.toString())));
                                            break;
                                        case "B":
                                            // 根据stockNum做升序，散盘先出
                                            Collections.sort(stocks, comparator.thenComparing((stock1, stock2) ->Optional.ofNullable(stock1.getStockNum()).orElse(BigDecimal.ZERO).compareTo(Optional.ofNullable(stock2.getStockNum()).orElse(BigDecimal.ZERO))));
                                            break;
                                        case "C":
                                            // 根据stockNum做升序，散盘先出
                                            Collections.sort(stocks, comparator.thenComparing((stock1, stock2) ->Optional.ofNullable(stock1.getStockNum()).orElse(BigDecimal.ZERO).compareTo(Optional.ofNullable(stock2.getStockNum()).orElse(BigDecimal.ZERO))));
                                            // 这里启用出库排序策略，先入先出
                                            ListUtils.movingType(stocks, confStockTye1, null, null);
                                            Collections.sort(stocks, (stock1, stock2) -> Optional.ofNullable(stock1.getProduceBatchNo()).orElse(now.toString()).compareTo(Optional.ofNullable(stock2.getProduceBatchNo()).orElse(now.toString())));
                                            break;
                                        default:
                                            // 这里启用出库排序策略，先入先出
                                            ListUtils.movingType(stocks, confStockTye1, null, null);
                                            Collections.sort(stocks, (stock1, stock2) -> Optional.ofNullable(stock1.getProduceBatchNo()).orElse(now.toString()).compareTo(Optional.ofNullable(stock2.getProduceBatchNo()).orElse(now.toString())));
                                            // 根据stockNum做升序，散盘先出
                                            Collections.sort(stocks, comparator.thenComparing((stock1, stock2) ->Optional.ofNullable(stock1.getStockNum()).orElse(BigDecimal.ZERO).compareTo(Optional.ofNullable(stock2.getStockNum()).orElse(BigDecimal.ZERO))));
                                    }
                                }else {
                                    // 这里启用出库排序策略，先入先出
                                    ListUtils.movingType(stocks, confStockTye1, null, null);
                                    Collections.sort(stocks, (stock1, stock2) -> Optional.ofNullable(stock1.getProduceBatchNo()).orElse(now.toString()).compareTo(Optional.ofNullable(stock2.getProduceBatchNo()).orElse(now.toString())));
                                    // 根据stockNum做升序，散盘先出
                                    Collections.sort(stocks, comparator.thenComparing((stock1, stock2) ->Optional.ofNullable(stock1.getStockNum()).orElse(BigDecimal.ZERO).compareTo(Optional.ofNullable(stock2.getStockNum()).orElse(BigDecimal.ZERO))));
                                }
                            }
                        } else {
                            // 这里启用出库排序策略，先入先出
                            ListUtils.movingType(stocks, confStockTye1, null, null);
                            Collections.sort(stocks, (stock1, stock2) -> Optional.ofNullable(stock1.getProduceBatchNo()).orElse(now.toString()).compareTo(Optional.ofNullable(stock2.getProduceBatchNo()).orElse(now.toString())));
                        }
                        log.info("生成发料，排序成功！");
                        for (BusiStock busiStock : stocks) {
                            List<BusiStock> stockList = stocks.stream().filter(item -> item.getStorageCode().endsWith("1")).collect(Collectors.toList());
                            // 生成之前在查询一次防止库存不存在或变动
                            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                            qwStockWv.eq(BusiStockWv::getUniqueNo, busiStock.getUniqueNo());
                            qwStockWv.gt(BusiStockWv::getStockNum, 0);
                            List<BusiStockWv> uniques = stockWvService.list(qwStockWv);
                            if (uniques == null || uniques.isEmpty()) {
                                continue;
                            } else {
                                BusiStockWv stockWv = uniques.get(0);
                                if (stockWv.getStockNum().compareTo(busiStock.getStockNum()) != 0) {
                                    continue;
                                }
                            }
                            if ("300".equals(busiStock.getStorTypeNo())) {
                                if (stockList.size() > 0){
                                    String storageCode = busiStock.getStorageCode();
                                    storageCode = storageCode.substring(0, storageCode.length() - 1) + "1";
                                    if (busiStock.getStorageCode().endsWith("2")) {
                                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                                        qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                                        qwTaskIm.in(BusiTaskIm::getTaskStatus, "zxz", "dzx", "wwc");
                                        qwTaskIm.eq(BusiTaskIm::getTarStorage, storageCode);
                                        int count1 = busiTaskImService.count(qwTaskIm);
                                        List<BusiStock> list2 = storageCodeMap.get(storageCode);

                                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm1 = new LambdaQueryWrapper<>();
                                        qwTaskIm1.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                                        qwTaskIm1.in(BusiTaskIm::getTaskStatus, "zxz", "dzx", "wwc");
                                        qwTaskIm1.eq(BusiTaskIm::getSourceStorage, storageCode);
                                        int count2 = busiTaskImService.count(qwTaskIm1);
                                        List<BusiStock> list3 = storageCodeMap.get(storageCode);

                                        LambdaQueryWrapper<VHlBinGoodsStock> queryWrapper = new LambdaQueryWrapper<>();
                                        queryWrapper.eq(VHlBinGoodsStock::getBinNo, storageCode);
                                        queryWrapper.isNotNull(VHlBinGoodsStock::getMaterialCode);
                                        List<VHlBinGoodsStock> binGoodsStockList = binGoodsStockService.list(queryWrapper);
                                        log.info("仓位storageCode 1 :" + count1 + "深度2：" + JSON.toJSONString(list2));
                                        log.info("仓位storageCode 2 :" + count2 + "深度2：" + JSON.toJSONString(list3));
                                        if (list2 != null && !list2.isEmpty() || count1 > 0) {
                                            log.info("仓位1" + busiStock.getStorageCode() + "深度1有上架或有库存跳过发料");
                                            continue;
                                        }
                                        if (CollectionUtil.isNotEmpty(binGoodsStockList)) {
                                            log.info("仓位2" + busiStock.getStorageCode() + "深度1有库存跳过发料");
                                            continue;
                                        }
                                        if (list3 != null && !list3.isEmpty() || count2 > 0) {
                                            log.info("仓位3" + busiStock.getStorageCode() + "深度1有发料或有库存跳过发料");
                                            continue;
                                        }
                                        if (count1 > 0) {
                                            log.info("仓位4" + busiStock.getStorageCode() + "深度1有上架或有库存跳过发料");
                                            continue;
                                        }
                                        if (count2 > 0) {
                                            log.info("仓位5" + busiStock.getStorageCode() + "深度1有上架或有库存跳过发料");
                                            continue;
                                        }
                                    } else {
                                        storageCodeMap.remove(storageCode);
                                    }
                                }
                            }
                            log.info(omNo + ":该单发料储位--" + busiStock.getStorageCode());
                            BigDecimal useableNum = busiStock.getStockNum();
                            while (useableNum.compareTo(BigDecimal.ZERO) > 0) {
                                BigDecimal trNum = BigDecimal.ZERO;
                                if (!zts.contains(om.getOmType()) || !isnotgoodsztfaliao) {
                                    if (useableNum.compareTo(tranNum) >= 0 && tranNum.compareTo(BigDecimal.ONE) > 0) {
                                        trNum = tranNum;
                                        useableNum = useableNum.subtract(tranNum);
                                    } else {
                                        trNum = useableNum;
                                        useableNum = BigDecimal.ZERO;
                                    }
                                } else {
                                    trNum = useableNum;
                                    useableNum = BigDecimal.ZERO;
                                }
                                String taskType;
                                temp = planNum.subtract(trNum);
                                BigDecimal tasknum = new BigDecimal("0");
                                BigDecimal UseableNum = new BigDecimal("0");
                                int a = temp.compareTo(BigDecimal.ZERO);
                                Boolean isbreak = false;
                                if (a == -1 || a == 0) {
                                    isbreak = true;
                                    if (!zts.contains(om.getOmType()) || isnotgoodsztfaliao) {
                                        actualNum = planNum;
                                        UseableNum = trNum.subtract(planNum);
                                        tasknum = planNum;
                                    } else {
                                        actualNum = trNum;
                                        tasknum = trNum;
                                    }
                                } else {
                                    actualNum = actualNum.add(trNum);
                                    UseableNum = BigDecimal.ZERO;
                                    tasknum = trNum;
                                    planNum = planNum.subtract(tasknum);
                                }
                                //计划数量小于等于可用数量 直接取计划数量，更新可用数量
                                //计划数量大于可用数量，取可用数量，更新可用数量。
                                BusiTaskIm busiTaskIm = new BusiTaskIm();
                                busiTaskIm.setFxFlag(om.getOmType());
                                busiTaskIm.setLinkNo(busiPlan.getOmNo());
                                busiTaskIm.setLinkLineItemNo(busiPlan.getLineItemNo());
                                busiTaskIm.setLinkType(om.getOmType());
                                busiTaskIm.setMaterialCode(busiStock.getMaterialCode());
                                busiTaskIm.setMaterialName(busiStock.getMaterialName());
                                busiTaskIm.setTaskNum(tasknum);
                                BigDecimal stackNum = tasknum;
                                if (BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(goods.getGoodsProperty())) {
                                    stackNum = busiStockService.getSumStockNumByStackNo(null, null, busiStock.getStackNo());
                                    busiTaskIm.setAttr2(stackNum.intValue() + "");
                                }
                                busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                                busiTaskIm.setSupplierCode(busiStock.getSupplierCode());
                                busiTaskIm.setSupplierName(busiStock.getSupplierName());
                                busiTaskIm.setStackNo(busiStock.getStackNo());
                                busiTaskIm.setSourceStackNo(busiStock.getStackNo());

                                String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
                                busiTaskIm.setTaskNo(taskNo);
                                busiTaskIm.setSourceStorage(busiStock.getStorageCode());
                                busiTaskIm.setSourceType(busiStock.getStorTypeNo());
                                taskType = getTaskType(busiStock, goodsType, goods.getGoodsProperty(), omType);
                                if (!BASE_GOODS_PROPERTY_TYPE.equals(goods.getGoodsProperty())) {
                                    busiTaskIm.setAttr1(UseableNum.compareTo(BigDecimal.ZERO) == 0 ? FALIAO_IS_FULFILL_JH : "");
                                }
                                busiTaskIm.setFxFlag(om.getOmType());
                                busiTaskIm.setTaskUnit(busiStock.getUnit());
                                busiTaskIm.setReqUser(login.getWorkNo());
                                busiTaskIm.setImBatchNo(busiStock.getImBatchNo());
                                busiTaskIm.setProduceBatchNo(busiStock.getProduceBatchNo());

                                busiTaskIm.setTaskType(taskType);
                                busiTaskIm.setReqTime(DateUtils.getDate());
                                busiTaskIm.setPriority(StringUtils.isBlank(om.getPriority()) ? "0" : om.getPriority());
                                busiTaskIm.setOperTime(new Date());
                                busiTaskIm.setImGoodsType(busiStock.getUseType());
                                busiTaskIm.setWarehouseCode(warehouseCode);
                                busiTaskIm.setImDate(busiStock.getImDate());
                                if (!wmsCheckUtil.getProdLw()) {
                                    busiTaskIm.setDealStatus("111");
                                }
                                String storTypeNo = busiStock.getStorTypeNo();
                                if (StringUtils.isNotEmpty(busiPlan.getExpressNo())) {
                                    busiTaskIm.setExpressNo(busiPlan.getExpressNo());
                                }
                                if (StringUtils.isNotEmpty(busiPlan.getOmsOrderid())) {
                                    busiTaskIm.setOmsOrderid(busiPlan.getOmsOrderid());
                                } else if (StringUtils.isNotEmpty(om.getOmsOrderid())) {
                                    busiTaskIm.setOmsOrderid(om.getOmsOrderid());
                                }
                                String tarStorageType = "";
                                // 获取存储类型方法
                                String tarStorType = "";
                                String priority = om.getPriority();
                                if (wmsCheckUtil.getProdHL()) {
                                    priority = "0";
                                }
                                tarStorType = getWhStrategy(warehouseCode, taskType, goodsType, busiStock.getStorageType(), priority, om.getOmType());
                                ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, tarStorType, null, null, null, null, null, null, null, null);
                                if (StringUtils.isBlank(tarStorType)) {
                                    throw new JeecgBootException(String.format("T005(23):%s:%s:%s:%s:%s:%s:未找到当前任务存储类型",warehouseCode,taskType,goodsType,busiStock.getStorageType(),priority,om.getOmType()));
                                }
                                tarStorageType = confStockTye.getStockType();
                                if (STOCK_STATUS_XX.equals(tarStorageType) || STOCK_STATUS_LP.equals(tarStorageType)) {
                                    tarStorageType = STOCK_STATUS_ZY;
                                }

                                String binNo = "";
                                //HL binType 仓位类型，reqCode 请求任务号
                                if (wmsCheckUtil.getProdHL()) {
                                    binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType, materialCode, busiTaskIm.getSupplierCode(), StringUtil.isNotEmpty(om.getAttr1()) ? om.getAttr1() : TASK_BIN_H, "1", null);
                                } else {
                                    binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType, materialCode, busiTaskIm.getSupplierCode(), null, null, null);
                                }
                                if (StringUtils.isBlank(binNo)) {
                                    // 获取仓位方法
                                    binNo = imService.getOmBinNo(warehouseCode, tarStorType);
                                }
                                if (TASK_TYPE_FANBAO.equals(taskType)) {
                                    busiTaskIm.setTarType(busiTaskIm.getSourceType());
                                    busiTaskIm.setTarStorage(busiTaskIm.getSourceStorage());
                                } else {
                                    busiTaskIm.setTarType(tarStorType);
                                    if (wmsCheckUtil.getProdHL()) {
                                        busiTaskIm.setTarStorage(om.getAttr5());
                                    } else {
                                        busiTaskIm.setTarStorage(binNo);
                                    }
                                }
                                busiTaskIm.setTaskStatus(TASK_STATUS_WWC);

                                busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);
                                busiTaskIm.setWorkClass(bc);
                                busiTaskIm.setWorkClassDate(om.getPlanTime());
                                if (wmsCheckUtil.getProdHL()) {
                                    LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
                                    wrapper.eq(BusiOm::getOmNo, busiTaskIm.getLinkNo());
                                    BusiOm one = busiOmService.getOne(wrapper);
                                    if (Objects.nonNull(one)) {
                                        if (StringUtils.isNotEmpty(one.getAttr1()) && one.getOmType().equals(TASK_OM_DBCK2B)) { //移库
                                            if (one.getAttr1().equals(TASK_BIN_L)) {
                                                busiTaskIm.setTarType(TASK_500);
                                                busiTaskIm.setTarStorage(TASK_BIN_L_L001);
                                                busiTaskIm.setAttr7(TASK_BIN_H);
                                                busiTaskIm.setAttr8(TASK_BIN_L);
                                                busiTaskIm.setUseType(TASK_TY_1);
                                            } else if (one.getAttr1().equals(TASK_BIN_M)) {
                                                busiTaskIm.setTarType(TASK_400);
                                                busiTaskIm.setTarStorage(TASK_BIN_M_M001);
                                                busiTaskIm.setAttr7(TASK_BIN_H);
                                                busiTaskIm.setAttr8(TASK_BIN_M);
                                                busiTaskIm.setUseType(TASK_TY_1);
                                            } else if (one.getAttr1().equals(TASK_BIN_H)) {
                                                busiTaskIm.setTarType(TASK_300);
                                                //推荐储位
                                                binNo = wmsGoodsUtil.getFixedBinNoSup(busiTaskIm.getWarehouseCode(), TASK_300, busiTaskIm.getMaterialCode(), busiTaskIm.getSupplierCode(), null, TASK_BIN_H, "1", null, null);
                                                busiTaskIm.setTarStorage(binNo);
                                                busiTaskIm.setAttr7(TASK_BIN_L);
                                                busiTaskIm.setAttr8(TASK_BIN_H);
                                                busiTaskIm.setUseType(TASK_TY_1);
                                            } else if (one.getAttr1().equals(TASK_BIN_HH)) {
                                                busiTaskIm.setTarType(TASK_300);
                                                //推荐储位
                                                binNo = wmsGoodsUtil.getFixedBinNoSup(busiTaskIm.getWarehouseCode(), TASK_300, busiTaskIm.getMaterialCode(), busiTaskIm.getSupplierCode(), null, TASK_BIN_H, om.getAttr5(), null, null);
                                                busiTaskIm.setTarStorage(binNo);
                                                busiTaskIm.setAttr7(TASK_BIN_H);
                                                busiTaskIm.setAttr8(TASK_BIN_H);
                                                busiTaskIm.setUseType(TASK_TY_1);
                                            }
                                        } else if (StringUtils.isNotEmpty(one.getAttr1()) && one.getOmType().equals(TASK_OM_DBCKYK)) { //小品规移库
                                            if (one.getAttr1().equals(TASK_BIN_Z)) {
                                                busiTaskIm.setTarType(TASK_700);
                                                busiTaskIm.setTarStorage(TASK_BIN_Z_Z001);
                                                busiTaskIm.setAttr7(TASK_BIN_L);
                                                busiTaskIm.setAttr8(TASK_BIN_Z);
                                                busiTaskIm.setUseType(TASK_TY_1);
                                            } else if (one.getAttr1().equals(TASK_BIN_H)) {
                                                busiTaskIm.setTarType(TASK_300);
                                                //推荐储位
                                                binNo = wmsGoodsUtil.getFixedBinNoSup(busiTaskIm.getWarehouseCode(), TASK_300, busiTaskIm.getMaterialCode(), busiTaskIm.getSupplierCode(), null, TASK_BIN_H, "1", null, null);
                                                busiTaskIm.setTarStorage(binNo);
                                                busiTaskIm.setAttr7(TASK_BIN_L);
                                                busiTaskIm.setAttr8(TASK_BIN_H);
                                                busiTaskIm.setUseType(TASK_TY_1);
                                                String substring = busiTaskIm.getTarStorage().substring(0, 3);
                                                if (substring.equals("001") || substring.equals("002")) {
                                                    busiTaskIm.setEquipmentcode("SC1");
                                                }
                                                if (substring.equals("003") || substring.equals("004")) {
                                                    busiTaskIm.setEquipmentcode("SC2");
                                                }
                                                if (substring.equals("005") || substring.equals("006")) {
                                                    busiTaskIm.setEquipmentcode("SC3");
                                                }
                                            }
                                        } else if (one.getOmType().equals(TASK_OM_HPD)) { //立库盘点
                                            busiTaskIm.setTarType(TASK_320);
                                            //推荐储位
//                                            binNo = wmsGoodsUtil.getFixedBinNoSup(busiTaskIm.getWarehouseCode(), TASK_320,busiTaskIm.getMaterialCode(),busiTaskIm.getSupplierCode(),null,TASK_BIN_P,null,null);
                                            busiTaskIm.setTarStorage(TASK_BIN_P_P001);
                                            busiTaskIm.setAttr7(TASK_BIN_H);
                                            busiTaskIm.setAttr8(TASK_BIN_S);
                                            busiTaskIm.setUseType(TASK_TY_1);
                                        } else if (StringUtils.isNotEmpty(one.getAttr1()) && one.getOmType().equals(TASK_OM_ZYK)) { //皱烟库移库
                                            if (one.getAttr1().equals(TASK_BIN_L)) {
                                                busiTaskIm.setTarType(TASK_500);
                                                busiTaskIm.setTarStorage(TASK_BIN_L_L001);
                                                busiTaskIm.setAttr7(TASK_BIN_Z);
                                                busiTaskIm.setAttr8(TASK_BIN_L);
                                                busiTaskIm.setUseType(TASK_TY_1);
                                            }
                                        } else {
                                            //归位类型，下架目标类型
                                            busiTaskIm.setTarType(busiTaskIm.getTarType());
                                            //目标仓位500：小品规，400倍速链
                                            if (busiTaskIm.getTarType().equals(TASK_500)) {
                                                busiTaskIm.setTarStorage(TASK_BIN_L_L001);
                                                busiTaskIm.setAttr7(TASK_BIN_H);
                                                busiTaskIm.setAttr8(TASK_BIN_L);
                                            } else if (busiTaskIm.getTarType().equals(TASK_400)) {
                                                busiTaskIm.setTarStorage(TASK_BIN_M_M001);
                                                busiTaskIm.setAttr7(TASK_BIN_H);
                                                busiTaskIm.setAttr8(TASK_BIN_M);
                                            }
                                        }
                                        String priorityValue = one.getPriority();
                                        String storageCode = busiTaskIm.getSourceStorage();
                                        if (StringUtils.isNotEmpty(storageCode) && storageCode.endsWith(TASK_TY_2)) {
                                            storageCode = storageCode.substring(0, storageCode.length() - 1) + "1";
                                            LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
                                            qwStock.eq(BusiStockWv::getStorageCode, storageCode);
                                            qwStock.eq(BusiStockWv::getStorageType, STOCK_STATUS_LP);
                                            qwStock.gt(BusiStockWv::getStockNum, 0);
                                            int count1 = stockWvService.count(qwStock);
                                            if (count1 > 0) {
                                                priorityValue = "888";
                                            }
                                        }
                                        busiTaskIm.setPriority(StringUtils.isNotBlank(priorityValue) ? priorityValue : "0");
                                        //HL 设备
                                        if (StringUtils.isNotEmpty(busiTaskIm.getAttr7()) && busiTaskIm.getAttr7().equals(TASK_BIN_H) || StringUtils.isNotEmpty(busiTaskIm.getAttr8()) && busiTaskIm.getAttr8().equals(TASK_BIN_H) && StringUtils.isNotEmpty(busiTaskIm.getSourceStorage())) {
                                            String substring = busiTaskIm.getSourceStorage().substring(0, 3);
                                            if (substring.equals("001") || substring.equals("002")) {
                                                busiTaskIm.setEquipmentcode("SC1");
                                            }
                                            if (substring.equals("003") || substring.equals("004")) {
                                                busiTaskIm.setEquipmentcode("SC2");
                                            }
                                            if (substring.equals("005") || substring.equals("006")) {
                                                busiTaskIm.setEquipmentcode("SC3");
                                            }
                                        }
                                    }
                                    if (om.getOmType().equals(TASK_OM_KTPCK)) {
                                        busiTaskIm.setAttr8(TASK_BIN_S);
                                        busiTaskIm.setAttr7(TASK_BIN_H);
                                        busiTaskIm.setUseType(TASK_TY_1);
                                        busiTaskIm.setTarStorage(TASK_BIN_S_2001);
                                        //库区任务区分
                                        busiTaskIm.setApproUser(TASK_TY_1);
                                        //HL 设备
                                        if (StringUtils.isNotEmpty(busiStock.getStorageCode())) {
                                            String substring = busiStock.getStorageCode().substring(0, 3);
                                            if (substring.equals("001") || substring.equals("002")) {
                                                busiTaskIm.setEquipmentcode("SC1");
                                            }
                                            if (substring.equals("003") || substring.equals("004")) {
                                                busiTaskIm.setEquipmentcode("SC2");
                                            }
                                            if (substring.equals("005") || substring.equals("006")) {
                                                busiTaskIm.setEquipmentcode("SC3");
                                            }
                                        }
                                    }
                                }
                                BaseWorkTime workTime = (BaseWorkTime) wmsRedisUtil.queryConfTableType("base_work_time", materialCode, goodsType, taskType, null, null, null, null, null, null, null);
                                if (workTime == null) {
                                    throw new JeecgBootException(String.format("T005(24):%s工时未配",goodsType));
                                }
                                // 每工时能做的基础数量
                                BigDecimal hour = workTime.getStandardHour();
                                busiTaskIm.setStandardHour(hour);
                                // 根据计划数量计算工时数量
                                BigDecimal divide = imService.getWorkTime(busiTaskIm.getTaskNum(), busiTaskIm.getMaterialCode(), busiTaskIm.getWarehouseCode(), busiTaskIm.getTaskType());

                                busiTaskIm.setLimitHour(divide);
                                String operuser = imService.getOperUser(om.getPlanTime(), bc, taskType, busiPlan.getOmNo(), materialCode, om.getPriority(), divide, busiTaskIm.getWarehouseCode(), busiTaskIm.getSourceStorage(), busiTaskIm.getSupplierCode());
                                busiTaskIm.setOperUser(operuser);
                                String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), busiTaskIm.getLinkType());
                                busiTaskIm.setLineItemNo(lineItemNo);
                                i += 10;
                                busiStockService.saveFkc(busiStock, tasknum, busiTaskIm.getLinkNo());
                                pdaAsyncUtil.updateLinkTask(busiStock.getWarehouseCode(), busiStock.getStorageCode(), busiStock.getStackNo(), busiStock.getMaterialCode(), busiStock.getSupplierCode(), stackNum);
                                BusiTaskIm taskIm1 = new BusiTaskIm();
                                BeanUtils.copyProperties(busiTaskIm, taskIm1);
                                taskIm1.setTarType(taskIm1.getSourceType());
                                taskIm1.setTarStorage(taskIm1.getSourceStorage());
                                // 插入占用库存
                                String stockNo = busiStockService.saveStock(null, taskIm1, tarStorageType, tasknum, tasknum);
                                busiTaskIm.setAttr4(stockNo);
                                busiTaskIm.setApproTime(om.getEndTime());
                                if (!wmsCheckUtil.getProdLw()) {
                                    busiTaskIm.setApproUser(sysDictService.getTextByCode(CommonConstant.DICT_CODE_OM_TYPE, om.getOmType()));
                                } else {
                                    busiTaskIm.setApproUser(om.getOmType());
                                }
                                System.out.println(JSON.toJSONString(busiStock));
                                LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
                                if (StringUtils.isNotEmpty(busiStock.getProduceBatchNo())) {
                                    qwImInfo.eq(BusiImInfo::getBatchNo, busiStock.getProduceBatchNo());
                                }
                                qwImInfo.eq(BusiImInfo::getMaterialCode, busiStock.getMaterialCode());
                                qwImInfo.eq(BusiImInfo::getSupplierCode, busiStock.getSupplierCode());
                                BusiImInfo iminfo = imInfoService.getOne(qwImInfo, false);
                                if (iminfo != null && iminfo.getBoxNum() != null) {
                                    busiTaskIm.setBoxNum(iminfo.getBoxNum().intValue());
                                } else {
                                    BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(taskIm1.getWarehouseCode(), busiStock.getMaterialCode(), busiStock.getSupplierCode());
                                    if (goodsSupply != null && StringUtils.isNotBlank(goodsSupply.getEachDBoxNum())) {
                                        System.out.println("输出11111" + goodsSupply.getEachDBoxNum());
                                        try {
                                            busiTaskIm.setBoxNum((int) Double.parseDouble(goodsSupply.getEachDBoxNum()));
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    } else {
                                        busiTaskIm.setBoxNum(1);
                                    }
                                }
                                busiTaskImService.save(busiTaskIm);
                                if (BASE_STORE_TYPE_300.equals(busiTaskIm.getSourceType())) {
                                    binService.updateAttr2ByBinNo(busiTaskIm.getSourceStorage(), BUSI_DEFAULT_STATUS_1);
                                }
                                log.info("任务类型:{} 发料生成数量:{} 单号:{} 行项目:{}", taskType, busiTaskIm.getTaskNum(), omNo, busiPlan.getLineItemNo());
                                genNum = genNum.add(busiTaskIm.getTaskNum());
                                // 生成仓位资源使用表
                                resourseUseService.generateResourceBin(busiTaskIm);
                                // 生成盛具计划
                                resourcePlanService.generateStackPlan(busiTaskIm);
                                // 生成任务工时计划
                                resourcePlanService.generateWorkPlan(busiTaskIm);
                                // 生成仓位计划
                                resourcePlanService.generateBinPlan(busiTaskIm);
                                if (isbreak) {
                                    break outer;
                                }
                            }
                        }
                    }
                }
                busiPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
                busiPlan.setGenNum(busiPlan.getGenNum() != null ? busiPlan.getGenNum().add(genNum) : genNum);
                busiPlan.setCompleteNum(null);
                busiPlan.setStatus(null);
                busiOmInfoService.updateById(busiPlan);
            } catch (Exception e) {
                isgen = false;
                flag = false;
                String message = e.getMessage();
                e.printStackTrace();
                sb.append(String.format("T005(25):物料件号：%s 供应商编码：%s 失败原因：%s<br>",busiPlan.getMaterialCode(),busiPlan.getSupplierCode(),message));
            }
        }
        if (flag) {
            om.setIsGenerate(BUSI_DEFAULT_STATUS_1);
            busiOmService.updateById(om);
        } else {
            String message =String.format("T005(26):出库单号：%s<br>%s",omNo,sb.toString());
            sysBaseAPI.sendMessage("", login, login, "T005(27):生成发料任务失败！",
                    message, true);
        }
        //2,查找加工  生成分装发料任务，同时生成分装区收货任务
// TODO: 2022/4/11
        return isgen;
    }


    /**
     * 发料完成时更新出库单
     */
    public void completeOmInfo(BusiTaskIm taskIm) {
        this.completeOmInfo(taskIm, null);
    }

    /**
     * 发料完成时更新出库单
     */
    public void completeOmInfo(BusiTaskIm taskIm, BigDecimal taskNum) {
        try {
            if (taskNum == null) {
                taskNum = taskIm.getCompleteNum();
            }
            String tarType = taskIm.getTarType();
            String warehouseCode = taskIm.getWarehouseCode();
            ConfStorType storType = wmsRedisUtil.queryStorType(tarType, warehouseCode);
            int isLogic = storType.getLogicStorTypeIs() != null ? storType.getLogicStorTypeIs() : 0;
            if (isLogic == 1 || STOCK_STATUS_LP.equals(storType.getStockType())) {
                return;
            }

            String omNo = "";
            String lineItemNo = "";
            if (BUSI_STATUS_ONE.equals(taskIm.getIsYueku())) {
                String yuekuId = taskIm.getYuekuId();
                BusiTaskIm yueku = busiTaskImService.getById(yuekuId);
                if (yueku != null) {
                    omNo = yueku.getLinkNo();
                    lineItemNo = yueku.getLinkLineItemNo();
                }
            } else {
                omNo = taskIm.getLinkNo();
                lineItemNo = taskIm.getLinkLineItemNo();
            }

            BusiOmInfo omInfo = busiOmInfoService.getByLineItemNo(omNo, lineItemNo);

            if (omInfo != null) {
                BigDecimal planNum = omInfo.getPlanNum();
                BigDecimal completeNum = omInfo.getCompleteNum() != null ? omInfo.getCompleteNum() : BigDecimal.ZERO;
                completeNum = completeNum.add(taskNum);
                if (completeNum.compareTo(planNum) > 0) {
                    omInfo.setCompleteNum(planNum);
                } else {
                    omInfo.setCompleteNum(completeNum);
                }

                if (omInfo.getPlanNum().compareTo(omInfo.getCompleteNum()) <= 0) {
                    omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                    busiOmInfoService.updateById(omInfo);

                    String bcNo = omInfo.getBcNo();
                    String materialCode = omInfo.getMaterialCode();
                    if (bcNo != null) {
                        LambdaQueryWrapper<BusiDayPlan> qwDayPlan = new LambdaQueryWrapper<>();
                        qwDayPlan.eq(BusiDayPlan::getPartCode, materialCode);
                        qwDayPlan.eq(BusiDayPlan::getBcNo, bcNo);
                        List<BusiDayPlan> list = dayPlanService.list(qwDayPlan);
                        for (BusiDayPlan dayPlan : list) {
                            if (dayPlan.getNum() > 0) {
                                dayPlan.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                dayPlanService.updateById(dayPlan);
                            }
                        }
                    }

                    LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                    qwOmInfo.eq(BusiOmInfo::getOmNo, omNo);
                    qwOmInfo.eq(BusiOmInfo::getStatus, TASK_DAYPLAN_STATUS_WWC);
                    int count1 = busiOmInfoService.count(qwOmInfo);
                    if (count1 == 0) {
                        BusiOm om = busiOmService.getByOmNo(omNo);
                        if (om != null) {
                            om.setStatus(TASK_DAYPLAN_STATUS_YWC);
                            String orderTypeDict = sysDictService.getTextByCode("is_om_check_stock", "B");
                            if (orderTypeDict.equals("isAttr5")) {
                                om.setAttr5("补货完成");
                            }
                            busiOmService.updateById(om);
                        }
                    }
                } else {
                    busiOmInfoService.updateById(omInfo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getTaskType(BusiStock busiStock, String goodsType, String goodsPro, String omType) {
        if (wmsCheckUtil.getProdLw()) {
            return TASK_TYPE_FALIAO;
        }
        String storTypeNo = busiStock.getStorTypeNo();
        ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", busiStock.getWarehouseCode(), storTypeNo, null, null, null, null, null, null, null, null);
        if (confStockTye == null) {
            throw new JeecgBootException("T005(28):未找到存储类型");
        }
        String stockType = confStockTye.getStockType();
        String omTaskType = confStockTye.getOmTaskType();

        if ("5001".equals(goodsType)) {
            return TASK_TYPE_JIPEI;
        } else if ("5002".equals(goodsType) && "600".equals(storTypeNo)) {
            // TODO: 2023/4/17 修改YBJH
            return TASK_TYPE_FANBAO;
        } else if (BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(goodsPro)) {
            String omTypes = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, DICT_OM_TYPE_TASK_TYPE);
            if (omTypes == null) {
                omTypes = "";
            }
            if (omTypes.contains(omType)) {
                // 根据不同的出库类型区分是否要用整托发货
                return TASK_TYPE_FALIAO;
            }
            return TASK_TYPE_JIPEI;
        }

        if (TASK_TYPE_JIPEI.equals(omTaskType)) {
            return TASK_TYPE_JIPEI;
        }

        if (STOCK_STATUS_LP.equals(stockType)) {
            return TASK_TYPE_FALIAO;
        }

        if (STOCK_STATUS_BLP.equals(stockType)) {
            return TASK_TYPE_FALIAO;
        }

        return TASK_TYPE_FALIAO;
    }

    /**
     * 根据出库生成发料任务
     *
     * @return
     */

    public boolean generateFaliaobyOmInfo(BusiOmInfo omInfo, String workNo, String uniqueNo) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (login == null) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }
        boolean isgen = true;
        String omNo = omInfo.getOmNo();
        //1,查找计划  生成直接发料任务
        List<BusiOmInfo> listOm = new ArrayList<>();
        listOm.add(omInfo);
        // 同时生成计划管理
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getOmNo, omNo);
        BusiOm om = busiOmService.getOne(qwOm, false);
        Date planTime = om.getPlanTime();
        if (planTime == null) {
            planTime = new Date();
        }
        String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
        if (StringUtils.isBlank(taskTypeCheck)) {
            taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
        }
        String omType = om.getOmType();

        String bc = WmsUtil.getBc(planTime);
        String warehouseCode = om.getWarehouseCode();
        for (BusiOmInfo busiPlan : listOm) {
            BigDecimal genNum = BigDecimal.ZERO;
            BigDecimal actualNum = new BigDecimal("0");
            BigDecimal planNum = busiPlan.getPlanNum();//数量
            BigDecimal temp = busiPlan.getPlanNum();
            String materialCode = busiPlan.getMaterialCode();//物料编码
            if (StringUtils.isBlank(busiPlan.getImGoodsType())) {
                busiPlan.setImGoodsType(CommonConstant.STOCK_USE_TYPE_LCJ);
            }
            String goodsType = "";
            BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
            goodsType = goods.getGoodsType();
            String property = StringUtils.isNotBlank(goods.getGoodsProperty()) ? goods.getGoodsProperty() : "";

            // 根据不同的出库类型区分要从哪些存储类型出库
            String storTypeNos = null;
            if ("no".equals(taskTypeCheck)) {
                storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + property);
            } else {
                storTypeNos = sysDictService.queryDictTextByKey(DICT_CK_OM_TYPE_STOR_TYPE_NO, omType + goodsType);
            }

            List<BusiStock> list = null;
            if (StringUtils.isBlank(uniqueNo)) {
                list = busiStockService.getMergeStock1(warehouseCode, materialCode, null, busiPlan.getImGoodsType(), null, busiPlan.getBinv(), busiPlan.getSupplierCode(), null);
            } else {
                list = busiStockService.getMergeStock3(warehouseCode, null, null, null, uniqueNo);
            }
            String bcNo = busiPlan.getBcNo();
            List<String> list1 = new ArrayList<>();
            Map<String, List<BusiStock>> storTypeMap = new HashMap<>();
            String supplierCode = busiPlan.getSupplierCode();
            if (!CollectionUtils.isEmpty(list)) {
                Map<String, List<BusiStock>> listMap = list.stream().collect(Collectors.groupingBy(BusiStock::getSupplierCode, Collectors.toList()));
                List<BusiStock> stocks = listMap.get(busiPlan.getSupplierCode());
                BigDecimal sum = stocks.stream().map(BusiStock::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (planNum.compareTo(sum) > 0) {
                    for (Map.Entry<String, List<BusiStock>> entry : listMap.entrySet()) {
                        BigDecimal sum1 = entry.getValue().stream().map(BusiStock::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                        if (planNum.compareTo(sum1) <= 0) {
                            stocks = entry.getValue();
                            break;
                        }
                    }
                }

                storTypeMap = stocks.stream().collect(Collectors.groupingBy(BusiStock::getStorTypeNo, Collectors.toList()));
                Set<String> strings = storTypeMap.keySet();
                list1 = strings.stream().sorted(((o1, o2) -> Integer.parseInt(o2) - Integer.parseInt(o1)))
                        .collect(Collectors.toList());
                supplierCode = stocks.get(0).getSupplierCode();
            }
            outer:
            for (String s : list1) {
                ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(s, warehouseCode);

                BigDecimal tranNum = BigDecimal.ZERO;
                if (BASE_GOODS_PROPERTY_TYPE.equals(goods.getGoodsProperty())) {
                    BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(warehouseCode, materialCode, supplierCode, BASE_STORETYPE_JIPEI);
                    tranNum = new BigDecimal(goodsTrans.getTransportNum1());
                }

                List<BusiStock> stockList = storTypeMap.get(s);
                // 从先进先出中生产日期最早的一批中找到可以整托出货的库存，优先出
                // 根据生产日期进行分组
                Map<String, List<BusiStock>> imBatchMap = stockList.stream().collect(Collectors.groupingBy(BusiStock::getImBatchNo, Collectors.toList()));
                // 使用treeMap进行排序
                Map<String, List<BusiStock>> treeMap = new TreeMap<>(imBatchMap);
                for (Map.Entry<String, List<BusiStock>> entry : treeMap.entrySet()) {
                    List<BusiStock> stocks = entry.getValue();
                    // 这里启用出库排序策略
                    ListUtils.movingType(stocks, confStockTye1, null, null);
                    // 匹配可以整托出库的物料
                    Optional<BusiStock> first = stocks.stream().filter(item -> item.getStockNum().compareTo(busiPlan.getPlanNum()) == 0).findFirst();
                    if (first.isPresent()) {
                        List<BusiStock> arr = new ArrayList<>();
                        arr.add(first.get());
                        stocks = arr;
                    }

                    for (BusiStock busiStock : stocks) {
                        BigDecimal useableNum = busiStock.getUseableNum();

                        while (useableNum.compareTo(BigDecimal.ZERO) > 0) {
                            BigDecimal trNum = BigDecimal.ZERO;
                            if (useableNum.compareTo(tranNum) >= 0 && tranNum.compareTo(BigDecimal.ONE) > 0) {
                                trNum = tranNum;
                                useableNum = useableNum.subtract(tranNum);
                            } else {
                                trNum = useableNum;
                                useableNum = BigDecimal.ZERO;
                            }

                            String taskType = getTaskType(busiStock, goodsType, goods.getGoodsProperty(), omType);
                            temp = planNum.subtract(trNum);
                            BigDecimal tasknum = new BigDecimal("0");
                            BigDecimal UseableNum = new BigDecimal("0");
//                int a = bigdemical.compareTo(bigdemical2)
//                a = -1,表示bigdemical小于bigdemical2；a = 0,表示bigdemical等于bigdemical2；a = 1,表示bigdemical大于bigdemical2；
                            int a = temp.compareTo(BigDecimal.ZERO);
                            Boolean isbreak = false;
                            if (a == -1 || a == 0) {
                                isbreak = true;
                                actualNum = planNum;
                                UseableNum = trNum.subtract(planNum);
                                tasknum = planNum;
                            } else {
                                actualNum = actualNum.add(trNum);
                                UseableNum = BigDecimal.ZERO;
                                tasknum = trNum;
                                planNum = planNum.subtract(tasknum);
                            }
                            BusiTaskIm busiTaskIm = new BusiTaskIm();
                            busiTaskIm.setLinkNo(busiPlan.getOmNo());
                            busiTaskIm.setLinkLineItemNo(busiPlan.getLineItemNo());
                            busiTaskIm.setLinkType(om.getOmType());
                            busiTaskIm.setMaterialCode(busiStock.getMaterialCode());
                            busiTaskIm.setMaterialName(busiStock.getMaterialName());
                            busiTaskIm.setTaskNum(tasknum);
                            BigDecimal stackNum = tasknum;
                            if (BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(goods.getGoodsProperty())) {
                                stackNum = busiStockService.getSumStockNumByStackNo(null, null, busiStock.getStackNo());
                                busiTaskIm.setAttr2(stackNum.intValue() + "");
                            }
                            busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                            busiTaskIm.setSupplierCode(busiStock.getSupplierCode());
                            busiTaskIm.setSupplierName(busiStock.getSupplierName());
                            busiTaskIm.setStackNo(busiStock.getStackNo());
                            busiTaskIm.setSourceStackNo(busiStock.getStackNo());
                            busiTaskIm.setWarehouseCode(warehouseCode);
                            boolean stockFlag = stockFreezeService.checkStockFreeze(busiTaskIm);
                            if (stockFlag) {
                                continue;
                            }

                            //计划数量小于等于可用数量 直接取计划数量，更新可用数量
                            //计划数量大于可用数量，取可用数量，更新可用数量。
                            String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
                            busiTaskIm.setTaskNo(taskNo);
                            // TODO: 2022/4/10 待完善  查找目的类型和目的人员
                            busiTaskIm.setFxFlag(om.getOmType());
                            busiTaskIm.setSourceStorage(busiStock.getStorageCode());
                            busiTaskIm.setSourceType(busiStock.getStorTypeNo());
                            if (!BASE_GOODS_PROPERTY_TYPE.equals(goods.getGoodsProperty())) {
                                busiTaskIm.setAttr1(UseableNum.compareTo(BigDecimal.ZERO) == 0 ? FALIAO_IS_FULFILL_JH : "");
                            }
                            busiTaskIm.setTaskUnit(busiStock.getUnit());
                            busiTaskIm.setReqUser(login.getWorkNo());
                            busiTaskIm.setImBatchNo(busiStock.getImBatchNo());
                            busiTaskIm.setProduceBatchNo(busiStock.getProduceBatchNo());
                            busiTaskIm.setTaskType(taskType);
                            busiTaskIm.setReqTime(DateUtils.getDate());
                            busiTaskIm.setImGoodsType(busiStock.getUseType());
                            busiTaskIm.setPriority(StringUtils.isBlank(om.getPriority()) ? "0" : om.getPriority());
                            busiTaskIm.setOperTime(new Date());
                            busiTaskIm.setImDate(busiStock.getImDate());
                            if (!wmsCheckUtil.getProdLw()) {
                                busiTaskIm.setDealStatus("222");
                            }
                            String storTypeNo = busiStock.getStorTypeNo();
                            if ("no".equals(taskTypeCheck)) {
                                if ((BASE_STORETYPE_JIPEI.equals(storTypeNo)
                                        || BASE_STORETYPE_XIANBIAN.equals(storTypeNo)
                                        || "900".equals(storTypeNo)) && 0 == confStockTye1.getLogicStorTypeIs()) {
                                    busiStockService.saveFkc(busiStock.getUniqueNo(), tasknum, busiTaskIm.getLinkNo());
                                    busiTaskIm.setTarType(busiStock.getStorTypeNo());
                                    busiTaskIm.setTarStorage(busiStock.getStorageCode());
                                    busiTaskIm.setApproTime(om.getEndTime());
                                    //                                busiTaskIm.setTaskType(TASK_TYPE_FALIAO);
                                    String stock = busiStockService.saveStock(null, busiTaskIm, STOCK_STATUS_ZY, tasknum, tasknum);
                                    // 如果是线边库存的话判断一下对应的盛具上是否还有占用库存，没有的话就直接下线
                                    if (BASE_STORETYPE_XIANBIAN.equals(storTypeNo)) {
                                        List<BusiStockWv> binStockNum = stockWvService.getByStackNo(busiStock.getStackNo(), STOCK_STATUS_ZY);
                                        if (binStockNum != null && binStockNum.size() > 0) {
                                            busiStockService.saveFkc(stock, tasknum, busiTaskIm.getLinkNo());
                                            BusiStock stockXX = new BusiStock();
                                            BeanUtils.copyProperties(busiStock, stockXX);
                                            stockXX.setStockNum(tasknum);
                                            stockXX.setUseableNum(BigDecimal.ZERO);
                                            stockXX.setStackNo(null);
                                            stockXX.setStorageType(STOCK_STATUS_XX);
                                            stockXX.setStackNo("xx00001");
                                            String stockNo = WmsStockUtil.getUniqueNo(stockXX);
                                            stockXX.setUniqueNo(stockNo);
                                            busiStockService.save(stockXX); // 实际下线的数量和供应商
                                        }
                                    }
                                    busiTaskIm.setAttr3(stock);
                                    busiTaskIm.setAttr5("111");
                                    taskImHisService.saveTaskImHis(busiTaskIm, tasknum);
                                    busiTaskIm.setCompleteNum(tasknum);
                                    this.completeOmInfo(busiTaskIm);
                                    if (isbreak) {
                                        break outer;
                                    }
                                    continue;
                                }
                            }
                            String tarStorageType = "";
                            // 获取存储类型方法
                            String tarStorType = "";
                            if (CommonConstant.IM_TYPE_FXCK.equals(om.getOmType()) || CommonConstant.IM_TYPE_GYSTH.equals(om.getOmType())) {
                                tarStorType = getWhStrategy(warehouseCode, TASK_TYPE_FALIAO, goodsType, STOCK_STATUS_TH, om.getPriority(), om.getOmType());
                            } else {
                                tarStorType = getWhStrategy(warehouseCode, taskType, goodsType, STOCK_STATUS_LP, om.getPriority(), om.getOmType());
                            }
                            ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, tarStorType, null, null, null, null, null, null, null, null);
                            if (confStockTye == null) {
                                throw new JeecgBootException(String.format("T005(17):%s:%s:%s:%s:%s:%s:未找到当前任务存储类型",warehouseCode,taskType,goodsType,STOCK_STATUS_LP,om.getPriority(),om.getOmType()));
                            }
                            tarStorageType = confStockTye.getStockType();
                            if (STOCK_STATUS_XX.equals(tarStorageType) || STOCK_STATUS_LP.equals(tarStorageType)) {
                                tarStorageType = STOCK_STATUS_ZY;
                            }

                            String binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType, materialCode, busiTaskIm.getSupplierCode(), null, null, null);
                            if (org.apache.commons.lang.StringUtils.isBlank(binNo)) {
                                // 获取仓位方法
                                binNo = imService.getOmBinNo(warehouseCode, tarStorType);
                                if (StringUtils.isBlank(binNo)) {
                                    throw new JeecgBootException(String.format("T005(33):存储类型：%s未找到对应仓位！",tarStorType));
                                }
                            }
                            busiTaskIm.setApproTime(om.getEndTime());
                            if (!wmsCheckUtil.getProdLw()) {
                                busiTaskIm.setApproUser(sysDictService.getTextByCode(CommonConstant.DICT_CODE_OM_TYPE, om.getOmType()));
                            } else {
                                busiTaskIm.setApproUser(om.getOmType());
                            }
                            if (wmsCheckUtil.getProdHL()) {
                                LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
                                wrapper.eq(BusiOm::getOmNo, busiTaskIm.getLinkNo());
                                BusiOm one = busiOmService.getOne(wrapper);
                                if (Objects.nonNull(one)) {
                                    if (StringUtils.isNotEmpty(one.getAttr1())) {
                                        if (one.getAttr1().equals("L")) {
                                            busiTaskIm.setTarType("500");
                                            busiTaskIm.setTarStorage("L001");
                                            busiTaskIm.setAttr7("H");
                                            busiTaskIm.setAttr8("L");
                                            busiTaskIm.setUseType("1");
                                        } else if (one.getAttr1().equals("M")) {
                                            busiTaskIm.setTarType("400");
                                            busiTaskIm.setTarStorage("M001");
                                            busiTaskIm.setAttr7("H");
                                            busiTaskIm.setAttr8("M");
                                            busiTaskIm.setUseType("1");
                                        }
                                        //HL 设备
                                        if (busiTaskIm.getAttr7().equals("H") && StringUtils.isNotEmpty(busiTaskIm.getSourceStorage())) {
                                            String substring = busiTaskIm.getSourceStorage().substring(0, 3);
                                            if (substring.equals("001") || substring.equals("002")) {
                                                busiTaskIm.setEquipmentcode("SC1");
                                            }
                                            if (substring.equals("003") || substring.equals("004")) {
                                                busiTaskIm.setEquipmentcode("SC2");
                                            }
                                            if (substring.equals("005") || substring.equals("006")) {
                                                busiTaskIm.setEquipmentcode("SC3");
                                            }
                                        }
                                    } else {
                                        //归位类型，下架目标类型
                                        busiTaskIm.setTarType(busiTaskIm.getTarType());
                                        //目标仓位500：小品规，400倍速链
                                        if (busiTaskIm.getTarType().equals("500")) {
                                            busiTaskIm.setTarStorage("L001");
                                            busiTaskIm.setAttr7("H");
                                            busiTaskIm.setAttr8("L");
                                        } else if (busiTaskIm.getTarType().equals("400")) {
                                            busiTaskIm.setTarStorage("M001");
                                            busiTaskIm.setAttr7("H");
                                            busiTaskIm.setAttr8("M");
                                        }
                                        //HL 设备
                                        if (busiTaskIm.getAttr7().equals("H") && StringUtils.isNotEmpty(busiTaskIm.getSourceStorage())) {
                                            String substring = busiTaskIm.getSourceStorage().substring(0, 3);
                                            if (substring.equals("001") || substring.equals("002")) {
                                                busiTaskIm.setEquipmentcode("SC1");
                                            }
                                            if (substring.equals("003") || substring.equals("004")) {
                                                busiTaskIm.setEquipmentcode("SC2");
                                            }
                                            if (substring.equals("005") || substring.equals("006")) {
                                                busiTaskIm.setEquipmentcode("SC3");
                                            }
                                        }
                                    }
                                    //优先级
                                    busiTaskIm.setPriority(StringUtils.isNotBlank(one.getPriority()) ? one.getPriority() : "0");
                                }
                            } else {
                                busiTaskIm.setTarType(tarStorType);
                                busiTaskIm.setTarStorage(binNo);
                            }
                            if ("no".equals(taskTypeCheck) && TASK_TYPE_FANBAO.equals(taskType)) {
                                busiTaskIm.setTarType(busiTaskIm.getSourceType());
                                busiTaskIm.setTarStorage(busiTaskIm.getSourceStorage());
                            }
                            busiTaskIm.setImGoodsType(busiStock.getUseType());
                            busiTaskIm.setTaskStatus(TASK_STATUS_WWC);
                            busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);
                            busiTaskIm.setWorkClass(bc);
                            busiTaskIm.setWorkClassDate(om.getPlanTime());
                            BaseWorkTime workTime = (BaseWorkTime) wmsRedisUtil.queryConfTableType("base_work_time", materialCode, goodsType, taskType, null, null, null, null, null, null, null);
                            // 每工时能做的基础数量
                            BigDecimal hour = workTime.getStandardHour();
                            // 根据计划数量计算工时数量
                            BigDecimal divide = imService.getWorkTime(busiTaskIm.getTaskNum(), busiTaskIm.getMaterialCode(), busiTaskIm.getWarehouseCode(), busiTaskIm.getTaskType());

                            busiTaskIm.setStandardHour(hour);
                            busiTaskIm.setLimitHour(divide);
                            if (StringUtils.isNotBlank(workNo)) {
                                busiTaskIm.setOperUser(workNo);
                            } else {
                                String operuser = imService.getOperUser(new Date(), bc, taskType, busiPlan.getOmNo(), materialCode, om.getPriority(), divide, busiTaskIm.getWarehouseCode(), busiTaskIm.getSourceStorage(), busiTaskIm.getSupplierCode());
                                busiTaskIm.setOperUser(operuser);
                            }
                            String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), busiTaskIm.getLinkType());
                            busiTaskIm.setLineItemNo(lineItemNo);

                            busiStockService.saveFkc(busiStock.getUniqueNo(), tasknum, busiTaskIm.getLinkNo());

                            pdaAsyncUtil.updateLinkTask(busiStock.getWarehouseCode(), busiStock.getStorageCode(), busiStock.getStackNo(), busiStock.getMaterialCode(), busiStock.getSupplierCode(), stackNum);

                            BusiTaskIm taskIm1 = new BusiTaskIm();
                            BeanUtils.copyProperties(busiTaskIm, taskIm1);
                            taskIm1.setTarType(taskIm1.getSourceType());
                            taskIm1.setTarStorage(taskIm1.getSourceStorage());
                            // 插入占用库存
                            String stockNo = busiStockService.saveStock(null, taskIm1, tarStorageType, tasknum, tasknum);
                            LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
                            qwImInfo.eq(BusiImInfo::getBatchNo, busiStock.getProduceBatchNo());
                            qwImInfo.eq(BusiImInfo::getMaterialCode, busiStock.getMaterialCode());
                            qwImInfo.eq(BusiImInfo::getSupplierCode, busiStock.getSupplierCode());
                            BusiImInfo iminfo = imInfoService.getOne(qwImInfo, false);
                            if (iminfo != null && iminfo.getBoxNum() != null) {
                                busiTaskIm.setBoxNum(iminfo.getBoxNum().intValue());
                            } else {
                                BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(taskIm1.getWarehouseCode(), busiStock.getMaterialCode(), busiStock.getSupplierCode());
                                if (goodsSupply != null && goodsSupply.getEachDBoxNum() != null) {
                                    try {
                                        busiTaskIm.setBoxNum((int) Double.parseDouble(goodsSupply.getEachDBoxNum()));
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                } else {
                                    busiTaskIm.setBoxNum(1);
                                }
                            }
                            busiTaskIm.setAttr4(stockNo);
                            busiTaskImService.save(busiTaskIm);
                            genNum = genNum.add(busiTaskIm.getTaskNum());
                            // 生成盛具计划
                            resourcePlanService.generateStackPlan(busiTaskIm);
                            // 生成任务工时计划
                            resourcePlanService.generateWorkPlan(busiTaskIm);
                            // 生成仓位计划
                            resourcePlanService.generateBinPlan(busiTaskIm);
                            if (isbreak) {
                                break outer;
                            }
                        }
                    }
                }
            }
            // 库存不足生成越库任务
            if (temp.compareTo(BigDecimal.ZERO) > 0 && !wmsCheckUtil.getProdLw()) {
                String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, om.getOmType());
                BusiTaskIm busiTaskIm = new BusiTaskIm();
                busiTaskIm.setTaskNo(taskNo);
                busiTaskIm.setLinkNo(busiPlan.getOmNo());
                busiTaskIm.setLinkLineItemNo(busiPlan.getLineItemNo());
                busiTaskIm.setLinkType(om.getOmType());
                busiTaskIm.setMaterialCode(materialCode);
                busiTaskIm.setMaterialName(busiPlan.getMaterialName());
                busiTaskIm.setTaskNum(temp);
                busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                busiTaskIm.setConfirmNum(BigDecimal.ZERO);
                busiTaskIm.setSupplierCode(busiPlan.getSupplierCode());
                busiTaskIm.setSupplierName(busiPlan.getSupplierName());
                busiTaskIm.setWorkClassDate(om.getPlanTime());
                busiTaskIm.setStackNo("");
                busiTaskIm.setApproTime(om.getEndTime());
                busiTaskIm.setApproUser(sysDictService.getTextByCode(CommonConstant.DICT_CODE_OM_TYPE, om.getOmType()));
                busiTaskIm.setTaskUnit(busiPlan.getUnit());
                busiTaskIm.setReqUser(login.getWorkNo());
                busiTaskIm.setImBatchNo("");
                busiTaskIm.setWorkClass(bc);
                busiTaskIm.setTaskType(TASK_TYPE_YUEKU);
                busiTaskIm.setTaskStatus(TASK_STATUS_WWC);
                busiTaskIm.setReqTime(DateUtils.getDate());
                busiTaskIm.setImGoodsType(busiPlan.getImGoodsType());

                // 根据需求时间查询越库任务的优先级
                busiTaskIm.setPriority(om.getPriority());
                busiTaskIm.setOperTime(om.getEndTime());
                busiTaskIm.setIsYueku(BUSI_DEFAULT_STATUS_1);
                busiTaskIm.setWarehouseCode(warehouseCode);
                busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);
                String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), busiTaskIm.getLinkType());
                busiTaskIm.setLineItemNo(lineItemNo);
                busiTaskImService.save(busiTaskIm);
            }
            BusiOmInfo omInfo1 = busiOmInfoService.getByLineItemNo(busiPlan.getOmNo(), busiPlan.getLineItemNo());
            if (omInfo1 != null) {
                omInfo1.setGenNum(omInfo1.getGenNum() != null ? omInfo1.getGenNum().add(genNum) : genNum);
                busiOmInfoService.updateById(omInfo1);
            }
        }
        return isgen;
    }

    /**
     * 根据计划单号 生成加工表
     *
     * @return
     */

    public boolean generateBuisWorkbyDayPlan(BusiDayPlan plan) {
        boolean isgen = true;
        //判断是否存在BOM
        //判断是否已生成
        BaseBom baseBom = wmsGoodsUtil.getBOM(null, plan.getPartCode());
        List<SysDictItem> list = new ArrayList<>();
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode, "bagging_config");
        SysDict sysDict = sysDictService.getOne(query, false);
        if (sysDict != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDict.getId());
            list = sysDictItemService.list(query2);
            if (CollectionUtil.isNotEmpty(list)) {
                baseBom = null;
            }
        }
        if (baseBom == null) {
            return false;
        } else {
            //生成加工任务开始
            BusiWorkPage busiWorkPage = new BusiWorkPage();
            List<BusiWorkInfo> busiWorkInfoList = new ArrayList<>();
            String workNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_WORK, plan.getPlanType());
            busiWorkPage.setWorkNo(workNo);
            busiWorkPage.setLinkNo(plan.getPlanId());
            busiWorkPage.setLinkType(plan.getPlanType());
            busiWorkPage.setPlanId(plan.getPlanId());
            busiWorkPage.setPlanNo(plan.getPlanId());
            busiWorkPage.setFaliaoDate(plan.getFaliaoDate());
            busiWorkPage.setPriority(plan.getPriority());
            busiWorkPage.setWorkGoodsNo(baseBom.getMotherNo1());
            busiWorkPage.setAttr3(plan.getImGoodsType());

            // 生成总成出库之前先判断有多少lp库存，减去库存数量
            BigDecimal decimal = new BigDecimal(plan.getNum());
            if (StringUtils.isBlank(plan.getImGoodsType())) {
                plan.setImGoodsType(CommonConstant.STOCK_USE_TYPE_LCJ);
            }
            List<BusiStock> stocks = busiStockService.getMergeStock1(plan.getWhCusCode(), plan.getPartCode(), plan.getNoo(), plan.getImGoodsType(), null, null, null, null);
            if (stocks != null && stocks.size() > 0) {
                BigDecimal sum = stocks.stream().map(BusiStock::getUseableNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                decimal = decimal.subtract(sum);
            }
            if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                return isgen;
            }

            busiWorkPage.setPlanNum(decimal);
            busiWorkPage.setUnit(baseBom.getUnit());
            busiWorkPage.setWarehouseCode(plan.getWhCusCode());
            busiWorkPage.setWorkGoodsNo(plan.getPartCode());
            busiWorkPage.setMaterialName(plan.getPartName());
            busiWorkPage.setPlanTime(plan.getArriDate());
            busiWorkPage.setBcNo(plan.getBcNo());
            busiWorkPage.setSupplierCode(baseBom.getWholeSupplyNo());
            busiWorkPage.setSupplierName(baseBom.getWholeSupply());
            String supplyNo = baseBom.getWholeSupplyNo();
            BaseSupply supply = supplyService.getBySuplyCode(supplyNo);
            if (supply == null) {
                throw new JeecgBootException(String.format("T005(29):供应商不存在！",supplyNo));
            }
            busiWorkPage.setWorkType(supply.getSupplyAttr());
            busiWorkPage.setStatus(TASK_DAYPLAN_STATUS_WWC);
            List<BaseBomChildren> baseBomChildrenList = wmsGoodsUtil.getBOMChildren(baseBom.getSeq());
            int i = 10;
            for (BaseBomChildren baseBomChildren : baseBomChildrenList) {
                BusiWorkInfo busiWorkInfo = new BusiWorkInfo();
                busiWorkInfo.setMaterialCode(baseBomChildren.getSonNo1());
                busiWorkInfo.setMaterialName(baseBomChildren.getGoodsZhName());
                busiWorkInfo.setSupplierCode(baseBomChildren.getZjSupplyNo());
                busiWorkInfo.setSupplierName(baseBomChildren.getZjSupply());
                BigDecimal big3 = new BigDecimal("0");
                BigDecimal big4 = new BigDecimal(baseBomChildren.getBomNum());
                big3 = decimal.multiply(big4);
                busiWorkInfo.setAttr1(big4.intValue() + "");
                busiWorkInfo.setPlanNum(big3);
                busiWorkInfo.setUnit(baseBomChildren.getUnit());
                busiWorkInfo.setLineItemNo(Integer.toString(i));
                busiWorkInfo.setAttr3(baseBomChildren.getSonNo3());
                i = i + 10;
                busiWorkInfoList.add(busiWorkInfo);
            }
            busiWorkPage.setBusiWorkInfoList(busiWorkInfoList);
            BusiWork busiWork = new BusiWork();
            BeanUtils.copyProperties(busiWorkPage, busiWork);
            busiWorkService.saveMain(busiWork, busiWorkPage.getBusiWorkInfoList());
            //生成加工任务结束
            // 通过加工生成出库
            generateOmByJg(busiWorkPage, plan.getImGoodsType());
        }
        return isgen;
    }

    // 通过加工生成出库
    public void generateOmByJg(BusiWorkPage busiWorkPage, String imGoodsType) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setWorkNo("admin");
        }
        HashMap<String, Map<String, String>> hashMap = new HashMap<>();
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, "jiagong");
        BusiOmPage busiOmPage = new BusiOmPage();
        busiOmPage.setOmNo(code);
        busiOmPage.setPlanNo(busiWorkPage.getPlanNo());
        busiOmPage.setPlanId(busiWorkPage.getPlanId());
        busiOmPage.setEndTime(busiWorkPage.getPlanTime());
        busiOmPage.setPlanTime(busiWorkPage.getFaliaoDate());
        busiOmPage.setPlanUser(login.getWorkNo());
        busiOmPage.setRemark("");
        busiOmPage.setStatus(busiWorkPage.getStatus());
        busiOmPage.setOmType("8");
        busiOmPage.setPriority(StringUtils.isNotBlank(busiWorkPage.getPriority()) ? busiWorkPage.getPriority() : "0");
        busiOmPage.setWarehouseCode(busiWorkPage.getWarehouseCode());
        busiOmPage.setLinkNo(busiWorkPage.getWorkNo());
        busiOmPage.setLinkType(busiWorkPage.getWorkType());
        busiOmPage.setNeedDept(TASK_BUSIOM_NEED_ZZ);//需求部门
        busiOmPage.setOutmType(TASK_BUSIOM_NEED_ZJC);//出库类型
        busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_0);//是否生成发料

        List<BusiWorkInfo> list01 = busiWorkPage.getBusiWorkInfoList();
        List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
        int i = 10;
        for (BusiWorkInfo workInfo : list01) {

            BusiOmInfo busiOmInfo = new BusiOmInfo();
            busiOmInfo.setOmNo(code);
            busiOmInfo.setMaterialCode(workInfo.getMaterialCode());
            busiOmInfo.setMaterialName(workInfo.getMaterialName());
            busiOmInfo.setPlanNum(workInfo.getPlanNum());
            busiOmInfo.setUnit(workInfo.getUnit());
            busiOmInfo.setCompleteNum(new BigDecimal("0"));
            busiOmInfo.setStatus("");
            busiOmInfo.setRemark("");
            busiOmInfo.setLineItemNo(workInfo.getId());
            busiOmInfo.setLinkNo(workInfo.getWorkNo());
            busiOmInfo.setIsReverse(0);
            busiOmInfo.setSpecs("");
            busiOmInfo.setBoxNum(new BigDecimal("0"));
            busiOmInfo.setBoxNo("");
            busiOmInfo.setSupplierCode(workInfo.getSupplierCode());
            busiOmInfo.setSupplierName(workInfo.getSupplierName());
            busiOmInfo.setBcNo(busiWorkPage.getBcNo());
            if (StringUtils.isNotBlank(workInfo.getAttr3())) {
                busiOmInfo.setImGoodsType(workInfo.getAttr3());
            } else {
                busiOmInfo.setImGoodsType(imGoodsType);
            }
            busiOmInfoList.add(busiOmInfo);
        }
        busiOmPage.setBusiOmInfoList(busiOmInfoList);
        BusiOm busiOm = new BusiOm();
        BeanUtils.copyProperties(busiOmPage, busiOm);

        busiOmService.saveMain(busiOm, busiOmPage.getBusiOmInfoList());

        // 生成发料
        try {
            generateFaliaobyOm(busiOm.getOmNo());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 最终合并
    public Map<String, List<BusiDayPlan>> merge(List<BusiDayPlan> plans, ConfWave confWave, String type, String warehouseCode) {

        String sameYouxianji = confWave.getSameYouxianji();
        String sameZaiju = confWave.getSameZaiju();
        String sameXulie = confWave.getSameXulie();
        String sameBanci = confWave.getSameBanci();
        String sameWuliu = confWave.getSameWuliu();
        String sameShop = confWave.getSameShop();
        String sameBiaoji = confWave.getSameBiaoji();
        String sameTongdao = confWave.getSameTongdao();
        String sameSoodsGroup = confWave.getSameGoodsGroup();
        String sameImGoodsType = confWave.getSameImGoodsType();
        String sameTypeOfOrder = confWave.getSameTypeOfOrder();
        String supCus = confWave.getSupCus();
        String platForm = confWave.getPlatform();

        Map<String, List<BusiDayPlan>> collect = plans.stream().collect(Collectors.groupingBy(item -> {
            StringBuilder sb = new StringBuilder();
            if ("1".equals(sameYouxianji)) {
                sb.append("_").append(item.getPriority());
            }
            if ("1".equals(sameZaiju)) {
                BaseGoodsTransportStor tran = wmsGoodsUtil.getGoodsTrans(warehouseCode, item.getPartCode(), item.getSupCusCode(), "600");
                if (tran != null) {
                    String stackType = tran.getTransportName1();
                    sb.append("_").append(stackType);
                }

            }
            if ("1".equals(sameXulie)) {
                sb.append("_").append(item.getXuHao());
            }
            if ("1".equals(sameBanci)) {
                String bc = WmsUtil.getBc(item.getFaliaoDate());
                String date = item.getArriTime();
                sb.append("_").append(date).append(bc);
            }
            if ("1".equals(sameWuliu)) {
                sb.append("_").append(item.getHyProxy());
            }
            if ("1".equals(sameImGoodsType)) {
                sb.append("_").append(item.getImGoodsType());
            }
            if ("1".equals(sameTypeOfOrder)) {
                sb.append("_").append(item.getTypeoforder());
            }
            if ("1".equals(sameShop)) {
                sb.append("_").append(item.getBranLocaCode());
            }
            if ("1".equals(sameBiaoji)) {
                sb.append("_").append(item.getRemark());
            }
            if ("1".equals(sameTongdao)) {
                try {
                    List<BusiStock> list = busiStockService.getMergeStock(item.getPartCode());
                    if (!CollectionUtils.isEmpty(list)) {
                        BusiStock busiStock = list.get(0);
                        BaseBin byBinNoOrRfid = binService.getByBinNoOrRfid(busiStock.getStorageCode());
                        sb.append("_").append(byBinNoOrRfid.getBinGroup());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
            if ("1".equals(sameSoodsGroup)) {
                BaseGoods goodsGroup = wmsGoodsUtil.getGoods(item.getPartCode());
                sb.append("_").append(goodsGroup.getGoodsGroup());
            }
            if ("1".equals(supCus)) {
                sb.append("_").append(item.getSupCusCode());
            }
            if ("1".equals(platForm)) {
                sb.append("_").append(item.getPlatFormCode());
            }

            log.info("最终合并条件：{}", sb);
            return sb.toString();
        }));

        Map<String, List<BusiDayPlan>> resultMap = new HashMap<>();

        resultMap = generateBcNo(collect, type, confWave.getIsSeckill());


        return resultMap;
    }

    public Map<String, List<BusiDayPlan>> generateBcNo(Map<String, List<BusiDayPlan>> param, String type, String issecond) {
        List<BusiDayPlan> lisbc = new ArrayList<>();
        for (Map.Entry<String, List<BusiDayPlan>> entry : param.entrySet()) {
            String bcNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_DAY_PLAN, type);
            for (BusiDayPlan plan : entry.getValue()) {
                plan.setIsmiaosha(issecond);
                plan.setBcNo(bcNo);
                dayPlanService.updateById(plan);
                lisbc.add(plan);
            }
        }
        Map<String, List<BusiDayPlan>> bcMap = lisbc.stream().collect(Collectors.groupingBy(BusiDayPlan::getBcNo, Collectors.toList()));
        return bcMap;
    }

    public void generateBcNo(Map<String, List<BusiDayPlan>> param) {
        for (Map.Entry<String, List<BusiDayPlan>> entry : param.entrySet()) {
            List<BusiDayPlan> plans = entry.getValue();
            List<BusiDayPlan> planrun = new ArrayList<>();
            for (BusiDayPlan busiFactoryemp : plans) {
                boolean ishas = false;
                for (BusiDayPlan busiPlanrun : planrun) {
                    if (busiFactoryemp.getPartCode().equals(busiPlanrun.getPartCode())
                            && busiFactoryemp.getSupCusCode().equals(busiPlanrun.getSupCusCode())
                            && busiFactoryemp.getPlanType().equals(busiPlanrun.getPlanType())) {
                        if (StringUtil.isEmpty(busiFactoryemp.getNoo())
                                && StringUtil.isEmpty(busiPlanrun.getNoo())) {
                            ishas = true;
                        }
                        if (!StringUtil.isEmpty(busiFactoryemp.getNoo())
                                && !StringUtil.isEmpty(busiPlanrun.getNoo())
                                && busiFactoryemp.getNoo().equals(busiPlanrun.getNoo())) {
                            ishas = true;
                        }
                    }
                    if (ishas) {
                        busiFactoryemp.setBcNo(busiPlanrun.getBcNo());
                        dayPlanService.updateById(busiFactoryemp);
                        break;
                    }
                }
                if (!ishas) {
                    String bcNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_DAY_PLAN, BUSI_OM_TYPE_WAVE_CK);
                    busiFactoryemp.setBcNo(bcNo);
                    dayPlanService.updateById(busiFactoryemp);
                    planrun.add(busiFactoryemp);
                }
            }
        }

    }

    public BusiTaskIm generateShangxian(BusiStock stock, String binNo, String mesNo, BusiOmInfo imInfo, Map<String, List<BaseBin>> binMap) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }
        if (login == null) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }
//" 物料件号："+ busiPlan.getMaterialCode()+" 供应商编码："+ busiPlan.getSupplierCode()+" 失败原因：" +message +"<br>"
        if (!StringUtils.isNotBlank(binNo)) {
            String message = String.format("T005(30):生产订单号：%s<br>物料件号：%s 供应商编码：%s 失败原因：生产订单组件仓位为空<br>",mesNo,stock.getMaterialCode(),stock.getSupplierCode());
            sysBaseAPI.sendMessage("", login, login, "T005(34):生成上线任务失败！",
                    message, true);
            return null;
        }

        //计划数量小于等于可用数量 直接取计划数量，更新可用数量
        //计划数量大于可用数量，取可用数量，更新可用数量。
        String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, CommonConstant.GENERATE_CODE_TYPE_DEFAULT);

        String uniqueNo = stock.getUniqueNo();

        BusiTaskIm busiTaskIm = new BusiTaskIm();
        busiTaskIm.setTaskNo(taskNo);
        busiTaskIm.setLinkNo(imInfo.getOmNo());
        busiTaskIm.setLinkLineItemNo(imInfo.getLineItemNo());
        busiTaskIm.setLinkType(TASK_LINK_TYPE_RJH);
        busiTaskIm.setMaterialCode(stock.getMaterialCode());
        busiTaskIm.setMaterialName(stock.getMaterialName());


        BigDecimal stackNum = busiStockService.getSumStockNumByStackNo(null, null, stock.getStackNo());

        busiTaskIm.setAttr2(stackNum.intValue() + "");
        busiTaskIm.setTaskNum(stock.getStockNum());
        busiTaskIm.setCompleteNum(BigDecimal.ZERO);
        busiTaskIm.setSupplierCode(stock.getSupplierCode());
        busiTaskIm.setSupplierName(stock.getSupplierName());

        busiTaskIm.setSourceStorage(stock.getStorageCode());
        busiTaskIm.setSourceType(stock.getStorTypeNo());

        busiTaskIm.setStackNo(stock.getStackNo());
        busiTaskIm.setTaskUnit(stock.getUnit());
        busiTaskIm.setReqUser(USER_DATA_AUTH_ADMIN);
        busiTaskIm.setImBatchNo(stock.getImBatchNo());
        busiTaskIm.setProduceBatchNo(stock.getProduceBatchNo());

        busiTaskIm.setTaskType(TASK_TYPE_SHANGXIAN);
        busiTaskIm.setReqTime(DateUtils.getDate());
        busiTaskIm.setPriority(BUSI_DEFAULT_STATUS_0);
        busiTaskIm.setOperTime(null);
        busiTaskIm.setApproTime(new Date());
        busiTaskIm.setImGoodsType(stock.getUseType());
        busiTaskIm.setWarehouseCode(stock.getWarehouseCode());

        busiTaskIm.setTarType(BASE_STORETYPE_XIANBIAN);

        List<BaseBin> bins = binMap.get(binNo);
        if (bins != null && bins.size() > 0) {
            BaseBin bin = bins.get(0);
            busiTaskIm.setAttr1(bin.getAttr1());
        }

        busiTaskIm.setTarStorage(binNo);
        busiTaskIm.setTaskStatus(TASK_STATUS_WWC);

        busiTaskIm.setOperUser(USER_DATA_AUTH_ADMIN);

        String bc = WmsUtil.getBc(new Date());
        busiTaskIm.setWorkClass(bc);
        busiTaskIm.setWorkClassDate(new Date());


        String goodsType = "";

        BaseGoods goods = wmsGoodsUtil.getGoods(stock.getMaterialCode());
        if (goods == null) {
            log.info("物料主数据不存在：{}", stock.getMaterialCode());
            return null;
        }
        goodsType = goods.getGoodsType();

        BaseWorkTime workTime = (BaseWorkTime) wmsRedisUtil.queryConfTableType("base_work_time", stock.getMaterialCode(), goodsType, TASK_TYPE_SHANGXIAN, null, null, null, null, null, null, null);

        if (workTime == null) {
            workTime = new BaseWorkTime();
            workTime.setStandardHour(BigDecimal.ONE);
        }
        // 每工时能做的基础数量
        BigDecimal hour = workTime.getStandardHour();
        // 根据计划数量计算工时数量
        BigDecimal divide = imService.getWorkTime(busiTaskIm.getTaskNum(), busiTaskIm.getMaterialCode(), busiTaskIm.getWarehouseCode(), busiTaskIm.getTaskType());

        busiTaskIm.setStandardHour(hour);
        busiTaskIm.setLimitHour(divide);

        String lineItemNo = imService.generateTaskLineItemNo(busiTaskIm.getLinkNo(), null);
        busiTaskIm.setLineItemNo(lineItemNo);
        busiTaskIm.setLinkId(mesNo);

        boolean stockFlag = stockFreezeService.checkStockFreeze(busiTaskIm);
        if (stockFlag) {
            return null;
        }

        String operuser = imService.getOperUser(new Date(), bc, TASK_TYPE_SHANGXIAN, busiTaskIm.getLinkNo(), stock.getMaterialCode(), BUSI_DEFAULT_STATUS_0, divide, busiTaskIm.getWarehouseCode(), busiTaskIm.getSourceStorage(), busiTaskIm.getSupplierCode());
        busiTaskIm.setOperUser(operuser);

        busiTaskIm.setAttr4(stock.getUniqueNo());

        busiTaskImService.save(busiTaskIm);

        // 释放仓位资源使用表
        resourseUseService.generateResourceBin(busiTaskIm);
        // 生成仓位资源使用表
        resourseUseService.generateResourceBin(busiTaskIm);
        // 生成任务工时计划
        resourcePlanService.generateWorkPlan(busiTaskIm);
        // 生成仓位计划
        resourcePlanService.generateBinPlan(busiTaskIm);

        return busiTaskIm;
    }

    public void generateYikuTask(String stackNo) {
        List<BusiStockWv> list = stockWvService.getByStackNo(stackNo, null);
        for (BusiStockWv stockWv : list) {
            busiTaskYikuService.generateTaskYikuByStock(stockWv);
        }
    }
}
