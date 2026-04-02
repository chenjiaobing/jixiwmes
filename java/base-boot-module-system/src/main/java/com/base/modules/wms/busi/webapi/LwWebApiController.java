package com.base.modules.wms.busi.webapi;


import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.busi.webapi.entity.ApiPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.busi.webapi.service.IlwWebService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.BUSI_IM_SHPLACE_GYS;
import static com.base.common.constant.CommonConstant.CAR_SEQ_STATUS_ZT;

/**
 * @Description: WEB查询api
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "WEB查询api")
@RestController
@RequestMapping("/base/lwebapi")
@Slf4j
public class LwWebApiController {

    @Autowired
    private com.base.modules.lwwms.document.service.ILwDocumentService lwDocumentService;
    @Autowired
    private com.base.modules.lwwms.document.service.ILwDocumentItemService lwDocumentItemService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiImService lBusiImService;
    @Autowired
    private IBusiImInfoService lBusiImInfoService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBusiImBoxService busiImBoxService;
    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private IBusiStockFreezeService freezeService;
    @Autowired
    private IlwWebService lwWebService;
    @Autowired
    private IConfWhPickService confWhPickService;
    @Autowired
    private ISysDictService sysDictService;


    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 分页列表查询
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表视图-分页列表查询")
    @ApiOperation(value = "库存表视图-分页列表查询", notes = "库存表视图-分页列表查询")
    @GetMapping(value = "/getStockWvListPage")
    public Result<?> getStockWvListPage(BusiStockWv busiStockWv,
                                        @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(name = "pageSize", defaultValue = "99999") Integer pageSize,
                                        @RequestParam(name = "isNoZt", defaultValue = "0") String isNoZt,
                                        HttpServletRequest req) {

        String isfupan = sysDictService.getTextByCode("busipandianconf", "iskccx");

        Page<BusiStockWv> page = new Page<BusiStockWv>(pageNo, pageSize);
        String factory = busiStockWv.getBarCode();
        String lgort = busiStockWv.getZeroBoxNum();
        busiStockWv.setBarCode(null);
        busiStockWv.setZeroBoxNum(null);
        LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
        confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
        confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgort);
        ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
        String warehouseCode = "-1";
        if (one != null) {
            warehouseCode = one.getWarehouseCode();
        }
        if (StringUtils.isNotBlank(warehouseCode)) {
            busiStockWv.setWarehouseCode(warehouseCode);
        }
        if ("KCCX".equals(isfupan) && StringUtils.isEmpty(busiStockWv.getMaterialCode())){
            return Result.error(busiStockWv.getMaterialCode()+"机种不能为空");
        }
        QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        qwStockWv.gt("STOCK_NUM", 0);
        qwStockWv.in("storage_type", "lp");
        qwStockWv.ne("storage_code", "");
        qwStockWv.isNotNull("storage_code");
        Page<BusiStockWv> pageList = stockWvService.page(page, qwStockWv);
        List<BusiStockWv> records = pageList.getRecords();
        List<BusiStockWv> AAA = new ArrayList<>();
            if ("KCCX".equals(isfupan)){
                if (CollectionUtil.isNotEmpty(records)){
                    AAA.addAll(records);
                }
                LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getMaterialCode,busiStockWv.getMaterialCode());
                busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getWarehouseCode,busiStockWv.getWarehouseCode());
                busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus,"wwc");
                busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType,"faliao");
                List<BusiTaskIm> list = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
                if (CollectionUtil.isNotEmpty(list)){
                    List<BusiTaskIm> tempList = new ArrayList<>();
                    tempList.addAll(list);
                    for (BusiTaskIm busiTaskIm : tempList) {
                        BusiStockWv busiStockWv1 = new BusiStockWv();
                        busiStockWv1.setRemark(busiTaskIm.getLinkNo()); //交货单
                        busiStockWv1.setMaterialCode(busiTaskIm.getMaterialCode()); //机种
                        busiStockWv1.setStockNum(busiTaskIm.getTaskNum()); //数量
                        busiStockWv1.setBinv(busiTaskIm.getLinkLineItemNo()); //行项目号
                        busiStockWv1.setUseType(busiTaskIm.getImGoodsType()); //库位属性
                        AAA.add(busiStockWv1);
                    }
                }
                System.out.println(AAA);
                pageList.setRecords(AAA);
                for (BusiStockWv record : pageList.getRecords()) {
                    LambdaQueryWrapper<BusiStockFreeze> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(BusiStockFreeze::getStackNo,record.getStackNo());
                    wrapper.eq(BusiStockFreeze::getFreezeStatus,"0");
                    int count = freezeService.count(wrapper);
                    log.info("getStackNogetStackNo:" + record.getStackNo());
                    log.info("countcount:" + count);
                    if (count > 0){
                        record.setFreezeStatus("1");
                    }
                }
                log.info("pageListpageList:" + JSON.toJSONString(pageList));
                return Result.OK(pageList);
            }
        // TODO: 2023/6/27 显示
        pageList.setRecords(records);
        return Result.OK(pageList);
    }

    @AutoLog(value = "库存表视图-列表查询")
    @ApiOperation(value = "库存表视图-列表查询", notes = "库存表视图-列表查询")
    @PostMapping(value = "/getPostStockWvListPage")
    public Result<?> getPostStockWvListPage(@RequestBody BusiStockWv busiStockWv) {
        String materialCode = busiStockWv.getMaterialCode();
        String storTypeNo = busiStockWv.getStorTypeNo();
        String stackNo = busiStockWv.getStackNo();
        String warehouseCode = busiStockWv.getWarehouseCode();
        String storageCode = busiStockWv.getStorageCode();
        String imBatchNo = busiStockWv.getImBatchNo();
        String sumordetail = busiStockWv.getSumOrdetail();
        busiStockWv.setMaterialCode(null);
        busiStockWv.setSumOrdetail(null);
        busiStockWv.setStorTypeNo(null);
        busiStockWv.setStackNo(null);
        busiStockWv.setWarehouseCode(null);
        busiStockWv.setStorageCode(null);
        busiStockWv.setImBatchNo(null);
        Page<BusiStockWv> page = new Page<BusiStockWv>(1, 999999);
        QueryWrapper<BusiStockWv> qwStockWv = QueryGenerator.initQueryWrapper(busiStockWv, null);
        qwStockWv.gt("STOCK_NUM", 0);
        qwStockWv.ne("storage_type", "th");
        if (StringUtils.isNotEmpty(storageCode)) {
            if (storageCode.contains(",")) {
                String[] split = storageCode.split(",");
                qwStockWv.in("storage_code", split);
            } else {
                qwStockWv.eq("storage_code", storageCode);
            }
        } else {
            qwStockWv.ne("storage_code", "");
            qwStockWv.isNotNull("storage_code");
        }
        if (StringUtils.isNotEmpty(storTypeNo)) {
            if (storTypeNo.contains(",")) {
                String[] split = storTypeNo.split(",");
                qwStockWv.in("stor_type_no", split);
            } else {
                qwStockWv.eq("stor_type_no", storTypeNo);
            }
        }
        if (StringUtils.isNotEmpty(stackNo)) {
            if (stackNo.contains(",")) {
                String[] split = stackNo.split(",");
                qwStockWv.in("stack_no", split);
            } else {
                qwStockWv.eq("stack_no", stackNo);
            }
        }
        if (StringUtils.isNotEmpty(warehouseCode)) {
            if (warehouseCode.contains(",")) {
                String[] split = warehouseCode.split(",");
                qwStockWv.in("warehouse_code", warehouseCode);
            } else {
                qwStockWv.eq("warehouse_code", warehouseCode);
            }
        }
        if (StringUtils.isNotEmpty(materialCode)) {
            if (materialCode.contains(",")) {
                String[] split = materialCode.split(",");
                qwStockWv.in("material_code", split);
            } else {
                qwStockWv.eq("material_code", materialCode);
            }
        }

        if (StringUtils.isNotEmpty(imBatchNo)) {
            if (imBatchNo.contains(",")) {
                String[] split = imBatchNo.split(",");
                qwStockWv.in("im_batch_no", split);
            } else {
                qwStockWv.eq("im_batch_no", imBatchNo);
            }
        }
        List<BusiStockWv> list = stockWvService.list(qwStockWv);
        if (CollectionUtils.isEmpty(list)) {
            return Result.error("C142(01):根据选择条件获取库存列表为空");
        } else {
            if ("sum".equals(sumordetail)) {
                List<BusiStockWv> listsum = new ArrayList<>();
                Map<String, List<BusiStockWv>> collect = list.stream().collect(Collectors.groupingBy(item -> item.getWarehouseCode() + item.getMaterialCode() + item.getUseType()));
                for (Map.Entry<String, List<BusiStockWv>> mentry : collect.entrySet()) {
                    List<BusiStockWv> value1 = mentry.getValue();
                    BusiStockWv info = value1.get(0);
                    BigDecimal menge = value1.stream().map(item -> item.getStockNum()).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BusiStockWv busiStockWv1 = new BusiStockWv();
                    busiStockWv1.setWarehouseCode(info.getWarehouseCode());
                    busiStockWv1.setWhName(info.getWhName());
                    busiStockWv1.setMaterialCode(info.getMaterialCode());
                    busiStockWv1.setMaterialName(info.getMaterialName());
                    busiStockWv1.setUseType(info.getUseType());
                    busiStockWv1.setStockNum(menge);
                    listsum.add(busiStockWv1);
                }
                return Result.OK(listsum);
            } else {
                return Result.OK(list);
            }
        }
    }

    @AutoLog(value = "出入库预约单接口")
    @ApiOperation(value = "出入库预约单接口", notes = "出入库预约单接口")
    @PostMapping(value = "/postBusiIm")
    public Result<?> postBusiIm(@RequestBody LwDocument apiPostPage) throws InvocationTargetException, IllegalAccessException {
        List<LwDocumentItem> lwDocumentItems = apiPostPage.getList();
        //合并供应商
        Map<String, List<LwDocumentItem>> listMap = lwDocumentItems.stream().collect(Collectors.groupingBy(item -> item.getLifnr() + item.getFactory() + item.getLgort()));
        for (Map.Entry<String, List<LwDocumentItem>> entry : listMap.entrySet()) {
            List<LwDocumentItem> value = entry.getValue();
            if (!CollectionUtils.isEmpty(value)) {
                LwDocumentItem lwDocumentItem1 = value.get(0);
                String lifnr = lwDocumentItem1.getLifnr();
                String lifnrname = lwDocumentItem1.getLifnrname();
                String factory = lwDocumentItem1.getFactory();

                LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
                confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
                confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lwDocumentItem1.getLgort());
                ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
                String warehouseCode = null;
                if (one != null) {
                    warehouseCode = one.getWarehouseCode();
                }
                BusiImPage busiImPage = new BusiImPage();
                List<BusiImInfo> busiImInfoList = new ArrayList<>();
                String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM, "naru");
                busiImPage.setImNo(code);
                busiImPage.setOrderType("naru");
                busiImPage.setSupplierCode(lwDocumentItem1.getLifnr());
                busiImPage.setSupplierName(lwDocumentItem1.getLifnrname());
                busiImPage.setCusNo("");
                busiImPage.setPlatformCode("");
                busiImPage.setIsYuyue(0);
                //预计到货时间
                busiImPage.setActTime(null);
                busiImPage.setDriver("");
                busiImPage.setDriverTel("");
                busiImPage.setCarNo("");
                busiImPage.setRemark("");
                busiImPage.setIsEmptyContainer(0);
                busiImPage.setPriority("0");
                busiImPage.setNeedTime(new Date());
                busiImPage.setStatus(CAR_SEQ_STATUS_ZT);
                busiImPage.setShPlace(BUSI_IM_SHPLACE_GYS);
                busiImPage.setLinkNo("");
                busiImPage.setLinkType("");
                if (StringUtils.isNotBlank(warehouseCode)) {
                    busiImPage.setWarehouseCode(warehouseCode);
                } else {
                    busiImPage.setWarehouseCode(CommonConstantLW.BASE_warehouse_code_A001);
                }
                //合并通物料
                Map<String, List<LwDocumentItem>> collect = value.stream().collect(Collectors.groupingBy(item -> item.getMatnr() + item.getEbeln()));
                for (Map.Entry<String, List<LwDocumentItem>> mentry : collect.entrySet()) {
                    List<LwDocumentItem> value1 = mentry.getValue();
                    LwDocumentItem lwDocumentItem = value1.get(0);
                    String otid1 = lwDocumentItem.getOtid();
                    LwDocument document = lwDocumentService.getById(otid1);
                    String ordercode = document.getOrdercode();
                    BigDecimal sum = value1.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);


                    BusiImInfo busiImInfo = new BusiImInfo();
                    busiImInfo.setMaterialCode(lwDocumentItem.getMatnr());
                    busiImInfo.setMaterialName(lwDocumentItem.getMaktx());
                    busiImInfo.setUnit(lwDocumentItem.getMeins());
                    busiImInfo.setPlanNum(sum);
                    busiImInfo.setActNum(new BigDecimal("0"));
                    busiImInfo.setRemark(lwDocumentItem.getRemark());
                    busiImInfo.setBatchNo(lwDocumentItem.getCharg());
                    busiImInfo.setLineItemNo(lwDocumentItem.getId());
                    busiImInfo.setMianjianType("");
                    busiImInfo.setFxFlag("naru");
                    busiImInfo.setIsSongjian(0);
                    busiImInfo.setImNo(code);
                    busiImInfo.setSongjianNum(new BigDecimal("0"));
                    busiImInfo.setSongjianBl(new BigDecimal("0"));
                    busiImInfo.setSpecs("");
                    busiImInfo.setBoxNum(new BigDecimal("0"));
                    busiImInfo.setBoxNumUnit(new BigDecimal("0"));
                    busiImInfo.setAttr5(ordercode);
                    busiImInfo.setProductionTime(DateUtils.date2Str(DateUtils.date_sdf.get()));
                    busiImInfo.setBatchNo(lwDocumentItem.getQuery02());
                    // TODO: 2022/4/25
                    busiImInfo.setBoxNo("");
                    //状态
                    busiImInfo.setStatus(lwDocumentItem.getStatusitem());
                    //判断是否退货
//                    if(StringUtils.isNotBlank(byId.getIsReturn())){
//                        busiImInfo.setIsReturn(Integer.parseInt(byId.getIsReturn()));
//                    }
                    busiImInfo.setSupplierCode(lifnr);
                    busiImInfo.setSupplierName(lifnrname);
                    busiImInfo.setImGoodsType(lwDocumentItem.getQuery03());
                    busiImInfo.setSupplierMaterialNumber(lwDocumentItem.getSupplierMaterialNumber());
                    busiImInfoList.add(busiImInfo);
                }
                busiImPage.setBusiImInfoList(busiImInfoList);
                BusiIm busiIm = new BusiIm();
                BeanUtils.copyProperties(busiImPage, busiIm);
                busiIm.setAttr1("gen");//根据采购订单生成的
                lBusiImService.save(busiIm);
                lBusiImInfoService.saveBatch(busiImInfoList);
//                lBusiImService.saveMain(busiIm, busiImPage.getBusiImInfoList());
            }
        }
        lwDocumentItemService.updateBatchById(lwDocumentItems);
        return Result.OK("操作成功");
    }


    @AutoLog(value = "单据落地具体的业务表")
    @ApiOperation(value = "单据落地具体的业务表", notes = "单据落地具体的业务表")
    @PostMapping(value = "/generateInOut")
    public synchronized Result<?> generateInOut(@RequestBody LwDocument document) {
        Result<?> result = lwWebService.generateInOut(document);
        return result;
    }

    @AutoLog(value = "通过ID单据落地具体的业务表LW远程调用")
    @ApiOperation(value = "单据落地具体的业务表LW远程调用", notes = "单据落地具体的业务表LW远程调用")
    @PostMapping(value = "/generateInOutbyId")
    public synchronized Result<?> generateInOutbyId(@RequestParam(name = "ordercode") String ordercode) {
        Result<?> result = lwWebService.generateInOut(ordercode);
        return result;
    }

    @AutoLog(value = "查询箱规接口")
    @ApiOperation(value = "查询箱规接口", notes = "查询箱规接口")
    @PostMapping(value = "/queryBoxGauge")
    public Result<?> queryBoxGauge(@RequestBody ApiPostPage apiPostPage) {
        String id = apiPostPage.getId();
        BusiIm byId = lBusiImService.getById(id);
        List<BusiImInfo> busiImInfos = new ArrayList<>();
        if (byId != null) {
            String imNo = byId.getImNo();
            String warehouseCode = byId.getWarehouseCode();
            busiImInfos = lBusiImInfoService.selectByMainId(imNo);
            for (BusiImInfo im : busiImInfos) {
                String materialCode = im.getMaterialCode();
                String supplierCode = im.getSupplierCode();
                BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(warehouseCode, materialCode, supplierCode);
                if (goodsSupply == null) {
                    continue;
                }
                int boxNum = Integer.parseInt(goodsSupply.getEachDBoxNum() != null ? goodsSupply.getEachDBoxNum() : "0");
                im.setBoxNumUnit(new BigDecimal(boxNum));
            }

        }
        return Result.OK(busiImInfos);
    }

    @AutoLog(value = "查询箱规接口")
    @ApiOperation(value = "查询箱规接口", notes = "查询箱规接口")
    @PostMapping(value = "/generateBoxGauge")
    public Result<?> generateBoxGauge(@RequestBody ApiPostPage apiPostPage) {
        List<BusiImBox> boxs = new ArrayList<>();
        List<ApiEntity> list01 = apiPostPage.getList01();
        for (ApiEntity entity : list01) {
            String id = entity.getId();
            String query01 = entity.getQuery01();//箱规

            double boxNum = Double.parseDouble(query01);
            BusiImInfo imInfo = lBusiImInfoService.getById(id);
            String imNo = imInfo.getImNo();
            String lineItemNo = imInfo.getLineItemNo();
            LambdaQueryWrapper<BusiIm> qwIm = new LambdaQueryWrapper<>();
            qwIm.eq(BusiIm::getImNo, imNo);
            BusiIm im = lBusiImService.getOne(qwIm, false);
            String supplierCode = im.getSupplierCode();

            // 计划数量
            double planNum = imInfo.getPlanNum().doubleValue();
            // 取装箱余数
            double ys = planNum % boxNum;
            // 总数减去余数，将余数放到最后一箱
            planNum = planNum - ys;
            // 总数除以每箱数量得出总箱数开始循环
            int totalBox = (int) (planNum / boxNum);
            String dateTime = System.currentTimeMillis() + "";

            for (int i = 0; i < totalBox; i++) {
                // 开始生成箱标实体
                BusiImBox box = new BusiImBox();

                // 开始生成箱号  生成规则 0000~9999
                box.setBoxNo(getStrNum(CommonConstant.PREFIX_BOX_XH + dateTime, i));
                box.setBoxNum(new BigDecimal(boxNum));

//                // 开始生成托盘号  生成规则 0000~9999
//                box.setStackNo(getStrNum(CommonConstant.PREFIX_STACK_AA+dateTime,(i/stackNum)));
//
//                if (fulfilTs > (i/stackNum)){
//                    box.setStackNum(new BigDecimal(stackNum * boxNum));
//                }else{
//                    box.setStackNum(lastNum);
//                }

                box.setMaterialCode(imInfo.getMaterialCode());
                box.setMaterialName(imInfo.getMaterialName());
                box.setUnit(imInfo.getUnit());
                box.setSupplierCode(imInfo.getSupplierCode());
                box.setSupplierName(imInfo.getSupplierName());
                box.setLinkNo(imNo);
                box.setLinkType(im.getOrderType());
                box.setLineLinkItemNo(lineItemNo);
                box.setImInfoId(im.getId());
                //bdt
                box.setInfoId(imInfo.getId());
                boxs.add(box);
            }
            // 余数大于0 生成最后一箱标
            if (ys > 0) {
                // 开始生成箱标实体
                BusiImBox box = new BusiImBox();

                // 开始生成箱号  生成规则 0000~9999
                box.setBoxNo(getStrNum(CommonConstant.PREFIX_BOX_XH + dateTime, totalBox));
                box.setBoxNum(new BigDecimal(ys));

                // 开始生成托盘号  生成规则 0000~9999
//                box.setStackNo(getStrNum(CommonConstant.PREFIX_STACK_AA+dateTime,(totalBox/stackNum)));

                box.setMaterialCode(imInfo.getMaterialCode());
                box.setMaterialName(imInfo.getMaterialName());
                box.setUnit(imInfo.getUnit());
                box.setSupplierCode(imInfo.getSupplierCode());
                box.setSupplierName(imInfo.getSupplierName());
//                box.setStackNum(lastNum);
                box.setLinkNo(imNo);
                box.setLinkType(im.getOrderType());
                box.setLineLinkItemNo(lineItemNo);
                box.setImInfoId(im.getId());
                //bdt
                box.setInfoId(imInfo.getId());
                boxs.add(box);
//				this.save(box);
            }
            busiImBoxService.saveBatch(boxs);
        }
        return Result.OK();
    }


    /**
     * 生成箱号，托盘号
     */
    private String getStrNum(String pre, int num) {
        return pre + String.format("%04d", num);
    }


    /**
     * 冻结新增，查询库存,校验库存数
     *
     * @param
     * @return
     */
    @AutoLog(value = "冻结新增，查询库存,校验库存数")
    @ApiOperation(value = "冻结新增，查询库存,校验库存数", notes = "冻结新增，查询库存,校验库存数")
    @RequestMapping("/getStockWvList")
    public Result<?> getStockWvList(BusiStockWv busiStockWv) {
        QueryWrapper<BusiStockWv> qwStockWv = new QueryWrapper<>();
        qwStockWv.lambda().gt(BusiStockWv::getStockNum, 0);
        qwStockWv.lambda().in(BusiStockWv::getStorageType, "lp");
        qwStockWv.lambda().ne(BusiStockWv::getStorageCode, "");
        qwStockWv.lambda().isNotNull(BusiStockWv::getStorageCode);
        qwStockWv.select(" SUM(STOCK_NUM) STOCK_NUM,STACK_NO ");
        if (StringUtils.isNotEmpty(busiStockWv.getWarehouseCode())) {
            qwStockWv.lambda().eq(BusiStockWv::getWarehouseCode, busiStockWv.getWarehouseCode());
        }
        if (StringUtils.isNotEmpty(busiStockWv.getMaterialCode())) {
            qwStockWv.lambda().eq(BusiStockWv::getMaterialCode, busiStockWv.getMaterialCode());
        }
        if (StringUtils.isNotEmpty(busiStockWv.getSupplierCode())) {
            qwStockWv.lambda().eq(BusiStockWv::getSupplierCode, busiStockWv.getSupplierCode());
        }
        if (StringUtils.isNotEmpty(busiStockWv.getStackNo())) {
            qwStockWv.lambda().eq(BusiStockWv::getStackNo, busiStockWv.getStackNo());
        }
        qwStockWv.lambda().groupBy(BusiStockWv::getWarehouseCode);
        qwStockWv.lambda().groupBy(BusiStockWv::getMaterialCode);
        qwStockWv.lambda().groupBy(BusiStockWv::getSupplierCode);
        qwStockWv.lambda().groupBy(BusiStockWv::getUnit);
        qwStockWv.lambda().groupBy(BusiStockWv::getUseType);
        qwStockWv.lambda().groupBy(BusiStockWv::getStackNo);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);
        System.out.println(JSON.toJSONString(list));
        return Result.OK(list);
    }
}
