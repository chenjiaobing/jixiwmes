package com.base.modules.SXMD.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.document.service.ILwDocumentItemService;
import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.lwwms.pda.service.IBusiLwPda01Service;


import com.base.modules.lwwms.pdaapi.LWWmsCheckUtil;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.util.SecurityUtil;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.vo.LwBaseGoods;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.service.impl.BusiScanLogServiceImpl;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.busi.webapi.webApiPostControler;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.cont.entity.ContType;
import com.base.modules.wms.cont.service.IContTypeService;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsPrintUtil;
import com.base.modules.wms.util.WmsStockUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.DICT_SXSEQ_TYPE;
import static com.base.common.constant.CommonConstant.USER_DATA_AUTH_ADMIN;
import static java.util.stream.Collectors.groupingBy;


/**
 * @Description: busi_lw_pda01
 * @Author: base-boot
 * @Date: 2023-06-08
 * @Version: V1.0
 */
@Api(tags = "busi_lw_pda01")
@RestController
@RequestMapping("/pda/pdaPost")
@Slf4j
public class pdaPost {
    @Autowired
    private IBusiLwPda01Service busiLwPda01Service;

    @Autowired
    private webApiPostControler webapipostcontroler;

    @Autowired
    private ILwPushItemService lwPushItemService;

    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private ILwDocumentItemService lwDocumentItemService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;


    @Autowired
    private IBusiImBoxService busiImBoxService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private mesController mesControllerl;

    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;


    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private LWWmsCheckUtil wmsCheckUtil;

    @Autowired
    private IBusiScanLogService busiScanLogService;

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IConfStorTypeService confStorTypeService;

    @Autowired
    private WmsPrintUtil wmsPrintUtil;

    @Autowired
    private IBusiTaskPandianHisService taskPandianHisService;

    @Autowired
    private IBusiTaskPandianService busiTaskPandianService;

    @Autowired
    private IContTypeService contTypeService;


    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private IBusiStockFreezeService busiStockFreezeService;

    /**
     * SX通过叉板号查询MES序列号信息
     *
     * @return
     */
//    @AutoLog(value = "SX通过叉板号查询MES序列号信息")
//    @ApiOperation(value="SX通过叉板号查询MES序列号信息", notes="busi_lw_pda01-保存序列号")
//    @GetMapping(value = "/sxCyMesXuLieHao")
//    public Result<?> sxCyMesXuLieHao(@RequestParam(name="query02", required = true) String query02,
//                                     @RequestParam(name="query03", required = true) String query03) {
//        LambdaQueryWrapper<LwDocumentItem> lwDocumentItemLambdaQueryWrapper = new LambdaQueryWrapper<>();
//        lwDocumentItemLambdaQueryWrapper.eq(LwDocumentItem::getProcharg,query02);
//        lwDocumentItemLambdaQueryWrapper.isNull(LwDocumentItem::getVgbel);
//        List<LwDocumentItem> list = lwDocumentItemService.list(lwDocumentItemLambdaQueryWrapper);
//        List<BusiLwPda01> BusiLwPda01List = new ArrayList<>();
//        if(CollectionUtil.isNotEmpty(list)){
//            for (LwDocumentItem lwDocumentItem : list) {
//                BusiLwPda01 busiLwPda = new BusiLwPda01();
//                busiLwPda.setQuery02(query03); // 仓库
//                busiLwPda.setQuery30(query02); // 板号
//                busiLwPda.setQuery03(lwDocumentItem.getLifnrname()); // SKU
//                BaseGoods goods2 = wmsGoodsUtil.getGoods(lwDocumentItem.getLifnrname());
//                busiLwPda.setQuery04(goods2.getMaterialName()); // 物料名称
//                busiLwPda.setQuery05(lwDocumentItem.getLifnr()); // 序列号
//                busiLwPda.setQuery06(goods2.getBasicUnit()); // 单位
//                BusiLwPda01List.add(busiLwPda);
//            }
//        }else {
//            // todo 调用查询MES插板信息
//            try{
//                Result<?> result = mesControllerl.jzrk(query02,null);
//            }catch (Exception e){
//                System.out.println(e);
//            }
//            LambdaQueryWrapper<LwDocumentItem> lwDocumentItemLambdaQueryWrapper2 = new LambdaQueryWrapper<>();
//            lwDocumentItemLambdaQueryWrapper2.eq(LwDocumentItem::getProcharg,query02);
//            lwDocumentItemLambdaQueryWrapper2.isNull(LwDocumentItem::getVgbel);
//            List<LwDocumentItem> list2 = lwDocumentItemService.list(lwDocumentItemLambdaQueryWrapper2);
//            if(CollectionUtil.isNotEmpty(list2)){
//                for (LwDocumentItem lwDocumentItem : list2) {
//                    BusiLwPda01 busiLwPda = new BusiLwPda01();
//                    busiLwPda.setQuery02(query03); // 仓库
//                    busiLwPda.setQuery30(query02);// 板号
//                    busiLwPda.setQuery03(lwDocumentItem.getLifnrname()); // SKU
//                    BaseGoods goods2 = wmsGoodsUtil.getGoods(lwDocumentItem.getLifnrname());
//                    busiLwPda.setQuery04(goods2.getMaterialName()); // 物料名称
//                    busiLwPda.setQuery05(lwDocumentItem.getLifnr()); // 序列号
//                    busiLwPda.setQuery06(goods2.getBasicUnit()); // 单位
//                    BusiLwPda01List.add(busiLwPda);
//                }
//            }
//        }
//        return Result.OK(BusiLwPda01List);
//    }
    @AutoLog(value = "SX通过叉板号查询MES序列号信息")
    @ApiOperation(value = "SX通过叉板号查询MES序列号信息", notes = "busi_lw_pda01-保存序列号")
    @GetMapping(value = "/sxCyMesXuLieHao")
    public Result<?> sxCyMesXuLieHao(@RequestParam(name = "query02", required = true) String query02,
                                     @RequestParam(name = "query03", required = true) String query03) {
        List<BusiLwPda01> BusiLwPda01List = new ArrayList<>();
        List<BusiLwPda01> BusiLwPda01List2 = new ArrayList<>();

        // todo 调用查询MES插板信息
        try {
            String str=query02.substring(0,1);
            String seqFlag = "";
            seqFlag = sysDictService.queryDictTextByKey("MESFA", str);
            if(seqFlag == "" || seqFlag == null){
                return Result.error("C010(01):请配置数据字典");
            }
            Result<?> result = mesControllerl.jzrk(query02, seqFlag,null);
            if (result.isSuccess()) {
                String jsonData = (String) result.getResult();
                JSONArray jsonarray = JSONArray.parseArray(jsonData);
                for (Object o2 : jsonarray) {
                    JSONObject item = (JSONObject) o2;
                    BusiLwPda01 busiLwPda = new BusiLwPda01();
                    String productSno = item.getString("productSno");
                    String fCode = item.getString("fCode");
                    String lineId = item.getString("lineId");
                    String location = item.getString("location");
                    String DISPATCHNO = item.getString("DISPATCHNO");
                    busiLwPda.setQuery02(query03); // 仓库
                    busiLwPda.setQuery30(query02);// 板号
                    busiLwPda.setQuery03(fCode); // SKU
                    busiLwPda.setQuery15(location); //库位属性
                    busiLwPda.setQuery16(lineId); //产线
                    busiLwPda.setQuery10(DISPATCHNO); // SKU
                    BaseGoods goods2 = wmsGoodsUtil.getGoods(fCode);
                    if(goods2 == null){
                        return Result.error("查询不到物料"+fCode);
                    }
                    busiLwPda.setQuery04(goods2.getMaterialName()); // 物料名称
                    busiLwPda.setQuery05(productSno); // 序列号
                    busiLwPda.setQuery06(goods2.getBasicUnit()); // 单位
                    BusiLwPda01List.add(busiLwPda);
                }
            }
//            if(CollectionUtil.isEmpty(BusiLwPda01List)){
//                return Result.error("查询不到MES板信息/已收货");
//            }

//            // 那物料分组
//            Map<String, List<BusiLwPda01>> collect = BusiLwPda01List.stream().collect(groupingBy(item -> item.getQuery03()));
//            for (Map.Entry<String, List<BusiLwPda01>> mentry : collect.entrySet()) {
//                List<BusiLwPda01> value = mentry.getValue();
//                // 获取当前循环物料的所有序列号
//                String str1 = "";
//                for (BusiLwPda01 busiLwPda01 : value) {
//                    if(StringUtil.isEmpty(str1)){
//                        str1 = busiLwPda01.getQuery05();
//                    }else {
//                        str1 =str1 + "," +  busiLwPda01.getQuery05();
//                    }
//                }
//                LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
//                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query03); // 仓库
//                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, mentry.getKey()); // 物料
//                BusiScanquerywrapper.in(BusiScanLogWv::getMarkNo, Arrays.asList(str1.split(","))); // 序列号
//                List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
//                String str2 = "";
//                for (BusiScanLogWv busiScanLogWv : BusiScanList) {
//                    if(StringUtil.isEmpty(str1)){
//                        str1 = busiScanLogWv.getMarkNo();
//                    }else {
//                        str1 =str1 + "," +  busiScanLogWv.getMarkNo();
//                    }
//                    List<BusiLwPda01> collect1 = value.stream().filter(item -> item.getQuery05().equals(busiScanLogWv.getMarkNo())).collect(Collectors.toList());
//                    if (CollectionUtil.isEmpty(collect1)) {
//                        BusiLwPda01List2.addAll(collect1);
//                    }
//                }
//            }

        } catch (Exception e) {
            System.out.println(e);
        }
        return Result.OK(BusiLwPda01List);
    }

