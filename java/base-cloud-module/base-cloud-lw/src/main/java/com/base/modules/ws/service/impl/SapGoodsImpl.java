package com.base.modules.ws.service.impl;


import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoApiLog;
import com.base.common.util.StringUtil;
import com.base.modules.api.entity.SapGoodsItem;
import com.base.modules.api.entity.SapGoodsResponse;
import com.base.modules.feign.SysRemoteApi;
import com.base.modules.lwwms.document.entity.*;
import com.base.modules.lwwms.document.entity.vo.BusiOmPage;
import com.base.modules.lwwms.document.mapper.BusiOmInfoMapper;
import com.base.modules.lwwms.document.mapper.BusiWorkLogInfoMapper;
import com.base.modules.lwwms.document.service.*;
import com.base.modules.ws.service.SapGoodsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.jws.WebService;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Component

@WebService(serviceName = "WmsService", targetNamespace = "http://service.wms.com", endpointInterface = "com.base.modules.ws.service.SapGoodsService")
public class SapGoodsImpl implements SapGoodsService {

    @Autowired
    private SxBasegoodsService basegoodsService;

    @Autowired
    private IBusiOmService iBusiOmService;

    @Autowired
    private IBusiOmInfoService iBusiOmInfoService;

    @Autowired
    private IBusiReportService busiReportService;

    @Autowired
    private IBusiStockWvService iBusiStockWvService;

    @Autowired
    private IBusiTaskYikuHisService busiTaskYikuHisService;
    @Autowired
    private IBusiStockService iBusiStockService;

    @Autowired
    private BusiOmInfoMapper busiOmInfoMapper;

    @Autowired
    private BusiWorkLogInfoMapper busiWorkLogInfoMapper;

    @Autowired
    private IBaseGoodsSupplyService baseGoodsSupplyService;

    @Autowired
    private SysRemoteApi sysRemoteApi;

    @Autowired
    private IBusiTaskPandianService iBusiTaskPandianService;

    @Autowired
    private IBusiWorkLogInfoService iBusiWorkLogInfoService;

    /**
     * 接收sap物料主数据接口
     */
    @AutoApiLog(value = "DiItLog")
    public List<SapGoodsResponse> sapGoods001(List<SapGoodsItem> sapGoodsItems) {
        List<SapGoodsResponse> ret = new ArrayList<>();
        for (SapGoodsItem sapGoodsItem : sapGoodsItems) {
            String warehouseCode = "";
            if ("1".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMZ";
            } else if ("2".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMC";
            } else if ("3".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMP";
            }
            LambdaQueryWrapper<BaseGoods> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BaseGoods::getMaterialCode, sapGoodsItem.getMATNR());
            queryWrapper.eq(BaseGoods::getWarehouseCode, warehouseCode);
            BaseGoods baseGoods2 = basegoodsService.getOne(queryWrapper, false);
            if (baseGoods2 != null) {
                baseGoods2.setMsgId(sapGoodsItem.getMSGID());
                baseGoods2.setAttr1(sapGoodsItem.getITEM());
                baseGoods2.setAttr2(sapGoodsItem.getINTFID());
                baseGoods2.setGoodsType("1001");
                baseGoods2.setMaterialCode(sapGoodsItem.getMATNR());
                baseGoods2.setMaterialName(sapGoodsItem.getMAKTX());
                baseGoods2.setBasicUnit(sapGoodsItem.getMEINS());
                baseGoods2.setKhgw(sapGoodsItem.getBRGEW());
                baseGoods2.setKhnw(sapGoodsItem.getNTGEW());
                baseGoods2.setGewei(sapGoodsItem.getGEWEI());
                baseGoods2.setVolume(sapGoodsItem.getVOLUMe());
                baseGoods2.setVoleh(sapGoodsItem.getVOLEH());
                baseGoods2.setGroes(sapGoodsItem.getGROES());
                baseGoods2.setBoxQty(sapGoodsItem.getBOX_QTY());
                baseGoods2.setGoodsProperty(sapGoodsItem.getELPRO());


                baseGoods2.setWarehouseCode(warehouseCode);


                LambdaQueryWrapper<BaseGoodsSupply> baseGoodsSupplyQueryWrapper = new LambdaQueryWrapper<>();
                baseGoodsSupplyQueryWrapper.eq(BaseGoodsSupply::getMaterialCode, sapGoodsItem.getMATNR());
                BaseGoodsSupply baseGoodsSupply2 = baseGoodsSupplyService.getOne(baseGoodsSupplyQueryWrapper, false);
                BaseGoodsSupply baseGoodsSupply = new BaseGoodsSupply();
                baseGoodsSupply.setSupplyNo("SC0000001");
                baseGoodsSupply.setSupplierName("松下");
                baseGoodsSupply.setSupplyGoodsNo(sapGoodsItem.getMATNR());
                baseGoodsSupply.setWarehouseCode(warehouseCode);
                baseGoodsSupply.setMaterialCode(sapGoodsItem.getMATNR());
                baseGoodsSupply.setMaterialName(sapGoodsItem.getMAKTX());
                boolean basesupply = baseGoodsSupplyService.updateById(baseGoodsSupply);
                boolean isUpdateSuccess = basegoodsService.updateById(baseGoods2);
                if (isUpdateSuccess) {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("S");
                    sapGoodsResponse.setMESGE("物料主数据接收成功");
                    sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                } else {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("物料主数据接收失败");
                    sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                }
            } else {
                BaseGoods baseGoods = new BaseGoods();
                baseGoods.setMsgId(sapGoodsItem.getMSGID());
                baseGoods.setAttr1(sapGoodsItem.getITEM());
                baseGoods.setAttr2(sapGoodsItem.getINTFID());
                baseGoods.setGoodsType("1001");
                baseGoods.setMaterialCode(sapGoodsItem.getMATNR());
                baseGoods.setMaterialName(sapGoodsItem.getMAKTX());
                baseGoods.setBasicUnit(sapGoodsItem.getMEINS());
                baseGoods.setKhgw(sapGoodsItem.getBRGEW());
                baseGoods.setKhnw(sapGoodsItem.getNTGEW());
                baseGoods.setGewei(sapGoodsItem.getGEWEI());
                baseGoods.setVolume(sapGoodsItem.getVOLUMe());
                baseGoods.setVoleh(sapGoodsItem.getVOLEH());
                baseGoods.setGroes(sapGoodsItem.getGROES());
                baseGoods.setBoxQty(sapGoodsItem.getBOX_QTY());
                baseGoods.setGoodsProperty(sapGoodsItem.getELPRO());
                baseGoods.setWarehouseCode(warehouseCode);

                BaseGoodsSupply baseGoodsSupply = new BaseGoodsSupply();
                baseGoodsSupply.setSupplyNo("SC0000001");
                baseGoodsSupply.setSupplierName("松下");
                baseGoodsSupply.setSupplyGoodsNo(sapGoodsItem.getMATNR());
                baseGoodsSupply.setWarehouseCode(warehouseCode);
                baseGoodsSupply.setMaterialCode(sapGoodsItem.getMATNR());
                baseGoodsSupply.setMaterialName(sapGoodsItem.getMAKTX());
                boolean basesupply = baseGoodsSupplyService.save(baseGoodsSupply);
                boolean isSuccess = basegoodsService.save(baseGoods);
                if (isSuccess) {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("S");
                    sapGoodsResponse.setMESGE("物料主数据接收成功");
                    sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                } else {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("物料主数据接收失败");
                    sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                }
            }

        }

