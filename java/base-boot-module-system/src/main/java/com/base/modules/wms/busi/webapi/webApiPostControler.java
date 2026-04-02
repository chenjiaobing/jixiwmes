package com.base.modules.wms.busi.webapi;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.utils.EntityConverterUtil;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.document.service.ILwDocumentItemService;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.busi.vo.BusiOmPage;
import com.base.modules.wms.busi.webapi.entity.*;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant2022.TASK_TYPE_XIAJIA;
import static com.base.common.constant.CommonConstantHL.*;

/**
 * @Description: PDA任务添加更新api
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "WEB任务添加更新api")
@RestController
@RequestMapping("/base/webPapi")
@Slf4j
public class webApiPostControler {
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private IBusiImService busiImService;
    @Autowired
    private ILwPushItemService lwPushItemService;
    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private IBusiOmInfoService busiOmInfoService;
    @Autowired
    private IBusiWorkService busiWorkService;
    @Autowired
    private IBusiWorkInfoService busiWorkInfoService;
    @Autowired
    private IActBusinessService actBusinessService;
    @Autowired
    private IBusiPandianCmpreService pandianCmpreService;
    @Autowired
    private IBusiTaskPandianService taskPandianService;
    @Autowired
    private IBusiTaskPandianHisService taskPandianHisService;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private ILwDocumentItemService documentItemService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private EntityConverterUtil entityConverterUtil;
    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;

    @Autowired
    private IBusiTaskYikuHisService iBusiTaskYikuHisService;
    @AutoLog(value = "PO提交记录")
    @ApiOperation(value = "PO提交记录", notes = "PO提交记录")
    @PostMapping(value = "/postdata")
    public Result<?> postdata(@RequestBody ApiPostPage apiPostPage,
                              HttpServletRequest req) throws Exception {
        String sourceType = apiPostPage.getSourceType();
        List<ApiEntity> list01 = apiPostPage.getList01();
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername("admin");
        }
        String key = "WMS:GEN:FALIAO"+login.getUsername();
        if (redisUtil.hasKey(key)){
            return Result.error("C144(01):程序执行中请等待执行完毕！");
        }else{
            redisUtil.set(key,"1",5*60);
        }

        try {
            if ("caigou".equals(sourceType)) {
                busiImService.generateImByPo(list01);
            }

            if ("xiajia".equals(sourceType)) {

                for (ApiEntity apiEntity : list01) {
                    BusiOm byId = busiOmService.getById(apiEntity.getId());
                    String linkNo = byId.getOmNo();
                    String username = login.getUsername();
                    busiTaskImService.BatchOpTaskType(linkNo, username, TASK_TYPE_FALIAO);
                }

            }

            if ("jipei".equals(sourceType)) {

                for (ApiEntity apiEntity : list01) {
                    BusiOm byId = busiOmService.getById(apiEntity.getId());

                    String linkNo = byId.getOmNo();
                    String username = login.getUsername();
                    busiTaskImService.BatchOpTaskType(linkNo, username, TASK_TYPE_JIPEI);
                }

            }

            if ("jiagong".equals(sourceType)) {
                String warehouseCode = "";
                for (ApiEntity apiEntity : list01) {
                    String supplyNo = "";
                    String supplierName = "";
                    BusiWork byId = busiWorkService.getById(apiEntity.getId());
                    warehouseCode = byId.getWarehouseCode();
                    BaseGoodsSupply one = wmsGoodsUtil.getGoodsSup(warehouseCode, byId.getWorkGoodsNo(), byId.getSupplierCode());
                    Assert.notNull(one, "供应商物料不存在！");
                    supplyNo = one.getSupplyNo();
                    supplierName = one.getSupplierName();
                    BusiImPage busiImPage = new BusiImPage();
                    List<BusiImInfo> busiImInfoList = new ArrayList<>();
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM, "naru");
                    busiImPage.setImNo(code);
                    busiImPage.setOrderType("naru");
                    busiImPage.setSupplierCode(supplyNo);
                    busiImPage.setSupplierName(supplierName);
                    busiImPage.setIsYuyue(0);
                    busiImPage.setExpectTime(new Date());
                    busiImPage.setActTime(new Date());
                    busiImPage.setIsEmptyContainer(0);
                    busiImPage.setPriority("0");
                    busiImPage.setNeedTime(new Date());
                    busiImPage.setWarehouseCode(warehouseCode);
                    busiImPage.setStatus(CAR_SEQ_STATUS_ZT);
                    busiImPage.setShPlace(CommonConstant.BUSI_IM_SHPLACE_GYS);
                    String query01 = apiEntity.getQuery01();//采购订单行项目号
                    BusiImInfo busiImInfo = new BusiImInfo();
                    busiImInfo.setMaterialCode(byId.getWorkGoodsNo());
                    busiImInfo.setMaterialName(byId.getMaterialName());
                    busiImInfo.setUnit(byId.getUnit());
                    busiImInfo.setPlanNum(new BigDecimal(query01));
                    busiImInfo.setActNum(new BigDecimal("0"));
                    busiImInfo.setRemark(byId.getRemark());
                    busiImInfo.setBatchNo("");
                    busiImInfo.setLineItemNo(byId.getId());
                    busiImInfo.setMianjianType("");
                    busiImInfo.setIsSongjian(0);
                    busiImInfo.setSongjianNum(new BigDecimal("0"));
                    busiImInfo.setSongjianBl(new BigDecimal("0"));
                    busiImInfo.setSpecs("");
                    busiImInfo.setBoxNum(new BigDecimal("0"));
                    busiImInfo.setBoxNumUnit(new BigDecimal("0"));
                    // TODO: 2022/4/25
                    busiImInfo.setImGoodsType("");
                    busiImInfo.setBoxNo("");
                    busiImInfo.setBatchNo(DateUtils.date2Str(new Date(), DateUtils.yyyyMMdd.get()));
                    busiImInfo.setImGoodsType(STOCK_USE_TYPE_LCJ);
                    busiImInfo.setStatus(byId.getStatus());
                    busiImInfo.setIsReturn(byId.getIsReverse());
                    busiImInfo.setSupplierCode(supplyNo);
                    busiImInfo.setSupplierName(supplierName);
                    busiImInfoList.add(busiImInfo);
                    busiImPage.setBusiImInfoList(busiImInfoList);
                    BusiIm busiIm = new BusiIm();
                    BeanUtils.copyProperties(busiImPage, busiIm);
    //                busiIm.setAttr1("gen");
                    busiImService.saveMain(busiIm, busiImPage.getBusiImInfoList());
                }
            }
            if ("jihua".equals(sourceType)) {
                for (ApiEntity apiEntity : list01) {
                    BusiIm byId = busiImService.getById(apiEntity.getId());
                    if (!BUSI_DEFAULT_STATUS_1.equals(byId.getIsGenerate()) && !TASK_DAYPLAN_STATUS_YQX.equals(byId.getStatus())) {
                        busiImService.genall(byId.getImNo());
                    }
                }
            }
            if ("chuku".equals(sourceType)) {
                HashMap<String, Map<String, String>> hashMap = new HashMap<>();
                for (ApiEntity apiEntity : list01) {
                    String workInfoId = apiEntity.getId();
                    BusiWorkInfo byId = busiWorkInfoService.getById(workInfoId);
                    LambdaQueryWrapper<BusiWork> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(BusiWork::getWorkNo, byId.getWorkNo());
                    BusiWork one = busiWorkService.getOne(queryWrapper, false);
                    Map<String, String> map = new HashMap<>();
                    map.put("supplierName", byId.getSupplierName());
                    map.put("warehouseCode", one.getWarehouseCode());
                    map.put("planTime", DateUtils.date2Str(one.getPlanTime(), DateUtils.datetimeFormat.get()));
                    map.put("planId", one.getPlanId());
                    map.put("planNo", one.getPlanNo());
                    map.put("workNo", one.getWorkNo());
                    map.put("priority", one.getPriority());
                    hashMap.put(byId.getSupplierCode(), map);
                }
                for (Map.Entry<String, Map<String, String>> stringStringEntry : hashMap.entrySet()) {
                    String supplyNo = stringStringEntry.getKey();
                    Map<String, String> map = stringStringEntry.getValue();
                    String supplierName = map.get("supplierName");
                    String warehouseCode = map.get("warehouseCode");
                    String planTime = map.get("planTime");
                    String planId = map.get("planId");
                    String planNo = map.get("planNo");
                    String workNo = map.get("workNo");
                    String priority = map.get("priority");
                    List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, "jiagong");
                    BusiOmPage busiOmPage = new BusiOmPage();
                    busiOmPage.setOmNo(code);
                    busiOmPage.setPlanNo(planNo);
                    busiOmPage.setPlanId(planId);
                    busiOmPage.setEndTime(DateUtils.str2Date(planTime, DateUtils.datetimeFormat.get()));
                    busiOmPage.setPlanTime(new Date());
                    busiOmPage.setPlanUser("");
                    busiOmPage.setRemark("");
                    busiOmPage.setOmType("8");
                    busiOmPage.setPriority(StringUtils.isBlank(priority) ? "0" : priority);
                    busiOmPage.setWarehouseCode(warehouseCode);
                    busiOmPage.setLinkNo(workNo);
                    busiOmPage.setLinkType("");
                    busiOmPage.setSupplierCode(supplyNo);
                    busiOmPage.setSupplierName(supplierName);
                    busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                    busiOmPage.setStatus(TASK_DAYPLAN_STATUS_WWC);

                    for (ApiEntity apiEntity : list01) {
                        String workInfoId = apiEntity.getId();//采购订单行项目号
                        String query01 = apiEntity.getQuery01();//采购订单行项目号
                        BusiWorkInfo byId = busiWorkInfoService.getById(workInfoId);
                        String workNo1 = byId.getWorkNo();

                        if (supplyNo.equals(byId.getSupplierCode())) {
                            BusiOmInfo busiOmInfo = new BusiOmInfo();
                            busiOmInfo.setOmNo(code);
                            busiOmInfo.setMaterialCode(byId.getMaterialCode());
                            busiOmInfo.setMaterialName(byId.getMaterialName());
                            busiOmInfo.setPlanNum(new BigDecimal(query01));
                            busiOmInfo.setUnit(byId.getUnit());
                            busiOmInfo.setCompleteNum(new BigDecimal("0"));
                            busiOmInfo.setStatus("");
                            busiOmInfo.setRemark("");
                            busiOmInfo.setLineItemNo(byId.getId());
                            busiOmInfo.setIsReverse(0);
                            busiOmInfo.setSpecs("");
                            busiOmInfo.setBoxNum(new BigDecimal("0"));
                            busiOmInfo.setBoxNo("");
                            busiOmInfo.setSupplierCode(byId.getSupplierCode());
                            busiOmInfo.setSupplierName(byId.getSupplierName());
                            busiOmInfo.setBcNo("");

                            busiOmInfoList.add(busiOmInfo);
                        }
                    }
                    busiOmPage.setBusiOmInfoList(busiOmInfoList);
                    BusiOm busiOm = new BusiOm();
                    BeanUtils.copyProperties(busiOmPage, busiOm);

                    busiOmService.saveMain(busiOm, busiOmPage.getBusiOmInfoList());
                }
            }

            if ("faliao".equals(sourceType)) {
                int i = 0;
                int j = 0;
                StringBuffer errmsgs = new StringBuffer();
                String checkPLD = sysDictService.getTextByCode("generateFaliao", "CheckPLD");
                for (ApiEntity apiEntity : list01) {
                    String omNo = apiEntity.getId();//采购订单行项目号
                    BusiOm om = busiOmService.getByOmNo(omNo);
                    if (!wmsCheckUtil.getProdHL()){
                        if (!wmsCheckUtil.getProdLw()) {
                            if (BUSI_DEFAULT_STATUS_1.equals(om.getIsGenerate()) || TASK_DAYPLAN_STATUS_YQX.equals(om.getStatus())) {
                                continue;
                            }
                        }
                    }
                    if (TASK_DAYPLAN_STATUS_YGB.equals(om.getStatus())) {
                        errmsgs.append("已关闭的单据：" + omNo + ";\n");
                        continue;
                    }
                    String omType = om.getOmType();
                    if ("blpthck".equals(omType) || "2".equals(omType) || "4".equals(omType) || "9".equals(omType)) {
                        // 返修出库生成发料
                        boolean b = wmsGenerateTaskUtil.generateFaliaobyOmCk(omNo);
                        if (!b) {
                            i++;
                            continue;
                        }
                    } else {
                        if ("PLD".equals(omType) && "1".equals(checkPLD)) {
                            // 校验配料单
                            List<BusiOmInfo> omList = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omNo).list();
                            if (omList == null || omList.size() == 0) {
                                errmsgs.append("无出库详细表：" + omNo + ";\n");
                                i++;
                                continue;
                            }
                            BigDecimal planNum = BigDecimal.ZERO;
                            for (BusiOmInfo omInfo : omList) {
                                planNum = planNum.add(omInfo.getPlanNum()).setScale(2, RoundingMode.HALF_UP);
                            }
                            BigDecimal menge = BigDecimal.ZERO;
                            List<LwDocumentItem> diList = documentItemService.lambdaQuery().eq(LwDocumentItem::getAsscode, omNo).list();
                            if (diList != null && diList.size() > 0) {
                                for (LwDocumentItem diItem : diList) {
                                    BigDecimal itemMenge = BigDecimal.ZERO;
                                    try {
                                        itemMenge = new BigDecimal(diItem.getMenge());
                                    } catch (Exception e) {
                                        itemMenge = BigDecimal.ZERO;
                                        e.printStackTrace();
                                    }
                                    menge = menge.add(itemMenge).setScale(2, RoundingMode.HALF_UP);
                                }
                            }
                            if (menge.subtract(planNum).compareTo(BigDecimal.ONE) > 0) {
                                // 单据数量与计划数量只差大于1,则表示未全部生成
                                errmsgs.append("出库详细未全部生成：" + omNo + ";\n");
                                i++;
                                continue;
                            }
                        }
                        boolean b = wmsGenerateTaskUtil.generateFaliaobyOm(omNo);
                        if (!b) {
                            i++;
                            continue;
                        } else {
                            if (wmsCheckUtil.getProdHL()) {
                                List<BusiOmInfo> infoList = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omNo).list();
                                //当前出库单差数
                                Map<String, Integer> stringIntegerMap = new HashMap<>();
                                //如果是调拨出库单，生成发料后查询计划数量与生成数量是否满足计划数，不满足则自动生成
                                if (TASK_OM_DBCKDD.equals(omType)) {
                                    //判断该订单是否已生成移库补货单
                                    List<BusiOm> list = busiOmService.lambdaQuery().eq(BusiOm::getLinkNo, omNo).list();
                                    if (CollectionUtil.isEmpty(list)) {
                                        //需要移库的物料
                                        List<BusiOmInfo> goodsOmList = new ArrayList<>();

                                        if (CollectionUtils.isEmpty(infoList)) {
                                            continue;
                                        }
                                        for (BusiOmInfo busiOmInfo : infoList) {
                                            int num = busiOmInfo.getPlanNum().intValue() - busiOmInfo.getGenNum().intValue();
                                            stringIntegerMap.put(busiOmInfo.getMaterialCode(), num);
                                            //如果计划数减去生成数大于零则需从立库移库补货，生成移库补货单（DBCKYK）
                                            if (num > 0) {
                                                BusiOmInfo info = new BusiOmInfo();
                                                info.setMaterialCode(busiOmInfo.getMaterialCode());
                                                info.setMaterialName(busiOmInfo.getMaterialName());
                                                info.setSupplierCode(busiOmInfo.getSupplierCode());
                                                info.setSupplierName(busiOmInfo.getSupplierName());

                                                //TODO 自动匹配托数
                                                info.setPlanNum(new BigDecimal(num));

                                                goodsOmList.add(info);
                                            }
                                        }
                                        if (CollectionUtil.isNotEmpty(goodsOmList)) {
                                            BusiOm busiOm = new BusiOm();
                                            //单号
                                            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, TASK_OM_DBCK2B);
                                            busiOm.setOmNo(code);
                                            busiOm.setOmType(TASK_OM_DBCK2B);
                                            busiOm.setOutmType("调拨出库立库移库补货");
                                            busiOm.setWarehouseCode(TASK_warehouse_code);
                                            //关联调拨出库单
                                            busiOm.setLinkNo(omNo);
                                            busiOm.setEndTime(new Date());
                                            busiOm.setPlanTime(new Date());
                                            busiOm.setPriority(TASK_TY_0);
                                            busiOm.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                                            //从立库下来的目标地址
                                            busiOm.setAttr1(TASK_BIN_L);
                                            //该订单标记为PH2,需实时生成发料任务
                                            busiOm.setContAct("PH2");

                                            busiOmService.saveMain(busiOm, goodsOmList);
                                            //立库有库存就生成发料任务
                                            boolean generateFaliaobyOm = wmsGenerateTaskUtil.generateFaliaobyOm(busiOm.getOmNo());
                                            log.info("调拨出库单移库发料结果：" + generateFaliaobyOm);
                                        }
                                    }
                                } else if (TASK_OM_FJCK.equals(omType)) {
                                    for (BusiOmInfo busiOmInfo : infoList) {
                                        //下架
                                        LambdaQueryWrapper<BusiTaskIm> taskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkNo, omNo);
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, "faliao");
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
                                        taskImLambdaQueryWrapper.isNotNull(BusiTaskIm::getTaskNo);
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode, busiOmInfo.getMaterialCode());
                                        taskImLambdaQueryWrapper.eq(BusiTaskIm::getLinkLineItemNo, busiOmInfo.getLineItemNo());
                                        List<BusiTaskIm> busiImList = busiTaskImService.list(taskImLambdaQueryWrapper);
                                        if (CollectionUtil.isNotEmpty(busiImList)) {
                                            for (BusiTaskIm busiTaskIm : busiImList) {
                                                //执行下架
                                                com.base.modules.lwwms.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
                                                apiEntity1.setQuery01(busiTaskIm.getLinkNo());
                                                apiEntity1.setQuery02(busiTaskIm.getSupplierCode());
                                                apiEntity1.setQuery03(busiTaskIm.getSupplierName());
                                                apiEntity1.setQuery04(busiTaskIm.getMaterialCode());
                                                apiEntity1.setQuery05(busiTaskIm.getMaterialName());
                                                apiEntity1.setQuery06(busiTaskIm.getSourceStorage());
                                                apiEntity1.setQuery07(String.valueOf(busiTaskIm.getTaskNum()));
                                                apiEntity1.setQuery08(busiTaskIm.getTaskUnit());
                                                apiEntity1.setQuery10(busiTaskIm.getImBatchNo());
                                                apiEntity1.setQuery30("确认");
                                                apiEntity1.setListType(TASK_TYPE_XIAJIA);
                                                apiEntity1.setQuery11(busiTaskIm.getStackNo());
                                                Result<?> xiajiaResult = entityConverterUtil.xiajia2(apiEntity1);
                                                log.info(omNo + ":" + busiOmInfo.getMaterialCode() + ":" + busiOmInfo.getLineItemNo() + "：下架结果：" + JSON.toJSONString(xiajiaResult));
                                            }
                                        }
                                    }
                                    List<BusiOmInfo> omInfos = busiOmInfoService.lambdaQuery().eq(BusiOmInfo::getOmNo, omNo).list();
                                    //库存差数
                                    for (BusiOmInfo info : omInfos) {
                                        int num = info.getPlanNum().intValue() - info.getGenNum().intValue();
                                        stringIntegerMap.put(info.getMaterialCode(), num);
                                    }
                                    //判断该订单是否已生成移库补货单
                                    List<BusiOm> list = busiOmService.lambdaQuery().eq(BusiOm::getLinkNo, omNo).list();
                                    if (CollectionUtil.isEmpty(list)) {
                                        //判断是否要生成调拨单并
                                        if (!stringIntegerMap.isEmpty()) {
                                            log.info(omNo + "：小品规出库生成移库单中：" + JSON.toJSONString(stringIntegerMap));
                                            //需要移库补货的物料
                                            List<BusiOmInfo> omInfoList = new ArrayList<>();
                                            for (BusiOmInfo omInfo : omInfos) {
                                                Integer planNum = stringIntegerMap.get(omInfo.getMaterialCode());
                                                if (planNum > 0) {
                                                    BusiOmInfo info = new BusiOmInfo();
                                                    info.setMaterialCode(omInfo.getMaterialCode());
                                                    info.setMaterialName(omInfo.getMaterialName());
                                                    info.setSupplierCode(omInfo.getSupplierCode());
                                                    info.setSupplierName(omInfo.getSupplierName());
                                                    info.setPlanNum(new BigDecimal(planNum));

                                                    omInfoList.add(info);
                                                }
                                            }
                                            if (CollectionUtil.isNotEmpty(omInfoList)) {
                                                BusiOm omb = new BusiOm();
                                                //单号
                                                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, TASK_OM_DBCK2B);
                                                omb.setOmNo(code);
                                                omb.setOmType(TASK_OM_DBCK2B);
                                                omb.setOutmType("分拣出库立库移库补货");
                                                omb.setWarehouseCode(TASK_warehouse_code);
                                                //关联调拨出库单
                                                omb.setLinkNo(omNo);
                                                omb.setEndTime(new Date());
                                                omb.setPlanTime(new Date());
                                                omb.setPriority(TASK_TY_0);
                                                omb.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                                                //从立库下来的目标地址
                                                omb.setAttr1(TASK_BIN_L);
                                                //该订单标记为PH2,需实时生成发料任务
                                                omb.setContAct("PH2");

                                                busiOmService.saveMain(omb, omInfoList);
                                                //立库有库存就生成发料任务
                                                boolean generateFaliaobyOmBol = wmsGenerateTaskUtil.generateFaliaobyOm(omb.getOmNo());
                                                log.info(omb.getOmNo() + "：分拣出库单移库发料结果：" + generateFaliaobyOmBol);
                                            }
                                        } else {
                                            log.info(omNo + "：小品规库存足够不需要生成移库补货任务");
                                        }
                                    }
                                }
//                                else if (TASK_OM_DBCKYK.equals(omType)){
//                                    String status = "zxz,wwc,dzx";
//                                    String[] split = status.split(",");
//                                    //从小品规移到立库一次只能移一个品种，分配一个储位
//                                    LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
//                                    queryWrapper.eq(BusiTaskIm::getLinkNo,omNo);
//                                    queryWrapper.eq(BusiTaskIm::getAttr7,TASK_BIN_L);
//                                    queryWrapper.eq(BusiTaskIm::getAttr8,TASK_BIN_H);
//                                    queryWrapper.eq(BusiTaskIm::getTaskType,TASK_TYPE_FALIAO);
//                                    queryWrapper.gt(BusiTaskIm::getTaskNum,"0");
//                                    queryWrapper.in(BusiTaskIm::getTaskStatus,split);
//                                    queryWrapper.isNotNull(BusiTaskIm::getTarStorage);
//                                    queryWrapper.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
//                                    queryWrapper.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YQX);
//                                    queryWrapper.orderByAsc(BusiTaskIm::getCreateTime);
//                                    List<BusiTaskIm> taskImList = busiTaskImService.list(queryWrapper);
//                                    if (CollectionUtil.isNotEmpty(taskImList)){
//                                        LambdaUpdateWrapper<BusiTaskIm> updateWrapper = new LambdaUpdateWrapper<>();
//                                        updateWrapper.eq(BusiTaskIm::getLinkNo,omNo);
//                                        updateWrapper.set(BusiTaskIm::getTarStorage,taskImList.get(0).getTarStorage());
//                                        updateWrapper.set(BusiTaskIm::getEquipmentcode,taskImList.get(0).getEquipmentcode());
//                                        busiTaskImService.update(updateWrapper);
//                                    }
//                                }
                            }
                        }
                    }
                    j++;
    //                om.setIsGenerate("1");
    //                busiOmService.updateById(om);
                }
                if (errmsgs.length() > 0) {
                    errmsgs.append("请联系管理员");
                }
                String msg = "成功生成:" + j + ";失败:" + i + ";\n" + errmsgs;
//                Result<Object> ok = Result.OK();
//                ok.setMessage(msg);
//                return ok;
                return Result.OK("C144(02):成功生成:%s;失败:%s;\n%s",null, String.valueOf(j),String.valueOf(i),errmsgs.toString());
            }

            // 返修退货入库
            if ("2".equals(sourceType) || "4".equals(sourceType) || "blpthck".equals(sourceType) || "9".equals(sourceType)) { // 返修出库生成入库预约
                HashMap<String, Map<String, String>> hashMap = new HashMap<>();
                for (ApiEntity apiEntity : list01) {
                    String omInfoid = apiEntity.getId();//采购订单行项目号
                    String query01 = apiEntity.getQuery01();//采购订单行项目号
                    BusiOmInfo omInfo = busiOmInfoService.getById(omInfoid);
                    String omNo = omInfo.getOmNo();
                    LambdaQueryWrapper<BusiOm> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(BusiOm::getOmNo, omNo);
                    BusiOm one = busiOmService.getOne(queryWrapper, false);
                    Map<String, String> map = new HashMap<>();
                    map.put("supplierName", omInfo.getSupplierName());
                    map.put("supplierCode", omInfo.getSupplierCode());
                    map.put("warehouseCode", one.getWarehouseCode());
                    map.put("omType", one.getOmType());
                    hashMap.put(omInfo.getSupplierCode(), map);
                }
                for (Map.Entry<String, Map<String, String>> stringStringEntry : hashMap.entrySet()) {
                    String supplyNo = stringStringEntry.getKey();
                    Map<String, String> map = stringStringEntry.getValue();
                    String warehouseCode = map.get("warehouseCode");
                    String supplierName = map.get("supplierName");
                    String omType = map.get("omType");
                    BusiImPage busiImPage = new BusiImPage();
                    List<BusiImInfo> busiImInfoList = new ArrayList<>();
                    String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM, omType);
                    busiImPage.setImNo(code);
                    String text = sysDictService.queryDictTextByKey("rkyy_type", sourceType);
                    busiImPage.setAttr2(text);
                    busiImPage.setOrderType(sourceType);
                    busiImPage.setShPlace("供应商");
                    busiImPage.setSupplierCode(supplyNo);
                    busiImPage.setSupplierName(supplierName);
                    busiImPage.setCusNo("");
                    busiImPage.setPlatformCode("");
                    busiImPage.setIsYuyue(0);
                    busiImPage.setExpectTime(new Date());
                    busiImPage.setActTime(null);
                    busiImPage.setDriver("");
                    busiImPage.setDriverTel("");
                    busiImPage.setCarNo("");
                    busiImPage.setRemark("");
                    busiImPage.setIsEmptyContainer(0);
                    busiImPage.setPriority("0");
                    busiImPage.setNeedTime(new Date());
                    busiImPage.setStatus(CAR_SEQ_STATUS_ZT);
                    busiImPage.setLinkNo("");
                    busiImPage.setLinkType("");
                    busiImPage.setWarehouseCode(warehouseCode);
                    for (ApiEntity apiEntity : list01) {
                        String omInfoid = apiEntity.getId();//采购订单行项目号
                        String query01 = apiEntity.getQuery01();//计划数量
                        String query02 = apiEntity.getQuery01();//不良数量
                        BusiOmInfo omInfo = busiOmInfoService.getById(omInfoid);
                        String omNo = omInfo.getOmNo();
                        LambdaQueryWrapper<BusiOm> queryWrapper = new LambdaQueryWrapper<>();
                        queryWrapper.eq(BusiOm::getOmNo, omNo);
                        BusiOm one = busiOmService.getOne(queryWrapper, false);

                        if (supplyNo.equals(omInfo.getSupplierCode())) {
                            BusiImInfo busiImInfo = new BusiImInfo();
                            busiImInfo.setMaterialCode(omInfo.getMaterialCode());
                            busiImInfo.setMaterialName(omInfo.getMaterialName());
                            busiImInfo.setUnit(omInfo.getUnit());
                            busiImInfo.setPlanNum(new BigDecimal(query01));
                            busiImInfo.setActNum(new BigDecimal("0"));
                            busiImInfo.setRemark(omInfo.getRemark());
                            busiImInfo.setBatchNo(omInfo.getBatchNo());
                            busiImInfo.setLineItemNo(omInfo.getId());
                            busiImInfo.setFxFlag(one.getOmType());
                            busiImInfo.setMianjianType("mianjian");
                            busiImInfo.setIsSongjian(0);
                            busiImInfo.setSongjianNum(new BigDecimal("0"));
                            busiImInfo.setSongjianBl(new BigDecimal("0"));
                            busiImInfo.setSpecs("");
                            busiImInfo.setBoxNum(new BigDecimal("0"));
                            busiImInfo.setBoxNumUnit(new BigDecimal("0"));
                            // TODO: 2022/4/25

                            if (StringUtils.isNotBlank(omInfo.getUniqueNo())) {
                                BusiStockWv stockWv = busiStockWvService.getByUnique(omInfo.getUniqueNo()).get(0);
                                busiImInfo.setImGoodsType(stockWv.getUseType());
                            }
                            busiImInfo.setBoxNo("");
                            busiImInfo.setStatus(omInfo.getStatus());
                            if (omInfo.getIsReverse() == 1) {
                                busiImInfo.setIsReturn(omInfo.getIsReverse());
                            }
                            busiImInfo.setSupplierCode(supplyNo);
                            busiImInfo.setSupplierName(supplierName);
                            busiImInfoList.add(busiImInfo);
                        }
                    }
                    busiImPage.setBusiImInfoList(busiImInfoList);
                    BusiIm busiIm = new BusiIm();
                    BeanUtils.copyProperties(busiImPage, busiIm);
                    busiIm.setAttr1("gen");
                    busiImService.saveMain(busiIm, busiImPage.getBusiImInfoList());
                }
            }
        } catch (Exception e) {
            throw new JeecgBootException(e);
        } finally {
            redisUtil.del(key);
        }
        return Result.OK("提交成功");
        // TODO: 2022/4/25 入库信息生成任务  ，加工生成入库，采购订单生成
    }

    @AutoLog(value = "整托移库")
    @ApiOperation(value = "整托移库", notes = "整托移库")
    @GetMapping(value = "/addZTyiku")
    public Result<?> addZTyiku(@RequestParam(name="stackNo",required=true) String stackNo,
                          @RequestParam(name="binNo",required=true) String binNo,
                          @RequestParam(name="type",required=true) String type,
                                      @RequestParam(name="useType",required=true) String useType,
                                      @RequestParam(name="warehouseCode",required=true) String warehouseCode,
                                HttpServletRequest req) throws Exception {
        busiTaskYikuService.addZTyiku3(stackNo, binNo, type, useType,warehouseCode);
        return Result.OK("提交成功");
    }

    @AutoLog(value = "部分转移库存")
    @ApiOperation(value = "整托移库", notes = "整托移库")
    @PostMapping(value = "/addBFyiku")
    public Result<?> addBFyiku(@RequestBody BusiStock busiStock,
                               HttpServletRequest req) throws Exception {
        BusiTaskYikuHis busiTaskYikuHis = new BusiTaskYikuHis();
        busiTaskYikuHis.setSourceStorage(busiStock.getStorageCode());
        busiTaskYikuHis.setTarStorage(busiStock.getStorageCode());
        busiTaskYikuHis.setMaterialCode(busiStock.getMaterialCode());
        busiTaskYikuHis.setMaterialName(busiStock.getMaterialName());
        busiTaskYikuHis.setStackNo(busiStock.getStackNo());
        busiTaskYikuHis.setSupplierName(busiStock.getSupplierName()); //转入库位
        busiTaskYikuHis.setUseType(busiStock.getUseType()); //转出库位
        busiTaskYikuHis.setTaskNum(busiStock.getStockNum());
        busiTaskYikuHis.setCompleteNum(busiStock.getStockNum());
        busiTaskYikuHis.setImBatchNo(busiStock.getImBatchNo());
        busiTaskYikuHis.setProduceBatchNo(busiStock.getProduceBatchNo());
        busiTaskYikuHis.setTaskStatus("已完成");
        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU, "yiku");
        busiTaskYikuHis.setTaskNo(no);
        busiTaskYikuHis.setTaskType("ztyiku");
        busiTaskYikuHis.setAttr1(busiStock.getWarehouseCode());
        busiTaskYikuHis.setWarehouseCode(busiStock.getWarehouseCode());
        iBusiTaskYikuHisService.save(busiTaskYikuHis);
        return Result.OK("提交成功");
    }

    @AutoLog(value = "盘点提交记录")
    @ApiOperation(value = "盘点提交记录", notes = "盘点提交记录")
    @PostMapping(value = "/postpddata")
    public Result<?> postpddata(@RequestBody ApiPDPostPage apiPDPostPage,
                                HttpServletRequest req) throws Exception {
        System.out.println("********" + apiPDPostPage.getQuery01());
        //生成盘点任务
        List<BusiStock> list01 = apiPDPostPage.getList01();
        String materialCode = apiPDPostPage.getQuery01();
        String supplierCode = apiPDPostPage.getQuery03();
        String imNo = apiPDPostPage.getQuery02();
        String warehouseCode = apiPDPostPage.getQuery04();
        String storageCode = apiPDPostPage.getQuery05();
        String storTypeNo = apiPDPostPage.getQuery06();
        if (CollectionUtils.isEmpty(list01)) {
            BusiStock busiStock = new BusiStock();
            busiStock.setMaterialCode(materialCode);
            busiStock.setImNo(imNo);
            busiStock.setSupplierCode(supplierCode);
            busiStock.setWarehouseCode(warehouseCode);
            busiStock.setStorageCode(storageCode);
            busiStock.setStorTypeNo(storTypeNo);
            Page<BusiStock> page = new Page<BusiStock>(1, 999999);
            IPage<BusiStock> pageList = stockService.getStockKwkc(page, busiStock);
            list01 = pageList.getRecords();
        }


        String pdType = apiPDPostPage.getPdType();
        String pandianType = "";


        if (pdType.contains(CommonConstant.TASK_TYPE_ANPAN)) {
            pandianType = CommonConstant.TASK_TYPE_ANPAN;
        }else if (pdType.contains(CommonConstant.TASK_TYPE_XULIEHAOPAN))  {
            pandianType = CommonConstant.TASK_TYPE_XULIEHAOPAN;
        } else {
            pandianType = CommonConstant.TASK_TYPE_MINGPAN;
        }
        if (!wmsCheckUtil.getProdLw()) {
            for (BusiStock stock : list01) {
                String stackNo = stock.getStackNo();
                LambdaQueryWrapper<BusiTaskPandian> qwTaskPandian = new LambdaQueryWrapper<>();
                qwTaskPandian.eq(BusiTaskPandian::getStackNo,stackNo);
                qwTaskPandian.eq(BusiTaskPandian::getTaskStatus,TASK_STATUS_WWC);
                int count1 = taskPandianService.count(qwTaskPandian);
                if (count1 > 0) {
                    return Result.error("C144(03):此托盘:%s有未完成的盘点任务！请前往盘点任务页面完成！",stackNo);
                }
                LambdaQueryWrapper<BusiPandianCmpre> qwPandianCmpre = new LambdaQueryWrapper<>();
                qwPandianCmpre.eq(BusiPandianCmpre::getStackno,stackNo);
                qwPandianCmpre.eq(BusiPandianCmpre::getStatus,TASK_DAYPLAN_STATUS_WWC);
                int count = pandianCmpreService.count(qwPandianCmpre);
                if (count > 0) {
                    return Result.error("C144(04):此托盘:%s有未审批任务，请等待审批完成！",stackNo);
                }
            }
        }else {
            String isfupan = sysDictService.getTextByCode("busipandianconf", "ischeckpandian");
            if("A".equals(isfupan)){
                for (BusiStock stock : list01) {
                    String stackNo = stock.getStackNo();
                    LambdaQueryWrapper<BusiTaskPandian> qwTaskPandian = new LambdaQueryWrapper<>();
                    qwTaskPandian.eq(BusiTaskPandian::getStackNo,stackNo);
                    qwTaskPandian.eq(BusiTaskPandian::getTaskStatus,TASK_STATUS_WWC);
                    int count1 = taskPandianService.count(qwTaskPandian);
                    if (count1 > 0) {
                        return Result.error("C144(05):此托盘:%s 有未完成的盘点任务！请前往盘点任务页面完成！",stackNo);
                    }
                    LambdaQueryWrapper<BusiPandianCmpre> qwPandianCmpre = new LambdaQueryWrapper<>();
                    qwPandianCmpre.eq(BusiPandianCmpre::getStackno,stackNo);
                    qwPandianCmpre.eq(BusiPandianCmpre::getStatus,TASK_DAYPLAN_STATUS_WWC);
                    int count = pandianCmpreService.count(qwPandianCmpre);
                    if (count > 0) {
                        return Result.error("C144(06):此托盘:%s 有未审批任务，请等待审批完成！",stackNo);
                    }
                }
            }
        }

        String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, pandianType);

        Map<String, List<BusiStock>> listMap = list01.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode() + item.getSupplierCode() + item.getStorageCode() + item.getStackNo(), Collectors.toList()));
        for (Map.Entry<String, List<BusiStock>> entry : listMap.entrySet()) {
            List<BusiStock> list = entry.getValue();
            BigDecimal sum = list.stream().map(BusiStock::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            BusiStock stockWv = list.get(0);
            stockWv.setStockNum(sum);
            stockWv.setStorageType(CommonConstant.STOCK_STATUS_LP);
            BusiPandianCmpre pandian = new BusiPandianCmpre();
            pandian.setStortypeno(stockWv.getStorTypeNo());
//                pandian.setStortypename(stockWv.getStorTypeNo());
            pandian.setGoodsno(stockWv.getMaterialCode());
            pandian.setGoodsname(stockWv.getMaterialName());
            pandian.setGoodsbinno(stockWv.getStorageCode());
            pandian.setBatch(stockWv.getImBatchNo());
            pandian.setStocknum(stockWv.getStockNum().setScale(3, RoundingMode.HALF_EVEN).toString());
            pandian.setUnit(stockWv.getUnit());
            pandian.setStoragecode(stockWv.getStorageCode());
            pandian.setStackno(stockWv.getStackNo());
            pandian.setStatus(TASK_DAYPLAN_STATUS_WWC);
            pandian.setPandianType(pdType);
            pandian.setChkUser(apiPDPostPage.getPdUser());
            pandian.setBatchYc(stockWv.getProduceBatchNo());
            pandian.setSupplierCode(stockWv.getSupplierCode());
            pandian.setSupplierName(stockWv.getSupplierName());
//            pandian.setRemark(stockWv.getr());
            pandian.setTaskNo(taskNo);
            pandian.setWarehouseCode(stockWv.getWarehouseCode());
            pandian.setUseType(stockWv.getUseType());

            // 生成盘点任务
            pandianCmpreService.save(pandian);
            pandian.setRemark(stockWv.getOmsOrderid());
            taskPandianService.generatePandian(pandian, pandianType, taskNo);
        }


        return Result.OK("提交成功");
        // TODO: 2022/4/25 盘点单
    }


    @AutoLog(value = "盘点任务-完成")
    @ApiOperation(value = "盘点任务-完成", notes = "盘点任务-完成")
    @PostMapping(value = "/pdFinish")
    public Result<?> pdFinish(@RequestBody BusiTaskPandian busiTaskPandian,
                              HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        busiTaskPandian.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
        busiTaskPandian.setOperUser(loginUser.getWorkNo());
        busiTaskPandian.setOperTime(new Date());
        BigDecimal everyBoxNum = new BigDecimal(busiTaskPandian.getEveryBoxNum() != null ? busiTaskPandian.getEveryBoxNum() : "0");
        BigDecimal chkBoxNum = new BigDecimal(busiTaskPandian.getChkBoxNum() != null ? busiTaskPandian.getChkBoxNum() : "0");
        BigDecimal zeroBoxNum = new BigDecimal(busiTaskPandian.getZeroBoxNum() != null ? busiTaskPandian.getZeroBoxNum() : "0");

        busiTaskPandian.setCompleteNum(everyBoxNum.multiply(chkBoxNum).add(zeroBoxNum));
        QueryWrapper<BusiStockWv> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(busiTaskPandian.getStackNo())) {//托盘码
            qw.eq("stack_no", busiTaskPandian.getStackNo());
        }
        if (StringUtils.isNotBlank(busiTaskPandian.getTarStorage())) {//仓位编码
            qw.eq("storage_code", busiTaskPandian.getTarStorage());
        }
        if (StringUtils.isNotBlank(busiTaskPandian.getMaterialCode())) {
            qw.eq("material_code", busiTaskPandian.getMaterialCode());
        }
        if (StringUtils.isNotBlank(busiTaskPandian.getProduceBatchNo())) {
            qw.eq("produce_batch_no", busiTaskPandian.getProduceBatchNo());
        }
        if (StringUtils.isNotBlank(busiTaskPandian.getImBatchNo())) {
            qw.eq("im_batch_no", busiTaskPandian.getImBatchNo());
        }
//        qw.gt("stock_num",0);
        List<BusiStockWv> list = busiStockWvService.list(qw);
//        BusiStock busiStock = list.get(0);
//        busiStock.setStockNum(busiTaskPandian.getCompleteNum());
//        busiStock.setUseableNum(busiTaskPandian.getCompleteNum());
//        busiStockService.updateById(busiStock);
        if (busiTaskPandian.getTaskNum().compareTo(busiTaskPandian.getCompleteNum()) != 0) {
            String isfupan = sysDictService.getTextByCode("busipandianconf", "isfupan");
            if("Y".equals(isfupan)){
                BusiStockWv stockWv = list.stream().filter(stock ->
                        stock.getStorageType().equals(CommonConstant.STOCK_STATUS_LP)
                                && stock.getStockNum().compareTo(new BigDecimal(0)) > 0)
                        .findFirst().get();
                BusiStock stock = new BusiStock();
                BeanUtils.copyProperties(stockWv,stock);
                String reTaskNo = doCreatereCheckTask(stock,busiTaskPandian);
            }
        }

        String s = sysDictService.queryDictTextByKey(CommonConstant.DICT_PANDIAN_ZMS, CommonConstant.DICT_PANDIAN_ZMS_UPDATE);
        if (CollectionUtils.isEmpty(list)) {
            busiTaskPandian.setTaskNum(BigDecimal.ZERO);
            busiTaskPandian.setCompleteNum(BigDecimal.ZERO);

            busiTaskPandian.setRemark("未找到对应库存");
            //更新盘点任务单信息
            taskPandianService.updateById(busiTaskPandian);
            BusiTaskPandianHis pandianHis = new BusiTaskPandianHis();
            BeanUtils.copyProperties(busiTaskPandian, pandianHis);
            if (StringUtils.isNotBlank(s)){
                pandianHis.setTaskNum(BigDecimal.ZERO);
            }
            taskPandianHisService.save(pandianHis);
        } else {
            //更新盘点任务单信息
            taskPandianService.updateById(busiTaskPandian);
            BusiTaskPandianHis pandianHis = new BusiTaskPandianHis();
            BeanUtils.copyProperties(busiTaskPandian, pandianHis);
            if (StringUtils.isNotBlank(s)){
                BigDecimal sum = list.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                pandianHis.setTaskNum(sum);
            }
            taskPandianHisService.save(pandianHis);
            // 盘点任务完成时调用工作流方法启动审批
            if (busiTaskPandian.getTaskNum().compareTo(busiTaskPandian.getCompleteNum()) != 0) {
                if (!wmsCheckUtil.getProdLw()) {
                    actBusinessService.startAct(CommonConstant.ACT_LC_KEY_ZHPD, CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, busiTaskPandian.getId(), 0, null);
                }else{
                    pandianCmpreService.changeStatus(busiTaskPandian.getLinkNo(), TASK_DAYPLAN_STATUS_YWC);
                }
            } else {
                BusiPandianCmpre busiPandianCmpre = pandianCmpreService.getById(busiTaskPandian.getLinkNo());
                busiPandianCmpre.setStatus(TASK_DAYPLAN_STATUS_YWC);
                pandianCmpreService.updateById(busiPandianCmpre);
            }
        }
        if (StringUtils.isNotEmpty(busiTaskPandian.getRemark())){
            try {
                Result<?> result = lwPushItemService.postDataTosxSap(busiTaskPandian.getImBatchNo(), "PD",null, null,null);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        return Result.OK("提交成功");
    }

    @AutoLog(value = "自主盘点-完成")
    @ApiOperation(value = "自主盘点-完成", notes = "自主盘点-完成")
    @PostMapping(value = "/ZzPdFinish")
    public Result<?> ZzPdFinish(@RequestBody ApiZZPDPostPage apiPDPostPage,
                                HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //生成盘点任务单，对应的任务状态为‘已完成’
        List<BusiStockWv> list01 = apiPDPostPage.getList01();
        String pdType = apiPDPostPage.getPdType();
        String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, pdType);
        for (BusiStockWv stockWv : list01) {
            String stackNo = stockWv.getStackNo();
            LambdaQueryWrapper<BusiTaskPandian> qwTaskPandian = new LambdaQueryWrapper<>();
            qwTaskPandian.eq(BusiTaskPandian::getStackNo,stackNo);
            qwTaskPandian.eq(BusiTaskPandian::getTaskStatus,TASK_STATUS_WWC);
            int count1 = taskPandianService.count(qwTaskPandian);
            if (count1 > 0) {
                return Result.error("C144(07):此托盘有未完成的盘点任务！请前往盘点任务页面完成！");
            }
            LambdaQueryWrapper<BusiPandianCmpre> qwPandianCmpre = new LambdaQueryWrapper<>();
            qwPandianCmpre.eq(BusiPandianCmpre::getStackno,stackNo);
            qwPandianCmpre.eq(BusiPandianCmpre::getStatus,TASK_DAYPLAN_STATUS_WWC);
            int count = pandianCmpreService.count(qwPandianCmpre);
            if (count > 0) {
                return Result.error("C144(08):此托盘有未审批任务，请等待审批完成！");
            }
        }
        for (BusiStockWv stockWv : list01) {
            String everyBoxNum = stockWv.getEveryBoxNum();
            String chkBoxNum = stockWv.getChkBoxNum();
            String zeroBoxNum = stockWv.getZeroBoxNum();
            BusiPandianCmpre pandian = new BusiPandianCmpre();
            pandian.setStortypeno(stockWv.getStorTypeNo());
            pandian.setGoodsno(stockWv.getMaterialCode());
            pandian.setSupplierCode(stockWv.getSupplierCode());
            pandian.setSupplierName(stockWv.getSupplierName());
            pandian.setGoodsname(stockWv.getMaterialName());
            pandian.setGoodsbinno(stockWv.getStorageCode());
            pandian.setBatch(stockWv.getImBatchNo());
            pandian.setBatchYc(stockWv.getProduceBatchNo());
            pandian.setStocknum(stockWv.getStockNum().toString());
            pandian.setUnit(stockWv.getUnit());
            pandian.setStoragecode(stockWv.getStorageCode());
            pandian.setStackno(stockWv.getStackNo());
            pandian.setStatus(TASK_DAYPLAN_STATUS_WWC);
            pandian.setPandianType(pdType);
            pandian.setChkUser(loginUser.getWorkNo());
            pandian.setEveryBoxNum(everyBoxNum);
            pandian.setChkBoxNum(chkBoxNum);
            pandian.setZeroBoxNum(zeroBoxNum);
            pandian.setTaskNo(taskNo);
            pandian.setWarehouseCode(stockWv.getWarehouseCode());
            pandian.setUseType(stockWv.getUseType());
            pandianCmpreService.save(pandian);
            // 生成盘点任务
            taskPandianService.generatePandian(pandian, pdType, taskNo);
        }

        //更新实时库存
        QueryWrapper<BusiTaskPandian> qwtask = new QueryWrapper<BusiTaskPandian>();
        qwtask.eq("task_no", taskNo);
        List<BusiTaskPandian> busiTaskPandians = taskPandianService.list(qwtask);
        for (BusiTaskPandian busiTaskPandian : busiTaskPandians) {

            QueryWrapper<BusiStockWv> qw = new QueryWrapper<BusiStockWv>();
            if (StringUtils.isNotBlank(busiTaskPandian.getStackNo())) {//托盘码
                qw.eq("stack_no", busiTaskPandian.getStackNo());
            }
            if (StringUtils.isNotBlank(busiTaskPandian.getTarStorage())) {//仓位编码
                qw.eq("storage_code", busiTaskPandian.getTarStorage());
            }
            if (StringUtils.isNotBlank(busiTaskPandian.getMaterialCode())) {
                qw.eq("material_code", busiTaskPandian.getMaterialCode());
            }
            if (StringUtils.isNotBlank(busiTaskPandian.getProduceBatchNo())) {
                qw.eq("produce_batch_no", busiTaskPandian.getProduceBatchNo());
            }
            if (StringUtils.isNotBlank(busiTaskPandian.getImBatchNo())) {
                qw.eq("im_batch_no", busiTaskPandian.getImBatchNo());
            }
            List<BusiStockWv> list = busiStockWvService.list(qw);
            if (CollectionUtils.isEmpty(list)) {
                return Result.error("C144(09):未查询到相应库存数据！");
            }
//        BusiStock busiStock = list.get(0);
//        busiStock.setStockNum(busiTaskPandian.getCompleteNum());
//        busiStock.setUseableNum(busiTaskPandian.getCompleteNum());
//        busiStockService.updateById(busiStock);
            //更新盘点任务单信息
            busiTaskPandian.setTaskStatus(CommonConstant.TASK_STATUS_YWC);

            busiTaskPandian.setOperUser(loginUser.getWorkNo());
            busiTaskPandian.setOperTime(new Date());

            BigDecimal everyBoxNum = new BigDecimal(busiTaskPandian.getEveryBoxNum() != null ? busiTaskPandian.getEveryBoxNum() : "0");
            BigDecimal chkBoxNum = new BigDecimal(busiTaskPandian.getChkBoxNum() != null ? busiTaskPandian.getChkBoxNum() : "0");
            BigDecimal zeroBoxNum = new BigDecimal(busiTaskPandian.getZeroBoxNum() != null ? busiTaskPandian.getZeroBoxNum() : "0");

            busiTaskPandian.setCompleteNum(everyBoxNum.multiply(chkBoxNum).add(zeroBoxNum));

            taskPandianService.updateById(busiTaskPandian);
            BusiTaskPandianHis pandianHis = new BusiTaskPandianHis();
            BeanUtils.copyProperties(busiTaskPandian, pandianHis);
            String s = sysDictService.queryDictTextByKey(CommonConstant.DICT_PANDIAN_ZMS, CommonConstant.DICT_PANDIAN_ZMS_UPDATE);
            if (StringUtils.isNotBlank(s)){
                BigDecimal sum = list.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                pandianHis.setTaskNum(sum);
            }
            taskPandianHisService.save(pandianHis);
            // 盘点任务完成时调用工作流方法启动审批
            if (busiTaskPandian.getTaskNum().compareTo(busiTaskPandian.getCompleteNum()) != 0) {
                if (!wmsCheckUtil.getProdLw()) {
                    actBusinessService.startAct(CommonConstant.ACT_LC_KEY_ZHPD, CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, busiTaskPandian.getId(), 0, null);
                }
            } else {
                BusiPandianCmpre busiPandianCmpre = pandianCmpreService.getById(busiTaskPandian.getLinkNo());
                busiPandianCmpre.setStatus(TASK_DAYPLAN_STATUS_YWC);
                pandianCmpreService.updateById(busiPandianCmpre);
            }
        }
        return Result.OK("提交成功");
    }

    //根据差异生成对应的复盘任务
    private String doCreatereCheckTask(BusiStock busiStock, BusiTaskPandian taskPandian) {

        //生成盘点任务
        String pandianType = taskPandian.getTaskType();
        String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, pandianType);
        BusiPandianCmpre pandian = new BusiPandianCmpre();
        pandian.setTaskNo(taskNo);
        pandian.setStortypeno(busiStock.getStorTypeNo());
        pandian.setGoodsno(busiStock.getMaterialCode());
        pandian.setGoodsname(busiStock.getMaterialName());
        pandian.setGoodsbinno(busiStock.getStorageCode());
        pandian.setBatch(busiStock.getImBatchNo());
        pandian.setStocknum(busiStock.getStockNum().toString());
        pandian.setUnit(busiStock.getUnit());
        pandian.setStoragecode(busiStock.getStorageCode());
        pandian.setStackno(busiStock.getStackNo());
        pandian.setStatus(TASK_DAYPLAN_STATUS_WWC);
        pandian.setPandianType(pandianType);
        pandian.setChkUser(taskPandian.getOperUser());
        pandian.setWarehouseCode(taskPandian.getWarehouseCode());
        pandian.setRemark(taskPandian.getRemark());
        pandianCmpreService.save(pandian);
        // 生成盘点任务
        taskPandianService.generatePandian(pandian, pandianType, taskNo);

        return taskNo;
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
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                List<Pandiandaoru> list2 = ExcelImportUtil.importExcel(file.getInputStream(), Pandiandaoru.class, params);
                String pdType = "";
                for (Pandiandaoru page2 : list2) {
                    if (StringUtils.isEmpty(page2.getWarehouseCode())) {
                        return Result.error("C144(10):仓库不允许为空!");
                    }
                    if (StringUtils.isEmpty(page2.getPdType())) {
                        return Result.error("C144(11):盘点类型不允许为空!");
                    }
                    pdType = page2.getPdType();
                }
                Map<String, List<Pandiandaoru>> daoruMap = list2.stream().collect(Collectors.groupingBy(item -> {
                    String materialCode = item.getMaterialCode();
                    String warehouseCode = item.getWarehouseCode();
                    String imbatchNo = item.getImBatchNo();
                    String storageCode = item.getStorageCode();
                    String key = warehouseCode;
                    if (!StringUtil.isEmpty(materialCode)) {
                        key = key + materialCode;
                    }
                    if (!StringUtil.isEmpty(imbatchNo)) {
                        key = key + imbatchNo;
                    }
                    if (!StringUtil.isEmpty(storageCode)) {
                        key = key + storageCode;
                    }
                    return key;
                }));
                long start = System.currentTimeMillis();
                List<BusiStock> busiStockList = stockService.getStockKwkceq(new BusiStock());
                long end = System.currentTimeMillis();
                log.info("盘点导入查询所有库存耗时:"+(end-start));
                Map<String, List<BusiStock>> stockMap = busiStockList.stream().collect(Collectors.groupingBy(item -> {
                    String materialCode = item.getMaterialCode();
                    String warehouseCode = item.getWarehouseCode();
                    String imbatchNo = item.getImBatchNo();
                    String storageCode = item.getStorageCode();
                    String key = warehouseCode;
                    if (!StringUtil.isEmpty(materialCode)) {
                        key = key + materialCode;
                    }
                    if (!StringUtil.isEmpty(imbatchNo)) {
                        key = key + imbatchNo;
                    }
                    if (!StringUtil.isEmpty(storageCode)) {
                        key = key + storageCode;
                    }
                    return key;
                }));

                ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
                List<BusiStock> list01 = new ArrayList<>();
                for (Map.Entry<String, List<Pandiandaoru>> entry : daoruMap.entrySet()) {
                    String key = entry.getKey();
                    List<BusiStock> list = stockMap.get(key);
                    if (list != null && !list.isEmpty()){
                        list01.addAll(list);
                    }
                }
                if (list01.isEmpty()) {
                    return Result.error("C144(12):根据导入数据产生盘点任务条数为0!");
                }
                apiPDPostPage.setPdType(pdType);
                apiPDPostPage.setList01(list01);

                return postpddataLw(apiPDPostPage);

            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C144(13):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C144(14):文件导入失败！");
    }


    public Result<?> postpddataLw(ApiPDPostPage apiPDPostPage) {
        System.out.println("LW盘点任务导入生成方法" + apiPDPostPage.getQuery01());
        //生成盘点任务
        List<BusiStock> list01 = apiPDPostPage.getList01();
        String materialCode = apiPDPostPage.getQuery01();
        String supplierCode = apiPDPostPage.getQuery03();
        String imNo = apiPDPostPage.getQuery02();
        String warehouseCode = apiPDPostPage.getQuery04();
        String storageCode = apiPDPostPage.getQuery05();
        String storTypeNo = apiPDPostPage.getQuery06();
        if (CollectionUtils.isEmpty(list01)) {
            BusiStock busiStock = new BusiStock();
            busiStock.setMaterialCode(materialCode);
            busiStock.setImNo(imNo);
            busiStock.setSupplierCode(supplierCode);
            busiStock.setWarehouseCode(warehouseCode);
            busiStock.setStorageCode(storageCode);
            busiStock.setStorTypeNo(storTypeNo);
            list01 = stockService.getStockKwkceq(busiStock);
        }
        String pdType = apiPDPostPage.getPdType();
        String pandianType = "";
        if (pdType.contains(CommonConstant.TASK_TYPE_ANPAN)) {
            pandianType = CommonConstant.TASK_TYPE_ANPAN;
        }else if (pdType.contains(CommonConstant.TASK_TYPE_XULIEHAOPAN))  {
            pandianType = CommonConstant.TASK_TYPE_XULIEHAOPAN;
        } else {
            pandianType = CommonConstant.TASK_TYPE_MINGPAN;
        }
        if (!wmsCheckUtil.getProdLw()) {
            for (BusiStock stock : list01) {
                String stackNo = stock.getStackNo();
                LambdaQueryWrapper<BusiTaskPandian> qwTaskPandian = new LambdaQueryWrapper<>();
                qwTaskPandian.eq(BusiTaskPandian::getStackNo,stackNo);
                qwTaskPandian.eq(BusiTaskPandian::getTaskStatus,TASK_STATUS_WWC);
                int count1 = taskPandianService.count(qwTaskPandian);
                if (count1 > 0) {
                    return Result.error("C144(03):此托盘:%s有未完成的盘点任务！请前往盘点任务页面完成！",stackNo);
                }
                LambdaQueryWrapper<BusiPandianCmpre> qwPandianCmpre = new LambdaQueryWrapper<>();
                qwPandianCmpre.eq(BusiPandianCmpre::getStackno,stackNo);
                qwPandianCmpre.eq(BusiPandianCmpre::getStatus,TASK_DAYPLAN_STATUS_WWC);
                int count = pandianCmpreService.count(qwPandianCmpre);
                if (count > 0) {
                    return Result.error("C144(04):此托盘:%s有未审批任务，请等待审批完成！",stackNo);
                }
            }
        }else {
            String isfupan = sysDictService.getTextByCode("busipandianconf", "ischeckpandian");
            if("A".equals(isfupan)){
                for (BusiStock stock : list01) {
                    String stackNo = stock.getStackNo();
                    LambdaQueryWrapper<BusiTaskPandian> qwTaskPandian = new LambdaQueryWrapper<>();
                    qwTaskPandian.eq(BusiTaskPandian::getStackNo,stackNo);
                    qwTaskPandian.eq(BusiTaskPandian::getTaskStatus,TASK_STATUS_WWC);
                    int count1 = taskPandianService.count(qwTaskPandian);
                    if (count1 > 0) {
                        return Result.error("C144(05):此托盘:%s 有未完成的盘点任务！请前往盘点任务页面完成！",stackNo);
                    }
                    LambdaQueryWrapper<BusiPandianCmpre> qwPandianCmpre = new LambdaQueryWrapper<>();
                    qwPandianCmpre.eq(BusiPandianCmpre::getStackno,stackNo);
                    qwPandianCmpre.eq(BusiPandianCmpre::getStatus,TASK_DAYPLAN_STATUS_WWC);
                    int count = pandianCmpreService.count(qwPandianCmpre);
                    if (count > 0) {
                        return Result.error("C144(06):此托盘:%s 有未审批任务，请等待审批完成！",stackNo);
                    }
                }
            }
        }

        List<BusiPandianCmpre> savePandian = new ArrayList<>();
        String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, pandianType);

        Map<String, List<BusiStock>> listMap = list01.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode() + item.getSupplierCode() + item.getStorageCode() + item.getStackNo(), Collectors.toList()));
        for (Map.Entry<String, List<BusiStock>> entry : listMap.entrySet()) {
            List<BusiStock> list = entry.getValue();
            BigDecimal sum = list.stream().map(BusiStock::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            BusiStock stockWv = list.get(0);
            stockWv.setStockNum(sum);
            stockWv.setStorageType(CommonConstant.STOCK_STATUS_LP);
            BusiPandianCmpre pandian = new BusiPandianCmpre();
            pandian.setStortypeno(stockWv.getStorTypeNo());
//                pandian.setStortypename(stockWv.getStorTypeNo());
            pandian.setGoodsno(stockWv.getMaterialCode());
            pandian.setGoodsname(stockWv.getMaterialName());
            pandian.setGoodsbinno(stockWv.getStorageCode());
            pandian.setBatch(stockWv.getImBatchNo());
            pandian.setStocknum(stockWv.getStockNum().setScale(3, RoundingMode.HALF_EVEN).toString());
            pandian.setUnit(stockWv.getUnit());
            pandian.setStoragecode(stockWv.getStorageCode());
            pandian.setStackno(stockWv.getStackNo());
            pandian.setStatus(TASK_DAYPLAN_STATUS_WWC);
            pandian.setPandianType(pdType);
            pandian.setChkUser(apiPDPostPage.getPdUser());
            pandian.setBatchYc(stockWv.getProduceBatchNo());
            pandian.setSupplierCode(stockWv.getSupplierCode());
            pandian.setSupplierName(stockWv.getSupplierName());
//            pandian.setRemark(stockWv.getr());
            pandian.setTaskNo(taskNo);
            pandian.setWarehouseCode(stockWv.getWarehouseCode());
            pandian.setUseType(stockWv.getUseType());

            // 生成盘点任务
            savePandian.add(pandian);
            pandian.setAttr5(stockWv.getOmsOrderid());
        }
        pandianCmpreService.saveBatch(savePandian);
        for (BusiPandianCmpre pandian : savePandian) {
            pandian.setRemark(pandian.getAttr5());
        }
        taskPandianService.generatePandian(savePandian, pandianType, taskNo,list01);
        return Result.OK("提交成功");
    }

    /**
     * 导出excel
     *
     * @param request
     */
    @GetMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<Pandiandaoru> pageList = new ArrayList<Pandiandaoru>();
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "盘点列表");
        mv.addObject(NormalExcelConstants.CLASS, Pandiandaoru.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("盘点列表", "导出人:" + sysUser.getRealname(), "盘点列表"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

}