    /**
     * 生成发料
     *
     * @return ApiPostPage
     */
    @AutoLog(value = "生成发料")
    @ApiOperation(value = "生成发料", notes = "生成发料")
    @PostMapping(value = "/SXshengchengfalioa")
    public Result<?> SXshengchengfalioa(@RequestBody ApiPostPage apiPostPage,
                                        HttpServletRequest req) throws Exception {
        String query02 = apiPostPage.getQuery02(); // 仓库
        String query03 = apiPostPage.getQuery03(); // 柜号

        LambdaQueryWrapper<BusiOm> busiOmWrapper = new LambdaQueryWrapper<>();
        busiOmWrapper.eq(BusiOm::getPlanNo, query03);
        busiOmWrapper.eq(BusiOm::getWarehouseCode, query02);
        List<BusiOm> list1 = busiOmService.list(busiOmWrapper);
        List<ApiEntity> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(list1)) {
            for (BusiOm om : list1) {
                ApiEntity apiEntity = new ApiEntity();
                apiEntity.setId(om.getOmNo());
                list.add(apiEntity);

            }
            ApiPostPage apiPostPage2 = new ApiPostPage();
            apiPostPage2.setList01(list);
            apiPostPage2.setSourceType("faliao");
            Result<?> postdata = webapipostcontroler.postdata(apiPostPage2, req);
            String msg = postdata.getMessage();
            Result<Object> ok = Result.OK();
            ok.setMessage(msg);
            return ok;
        } else {
            return Result.error("C010(02):未查询到交货单信息，请确认");
        }
    }

    /**
     * 手动推送锁定
     *
     * @return ApiPostPagesuodin
     */
    @AutoLog(value = "交货单锁定")
    @ApiOperation(value = "交货单锁定", notes = "交货单锁定")
    @PostMapping(value = "/Sxsuodin")
    public Result<?> rfcsuodin(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) throws Exception {
        List<Result<?>> results = new ArrayList<>();
        if ("suodin".equals(apiPostPage.getSourceType()) || "jiesuo".equals(apiPostPage.getSourceType())) {
            for (ApiEntity apiEntity : apiPostPage.getList01()) {
                String omNo = apiEntity.getId();
                LambdaQueryWrapper<BusiOm> busiOmLambdaQueryWrapper = new LambdaQueryWrapper<>();
                busiOmLambdaQueryWrapper.eq(BusiOm::getOmNo,omNo);
                BusiOm one = busiOmService.getOne(busiOmLambdaQueryWrapper,false);
                if (one!=null){
                    try {
                        Result<?> result = lwPushItemService.postDataTosxSap(one.getPlanNo(), apiPostPage.getSourceType(), null, null, null);
                        results.add(result);
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }else {
                    return Result.error("C010(03):查询不到交货单信息");
                }

            }
        }

        return Result.ok("推送成功");
    }


    @AutoLog(value = "交货单锁定按单")
    @ApiOperation(value = "交货单锁定按单", notes = "交货单锁定交货单锁定按单")
    @PostMapping(value = "/SxsuodinOmNo")
    public Result<?> rfcsuodinOmNo(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) throws Exception {
        List<Result<?>> results = new ArrayList<>();
        if ("suodin".equals(apiPostPage.getSourceType()) || "qxrwjs".equals(apiPostPage.getSourceType())) {
            for (ApiEntity apiEntity : apiPostPage.getList01()) {
                String omNo = apiEntity.getId();
                LambdaQueryWrapper<BusiOm> busiOmLambdaQueryWrapper = new LambdaQueryWrapper<>();
                busiOmLambdaQueryWrapper.eq(BusiOm::getOmNo,omNo);
                BusiOm one = busiOmService.getOne(busiOmLambdaQueryWrapper,false);
                if (one!=null){
                    try {
                        Result<?> result = lwPushItemService.postDataTosxSap(one.getOmNo(), apiPostPage.getSourceType(), null, null, null);
                        results.add(result);
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }else {
                    return Result.error("C010(04):查询不到交货单信息");
                }

            }
        }

        return Result.ok("推送成功");
    }


    /**
     * 修改A5标签
     *
     * @param baseGoods
     * @return
     */
    @AutoLog(value = "物料资料修改A5标签")
    @ApiOperation(value = "物料资料修改A5标签", notes = "物料资料修改A5标签")
    @PostMapping(value = "/batchEditRemark")
    public Result<?> addGoods(@RequestBody BaseGoods baseGoods) {
        String id = baseGoods.getId();
        LambdaQueryWrapper<BaseGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(BaseGoods::getId, Arrays.asList(id.split(",")));
        List<BaseGoods> list = baseGoodsService.list(queryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            for (BaseGoods goods : list) {
                goods.setRemark(baseGoods.getRemark());
            }
            baseGoodsService.updateBatchById(list);
        } else {
            return Result.error("C010(05):查询不到物料");
        }
        return Result.OK("ok");
    }


    @AutoLog(value = "入库数据推送")
    @ApiOperation(value = "入库数据推送", notes = "入库数据推送")
    @PostMapping(value = "/ruku")
    public Result<?> rfcruku(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) throws Exception {
        List<Result<?>> results = new ArrayList<>();
        String stock = apiPostPage.getId();
        String attr1 = apiPostPage.getQuery01();
        String attr2 = apiPostPage.getQuery02();
        try {
            Result<?> result = lwPushItemService.postDataTosxSap(stock, attr1, attr2, null, null);
            results.add(result);
        } catch (Exception e) {
            System.out.println(e);
        }

        return Result.ok("推送成功");
    }


    @AutoLog(value = "捆包数据推送")
    @ApiOperation(value = "捆包数据推送", notes = "捆包数据推送")
    @PostMapping(value = "/kunbaoshuju")
    public Result<?> kunbaoshuju(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) throws Exception {
        List<Result<?>> results = new ArrayList<>();
        String stockNo = apiPostPage.getQuery01();
        String linkNo = apiPostPage.getQuery02();
        try {
            String[] split = stockNo.split(",");
            synchronized (this) {
                for (String s : split) {
                    Result<?> result = lwPushItemService.postDataTosxSap(s, "faliao", null, linkNo, null);
                    results.add(result);
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }

        return Result.ok("推送成功");
    }


    @AutoLog(value = "重新数据推送")
    @ApiOperation(value = "重新数据推送", notes = "重新数据推送")
    @PostMapping(value = "/chongxintuishong")
    public Result<?> chongxintuishong(@RequestBody BusiTaskLog busitasklog, HttpServletRequest req) throws Exception {
        try {
            if (StringUtils.isEmpty(busitasklog.getOperType())) {
                return Result.error("C010(06):类型为空");
            }
            if (StringUtils.isEmpty(busitasklog.getLinkNo())) {
                return Result.error("C010(07):叉板号为空");
            }
            Result<?> result = lwPushItemService.postDataTosxSap(
                    busitasklog.getLinkNo(),
                    busitasklog.getOperType(),
                    busitasklog.getAttr2(),
                    busitasklog.getOperUser(),
                    busitasklog.getMacNo());
        } catch (Exception e) {
            System.out.println(e);
        }
        return Result.ok("推送成功");
    }

    @AutoLog(value = "修改全部在线历史任务")
    @ApiOperation(value = "修改全部在线历史任务", notes = "修改全部在线历史任务")
    @PostMapping(value = "/UpdataTaskrw")
    public Result<?> UpdataTaskrw(@RequestBody ApiPostPage apiPostPage, HttpServletRequest req) throws Exception {
        log.info(" apiPostPage对象的数据= " + JSON.toJSONString(apiPostPage));




        LambdaQueryWrapper<BusiTaskIm> busitaskimQueryWrapper = new LambdaQueryWrapper<>();
        busitaskimQueryWrapper.eq(BusiTaskIm::getExpressNo, apiPostPage.getQuery02());
        busitaskimQueryWrapper.eq(BusiTaskIm::getLinkNo,apiPostPage.getQuery04());
        List<BusiTaskIm> list = busiTaskImService.list(busitaskimQueryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            for (BusiTaskIm busiTaskIm : list) {
                busiTaskIm.setExpressNo(apiPostPage.getQuery03());
            }
            log.info("查询全部在线apiPostPage = " + JSON.toJSONString(list));
            boolean b = busiTaskImService.updateBatchById(list);
            log.info("全部在线任务结果apiPostPage = " + b);
        }
        LambdaQueryWrapper<BusiTaskImHis> BusiTaskImHisQueryWrapper = new LambdaQueryWrapper<>();
        BusiTaskImHisQueryWrapper.eq(BusiTaskImHis::getExpressNo, apiPostPage.getQuery02());
        busitaskimQueryWrapper.eq(BusiTaskIm::getLinkNo,apiPostPage.getQuery04());
        List<BusiTaskImHis> list2 = busiTaskImHisService.list(BusiTaskImHisQueryWrapper);
        log.info("查询全部历史apiPostPage = " + JSON.toJSONString(list2));
        if (CollectionUtil.isNotEmpty(list2)) {
            for (BusiTaskImHis busiTaskIm : list2) {
                busiTaskIm.setExpressNo(apiPostPage.getQuery03());
            }
            boolean b = busiTaskImHisService.updateBatchById(list2);
            log.info("查询全部历史apiPostPage = " + b);
        }


        Map<String, List<BusiTaskIm>> collect = list.stream().collect(groupingBy(item -> item.getStackNo()));
        List<BusiScanLog> list12 = new ArrayList<>();
        for (Map.Entry<String, List<BusiTaskIm>> mentry : collect.entrySet()) {
            LambdaQueryWrapper<BusiScanLog> busiScanLogLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiScanLogLambdaQueryWrapper.eq(BusiScanLog::getLinkNo,mentry.getKey());
            List<BusiScanLog> list1 = busiScanLogService.list(busiScanLogLambdaQueryWrapper);
            if (CollectionUtil.isNotEmpty(list1)){
                for (BusiScanLog busiScanLog : list1) {
                    busiScanLog.setAttr1(apiPostPage.getQuery03());
                }
                list12.addAll(list1);
            }
        }
        if (CollectionUtil.isNotEmpty(list12)){
            boolean b = busiScanLogService.updateBatchById(list12);
            log.info("序列号修改结果"+b);
        }
        return Result.ok("修改成功");
    }


    @AutoLog(value = "盘点导入期初库存")
    @ApiOperation(value = "盘点导入期初库存", notes = "盘点导入期初库存")
    @PostMapping(value = "/addInitStock2")
    public Result<?> addInitStock2(@RequestBody List<BusiScanLog> busiScanLogList) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername("admin");
        }
        // 物料 ，序列号，数量，库存类型，打印机，仓库，仓位，重量，SXGaoJiaQu
        log.info("盘点导入期初库存 addInitStock = " + JSON.toJSONString(busiScanLogList));
        if (CollectionUtils.isEmpty(busiScanLogList)) {
            return Result.error("C010(08):导入期初库存数据不能为空！");
        }

        //实时库存
        List<BusiStock> stockList = new ArrayList<>();

        // 生成合板码
        com.base.modules.lwwms.pdaapi.entity.ApiEntity banhaoapiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
        banhaoapiEntity1.setQuery01(busiScanLogList.get(0).getAttr3());
        String HBQr = wmsCheckUtil.sxLihuoshengchengbanhao(banhaoapiEntity1);
        if (StringUtils.isNotBlank(HBQr)) {
            for (BusiScanLog scanLog : busiScanLogList) {
                scanLog.setMarkType("SXGaoJiaQu");
                scanLog.setLinkNo(HBQr);
                scanLog.setCreateBy(login.getUsername());
            }
            boolean b = busiScanLogService.saveBatch(busiScanLogList);
            if (b) {
                List<BusiScanLog> plans = mergeSupplyPlans(busiScanLogList);
                log.info("导入期初库存-分组后的实时库存数" + plans.size() + "：" + JSON.toJSONString(plans));
                if (CollectionUtil.isEmpty(plans)) {
                    return Result.error("C010(09):物料分组合并错误！！");
                }
                for (BusiScanLog plan : plans) {
                    LambdaQueryWrapper<BaseBin> wrapper1 = new LambdaQueryWrapper<>();
                    wrapper1.eq(BaseBin::getBinNo, plan.getRemark());
                    wrapper1.eq(BaseBin::getWarehouseCode, plan.getAttr3());
                    BaseBin baseBin = baseBinService.getOne(wrapper1, false);
                    if (Objects.isNull(baseBin)) {
                        return Result.error("C010(10):库位错误！");
                    }
                    LambdaQueryWrapper<BaseGoods> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(BaseGoods::getMaterialCode, plan.getAttr4());
                    BaseGoods baseGoods = baseGoodsService.getOne(wrapper, false);
                    if (Objects.isNull(baseGoods)) {
                        return Result.error("C010(11):物料错误！");
                    }
                    LambdaQueryWrapper<ConfStorType> wrapper2 = new LambdaQueryWrapper<>();
                    wrapper2.eq(ConfStorType::getStorTypeNo, baseBin.getGoodsStorTypeNo());
                    ConfStorType confStorType = confStorTypeService.getOne(wrapper2, false);
                    if (Objects.isNull(confStorType)) {
                        return Result.error("C010(12):库位存储类型错误！");
                    }


                    BusiStock stock = new BusiStock();
                    stock.setCreateBy(login.getUsername());
                    stock.setWarehouseCode(plan.getAttr3());
                    stock.setMaterialCode(plan.getAttr4());
                    stock.setStorageCode(plan.getRemark());
                    stock.setUseType(plan.getLinkType());
                    stock.setProduceBatchNo(LocalDate.now().toString());
                    stock.setStorageType("lp");
                    stock.setImBatchNo(HBQr);
                    stock.setStackNo(HBQr);
                    stock.setUnit(baseGoods.getBasicUnit());
                    stock.setImDate(LocalDateTime.now().toString());
                    stock.setStorTypeNo(confStorType.getStorTypeNo());
                    stock.setStorTypeName(confStorType.getStorTypeName());
                    stock.setMaterialName(baseGoods.getMaterialName());
                    String stockNo = WmsStockUtil.getUniqueNo(stock);
                    stock.setUniqueNo(stockNo);
                    stock.setStockNum(new BigDecimal(plan.getAttr5()));
                    stock.setUseableNum(new BigDecimal(plan.getAttr5()));
                    stock.setIsXuni(0);
                    stockList.add(stock);


                    BusiImBox tuiliaobox = new BusiImBox();
                    tuiliaobox.setWarehouseCode(busiScanLogList.get(0).getAttr3()); // 仓库
                    // 获取当前时间
                    LocalDate today2 = LocalDate.now();
                    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String dateStr2 = today2.format(formatter2);
                    tuiliaobox.setRkrq(dateStr2); // 入库日期
                    tuiliaobox.setAttr1("SNSaoMiaoBaoCun"); // 当前任务类型
                    tuiliaobox.setAttr2(CommonConstantLW.TASK_STATUS_YWC); // 任务状态
                    tuiliaobox.setAttr3(busiScanLogList.get(0).getLinkType()); // 库位属性
                    tuiliaobox.setBoxNum(new BigDecimal(plan.getAttr5())); // 数量
                    tuiliaobox.setMaterialCode(baseGoods.getMaterialCode()); // SKU
                    tuiliaobox.setMaterialName(baseGoods.getMaterialName()); // 物料名称
                    tuiliaobox.setUnit(baseGoods.getBasicUnit()); // 单位
                    tuiliaobox.setType(CommonConstantLW.TASK_TYPE_NARU); // 任务类型
                    tuiliaobox.setType(CommonConstantLW.TASK_TYPE_NARU); // 任务类型
                    tuiliaobox.setLinkNo(null); // 传票号
                    tuiliaobox.setRspos(null); // 包材
                    tuiliaobox.setBoxNo(HBQr); // 板号
                    tuiliaobox.setCharg(HBQr); // 批次号
                    tuiliaobox.setStackNo(HBQr); // 合板号
                    busiImBoxService.save(tuiliaobox);
                }
                log.info("导入期初库存-分组后的实时库存添加前：" + JSON.toJSONString(stockList));
                boolean saveBatch = busiStockService.saveBatch(stockList);
                log.info("导入期初库存-分组后的实时库存记录添加后：" + JSON.toJSONString(stockList));
                if (saveBatch) {
                    com.base.modules.lwwms.pdaapi.entity.ApiEntity printApiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
                    printApiEntity1.setListType("CHABANBIAOQIAN4");
                    LocalDate printtoday = LocalDate.now();
                    DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                    String printdateStr = printtoday.format(printformatter);
                    printApiEntity1.setQuery04(printdateStr); //年月日
                    printApiEntity1.setQuery07(HBQr); // 叉板号
                    printApiEntity1.setQuery30(busiScanLogList.get(0).getLinkLineItemNo()); // 打印机IP
                    wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);

                    return Result.OK("导入成功");
                } else {
                    return Result.error("C010(13):实时库存添加失败！");
                }
            } else {
                return Result.error("C010(14):序列号库存添加失败！");
            }
        } else {
            return Result.error("C010(15):生成合板码错误！");
        }
    }





    @AutoLog(value = "盘点导入期初库存")
    @ApiOperation(value = "盘点导入期初库存", notes = "盘点导入期初库存")
    @PostMapping(value = "/addInitStock")
    public Result<?> addInitStock(@RequestBody List<BusiScanLog> busiScanLogList) {
        for (BusiScanLog busiScanLog : busiScanLogList) {
            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, busiScanLog.getAttr3());
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiScanLog.getAttr4());
            BusiScanquerywrapper.eq(BusiScanLogWv::getMarkNo, busiScanLog.getMarkNo());
            List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
            if(CollectionUtil.isNotEmpty(BusiScanList)){
                return Result.error("C010(16):序列号已收,请确认");
            }
        }

        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername("admin");
        }
        // 物料 ，序列号，数量，库存类型，打印机，仓库，仓位，重量，SXGaoJiaQu
        log.info("盘点导入期初库存 addInitStock = " + JSON.toJSONString(busiScanLogList));
        if (CollectionUtils.isEmpty(busiScanLogList)) {
            return Result.error("C010(17):导入期初库存数据不能为空!");
        }

        //实时库存
        List<BusiStock> stockList = new ArrayList<>();
        List<BusiScanLog> busiScanlogList = new ArrayList<>();
        // 生成合板码
        com.base.modules.lwwms.pdaapi.entity.ApiEntity banhaoapiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
        banhaoapiEntity1.setQuery01(busiScanLogList.get(0).getAttr3());
        String HBQr = wmsCheckUtil.sxLihuoshengchengbanhao(banhaoapiEntity1);
        if (StringUtils.isNotBlank(HBQr)) {
                for (BusiScanLog scanLog : busiScanLogList) {
                    scanLog.setMarkType("SXGaoJiaQu");
                    scanLog.setCreateBy(login.getUsername());
                }
                BusiScanLog busiScanLog1 = busiScanLogList.get(0);
                LambdaQueryWrapper<BaseBin> wrapper1 = new LambdaQueryWrapper<>();
                wrapper1.eq(BaseBin::getBinNo, busiScanLog1.getRemark());
                wrapper1.eq(BaseBin::getWarehouseCode, busiScanLog1.getAttr3());
                BaseBin baseBin = baseBinService.getOne(wrapper1, false);
                if (Objects.isNull(baseBin)) {
                    return Result.error("C010(18):仓位错误!");
                }
                LambdaQueryWrapper<ConfStorType> wrapper2 = new LambdaQueryWrapper<>();
                wrapper2.eq(ConfStorType::getStorTypeNo, baseBin.getGoodsStorTypeNo());
                ConfStorType confStorType = confStorTypeService.getOne(wrapper2, false);
                if (Objects.isNull(confStorType)) {
                    return Result.error("C010(19):仓位存储类型错误!");
                }

                Map<String, List<BusiScanLog>> collect = busiScanLogList.stream().collect(groupingBy(item -> item.getAttr4()));
                for (Map.Entry<String, List<BusiScanLog>> mentry : collect.entrySet()) {
                    List<BusiScanLog> value = mentry.getValue();
                    LambdaQueryWrapper<BaseGoods> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(BaseGoods::getMaterialCode, mentry.getKey());
                    BaseGoods baseGoods = baseGoodsService.getOne(wrapper, false);
                    if (Objects.isNull(baseGoods)) {
                        return Result.error("C010(20):物料错误!");
                    }
                    BusiScanLog plan = value.get(0);
                    LambdaQueryWrapper<ContType> lsQclsbQueryWrapper = new LambdaQueryWrapper<>();
                    lsQclsbQueryWrapper.eq(ContType::getAttr1,plan.getRemark());
                    lsQclsbQueryWrapper.eq(ContType::getAttr2,plan.getAttr4());
                    List<ContType> list = contTypeService.list(lsQclsbQueryWrapper);
                    if(CollectionUtil.isEmpty(list)){
                        return Result.error("C010(21):查询不到当前物料已导入的库存数据！");
                    }
                    BigDecimal bigDecimal = new BigDecimal(0);
                    for (BusiScanLog busiScanLog : value) {
                        BigDecimal bigDecimal1 = new BigDecimal(busiScanLog.getAttr5());
                        bigDecimal = bigDecimal.add(bigDecimal1);
                    }
                    BigDecimal bigDecimal2 = new BigDecimal(0);
                    for (ContType conttype : list) {
                        BigDecimal bigDecimal1 = new BigDecimal(conttype.getAttr5());
                        bigDecimal2 = bigDecimal2.add(bigDecimal1);
                    }
                    if(bigDecimal.compareTo(bigDecimal2) != 0){
                        return Result.error("C010(22):数量不匹配!");
                    }
                    List<BusiScanLog> busiScanLogs1 = new ArrayList<>(value);
                    for (ContType contType : list) {
                        String BH = wmsCheckUtil.sxshengchengchaban("Y",null,plan.getAttr4(),"PMZ");
                        List<BusiScanLog> busiScanLogs = new ArrayList<>(busiScanLogs1.subList(0, Integer.valueOf(contType.getAttr5())));
                        value.subList(0, Integer.valueOf(contType.getAttr5())).clear();
                        for (BusiScanLog busiScanLog : busiScanLogs) {
                            busiScanLog.setLinkNo(BH);
                            busiScanLog.setMarkType("SXGaoJiaQu");
                            busiScanlogList.add(busiScanLog);
                        }
                        BusiStock stock = new BusiStock();
                        stock.setCreateBy(login.getUsername());
                        stock.setWarehouseCode(plan.getAttr3());
                        stock.setMaterialCode(plan.getAttr4());
                        stock.setStorageCode(plan.getRemark());
                        stock.setUseType(contType.getAttr3());
                        stock.setProduceBatchNo(contType.getAttr4());
                        stock.setStorageType("lp");
                        stock.setImBatchNo(HBQr);
                        stock.setStackNo(BH);
                        stock.setUnit(baseGoods.getBasicUnit());
                        stock.setImDate(contType.getAttr4());
                        stock.setStorTypeNo(confStorType.getStorTypeNo());
                        stock.setStorTypeName(confStorType.getStorTypeName());
                        stock.setMaterialName(baseGoods.getMaterialName());
                        String stockNo = WmsStockUtil.getUniqueNo(stock);
                        stock.setUniqueNo(stockNo);
                        stock.setStockNum(new BigDecimal(contType.getAttr5()));
                        stock.setUseableNum(new BigDecimal(contType.getAttr5()));
                        stock.setIsXuni(0);
                        stockList.add(stock);

                        BusiImBox tuiliaobox = new BusiImBox();
                        tuiliaobox.setWarehouseCode(busiScanLogList.get(0).getAttr3()); // 仓库

                        LocalDate today = LocalDate.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                        String dateStr = today.format(formatter);
                        tuiliaobox.setRkrq(dateStr); // 入库日期
                        tuiliaobox.setAttr1("SNSaoMiaoBaoCun"); // 当前任务类型
                        tuiliaobox.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN); // 任务状态
                        tuiliaobox.setAttr3(contType.getAttr3()); // 库位属性
                        tuiliaobox.setBoxNum(new BigDecimal(contType.getAttr5())); // 数量
                        tuiliaobox.setMaterialCode(baseGoods.getMaterialCode()); // SKU
                        tuiliaobox.setMaterialName(baseGoods.getMaterialName()); // 物料名称
                        tuiliaobox.setUnit(baseGoods.getBasicUnit()); // 单位
                        tuiliaobox.setType(CommonConstantLW.TASK_TYPE_NARU); // 任务类型
                        tuiliaobox.setLinkNo(null); // 传票号
                        tuiliaobox.setRspos(null); // 包材
                        tuiliaobox.setBoxNo(BH); // 板号
                        tuiliaobox.setStackNo(BH); // 板号
                        tuiliaobox.setCharg(HBQr); // 合板号
                        busiImBoxService.save(tuiliaobox);
                    }
                }
                boolean b = busiScanLogService.saveBatch(busiScanlogList);
                if(b){
                    log.info("导入期初库存-分组后的实时库存添加前：" + JSON.toJSONString(stockList));
                    boolean saveBatch = busiStockService.saveBatch(stockList);
                    log.info("导入期初库存-分组后的实时库存记录添加后：" + JSON.toJSONString(stockList));
                    if (saveBatch) {
                        com.base.modules.lwwms.pdaapi.entity.ApiEntity printApiEntity1 = new com.base.modules.lwwms.pdaapi.entity.ApiEntity();
                        printApiEntity1.setListType("CHABANBIAOQIAN4");
                        LocalDate printtoday = LocalDate.now();
                        DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                        String printdateStr = printtoday.format(printformatter);
                        printApiEntity1.setQuery04(printdateStr); //年月日
                        printApiEntity1.setQuery07(HBQr); // 叉板号
                        printApiEntity1.setQuery30(busiScanLogList.get(0).getLinkLineItemNo()); // 打印机IP
                        wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
                        return Result.OK("导入成功");
                    } else {
                        return Result.error("C010(23):实时库存添加失败!");
                    }
                }else {
                    return Result.error("C010(24):序列号库存添加失败!");
                }

        } else {
            return Result.error("C010(25):生成合板码错误!");
        }
    }























    public List<BusiScanLog> mergeSupplyPlans(List<BusiScanLog> planList) {
        Map<String, BusiScanLog> mergedMap = new HashMap<>();

        for (BusiScanLog supplyPlan : planList) {
            String key = supplyPlan.getAttr4();
            mergedMap.merge(key, supplyPlan, (existingPlan, newPlan) -> {
                BigDecimal existingAttr5 = new BigDecimal(existingPlan.getAttr5());
                BigDecimal existingDecimal = new BigDecimal(newPlan.getAttr5());
                existingPlan.setAttr5(existingAttr5.add(existingDecimal).toString());
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }



    @AutoLog(value = "月度盘点凭证号")
    @ApiOperation(value = "月度盘点凭证号", notes = "月度盘点凭证号")
    @GetMapping(value = "/ydpandianpingzheng")
    public Result<?> ydpandianpingzheng(BusiTaskPandianHis busiTaskPandianHis,HttpServletRequest req) {
        String attr1 = busiTaskPandianHis.getAttr1();
        LambdaQueryWrapper<BusiTaskPandian> objectLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
        objectLambdaQueryWrapper1.eq(BusiTaskPandian::getTaskNo,attr1);
        List<BusiTaskPandian> list1 = busiTaskPandianService.list(objectLambdaQueryWrapper1);
        if(CollectionUtil.isEmpty(list1)){
            return Result.error("未查询到盘点凭证，请确认SAP是否推送财务盘点凭证到WMS");
        }
        BusiTaskPandian busiTaskPandian = list1.get(0);

        LambdaQueryWrapper<BusiTaskPandianHis> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
        objectLambdaQueryWrapper.like(BusiTaskPandianHis::getCreateTime, LocalDate.now());
//        objectLambdaQueryWrapper.ge(BusiTaskPandianHis::getCreateTime, today);
        objectLambdaQueryWrapper.eq(BusiTaskPandianHis::getWarehouseCode,busiTaskPandianHis.getWarehouseCode());
        objectLambdaQueryWrapper.eq(BusiTaskPandianHis::getUseType, busiTaskPandian.getUseType());
        List<BusiTaskPandianHis> list = taskPandianHisService.list(objectLambdaQueryWrapper);
        if(CollectionUtil.isEmpty(list)){
            return Result.error("未查询到今天对"+ busiTaskPandian.getUseType() +"的盘点记录");
        }
        List<BusiTaskPandianHis> resultList = list.stream()
                .collect(Collectors.toMap(
                        busitaskpandianhis -> busitaskpandianhis.getImBatchNo() + "-" + busitaskpandianhis.getMaterialCode(),
                        busitaskpandianhis -> busitaskpandianhis,
                        (existing, replacement) -> {
                            // 根据 CreateTime 比较，选择最新的数据
                            return existing.getCreateTime().after(replacement.getCreateTime()) ? existing : replacement;
                        }))
                .values()
                .stream()
                .collect(Collectors.toList());
            for (BusiTaskPandianHis taskPandianHis : resultList) {
                taskPandianHis.setAttr1(attr1);
            }
            taskPandianHisService.updateBatchById(resultList);

        return Result.OK("操作成功");
    }

    @AutoLog(value = "月度盘点回传SAP")
    @ApiOperation(value = "月度盘点回传SAP", notes = "月度盘点回传SAP")
    @GetMapping(value = "/ydpandianpingzhengSAPhuichuan")
    public Result<?> ydpandianpingzhengSAPhuichuan(BusiTaskPandianHis busiTaskPandianHis,HttpServletRequest req) {
        LambdaQueryWrapper<BusiTaskPandianHis> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
        objectLambdaQueryWrapper.like(BusiTaskPandianHis::getCreateTime, LocalDate.now());
        objectLambdaQueryWrapper.isNotNull(BusiTaskPandianHis::getAttr1);
        List<BusiTaskPandianHis> list = taskPandianHisService.list(objectLambdaQueryWrapper);
        if(CollectionUtil.isEmpty(list)){
            return Result.error("未查询到可回传记录，请排查是否录入财务凭证号或者还没盘点");
        }
        BusiTaskPandianHis busiTaskPandianHis2 = list.get(0);
        String attr1 = busiTaskPandianHis2.getAttr1();

        try {
            Result<?> result = lwPushItemService.postDataTosxSap(attr1, "PD", null, null, null);
            if(result.getCode() != 200){
                return Result.error("推送失败");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return Result.OK("操作成功");
    }


    @AutoLog(value = "获取唛头流水")
    @ApiOperation(value = "获取唛头流水", notes = "获取唛头流水")
    @GetMapping(value = "/huoqumaitouliushui")
    public Result<?> huoqumaitouliushui(BusiTaskIm busiTaskIm2,HttpServletRequest req) {
        LambdaQueryWrapper<BusiTaskIm> busitaskimquerywrapper2 = new LambdaQueryWrapper<>();
        busitaskimquerywrapper2.eq(BusiTaskIm::getLinkNo, busiTaskIm2.getLinkNo());
        busitaskimquerywrapper2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        busitaskimquerywrapper2.eq(BusiTaskIm::getWarehouseCode, busiTaskIm2.getWarehouseCode());
        busitaskimquerywrapper2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        busitaskimquerywrapper2.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        busitaskimquerywrapper2.ne(BusiTaskIm::getImBatchNo,busiTaskIm2.getImBatchNo());
        busitaskimquerywrapper2.select(BusiTaskIm::getImBatchNo)
                .groupBy(BusiTaskIm::getImBatchNo);
        List<BusiTaskIm> TaskImlist = busiTaskImService.list(busitaskimquerywrapper2);

        String sackCode = "1";
        if (CollectionUtil.isNotEmpty(TaskImlist)) {
            sackCode = String.valueOf(TaskImlist.size() + 1);
        }

        LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BusiOm::getOmNo, busiTaskIm2.getLinkNo());
        BusiOm busiOm = busiOmService.getOne(qw2, false);
        int itu = 0;
        if (busiOm != null) {
            if (StringUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
                String integerPattern = "\\d+";
                Pattern pattern = Pattern.compile(integerPattern);
                Matcher matcher = pattern.matcher(busiOm.getNumberOfPrepackages());
                if (!matcher.matches()) {
                    throw new JeecgBootException("交货单板数需要维护为整数");
                }
                itu = Integer.valueOf(busiOm.getNumberOfPrepackages());
            }
        }
        int i = itu + Integer.valueOf(sackCode);
        return Result.OK(i);
    }


    @AutoLog(value = "工作流我的消息")
    @ApiOperation(value = "工作流我的消息", notes = "工作流我的消息")
    @PostMapping(value = "/wodexiaoxi")
    public Result<?> wodexiaoxi(@RequestBody ApiEntity apiEntity) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUsername(USER_DATA_AUTH_ADMIN);
        sysBaseAPI.sendMessage("", loginUser, null, apiEntity.getQuery02(),null,true);
            return  Result.ok("发送成功");
    }



    @AutoLog(value = "冻结退回制造")
    @ApiOperation(value = "冻结退回制造", notes = "冻结退回制造")
    @PostMapping(value = "/DjThzz")
    public Result<?> DjThzz(@RequestBody ApiEntity apiEntity) {
        // 查询当前叉板冻结物料
        LambdaQueryWrapper<BusiStockFreeze> busiStockFreezeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiStockFreezeLambdaQueryWrapper.eq(BusiStockFreeze::getStackNo,apiEntity.getQuery01());
        busiStockFreezeLambdaQueryWrapper.eq(BusiStockFreeze::getFreezeStatus,"0");
        busiStockFreezeLambdaQueryWrapper.eq(BusiStockFreeze::getMaterialCode,apiEntity.getQuery02());
        List<BusiStockFreeze> list = busiStockFreezeService.list(busiStockFreezeLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(list)){
            List<BusiStockFreeze> utisjsd = new ArrayList<>();
            for (BusiStockFreeze busiStockFreeze : list) {
                // 判断下架数量跟冻结数量  冻结数量>=下架数量的时候才进行数据处理
                if(busiStockFreeze.getStockNum().compareTo(new BigDecimal(apiEntity.getQuery03())) >= 0){
                    // 扣除下架数量
                    BigDecimal subtract = busiStockFreeze.getStockNum().subtract(new BigDecimal(apiEntity.getQuery03()));
                    // 当剩下的冻结数量等于0的时候把这条冻结数据改为解冻，这个时候不需要修改数量了  直接改成已解冻就好
                    if(subtract.compareTo(new BigDecimal(0)) == 0){
                        busiStockFreeze.setFreezeStatus("1");
                        busiStockFreeze.setRemark("退回制造");
                    }else {
                        // 创建新的实体，添加冻结数据为已解冻，数量为下架数量
                        BusiStockFreeze busiStockFreeze1 = new BusiStockFreeze();
                        BeanUtils.copyProperties(busiStockFreeze,busiStockFreeze1);
                        busiStockFreeze1.setRemark("退回制造");
                        busiStockFreeze1.setStockNum(new BigDecimal(apiEntity.getQuery03()));
                        busiStockFreeze1.setUseableNum(new BigDecimal(apiEntity.getQuery03()));
                        busiStockFreeze1.setFreezeStatus("1");
                        busiStockFreeze1.setId("");
                        busiStockFreeze1.setCreateTime(null);
                        busiStockFreeze1.setCreateBy("");
                        utisjsd.add(busiStockFreeze1);

                        // 更新原本冻结数据的数量
                        busiStockFreeze.setStockNum(subtract);
                        busiStockFreeze.setUseableNum(subtract);
                    }
                }
            }

            // 更新源数据
            boolean b = busiStockFreezeService.updateBatchById(list);
            if(CollectionUtil.isNotEmpty(utisjsd)){
                // 插入新数据
                boolean c = busiStockFreezeService.saveBatch(utisjsd);
                log.info("退回制造更新源数据1"+ JSON.toJSONString(list) + ",结果" + b);
                log.info("退回制造新增数据2"+ JSON.toJSONString(utisjsd)+ ",结果" + c);
            }
        }
        return  Result.ok("发送成功");
    }

//    @AutoLog(value = "根据单号查询序列号")
//    @ApiOperation(value = "根据单号查询序列号", notes = "根据单号查询序列号")
//    @PostMapping(value = "/wodexiaoxi")
//    public Result<?> SxCxYiChuKuxlh(@RequestBody BusiTaskIm busiTaskIm) {
//
//        return  Result.ok("发送成功");
//    }
}
