package com.base.modules.wms.busi.webapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.LWWmsCheckUtil;
import com.base.modules.quartz.job.LwGoodsTaskJob;
import com.base.modules.quartz.service.IQuartzJobService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseCustomer;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.mapper.BaseCustomerMapper;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsBusiboxUtil;
import com.google.common.collect.Lists;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.DateUtils;
import com.base.common.util.lwutil.constant.ReqTypeConstant;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseGoodsSupplyService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.busi.webapi.service.IlwWebService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_XSTH_STO;

@Slf4j
@Service
public class LlwWebServiceImpl implements IlwWebService {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private com.base.modules.wms.dataCenter.controller.dataExchangeController dataExchangeController;
    @Autowired
    private LWWmsCheckUtil lwWmsCheckUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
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
    private IBusiImBoxService busiImBoxService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBusiStockFreezeService stockFreezeService;

    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private IBusiOmInfoService busiOmInfoService;

    @Autowired
    private IBusiCarSeqService carSeqService;
    @Autowired
    private IConfWhPickService confWhPickService;
    @Autowired
    private IBaseSupplyService supplyService;
    @Autowired
    private IBaseGoodsSupplyService goodsSupplyService;
    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private WmsBusiboxUtil wmsBusiboxUtil;
    @Autowired
    private BaseCustomerMapper baseCustomerMapper;
    @Override
    public String genImData(LwDocument document, List<LwDocumentItem> lwDocumentItems) {
        String ordercode = document.getOrdercode();
        String type = document.getType();
        List<BusiImInfo> busiImInfoList = new ArrayList<>();
        List<BusiImBox> boxes = new ArrayList<>();
        BusiIm busiImPage = new BusiIm();
        String lifnr = document.getLifnr();
        String lifnrname = document.getLifnrname();
        String lstel = document.getLstel();
        String factory = document.getFactory();
        String lgort = document.getLgort();
        String remark = document.getReason();
        String warehouseCode = "";
        try {
            LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgort);
            ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
            warehouseCode = one.getWarehouseCode();
        } catch (Exception e) {
        }
        if (StringUtils.isEmpty(warehouseCode)) {
            throw  new JeecgBootException(String.format("S019(01):%s:%s未启用仓储管理",factory,lgort));
         }
        busiImPage.setWarehouseCode(warehouseCode);
        String plandat = document.getPlandat();
        busiImPage.setImNo(ordercode);
        busiImPage.setOrderType(type);
        //订单类型
        busiImPage.setTypeoforder(document.getType());
        busiImPage.setSupplierCode(lifnr);
        busiImPage.setSupplierName(lifnrname);
        busiImPage.setCusNo("");
        busiImPage.setPlatformCode("");
        busiImPage.setIsYuyue(0);
        //预计到货时间
        try {
            busiImPage.setExpectTime(DateUtils.str2Date(plandat, DateUtils.datetimeFormat.get()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(StringUtil.isEmpty(plandat)){
            busiImPage.setExpectTime(new Date());

        }
        busiImPage.setActTime(null);
        busiImPage.setDriver("");
        busiImPage.setDriverTel("");
        busiImPage.setCarNo("");
        busiImPage.setRemark(remark);
        busiImPage.setIsEmptyContainer(0);
        busiImPage.setPriority("0");
        busiImPage.setNeedTime(new Date());
        busiImPage.setStatus(CAR_SEQ_STATUS_ZT);
        busiImPage.setShPlace(BUSI_IM_SHPLACE_GYS);
        busiImPage.setLinkNo("");
        busiImPage.setLinkType("");
        if (!CollectionUtils.isEmpty(lwDocumentItems)) {
            //通过srm发送的箱码表合并明细表 并  落地明细表
            Map<String, List<LwDocumentItem>> collect = null;
            collect = lwDocumentItems.stream().collect(Collectors.groupingBy(item -> item.getQuery03()));
            for (Map.Entry<String, List<LwDocumentItem>> mentry : collect.entrySet()) {
                List<LwDocumentItem> value1 = mentry.getValue();
                LwDocumentItem info = value1.get(0);
                String matnr = info.getMatnr();
                String maktx = info.getMaktx();
                String charg = info.getCharg();
                String procharg = info.getProcharg();
                String lmein = info.getLmein();
                String binv = info.getBinv();
                String lineItemNo = info.getQuery03();//SRM 收货行号
                BigDecimal menge = value1.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);
                BusiImInfo busiImInfo = new BusiImInfo();
                busiImInfo.setMaterialCode(matnr);
                busiImInfo.setSupplierMaterialNumber(info.getSupplierMaterialNumber());
                busiImInfo.setMaterialName(maktx);
                busiImInfo.setUnit(lmein);
                busiImInfo.setPlanNum(menge);
                busiImInfo.setActNum(new BigDecimal("0"));
                busiImInfo.setRemark("");
                busiImInfo.setBatchNo(procharg);
                busiImInfo.setMianjianType("");
                busiImInfo.setIsSongjian(0);
                busiImInfo.setImNo(ordercode);
                busiImInfo.setSongjianNum(new BigDecimal("0"));
                busiImInfo.setSongjianBl(new BigDecimal("0"));
                busiImInfo.setSpecs("");
                busiImInfo.setBoxNum(new BigDecimal("0"));
                busiImInfo.setBoxNumUnit(new BigDecimal("0"));
                busiImInfo.setAttr3(info.getEbeln());
                busiImInfo.setAttr4(info.getEbelp());
                busiImInfo.setAttr5(ordercode);
                busiImInfo.setBoxNo("");
                //状态
                busiImInfo.setStatus("");
                busiImInfo.setSupplierCode(lifnr);
                if (StringUtil.isNotEmpty(info.getSupplierMaterialNumber())) {
                    busiImInfo.setImGoodsType(info.getPstyp() + info.getSupplierMaterialNumber());
                } else {
                    busiImInfo.setImGoodsType(info.getPstyp());
                }
                busiImInfo.setBinv(binv);
                busiImInfo.setProductionTime(charg);
                busiImInfo.setLineItemNo(lineItemNo);
                BaseGoodsSupply goodsSupply = goodsSupplyService.getUniqueGoodsSupply(warehouseCode, lifnr, busiImInfo.getMaterialCode());
                if(goodsSupply!=null){
                    busiImInfo.setMianjianType(goodsSupply.getMianjianType());
                }
                busiImInfoList.add(busiImInfo);
                this.genSupGoods(lifnr, lifnrname, busiImPage.getWarehouseCode(), busiImInfo.getMaterialCode(), busiImInfo.getMaterialName());
            }
            lBusiImService.save(busiImPage);
            String busiImPageId = busiImPage.getId();
            if (type.contains(ReqTypeConstant.REQ_TYPE_FHD) || type.contains(ReqTypeConstant.REQ_TYPE_THD_STO)) {
                Map<String, List<LwDocumentItem>> mapList = lwDocumentItems.stream().collect(Collectors.groupingBy(LwDocumentItem::getQrcode));
                //落地箱码表
                for (Map.Entry<String, List<LwDocumentItem>> entry : mapList.entrySet()) {
                    List<LwDocumentItem> value = entry.getValue();
                    BigDecimal menge = value.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);
                    LwDocumentItem info = value.get(0);
                    BusiImBox busiImBox = new BusiImBox();
                    String matnr = info.getMatnr();
                    String maktx = info.getMaktx();
                    String charg = info.getCharg();
                    String procharg = info.getProcharg();
                    String qrcode = info.getQrcode();
                    String boxno = info.getBoxno();
                    String lmein = info.getLmein();
                    String ebeln = info.getEbeln();
                    String ebelp = info.getEbelp();
                    String lineItemNo = info.getQuery03();
                    String binv = info.getBinv();
                    busiImBox.setFactory(factory);
                    busiImBox.setLgort(lgort);
                    busiImBox.setMaterialCode(matnr);
                    busiImBox.setMaterialName(maktx);
                    busiImBox.setCharg(charg);
                    busiImBox.setProcharg(procharg);
                    busiImBox.setBoxNo(qrcode);
                    busiImBox.setDrbs(info.getId());
                    busiImBox.setBoxNum(menge);
                    busiImBox.setAttr1(boxno);
                    busiImBox.setUnit(lmein);
                    busiImBox.setBinv(binv);
                    busiImBox.setLinkNo(ordercode);
                    busiImBox.setLineLinkItemNo(lineItemNo);
//                    busiImBox.setInfoId("");
                    busiImBox.setSupplierCode(lifnr);
                    busiImBox.setSupplierName(lifnrname);
                    busiImBox.setImInfoId(busiImPageId);
                    busiImBox.setAttr2(TASK_STATUS_WWC);
                    boxes.add(busiImBox);
                }
                busiImBoxService.saveBatch(boxes);
            }
            lBusiImInfoService.saveBatch(busiImInfoList);
            try {
                lBusiImService.generateTaskHis(ordercode);
            } catch (Exception e) {

            }

            // 生成车辆排队表
            carSeqService.generateCarSeq(busiImPage);
        }
        return null;
    }

