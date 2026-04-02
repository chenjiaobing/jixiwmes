package com.base.modules.wms.busi.pdaapi;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstant2022;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseContainer;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.service.IBaseContainerService;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.impl.BaseContainerTypeServiceImpl;
import com.base.modules.wms.bms.controller.BmsApiController;
import com.base.modules.wms.bms.entity.BmsCostRuleH;
import com.base.modules.wms.bms.service.IBmsCostRuleHService;
import com.base.modules.wms.busi.controller.BusiCheckLogController;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsContainerUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.TASK_TYPE_CHUKU;
import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant.TASK_TYPE_LIHUO;
import static com.base.common.constant.CommonConstant.TASK_TYPE_XIAJIA;
import static com.base.common.constant.CommonConstant2022.TASK_TYPE_NARU;
import static com.base.common.constant.CommonConstant2022.TASK_TYPE_SHANGJIA;
import static com.base.common.constant.CommonConstant2022.*;

/**
 * @Description: PDA任务添加更新api
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "PDA任务添加更新api")
@RestController
@RequestMapping("/base/pdaPapi")
@Slf4j
public class ApiPostControler {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private IWmsPdaService wmsPdaService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiImInfoService busiImInfoService;

    @Autowired
    private IBusiTaskPandianHisService busiTaskPandianHisService;

    @Autowired
    private IBusiTaskPandianService busiTaskPandianService;
    @Autowired
    private ApiGetControler apiGetControler;
    @Autowired
    private IBusiStockService stockService;

    @Autowired
    private IActBusinessService actBusinessService;

    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private IBusiUnnormalService unnormalService;
    @Autowired
    private IBusiResourseUseService resourseUseService;
    @Autowired
    private IBusiOmInfoService busiOmInfoService;

    @Autowired
    private IBusiImService busiImService;

    @Autowired
    private IBusiScanLogService busiScanLogService;

    @Autowired
    private IBusiCheckLogService busiCheckLogService;


    @Autowired
    private BusiCheckLogController busiCheckLogController;

    @Autowired
    private IBaseContainerService baseContainerService;

    @Autowired
    private IBusiResourcePlanService busiResourcePlanService;

    @Autowired
    private IBusiPandianCmpreService pandianCmpreService;

    @Autowired
    private BdtPushInterface bdtPushInterface;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    IBusiDayPlanService busiDayPlanService;

    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    @Autowired
    private BmsApiController bmsApiController;

    @Autowired
    private IBmsCostRuleHService bmsCostRuleHService;

    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private BaseContainerTypeServiceImpl baseContainerTypeService;
    @Autowired
    private RedissonClient redissonClient;

    @AutoLog(value = "PDA任务添加更新api-任务信息更新")
    @ApiOperation(value = "PDA任务添加更新api-任务信息更新", notes = "PDA任务添加更新api-任务信息更新")
    @PostMapping(value = "/postdata")
    public Result<?> postdata(@RequestBody ApiEntity apiEntity,
                              HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        apiEntity.setUserNO(loginUser.getWorkNo());
        Object o = null;
        boolean b = true;
        long waitTime = 0;
        TreeSet<String> listKey = new TreeSet<>();
        List<RLock> listRLock = new ArrayList<>();
        String key = "WMS:POSTDATA:"+loginUser.getWorkNo();
        listKey.add(key);
        if (CommonConstant.TASK_TYPE_FANBAO_STACK_FULFIL.equals(apiEntity.getListType())) {
            String key1 = "WMS:POSTDATA:FANBAO1"+apiEntity.getQuery03();
            String key2 = "WMS:POSTDATA:FANBAO2"+apiEntity.getQuery04();
            listKey.add(key1);
            listKey.add(key2);
        }else if (TASK_TYPE_PEISONG.equals(apiEntity.getListType())
                || TASK_TYPE_SHANGJIA.equals(apiEntity.getListType())
                || TASK_TYPE_JIANYAN_ONE.equals(apiEntity.getListType())) {
            BusiTaskIm byTaskNo = busiTaskImService.getByTaskNo(apiEntity.getQuery03());
            if (byTaskNo != null) {
                String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + byTaskNo.getStackNo();
                listKey.add(rediskey1);
            }
        }else if (TASK_TYPE_FALIAO_ONE.equals(apiEntity.getListType())) {
            String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + apiEntity.getQuery05();
            listKey.add(rediskey1);
        }else if (TASK_TYPE_FALIAO_FULFIL.equals(apiEntity.getListType())) {
            String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + apiEntity.getQuery04();
            listKey.add(rediskey1);
        }else if (TASK_TYPE_JIPEI_STACK_ONE.equals(apiEntity.getListType())
                || TASK_TYPE_SHANGXIAN_STACK_ONE.equals(apiEntity.getListType())) {
            String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + apiEntity.getQuery02();
            listKey.add(rediskey1);
        }else if (TASK_TYPE_JIPEI_STACK_FULFIL.equals(apiEntity.getListType())
                || TASK_TYPE_SHANGXIAN_STACK_FULFIL.equals(apiEntity.getListType())) {
            BusiTaskIm byTaskNo = busiTaskImService.getByTaskNo(apiEntity.getQuery07());
            if (byTaskNo != null) {
                String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + byTaskNo.getStackNo();
                listKey.add(rediskey1);
            }
        }else if (CommonConstant.TASK_TYPE_NARU.equals(apiEntity.getListType())) {
            String key1 = "WMS:POSTDATA:NARU"+apiEntity.getQuery01();
            listKey.add(key1);
            waitTime = 60;
        }
        try {
            for (String s : listKey) {
                RLock lock = redissonClient.getLock(s);
                listRLock.add(lock);
                if (!lock.tryLock(waitTime, 300, TimeUnit.SECONDS)){
                    b = false;
                }
            }
            if (b){
                o = wmsPdaService.updaeTaskType01(apiEntity);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            for (RLock rLock : listRLock) {
                if (rLock.isHeldByCurrentThread()){
                    rLock.unlock();
                }
            }
        }
        if (!b){
            return Result.error("C234(01):请勿重复提交!");
        }
        return Result.OK(o);
    }


    @AutoLog(value = "bdtPDA任务添加更新api-任务信息更新")
    @ApiOperation(value = "bdtPDA任务添加更新api-任务信息更新", notes = "bdtPDA任务添加更新api-任务信息更新")
    @PostMapping(value = "/postdata2")
    @Transactional
    public Result<?> postdata2(@RequestBody ApiEntity apiEntity,
                               HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (redisUtil.hasKey(loginUser.getWorkNo())) {
            return Result.error("C234(02):请勿重复提交！");
        } else {
            redisUtil.set(loginUser.getWorkNo(), loginUser.getWorkNo(), 3);
        }
        if (StringUtils.isEmpty(apiEntity.getListType())) {
            return Result.error("C234(03):操作类型为空");
        }
        List<String> linknolist = new ArrayList<>();
        ApiEntity apiEntity1 = new ApiEntity();
        ApiEntity apiEntity2 = new ApiEntity();
        //理货详情保存
        if (TASK_TYPE_LIHUO.equals(apiEntity.getListType())) {
            BigDecimal bcrkNumber = new BigDecimal(apiEntity.getQuery16());
//            查询任务
            BusiTaskIm busiTaskIm2 = busiTaskImService.lambdaQuery()
                    .eq(BusiTaskIm::getId, apiEntity.getId()).one();
            BusiImInfo busiImInfo = busiImInfoService.lambdaQuery().
                    eq(BusiImInfo::getImNo, apiEntity.getQuery12()).
                    eq(BusiImInfo::getLineItemNo, busiTaskIm2.getLinkLineItemNo()).
                    eq(BusiImInfo::getMaterialCode, apiEntity.getQuery14()).one();
            BusiTaskIm busiTaskIm = busiTaskImService.lambdaQuery()
                    .eq(BusiTaskIm::getId, apiEntity.getId()).one();

            //用户
            apiEntity.setUserNO(apiEntity.getQuery20());
            //操作人
            apiEntity.setQuery06(apiEntity.getQuery20());
            //任务单号
            apiEntity.setQuery01(apiEntity.getQuery01());
            //生产批次
            apiEntity.setQuery02(apiEntity.getQuery02());
            //收货数量
            apiEntity.setQuery03(String.valueOf(bcrkNumber));
            //托盘号
            apiEntity.setQuery04(apiEntity.getQuery17());
            //生产日期
            apiEntity.setQuery05(apiEntity.getQuery05());
            if (StringUtils.isEmpty(apiEntity.getQuery18())) {
                apiEntity.setQuery07("");
            } else {
                apiEntity.setQuery07(apiEntity.getQuery18());
            }
            if (busiTaskIm != null) {
                //任务数量
                BigDecimal rwnum = new BigDecimal(String.valueOf(busiTaskIm.getTaskNum()));
                //已收货数量
                BigDecimal wcnum = new BigDecimal(String.valueOf(busiTaskIm.getCompleteNum()));
                //剩余数量
                BigDecimal sy = rwnum.subtract(wcnum);
                if (bcrkNumber.compareTo(sy) == 1) {
                    bcrkNumber = sy;
                }
            }
            //收货数量
            apiEntity.setQuery03(String.valueOf(bcrkNumber));
            wmsPdaService.updaeTaskType01(apiEntity);
            try {
                //修改物料长宽高重量
                BaseGoods baseGoods = wmsGoodsUtil.getGoods(busiTaskIm.getMaterialCode());
                BaseGoods baseGoods1 = new BaseGoods();
                BeanUtils.copyProperties(baseGoods,baseGoods1);
                if (baseGoods != null) {
                    baseGoods.setLongs(new BigDecimal(apiEntity.getQuery23()));
                    baseGoods.setWidths(new BigDecimal(apiEntity.getQuery24()));
                    baseGoods.setHeighs(new BigDecimal(apiEntity.getQuery25()));
                    baseGoodsService.updateById(baseGoods);
                    boolean fieldsChanged = !baseGoods1.getLongs().toString().equals(baseGoods.getLongs()) ||
                            !baseGoods1.getWidths().toString().equals(baseGoods.getLongs()) ||
                            !baseGoods1.getHeighs().toString().equals(baseGoods.getLongs());
                    if (fieldsChanged) {
                        bdtPushInterface.acceptCommodityModification(baseGoods, apiEntity.getQuery29(), busiTaskIm.getWarehouseCode());
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (busiTaskIm2 != null) {
                if (busiTaskIm2.getCompleteNum().equals(busiTaskIm2.getTaskNum())) {
                    busiImInfo.setImSta("M");
                    busiImInfoService.updateById(busiImInfo);
                }
            }
            //修改订单实时状态
            linknolist.add(apiEntity.getQuery12());
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery12());
            qw.eq(BusiTaskIm::getTaskType, TASK_TYPE_NARU);
            qw.and(wq -> wq
                    .eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC).or().eq(BusiTaskIm::getTaskStatus, "yrc"));
            List<BusiTaskIm> list = busiTaskImService.list(qw);
            LambdaQueryWrapper<BusiIm> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiIm::getImNo, apiEntity.getQuery12());
            BusiIm busiIm = busiImService.getOne(qw2, false);
            if (CollectionUtil.isNotEmpty(list)) {
                busiIm.setOrderRtStatus(LHZ);
                busiIm.setState("理货中");
                busiImService.updateById(busiIm);
            } else {
                busiIm.setOrderRtStatus(LHWC);
                busiIm.setState("理货中");
                busiImService.updateById(busiIm);
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        //推送登记费费用详情
                        HashMap<String, String> maps = new HashMap();
                        maps.put("{query1}", busiIm.getOmsOrderid());
                        bmsApiController.bmsrun("1", "", maps);
                        //理货件 、箱、托
                        bmsApiController.bmsrun("", "lhf-" + busiIm.getTallyType(), maps);

                    }
                });


            }

            //托码打印
            BigDecimal finalBcrkNumber = bcrkNumber;
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    bdtPushInterface.labelPrinting(apiEntity.getQuery01(), String.valueOf(finalBcrkNumber), "lhtm", apiEntity.getQuery17());
                }
            });
            bdtPushInterface.updateOrderStatus(linknolist, loginUser,apiEntity.getListType());//传输订单状态

        } //异常理货
        if (TASK_TYPE_YCLH.equals(apiEntity.getListType())) {
            BigDecimal bcrkNumber = new BigDecimal(apiEntity.getQuery13());
//            查询任务
            BusiTaskIm busiTaskIm = busiTaskImService.lambdaQuery()
                    .eq(BusiTaskIm::getId, apiEntity.getId()).one();
            //用户
            apiEntity.setUserNO(apiEntity.getQuery20());
            //操作人
            apiEntity.setQuery06(apiEntity.getQuery20());
            //任务单号
            apiEntity.setQuery01(apiEntity.getQuery01());
            //生产批次
            apiEntity.setQuery02(apiEntity.getQuery02());
            //收货数量
            apiEntity.setQuery03(String.valueOf(bcrkNumber));
            //托盘号
            apiEntity.setQuery04(apiEntity.getQuery17());
            //生产日期
            apiEntity.setQuery05(apiEntity.getQuery05());
            if (StringUtils.isEmpty(apiEntity.getQuery18())) {
                apiEntity.setQuery07("");
            } else {
                apiEntity.setQuery07(apiEntity.getQuery18());
            }
            if (busiTaskIm != null) {
                //任务数量
                BigDecimal rwnum = new BigDecimal(String.valueOf(busiTaskIm.getTaskNum()));
                //已收货数量
                BigDecimal wcnum = new BigDecimal(String.valueOf(busiTaskIm.getCompleteNum()));
                //剩余数量
                BigDecimal sy = rwnum.subtract(wcnum);
                if (bcrkNumber.compareTo(sy) == 1) {
                    bcrkNumber = sy;
                }
            }
            //收货数量
            apiEntity.setQuery03(String.valueOf(bcrkNumber));
            apiEntity.setListType("lihuo");
            wmsPdaService.updaeTaskType01(apiEntity);


            //修改订单实时状态
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery12());
            qw.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            qw.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
            qw.eq(BusiTaskIm::getPriority, "100");
            List<BusiTaskIm> list = busiTaskImService.list(qw);

            LambdaQueryWrapper<BusiIm> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiIm::getImNo, apiEntity.getQuery12());
            BusiIm busiIm = busiImService.getOne(qw2, false);
            if (CollectionUtil.isNotEmpty(list)) {
                busiIm.setOrderRtStatus(LHZ);

                busiImService.updateById(busiIm);
            } else {
                busiIm.setOrderRtStatus(LHWC);

                busiImService.updateById(busiIm);
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        //推送登记费费用详情
                        HashMap<String, String> maps = new HashMap();
                        maps.put("{query1}", busiIm.getOmsOrderid());
                        bmsApiController.bmsrun("1", "", maps);
                        //理货件 、箱、托
                        bmsApiController.bmsrun("", "lhf-" + busiIm.getTallyType(), maps);

                    }
                });
            }
            //托码打印
            BigDecimal finalBcrkNumber = bcrkNumber;
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    bdtPushInterface.labelPrinting(apiEntity.getQuery01(), String.valueOf(finalBcrkNumber), "lhtm", apiEntity.getQuery17());
                }
            });
            linknolist.add(apiEntity.getQuery12());
            bdtPushInterface.updateOrderStatus(linknolist, loginUser,apiEntity.getListType());//传输订单状态

            //上架
        } else if (TASK_TYPE_SHANGJIA.equals(apiEntity.getListType())) {
            //拼接的托盘
            String query01 = apiEntity.getQuery01();
            //储位
            String query02 = apiEntity.getQuery02();

            String query03 = apiEntity.getQuery03();
            String[] split = query01.split(",");
            for (String s : split) {
                List<BusiTaskIm> busiTaskImlist = busiTaskImService.lambdaQuery().eq(BusiTaskIm::getStackNo, s)
                        .eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC).eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA)
                        .eq(BusiTaskIm::getLinkNo, query03).list();
                for (BusiTaskIm busiTaskIm : busiTaskImlist) {
                    LambdaQueryWrapper<BaseGoods> qw3 = new LambdaQueryWrapper<>();
                    qw3.eq(BaseGoods::getMaterialCode, busiTaskIm.getMaterialCode());
                    qw3.eq(BaseGoods::getIsDel, 1);
                    List<BaseGoods> list = baseGoodsService.list(qw3);
                    if (CollectionUtil.isNotEmpty(list)) {
                        return Result.error(String.format("C234(04):%s物料未确认",busiTaskIm.getMaterialCode()));
                    }
                    //查询仓库配置参数表
                    ConfWhControl confWhControl = (ConfWhControl) wmsRedisUtil.queryConfTableType("conf_wh_control", busiTaskIm.getWarehouseCode(), null, null, null, null, null, null, null, null, null);
                    if (confWhControl != null) {
                        if (StringUtils.isNotEmpty(confWhControl.getTallyType()) && "1".equals(confWhControl.getTallyType())) {
                            //需要理货确认
                            LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
                            qw.eq(BusiIm::getImNo, busiTaskIm.getLinkNo());
                            BusiIm busiIm = busiImService.getOne(qw, false);
                            if (!busiIm.getState().equals(LIHUO_ZT)) {
                                return Result.error("C234(05):理货未确认");
                            }
                        } else {
                            System.out.println("不需要理货确认");
                        }
                    }
                    //操作人
                    apiEntity.setUserNO(apiEntity.getUserNO());
                    //入库预约单号
                    apiEntity.setQuery01(busiTaskIm.getLinkNo());
                    //储位
                    apiEntity.setQuery02(query02);
                    //任务单号
                    apiEntity.setQuery03(busiTaskIm.getTaskNo());
                    //是否覆盖
                    apiEntity.setQuery04("0");
                    wmsPdaService.updaeTaskType01(apiEntity);
                    linknolist.add(busiTaskIm.getLinkNo());
                }
                //修改订单实时状态
                LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
                qw.eq(BusiTaskIm::getLinkNo, busiTaskImlist.get(0).getLinkNo());
                qw.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                qw.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                List<BusiTaskIm> list = busiTaskImService.list(qw);

                LambdaQueryWrapper<BusiIm> qw2 = new LambdaQueryWrapper<>();
                qw2.eq(BusiIm::getImNo, busiTaskImlist.get(0).getLinkNo());
                BusiIm busiIm = busiImService.getOne(qw2, false);
                if (CollectionUtil.isNotEmpty(list)) {
                    busiIm.setOrderRtStatus(SJZ);
                    busiImService.updateById(busiIm);
                } else {
                    busiIm.setOrderRtStatus(SJWC);
                    busiIm.setState("已上架");
                    busiImService.updateById(busiIm);
                }
            }
            bdtPushInterface.updateOrderStatus(linknolist, loginUser,apiEntity.getListType());//传输订单状态
            busiImInfoService.updateStatePda(apiEntity.getQuery01(), "已上架");//OMS状态返回

            //下架
        } else if (TASK_TYPE_XIAJIA.equals(apiEntity.getListType())) {
            //操作人
            apiEntity1.setUserNO(apiEntity.getUserNO());
            //出库预约单号
            apiEntity1.setQuery02(apiEntity.getQuery10());
            //操作类型
            apiEntity1.setQuery03(apiEntity.getQuery13());
            //源托盘
            apiEntity1.setQuery04(apiEntity.getQuery11());
            //是否覆盖
            apiEntity1.setQuery05("0");
            //库位
            apiEntity1.setQuery06(apiEntity.getQuery14());
            //操作类型
            apiEntity1.setListType(CommonConstant.TASK_TYPE_FALIAO_FULFIL);


            LambdaQueryWrapper<BusiTaskIm> qws = new LambdaQueryWrapper();
            qws.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery10());
            qws.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            qws.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            qws.eq(BusiTaskIm::getStackNo, apiEntity.getQuery11());
            List<BusiTaskIm> list3 = busiTaskImService.list(qws);
            for (BusiTaskIm busiTaskIm : list3) {
                apiEntity2.setUserNO(apiEntity.getUserNO());
                //出库预约单号
                apiEntity2.setQuery02(apiEntity.getQuery10());
                //操作类型
                apiEntity2.setQuery03(apiEntity.getQuery13());
                //任务单号
                apiEntity2.setQuery04(busiTaskIm.getTaskNo());
                //源托盘
                apiEntity2.setQuery05(apiEntity.getQuery11());
                apiEntity2.setListType(CommonConstant.TASK_TYPE_FALIAO_ONE);
            }
            wmsPdaService.updaeTaskType01(apiEntity2);
            wmsPdaService.updaeTaskType01(apiEntity1);
            //查询出库子表底下的所有下架任务都已完成，若已完成更改子表状态
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            qw.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery10());
            qw.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            List<BusiTaskIm> list = busiTaskImService.list(qw);

            //修改订单实时状态
            LambdaQueryWrapper<BusiOm> busiOmQw = new LambdaQueryWrapper<>();
            busiOmQw.eq(BusiOm::getOmNo, apiEntity.getQuery10());
            BusiOm busiOms = busiOmService.getOne(busiOmQw, false);
            if (CollectionUtil.isNotEmpty(list)) {
                busiOms.setOrderRtStatus(XJZ);
                busiOmService.updateById(busiOms);
            } else {
                busiOms.setOrderRtStatus(XJWC);
                busiOmService.updateById(busiOms);
            }
            //找不到未完成任务将出库子表状态改成Y
            if (CollectionUtils.isEmpty(list)) {
                LambdaQueryWrapper<BusiOmInfo> qw2 = new LambdaQueryWrapper<>();
                qw2.eq(BusiOmInfo::getOmNo, apiEntity.getQuery10());
                List<BusiOmInfo> list1 = busiOmInfoService.list(qw2);
                for (BusiOmInfo busiOmInfo : list1) {
                    busiOmInfo.setOmStutas("y");
                    busiOmInfoService.updateById(busiOmInfo);
                }
            }


            LambdaQueryWrapper<BusiDayPlan> busiDayPlanqw = new LambdaQueryWrapper<>();
            busiDayPlanqw.eq(BusiDayPlan::getBcNo, apiEntity.getQuery10());
            List<BusiDayPlan> list1 = busiDayPlanService.list(busiDayPlanqw);
            for (BusiDayPlan busiDayPlan : list1) {
                linknolist.add(busiDayPlan.getOmsOrderid());
            }
            bdtPushInterface.updateOmOrderStatus(linknolist, "OFF_SHELF", "出库", "下架", TASK_TYPE_XIAJIA, "已下架", "OFF_SHELF", loginUser,"1");//修改订单状态
            //打包
        } else if (TASK_TYPE_DABAO.equals(apiEntity.getListType())) {
            apiEntity1.setListType(CommonConstant.TASK_TYPE_FANBAO_STACK_FULFIL);
            apiEntity2.setListType(CommonConstant.TASK_TYPE_FANBAO_STACK_ADD);
            //用字符串分出
            String[] split = bccl(apiEntity.getQuery19(), apiEntity.getQuery20());
            //资源计划使用集合
            List<BusiResourcePlan> busiResourcePlans = new ArrayList<>();
            if (StringUtils.isNotEmpty(apiEntity.getQuery27())) {
                //根据面单单号查询
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm1 = new LambdaQueryWrapper<>();
                qwTaskIm1.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery28());
                qwTaskIm1.eq(BusiTaskIm::getTaskType, TASK_TYPE_FANBAO);
                qwTaskIm1.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm1);
                //分组查询
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
                qwTaskIm2.eq(BusiTaskIm::getLinkNo, list.get(0).getLinkNo());
                qwTaskIm2.eq(BusiTaskIm::getTaskType, TASK_TYPE_FANBAO);
                qwTaskIm2.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
//                qwTaskIm2.groupBy(BusiTaskIm::getExpressNo);
                List<BusiTaskIm> list3 = busiTaskImService.list(qwTaskIm2);
                //查询包材类型
                BaseContainerType baseContainerType = wmsContainerUtil.getByStackNo(split[0]);
                //根据包材类型查询出
                LambdaQueryWrapper<BaseContainerType> qwb = new LambdaQueryWrapper<>();
                qwb.eq(BaseContainerType::getContainerType, baseContainerType.getContainerType());
                List<BaseContainerType> list1 = containerTypeService.list(qwb);
                for (int i = 0; i < list3.size(); i++) {
                    LambdaQueryWrapper<BusiTaskIm> qwTaskIm3 = new LambdaQueryWrapper<>();
                    qwTaskIm3.eq(BusiTaskIm::getLinkNo, list3.get(i).getLinkNo());
                    qwTaskIm3.eq(BusiTaskIm::getTaskType, TASK_TYPE_FANBAO);
                    qwTaskIm3.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                    qwTaskIm3.eq(BusiTaskIm::getExpressNo, list3.get(i).getExpressNo());
                    List<BusiTaskIm> list4 = busiTaskImService.list(qwTaskIm2);
                    if (CollectionUtil.isNotEmpty(list4)) {
                        //操作人
                        apiEntity2.setUserNO("");
                        //出库预约单号
                        apiEntity2.setQuery02(list.get(0).getLinkNo());
                        //任务操作类型
                        apiEntity2.setQuery03(list.get(0).getLinkType());
                        //托盘号
                        apiEntity2.setQuery04(list1.get(i).getContainerNo());
                        //翻包任务 添加盛具资源使用
                        wmsPdaService.updaeTaskType01(apiEntity2);
                        for (BusiTaskIm busiTaskIm2 : list4) {
                            //操作人
                            apiEntity1.setUserNO("");
                            //出库预约单号
                            apiEntity1.setQuery01(busiTaskIm2.getLinkNo());
                            //操作类型
                            apiEntity1.setQuery02(busiTaskIm2.getLinkType());
                            //任务单号
                            apiEntity1.setQuery03(busiTaskIm2.getTaskNo());
                            //托盘号
                            apiEntity1.setQuery04(list1.get(i).getContainerNo());
                            //翻包数量
                            apiEntity1.setQuery05(String.valueOf(busiTaskIm2.getTaskNum()));
                            //翻包任务完成任务
                            wmsPdaService.updaeTaskType01(apiEntity1);
                            linknolist.add(busiTaskIm2.getLinkNo());
                        }
                    }
                    //Todo 剩余翻包资源使用未插入 和 回传
                    BusiResourcePlan busiResourcePlan = new BusiResourcePlan();
                    if (CollectionUtil.isNotEmpty(list1)) {
                        //资源类型
                        busiResourcePlan.setResourceType(list1.get(i).getContainerType());
                    }
                    //计划使用数量
                    busiResourcePlan.setPlanNum(new BigDecimal("1"));
                    //仓库
                    if (CollectionUtil.isNotEmpty(list3)) {
                        busiResourcePlan.setWarehouseCode(list3.get(i).getWarehouseCode());
                        //关联单号
                        busiResourcePlan.setLinkNo(list3.get(i).getExpressNo());
                        //供应商
                        busiResourcePlan.setAttr1(list3.get(i).getSupplierCode());
                        //供应商名称
                        busiResourcePlan.setAttr2(list3.get(i).getSupplierName());
                    }
                    //包材
                    busiResourcePlan.setRemark(BAOCAI);
                    busiResourcePlans.add(busiResourcePlan);
                    for (int j = 0; j < split.length; j++) {
                        if (j == 0) {
                            continue;
                        }
                        //根据包材类型查询出
                        LambdaQueryWrapper<BaseContainerType> qwb2 = new LambdaQueryWrapper<>();
                        qwb2.eq(BaseContainerType::getContainerType, baseContainerType.getContainerType());
                        List<BaseContainerType> list12 = containerTypeService.list(qwb2);
                        BusiResourcePlan busiResourcePlan2 = new BusiResourcePlan();
                        //资源类型
                        busiResourcePlan2.setResourceType(list12.get(i).getContainerType());
                        //计划使用数量
                        busiResourcePlan2.setPlanNum(new BigDecimal("1"));
                        //仓库
                        busiResourcePlan2.setWarehouseCode(list3.get(i).getWarehouseCode());
                        //关联单号
                        busiResourcePlan2.setLinkNo(list3.get(i).getExpressNo());
                        //供应商
                        busiResourcePlan2.setAttr1(list3.get(i).getSupplierCode());
                        //供应商名称
                        busiResourcePlan2.setAttr2(list3.get(i).getSupplierName());
                        busiResourcePlans.add(busiResourcePlan2);
                    }
                }
            } else {
                //根据面单号查询出任务信息
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.and(wq -> wq
                        .eq(BusiTaskIm::getExpressNo, apiEntity.getQuery20()).
                        or().eq(BusiTaskIm::getOmsOrderid, apiEntity.getQuery20()).
                        or().eq(BusiTaskIm::getWarehouseCode, apiEntity.getQuery20()));
                qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_FANBAO);
                qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
                apiEntity1.setListType(CommonConstant.TASK_TYPE_FANBAO_STACK_FULFIL);
                apiEntity2.setListType(CommonConstant.TASK_TYPE_FANBAO_STACK_ADD);
                if (CollectionUtil.isNotEmpty(list)) {
                    //操作人
                    apiEntity2.setUserNO("");
                    //出库预约单号
                    apiEntity2.setQuery02(list.get(0).getLinkNo());
                    //任务操作类型
                    apiEntity2.setQuery03(list.get(0).getLinkType());
                    //用字符串分出
//                    split = apiEntity.getQuery19().split(",");
                    //托盘号
                    apiEntity2.setQuery04(split[0]);
                    //翻包任务 添加盛具资源使用
                    wmsPdaService.updaeTaskType01(apiEntity2);
                    for (BusiTaskIm busiTaskIm : list) {

                        apiEntity.setQuery20(busiTaskIm.getExpressNo());//用快递单号计算费用
                        //操作人
                        apiEntity1.setUserNO("");
                        //出库预约单号
                        apiEntity1.setQuery01(busiTaskIm.getLinkNo());
                        //操作类型
                        apiEntity1.setQuery02(busiTaskIm.getLinkType());
                        //任务单号
                        apiEntity1.setQuery03(busiTaskIm.getTaskNo());
                        //托盘号
                        apiEntity1.setQuery04(split[0]);
                        //翻包数量
                        apiEntity1.setQuery05(String.valueOf(busiTaskIm.getTaskNum()));
                        //翻包任务完成任务
                        wmsPdaService.updaeTaskType01(apiEntity1);
                        linknolist.add(busiTaskIm.getOmsOrderid());
                    }
                    for (String s : split) {
                        //查询盛具子表
                        BaseContainerType b = wmsContainerUtil.getByStackNo(s);
                        BusiResourcePlan busiResourcePlan = new BusiResourcePlan();
                        //资源类型
                        busiResourcePlan.setResourceType(b.getContainerType());
                        //计划使用数量
                        busiResourcePlan.setPlanNum(new BigDecimal("1"));
                        //仓库
                        busiResourcePlan.setWarehouseCode(list.get(0).getWarehouseCode());
                        //关联单号
                        busiResourcePlan.setLinkNo(list.get(0).getExpressNo());
                        //供应商
                        busiResourcePlan.setAttr1(list.get(0).getSupplierCode());
                        //供应商名称
                        busiResourcePlan.setAttr2(list.get(0).getSupplierName());
                        //包材
                        busiResourcePlan.setRemark(BAOCAI);
                        busiResourcePlanService.save(busiResourcePlan);
                        executor.execute(new Runnable() {
                            @Override
                            public void run() {
                                //查询计费规则
                                LambdaQueryWrapper<BmsCostRuleH> bmsCostRuleHqw = new LambdaQueryWrapper<>();
                                bmsCostRuleHqw.eq(BmsCostRuleH::getContName, b.getContainerType());
                                BmsCostRuleH bmsCostRuleH = bmsCostRuleHService.getOne(bmsCostRuleHqw, false);
                                if (bmsCostRuleH != null) {
                                    //推送特殊包材费费用详情
                                    HashMap<String, String> maps = new HashMap();
                                    maps.put("{query1}", apiEntity.getQuery20());
                                    bmsApiController.bmsrun(bmsCostRuleH.getContNo(), "", maps);
                                }

                            }
                        });
                    }
                }
                try {
                    // TODO: 2023/6/22 CEZ622   OK
                    bdtPushInterface.updateOmOrderStatus(linknolist, "PACKAGED", "出库", "打包", "dabao", "已打包", "PACKAGED", loginUser,"1");//修改订单状态
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            //修改订单实时状态
            LambdaQueryWrapper<BusiTaskIm> qws = new LambdaQueryWrapper<>();
            qws.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery28());
            qws.eq(BusiTaskIm::getTaskType, TASK_TYPE_FANBAO);
            qws.eq(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
            List<BusiTaskIm> lists = busiTaskImService.list(qws);

            LambdaQueryWrapper<BusiOm> busiOmQw = new LambdaQueryWrapper<>();
            busiOmQw.eq(BusiOm::getOmNo, apiEntity.getQuery28());
            BusiOm busiOms = busiOmService.getOne(busiOmQw, false);
            if (CollectionUtil.isNotEmpty(lists)) {
                busiOms.setOrderRtStatus(CommonConstant2022.DBZ);
                busiOmService.updateById(busiOms);
            } else {
                busiOms.setOrderRtStatus(CommonConstant2022.DBWC);
                busiOmService.updateById(busiOms);
            }
            busiResourcePlanService.saveBatch(busiResourcePlans);
            //称重
        } else if (CommonConstant2022.TASK_TYPE_CHENGZHONG.equals(apiEntity.getListType())) {
            apiEntity1.setListType(TASK_TYPE_JIPEI_STACK_FULFIL);
            apiEntity2.setListType(TASK_TYPE_JIPEI_STACK_ONE);
            List<BusiScanLog> busiScanLoglist = new ArrayList<>();
            if (StringUtils.isNotEmpty(apiEntity.getQuery27())) {//秒杀称重  只传入单号和重量
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getExpressNo, apiEntity.getQuery19());
                qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
                qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
                List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
                //分组查询
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
                qwTaskIm2.eq(BusiTaskIm::getLinkNo, list.get(0).getLinkNo());
                qwTaskIm2.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
                qwTaskIm2.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
                qwTaskIm2.groupBy(BusiTaskIm::getExpressNo);
                List<BusiTaskIm> list3 = busiTaskImService.list(qwTaskIm2);
                //根据
                if (CollectionUtil.isNotEmpty(list3)) {
                    for (BusiTaskIm busiTaskIm1 : list3) {
                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm3 = new LambdaQueryWrapper<>();
                        qwTaskIm3.eq(BusiTaskIm::getLinkNo, busiTaskIm1.getLinkNo());
                        qwTaskIm3.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
                        qwTaskIm3.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
                        qwTaskIm3.eq(BusiTaskIm::getExpressNo, busiTaskIm1.getExpressNo());
                        List<BusiTaskIm> list4 = busiTaskImService.list(qwTaskIm2);
                        //操作人
                        apiEntity2.setUserNO("");
                        //出库预约单号
                        apiEntity2.setQuery01(busiTaskIm1.getLinkNo());
                        //托盘号
                        apiEntity2.setQuery02(busiTaskIm1.getStackNo());
                        //翻包任务 添加盛具资源使用
                        wmsPdaService.updaeTaskType01(apiEntity2);
                        String linkNo = "";
                        String linkType = "";
                        String linkLineItemNo = "";
                        for (BusiTaskIm busiTaskIm : list4) {
                            linkNo = busiTaskIm.getLinkNo();
                            linkType = busiTaskIm.getLinkType();
                            linkLineItemNo = busiTaskIm.getLinkLineItemNo();
                            //操作人
                            apiEntity1.setUserNO("");
                            //出库预约单号
                            apiEntity1.setQuery02(busiTaskIm.getLinkNo());
                            //目的库位
                            apiEntity1.setQuery03(busiTaskIm.getTarStorage());
                            //复核数量
                            apiEntity1.setQuery04(String.valueOf(busiTaskIm.getTaskNum()));
                            //是否覆盖
                            apiEntity1.setQuery05("0");
                            //任务单号
                            apiEntity1.setQuery07(busiTaskIm.getTaskNo());
                            //翻包任务完成任务
                            wmsPdaService.updaeTaskType01(apiEntity1);
                            linknolist.add(busiTaskIm.getLinkNo());
                        }
                        //生成称重日志保存重量
                        BusiScanLog busiScanLog = new BusiScanLog();
                        busiScanLog.setScanType(DEVICE_TYPE_DEVICE_WEIGHT);
                        busiScanLog.setMarkType(DEVICE_TYPE_DEVICE_TYPE);
                        busiScanLog.setMarkNo(busiTaskIm1.getExpressNo());
                        busiScanLog.setMacId(busiTaskIm1.getStackNo());
                        busiScanLog.setOperResult(apiEntity.getQuery20());
                        busiScanLog.setRemark("");
                        busiScanLog.setLinkNo(linkNo);
                        busiScanLog.setLinkType(linkType);
                        busiScanLog.setLinkLineItemNo(linkLineItemNo);
                        busiScanLog.setLinkLineItemNo(CommonConstant2022.CHENGZHONG);
                        busiScanLoglist.add(busiScanLog);
                    }
                    busiScanLogService.saveBatch(busiScanLoglist);
                }
            } else {//单号和托盘称重  传入第一行的单号和托盘
                String query18 = apiEntity.getQuery18();//扫描的值
                String query19 = apiEntity.getQuery19();//面单
                boolean isMiandan = query18.equals(query19);
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                if (isMiandan) {
                    qwTaskIm.eq(BusiTaskIm::getExpressNo, apiEntity.getQuery19());
                } else {
                    qwTaskIm.eq(BusiTaskIm::getStackNo, apiEntity.getQuery21());//托盘号
                }
                qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
                qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
                List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
                if (CollectionUtil.isNotEmpty(list)) {
                    //操作人
//                    apiEntity2.setUserNO("");
//                    //出库预约单号
//                    apiEntity2.setQuery01(list.get(0).getLinkNo());
//                    //托盘号
//                    apiEntity2.setQuery02(list.get(0).getStackNo());
//                    //翻包任务 添加盛具资源使用
//                    wmsPdaService.updaeTaskType01(apiEntity2);
                    String linkNo = "";
                    String linkType = "";
                    String linkLineItemNo = "";
                    for (BusiTaskIm busiTaskIm : list) {
                        busiTaskIm.setCompleteNum(busiTaskIm.getTaskNum());
//                        taskIm.setAttr4(stockNo);
                        busiTaskImService.updateById(busiTaskIm);
                        //优化，不用传任务进去
                        resourseUseService.generateResourse(busiTaskIm.getWarehouseCode(), busiTaskIm.getTaskNo(), busiTaskIm.getOperUser());
                        linknolist.add(busiTaskIm.getOmsOrderid());

                        linkNo = list.get(0).getLinkNo();
                        linkType = list.get(0).getLinkType();
                        linkLineItemNo = list.get(0).getLinkLineItemNo();
                        //操作人
                        apiEntity1.setUserNO("api");
                        //出库预约单号
                        apiEntity1.setQuery02(busiTaskIm.getLinkNo());
                        //目的库位
                        apiEntity1.setQuery03(busiTaskIm.getTarStorage());
                        //复核数量
//                        apiEntity1.setQuery04(String.valueOf(busiTaskIm.getTaskNum()));
                        //是否覆盖
                        apiEntity1.setQuery05("0");
                        //任务单号
                        apiEntity1.setQuery07(busiTaskIm.getTaskNo());
                        //翻包任务完成任务
                        wmsPdaService.updaeTaskType01(apiEntity1);


                    }


                    //生成称重日志保存重量
                    BusiScanLog busiScanLog = new BusiScanLog();
                    busiScanLog.setScanType(DEVICE_TYPE_DEVICE_WEIGHT);
                    busiScanLog.setMarkType(DEVICE_TYPE_DEVICE_TYPE);
                    busiScanLog.setMarkNo(apiEntity.getQuery18());
                    busiScanLog.setMacId(apiEntity.getQuery19());   //ExpressNo
                    busiScanLog.setOperResult(apiEntity.getQuery20());
                    busiScanLog.setRemark("");
                    busiScanLog.setLinkNo(apiEntity.getQuery21());
                    busiScanLog.setLinkType(linkType);
                    busiScanLog.setLinkLineItemNo(linkLineItemNo);
                    busiScanLogService.save(busiScanLog);
                }

                try {
                    // TODO: 2023/6/22 CEZ622   OK
                    bdtPushInterface.updateOmOrderStatus(linknolist, "WEIGHED", "出库", "称重", "chengzhong", CommonConstant2022.BDTSTATE_CHENGZHONG, "WEIGHED", loginUser,"1");//修改订单状态
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            //修改订单实时状态
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getExpressNo, apiEntity.getQuery19());
            qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);

            LambdaQueryWrapper<BusiTaskIm> qws = new LambdaQueryWrapper<>();
            qws.eq(BusiTaskIm::getLinkNo, list.get(0).getLinkNo());
            qws.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            qws.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
            List<BusiTaskIm> lists = busiTaskImService.list(qws);

            LambdaQueryWrapper<BusiOm> busiOmQw = new LambdaQueryWrapper<>();
            busiOmQw.eq(BusiOm::getOmNo, list.get(0).getLinkNo());
            BusiOm busiOms = busiOmService.getOne(busiOmQw, false);
            if (CollectionUtil.isNotEmpty(lists)) {
                busiOms.setOrderRtStatus(CommonConstant2022.CZZ);
                busiOmService.updateById(busiOms);
            } else {
                busiOms.setOrderRtStatus(CommonConstant2022.CZWC);
                busiOmService.updateById(busiOms);
            }
            //装袋
        } else if (CommonConstant2022.TASK_TYPE_ZHUANGDAI.equals(apiEntity.getListType())) {
            //根据面单号和仓储单号查询出任务信息
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
//            String[] split = apiEntity.getQuery19().split(",");
            qwTaskIm.and(item->item.eq(BusiTaskIm::getExpressNo, apiEntity.getQuery19())
                    .or().eq(BusiTaskIm::getWarehouseCode, apiEntity.getQuery19())) ;
            qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_ZHUANGDAI);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            if (CollectionUtil.isNotEmpty(list)) {
                qwTaskIm.and(wq -> wq
                        .eq(BusiTaskIm::getOrderIntercept, "订单拦截取消").or().isNull(BusiTaskIm::getOrderIntercept)
                );
                List<BusiTaskIm> list2 = busiTaskImService.list(qwTaskIm);
                if (CollectionUtil.isEmpty(list2)) {
                    throw new JeecgBootException("C234(06):该单订单拦截中");
                }
                String customsClearance = list.get(0).getCustomsClearance();
                if (StringUtils.isNotEmpty(customsClearance)) {
                    throw new JeecgBootException(String.format("C234(07):该单%s中",list.get(0).getCustomsClearance()));
                }
            } else {
                throw new JeecgBootException("C234(08):暂无任务");
            }
            apiEntity1.setListType(CommonConstant.TASK_TYPE_ZHUANGDAI_STACK_FULFIL);
            apiEntity2.setListType(CommonConstant.TASK_TYPE_ZHUANGDAI_STACK_ONE);

            if (CollectionUtil.isNotEmpty(list)) {
                //查询袋子是否存在
                BaseContainerType baseContainerType = wmsContainerUtil.getByStackNo(apiEntity.getQuery20());
                //判断袋号是否已存在
                if (baseContainerType == null) {
                    //查询盛具主表
                    LambdaQueryWrapper<BaseContainer> qw2 = new LambdaQueryWrapper<>();
                    //盛具类别4是袋子
                    qw2.eq(BaseContainer::getContainerLb, "4");
                    List<BaseContainer> baseContainerlist = baseContainerService.list(qw2);
                    BaseContainerType baseContainerType1 = new BaseContainerType();
                    baseContainerType1.setContainerNo(apiEntity.getQuery20());
                    System.out.println("我是输出111"+baseContainerlist.get(0).getContainerType());
                    baseContainerType1.setContainerType(baseContainerlist.get(0).getContainerType());
                    baseContainerType1.setAttr1("装袋中");
                    //添加袋号
                    containerTypeService.save(baseContainerType1);
                    //托盘号
                    apiEntity2.setQuery04(apiEntity.getQuery20());
                } else {
                    if("已结束".equals(baseContainerType.getAttr1())){
                        throw new JeecgBootException(String.format("C234(09):%s袋号已存在",apiEntity.getQuery20()));
                    }
                }
            }

            for (BusiTaskIm busiTaskIm : list) {
                //操作人
                apiEntity2.setUserNO("");
                //出库预约单号
                apiEntity2.setQuery02(busiTaskIm.getLinkNo());
                //任务操作类型
                apiEntity2.setQuery03(busiTaskIm.getLinkType());
                //任务操作类型
                apiEntity2.setQuery04(apiEntity.getQuery20());
                //翻包任务 添加盛具资源使用
                wmsPdaService.updaeTaskType01(apiEntity2);
            }
            for (BusiTaskIm busiTaskIm : list) {
                //操作人
                apiEntity1.setUserNO("");
                //出库预约单号
                apiEntity1.setQuery01(busiTaskIm.getLinkNo());
                //操作类型
                apiEntity1.setQuery02(busiTaskIm.getLinkType());
                //任务单号
                apiEntity1.setQuery03(busiTaskIm.getTaskNo());
                //托盘号
                apiEntity1.setQuery04(apiEntity.getQuery20());
                //翻包数量
                apiEntity1.setQuery05(String.valueOf(busiTaskIm.getTaskNum()));
                //翻包任务完成任务
                wmsPdaService.updaeTaskType01(apiEntity1);
                linknolist.add(busiTaskIm.getOmsOrderid());
            }
            try {
                // TODO: 2023/6/22 CEZ622   OK
                bdtPushInterface.updateOmOrderStatus(linknolist, "BAGGED", "出库", "装袋", "zhaungdai", CommonConstant2022.BDTSTATE_zhuangdai, "BAGGED", loginUser,"1");//修改订单状态
            } catch (Exception e) {
                e.printStackTrace();
            }
            //修改订单实时状态
            LambdaQueryWrapper<BusiTaskIm> qws = new LambdaQueryWrapper<>();
            qws.eq(BusiTaskIm::getLinkNo, list.get(0).getLinkNo());
            qws.eq(BusiTaskIm::getTaskType, TASK_TYPE_ZHUANGDAI);
            qws.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
            List<BusiTaskIm> lists = busiTaskImService.list(qws);
            LambdaQueryWrapper<BusiOm> busiOmQw = new LambdaQueryWrapper<>();
            busiOmQw.eq(BusiOm::getOmNo, list.get(0).getLinkNo());
            BusiOm busiOms = busiOmService.getOne(busiOmQw, false);
            if (CollectionUtil.isNotEmpty(lists)) {
                busiOms.setOrderRtStatus(CommonConstant2022.ZDZ);
                busiOmService.updateById(busiOms);
            } else {
                busiOms.setOrderRtStatus(CommonConstant2022.ZDWC);
                busiOmService.updateById(busiOms);
            }
        }
        //出库

        //出库
        else if (CommonConstant2022.TASK_TYPE_CHUKU.equals(apiEntity.getListType())) {
            //根据面单号查询出任务信息
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.in(BusiTaskIm::getStackNo, apiEntity.getQuery19().split(","));
            qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_CHUKU);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            apiEntity1.setListType(CommonConstant.TASK_TYPE_CHUKU_STACK_FULFIL);
            apiEntity2.setListType(CommonConstant.TASK_TYPE_CHUKU_STACK_ONE);
            if (CollectionUtil.isNotEmpty(list)) {
                for (BusiTaskIm busiTaskIm : list) {
                    //操作人
                    apiEntity2.setUserNO("");
                    //出库预约单号
                    apiEntity2.setQuery01(busiTaskIm.getLinkNo());
                    //托盘号
                    apiEntity2.setQuery02(busiTaskIm.getStackNo());
                    //翻包任务 添加盛具资源使用
                    apiEntity2.setQuery07(busiTaskIm.getTaskNo());

                    wmsPdaService.updaeTaskType01(apiEntity2);

                }

                for (BusiTaskIm busiTaskIm : list) {
                    //操作人
                    apiEntity1.setUserNO("");
                    //出库预约单号
                    apiEntity1.setQuery02(busiTaskIm.getLinkNo());
                    //目的库位
                    apiEntity1.setQuery03(busiTaskIm.getTarStorage());
                    //复核数量
                    apiEntity1.setQuery04(String.valueOf(busiTaskIm.getTaskNum()));
                    //是否覆盖
                    apiEntity1.setQuery05("0");
                    //任务单号
                    apiEntity1.setQuery07(busiTaskIm.getTaskNo());
                    //翻包任务完成任务
                    wmsPdaService.updaeTaskType01(apiEntity1);
                    linknolist.add(busiTaskIm.getOmsOrderid());
                }
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        //装袋信息传输
                        bdtPushInterface.acceptOrderBoardInfo(list);//托盘号
                    }
                });
                try {
                    // TODO: 2023/6/22 CEZ622   OK
                    bdtPushInterface.updateOmOrderStatus(linknolist, "ISSUED", "出库", "已出库", TASK_TYPE_CHUKU, "已出库", "ISSUED", loginUser,"1");//修改订单状态
                } catch (Exception e) {
                    e.printStackTrace();
                }
                //修改订单实时状态
                List<BusiTaskIm> busiTaskImlist = list.stream()
                        .collect(Collectors.collectingAndThen(
                                Collectors.toCollection(() -> new TreeSet<>(
                                        Comparator.comparing(o -> o.getLinkNo()))), ArrayList::new));
                for (BusiTaskIm busiTaskIm : busiTaskImlist) {
                    LambdaQueryWrapper<BusiTaskIm> qws = new LambdaQueryWrapper<>();
                    qws.eq(BusiTaskIm::getLinkNo, busiTaskIm.getLinkNo());
                    qws.eq(BusiTaskIm::getTaskType, TASK_TYPE_CHUKU);
                    qws.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
                    List<BusiTaskIm> lists = busiTaskImService.list(qws);
                    LambdaQueryWrapper<BusiOm> busiOmQw = new LambdaQueryWrapper<>();
                    busiOmQw.eq(BusiOm::getOmNo, list.get(0).getLinkNo());
                    BusiOm busiOms = busiOmService.getOne(busiOmQw, false);
                    if (CollectionUtil.isNotEmpty(lists)) {
                        busiOms.setOrderRtStatus(CommonConstant2022.CKZ);
                        busiOmService.updateById(busiOms);
                    } else {
                        busiOms.setOrderRtStatus(CommonConstant2022.CKWC);
                        busiOmService.updateById(busiOms);
                    }
                }

            }
        }

        //二次分拣
        else if (CommonConstant2022.TASK_TYPE_ECFJ.equals(apiEntity.getListType())) {
            // TODO: 2022/11/12 二次分拣存在两行翻包数量-任务数量=0时 结束
            //按照波次查询物料
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery19());
            qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_ECFJ);
            if (StringUtils.isNotEmpty(apiEntity.getQuery18())) {
                qwTaskIm.eq(BusiTaskIm::getMaterialCode, apiEntity.getQuery18());
            }
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            apiEntity1.setListType(CommonConstant.TASK_TYPE_ECFJ_STACK_FULFIL);
            apiEntity2.setListType(CommonConstant.TASK_TYPE_ECFJ_STACK_ONE);
            if (CollectionUtils.isEmpty(list)) {
                return Result.ok("无任务");
            } else {
                List<BusiDayPlan> busiDayPlan1 = apiEntity.getBusiDayPlan();
                for (BusiTaskIm busiTaskIm : list) {
                    if (CollectionUtil.isNotEmpty(busiDayPlan1)) {
                        for (int i = 0; i < busiDayPlan1.size(); i++) {
                            BusiDayPlan busiDayFactoryemp = busiDayPlan1.get(i);
                            if (StringUtils.isEmpty(busiDayFactoryemp.getExpressNo())) {
                                throw new JeecgBootException("C234(10):该波次中有面单为空不能二次分拣");
                            }
                            if (busiDayFactoryemp.getPartCode().equals(busiTaskIm.getMaterialCode())) {

                                //操作
                                apiEntity2.setUserNO("");
                                //出库预约单号
                                apiEntity2.setQuery02(busiDayPlan1.get(i).getBcNo());
                                //任务操作类型
                                apiEntity2.setQuery03(busiTaskIm.getLinkType());
                                //查询同物料同波次单号同物流单号是否有托盘
                                //托盘号
                                apiEntity2.setQuery04(busiDayPlan1.get(i).getStaCode());
                                apiEntity2.setQuery10(busiDayPlan1.get(i).getExpressNo());
                                wmsPdaService.updaeTaskType01(apiEntity2);
                                //操作人
                                apiEntity1.setUserNO("");
                                //出库预约单号
                                apiEntity1.setQuery01(busiDayPlan1.get(i).getBcNo());
                                //操作类型
                                apiEntity1.setQuery02(busiTaskIm.getLinkType());
                                //任务单号
                                apiEntity1.setQuery03(busiTaskIm.getTaskNo());
                                //托盘号
                                apiEntity1.setQuery04(busiDayPlan1.get(i).getStaCode());
                                //翻包数量
                                int integer = busiTaskIm.getTaskNum().intValue();
                                if (busiDayPlan1.get(i).getNum() <= integer) {
                                    apiEntity1.setQuery05(String.valueOf(busiDayPlan1.get(i).getNum()));
                                }
                                if (busiDayPlan1.get(i).getNum() > integer) {
                                    apiEntity1.setQuery05(String.valueOf(integer));
                                }
                                //面单单号
                                apiEntity1.setQuery10(busiDayPlan1.get(i).getExpressNo());
                                //oms订单号
                                apiEntity1.setQuery11(busiDayPlan1.get(i).getOmsOrderid());
                                //订单拦截
                                apiEntity1.setQuery12(busiDayPlan1.get(i).getOrderIntercept());
                                //报关状态
                                apiEntity1.setQuery13(busiDayPlan1.get(i).getCustomsClearance());
                                //翻包任务完成任务
                                wmsPdaService.updaeTaskType01(apiEntity1);
                                linknolist.add(busiDayPlan1.get(i).getOmsOrderid());

                            }
                        }
                    } else {
                        throw new JeecgBootException("C234(11):源计划查询不出数据");
                    }
                    LambdaQueryWrapper<BusiTaskIm> qws = new LambdaQueryWrapper<>();
                    qws.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery19());
                    qws.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_ECFJ);
                    qws.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
                    List<BusiTaskIm> lists = busiTaskImService.list(qws);
                    LambdaQueryWrapper<BusiOm> busiOmQw = new LambdaQueryWrapper<>();
                    busiOmQw.eq(BusiOm::getOmNo, apiEntity.getQuery19());
                    BusiOm busiOms = busiOmService.getOne(busiOmQw, false);
                    if (CollectionUtil.isNotEmpty(lists)) {
                        busiOms.setOrderRtStatus(CommonConstant2022.FJZ);
                        busiOmService.updateById(busiOms);
                    } else {
                        busiOms.setOrderRtStatus(CommonConstant2022.FJWC);
                        busiOmService.updateById(busiOms);
                    }
                }

                try {
                    // TODO: 2023/6/22 CEZ622   OK
                    bdtPushInterface.updateOmOrderStatus(linknolist, "SORTED", "出库", "二次分拣", "ecfj", "已分拣", "SORTED", loginUser,"1");//修改订单状态
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        } else if (CommonConstant2022.TASK_TYPE_ZHIJIAN.equals(apiEntity.getListType())) {
            apiEntity1.setQuery01(apiEntity.getQuery07());
            apiEntity1.setQuery02(apiEntity.getQuery02());
            apiEntity1.setListType(CommonConstant.TASK_TYPE_JIANYAN_ONE);
            //查询添加检验记录表数据
            LambdaQueryWrapper<BusiCheckLog> qwCheckLog = new LambdaQueryWrapper<>();
            qwCheckLog.eq(BusiCheckLog::getLinkNo, apiEntity.getQuery01());
            qwCheckLog.eq(BusiCheckLog::getLinkLineItemNo, apiEntity.getQuery08());
            BusiCheckLog checkLog = busiCheckLogService.getOne(qwCheckLog, false);

            BusiCheckInfo busiCheckInfo = new BusiCheckInfo();
            //检验记录单号
            busiCheckInfo.setCheckNo(checkLog.getCheckNo());
            //项目行
            busiCheckInfo.setLinkLineItemNo(checkLog.getLinkLineItemNo());
            //任务类型
            busiCheckInfo.setLinkType(checkLog.getLinkType());
            //不良原因
            busiCheckInfo.setNgDesc("");
            //不合格品数量
            busiCheckInfo.setNgNum(new BigDecimal(apiEntity.getQuery02()));
            //入库预约单号
            busiCheckInfo.setLinkNo(apiEntity.getQuery01());
            //检验记录表-添加
            busiCheckLogController.addCheckInfo(busiCheckInfo);
            //质检
            wmsPdaService.updaeTaskType01(apiEntity1);
            busiImInfoService.updateStatePda(apiEntity.getQuery01(), "已质检");//OMS状态返回
            //  2B打板
        } else if (CommonConstant2022.TASK_TYPE_DABAN.equals(apiEntity.getListType())) {
            apiEntity1.setListType(CommonConstant.TASK_TYPE_FANBAO_STACK_FULFIL);
            apiEntity2.setListType(CommonConstant.TASK_TYPE_FANBAO_STACK_ADD);
            LambdaQueryWrapper<BusiTaskIm> qws = new LambdaQueryWrapper<>();
            qws.eq(BusiTaskIm::getLinkNo, apiEntity.getQuery03());
            qws.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_FANBAO);
            qws.eq(BusiTaskIm::getMaterialCode, apiEntity.getQuery12());
            List<BusiTaskIm> BusiTaskImlist = busiTaskImService.list(qws);
            for (BusiTaskIm busiTaskIm : BusiTaskImlist) {
                //操作人
                apiEntity2.setUserNO("");
                //出库预约单号
                apiEntity2.setQuery02(apiEntity.getQuery03());
                //任务操作类型
                apiEntity2.setQuery03(busiTaskIm.getLinkType());
                //托盘号
                apiEntity2.setQuery04(apiEntity.getQuery20());
                //翻包任务 添加盛具资源使用
                wmsPdaService.updaeTaskType01(apiEntity2);
                //操作人
                apiEntity1.setUserNO("");
                //出库预约单号
                apiEntity1.setQuery01(apiEntity.getQuery03());
                //操作类型
                apiEntity1.setQuery02(busiTaskIm.getLinkType());
                //任务单号
                apiEntity1.setQuery03(busiTaskIm.getTaskNo());
                //托盘号
                apiEntity1.setQuery04(apiEntity.getQuery20());
                //翻包数量
                apiEntity1.setQuery05(String.valueOf(apiEntity.getQuery21()));
                //翻包任务完成任务
                wmsPdaService.updaeTaskType01(apiEntity1);
                linknolist.add(busiTaskIm.getOmsOrderid());
            }
            try {
                // TODO: 2023/6/22 CEZ622   OK
                bdtPushInterface.updateOmOrderStatus(linknolist, "已打板", "出库", "打板", "daban", "已打板", "yidaban", loginUser,"0");//修改订单状态
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        return Result.ok("操作成功");
    }

    @AutoLog(value = "bdtPDA到货审核")
    @ApiOperation(value = "bdtPDA到货审核", notes = "bdtPDA到货审核")
    @PostMapping(value = "/postdhcheck")
    public Result<?> postdhcheck(@RequestBody ApiEntity apiEntity,
                                 HttpServletRequest req) throws Exception {

        if (StringUtils.isNotEmpty(apiEntity.getId())) {
            busiImService.check(apiEntity.getId());
        } else {
            Result.error("C234(12):到货审核失败id为空");
        }

        return Result.OK("到货审核成功");
    }

    @AutoLog(value = "PDA盘点任务添加更新api-任务信息更新")
    @ApiOperation(value = "PDA盘点任务添加更新api-任务信息更新", notes = "PDA任务添加更新api-任务信息更新")
    @PostMapping(value = "/postpddata")

    public Result<?> postpddata(@RequestBody ApiEntity apiEntity,
                                HttpServletRequest req) throws Exception {
        //    query01-在线任务的ID
        //    query02-盘点数量
        //    query03-盘点仓位
        //    query04-盘点托盘
        //    query05-批次
        //    query06-物料件号
        //    query07-盘点类型
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        apiEntity.setUserNO(loginUser.getWorkNo());
        BusiTaskPandian busiTaskPandian = busiTaskPandianService.getById(apiEntity.getQuery01());
        busiTaskPandian.setOperUser(loginUser.getWorkNo());
        busiTaskPandian.setOperTime(new Date());
        BusiTaskPandianHis busiTaskPandianHis = new BusiTaskPandianHis();
        BeanUtils.copyProperties(busiTaskPandian, busiTaskPandianHis);
        busiTaskPandianHis.setId("");
        if (TASK_TYPE_ANPAN.equals(apiEntity.getQuery07())) {
            if (StringUtil.isEmpty(apiEntity.getQuery02()) ||
                    StringUtil.isEmpty(apiEntity.getQuery03()) ||
                    StringUtil.isEmpty(apiEntity.getQuery04()) ||
                    StringUtil.isEmpty(apiEntity.getQuery05()) ||
                    StringUtil.isEmpty(apiEntity.getQuery06())
            ) {
                return Result.error("C234(13):暗盘请输入全部信息（仓位，托盘，批次，件号，数量）");
            }
        }
        if (StringUtil.isEmpty(apiEntity.getQuery02())) {
            return Result.error("C234(14):请输入盘点数量");
        }
        if (!TASK_TYPE_ANPAN.equals(apiEntity.getQuery07())) {
            busiTaskPandian.setTaskStatus("1");
        }
        busiTaskPandian.setCompleteNum(new BigDecimal(apiEntity.getQuery02()));
        busiTaskPandianService.updateById(busiTaskPandian);
        busiTaskPandianHis.setCompleteNum(new BigDecimal(apiEntity.getQuery02()));
        if (StringUtil.isEmpty(apiEntity.getQuery03())) {
            busiTaskPandianHis.setTarStorage(apiEntity.getQuery03());
        }
        if (StringUtil.isEmpty(apiEntity.getQuery04())) {
            busiTaskPandianHis.setStackNo(apiEntity.getQuery04());
        }
        if (StringUtil.isEmpty(apiEntity.getQuery05())) {
            busiTaskPandianHis.setImBatchNo(apiEntity.getQuery05());
        }
        if (StringUtil.isEmpty(apiEntity.getQuery06())) {
            busiTaskPandianHis.setMaterialCode(apiEntity.getQuery06());
            if (TASK_TYPE_ANPAN.equals(apiEntity.getQuery07())) {
                BaseGoods goods = wmsGoodsUtil.getGoods(apiEntity.getQuery06());
                busiTaskPandianHis.setMaterialName(goods.getMaterialName());
                busiTaskPandianHis.setTaskUnit(goods.getBasicUnit());
            }
        }
        String taskNo = busiTaskPandian.getTaskNo();
        busiTaskPandianHisService.save(busiTaskPandianHis);

        // 盘点任务完成时调用工作流方法启动审批
        if (busiTaskPandian.getTaskNum().compareTo(busiTaskPandian.getCompleteNum()) != 0) {
            actBusinessService.startAct(CommonConstant.ACT_LC_KEY_ZHPD, CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, busiTaskPandian.getId(), 0, null);
        } else {
            BusiPandianCmpre busiPandianCmpre = pandianCmpreService.getById(busiTaskPandian.getLinkNo());
            busiPandianCmpre.setStatus(TASK_DAYPLAN_STATUS_YWC);
            pandianCmpreService.updateById(busiPandianCmpre);
        }

        return apiGetControler.getpdlist(apiEntity.getQuery07(), taskNo, null, null, null, null, null, null, null, 1, 1, null);
    }

    @AutoLog(value = "PDA根据任务单号更新单据信息")
    @ApiOperation(value = "PDA根据任务单号更新单据信息", notes = "PDA根据任务单号更新单据信息")
    @PostMapping(value = "/postdataUpdateDoc")
    public Result<?> postdataUpdateDoc(@RequestBody ApiEntity apiEntity,
                                       HttpServletRequest req) throws Exception {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        QueryWrapper<BusiTaskIm> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_No", apiEntity.getQuery01());
        BusiTaskIm one = busiTaskImService.getOne(queryWrapper);
        one.setReqTime(new Date());
        busiTaskImService.updateById(one);
        BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(one.getWarehouseCode(), one.getMaterialCode(), one.getSupplierCode());
        String boxNum = goodsSupply.getEachDBoxNum() != null ? goodsSupply.getEachDBoxNum() : "0";
        if (boxNum.equals(apiEntity.getQuery02()) && Integer.parseInt(boxNum) != 0) {
            QueryWrapper<BusiImInfo> busiImInfoQueryWrapper = new QueryWrapper<>();
            busiImInfoQueryWrapper.eq("im_No", one.getLinkNo());
            busiImInfoQueryWrapper.eq("line_Item_No", one.getLinkLineItemNo());
            BusiImInfo busiImInfo = busiImInfoService.getOne(busiImInfoQueryWrapper);
            busiImInfo.setBoxNum(new BigDecimal(apiEntity.getQuery02()));
            busiImInfoService.updateById(busiImInfo);

            one.setBoxNum(Integer.parseInt(apiEntity.getQuery02()));
            busiTaskImService.updateById(one);
            //Add jiangsong
            redisUtil.del(apiEntity.getQuery01());
            return Result.OK("更新每箱数量成功");
        }

        //Add jiangsong
        if (redisUtil.hasKey(apiEntity.getQuery01())) {
            LambdaQueryWrapper<BusiUnnormal> qwUnor = new LambdaQueryWrapper<>();
            qwUnor.eq(BusiUnnormal::getLinkNo, one.getLinkNo());
            qwUnor.eq(BusiUnnormal::getLinkLineItemNo, one.getLineItemNo());
            qwUnor.eq(BusiUnnormal::getMaterialCode, one.getMaterialCode());
            qwUnor.eq(BusiUnnormal::getSupplierCode, one.getSupplierCode());
            qwUnor.eq(BusiUnnormal::getUnnarmalDesc, CommonConstant.UNNORMAL_TYPE_MXSLBF);
            BusiUnnormal unnormal = unnormalService.getOne(qwUnor);
            if (unnormal == null) {
                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, BASE_DEFAULT_CODE_TYPE_10);
                BusiUnnormal busiUnnormal = new BusiUnnormal();
                busiUnnormal.setUnnarmalNo(code);
                busiUnnormal.setUnnarmalType(one.getTaskType()); // 每箱数量不符
                busiUnnormal.setUnnarmalDesc(CommonConstant.UNNORMAL_TYPE_MXSLBF);
                busiUnnormal.setReportUser(login.getWorkNo());
                busiUnnormal.setReprtTime(new Date());
                busiUnnormal.setStatus("未处理");
                busiUnnormal.setPriority(one.getPriority());
                busiUnnormal.setLinkNo(one.getLinkNo());
                busiUnnormal.setLinkType(one.getLinkType());
                busiUnnormal.setLinkLineItemNo(one.getLineItemNo());
                busiUnnormal.setMaterialCode(one.getMaterialCode());
                busiUnnormal.setMaterialName(one.getMaterialName());
                busiUnnormal.setSupplierCode(one.getSupplierCode());
                busiUnnormal.setSupplierName(one.getSupplierName());
                busiUnnormal.setStorTypeNo(one.getTarType());
                busiUnnormal.setUnnormalNum(one.getTaskNum());
                unnormalService.save(busiUnnormal);
            }
            return Result.error("C234(15):每箱数量不符");
        }else{
            redisUtil.set(apiEntity.getQuery01(),apiEntity.getQuery01());
//            return Result.ok().success(CommonConstant.SC_OK_200, "200");
            return  Result.OK(CommonConstant.SC_OK_200);
        }
    }


    /**
     * 通过id查询
     *
     * @return
     */
    @AutoLog(value = "PDA移库任务-更新库存")
    @ApiOperation(value = "PDA移库任务-更新库存", notes = "PDA移库任务-更新库存")
    @PostMapping(value = "/updateStore")
    public Result<?> updateStore(@RequestBody BusiTaskYiku busiTaskYiku) {
        List<BusiStock> stock = stockService.getStockByBinNoAndStackNo(busiTaskYiku.getSourceStorage(), busiTaskYiku.getStackNo(), busiTaskYiku.getMaterialCode());
        return Result.OK();
    }


    @AutoLog(value = "PDA查询当前盛具使用状态-返回本次翻包数量")
    @ApiOperation(value = "PDA查询当前盛具使用状态", notes = "PDA查询当前盛具使用状态")
    @GetMapping(value = "/getContainerType")
    public Result<?> getContainerType(@RequestParam("stackNo") String stackNo,
                                      @RequestParam("linkNo") String linkNo,
                                      @RequestParam("taskNo") String taskNo,
                                      HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
        if (containerType == null) {
            return Result.error("C234(16):盛具不存在");
        }
        stackNo = containerType.getContainerNo();
        LambdaQueryWrapper<BusiResourseUse> qwRes = new LambdaQueryWrapper<>();
        qwRes.eq(BusiResourseUse::getResourseNo, containerType.getContainerNo());
        qwRes.eq(BusiResourseUse::getLinkNo, linkNo);
//        qwRes.eq(BusiResourseUse::getAttr1, loginUser.getWorkNo());
        qwRes.isNull(BusiResourseUse::getLinkLineItemNo);
        BusiResourseUse resourceUse = resourseUseService.getOne(qwRes, false);
        if (resourceUse == null) {
            return Result.error("C234(17):未收当前盛具");
        }
        BusiTaskIm taskIm = busiTaskImService.getByTaskNo(taskNo);
        if (taskIm == null) {
            return Result.error("C234(18):未找到任务");
        }
        if (taskIm.getTaskNum().compareTo(taskIm.getCompleteNum()) <= 0) {
            return Result.error("C234(19):当前任务已完成");
        }
        String imBatchNo = taskIm.getImBatchNo();
        // 查一下当前盛具上是否有不同批次的货有的话不允许使用
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.ne(BusiStockWv::getMaterialCode, taskIm.getMaterialCode());
        qwStockWv.and(q -> {
            q.ne(BusiStockWv::getImBatchNo, imBatchNo)
                    .or().ne(BusiStockWv::getProduceBatchNo, taskIm.getProduceBatchNo());
        });
        int count = stockWvService.count(qwStockWv);
        if (count > 0) {
            return Result.error("C234(20):批次不同");
        }
        Integer num = wmsPdaService.getFbNumByTaskNo(taskNo, stackNo);
        if (num <= 0) {
            return Result.error("C234(21):当前盛具已装满");
        }
        return Result.OK(num);
    }

    public String[] bccl(String bczifuchuan, String expressNo) {
        String[] res = bczifuchuan.split(",");
        String[] bctypeOrNo = bczifuchuan.split(",");
        int i = 0;
        for (String s : bctypeOrNo) {
            BaseContainerType byStackNo = wmsContainerUtil.getByStackNo(s);
            BaseContainerType baseContainerType = new BaseContainerType();
            try {
                com.base.common.system.util.BeanUtils.copyBeanNotNull2Bean(byStackNo, baseContainerType);
            } catch (Exception e) {

            }
            String expressnoi = "";
            baseContainerType.setId("");
            baseContainerType.setCreateTime(null);
            baseContainerType.setCreateBy(null);
            baseContainerType.setUpdateTime(null);
            if (i >= 1) {
                expressnoi = expressNo + "-" + i;
                baseContainerType.setContainerNo(expressNo + "-" + i);
            } else {
                expressnoi = expressNo;
            }
            baseContainerType.setContainerNo(expressnoi);
            res[i]=expressnoi;
            i++;
            baseContainerTypeService.save(baseContainerType);
        }

        return res;
    }
}
