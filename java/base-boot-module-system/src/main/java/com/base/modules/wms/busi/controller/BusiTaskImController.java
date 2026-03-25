package com.base.modules.wms.busi.controller;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.google.common.collect.Lists;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.log.Log;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstant2022;
import com.base.common.constant.CommonConstantLW;
import com.base.common.constant.DataBaseConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.LWWmsCheckUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseContainerService;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.base.service.IBaseUserService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiTaskImMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.busi.vo.BusiTaskImTreeVo;
import com.base.modules.wms.busi.vo.BusiTaskImVo;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.importpage.QianliaoReportImport;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsStockUtil;
import com.base.modules.wms.util.WmsUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant2022.TASK_TALLYTYPE_WWC;
import static com.base.common.constant.CommonConstantHL.TASK_IM_ZXZ;
import static java.util.stream.Collectors.groupingBy;

/**
 * @Description: 在线任务-tasktype
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags= "在线任务" )
@RestController
@RequestMapping("/busi/busiTaskIm")
@Slf4j
public class BusiTaskImController extends BaseController<BusiTaskIm, IBusiTaskImService> {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;
    @Autowired
    private IBaseUserService userService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiCarSeqService carSeqService;
    @Autowired
    private IBusiResourcePlanService resourcePlanService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private IBusiImInfoService busiImInfoService;
    @Autowired
    private IConfWhService confWhService;

    @Autowired
    private IBusiAttchService busiAttchService;

    @Autowired
    private BdtPushInterface bdtPushInterface;

    @Autowired
    private BusiTaskImMapper busiTaskImMapper;

    @Autowired
    public IBaseBinService baseBinService;
    @Autowired
    private IBaseContainerService iBaseContainerService;

    @Autowired
    public RedisUtil redisUtil;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private LWWmsCheckUtil lwWmsCheckUtil;
    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private IBaseUserConfService baseUserConfService;

    @Autowired
    private ILwPushItemService lwPushItemService;
    @Autowired
    private IBusiCheckLogService busiCheckLogService;
    @Autowired
    private IBusiCheckInfoService busiCheckInfoService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IWmsPdaService wmsPdaService;
    @Autowired
    private ISysDictService dictService;
    @Autowired
    private RedissonClient redissonClient;
    private String taskType;

    @Autowired
    private ISysDictService sysDictService;

    /**
     * 分页列表查询
     *
     * @param busiTaskIm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "任务-入库-分页列表查询")
    @ApiOperation(value = "任务-入库-分页列表查询", notes = "任务-入库-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(BusiTaskIm busiTaskIm,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        LoginUser login =(LoginUser) SecurityUtils.getSubject().getPrincipal();

        String binGroup = req.getParameter("binGroup");
        String attr1 = busiTaskIm.getAttr1();
        busiTaskIm.setAttr1(null);
        Date workClassDate = busiTaskIm.getWorkClassDate();
        busiTaskIm.setWorkClassDate(null);
        QueryWrapper<BusiTaskIm> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskIm, req.getParameterMap());
        if (StringUtils.isNotBlank(binGroup)) {
            String[] binGroups = binGroup.split(",");
            LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
            qwBin.in(BaseBin::getBinGroup, Arrays.asList(binGroups));
            List<BaseBin> list = baseBinService.list(qwBin);
            if (list != null && list.size() > 0) {
                List<String> binNos = list.stream().map(BaseBin::getBinNo).collect(Collectors.toList());
                queryWrapper.in("tar_storage", binNos);
            } else {
                queryWrapper.in("tar_storage", "-1");
            }
        }

        if (workClassDate != null) {
            String str = DateUtils.date2Str(workClassDate, DateUtils.datetimeFormat.get());
            queryWrapper.apply("datediff(day,'" + str + "',work_class_date)=0");
        }
        queryWrapper.orderByDesc("priority");
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);

        //数据隔离 一对多  多供应商-多仓库
        if (StringUtil.isNotEmpty(login.getWhNos())){
            queryWrapper.in("wh_no",login.getWhNos().split(","));
        }
        if (StringUtil.isNotEmpty(login.getSuplyCodes()) &&!wmsCheckUtil.getProdLw() ){
            queryWrapper.in("SUPLY_CODE", login.getSuplyCodes().split(","));
        }
        if (StringUtils.isNotBlank(attr1)){
            if (attr1.contains(BUSI_DEFAULT_STATUS_1)){
                queryWrapper.gt("COMPLETE_NUM", 0);
            }
        }
        if (wmsCheckUtil.getProdHL()){
            if (busiTaskIm.getTaskStatus().equals("wwc")){
                queryWrapper.lambda().eq(BusiTaskIm::getTaskStatus,"wwc").or().eq(BusiTaskIm::getTaskStatus,"zxz").or().eq(BusiTaskIm::getTaskStatus,"dzx");
            }
        }
        IPage<BusiTaskIm> pageList = busiTaskImService.page(page, queryWrapper);
        List<BusiTaskIm> records = pageList.getRecords();
        for (BusiTaskIm record : records) {
            if (!TASK_TYPE_YUEKU.equals(record.getTaskType())){
                break;
            }
            record.setAttr1(record.getTaskNum().subtract(record.getCompleteNum()).intValue() + "");
            String linkNo = record.getLinkNo();
            String linkLineItemNo = record.getLinkLineItemNo();
            BusiOmInfo omInfo = omInfoService.getByLineItemNo(linkNo, linkLineItemNo);
            if (omInfo != null){
                BigDecimal planNum = omInfo.getPlanNum();
                record.setAttr2(planNum.toString());
                record.setAttr3(omInfo.getGenNum() != null ? omInfo.getGenNum().toString() : "0");
            }
        }
        return Result.OK(pageList);
    }

    /**
     * @return
     */
    @AutoLog(value = "任务-发料-取消任务")
    @ApiOperation(value = "任务-发料-取消任务", notes = "任务-发料-取消任务")
    @GetMapping(value = "/clearTask")
    public synchronized Result<?> clearTask(@RequestParam(name = "id") String id,
                                            HttpServletRequest req) {
        BusiTaskIm byId = busiTaskImService.getById(id);
        if (wmsCheckUtil.getProdHL()){
            try {
                LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getId, byId.getId());
                busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            }catch (Exception e){}
        }
        BigDecimal big = byId.getTaskNum().subtract(byId.getCompleteNum());
        BigDecimal temp = big;
        if (!TASK_STATUS_WWC.equals(byId.getTaskStatus())) {
            return Result.error("C118(01):任务-发料-取消任务,未完成任务才允许取消");
        }
        List<BusiStockWv> stockWvs = stockWvService.getByUnique(byId.getAttr4());
        if (stockWvs != null && stockWvs.size() > 0) {
            BusiStockWv stockWv = stockWvs.get(0);
            BigDecimal stockNum = stockWv.getStockNum();
            if (stockNum.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal big1 = BigDecimal.ZERO;
                if (stockNum.compareTo(big) >= 0) {
                    stockWv.setRemark("计划取消数量:" + big + ":计划id" + id);
                    stockService.saveFkc(stockWv, big, byId.getLinkNo());
                    big1 = big;
                    big = BigDecimal.ZERO;
                } else {
                    stockWv.setRemark("计划取消数量:" + stockNum + ":计划id" + id);
                    stockService.saveFkc(stockWv, stockNum, byId.getLinkNo());
                    big1 = stockNum;
                    big = big.subtract(stockNum);
                }
                BusiStock zkc = new BusiStock();
                BeanUtils.copyProperties(stockWv, zkc);

                zkc.setStorageType(STOCK_STATUS_LP);
                zkc.setStockNum(big1);
                zkc.setUseableNum(big1);
                zkc.setAttr1("计划取消数量:" + big1 + ":计划id" + id);
                String uniqueNo = WmsStockUtil.getUniqueNo(zkc);
                List<BusiStockWv> stockWvs1 = new ArrayList<>();
                String pddj = dictService.getTextByCode("busiTask_quxiaorenwu", "isUseType");
                if("Y".equals(pddj)){
                    stockWvs1 = stockWvService.getByStackNo(stockWv.getStackNo(), STOCK_STATUS_LP,byId.getUseType());
                }else {
                   stockWvs1 = stockWvService.getByStackNo(stockWv.getStackNo(), STOCK_STATUS_LP);
                }
                if (stockWvs1 != null && !stockWvs1.isEmpty()){
                    zkc.setUniqueNo(stockWvs1.get(0).getUniqueNo());
                }else{
                    zkc.setUniqueNo(uniqueNo);
                }
                stockService.save(zkc);
            }
        }
        if (big.compareTo(BigDecimal.ZERO) > 0) {
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.ne(BusiStockWv::getStackNo, byId.getStackNo());
            qwStockWv.eq(BusiStockWv::getGoodsNo, byId.getGoodsNo());

            String xiajiacheck = dictService.getTextByCode("BusiXijiaConfig", "xiajiacheck");
            String kucunTypeCheck = "0";
            String batchCheck = "1";
            String chuweiCheck = "1";
            String supCheck = "1";
            String binCheck = "0";
            try {
                String[] split = xiajiacheck.split(",");
                kucunTypeCheck = split[0];
                batchCheck = split[1];
                chuweiCheck = split[2];
                supCheck = split[3];
                binCheck = split[4];
            } catch (Exception e) {
            }
            if ("1".equals(supCheck)) {
                if (StringUtils.isNotBlank(byId.getSuplyCode())) {
                    qwStockWv.eq(BusiStockWv::getSuplyCode, byId.getSuplyCode());
                } else {
                    qwStockWv.and(q -> {
                        q.eq(BusiStockWv::getSuplyCode, "")
                                .or().isNull(BusiStockWv::getSuplyCode);
                    });
                }
            }
            // 检查Bin
            if ("1".equals(binCheck)) {
                if (StringUtils.isNotBlank(byId.getBinv())) {
                    qwStockWv.eq(BusiStockWv::getBinv, byId.getBinv());
                }else{
                    qwStockWv.and(q -> {
                        q.eq(BusiStockWv::getBinv,"")
                                .or().isNull(BusiStockWv::getBinv);
                    });
                }
            }
            // 检查储位
            if ("1".equals(chuweiCheck)) {
                qwStockWv.eq(BusiStockWv::getStorageCode, byId.getSourceStorage());
            }
            // 检查批次
            if ("1".equals(batchCheck)) {
                if (StringUtils.isNotBlank(byId.getImBatchNo())) {
                    qwStockWv.eq(BusiStockWv::getImBatchNo,byId.getImBatchNo());
                }else{
                    qwStockWv.and(q -> {
                        q.eq(BusiStockWv::getImBatchNo,"")
                                .or().isNull(BusiStockWv::getImBatchNo);
                    });
                }
            }
            // 检查特殊库存
            if ("1".equals(kucunTypeCheck)) {
                String useType = byId.getImGoodsType();
                if (StringUtils.isNotBlank(useType)) {
                    useType = useType.toUpperCase();
                }
                if (StringUtils.isBlank(useType) || "Z".equalsIgnoreCase(useType)) {
                    qwStockWv.and(q -> {
                        q.eq(BusiStockWv::getUseType,"")
                                .or().isNull(BusiStockWv::getUseType)
                                .or().eq(BusiStockWv::getUseType,"Z");
                    });
                } else {
                    qwStockWv.eq(BusiStockWv::getUseType,useType);
                }
            }
            qwStockWv.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_ZY);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            qwStockWv.ne(BusiStockWv::getStorageCode, "");
            qwStockWv.isNotNull(BusiStockWv::getStorageCode);
            qwStockWv.eq(BusiStockWv::getWhNo, byId.getWhNo());
            List<BusiStockWv> list = stockWvService.list(qwStockWv);
            for (BusiStockWv stock : list) {
                BigDecimal big1 = BigDecimal.ZERO;
                BigDecimal stockNum = stock.getStockNum();
                if (stockNum.compareTo(big) >= 0) {
                    stock.setRemark("计划取消数量:" + big + ":计划id" + id);
                    stockService.saveFkc(stock, big, byId.getLinkNo());
                    big1 = big;
                    big = BigDecimal.ZERO;
                } else {
                    stock.setRemark("计划取消数量:" + stockNum + ":计划id" + id);
                    stockService.saveFkc(stock, stockNum, byId.getLinkNo());
                    big1 = stockNum;
                    big = big.subtract(stockNum);
                }
                BusiStock zkc = new BusiStock();
                BeanUtils.copyProperties(stock, zkc);

                zkc.setStorageType(STOCK_STATUS_LP);
                zkc.setStockNum(big1);
                zkc.setUseableNum(big1);
                zkc.setAttr1("计划取消数量:" + big1 + ":计划id" + id);
                String uniqueNo = WmsStockUtil.getUniqueNo(zkc);
                List<BusiStockWv> stockWvs1 = stockWvService.getByStackNo(stock.getStackNo(), STOCK_STATUS_LP);
                if (stockWvs1 != null && !stockWvs1.isEmpty()){
                    zkc.setUniqueNo(stockWvs1.get(0).getUniqueNo());
                }else{
                    zkc.setUniqueNo(uniqueNo);
                }
                stockService.save(zkc);
                if (big.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
            }
        }

        if (big.compareTo(BigDecimal.ZERO) == 0) {
            byId.setTaskStatus(TASK_STATUS_YQX);
        }
        byId.setTaskNum(byId.getCompleteNum().add(big));
        String remark = byId.getRemark();
        if (StringUtils.isNotBlank(remark)) {
            remark = remark + ":任务取消数量：" + temp.subtract(big);
        } else {
            remark = "任务取消数量：" + temp.subtract(big);
        }
        byId.setRemark(remark);
        busiTaskImService.updateById(byId);

        String linkNo = byId.getLinkNo();
        String linkLineItemNo = byId.getLinkLineItemNo();
        BusiOmInfo omInfo = omInfoService.getByLineItemNo(linkNo, linkLineItemNo);
        if (omInfo != null) {
            BigDecimal genNum = omInfo.getGenNum();
            if (genNum == null) {
                genNum = BigDecimal.ZERO;
            }
            genNum = genNum.subtract(temp.subtract(big));
            if (genNum.compareTo(BigDecimal.ZERO) < 0) {
                genNum = BigDecimal.ZERO;
            }
            omInfo.setGenNum(genNum);
            omInfoService.updateById(omInfo);
        }
        try {
            BusiOm byOmNo = omService.getByOmNo(linkNo);
            if (byOmNo != null) {
                byOmNo.setIsGenerate("0");
                omService.updateById(byOmNo);
            }
        } catch (Exception e) {

        }
        return Result.OK(byId.getRemark());
    }




    /**
     * @return
     */
    @AutoLog(value = "任务-发料-批量取消任务")
    @ApiOperation(value = "任务-发料-批量取消任务", notes = "任务-发料-批量取消任务")
    @GetMapping(value = "/clearTasks")
    public synchronized Result<?> clearTasks(@RequestParam(name = "ids") String ids,
                                            HttpServletRequest req) {
        String[] split = ids.split(",");
        for (String id : split) {
            this.clearTask(id,req);
        }
        String isfupan = sysDictService.getTextByCode("rwqx", "isqxrw");
        if (isfupan.equals("quxiao")){
            LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskImLambdaQueryWrapper.in(BusiTaskIm::getId,Arrays.asList(split));
            List<BusiTaskIm> list = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
            if(CollectionUtil.isNotEmpty(list)){
                Map<String, List<BusiTaskIm>> collect = list.stream().collect(groupingBy(item -> item.getLinkNo()));
                for (Map.Entry<String, List<BusiTaskIm>> stringListEntry : collect.entrySet()) {
                    LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper2 = new LambdaQueryWrapper<>();
                    busiTaskImLambdaQueryWrapper2.eq(BusiTaskIm::getLinkNo,stringListEntry.getKey());
                    busiTaskImLambdaQueryWrapper2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
                    busiTaskImLambdaQueryWrapper2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
                    List<BusiTaskIm> list2 = busiTaskImService.list(busiTaskImLambdaQueryWrapper2);
                    if(CollectionUtil.isEmpty(list2)){
                        BusiTaskIm busiTaskIm = list.get(0);
                        try {
                            CompletableFuture.runAsync(() -> {
                                Result<?> result = lwPushItemService.postDataTosxSap(busiTaskIm.getLinkNo(), "qxrwjs", null, null, null);
                            });
                        } catch (Exception e) {
                            System.out.println(e);
                        }
                    }
                }

            }
        }
        return Result.OK("成功");
    }




    /**
     * 分页列表查询
     *
     * @param busiTaskIm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "任务-入库-分页列表查询")
    @ApiOperation(value = "任务-入库-分页列表查询", notes = "任务-入库-分页列表查询")
    @GetMapping(value = "/list1")
    public Result<?> queryPageList1(BusiTaskIm busiTaskIm,
                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                    HttpServletRequest req) {
        QueryWrapper<BusiTaskIm> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskIm, req.getParameterMap());
        queryWrapper.orderByDesc("priority");
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        IPage<BusiTaskIm> pageList = busiTaskImService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     *
     * @param busiTaskIm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "任务-入库-分页列表查询")
    @ApiOperation(value = "任务-入库-分页列表查询", notes = "任务-入库-分页列表查询")
    @GetMapping(value = "/list2")
    public Result<?> queryPageList2(BusiTaskIm busiTaskIm,
                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                    HttpServletRequest req) {
        Date workClassDate = busiTaskIm.getWorkClassDate();
        busiTaskIm.setWorkClassDate(null);
        QueryWrapper<BusiTaskIm> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskIm, req.getParameterMap());
        if (workClassDate != null) {
            String str = DateUtils.date2Str(workClassDate, DateUtils.datetimeFormat.get());
            queryWrapper.apply("datediff(day,'" + str + "',work_class_date)=0");
        }
        queryWrapper.orderByDesc("priority");
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        IPage<BusiTaskIm> pageList = busiTaskImService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询
     *
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "历史任务-入库-分页列表查询")
    @ApiOperation(value = "历史任务-入库-分页列表查询", notes = "历史任务-入库-分页列表查询")
    @GetMapping(value = "/listPage")
    public Result<?> listPage(BusiTaskIm busiTaskIm,
                              @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                              @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                              HttpServletRequest req) {
        QueryWrapper<BusiTaskIm> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskIm, req.getParameterMap());
        queryWrapper.ne("SOURCE_TYPE", "zw");
//		 queryWrapper.notIn("fx_flag","2","4","9","blpthck");
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        IPage<BusiTaskIm> pageList = busiTaskImService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询
     *
     * @param busiTaskIm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "历史任务-入库-分页列表查询")
    @ApiOperation(value = "历史任务-入库-分页列表查询", notes = "历史任务-入库-分页列表查询")
    @GetMapping(value = "/fankulistPage")
    public Result<?> fankulistPage(BusiTaskIm busiTaskIm,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BusiTaskIm> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskIm, req.getParameterMap());
        queryWrapper.eq("SOURCE_TYPE", "400");
        queryWrapper.ne("TAR_TYPE", "400");
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        IPage<BusiTaskIm> pageList = busiTaskImService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 任务批量分配
     *
     * @param taskIds
     * @param userId
     * @param req
     * @return
     */
    @AutoLog(value = "任务-入库-任务批量分配")
    @ApiOperation(value = "任务-入库-任务批量分配", notes = "任务-入库-任务批量分配")
    @GetMapping(value = "/pickTask")
    public Result<?> pickTask(@RequestParam(name = "taskIds") String taskIds,
                              @RequestParam(name = "userId") String userId,
                              HttpServletRequest req) {
        BaseUser user = userService.getById(userId);
        String userNo = user.getUserNo();
        LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(BusiTaskIm::getId, Arrays.asList(taskIds.split(",")));
        List<BusiTaskIm> list = busiTaskImService.list(queryWrapper);
        int i = 0;
        int j = 0;
        for (BusiTaskIm taskIm : list) {
            if (taskIm.getCompleteNum().compareTo(BigDecimal.ZERO) == 0 || TASK_STATUS_DCL.equals(taskIm.getTaskStatus())){
                i++;
                taskIm.setOperUser(userNo);
            }
        }
        busiTaskImService.updateBatchById(list);
        return Result.OK("分配成功:"+i);
    }

    /**
     * 更新任务状态
     *
     * @param req
     * @return
     */
    @AutoLog(value = "任务-入库-更新任务状态")
    @ApiOperation(value = "任务-入库-更新任务状态", notes = "任务-入库-更新任务状态")
    @GetMapping(value = "/fulfilIm")
    public Result<?> fulfilIm(@RequestParam(name = "imNo") String imNo,
                              HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getLinkNo, imNo);
        qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_NARU);
        qwTaskIm.and(q -> {
            q.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC)
                    .or()
                    .isNull(BusiTaskIm::getTaskStatus);
        });
        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);
        for (BusiTaskIm taskIm : taskIms) {
            taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
            taskIm.setOperUser(login.getWorkNo());
            taskIm.setOperTime(new Date());
            busiTaskImService.updateById(taskIm);
        }

        // 更新入库预约未完成状态
        LambdaUpdateWrapper<BusiIm> qwIm = new LambdaUpdateWrapper<>();
        qwIm.eq(BusiIm::getImNo, imNo);
        qwIm.set(BusiIm::getStatus, "已离厂");
        imService.update(qwIm);

        // 更新车辆排队
        LambdaQueryWrapper<BusiCarSeq> qwCar = new LambdaQueryWrapper<>();
        qwCar.eq(BusiCarSeq::getLinkNo, imNo);
        List<BusiCarSeq> carSeqs = carSeqService.list(qwCar);
        for (BusiCarSeq carSeq : carSeqs) {
            carSeq.setOrderStatus("已离厂");
            carSeqService.updateById(carSeq);
        }
        return Result.OK();
    }

    /**
     * 任务批量分配
     *
     * @param req
     * @return
     */
    @AutoLog(value = "任务-入库-更新任务状态")
    @ApiOperation(value = "任务-入库-更新任务状态", notes = "任务-入库-更新任务状态")
    @GetMapping(value = "/updateTaskStatus")
    public Result<?> updateTaskStatus(@RequestParam(name = "imNo") String imNo,
                                      @RequestParam(name = "lineItemNo",required = false) String lineItemNo,
                                      HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isBlank(lineItemNo)){
            return qxyy(imNo);
        }else{
            // 取消在车辆排队
            LambdaQueryWrapper<BusiCarSeq> qwCar = new LambdaQueryWrapper<>();
            qwCar.eq(BusiCarSeq::getLinkNo, imNo);
            List<BusiCarSeq> carSeqs = carSeqService.list(qwCar);
            LambdaQueryWrapper<BusiTaskIm> qwIm1 = new LambdaQueryWrapper<>();
            qwIm1.eq(BusiTaskIm::getLinkNo, imNo);
            qwIm1.eq(BusiTaskIm::getLinkLineItemNo, lineItemNo);
            qwIm1.gt(BusiTaskIm::getCompleteNum, 0);
            int count = busiTaskImService.count(qwIm1);
            if (count > 0) {
                return Result.error("C118(02):任务-入库-更新任务状态,当前入库已收货！");
            }
            List<BusiImInfo> busiImInfos = busiImInfoService.selectByMainId(imNo);
            if (busiImInfos != null) {
                boolean flag = true;
                boolean flag1 = true;
                for (BusiImInfo busiImInfo : busiImInfos) {
                    if (lineItemNo.equals(busiImInfo.getLineItemNo())){
                        LambdaQueryWrapper<BusiTaskIm> qwIm = new LambdaQueryWrapper<>();
                        qwIm.eq(BusiTaskIm::getLinkNo, imNo);
                        qwIm.eq(BusiTaskIm::getLineItemNo, lineItemNo);
                        qwIm.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC);
                        List<BusiTaskIm> taskIms = busiTaskImService.list(qwIm);
                        for (BusiTaskIm taskIm : taskIms) {
                            busiTaskImService.removeById(taskIm.getId());
                            // 取消在途库存
                            LambdaQueryWrapper<BusiStock> qwStock = new LambdaQueryWrapper<>();
                            qwStock.eq(BusiStock::getUniqueNo, taskIm.getAttr4());
                            List<BusiStock> stocks = stockService.list(qwStock);
                            for (BusiStock stock : stocks) {
                                stockService.removeById(stock.getId());
                            }
                        }
                        LambdaQueryWrapper<BusiTaskImHis> qwHisIm = new LambdaQueryWrapper<>();
                        qwHisIm.eq(BusiTaskImHis::getLinkNo,imNo);
                        qwHisIm.eq(BusiTaskImHis::getLinkLineItemNo,busiImInfo.getLineItemNo());
                        busiTaskImHisService.remove(qwHisIm);
                        // 删除资源计划
                        resourcePlanService.deleteByImNo(imNo,lineItemNo);
                        busiImInfoService.removeById(busiImInfo.getId());
                    }else{
                        flag = false;
                        if (!busiImInfo.getStatus().equals("已完成")){
                            flag1 = false;
                        }
                    }
                }
                if (flag){
                    LambdaQueryWrapper<BusiIm> qwIm = new LambdaQueryWrapper<>();
                    qwIm.eq(BusiIm::getImNo,imNo);
                    imService.remove(qwIm);
                    for (BusiCarSeq carSeq : carSeqs) {
                        carSeqService.removeById(carSeq.getId());
                    }
                }else {
                    if (flag1){
                        LambdaUpdateWrapper<BusiIm> qwIm = new LambdaUpdateWrapper<>();
                        qwIm.eq(BusiIm::getImNo,imNo);
                        qwIm.set(BusiIm::getStatus,TASK_DAYPLAN_STATUS_YWC);
                        imService.update(qwIm);
                        for (BusiCarSeq carSeq : carSeqs) {
                            carSeq.setOrderStatus(BUSI_CAR_STATUS_YLC);
                            carSeqService.updateById(carSeq);
                        }
                    }
                }
            }else{
                return Result.error("C118(03):任务-入库-更新任务状态,未找到入库详细信息");
            }
        }
        return Result.OK();
    }

    private Result<?> qxyy(String imNo) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BusiIm im = imService.getByImNo(imNo);
        if (CommonConstant.IM_TYPE_FXCK.equals(im.getOrderType()) || CommonConstant.IM_TYPE_GYSTH.equals(im.getOrderType())) {
            LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
            qwOm.eq(BusiOm::getLinkNo, imNo);
            qwOm.eq(BusiOm::getLinkType, im.getOrderType());
            BusiOm om = omService.getOne(qwOm);
            String omNo = om.getOmNo();

            LambdaQueryWrapper<BusiTaskIm> qwIm1 = new LambdaQueryWrapper<>();
            qwIm1.eq(BusiTaskIm::getLinkNo, omNo);
            qwIm1.gt(BusiTaskIm::getCompleteNum, 0);
            int count = busiTaskImService.count(qwIm1);

            if (count > 0) {
                return Result.error("C118(04):[omNo:%s]已退货！",omNo);
            }

            LambdaQueryWrapper<BusiTaskIm> qwIm = new LambdaQueryWrapper<>();
            qwIm.eq(BusiTaskIm::getLinkNo, omNo);
            qwIm.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_FALIAO);
            qwIm.and(q -> {
                q.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC)
                        .or()
                        .isNull(BusiTaskIm::getTaskStatus);
            });
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwIm);
            for (BusiTaskIm taskIm : taskIms) {
                taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                taskIm.setTaskNum(BigDecimal.ZERO);
                taskIm.setOperUser(login.getWorkNo());
                taskIm.setOperTime(new Date());
                busiTaskImService.updateById(taskIm);
            }
            om.setStatus(TASK_DAYPLAN_STATUS_YQX);
            omService.updateById(om);


        } else {
            // 取消在车辆排队
            LambdaQueryWrapper<BusiCarSeq> qwCar = new LambdaQueryWrapper<>();
            qwCar.eq(BusiCarSeq::getLinkNo, imNo);
            List<BusiCarSeq> carSeqs = carSeqService.list(qwCar);
            LambdaQueryWrapper<BusiTaskIm> qwIm1 = new LambdaQueryWrapper<>();
            qwIm1.eq(BusiTaskIm::getLinkNo, imNo);
            qwIm1.gt(BusiTaskIm::getCompleteNum, 0);
            int count = busiTaskImService.count(qwIm1);
            if (count > 0) {
                return Result.error("C118(05):[imNo:%s]当前入库已收货！",imNo);
            }
            for (BusiCarSeq carSeq : carSeqs) {
                carSeq.setOrderStatus(TASK_DAYPLAN_STATUS_YQX);
                carSeqService.updateById(carSeq);
            }
            LambdaQueryWrapper<BusiTaskIm> qwIm = new LambdaQueryWrapper<>();
            qwIm.eq(BusiTaskIm::getLinkNo, imNo);
            qwIm.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_NARU);
            qwIm.and(q -> {
                q.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC)
                        .or()
                        .isNull(BusiTaskIm::getTaskStatus);
            });
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwIm);
            for (BusiTaskIm taskIm : taskIms) {
                taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                taskIm.setTaskNum(BigDecimal.ZERO);
                taskIm.setOperUser(login.getWorkNo());
                taskIm.setOperTime(new Date());
                busiTaskImService.updateById(taskIm);
            }
            // 取消在途库存
            LambdaQueryWrapper<BusiStock> qwStock = new LambdaQueryWrapper<>();
            qwStock.eq(BusiStock::getStorageCode, imNo);
            qwStock.eq(BusiStock::getStorageType, CommonConstant.STOCK_STATUS_ZT);
            List<BusiStock> stocks = stockService.list(qwStock);
            for (BusiStock stock : stocks) {
                stockService.removeById(stock.getId());
            }
            im.setStatus(TASK_DAYPLAN_STATUS_YQX);
            imService.updateById(im);
            // 删除资源计划
            resourcePlanService.deleteByImNo(imNo);
        }
        return Result.OK();
    }

    /**
     * 添加
     *
     * @param busiTaskIm
     * @return
     */
    @AutoLog(value = "任务-入库-添加")
    @ApiOperation(value = "任务-入库-添加", notes = "任务-入库-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiTaskIm busiTaskIm) {
        busiTaskImService.save(busiTaskIm);
        return Result.OK("添加成功！");
    }

    /**
     * 检验完成
     *
     * @return
     */
    @AutoLog(value = "任务-检验完成")
    @ApiOperation(value = "任务-检验完成", notes = "任务-检验完成")
    @PostMapping(value = "/checkOper")
    public Result<?> checkOper(@RequestBody BusiCheckInfo checkLog) throws InvocationTargetException, IllegalAccessException {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String id = checkLog.getId();
        BusiTaskIm taskIm = busiTaskImService.getById(id);
        if (TASK_STATUS_YWC.equals(taskIm.getTaskStatus())){
            return Result.OK("操作成功！");
        }

        if("1".equals(taskIm.getSongjianFlag())){
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getUniqueNo, taskIm.getAttr4());
            qwStockWv.eq(BusiStockWv::getStorTypeNo, "400");
            BusiStockWv stockWv1 = stockWvService.getOne(qwStockWv, false);
            if (stockWv1 == null) {
                throw new JeecgBootException("物料未到送检区！");
            }
        }else{
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getUniqueNo, taskIm.getAttr4());
            qwStockWv.eq(BusiStockWv::getStorTypeNo, "410");
            BusiStockWv stockWv1 = stockWvService.getOne(qwStockWv, false);
            if (stockWv1 == null) {
                throw new JeecgBootException("物料未到待检区！");
            }
        }

        if (checkLog.getNgNum() == null){
            checkLog.setNgNum(BigDecimal.ZERO);
        }
        List<BusiCheckInfo> checkInfos = new ArrayList<>();
        if ("不合格".equals(checkLog.getCheckResult())){
            String ngDesc = checkLog.getNgDesc();
            BigDecimal ngNum = checkLog.getNgNum() != null ? checkLog.getNgNum() : BigDecimal.ZERO;
            if (StringUtils.isBlank(ngDesc)){
                return Result.error("C118(06):任务-检验完成,请输入不良原因");
            }
            if (ngNum.compareTo(BigDecimal.ZERO) == 0){
                return Result.error("C118(07):任务-检验完成,请输入不良数");
            }
            if (ngNum.compareTo(taskIm.getTaskNum()) > 0){
                return Result.error("C118(08):任务-检验完成,不合格数量不能大于:%s",taskIm.getTaskNum());
            }
            BusiCheckInfo checkInfo = new BusiCheckInfo();
            checkInfo.setCheckItem(checkLog.getNgDesc());
            checkInfo.setCheckResult(checkLog.getCheckResult());
            checkInfo.setNgDesc(checkLog.getNgDesc());
            checkInfo.setNgNum(checkLog.getNgNum());
            checkInfo.setCheckUser(login.getWorkNo());
            checkInfo.setChexkTime(new Date());
            checkInfo.setLinkNo(taskIm.getLinkNo());
            checkInfo.setLinkType(taskIm.getLinkType());
            checkInfo.setLinkLineItemNo(taskIm.getLineItemNo());
            checkInfos.add(checkInfo);
        }
        String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + taskIm.getStackNo();
        RLock lock = redissonClient.getLock(rediskey1);
        try {
            boolean b = lock.tryLock(0, 300, TimeUnit.SECONDS);
            if (b){
                LambdaQueryWrapper<BusiCheckLog> qwCheckLog = new LambdaQueryWrapper<>();
                qwCheckLog.eq(BusiCheckLog::getLinkNo,taskIm.getLinkNo());
                qwCheckLog.eq(BusiCheckLog::getLinkLineItemNo,taskIm.getLineItemNo());
                BusiCheckLog checkLog1 = busiCheckLogService.getOne(qwCheckLog, false);
                if (checkLog1 == null) {
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_CHECK_LOG, "10");
                    LambdaQueryWrapper<BusiTaskIm> qwTaskIm1 = new LambdaQueryWrapper<>();
                    qwTaskIm1.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
                    qwTaskIm1.eq(BusiTaskIm::getGoodsNo,taskIm.getGoodsNo());
                    qwTaskIm1.eq(BusiTaskIm::getSuplyCode,taskIm.getSuplyCode());
                    qwTaskIm1.eq(BusiTaskIm::getStackNo,taskIm.getStackNo());
                    qwTaskIm1.eq(BusiTaskIm::getTaskType,taskIm.getTaskType());
                    List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm1);
                    int sum = list.stream().mapToInt(item -> item.getTaskNum().intValue()).sum();
                    int sum1 = list.stream().mapToInt(item -> Integer.parseInt(item.getAttr2())).sum();
                    checkLog1 = new BusiCheckLog();
                    checkLog1.setCheckNo(code);
                    checkLog1.setGoodsNo(taskIm.getGoodsNo());
                    checkLog1.setGoodsName(taskIm.getGoodsName());
                    checkLog1.setCheckNum(new BigDecimal(sum1));
                    checkLog1.setNgNum(checkLog.getNgNum());
                    checkLog1.setAllNum(new BigDecimal(sum));
                    checkLog1.setImNum(taskIm.getTaskNum());
                    checkLog1.setBackNum(new BigDecimal("0"));
                    checkLog1.setConfirmUser(login.getWorkNo());
                    checkLog1.setConfirmTime(new Date());
                    checkLog1.setProduceBatchNo(taskIm.getProduceBatchNo());
                    checkLog1.setImBatchNo(taskIm.getImBatchNo());
                    checkLog1.setPriority(taskIm.getPriority());
                    checkLog1.setLinkNo(taskIm.getLinkNo());
                    checkLog1.setLinkType(taskIm.getLinkType());
                    checkLog1.setLinkLineItemNo(taskIm.getLineItemNo());
                    checkLog1.setSuplyCode(taskIm.getSuplyCode());
                    checkLog1.setSuplyName(taskIm.getSuplyName());
                    busiCheckLogService.saveMain(checkLog1, checkInfos);
                }else{
                    busiCheckInfoService.saveBatch(checkInfos);
                }
                com.base.modules.wms.busi.pdaapi.entity.ApiEntity apiEntity = new com.base.modules.wms.busi.pdaapi.entity.ApiEntity();
                apiEntity.setListType(CommonConstant.TASK_TYPE_JIANYAN_ONE);
                apiEntity.setQuery01(taskIm.getTaskNo());
                apiEntity.setQuery02(checkLog.getNgNum().intValue()+"");
                wmsPdaService.updaeTaskType01(apiEntity);
            }else{
                return Result.error("C118(09):任务-检验完成,此任务托盘正在操作中,请稍后在试！%s",taskIm.getStackNo());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            if (lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
        return Result.OK("操作成功！");
    }

    /**
     * 编辑
     *
     * @param busiTaskIm
     * @return
     */
    @AutoLog(value = "任务-入库-编辑")
    @ApiOperation(value = "任务-入库-编辑", notes = "任务-入库-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiTaskIm busiTaskIm) {
        busiTaskIm.setTaskNum(null);
        busiTaskIm.setCompleteNum(null);
        busiTaskImService.updateById(busiTaskIm);
        return Result.OK("编辑成功!");
    }


    /**
     * 编辑
     *
     * @return
     */
    @AutoLog(value = "任务-返回未完成任务树")
    @ApiOperation(value = "任务-返回未完成任务树", notes = "任务-返回未完成任务树")
    @GetMapping(value = "/treeTaskImMenu")
    public Result<?> treeTaskImMenu(@RequestParam(name = "taskType", required = false) String taskType) {

        List<BusiTaskImVo> treeTaskImMenu = busiTaskImService.treeTaskImMenu(taskType);
        Map<String, List<BusiTaskImVo>> whNoMap = treeTaskImMenu.stream().collect(Collectors.groupingBy(BusiTaskImVo::getWhNo, Collectors.toList()));

        List<BusiTaskImTreeVo> treeVos = new ArrayList<>();
        for (Map.Entry<String, List<BusiTaskImVo>> entry : whNoMap.entrySet()) {
            String whNo = entry.getKey();
            BusiTaskImVo taskImVo = entry.getValue().get(0);
            BusiTaskImTreeVo treeVo = new BusiTaskImTreeVo();
            treeVo.setQuery01(whNo);
            treeVo.setQuery02(taskImVo.getWhName());
            treeVo.setQuery03("whNo");

            Map<String, List<BusiTaskImVo>> workClassMap = entry.getValue().stream().collect(Collectors.groupingBy(BusiTaskImVo::getWorkClass, Collectors.toList()));
            List<BusiTaskImTreeVo> workClass = new ArrayList<>();
            for (Map.Entry<String, List<BusiTaskImVo>> work : workClassMap.entrySet()) {
                String workKey = work.getKey();
                BusiTaskImTreeVo workClassVo = new BusiTaskImTreeVo();
                workClassVo.setParentId(whNo);
                workClassVo.setQuery01(workKey);
                workClassVo.setQuery02(work.getValue().get(0).getShiftName());
                workClassVo.setQuery03("workClass");

                List<BusiTaskImVo> value = work.getValue();
                List<BusiTaskImTreeVo> treeVos1 = new ArrayList<>();
                for (BusiTaskImVo imVo : value) {
                    BusiTaskImTreeVo treeVo1 = new BusiTaskImTreeVo();
                    treeVo1.setParentId(workKey);
                    treeVo1.setQuery01(imVo.getWorkClassDate());
                    treeVo1.setQuery02(imVo.getWorkClassDate());
                    treeVo1.setQuery03("WorkClassDate");
                    treeVos1.add(treeVo1);
                }
                workClassVo.setSonTrees(treeVos1);
                workClass.add(workClassVo);
            }
            treeVo.setSonTrees(workClass);
            treeVos.add(treeVo);
        }

        return Result.OK(treeVos);
    }


    /**
     * 编辑
     *
     * @return
     */
    @AutoLog(value = "任务-返回未完成任务树")
    @ApiOperation(value = "任务-返回未完成任务树", notes = "任务-返回未完成任务树")
    @GetMapping(value = "/getTaskList")
    public Result<?> getTaskList(BusiTaskImVo taskIm,
                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                 HttpServletRequest req) {
        Page<BusiTaskIm> page = new Page<>(pageNo, pageSize);
        Page<BusiTaskIm> pageList = busiTaskImService.getTaskList(page, taskIm);
        return Result.OK(pageList);
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "任务-入库-通过id删除")
    @ApiOperation(value = "任务-入库-通过id删除", notes = "任务-入库-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        busiTaskImService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "任务-入库-批量删除")
    @ApiOperation(value = "任务-入库-批量删除", notes = "任务-入库-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.busiTaskImService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "任务-入库-通过id查询")
    @ApiOperation(value = "任务-入库-通过id查询", notes = "任务-入库-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        BusiTaskIm busiTaskIm = busiTaskImService.getById(id);
        if (busiTaskIm == null) {
            return Result.error("C118(10):任务-入库-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(busiTaskIm);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiTaskIm
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskIm busiTaskIm) {
        String  taskType = "all";
        if(StringUtil.isNotEmpty(busiTaskIm.getTaskType())){
            taskType = "all"+busiTaskIm.getTaskType();
        }
        return super.exportXls(request, busiTaskIm, BusiTaskIm.class, "在线任务-"+taskType);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiTaskIm
     */
    @RequestMapping(value = "/exportXls1")
    public ModelAndView exportXls1(HttpServletRequest request, BusiTaskIm busiTaskIm) {
        ModelAndView modelAndView = null;
        if (TASK_TYPE_YUEKU.equals(busiTaskIm.getTaskType())) {
            modelAndView = WmsUtil.exportXls(QianliaoReportImport.class, "欠料计划表", busiTaskIm, busiTaskImService, request);
        }
        return modelAndView;
    }


    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, BusiTaskIm.class);
    }

    /**
     * 理货回传
     */
    @AutoLog(value = "理货回传")
    @ApiOperation(value = "理货回传", notes = "理货回传")
    @PostMapping(value = "/getimnoupdate")
    public Result<?> getimnoupdate(@RequestBody BdtState bdtState) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiIm::getImNo, bdtState.getImNO());
        BusiIm busiIm = imService.getOne(qw, false);
        LambdaQueryWrapper<BusiTaskIm> eqTaskIm = new LambdaQueryWrapper<>();
        eqTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
        eqTaskIm.eq(BusiTaskIm::getTaskType, CommonConstant2022.TASK_TYPE_NARU).or().eq(BusiTaskIm::getTaskType, CommonConstant.TASK_STATUS_YRC);
        eqTaskIm.eq(BusiTaskIm::getLinkNo, busiIm.getImNo());
        List<BusiTaskIm> list = busiTaskImService.list(eqTaskIm);
        if ("正常理货".equals(bdtState.getTallyWayQf())) {
            if (CollectionUtil.isEmpty(list)) {
                busiIm.setLhSta("Y");
                busiIm.setState("待确认");
                imService.updateById(busiIm);
            }
        } else {
            LambdaQueryWrapper<BusiTaskIm> eqTaskIm2 = new LambdaQueryWrapper<>();
            eqTaskIm2.eq(BusiTaskIm::getTaskStatus, CommonConstant2022.TASK_TALLYTYPE_WWC);
            eqTaskIm2.eq(BusiTaskIm::getTaskType, CommonConstant2022.TASK_TYPE_SHANGJIA);
            eqTaskIm2.eq(BusiTaskIm::getExamineStatus, CommonConstant2022.LIHUO_BH);
            eqTaskIm2.eq(BusiTaskIm::getLinkNo, busiIm.getImNo());
            List<BusiTaskIm> list2 = busiTaskImService.list(eqTaskIm2);
            if (CollectionUtil.isEmpty(list2)) {
                busiIm.setLhStayc("Y");
                busiIm.setState("重复理货");
                imService.updateById(busiIm);
            }
        }

        Boolean zdjy = wmsCheckUtil.getZdjy();
        if (zdjy) {
            try {
                executor.execute(new Runnable() {
                    @Override
                    public void run() {

                        List<BaseGoods> baseGoods = bdtState.getBaseGoods();
                        //附件视频图片
                        //数量总和
                        String sum = "";
                        for (BaseGoods baseGood : baseGoods) {
                            sum += baseGood.getQuantity();
                            LambdaQueryWrapper<BusiAttch> qw2 = new LambdaQueryWrapper<>();
                            qw2.eq(BusiAttch::getLinkNo, bdtState.getImNO());
                            qw2.eq(BusiAttch::getLinkType, "理货");
                            qw2.eq(BusiAttch::getAttr5, "未上传");
                            String a = baseGood.getGoodsNo() + baseGood.getProductionTime() + baseGood.getBatchNo();
                            qw2.eq(BusiAttch::getLinkLineItemNo, a);
                            List<BusiAttch> list = busiAttchService.list(qw2);
                            //视频图片
                            //图片路径
                            String url = "";
                            //视频路径
                            String video = "";
                            for (BusiAttch busiAttch : list) {
                                String fileAddr = busiAttch.getFileAddr();
                                if (StringUtils.isNotBlank(fileAddr)) {
                                    String[] split = fileAddr.split(",");

                                    for (String s : split) {
                                        String reg = ".+(.JPEG|.jpeg|.JPG|.jpg|.GIF|.gif|.BMP|.bmp|.PNG|.png)$";
                                        Pattern pattern = Pattern.compile(reg);
                                        Matcher matcher = pattern.matcher(s);
                                        if (matcher.find()) {
                                            url += s + ",";
                                        } else {
                                            video += s + ",";
                                        }
                                    }
                                    busiAttch.setAttr5("已上传");
                                    busiAttchService.updateById(busiAttch);

                                }
                            }
                            //图片路径
                            if (StringUtils.isNotEmpty(url)) {
                                baseGood.setImgUrl(url.substring(0, url.length() - 1));
                            }
                            //视频路径
                            if (StringUtils.isNotEmpty(video)) {
                                baseGood.setVideoUrl(video.substring(0, video.length() - 1));
                            }
                        }
//                        bdtState.setImgUrl(zurl.substring(0, zurl.length() - 1));
//                        bdtState.setImgUrl(zvideo.substring(0, zvideo.length() - 1));
                        if (busiIm != null) {
                            if (StringUtils.isNotBlank(busiIm.getTallyType())) {
                                if ("件".equals(busiIm.getTallyType())) {
                                    //理货类型
                                    bdtState.setTallyWay(String.valueOf(CommonConstant2022.DATATYPE_ZERO));
                                } else if ("箱".equals(busiIm.getTallyType())) {
                                    //理货类型
                                    bdtState.setTallyWay(String.valueOf(CommonConstant2022.DATATYPE_ONE));
                                } else if ("托".equals(busiIm.getTallyType())) {
                                    //理货类型
                                    bdtState.setTallyWay(String.valueOf(CommonConstant2022.DATATYPE_TWO));
                                }
                            }
                        }
                        //理货类型
                        bdtState.setTypes("lihuo");
                        //理货操作时间
                        bdtState.setOpDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                        //备注
                        bdtState.setRemarks("");
                        //流水号
                        bdtState.setReqNo(String.valueOf(System.currentTimeMillis()));
                        //订单类型
                        if (busiIm != null) {
                            //查询仓库
                            LambdaQueryWrapper<ConfWh> ConfWhqw = new LambdaQueryWrapper<>();
                            ConfWhqw.eq(ConfWh::getWhNo, busiIm.getWhNo());
                            ConfWh confWh = confWhService.getOne(ConfWhqw);
                            bdtState.setOrderType(busiIm.getTypeoforder());
                            bdtState.setOpSiteCode(busiIm.getWhNo());
                            bdtState.setOpSiteName(confWh.getWhName());
                            //订单号
                            bdtState.setOrderCode(busiIm.getOmsOrderid());
                        }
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
                        //将理货状态传回oms
                        bdtState.setQuantity(sum);
                        bdtState.setInoutType("入库");
                        System.out.println(("理货回传====" + bdtState));

                        JSONObject pashlihuo = bdtPushInterface.pashlihuo(bdtState);

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


        return Result.ok();
    }

    /**
     * 根据单号查询物料
     */
    @AutoLog(value = "根据单号查询物料")
    @ApiOperation(value = "根据单号查询物料", notes = "根据单号查询物料")
    @GetMapping("/getImnoGoods")
    public Result<?> getImnoGoods(@RequestParam(name = "imNo", required = true) String imNo) {
        LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiIm::getImNo, imNo);
        BusiIm busiIm = imService.getOne(qw, false);
        List<BusiImInfo> list = new ArrayList<>();
        if (busiIm != null) {
            LambdaQueryWrapper<BusiImInfo> qwInfo = new LambdaQueryWrapper<>();
            qwInfo.eq(BusiImInfo::getImNo, busiIm.getImNo());
            list = busiImInfoService.list(qwInfo);
        }
        BusiImPage busiImPage = new BusiImPage();
        BeanUtils.copyProperties(busiIm, busiImPage);
        busiImPage.setBusiImInfoList(list);
        return Result.ok(busiImPage);
    }

    /**
     * 到货确认返回
     *
     * @return
     */
    @AutoLog(value = "到货确认返回")
    @ApiOperation(value = "到货确认返回", notes = "到货确认返回")
    @GetMapping(value = "/arrivalConfirmation")
    public Result<?> arrivalConfirmation(@RequestParam(name = "imNo", required = true) String imNo) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaQueryWrapper<BusiAttch> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BusiAttch::getLinkNo, imNo);
        qw2.eq(BusiAttch::getLinkType, "到货确认");
        BusiAttch busiAttch = busiAttchService.getOne(qw2, false);
        //查询入库主表
        LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiIm::getImNo, imNo);
        BusiIm busiIm = imService.getOne(qw, false);
        Boolean zdjy = wmsCheckUtil.getZdjy();
        if (zdjy) {
            try {
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        if (busiAttch != null) {
                            BdtState bdtState = new BdtState();
                            String fileAddr = "";

                            //视频图片
                            fileAddr = busiAttch.getFileAddr();
                            String[] split = fileAddr.split(",");
                            //图片路径
                            String url = "";
                            //视频路径
                            String video = "";
                            for (String s : split) {
                                String reg = ".+(.JPEG|.jpeg|.JPG|.jpg|.GIF|.gif|.BMP|.bmp|.PNG|.png)$";
                                Pattern pattern = Pattern.compile(reg);
                                Matcher matcher = pattern.matcher(s);
                                if (matcher.find()) {
                                    url += s + ",";
                                } else {
                                    video += s + ",";
                                }
                            }
                            //图片路径
                            if (StringUtils.isNotEmpty(url)) {
                                bdtState.setImgUrl(url.substring(0, url.length() - 1));
                            }
                            //视频路径
                            if (StringUtils.isNotEmpty(video)) {
                                bdtState.setVideoUrl(video.substring(0, video.length() - 1));
                            } else {
                                bdtState.setVideoUrl("111");
                            }
                            bdtState.setOpDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                            bdtState.setOpManCode(loginUser.getUsername());
                            bdtState.setOpManName(loginUser.getUsername());
                            bdtState.setOpType(String.valueOf(CommonConstant2022.DATATYPE_ONE));
                            bdtState.setOrderCode(busiIm.getOmsOrderid());
                            bdtState.setOrderStatus(CommonConstant2022.BDTSTATE_DHQR);
                            bdtState.setOrderType(busiIm.getTypeoforder());
                            bdtState.setDataFrom("到货确认");
                            bdtState.setInoutType("入库");
                            bdtState.setTypes(CommonConstant2022.BDTSTATE_DHQR);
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
                            bdtState.setOrderStatusCn(CommonConstant2022.BDTSTATE_DHQR);
                            //订单状态英文
                            bdtState.setOrderStatusEn("daohuoqueren");
                            bdtState.setRemark("");
                            JSONObject pashlihuo = bdtPushInterface.pashlihuo(bdtState);
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return Result.ok();
    }


    /**
     * 单号查询理货任务
     *
     * @return
     */
    @AutoLog(value = "单号查询理货任务")
    @ApiOperation(value = "单号查询理货任务", notes = "单号查询理货任务")
    @GetMapping(value = "/getImNoLihuo")
    public Result<?> getImNoLiHuo(@RequestParam(name = "imNo", required = true) String imNo,
                                  @RequestParam(name = "type", required = true) String type) {
        List<BusiTaskIm> busiTaskImList = new ArrayList<>();
        if ("zclh".equals(type)) {
            LambdaQueryWrapper<BusiTaskImHis> qw = new LambdaQueryWrapper<>();
            qw.isNull(BusiTaskImHis::getRemark);
            qw.eq(BusiTaskImHis::getLinkNo, imNo);
            qw.isNotNull(BusiTaskImHis::getStackNo);
            qw.eq(BusiTaskImHis::getTaskType, "naru");
            List<BusiTaskImHis> list = busiTaskImHisService.list(qw);
            if (CollectionUtil.isNotEmpty(list)) {
                throw new JeecgBootException("任务未完成");
            }
            if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ) {
                busiTaskImList = busiTaskImMapper.getImNoLiHuo2(imNo);
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                busiTaskImList = busiTaskImMapper.getImNoLiHuo(imNo);
            }
        } else {
            if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ) {
                busiTaskImList = busiTaskImMapper.getImNoLiHuo4(imNo);
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                busiTaskImList = busiTaskImMapper.getImNoLiHuo3(imNo);
            }
        }

        return Result.ok(busiTaskImList);
    }


    /**
     * 查询出库任务占用库存数量
     *
     * @return
     */
    @AutoLog(value = "查询出库任务占用库存数量")
    @ApiOperation(value = "查询出库任务占用库存数量", notes = "查询出库任务占用库存数量")
    @GetMapping(value = "/getTaskOccupation")
    public Result<?> getTaskOccupation(@RequestParam(name = "goodsNo", required = true) String goodsNo,
                                       @RequestParam(name = "suplyCode", required = true) String suplyCode,
                                       @RequestParam(name = "imBatchNo", required = true) String imBatchNo,
                                       @RequestParam(name = "produceBatchNo", required = true) String produceBatchNo,
                                       @RequestParam(name = "whNo", required = true) String whNo,
                                       @RequestParam(name = "oms_orderid", required = false) String oms_orderid,
                                       @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        HashMap<String, String> map = new HashMap<>();
        map.put("goodsNo", goodsNo);
        map.put("suplyCode", suplyCode);
        map.put("imBatchNo", imBatchNo);
        map.put("produceBatchNo", produceBatchNo);
        map.put("whNo", whNo);
        if (StringUtils.isNotEmpty(oms_orderid)) {
            map.put("oms_orderid", oms_orderid);
        }
        IPage<BusiTaskIm> allChukuYwc = busiTaskImService.getTaskOccupation(page, map);
        return Result.ok(allChukuYwc);
    }

    /**
     * 查询理货时合适包材
     *
     * @return
     */
    @AutoLog(value = "查询理货时合适包材")
    @ApiOperation(value = "查询理货时合适包材", notes = "查询理货时合适包材")
    @GetMapping(value = "/getTaskConsumable")
    public Result<?> getTaskOccupationMaterial(@RequestParam(name = "longs", required = true) String longs,
                                               @RequestParam(name = "widths", required = true) String widths,
                                               @RequestParam(name = "heighs", required = true) String heighs) {
        String volume = String.valueOf(Math.round(Float.valueOf(longs) * Float.valueOf(widths) * Float.valueOf(heighs)));
        LambdaQueryWrapper<BaseContainer> qw = new LambdaQueryWrapper();
        qw.gt(BaseContainer::getVolume, volume);
        List<BaseContainer> list = iBaseContainerService.list(qw);
        return Result.ok(list);
    }

    /**
     * 到货确认返回
     *
     * @return
     */
    @AutoLog(value = "到货确认返回")
    @ApiOperation(value = "到货确认返回", notes = "到货确认返回")
    @GetMapping(value = "/onShelves")
    public Result<?> onShelves(@RequestParam(name = "tarStorage", required = true) String tarStorage,
                               @RequestParam(name = "stackNos", required = true) String stackNos) {
        if (StringUtil.isNotEmpty(stackNos) && stackNos.endsWith(",")) {
            stackNos = stackNos.substring(0, stackNos.length() - 1);
        }
        if (StringUtil.isEmpty(stackNos)) {
            return Result.error("C118(11):到货确认返回,请选择记录");
        }
        if (StringUtil.isEmpty(tarStorage)) {
            return Result.error("C118(12):到货确认返回,目标仓位不能为空");
        }
        BaseBin baseBin = baseBinService.lambdaQuery().eq(BaseBin::getBinNo, tarStorage).one();
        if (baseBin == null) {
            return Result.error("C118(13):到货确认返回,目标仓位不存在");
        }
        if (wmsCheckUtil.getProdHL()){
            try {
                LambdaUpdateWrapper<BusiTaskIm> busiTaskImLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                busiTaskImLambdaUpdateWrapper.in(BusiTaskIm::getStackNo, stackNos.split(","));
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                busiTaskImLambdaUpdateWrapper.eq(BusiTaskIm::getTaskStatus, TASK_IM_ZXZ);
                busiTaskImLambdaUpdateWrapper.set(BusiTaskIm::getTaskStatus, TASK_TALLYTYPE_WWC);
                busiTaskImService.update(busiTaskImLambdaUpdateWrapper);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        ApiEntity apiEntity = new ApiEntity();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        apiEntity.setUserNO(loginUser.getWorkNo());
        apiEntity.setQuery03(tarStorage); // 目标仓位
        apiEntity.setQuery27(stackNos); // 箱号
        apiEntity.setQuery30(CommonConstantLW.TASK_JIANYAN_QR); // 确认
        apiEntity.setListType(CommonConstantLW.TASK_TYPE_SHANGJIA); // 上架
        try {
            lwWmsCheckUtil.shangjia(apiEntity);
        } catch (InvocationTargetException e) {
            return Result.error("C118(14):到货确认返回,操作失败InvocationTargetException:%s" , e.getMessage());
        } catch (IllegalAccessException e) {
            return Result.error("C118(15):操作失败IllegalAccessException:%s" , e.getMessage());
        }
        return Result.OK();
    }

}