        return ret;
    }

    /**
     * 领用出库单数据
     */
    public List<SapGoodsResponse> sapIssue0015(List<SapGoodsItem> Tblips) {
        List<SapGoodsResponse> ret = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(Tblips)) {
            Map<String, List<SapGoodsItem>> listMap = Tblips.stream().collect(Collectors.groupingBy(item -> item.getINHALT() + "," + item.getVBELN()));
            for (Map.Entry<String, List<SapGoodsItem>> entry : listMap.entrySet()) {
                List<SapGoodsItem> value = entry.getValue();
                SapGoodsItem sapGoodsItem = value.get(0);
                LambdaQueryWrapper<BusiOm> BusiOmWrapper = new LambdaQueryWrapper<>();
                BusiOmWrapper.eq(BusiOm::getOmNo, sapGoodsItem.getZLYLNR());
                BusiOm one = iBusiOmService.getOne(BusiOmWrapper, false);
                if (one != null) {
                    LambdaQueryWrapper<BusiOmInfo> BusiOmWrappers = new LambdaQueryWrapper<>();
                    BusiOmWrappers.eq(BusiOmInfo::getOmNo, sapGoodsItem.getZLYLNR());
                    List<BusiOmInfo> list = iBusiOmInfoService.list(BusiOmWrappers);
                    if (CollectionUtil.isNotEmpty(value) && CollectionUtil.isNotEmpty(list)) {
                        for (SapGoodsItem item : value) {
                            for (BusiOmInfo busiOmInfo : list) {
                                if (busiOmInfo.getMaterialCode().equals(item.getMATNR()) && busiOmInfo.getLineItemNo().equals(item.getZEILE())) {
                                    if (busiOmInfo.getGenNum() == null ){
                                        busiOmInfo.setGenNum(new BigDecimal(0));
                                    }
                                    if (busiOmInfo.getGenNum().compareTo(item.getLFIMG()) > 0) {
                                        // 新交货单数量小于生成数量
                                        SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                                        sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                                        sapGoodsResponse.setMSGTY("E");
                                        sapGoodsResponse.setMESGE("交货单保存失败,交货单数量大于已经生成的任务数量，请先取消WMS任务");
                                        sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                                        ret.add(sapGoodsResponse);
                                        // TODO: 2024/4/9 发送系统消息
                                        return ret; // 保存失败，立即返回，不进行后续操作
                                    }
                                }
                            }
                        }
                    } else {
                        // 新交货单数量小于生成数量
                        SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                        sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                        sapGoodsResponse.setMSGTY("E");
                        sapGoodsResponse.setMESGE("领用单保存失败,明细不存在");
                        sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                        ret.add(sapGoodsResponse);
                        // TODO: 2024/4/9 发送系统消息
                        return ret; // 保存失败，立即返回，不进行后续操作
                    }

                }

            }
//检查结束
            for (Map.Entry<String, List<SapGoodsItem>> entry : listMap.entrySet()) {

                BusiOm busiOm = new BusiOm();
                List<BusiOmInfo> busiOmInfos = new ArrayList<>();

                List<SapGoodsItem> value = entry.getValue();
                SapGoodsItem sapGoodsItem = value.get(0);
                String str = "";
                LambdaQueryWrapper<BusiOm> BusiOmWrapper = new LambdaQueryWrapper<>();
                BusiOmWrapper.eq(BusiOm::getOmNo, sapGoodsItem.getZLYLNR());
                BusiOm one = iBusiOmService.getOne(BusiOmWrapper, false);
                List<BusiOmInfo> list = new ArrayList<>();
                if (one != null) {
                    str = one.getPlanNo();

                    busiOm.setNumberOfPrepackages(one.getNumberOfPrepackages());

                    LambdaQueryWrapper<BusiOmInfo> BusiOmWrappers = new LambdaQueryWrapper<>();
                    BusiOmWrappers.eq(BusiOmInfo::getOmNo, sapGoodsItem.getZLYLNR());
                    list = iBusiOmInfoService.list(BusiOmWrappers);
                    // 删除旧交货单
                    iBusiOmService.delBatchMain(one.getId());
                    if (CollectionUtil.isNotEmpty(list)) {
                        List<String> ids = new ArrayList<>();
                        for (BusiOmInfo item : list) {
                            ids.add(item.getId());
                        }
                        iBusiOmInfoService.removeByIds(ids);

                    }
                }

                for (SapGoodsItem item : value) {
                    BusiOmInfo busiOmInfo1 = new BusiOmInfo();
                    busiOmInfo1.setMgsId(item.getMSGID());
                    busiOmInfo1.setNtfId(item.getINTFID());
                    busiOmInfo1.setLineItemNo(item.getZEILE());
                    busiOmInfo1.setMaterialCode(item.getMATNR());
                    busiOmInfo1.setMaterialName(item.getMATNR());
                    busiOmInfo1.setPlanNum(item.getLFIMG());
                    busiOmInfo1.setImGoodsType(item.getLGORT());
//                        busiOmInfo1.setOmNo(item.getVBELN());
                    busiOmInfo1.setIsGenerate("1");
                    busiOmInfo1.setIsDel(0);
                    busiOmInfo1.setIsReverse(0);
                    busiOmInfo1.setStatus("未完成");
                    if (CollectionUtil.isNotEmpty(list)) {
                        for (BusiOmInfo busiOmInfo : list) {
                            if (busiOmInfo.getMaterialCode().equals(item.getMATNR()) && busiOmInfo.getLineItemNo().equals(item.getZEILE())) {
                                if (busiOmInfo.getGenNum() == null ){
                                    busiOmInfo.setGenNum(new BigDecimal(0));
                                }
                                if (busiOmInfo.getGenNum().compareTo(item.getLFIMG()) == 0) {
                                    busiOmInfo1.setStatus("已完成");
                                } else {
                                    busiOmInfo1.setStatus("未完成");
                                }
                                busiOmInfo1.setGenNum(busiOmInfo.getGenNum());
                                busiOmInfo1.setCompleteNum(busiOmInfo.getCompleteNum());
                            }
                        }
                    }

                    busiOmInfos.add(busiOmInfo1);
                }

                // 添加主表
                busiOm.setMgsId(sapGoodsItem.getMSGID());
                busiOm.setNtfId(sapGoodsItem.getINTFID());
                busiOm.setOmType("DBCK");
                busiOm.setIsGenerate("0");
                busiOm.setPriority("0");
                String dateString = sapGoodsItem.getERDAT() + " " + sapGoodsItem.getERZET();
                String dateString1 = sapGoodsItem.getWADAT_IST();
                String pattern = "yyyyMMdd HH:mm:ss";
                String pattern1 = "yyyyMMdd";
                SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
                SimpleDateFormat dateFormat1 = new SimpleDateFormat(pattern1);
                try {
                    Date date = dateFormat.parse(dateString);
                    Date date1 = dateFormat1.parse(dateString1);
                    busiOm.setCreateTime(date);
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(date1);
                    calendar.set(Calendar.HOUR_OF_DAY, 0);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                    date1 = calendar.getTime();
                    busiOm.setPlanTime(date1);
                    System.out.println("时间" + date1);
                    // 将解析后的 Date 对象设置给 busiOm 对象的 createTime 属性
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                System.out.println(sapGoodsItem.getVBELN());
//                String omnos = sapGoodsItem.getVBELN().substring(0, 8);
                busiOm.setOmNo(sapGoodsItem.getZLYLNR());
                busiOm.setPlanNo(sapGoodsItem.getZLYLNR());
                busiOm.setRemark(sapGoodsItem.getXBLNR()); //捆包要求
                busiOm.setCaseMark(sapGoodsItem.getCASEMARK()); //CaseMark
                busiOm.setTraId(sapGoodsItem.getTRAID()); //每板限重
                busiOm.setSupplierCode(sapGoodsItem.getKUNNR()); //售达方
                busiOm.setStatus("已完成");
                String WhNo = "";
                if ("1".equals(sapGoodsItem.getZDEPT())) {
                    WhNo = "PMZ";
                } else if ("2".equals(sapGoodsItem.getZDEPT())) {
                    WhNo = "PMC";
                } else if ("3".equals(sapGoodsItem.getZDEPT())) {
                    WhNo = "PMP";
                }
                busiOm.setWarehouseCode(WhNo);
                // 判断子表是否全部已完成  全部已完成的话主表也要是已完成
                for (BusiOmInfo busiOmInfo : busiOmInfos) {
                    if (busiOmInfo.getStatus().equals("未完成")) {
                        busiOm.setStatus("未完成");

                    }
                }
                BusiOmPage page = new BusiOmPage();
                BeanUtils.copyProperties(busiOm, page);
                page.setBusiOmInfoList(busiOmInfos);
                System.out.println(JSON.toJSONString(page));
                Result<?> result = sysRemoteApi.addAndInfo(page);
                System.out.println(JSON.toJSONString(result));
                Integer code = result.getCode();
                if (code != 200) {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("领用单保存失败");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                    return ret; // 保存失败，立即返回，不进行后续操作
                }
                if (StringUtil.isNotEmpty(str)) {
                    ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
                    apiPDPostPage.setQuery02(str);
                    apiPDPostPage.setQuery03(sapGoodsItem.getINHALT());
                    apiPDPostPage.setQuery04(sapGoodsItem.getVBELN());
                    if (!str.equals(sapGoodsItem.getINHALT())) {
                        Result<?> UpdataTaskrw = sysRemoteApi.UpdataTaskrw(apiPDPostPage);
                        log.info("修改任务" + JSON.toJSONString(UpdataTaskrw));
                    }
                }
                if (code == 200) {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("S");
                    sapGoodsResponse.setMESGE("领用单数据接收成功");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                } else {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("领用单保存失败");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                }
            }
        }
        return ret;
    }

    @Override
    public List<SapGoodsResponse> SapGoods_001(List<SapGoodsItem> sapGoodsItemList) {
        return sapGoods001(sapGoodsItemList);
    }

    @Override
    public List<SapGoodsResponse> SapIssue_0015(List<SapGoodsItem> Tblips) {
        return sapIssue0015(Tblips);
    }

    @Override
    public List<SapGoodsResponse> SapShipping_0017(List<SapGoodsItem> SapShippingItemList) {
        return sapShipping0017(SapShippingItemList);
    }

    @Override
    public List<SapGoodsResponse> SapMachineSt_0014(List<SapGoodsItem> SapMachineStItemList) {
        return sapMachineSt0014(SapMachineStItemList);
    }

    @Override
    public List<SapGoodsResponse> SapFinancial_0012(List<SapGoodsItem> SapFinancialItemList) {
        return sapFinancial0012(SapFinancialItemList);
    }

    @Override
    public List<SapGoodsResponse> SapDelivery_006(List<SapGoodsItem> TbLips, List<SapGoodsItem> TbPacking) {
        return sapDelivery006(TbLips, TbPacking);
    }

    @Override
    public List<SapGoodsResponse> Sapjiaohuo_0010(List<SapGoodsItem> tbheader, List<SapGoodsItem> tbitem) {
        return sapjiaohuo0010(tbheader, tbitem);
    }

    @Override
    public List<SapGoodsResponse> SapFinancial_0019(List<SapGoodsItem> SapFSNno) {
        return sapFinancial0019(SapFSNno);
    }

    /**
     * 出荷效率化数据
     */
    public List<SapGoodsResponse> sapShipping0017(List<SapGoodsItem> sapGoodsItems) {
        List<SapGoodsResponse> ret = new ArrayList<>();
        for (SapGoodsItem sapGoodsItem : sapGoodsItems) {
            BusiReport busiReport = new BusiReport();
            busiReport.setMsgid(sapGoodsItem.getMSGID());
            busiReport.setItem(sapGoodsItem.getITEM());
            busiReport.setIntfid(sapGoodsItem.getINTFID());
            busiReport.setMatnr(sapGoodsItem.getMATNR());
            busiReport.setSpart(sapGoodsItem.getSPART());
            busiReport.setKwmeng(sapGoodsItem.getKWMENG());
            String warehouseCode = "";
            if ("1".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMZ";
            } else if ("2".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMC";
            } else if ("3".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMP";
            }
            busiReport.setZdept(warehouseCode);
            boolean isSuccess = busiReportService.save(busiReport);
            if (isSuccess) {
                SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                sapGoodsResponse.setMSGTY("S");
                sapGoodsResponse.setMESGE("出荷效率化数据 接收成功");
                sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                ret.add(sapGoodsResponse);
            }
        }
        return ret;
    }


    /**
     * 机种库存数据
     */
    public List<SapGoodsResponse> sapMachineSt0014(List<SapGoodsItem> sapGoodsItems) {
        List<SapGoodsResponse> ret = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (SapGoodsItem sapGoodsItem : sapGoodsItems) {
            BusiStockWv busiStockWv = new BusiStockWv();
            busiStockWv.setMaterialCode(sapGoodsItem.getMATNR());
            busiStockWv.setStorageCode(sapGoodsItem.getLGORT());
            String usertype = "";
            if ("1".equals(sapGoodsItem.getZDEPT())) {
                usertype = "1003";
            } else if ("2".equals(sapGoodsItem.getZDEPT())) {
                usertype = "1001";
            } else if ("3".equals(sapGoodsItem.getZDEPT())) {
                usertype = "1002";
            }
            busiStockWv.setWarehouseCode(usertype);
            Result<?> result = sysRemoteApi.getStockWvListPage(sapGoodsItem.getMATNR(), null, null, null, "100", busiStockWv.getWarehouseCode(), null, sapGoodsItem.getLGORT(), busiStockWv.getWarehouseCode());
            log.info("调用传递的数据result:"+JSON.toJSONString(result));
            if (result.getCode() == 200) {
                Object result1 = result.getResult();
                log.info("调用传递的数据result1:"+JSON.toJSONString(result1));
                String s = JSON.toJSONString(result1);
                log.info("调用传递的数据s:"+JSON.toJSONString(s));
                JSONObject jsonObject = JSON.parseObject(s);
                log.info("调用传递的数据jsonObject:"+JSON.toJSONString(jsonObject));
                JSONArray recordsArray = jsonObject.getJSONArray("records");
                log.info("调用传递的数据recordsArray:"+JSON.toJSONString(recordsArray));
                List<BusiStockWv> busiStockWvs = JSONArray.parseArray(recordsArray.toJSONString(), BusiStockWv.class);
                log.info("调用传递的数据busiStockWvs:"+JSON.toJSONString(busiStockWvs));

                if (!busiStockWvs.isEmpty()) {
                    List<SapGoodsResponse> SapGoodsResponseList = new ArrayList<>();
                    Map<String, List<BusiStockWv>> listMap = busiStockWvs.stream().collect(Collectors.groupingBy(item -> item.getUseType() + item.getMaterialCode()));
                    for (Map.Entry<String, List<BusiStockWv>> entry : listMap.entrySet()) {
                        String key = entry.getKey(); //
                        List<BusiStockWv> value = entry.getValue();
                        BusiStockWv busiStockWv1 = value.get(0);
                    }
                    for (BusiStockWv stockWv : busiStockWvs) {
                        SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                        sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                        sapGoodsResponse.setMSGTY("S");
                        sapGoodsResponse.setMESGE("机种库存数据发送成功");
                        sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                        if (StringUtils.isNotEmpty(stockWv.getFreezeStatus()) && stockWv.getFreezeStatus().equals("1")){
                            sapGoodsResponse.setFEFLAG("X");
                        }
                        sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                        sapGoodsResponse.setLGORT(stockWv.getUseType());
                        sapGoodsResponse.setMENGE(stockWv.getStockNum());// 数量
                        sapGoodsResponse.setMATNR(stockWv.getMaterialCode()); // 物料
                        sapGoodsResponse.setZDEPT(sapGoodsResponse.getZDEPT());
                        sapGoodsResponse.setVBELN(stockWv.getRemark()); //交货单
                        sapGoodsResponse.setPOSNR(stockWv.getBinv()); //交货单行项目
                        SapGoodsResponseList.add(sapGoodsResponse);
                        ret.add(sapGoodsResponse);
                        log.info("调用传递的数据"+JSON.toJSONString(sapGoodsResponse));
                    }
                    successCount += busiStockWvs.size();
                } else {
                    failureCount++;
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMESGE("机种库存数据发送失败,未找到对应库存");
                    sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    sapGoodsResponse.setLGORT("");
                    sapGoodsResponse.setMATNR(sapGoodsItem.getMATNR()); // 物料
                    sapGoodsResponse.setZDEPT(sapGoodsItem.getZDEPT());
                    ret.add(sapGoodsResponse);
                }
            } else {
                failureCount++;
                SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                sapGoodsResponse.setMSGTY("E");
                sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                sapGoodsResponse.setMESGE("机种库存数据发送失败,未查询到库存数据");
                sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                sapGoodsResponse.setLGORT("");
                sapGoodsResponse.setMATNR(sapGoodsItem.getMATNR()); // 物料
                sapGoodsResponse.setZDEPT(sapGoodsItem.getZDEPT());
                ret.add(sapGoodsResponse);
            }
        }

        return ret;
    }

    public List<SapGoodsResponse> sapFinancial0012(List<SapGoodsItem> sapGoodsItems) {
        List<SapGoodsResponse> ret = new ArrayList<>();
        for (SapGoodsItem sapGoodsItem : sapGoodsItems) {
            String warehouseCode = "";
            if ("1".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMZ";
            } else if ("2".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMC";
            } else if ("3".equals(sapGoodsItem.getZDEPT())) {
                warehouseCode = "PMP";
            }
            BusiTaskPandian busiTaskPandian = new BusiTaskPandian();
            busiTaskPandian.setTaskNo(sapGoodsItem.getIBLNR());// 盘点凭证号
            busiTaskPandian.setImBatchNo(sapGoodsItem.getGJAHR());// 会计年度
            busiTaskPandian.setLineItemNo(sapGoodsItem.getZEILI());// 盘点凭证行号
            busiTaskPandian.setApproUser(sapGoodsItem.getBLDAT());// 凭证日期
            busiTaskPandian.setMaterialCode(sapGoodsItem.getMATNR());// 机种号
            busiTaskPandian.setUseType(sapGoodsItem.getLGORT());// 盘点库位
            busiTaskPandian.setTaskStatus("ywc");// 盘点库位
            busiTaskPandian.setWarehouseCode(warehouseCode);// 部门
            boolean save = iBusiTaskPandianService.save(busiTaskPandian);
            if (save) {
                SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                sapGoodsResponse.setMSGTY("S");
                sapGoodsResponse.setMESGE("盘点凭证数据接收成功");
                sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                ret.add(sapGoodsResponse);
            } else {
                SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                sapGoodsResponse.setMSGTY("E");
                sapGoodsResponse.setMESGE("盘点凭证数据接收失败");
                sapGoodsResponse.setITEM(sapGoodsItem.getITEM());
                sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                ret.add(sapGoodsResponse);
            }
        }
        return ret;
    }


    public List<SapGoodsResponse> sapDelivery006(List<SapGoodsItem> TbLips, List<SapGoodsItem> TbPacking) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {

        }
        List<SapGoodsResponse> ret = new ArrayList<>();
        boolean saved = false; // 标记是否有保存成功的记录
        if (CollectionUtil.isNotEmpty(TbLips)) {
            Map<String, List<SapGoodsItem>> listMap = TbLips.stream().collect(Collectors.groupingBy(item -> item.getINHALT() + "," + item.getVBELN()));
            for (Map.Entry<String, List<SapGoodsItem>> entry : listMap.entrySet()) {


                List<SapGoodsItem> value = entry.getValue();
                SapGoodsItem sapGoodsItem = value.get(0);

                LambdaQueryWrapper<BusiOm> BusiOmWrapper = new LambdaQueryWrapper<>();
                BusiOmWrapper.eq(BusiOm::getOmNo, sapGoodsItem.getVBELN());
                BusiOm one = iBusiOmService.getOne(BusiOmWrapper, false);
                if (one != null) {
                    LambdaQueryWrapper<BusiOmInfo> BusiOmWrappers = new LambdaQueryWrapper<>();
                    BusiOmWrappers.eq(BusiOmInfo::getOmNo, sapGoodsItem.getVBELN());
                    List<BusiOmInfo> list = iBusiOmInfoService.list(BusiOmWrappers);
                    if (CollectionUtil.isNotEmpty(value) && CollectionUtil.isNotEmpty(list)) {
                        for (SapGoodsItem item : value) {
                            for (BusiOmInfo busiOmInfo : list) {
                                if (busiOmInfo.getMaterialCode().equals(item.getMATNR()) && busiOmInfo.getLineItemNo().equals(item.getPOSNR())) {
                                    if (busiOmInfo.getGenNum() == null ){
                                        busiOmInfo.setGenNum(new BigDecimal(0));
                                    }
                                    if (busiOmInfo.getGenNum().compareTo(item.getLFIMG()) > 0) {
                                        // 新交货单数量小于生成数量
                                        SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                                        sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                                        sapGoodsResponse.setMSGTY("E");
                                        sapGoodsResponse.setMESGE("交货单保存失败,交货单数量大于已经生成的任务数量，请先取消WMS任务");
                                        sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                                        ret.add(sapGoodsResponse);
                                        StringBuilder sb = new StringBuilder();
                                        // TODO: 2024/4/9 发送系统消息
                                        ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
                                        apiPDPostPage.setQuery01(sapGoodsItem.getVBELN());
                                        apiPDPostPage.setQuery02("物流对交货单:"+sapGoodsItem.getVBELN()+"进行了更改:"+"请先取消WMS:"+sapGoodsItem.getVBELN()+"该交货单的全部在线任务");
                                        Result<?> result = sysRemoteApi.wodexiaoxi(apiPDPostPage);
                                        return ret; // 保存失败，立即返回，不进行后续操作
                                    }
                                }
                            }
                        }
                    } else {
                        // 新交货单数量小于生成数量
                        SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                        sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                        sapGoodsResponse.setMSGTY("E");
                        sapGoodsResponse.setMESGE("交货单保存失败,明细不存在");
                        sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                        ret.add(sapGoodsResponse);
                        ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
                        apiPDPostPage.setQuery01(sapGoodsItem.getVBELN());
                        apiPDPostPage.setQuery02("新交货单数量小于生成数量:"+sapGoodsItem.getVBELN()+"进行了更改,"+"请先取消WMS:"+sapGoodsItem.getVBELN()+"重新推送!");
                        Result<?> result = sysRemoteApi.wodexiaoxi(apiPDPostPage);
                        // TODO: 2024/4/9 发送系统消息
                        return ret; // 保存失败，立即返回，不进行后续操作
                    }

                }

            }
//检查结束
            for (Map.Entry<String, List<SapGoodsItem>> entry : listMap.entrySet()) {
                BusiOm busiOm = new BusiOm();
                List<BusiOmInfo> busiOmInfos = new ArrayList<>();

                List<SapGoodsItem> value = entry.getValue();
                SapGoodsItem sapGoodsItem = value.get(0);
                String str = "";
                LambdaQueryWrapper<BusiOm> BusiOmWrapper = new LambdaQueryWrapper<>();
                BusiOmWrapper.eq(BusiOm::getOmNo, sapGoodsItem.getVBELN());
                BusiOm one = iBusiOmService.getOne(BusiOmWrapper, false);
                List<BusiOmInfo> list = new ArrayList<>();
                if (one != null) {
                    str = one.getPlanNo();

                    busiOm.setNumberOfPrepackages(one.getNumberOfPrepackages());

                    LambdaQueryWrapper<BusiOmInfo> BusiOmWrappers = new LambdaQueryWrapper<>();
                    BusiOmWrappers.eq(BusiOmInfo::getOmNo, sapGoodsItem.getVBELN());
                    list = iBusiOmInfoService.list(BusiOmWrappers);
                    // 删除旧交货单
                    iBusiOmService.delBatchMain(one.getId());
                    if (CollectionUtil.isNotEmpty(list)) {
                        List<String> ids = new ArrayList<>();
                        for (BusiOmInfo item : list) {
                            ids.add(item.getId());
                        }
                        iBusiOmInfoService.removeByIds(ids);

                    }
                }

                for (SapGoodsItem item : value) {
                    BusiOmInfo busiOmInfo1 = new BusiOmInfo();
                    busiOmInfo1.setMgsId(item.getMSGID());
                    busiOmInfo1.setAttr2(sapGoodsItem.getBSTKD());
                    busiOmInfo1.setAttr3(sapGoodsItem.getVGBEL());
                    busiOmInfo1.setAttr4(sapGoodsItem.getVGPOS());
                    busiOmInfo1.setNtfId(item.getINTFID());
                    busiOmInfo1.setLineItemNo(item.getPOSNR());
                    busiOmInfo1.setMaterialCode(item.getMATNR());
                    busiOmInfo1.setMaterialName(item.getMATNR());
                    busiOmInfo1.setPlanNum(item.getLFIMG());
                    busiOmInfo1.setImGoodsType(item.getLGORT());
//                        busiOmInfo1.setOmNo(item.getVBELN());
                    busiOmInfo1.setIsGenerate("1");
                    busiOmInfo1.setIsDel(0);
                    busiOmInfo1.setIsReverse(0);
                    busiOmInfo1.setStatus("未完成");

                    if (CollectionUtil.isNotEmpty(list)) {
                        for (BusiOmInfo busiOmInfo : list) {
                            if (busiOmInfo.getMaterialCode().equals(item.getMATNR()) && busiOmInfo.getLineItemNo().equals(item.getPOSNR())) {
                                if (busiOmInfo.getGenNum() == null ){
                                    busiOmInfo.setGenNum(new BigDecimal(0));
                                }
                                if (busiOmInfo.getGenNum().compareTo(item.getLFIMG()) == 0) {
                                    busiOmInfo1.setStatus("已完成");
                                } else {
                                    busiOmInfo1.setStatus("未完成");
                                }
                                busiOmInfo1.setGenNum(busiOmInfo.getGenNum());
                                busiOmInfo1.setCompleteNum(busiOmInfo.getCompleteNum());
                            }
                        }
                    }

                    busiOmInfos.add(busiOmInfo1);
                }

                // 添加主表
                busiOm.setMgsId(sapGoodsItem.getMSGID());
                busiOm.setNtfId(sapGoodsItem.getINTFID());
                busiOm.setOmType("DBCK2B");
                busiOm.setIsGenerate("0");
                busiOm.setPriority("0");
                String dateString = sapGoodsItem.getERDAT() + " " + sapGoodsItem.getERZET();
                String dateString1 = sapGoodsItem.getWADAT_IST();
                String pattern = "yyyyMMdd HH:mm:ss";
                String pattern1 = "yyyyMMdd";
                SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
                SimpleDateFormat dateFormat1 = new SimpleDateFormat(pattern1);
                try {
                    Date date = dateFormat.parse(dateString);
                    Date date1 = dateFormat1.parse(dateString1);
                    busiOm.setCreateTime(date);
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(date1);
                    calendar.set(Calendar.HOUR_OF_DAY, 0);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                    date1 = calendar.getTime();
                    busiOm.setPlanTime(date1);
                    System.out.println("时间" + date1);
                    // 将解析后的 Date 对象设置给 busiOm 对象的 createTime 属性
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                System.out.println(sapGoodsItem.getVBELN());
                String omnos = sapGoodsItem.getVBELN().substring(0, 8);
                busiOm.setOmNo(omnos);
                busiOm.setPlanNo(sapGoodsItem.getINHALT());
                busiOm.setRemark(sapGoodsItem.getHUREMARK()); //捆包要求
                busiOm.setCaseMark(sapGoodsItem.getCASEMARK()); //CaseMark
                busiOm.setTraId(sapGoodsItem.getTRAID()); //每板限重
                busiOm.setSupplierCode(sapGoodsItem.getKUNNR()); //售达方
                busiOm.setStatus("已完成");
                String WhNo = "";
                if ("1".equals(sapGoodsItem.getZDEPT())) {
                    WhNo = "PMZ";
                } else if ("2".equals(sapGoodsItem.getZDEPT())) {
                    WhNo = "PMC";
                } else if ("3".equals(sapGoodsItem.getZDEPT())) {
                    WhNo = "PMP";
                }
                busiOm.setWarehouseCode(WhNo);
                // 判断子表是否全部已完成  全部已完成的话主表也要是已完成
                for (BusiOmInfo busiOmInfo : busiOmInfos) {
                    if (busiOmInfo.getStatus().equals("未完成")) {
                        busiOm.setStatus("未完成");

                    }
                }

                BusiOmPage page = new BusiOmPage();
                BeanUtils.copyProperties(busiOm, page);
                page.setBusiOmInfoList(busiOmInfos);
                System.out.println(JSON.toJSONString(page));
                Result<?> result = sysRemoteApi.addAndInfo(page);
                System.out.println(JSON.toJSONString(result));
                Integer code = result.getCode();
                if (code != 200) {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("交货单保存失败");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                    return ret; // 保存失败，立即返回，不进行后续操作
                }
                if (StringUtil.isNotEmpty(str)) {
                    ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
                    apiPDPostPage.setQuery02(str);
                    apiPDPostPage.setQuery03(sapGoodsItem.getINHALT());
                    apiPDPostPage.setQuery04(sapGoodsItem.getVBELN());
                    if (!str.equals(sapGoodsItem.getINHALT())) {
                        Result<?> UpdataTaskrw = sysRemoteApi.UpdataTaskrw(apiPDPostPage);
                        log.info("修改任务" + JSON.toJSONString(UpdataTaskrw));
                    }
                }
                if (code == 200) {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("S");
                    sapGoodsResponse.setMESGE("交货单出货数据接收成功");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                } else {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("交货单保存失败");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                }
            }
            for (Map.Entry<String, List<SapGoodsItem>> entry : listMap.entrySet()) {
                List<SapGoodsItem> value = entry.getValue();
                for (SapGoodsItem sapGoodsItem : value) {
                    if (StringUtils.isNotBlank(sapGoodsItem.getDELFLAG()) && "X".equals(sapGoodsItem.getDELFLAG())) {
                            busiOmInfoMapper.deleteOmInfos(sapGoodsItem.getVBELN(),sapGoodsItem.getPOSNR());
                    }
                }
                SapGoodsItem sapGoodsItem = value.get(0);
                LambdaQueryWrapper<BusiOmInfo> busiOmInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                busiOmInfoLambdaQueryWrapper.eq(BusiOmInfo::getOmNo, sapGoodsItem.getVBELN());
                List<BusiOmInfo> list = iBusiOmInfoService.list(busiOmInfoLambdaQueryWrapper);
                if(CollectionUtil.isEmpty(list)){
                    boolean b = busiOmInfoMapper.deleteOm(sapGoodsItem.getVBELN());
                    if(b){
                        ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
                        apiPDPostPage.setQuery01(sapGoodsItem.getVBELN());
                        apiPDPostPage.setQuery02("该交货单已在sap删除:"+sapGoodsItem.getVBELN()+"请将WMS任务进行取消或者退回！");
                        Result<?> result = sysRemoteApi.wodexiaoxi(apiPDPostPage);
                    }
                }
            }
        }

        // 添加物流捆包数据
        if (CollectionUtil.isNotEmpty(TbPacking)) {

            Map<String, List<SapGoodsItem>> listMap = TbPacking.stream().collect(Collectors.groupingBy(item -> item.getVBELN()));
            for (Map.Entry<String, List<SapGoodsItem>> entry : listMap.entrySet()) {
                busiWorkLogInfoMapper.deletelogInfo(entry.getKey());
            }
            List<BusiWorkLogInfo> BusiWorkLogInfoList = new ArrayList<>();
            for (SapGoodsItem sapGoodsItem : TbPacking) {
                BusiWorkLogInfo busiWorkLogInfo = new BusiWorkLogInfo();
                busiWorkLogInfo.setWorkNo(sapGoodsItem.getVBELN()); // 交货单
                busiWorkLogInfo.setWorkSeq(sapGoodsItem.getEXDIV2()); // CASE NO
                busiWorkLogInfo.setMaterialName(sapGoodsItem.getMATNR()); // 机种号
                busiWorkLogInfo.setQuery11(sapGoodsItem.getMATNR1()); // 包材1
                busiWorkLogInfo.setQuery12(sapGoodsItem.getMATNR2()); // 包材2
                busiWorkLogInfo.setMacNo(sapGoodsItem.getPOSNR()); // 行项目
                try {
                    busiWorkLogInfo.setQuery19(String.valueOf(sapGoodsItem.getMENGE())); // 数量
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (!"X".equals(sapGoodsItem.getDELFLAG())) {
                    BusiWorkLogInfoList.add(busiWorkLogInfo);
                }
            }
            if (CollectionUtil.isNotEmpty(BusiWorkLogInfoList)) {
                iBusiWorkLogInfoService.saveBatch(BusiWorkLogInfoList);
            }
        }
        return ret;
    }


    /**
     * 机种转库（SAP->WMS）
     *
     * @param tbheader
     * @param tbitem
     * @return
     */
    public List<SapGoodsResponse> sapjiaohuo0010(List<SapGoodsItem> tbheader, List<SapGoodsItem> tbitem) {
        List<SapGoodsResponse> ret = new ArrayList<>();
        BusiStockWv busiStockWv = new BusiStockWv();
        for (SapGoodsItem sapGoodsItem2 : tbheader) {
            String usertype = "";
            if ("1".equals(sapGoodsItem2.getZDEPT())) {
                usertype = "PMZ";
            } else if ("2".equals(sapGoodsItem2.getZDEPT())) {
                usertype = "PMC";
            } else if ("3".equals(sapGoodsItem2.getZDEPT())) {
                usertype = "PMP";
            }
            busiStockWv.setWarehouseCode(usertype);
        }
        List<SapGoodsItem> tbitemnew = new ArrayList<>();
        if (!busiStockWv.getWarehouseCode().equals("PMZ")) {
            for (SapGoodsItem sapGoodsItem : tbitem) {
                //根据传递的参数进行查询如果传过来的数量满足当前库存数量直接插入正负库存
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getMaterialCode, sapGoodsItem.getMATNR());
                qwStockWv.eq(BusiStockWv::getWarehouseCode, busiStockWv.getWarehouseCode());
                qwStockWv.eq(BusiStockWv::getUseType, sapGoodsItem.getSTGE_LOC());
                qwStockWv.isNotNull(BusiStockWv::getStorTypeNo);
                qwStockWv.isNotNull(BusiStockWv::getStorageCode);
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                qwStockWv.in(BusiStockWv::getStorageType, "lp");
                qwStockWv.orderByAsc(BusiStockWv::getImBatchNo);
                List<BusiStockWv> Stockobj = iBusiStockWvService.list(qwStockWv);
                //判断是否是冻结库存
                List<BusiStockWv> StockobjON = new ArrayList<>();
                for (BusiStockWv wv : Stockobj) {
                    if (StringUtils.isNotBlank(wv.getStackNo())){
                        //用冻结的方法
                        Result<?> checkImBatchNoStatus = sysRemoteApi.checkImBatchNoStatusTwo(wv.getStackNo());
                        if (checkImBatchNoStatus.getCode() == 200){
                            Object result = checkImBatchNoStatus.getResult();
                            String s = JSON.toJSONString(result);
                            if (!"true".equals(s)){
                                StockobjON.add(wv);
                            }
                        }else {
                            log.info("PMC-PMP:校验冻结库存查询失败！！！");
                        }
                    }
                }

                if (CollectionUtil.isEmpty(StockobjON)) {
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("机种转库过账失败,库存不足不能进行机种转库");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                    break;
//                return ret;
                }
                BigDecimal planNUm = sapGoodsItem.getMENGE();
                String stackNoall = "";
                for (BusiStockWv stockWv : StockobjON) {
                    String stackNo = stockWv.getStackNo();
                    BigDecimal StockNum = stockWv.getStockNum();
                    if (StringUtil.isEmpty(stackNoall)) {
                        stackNoall = stackNo;
                    } else {
                        stackNoall = stackNoall + "," + stackNo;
                    }
                    if (StockNum.compareTo(planNUm) <= 0) {
                        planNUm = planNUm.subtract(StockNum);
                        if (planNUm.compareTo(BigDecimal.ZERO) <= 0) {
                            continue;
                        }
                    } else {
                        LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
                        qwStockWv2.eq(BusiStockWv::getWarehouseCode, busiStockWv.getWarehouseCode());
                        qwStockWv2.eq(BusiStockWv::getMaterialCode, sapGoodsItem.getMATNR());
                        qwStockWv2.eq(BusiStockWv::getStockNum, planNUm);
                        if (StringUtil.isNotEmpty(stackNoall)) {
                            qwStockWv2.notIn(BusiStockWv::getStackNo, stackNoall.split(","));
                        }
                        qwStockWv2.eq(BusiStockWv::getStorageType, "lp");
                        qwStockWv2.ne(BusiStockWv::getStorageCode, "");
                        qwStockWv2.isNotNull(BusiStockWv::getStorageCode);
                        qwStockWv2.eq(BusiStockWv::getUseType, sapGoodsItem.getSTGE_LOC());
                        qwStockWv2.orderByAsc(BusiStockWv::getImBatchNo);
                        List<BusiStockWv> Stockobj2 = iBusiStockWvService.list(qwStockWv2);
                        //判断是否是冻结库存
                        List<BusiStockWv> Stockobj2ON = new ArrayList<>();
                        for (BusiStockWv wv : Stockobj2) {
                            if (StringUtils.isNotBlank(wv.getStackNo())){
                                //用冻结的方法
                                Result<?> checkImBatchNoStatus = sysRemoteApi.checkImBatchNoStatusTwo(wv.getStackNo());
                                if (checkImBatchNoStatus.getCode() == 200){
                                    Object result = checkImBatchNoStatus.getResult();
                                    String s = JSON.toJSONString(result);
                                    if (!"true".equals(s)){
                                        Stockobj2ON.add(wv);
                                    }
                                }else {
                                    log.info("PMC-PMP:校验冻结库存查询失败！！！");
                                }
                            }
                        }
                        if (CollectionUtil.isEmpty(Stockobj2ON)) {
                            String msgretrmp = sapGoodsItem.getMATNR() + "," + planNUm.toString();
                            SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                            sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                            sapGoodsResponse.setMSGTY("E");
                            sapGoodsResponse.setMESGE("机种转库过账失败,库存不足不能进行机种转库" + msgretrmp);
                            sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                            ret.add(sapGoodsResponse);
                            break;
                        }
                    }
                }


                tbitemnew.add(sapGoodsItem);

            }
            if (CollectionUtil.isEmpty(tbitemnew)) {
                return ret;
            }
            for (SapGoodsItem sapGoodsItem : tbitemnew) {
                //根据传递的参数进行查询如果传过来的数量满足当前库存数量直接插入正负库存
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getMaterialCode, sapGoodsItem.getMATNR());
                qwStockWv.eq(BusiStockWv::getWarehouseCode, busiStockWv.getWarehouseCode());
                qwStockWv.eq(BusiStockWv::getUseType, sapGoodsItem.getSTGE_LOC());
                qwStockWv.isNotNull(BusiStockWv::getStorTypeNo);
                qwStockWv.isNotNull(BusiStockWv::getStorageCode);
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                qwStockWv.in(BusiStockWv::getStorageType, "lp");
                qwStockWv.orderByAsc(BusiStockWv::getImBatchNo);
                List<BusiStockWv> Stockobj = iBusiStockWvService.list(qwStockWv);
                //判断是否是冻结库存
                List<BusiStockWv> StockobjON = new ArrayList<>();
                for (BusiStockWv wv : Stockobj) {
                    if (StringUtils.isNotBlank(wv.getStackNo())){
                        //用冻结的方法
                        Result<?> checkImBatchNoStatus = sysRemoteApi.checkImBatchNoStatusTwo(wv.getStackNo());
                        if (checkImBatchNoStatus.getCode() == 200){
                            Object result = checkImBatchNoStatus.getResult();
                            String s = JSON.toJSONString(result);
                            if (!"true".equals(s)){
                                StockobjON.add(wv);
                            }
                        }else {
                            log.info("PMC-PMP:校验冻结库存查询失败！！！");
                        }
                    }
                }
                BigDecimal planNUm = sapGoodsItem.getMENGE();
                for (BusiStockWv stockWv : StockobjON) {
                    String stackNo = stockWv.getStackNo();
                    String binNo = stockWv.getStorageCode();
                    String listType = "yiku";
                    String useType = sapGoodsItem.getMOVE_STLOG();
                    BigDecimal StockNum = stockWv.getStockNum();
                    String warehouseCode = stockWv.getWarehouseCode();
                    //远程调用
                    if (StockNum.compareTo(planNUm) <= 0) {
                        sysRemoteApi.addZTyiku(stackNo, binNo, listType, useType, warehouseCode);
                        planNUm = planNUm.subtract(StockNum);
                        if (planNUm.compareTo(BigDecimal.ZERO) <= 0) {
                            continue;
                        }
                    } else {
                        LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
                        qwStockWv2.eq(BusiStockWv::getWarehouseCode, busiStockWv.getWarehouseCode());
                        qwStockWv2.eq(BusiStockWv::getMaterialCode, sapGoodsItem.getMATNR());
                        qwStockWv2.eq(BusiStockWv::getStockNum, planNUm);
                        qwStockWv2.eq(BusiStockWv::getStorageType, "lp");
                        qwStockWv2.ne(BusiStockWv::getStorageCode, "");
                        qwStockWv2.isNotNull(BusiStockWv::getStorageCode);
                        qwStockWv.gt(BusiStockWv::getStockNum, 0);
                        qwStockWv2.eq(BusiStockWv::getUseType, sapGoodsItem.getSTGE_LOC());
                        qwStockWv2.orderByAsc(BusiStockWv::getImBatchNo);
                        List<BusiStockWv> Stockobj2 = iBusiStockWvService.list(qwStockWv2);
                        //判断是否是冻结库存
                        List<BusiStockWv> Stockobj2ON = new ArrayList<>();
                        for (BusiStockWv wv : Stockobj2) {
                            if (StringUtils.isNotBlank(wv.getStackNo())){
                                //用冻结的方法
                                Result<?> checkImBatchNoStatus = sysRemoteApi.checkImBatchNoStatusTwo(wv.getStackNo());
                                if (checkImBatchNoStatus.getCode() == 200){
                                    Object result = checkImBatchNoStatus.getResult();
                                    String s = JSON.toJSONString(result);
                                    if (!"true".equals(s)){
                                        Stockobj2ON.add(wv);
                                    }
                                }else {
                                    log.info("PMC-PMP:校验冻结库存查询失败！！！");
                                }
                            }
                        }
                        if (CollectionUtil.isNotEmpty(Stockobj2ON)) {
                            stackNo = Stockobj2ON.get(0).getStackNo();
                            binNo = Stockobj2ON.get(0).getStorageCode();
                            listType = "yiku";
                            useType = sapGoodsItem.getMOVE_STLOG();
                            sysRemoteApi.addZTyiku(stackNo, binNo, listType, useType, warehouseCode);
                            break;
                        }
                    }
                }
                SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                sapGoodsResponse.setMSGTY("S");
                sapGoodsResponse.setMESGE("成功");
                sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                ret.add(sapGoodsResponse);
            }
        } else {
            for (SapGoodsItem sapGoodsItem : tbitem) {
                List<BusiStock> addUpStock = new ArrayList<>();
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getMaterialCode, sapGoodsItem.getMATNR());
                qwStockWv.eq(BusiStockWv::getWarehouseCode, busiStockWv.getWarehouseCode());
                qwStockWv.eq(BusiStockWv::getUseType, sapGoodsItem.getSTGE_LOC());
                qwStockWv.isNotNull(BusiStockWv::getStorTypeNo);
                qwStockWv.isNotNull(BusiStockWv::getStorageCode);
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                qwStockWv.in(BusiStockWv::getStorageType, "lp");
                qwStockWv.orderByAsc(BusiStockWv::getImDate);
                qwStockWv.orderByAsc(BusiStockWv::getImBatchNo);
                List<BusiStockWv> Stockobj = iBusiStockWvService.list(qwStockWv);

                List<BusiStockWv> stockWvList = new ArrayList<>();

                BigDecimal planNUm = sapGoodsItem.getMENGE();
                if (CollectionUtil.isEmpty(Stockobj)) {
                    String msgretrmp = sapGoodsItem.getMATNR() + "," + planNUm.toString();
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("机种转库过账失败,库存不足" + msgretrmp);
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                    return ret;
                }else {
                    //判断是否是冻结库存
                    for (BusiStockWv wv : Stockobj) {
                        if (StringUtils.isNotBlank(wv.getStackNo())){
                            //用冻结的方法
                            Result<?> checkImBatchNoStatus = sysRemoteApi.checkImBatchNoStatusTwo(wv.getStackNo());
                            log.info("判断是否是冻结库存:  "+JSON.toJSONString(checkImBatchNoStatus));
                            if (checkImBatchNoStatus.getCode() == 200){
                                Object result = checkImBatchNoStatus.getResult();
                                String s = JSON.toJSONString(result);
                                if (!"true".equals(s)){
                                    log.info("冻结叉板："+wv.getStackNo());
                                    stockWvList.add(wv);
                                }else {
                                    log.info("跳过冻结叉板："+wv.getStackNo());
                                }
                            }else {
                                log.info("校验冻结库存查询失败！！！");
                            }
                        }
                    }
                }
                if (CollectionUtil.isEmpty(stockWvList)) {
                    String msgretrmp = sapGoodsItem.getMATNR() + "," + planNUm.toString();
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("机种转库过账失败,库存不足" + msgretrmp);
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                    return ret;
                }
                String move_stlog = sapGoodsItem.getMOVE_STLOG();
                for (BusiStockWv stockWv : stockWvList) {
                    BusiStock busiStock = new BusiStock(); // 负库存
                    BusiStock busiStock2 = new BusiStock(); // 新库存
                    if (planNUm.compareTo(new BigDecimal(0)) == 0) {
                        break;
                    }
                    if (planNUm.compareTo(stockWv.getStockNum()) >= 0) {
                        // 转库数量大于当前库存数量
                        BeanUtils.copyProperties(stockWv, busiStock2); // 旧
                        busiStock2.setStockNum(stockWv.getStockNum().negate());
                        busiStock2.setCompleteNum(stockWv.getStockNum().negate());
                        busiStock2.setId(null);
                        addUpStock.add(busiStock2);

                        BeanUtils.copyProperties(stockWv, busiStock); // 新
                        busiStock.setStockNum(stockWv.getStockNum());
                        busiStock.setCompleteNum(stockWv.getStockNum());
                        busiStock.setUseType(move_stlog);
                        busiStock.setId(null);

                        String stockNo = getUniqueNo(busiStock);
                        busiStock.setUniqueNo(stockNo);
                        addUpStock.add(busiStock);
                        planNUm = planNUm.subtract(stockWv.getStockNum());
                        continue;
                    } else if (planNUm.compareTo(stockWv.getStockNum()) < 0) {
                        // 转库数量小于当前库存数量
                        BeanUtils.copyProperties(stockWv, busiStock2); // 旧
                        busiStock2.setStockNum(planNUm.negate());
                        busiStock2.setCompleteNum(planNUm.negate());
                        busiStock2.setId(null);
                        addUpStock.add(busiStock2);

                        BeanUtils.copyProperties(stockWv, busiStock); // 新
                        busiStock.setStockNum(planNUm);
                        busiStock.setCompleteNum(planNUm);
                        busiStock.setUseType(move_stlog);
                        busiStock.setId(null);

                        String stockNo = getUniqueNo(busiStock);
                        busiStock.setUniqueNo(stockNo);
                        addUpStock.add(busiStock);
                        planNUm = planNUm.subtract(planNUm);
                        break;
                    }
                }

                boolean b = iBusiStockService.saveBatch(addUpStock);
                if (b) {
                    for (BusiStock busiStock : addUpStock) {
                        if (busiStock.getStockNum().compareTo(new BigDecimal(0)) > 0) {
                            BusiStock busiStock1 = new BusiStock();
                            BeanUtils.copyProperties(busiStock, busiStock1); // 新
                            busiStock1.setSupplierCode(sapGoodsItem.getMOVE_STLOG());
                            sysRemoteApi.addBFyiku(busiStock1);
                        }
                    }
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("S");
                    sapGoodsResponse.setMESGE("成功");
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                } else {
                    String msgretrmp = sapGoodsItem.getMATNR() + "," + planNUm.toString();
                    SapGoodsResponse sapGoodsResponse = new SapGoodsResponse();
                    sapGoodsResponse.setMSGID(sapGoodsItem.getMSGID());
                    sapGoodsResponse.setMSGTY("E");
                    sapGoodsResponse.setMESGE("机种转库过账失败,数据保存错误" + msgretrmp);
                    sapGoodsResponse.setINTFID(sapGoodsItem.getINTFID());
                    ret.add(sapGoodsResponse);
                }
            }
        }
        return ret;
    }

    public List<SapGoodsResponse> sapFinancial0019(List<SapGoodsItem> SapFSNno) {
        List<SapGoodsResponse> ret = new ArrayList<>();
        BusiStockWv busiStockWv = new BusiStockWv();
        for (SapGoodsItem sapGoodsItem : SapFSNno) {
//                busiStockWv.getImNo(sapGoodsItem.getVBELN());
        }
            return  ret;
    }


    public static String getUniqueNo(BusiStock obj) {
        return getUniqueNo(obj.getWarehouseCode(), obj.getStorTypeNo(), obj.getStorageCode(), obj.getStackNo(), obj.getMaterialCode(), obj.getSupplierCode(), obj.getProduceBatchNo(), obj.getStorageType(), obj.getUseType(), obj.getBinv(), obj.getImBatchNo(), obj.getImDate());
    }

    public static String getUniqueNo(BusiStockWv obj) {
        return getUniqueNo(obj.getWarehouseCode(), obj.getStorTypeNo(), obj.getStorageCode(), obj.getStackNo(), obj.getMaterialCode(), obj.getSupplierCode(), obj.getProduceBatchNo(), obj.getStorageType(), obj.getUseType(), obj.getBinv(), obj.getImBatchNo(), obj.getImDate());
    }

    public static String getUniqueNo(String warehouseCode, String storeTypeNo, String binNo, String stackNo, String materialCode, String supplierCode, String proBatchNo, String storageType, String useType, String binv, String imBatchNo, String imDate) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isNotBlank(warehouseCode)) {
            sb.append(warehouseCode);
        }
        if (StringUtils.isNotBlank(storeTypeNo)) {
            sb.append(storeTypeNo);
        }
        if (StringUtils.isNotBlank(binNo)) {
            sb.append(binNo);
        }
        if (StringUtils.isNotBlank(stackNo)) {
            sb.append(stackNo);
        }
        if (StringUtils.isNotBlank(materialCode)) {
            sb.append(materialCode);
        }
        if (StringUtils.isNotBlank(supplierCode)) {
            sb.append(supplierCode);
        }
        if (StringUtils.isNotBlank(proBatchNo)) {
            sb.append(proBatchNo);
        }
        if (StringUtils.isNotBlank(imBatchNo)) {
            sb.append(imBatchNo);
        }
        if (StringUtils.isNotBlank(imDate)) {
            sb.append(imDate);
        }
        if (StringUtils.isNotBlank(storageType)) {
            sb.append(storageType);
        }
        if (StringUtils.isNotBlank(useType)) {
            sb.append(useType);
        }
        if (StringUtils.isNotBlank(binv)) {
            sb.append(binv);
        }
        return sb.toString();
    }
}