    @Override
    public String genOmData(LwDocument document, List<LwDocumentItem> lwDocumentItems) {
        String ordercode = document.getOrdercode();
        String type = document.getType();
        String lifnr = document.getLifnr();
        String lifnrname = document.getLifnrname();
        String lstel = document.getLstel();
        String lfart = document.getLfart();
        String factory = document.getFactory();
        String lgort = document.getLgort();
        String cusNo = document.getShip();
        String ekorg = document.getEkorg();//需求部门
        String proCode = document.getProcode();
        String remark = document.getReason();
        String cusName = "";
        String plandat = "";
        if (type.contains(ReqTypeConstant.REQ_TYPE_FHD)) {
            plandat = document.getPlandat();
        } else if (type.contains(ReqTypeConstant.REQ_TYPE_XSFH)) {
            plandat = document.getWadat();
        } else {
            plandat = DateUtils.date2Str(new Date(), DateUtils.time_sdf.get());
        }

        BusiOm busiOmPage = new BusiOm();
        String warehouseCode = "";
        try {
            LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgort);
            ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
            warehouseCode = one.getWarehouseCode();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (StringUtils.isBlank(warehouseCode)) {
            throw  new JeecgBootException(String.format("S019(02):%s:%s未启用仓储管理",factory,lgort));
         }
        if ("dsfcrk".equals(document.getLfart())) {
            busiOmPage.setStatus(TASK_DAYPLAN_STATUS_YWC);//计划时间
            busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_1);//
            busiOmPage.setOmType(ReqTypeConstant.REQ_TYPE_DSFCK);//订单类型计划时间
        } else {
            busiOmPage.setStatus(TASK_DAYPLAN_STATUS_WWC);//计划时间
            busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_0);//
            busiOmPage.setOmType(type);//订单类型计划时间
        }

        busiOmPage.setWarehouseCode(warehouseCode);
        List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
        //落地出库表
        if(StringUtil.isNotEmpty(proCode)){
            busiOmPage.setPlanNo(proCode);//计划单号
            busiOmPage.setPlanId(proCode);//计划项目
            busiOmPage.setLinkNo(proCode);//关联单号
        }else   {
            busiOmPage.setPlanNo(ordercode);//计划单号
            busiOmPage.setPlanId(ordercode);//计划项目
            busiOmPage.setLinkNo(ordercode);//关联单号
        }
        if(type.equals(ReqTypeConstant.REQ_TYPE_SGTLD)){
            busiOmPage.setPlanNo(lwDocumentItems.get(0).getProcode());//计划单号
            busiOmPage.setPlanId(lwDocumentItems.get(0).getQuery01());
        }
        busiOmPage.setNeedDept(ekorg);
        busiOmPage.setOmNo(ordercode);
        busiOmPage.setRemark(remark);
        busiOmPage.setSupplierCode(lifnr);//供应商
        busiOmPage.setSupplierName(lifnrname);//供应商
        busiOmPage.setLinkType("");//关联类型
        if(StringUtil.isNotEmpty(cusNo)){
            QueryWrapper  queryWrapper = new QueryWrapper();
            queryWrapper.eq("cus_no",cusNo);
            List<BaseCustomer> list1 = baseCustomerMapper.selectList(queryWrapper);
            if(!CollectionUtils.isEmpty(list1)){
                cusName = list1.get(0).getCusZhName();
                busiOmPage.setAttr1(cusName);
            }
        }
        busiOmPage.setPriority(BUSI_DEFAULT_STATUS_0);//优先级
        if (ReqTypeConstant.REQ_TYPE_FHD.equals(type)) {
            busiOmPage.setNeedDept(TASK_BUSIOM_NEED_ZYK);//需求部门
        } else if (ReqTypeConstant.REQ_TYPE_XSFH.equals(type)) {
            busiOmPage.setNeedDept(TASK_BUSIOM_NEED_ZJC);//需求部门
        } else if (ReqTypeConstant.REQ_TYPE_CGTH.equals(type)) {
            busiOmPage.setNeedDept(TASK_BUSIOM_NEED_CGF);//需求部门
        }
        //出库类型
        busiOmPage.setPlanTime(DateUtils.str2Date(plandat, DateUtils.time_sdf.get()));//计划时间
        busiOmPage.setEndTime(DateUtils.str2Date(plandat, DateUtils.time_sdf.get()));//上线时间
        busiOmService.save(busiOmPage);
        log.info("下发到日出库单号主表:"+ordercode);
        if (!CollectionUtils.isEmpty(lwDocumentItems)) {
            if (type.contains(ReqTypeConstant.REQ_TYPE_XSFH)
                || type.contains(ReqTypeConstant.REQ_TYPE_CGTH)) {
                log.info("销售发货下发到日出库子表单号:"+ordercode+" 开始");
                Map<String, List<LwDocumentItem>> collect = lwDocumentItems.stream().collect(Collectors.groupingBy(item -> item.getPosnr() + item.getMatnr() + item.getMaktx() + item.getBinv()));
                for (Map.Entry<String, List<LwDocumentItem>> mentry : collect.entrySet()) {
                    List<LwDocumentItem> value1 = mentry.getValue();
                    LwDocumentItem info = value1.get(0);
                    String matnr = info.getMatnr();
                    String maktx = info.getMaktx();
                    String charg = info.getCharg();
                    String lmein = info.getLmein();
                    String binv = info.getBinv();
                    String supplierMaterialNumber = info.getSupplierMaterialNumber();

                    if (StringUtils.isBlank(lifnr)) {
                        lifnr = info.getLifnr();
                    }
                    BigDecimal menge = value1.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BusiOmInfo busiOmInfo = new BusiOmInfo();
                    //子表
                    busiOmInfo.setMaterialCode(matnr);//物料件号
                    busiOmInfo.setMaterialName(maktx);//
                    busiOmInfo.setPlanNum(menge);//数量
                    if (busiOmInfo.getPlanNum().compareTo(BigDecimal.ZERO) == 0) {
                        log.info("销售发货下发到日出库子表单号:"+ordercode+ " 行项目:"+ info.getPosnr() + " 数量为零跳过");
                        continue;
                    }
                    busiOmInfo.setUnit(lmein);//单位
                    busiOmInfo.setSupplierCode(lifnr);//供应商编码
                    busiOmInfo.setSupplierName(lifnrname);//供应商名称
                    busiOmInfo.setBatchNo(charg);// 生产批次
                    busiOmInfo.setOmNo(ordercode);
                    busiOmInfo.setLineItemNo(info.getPosnr());//行项目
                    busiOmInfo.setBinv(binv);
                    busiOmInfo.setImGoodsType(info.getPstyp());//项目类型
                    if(StringUtil.isNotEmpty(supplierMaterialNumber)){
                        busiOmInfo.setImGoodsType(info.getPstyp()+supplierMaterialNumber);//特殊库存
                    }
                    busiOmInfoList.add(busiOmInfo);
                }
            } else {
                log.info("下发到日出库子表单号:"+ordercode+" 开始");
                int i = 10;
                Map<String, List<LwDocumentItem>> collect = lwDocumentItems.stream().collect(Collectors.groupingBy(item -> item.getMatnr() + item.getMaktx() + item.getLifnr() + item.getProcode() + item.getCharg()+ item.getBinv()+ item.getPstyp()+ item.getSupplierMaterialNumber()));
                for (Map.Entry<String, List<LwDocumentItem>> mentry : collect.entrySet()) {
                    List<LwDocumentItem> value1 = mentry.getValue();
                    LwDocumentItem info = value1.get(0);
                    String matnr = info.getMatnr();
                    String maktx = info.getMaktx();
                    String charg = info.getCharg();
                    String lmein = info.getLmein();
                    String binv = info.getBinv();
                    String pstyp = info.getPstyp();
                    String supplierMaterialNumber = info.getSupplierMaterialNumber();
                    if (StringUtils.isBlank(lifnr)) {
                        lifnr = info.getLifnr();
                    }
                    BusiOmInfo busiOmInfo = new BusiOmInfo();
                    //子表
                    busiOmInfo.setMaterialCode(matnr);//物料件号
                    busiOmInfo.setAttr2(info.getQuery02());//预留项目
                    busiOmInfo.setMaterialName(maktx);//
                    try {
                        BigDecimal menge = value1.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);
                        busiOmInfo.setPlanNum(menge);//数量
                    } catch (Exception e) {
                        log.info("下发到日出库子表单号:"+ordercode+ " 行项目:"+ info.getPosnr() + " 数量赋值时报错",e);
                    }
                    busiOmInfo.setUnit(lmein);//单位
                    try {
                        busiOmInfo.setSupplierCode(lifnr);//供应商编码
                        busiOmInfo.setSupplierName(lifnrname);//供应商名称
                        busiOmInfo.setBatchNo(charg);// 生产批次
                    } catch (Exception e) {
                        log.info("下发到日出库子表单号:"+ordercode+ " 行项目:"+ info.getPosnr() + " 其他报错",e);
                    }
                    busiOmInfo.setOmNo(ordercode);
                    if (StringUtils.isNotEmpty(info.getPosnr())){
//                  if (type.equals(REQ_TYPE_XSTH_STO) && StringUtils.isNotEmpty(info.getPosnr())){
                        busiOmInfo.setLineItemNo(info.getPosnr());//行项目
                    }else {
                        busiOmInfo.setLineItemNo(Integer.toString(i));//行项目
                    }
                    busiOmInfo.setBinv(binv);
                    busiOmInfo.setImGoodsType(pstyp);//特殊库存
                    if(StringUtil.isNotEmpty(supplierMaterialNumber)){
                        busiOmInfo.setImGoodsType(pstyp+supplierMaterialNumber);//特殊库存
                    }
                    busiOmInfoList.add(busiOmInfo);
                    i = i + 10;
                }
            }
            busiOmInfoService.saveBatch(busiOmInfoList);
            if ("dsfcrk".equals(lfart)) {
                busiOmService.dsfOm(busiOmPage, busiOmInfoList);
            }
        }else{
            log.info("下发到日出库子表单号:"+ordercode+" 子表为空");
        }
        return null;
    }

    private void genSupGoods(String lifnr, String lifnrname, String warehouseCode, String materialCode, String materialName) {
        if (StringUtil.isEmpty(lifnr)) {
            return;
        }
        BaseSupply supply = supplyService.getBySuplyCode(lifnr);
        if (supply == null) {
            BaseSupply supply1 = new BaseSupply();
            supply1.setSupplyNo(lifnr);
            supply1.setSupplyZhName(lifnrname);
            supplyService.save(supply1);
        }
        BaseGoodsSupply goodsSupply = goodsSupplyService.getUniqueGoodsSupply(warehouseCode, lifnr, materialCode);
        if (goodsSupply == null) {
            goodsSupply = new BaseGoodsSupply();
            goodsSupply.setMaterialCode(materialCode);
            goodsSupply.setMaterialName(materialName);
            goodsSupply.setWarehouseCode(warehouseCode);
            goodsSupply.setSupplyNo(lifnr);
            goodsSupply.setSupplierName(lifnrname);
            goodsSupply.setDmNum("1");
            goodsSupply.setEachDBoxNum("1");
            goodsSupply.setDmBoxNum("1");
            goodsSupply.setMianjianType(GOODS_JIANYAN_TYPE_MIANJIAN);
            goodsSupplyService.save(goodsSupply);
        }
    }

    @Override
    public  Result<?> generateInOut(LwDocument documentin) {
        LwDocument byId = lwDocumentService.getById(documentin.getId());
        String statusorder = byId.getStatusorder();
        if ("已下发".equals(statusorder)) {
            return Result.error("S019(03):无法进行重复下发");
        }
        if(!StringUtil.isEmpty(byId.getLoekz())){
            return Result.error("S019(04):已删除不允许下发");
        }
        String type = byId.getType();
        try{
            genOtherdoc(type,byId.getOrdercode());
        }catch (Exception e){
            e.printStackTrace();
        }

        byId.setStatusorder("已下发");
        List<LwDocumentItem> lwDocumentItems = lwDocumentItemService.selectByMainId(byId.getId());
        if(CollectionUtils.isEmpty(lwDocumentItems)){
            return Result.error("S019(05):行项目为空无法下发");
        }
        for (LwDocumentItem lwDocumentItem : lwDocumentItems) {
            if (StringUtil.isEmpty(lwDocumentItem.getMatnr())) {
                return Result.error("S019(06):物料号为空无法下发");
            }
            if (StringUtil.isEmpty(lwDocumentItem.getMaktx())) {
                return Result.error("S019(07):物料描述为空无法下发");
            }
            BaseGoods goods = wmsGoodsUtil.getGoods(lwDocumentItem.getMatnr());
            if (goods == null) {
                wmsGoodsUtil.execGetGoodsJob();
                return Result.error(String.format("S019(08):%s物料不存在无法下发,后台已启动自动获取SAP物料主数据，请等待2分钟，如果未获取成功，请手工在WMS中新建物料主数据",lwDocumentItem.getMatnr()));

            }else{
                if(!lwDocumentItem.getLmein().equals(goods.getBasicUnit())){
                    return Result.error(String.format("S019(09):此行物料(%s)单位为%s物料主数据单位为：%s",lwDocumentItem.getMatnr(),lwDocumentItem.getLmein(),goods.getBasicUnit()));
                }
            }
        }
        String factory = byId.getFactory();
        String lgort = byId.getLgort();

        try {
            LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgort);
            ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
            LoginUser login =(LoginUser) SecurityUtils.getSubject().getPrincipal();
            String s = lwWmsCheckUtil.checkwarehouseCodeauth(one.getWarehouseCode(), login,"");
            if(StringUtil.isNotEmpty(s)){
                return Result.error(s);
            }
         } catch (Exception e) {
        }

        if (type.contains(ReqTypeConstant.REQ_TYPE_FHD) || type.equals(ReqTypeConstant.REQ_TYPE_THD_STO)) {
            this.genImData(byId, lwDocumentItems);
        }
        if (type.contains(ReqTypeConstant.REQ_TYPE_CBTLD)
                || type.equals(ReqTypeConstant.REQ_TYPE_XSTH)) {
            for (LwDocumentItem item : lwDocumentItems) {
                if (StringUtil.isEmpty(item.getScft())) {
                    return Result.error(String.format("S019(10):箱规未维护，不能下发：%s,请在下发页面维护箱规后下发",item.getMatnr()));
                }
            }
            this.genImDataCom(byId, lwDocumentItems);
        }
        if (type.contains(ReqTypeConstant.REQ_TYPE_CGFH)) {
            this.genImDataCgd(byId, lwDocumentItems);
        }
        if (type.contains(ReqTypeConstant.REQ_TYPE_DJD) ||
                type.contains(ReqTypeConstant.REQ_TYPE_JDD)) {
            this.genStockFreeze(byId, lwDocumentItems);
        }
//||ReqTypeConstant.REQ_TYPE_TLD.equals(type)  不处理
        //第三方出库 采购退货  配料单  成本中心领料单 dsfcrk deliveryNotice
        if ("dsfcrk".equals(byId.getLfart())
                || type.contains(ReqTypeConstant.REQ_TYPE_CGTH)
                || type.contains(ReqTypeConstant.REQ_TYPE_PLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_TLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_SGTLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_CBLLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_BFD)
                || type.contains(ReqTypeConstant.REQ_TYPE_XSFH)
                || type.equals(REQ_TYPE_XSTH_STO)){
            this.genOmData(byId, lwDocumentItems);
        }

        lwDocumentService.updateById(byId);
        return Result.OK("调用成功");
    }

    public String genImDataCom(LwDocument document, List<LwDocumentItem> lwDocumentItems) {
        String ordercode = document.getOrdercode();
        String type = document.getType();
        List<BusiImInfo> busiImInfoList = new ArrayList<>();
        List<BusiImBox> boxes = new ArrayList<>();
        BusiIm busiImPage = new BusiIm();
        String lifnr = document.getLifnr();
        String lifnrname = document.getLifnrname();
        String lstel = document.getLstel();
        String factory = document.getFactory();
        String lgort = document.getLgort();
        String warehouseCode = "";
        try {
            LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgort);
            ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
            warehouseCode = one.getWarehouseCode();
        } catch (Exception e) {
        }
        if (StringUtils.isNotBlank(warehouseCode)) {
            busiImPage.setWarehouseCode(warehouseCode);
        } else {
            throw  new JeecgBootException(String.format("S019(11):%s:%s未启用仓储管理",factory,lgort));
        }

        String plandat = document.getPlandat();
        busiImPage.setImNo(ordercode);
        busiImPage.setOrderType(type);
        //订单类型
        busiImPage.setTypeoforder(document.getType());
        busiImPage.setSupplierCode(lifnr);
        busiImPage.setSupplierName(lifnrname);
        busiImPage.setCusNo("");
        busiImPage.setPlatformCode("");
        busiImPage.setIsYuyue(0);
        //预计到货时间
        try {
            busiImPage.setExpectTime(DateUtils.str2Date(plandat, DateUtils.datetimeFormat.get()));

        } catch (Exception e) {
            e.printStackTrace();

        }
        if (StringUtil.isEmpty(plandat)){
            busiImPage.setExpectTime(new Date());
        }
        busiImPage.setActTime(null);
        busiImPage.setDriver("");
        busiImPage.setDriverTel("");
        busiImPage.setCarNo("");
        busiImPage.setRemark("");
        busiImPage.setIsEmptyContainer(0);
        busiImPage.setPriority("0");
        busiImPage.setNeedTime(new Date());
        busiImPage.setStatus(TASK_DAYPLAN_STATUS_YWC);
        busiImPage.setShPlace(BUSI_IM_SHPLACE_GYS);
        busiImPage.setIsGenerate("1");
        busiImPage.setLinkType("");
        if (!CollectionUtils.isEmpty(lwDocumentItems)) {
            //通过srm发送的箱码表合并明细表 并  落地明细表
            Map<String, List<LwDocumentItem>> collect = null;
            if (type.equals("XSTH")) {
                collect = lwDocumentItems.stream().collect(Collectors.groupingBy(item -> item.getPosnr()));

            } else {
                collect = lwDocumentItems.stream().collect(Collectors.groupingBy(item -> item.getMatnr() + item.getLifnr()));

            }
            int i = 10;
            for (Map.Entry<String, List<LwDocumentItem>> mentry : collect.entrySet()) {

                List<LwDocumentItem> value1 = mentry.getValue();
                LwDocumentItem info = value1.get(0);
                String matnr = info.getMatnr();
                String maktx = info.getMaktx();
                String charg = info.getCharg();
                String procharg = info.getProcharg();
                String qrcode = info.getQrcode();
                String boxno = info.getBoxno();
                String lmein = info.getLmein();
                String ebeln = info.getEbeln();
                String ebelp = info.getEbelp();
                String binv = info.getBinv();
                String scft = info.getScft();//箱规

                String lineItemNo = null;
                lineItemNo = i + "";
                BigDecimal menge = value1.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);
                BusiImInfo busiImInfo = new BusiImInfo();
                busiImInfo.setMaterialCode(matnr);
                busiImInfo.setSupplierMaterialNumber(value1.get(0).getSupplierMaterialNumber());
                busiImInfo.setMaterialName(maktx);
                busiImInfo.setUnit(lmein);
                busiImInfo.setPlanNum(menge);
                busiImInfo.setActNum(menge);
                busiImInfo.setRemark("");
                busiImInfo.setBatchNo(charg);
//                    busiImInfo.setLineItemNo(ids);
                busiImInfo.setMianjianType("");
//                busiImInfo.setFxFlag("naru");
                busiImInfo.setIsSongjian(0);
                busiImInfo.setImNo(ordercode);
                busiImInfo.setSongjianNum(new BigDecimal("0"));
                busiImInfo.setSongjianBl(new BigDecimal("0"));
                busiImInfo.setSpecs("");
                busiImInfo.setBoxNum(new BigDecimal("0"));
                if (StringUtil.isNotEmpty(scft)) {
                    busiImInfo.setBoxNumUnit(new BigDecimal(scft));
                } else {
                    busiImInfo.setBoxNumUnit(new BigDecimal("100"));
                }
                busiImInfo.setAttr5(ordercode);
                busiImInfo.setBoxNo("");
                //状态
                busiImInfo.setStatus("");
                if (StringUtils.isBlank(lifnr)) {
                    lifnr = info.getLifnr();
                    lifnrname = info.getLifnrname();
                }
                busiImInfo.setSupplierCode(lifnr);
                busiImInfo.setSupplierName(lifnrname);
                busiImInfo.setImGoodsType(info.getPstyp());
                busiImInfo.setBinv(binv);
                busiImInfo.setProductionTime(DateUtils.date2Str(new Date(), DateUtils.date_sdf.get()));
                if (type.equals("XSTH")) {
                    busiImInfo.setLineItemNo(info.getPosnr());
                } else {
                    busiImInfo.setLineItemNo(lineItemNo);

                }
                busiImInfoList.add(busiImInfo);
                this.genSupGoods(lifnr, lifnrname, busiImPage.getWarehouseCode(), busiImInfo.getMaterialCode(), busiImInfo.getMaterialName());
            }
            lBusiImService.save(busiImPage);
            lBusiImInfoService.saveBatch(busiImInfoList);

            List<BusiImBox> list = busiImBoxService.generateBoxBiao1(busiImInfoList, busiImPage, "");
            for (BusiImBox busiImBox : list) {
                busiImBox.setFactory(factory);
                busiImBox.setLgort(lgort);
            }
            wmsBusiboxUtil.generateStockByBox(list, BUSI_STATUS_ONE, type,"");
        }
        return null;
    }

    @Override
    public synchronized Result<?> generateInOut(String orderCode) {
        LambdaQueryWrapper<LwDocument> lwDocumentLambdaQueryWrapper = new LambdaQueryWrapper<>();
        lwDocumentLambdaQueryWrapper.eq(LwDocument::getOrdercode, orderCode);
        LwDocument document = lwDocumentService.getOne(lwDocumentLambdaQueryWrapper);
        if (document == null) {
            return Result.error("S019(12):根据单号查询不到数据,保存不成功");
        }
        boolean isxiafa = false;
        List<DictModel> taskTypesap = sysDictService.queryDictItemsByCode("docxiafa");
        for (DictModel sysDict : taskTypesap) {
            if (document.getType().equals(sysDict.getValue())) {
                isxiafa = true;
                break;
            }
        }
        if (isxiafa) {
            return generateInOut(document);
        } else {
            return Result.OK("调用成功，但是需手工下发，如果需自动下发，请数据字典配置订单类型到docxiafa");
        }
    }

    private void genImDataCgd(LwDocument document, List<LwDocumentItem> lwDocumentItems) {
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
                busiImPage.setOrderType(document.getType());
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
                    String ordercode = document.getOrdercode();
                    BigDecimal sum = value1.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);

                    String scft = lwDocumentItem.getScft();//箱规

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
                    if (StringUtil.isNotEmpty(scft)) {
                        busiImInfo.setBoxNumUnit(new BigDecimal(scft));
                    } else {
                        busiImInfo.setBoxNumUnit(new BigDecimal("100"));
                    }
                    busiImInfo.setAttr5(ordercode);
                    busiImInfo.setProductionTime(DateUtils.date2Str(DateUtils.date_sdf.get()));
                    busiImInfo.setBatchNo(lwDocumentItem.getQuery02());
                    // TODO: 2022/4/25
                    busiImInfo.setBoxNo("");
                    //状态
                    busiImInfo.setStatus(TASK_DAYPLAN_STATUS_WWC);
                    //判断是否退货
//                    if(StringUtils.isNotBlank(byId.getIsReturn())){
//                        busiImInfo.setIsReturn(Integer.parseInt(byId.getIsReturn()));
//                    }
                    busiImInfo.setSupplierCode(lifnr);
                    busiImInfo.setSupplierName(lifnrname);
                    busiImInfo.setSupplierMaterialNumber(lwDocumentItem.getSupplierMaterialNumber());

                    if (StringUtil.isNotEmpty(lwDocumentItem.getSupplierMaterialNumber())) {
                        busiImInfo.setImGoodsType(lwDocumentItem.getPstyp() + lwDocumentItem.getSupplierMaterialNumber());

                    } else {
                        busiImInfo.setImGoodsType(lwDocumentItem.getPstyp());

                    }
                    busiImInfoList.add(busiImInfo);
                    this.genSupGoods(lifnr, lifnrname, warehouseCode, busiImInfo.getMaterialCode(), busiImInfo.getMaterialName());
                }
                busiImPage.setBusiImInfoList(busiImInfoList);
                BusiIm busiIm = new BusiIm();
                BeanUtils.copyProperties(busiImPage, busiIm);
                busiIm.setAttr1("gen");//根据采购订单生成的
                try {
                    lBusiImService.saveMain(busiIm, busiImInfoList);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 生成冻结单
     *
     * @param document
     * @param lwDocumentItems
     */
    private void genStockFreeze(LwDocument document, List<LwDocumentItem> lwDocumentItems) {
        String ordercode = document.getOrdercode();
        String reason = document.getReason();
        String factory = document.getFactory();
        String lgort = document.getLgort();
        String bedat = document.getBedat();
        String type = document.getType();
        LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
        confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
        if (StringUtil.isNotEmpty(lgort)) {
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgort);
        }
        List<ConfWhPick> list2 = confWhPickService.list(confWhPickLambdaQueryWrapper);
        List<String> warehouseCodelist = new ArrayList<>();
        if (!CollectionUtils.isEmpty(list2)) {
            for (ConfWhPick confWhPick : list2) {
                warehouseCodelist.add(confWhPick.getWarehouseCode());
            }
        }

        Map<String, List<LwDocumentItem>> listMap = lwDocumentItems.stream().collect(Collectors.groupingBy(item -> item.getMatnr() + item.getLifnr() + item.getWhltn() + item.getCharg()));
        List<BusiStockFreeze> freezes = new ArrayList<>();
        for (Map.Entry<String, List<LwDocumentItem>> entry : listMap.entrySet()) {
            List<LwDocumentItem> list = entry.getValue();
            LwDocumentItem documentItem = list.get(0);
            String materialCode = documentItem.getMatnr();
            String supply = documentItem.getLifnr();
            String binNo = documentItem.getWhltn();
            String charg = documentItem.getCharg();
            String stackNo = documentItem.getQrcode();//箱码
            if (type.contains(ReqTypeConstant.REQ_TYPE_DJD)) {
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                if (!CollectionUtils.isEmpty(warehouseCodelist)) {
                    qwStockWv.in(BusiStockWv::getWarehouseCode, warehouseCodelist);
                }
                qwStockWv.eq(BusiStockWv::getMaterialCode, materialCode);
                if (StringUtil.isNotEmpty(supply)) {
                    qwStockWv.eq(BusiStockWv::getSupplierCode, supply);
                }
                if (StringUtil.isNotEmpty(stackNo)) {
                    qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
                }
                if (StringUtil.isNotEmpty(binNo)) {
                    qwStockWv.eq(BusiStockWv::getStorageCode, binNo);
                }
                if (StringUtil.isNotEmpty(charg)) {
                    qwStockWv.and(q -> {
                        q.eq(BusiStockWv::getImBatchNo, charg).or().eq(BusiStockWv::getProduceBatchNo, charg);
                    });
                }
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                List<BusiStockWv> list1 = stockWvService.list(qwStockWv);
                for (BusiStockWv stockWv : list1) {
                    BusiStockFreeze freeze = new BusiStockFreeze();
                    BeanUtils.copyProperties(stockWv, freeze);
                    freeze.setActStatus(ACT_STATUS_SPZ);
                    freeze.setFreezeStatus("-1");
                    try {
                        wmsBuisUtil.changeStockFreezeStatus(stockWv.getStackNo(), freeze.getFreezeStatus());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    freeze.setRemark(reason);
                    freeze.setAttr1(ordercode);
                    freeze.setFreezeUser(document.getAenam());//质权人
                    freeze.setAttr2(BUSI_DEFAULT_STATUS_0);
                    freeze.setStocks(Lists.newArrayList());
                    freeze.setAttr8(document.getQuery09());
                    freezes.add(freeze);
                }
            }
            if (type.contains(ReqTypeConstant.REQ_TYPE_JDD)) {
                LambdaQueryWrapper<BusiStockFreeze> qwStockWv = new LambdaQueryWrapper<>();
                if (!CollectionUtils.isEmpty(warehouseCodelist)) {
                    qwStockWv.in(BusiStockFreeze::getWarehouseCode, warehouseCodelist);
                }
                qwStockWv.eq(BusiStockFreeze::getFreezeStatus, BUSI_DEFAULT_STATUS_0);
                qwStockWv.eq(BusiStockFreeze::getActStatus, ACT_STATUS_SPTG);
                qwStockWv.eq(BusiStockFreeze::getAttr2, BUSI_DEFAULT_STATUS_0);
                qwStockWv.eq(BusiStockFreeze::getMaterialCode, materialCode);
                if (StringUtil.isNotEmpty(supply)) {
                    qwStockWv.eq(BusiStockFreeze::getSupplierCode, supply);
                }
                if (StringUtil.isNotEmpty(binNo)) {
                    qwStockWv.eq(BusiStockFreeze::getStorageCode, binNo);
                }
                if (StringUtil.isNotEmpty(stackNo)) {
                    qwStockWv.eq(BusiStockFreeze::getStackNo, stackNo);
                }
                if (StringUtil.isNotEmpty(charg)) {
                    qwStockWv.and(q -> {
                        q.eq(BusiStockFreeze::getImBatchNo, charg).or().eq(BusiStockFreeze::getProduceBatchNo, charg);
                    });
                }
                List<BusiStockFreeze> list1 = stockFreezeService.list(qwStockWv);
                for (BusiStockFreeze stockFreeze : list1) {
                    stockFreeze.setAttr2(BUSI_DEFAULT_STATUS_1);
                    stockFreeze.setAttr3(ordercode);
                    stockFreeze.setAttr4(reason);
                    stockFreeze.setActStatus(ACT_STATUS_SPZ);
                    stockFreeze.setAttr9(document.getQuery09());

                }
                stockFreezeService.updateBatchById(list1);
            }
        }
        stockFreezeService.saveBatch(freezes);
    }

    private void genOtherdoc(String orderType,String OrderCode){
        HashMap<String, String> map =  new HashMap<>();
        map.put("query01",OrderCode);
        List<DictModel> dictItems = sysDictService.getDictItems(orderType+"_GEN");
        log.info("orderTyp+_GEN"+orderType+"_GEN");

        for (DictModel dictItem : dictItems) {
            String dicttext = dictItem.getText();
            log.info("dicttext"+dicttext);
            dataExchangeController.dataexchange(dicttext,map);
        }
    }
}
