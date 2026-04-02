package com.base.modules.api.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.common.util.lwutil.constant.ReqTypeConstant;
import com.base.common.util.lwutil.constant.SystemConstant;
import com.base.modules.api.entity.*;
import com.base.modules.feign.SysRemoteApi;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.LwDocumentBomItem;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.document.service.ILwDocumentBomItemService;
import com.base.modules.lwwms.document.service.ILwDocumentItemService;
import com.base.modules.lwwms.document.service.ILwDocumentService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/wms/api")
@Slf4j
public class WmsApiController {

    @Autowired
    private ILwDocumentItemService lwDocumentItemService;

    @Autowired
    private ILwDocumentService lwDocumentService;

    @Autowired
    private ILwDocumentBomItemService lwDocumentBomItemService;

    @Autowired
    private SysRemoteApi sysRemoteApi;

    /**
     * @param busiWorkVo
     * @return
     */
//    @AutoApiLog(value = "busiworkApi")
    @ApiOperation(value = "busiworkApi", notes = "busiworkApi")
    @PostMapping(value = "/busiworkApi")
    public Result<?> SAPCgOrder(@RequestBody BusiWorkVo busiWorkVo) {
        return sysRemoteApi.postBusiwork(busiWorkVo);
    }

    @ApiOperation(value = "doucumentApilist", notes = "doucumentApilist")
    @PostMapping(value = "/doucumentApilist")
    public Result<?> SAPCgOrderlist(@RequestBody LwDocumentExtpage doupage) {
        List<LwDocumentExt> listall = doupage.getList();
        for (LwDocumentExt dou : listall) {
            Result<?> checkpage = checkpage(dou);
            if (200 != checkpage.getCode()) {
                return checkpage;
            }
        }
        for (LwDocumentExt dou : listall) {
            Result<?> savepage = savepage(dou);
        }
        return Result.OK("调用");
    }

    public Result<?> checkpage(LwDocumentExt dou) {
        String ordercode = dou.getOrdercode();
        List<LwDocumentItem> list = dou.getList();

        String type = dou.getType();
        if (StringUtil.isEmpty(type)) {
            return Result.error("C208(01):[type]类型不能为空");
        }
        if (type.contains(ReqTypeConstant.REQ_TYPE_FHD)) {
            if (StringUtil.isEmpty(dou.getFactory())) {
                return Result.error("C208(02):[factory]工厂不能为空");
            }
            if (StringUtil.isEmpty(dou.getLgort())) {
                return Result.error("C208(03):[lgort]库存地点不能为空");
            }
        }
        LwDocument lwDocument = lwDocumentService.selectByOrderCode(ordercode);
        if (lwDocument != null) {
            if ("已下发".equals(lwDocument.getStatusorder())) {
                return Result.error("C208(04):[statusOrder:%s]WMS已下发订单不允许进行任何操作",lwDocument.getStatusorder());
            }
        }
        if (lwDocument != null) {

            if ((StringUtil.isNotEmpty(dou.getLoekz()))) {
                return Result.OK("删除成功");
            }
        }
        if (!("X".equals(dou.getLoekz()) || "1".equals(dou.getLoekz()))
                && CollectionUtils.isEmpty(list)) {
            return Result.error("C208(05):列表不能为空");
        }
        HashMap<String, String> factorymap = new HashMap<>();
        HashMap<String, String> lgortmap = new HashMap<>();
        for (LwDocumentItem info : list) {
            if (StringUtil.isEmpty(info.getLmein())) {
                return Result.error("C208(06):[lmein]单位不能为空");
            }
            if (!type.contains(ReqTypeConstant.REQ_TYPE_CGFH)
                    && !type.contains(ReqTypeConstant.REQ_TYPE_CGTH)
                    && !type.contains(ReqTypeConstant.REQ_TYPE_FHD)
                    && StringUtil.isEmpty(info.getMatnr())) {
                return Result.error("C208(07):[matnr]物料编码不能为空");
            }
            if (StringUtil.isEmpty(info.getMaktx())) {
                return Result.error("C208(08):[maktx]物料名称不能为空");
            }
            if (type.contains(ReqTypeConstant.REQ_TYPE_SGTLD)
                    ||type.contains(ReqTypeConstant.REQ_TYPE_PLD) ||
                    type.contains(ReqTypeConstant.REQ_TYPE_CGFH) ||
                    type.contains(ReqTypeConstant.REQ_TYPE_CGTH) ||
                    type.contains(ReqTypeConstant.REQ_TYPE_JHWPLD) ||
                    type.contains(ReqTypeConstant.REQ_TYPE_XSFH) ||
                    type.contains(ReqTypeConstant.REQ_TYPE_XSTH)) {
                if (StringUtil.isEmpty(info.getFactory())) {
                    return Result.error("C208(09):[factory]工厂不能为空");
                }
                if (StringUtil.isEmpty(info.getLgort())) {
                    return Result.error("C208(10):[lgort]库存地点不能为空");
                }
            }
            if (type.contains(ReqTypeConstant.REQ_TYPE_PLD)) {
                if (StringUtil.isEmpty(info.getEkorg())) {
                    return Result.error("C208(11):[ekorg]收货库存地点不能为空");
                }
            }
            if (type.contains(ReqTypeConstant.REQ_TYPE_PLD)) {
//                    if (StringUtil.isEmpty(info.getQuery01())) {
//                        return Result.error("预留号不能为空");
//                    }
//                    if (StringUtil.isEmpty(info.getQuery02())) {
//                        return Result.error("预留项目不能为空");
//                    }
            }
            if (ReqTypeConstant.REQ_TYPE_JHWPLD.equals(type)) {
//                    if (StringUtil.isNotEmpty(info.getQuery01())) {
//                        return Result.error("预留号必须为空");
//                    }
//                    if (StringUtil.isNotEmpty(info.getQuery02())) {
//                        return Result.error("预留项目必须为空");
//                    }
            }
            if (!(type.equals(ReqTypeConstant.REQ_TYPE_DJD) || type.equals(ReqTypeConstant.REQ_TYPE_JDD))) {
                String menge = info.getMenge();
                if (StringUtil.isEmpty(menge)) {
                    return Result.error("C208(12):[matnr:%s]数量不能为空",info.getMatnr());
                } else {
                    try {
                        Double menged = Double.parseDouble(menge);
                        if (menged <= 0.001) {
                            return Result.error("C208(13):[matnr:%s]数量不能小于0",info.getMatnr());
                        }
                    } catch (Exception e) {
                        return Result.error("C208(14):[matnr:%s]数据类型错误[menge:%s]",info.getMatnr(),info.getMenge());
                    }
                }
            }
            factorymap.put(info.getFactory(), info.getFactory());
            lgortmap.put(info.getLgort(), info.getLgort());
        }
        if (type.contains(ReqTypeConstant.REQ_TYPE_SGTLD)
                ||type.contains(ReqTypeConstant.REQ_TYPE_PLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_JHWPLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_XSFH)
                || type.contains(ReqTypeConstant.REQ_TYPE_XSTH)

                || type.contains(ReqTypeConstant.REQ_TYPE_CGTH)

                || type.contains(ReqTypeConstant.REQ_TYPE_CGFH)) {
            if (factorymap.size() > 1) {
                return Result.error("C208(15):不允许多工厂在同一单");
            }
            if (lgortmap.size() > 1) {
                return Result.error("C208(16):不允许多库存地点在同一单");
            }
        }

        return Result.OK("OK");
    }

    public Result<?> savepage(LwDocumentExt dou) {
        String ordercode = dou.getOrdercode();
        List<LwDocumentItem> list = dou.getList();

        String type = dou.getType();
        LwDocument save = new LwDocument();

        BeanUtils.copyProperties(dou, save);
        String lifnr = save.getLifnr();
        String lifnrname = save.getLifnrname();
        save.setStatusorder("已获取");
//            if(!StringUtil.isEmpty(id)&&StringUtil.isEmpty(loekz)){
//                return Result.error(ordercode+"如果需要删除，请传删除标识");
//            }


        LwDocument lwDocument = lwDocumentService.selectByOrderCode(ordercode);
        String id = "";
        if (lwDocument != null) {
            id = lwDocument.getId();
        }
        if (!StringUtil.isEmpty(id)) {
            save.setId(id);
            List<LwDocumentItem> lwDocumentItems = lwDocumentItemService.selectByMainId(id);
            for (LwDocumentItem items : lwDocumentItems) {
                String itemsId = items.getId();
                lwDocumentBomItemService.deleteByMainId(itemsId);
            }
            lwDocumentItemService.deleteByMainId(id);
            if ((StringUtil.isNotEmpty(dou.getLoekz()))) {
                lwDocumentService.saveOrUpdate(save);
                return Result.OK("删除成功");
            }
        }
        for (LwDocumentItem info : list) {
            if (type.equals(ReqTypeConstant.REQ_TYPE_XSTH_STO)){
                String factorytemp = info.getFactory();
                String lgorttemp = info.getLgort();
                String factorytemp2 = info.getFactory2();
                String lgorttemp2 = info.getLgort2();
                info.setFactory(factorytemp2);
                info.setLgort(lgorttemp2);

                info.setQuery06(factorytemp);
                info.setQuery07(lgorttemp);
            }
            if (type.equals(ReqTypeConstant.REQ_TYPE_XSFH_STO)){
                String factorytemp = info.getFactory();
                String lgorttemp = info.getLgort();
                String factorytemp2 = info.getFactory2();
                String lgorttemp2 = info.getLgort2();
                info.setFactory(factorytemp);
                info.setLgort(lgorttemp);

                info.setQuery06(factorytemp2);
                info.setQuery07(lgorttemp2);
            }
        }

        if (type.contains(ReqTypeConstant.REQ_TYPE_SGTLD)||
                type.contains(ReqTypeConstant.REQ_TYPE_PLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_JHWPLD)
                || type.contains(ReqTypeConstant.REQ_TYPE_XSFH)
                || type.contains(ReqTypeConstant.REQ_TYPE_XSTH)
                || type.contains(ReqTypeConstant.REQ_TYPE_CGTH)
                || type.contains(ReqTypeConstant.REQ_TYPE_CGFH)) {
            save.setFactory(list.get(0).getFactory());
            save.setLgort(list.get(0).getLgort());
            save.setEkorg(list.get(0).getEkorg());
        }
        if (type.equals(ReqTypeConstant.REQ_TYPE_XSTH_STO)){
            save.setShip(dou.getVstel());
            save.setVstel(dou.getShip());
        }
        lwDocumentService.saveOrUpdate(save);

        String pid = save.getId();
        int index = 10;
        for (LwDocumentItem info : list) {
            if (StringUtil.isEmpty(info.getMatnr())) {
                info.setMatnr(ReqTypeConstant.REQ_TYPE_WBCG_MATNR);
            }
            info.setOtid(pid);
            info.setAsscode(ordercode);
            String pstyp = info.getPstyp();
            String qrcode = info.getQrcode();
            if (StringUtil.isEmpty(qrcode)) {
                info.setType("1"); //没有箱码物料行项目
            } else {
                info.setType("2");//箱码明细
            }
            LwDocumentItem saveItem = new LwDocumentItem();
            BeanUtils.copyProperties(info, saveItem);
            //只有采购订单
            if (type.contains(ReqTypeConstant.REQ_TYPE_CGFH) || type.contains(ReqTypeConstant.REQ_TYPE_CGTH)) {
                saveItem.setEbeln(ordercode);
            }
            saveItem.setStatusitem("已获取");
            saveItem.setType(type);
            saveItem.setWqmenge(info.getMenge());
            saveItem.setYqmenge("0");
            if (StringUtils.isBlank(lifnr)) {
                lifnr = info.getLifnr();
            }
            if (StringUtils.isBlank(lifnrname)) {
                lifnrname = info.getLifnrname();
            }
            saveItem.setLifnr(lifnr);
            saveItem.setLifnrname(lifnrname);
            if (StringUtil.isNotEmpty(saveItem.getLmein())) {
                saveItem.setMeins(saveItem.getLmein());
            }
            saveItem.setSupplierMaterialNumber(info.getSupplierMaterialNumber());
            if (StringUtil.isEmpty(saveItem.getPosnr())) {
                saveItem.setPosnr(Integer.toString(index));
            }
            index = index + 10;
            lwDocumentItemService.save(saveItem);
            //委外bom
            if ("L".equals(pstyp)) {
                String itemId = saveItem.getId();
                List<LwDocumentBomItem> bomList = info.getBomList();
                List<LwDocumentBomItem> listSave = new ArrayList<>();
                for (LwDocumentBomItem bomItemExt : bomList) {
                    bomItemExt.setOtid(itemId);
                    LwDocumentBomItem lwDocumentBomItem = new LwDocumentBomItem();
                    BeanUtils.copyProperties(bomItemExt, lwDocumentBomItem);
                    lwDocumentBomItem.setStatusitem("已获取");
                    listSave.add(lwDocumentBomItem);
                }
                lwDocumentBomItemService.saveBatch(listSave);
            }
        }
        try{
            sysRemoteApi.generateInOutbyId(ordercode);
        }catch (Exception e){
            e.printStackTrace();
        }
        return Result.OK("调用成功");
    }

    /**
     * @param dou
     * @return
     */
//    @AutoApiLog(value = "doucumentApi")
    @ApiOperation(value = "doucumentApi", notes = "doucumentApi")
    @PostMapping(value = "/doucumentApi")
    public Result<?> SAPCgOrder(@RequestBody LwDocumentExt dou) {
        try {
            String jsonString = JSON.toJSONString(dou);
            log.info("doucumentApi调用报文==》" + jsonString);
        } catch (Exception e) {
            log.info("doucumentApi调用报文==》" + dou);
        }
        try {
            Result<?> checkpage = checkpage(dou);
            if (200 != checkpage.getCode()) {
                return checkpage;
            }
            return this.savepage(dou);

        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
//        return Result.OK("调用成功");
    }

    //提交校验接口
//    @AutoApiLog(value = "stockCheck")
    @ApiOperation(value = "stockCheck", notes = "stockCheck")
    @PostMapping(value = "/stockCheck")
    public Result<?> stockCheck(@RequestBody LwDocumentExt dou) {
        List<LwDocumentItem> list = dou.getList();
        String factory = dou.getFactory();
        String lgort1 = dou.getLgort();
        for (LwDocumentItem ext : list) {
            String matnr = ext.getMatnr();
            String menge = ext.getMenge();
            String lifnr = ext.getLifnr();
            String charg = ext.getCharg();//imBatchNo
            String lgort = ext.getLgort();
            String whltn = ext.getWhltn();
            String whltn2=null;
            String whltn3=null;
            Result<?> result = sysRemoteApi.getStockWvListPage(matnr, charg, lifnr, lgort, factory, lgort1, whltn,whltn2,whltn3);
            Result ret = JSONObject.parseObject(JSON.toJSONString(result)).toJavaObject(Result.class);
            Integer code = ret.getCode();
            if (200 == code) {
                Object result1 = ret.getResult();
                JSONObject jsonObject1 = JSONObject.parseObject(JSON.toJSONString(result1));
                String s = JSON.toJSONString(jsonObject1.get("records"));
                List<BusiStockWv> busiStockWvs = JSONArray.parseArray(s, BusiStockWv.class);
                Double sum = busiStockWvs.stream().mapToDouble(item -> Double.valueOf(item.getStockNum().toString())).sum();
                if (sum <= 0) {
                    return Result.error("C208(17):物料号:%s库存只有%s,库存不足校验失败",matnr,sum.toString());
                }
            }
        }
        return Result.OK("校验成功");
    }

    //成品半成品箱码保存
//    @AutoApiLog(value = "sBoxNoApi")
    @ApiOperation(value = "sBoxNoApi", notes = "sBoxNoApi")
    @PostMapping(value = "/sBoxNoApi")
    public Result<?> sBoxNoApi(@RequestBody LwDocument lwDocument) {
        try {
            String jsonString = JSON.toJSONString(lwDocument);
            log.info("sBoxNoApi投料退料接口==》" + jsonString);
        } catch (Exception e) {
            log.info("sBoxNoApi投料退料接口==》" + lwDocument);
        }
        List<LwDocumentItem> list = lwDocument.getList();
        JSONObject jsonObjectAll = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        String type11 = "";
        for (LwDocumentItem itemExt : list) {
            String type = itemExt.getType();
            type11 = itemExt.getType();
            if (StringUtil.isEmpty(itemExt.getBoxno())) {
                return Result.error("C208(18):[boxNo]箱码不能为空");
            }
            if (StringUtil.isEmpty(itemExt.getType())) {
                return Result.error("C208(19):[type]类型不能为空");
            }
            if (StringUtil.isEmpty(itemExt.getFactory())) {
                return Result.error("C208(20):[factory]工厂不能为空");
            }
            if (StringUtil.isEmpty(itemExt.getLgort())) {
                return Result.error("C208(21):[lgort]库存地点不能为空");
            }
            if (StringUtil.isEmpty(itemExt.getMenge())) {
                return Result.error("C208(22):[menge]数量不能为空");
            }
            if (StringUtil.isEmpty(itemExt.getLmein())) {
                return Result.error("C208(23):[lmein]单位不能为空");
            }
            if (StringUtil.isEmpty(itemExt.getMatnr())) {
                return Result.error("C208(24):[matnr]物料不能为空");
            }
            if (StringUtil.isEmpty(itemExt.getMaktx())) {
                return Result.error("C208(25):[maktx]物料描述不能为空");
            }
            if (type.equals("touliao") || type.equals("tuiliao")) {
                if (StringUtil.isEmpty(itemExt.getQuery01())) {
                    return Result.error("C208(26):[query01]预留不能为空");
                }
                if (StringUtil.isEmpty(itemExt.getQuery02())) {
                    return Result.error("C208(27):[query02]预留项目不能为空");
                }
            } else {
                if (!StringUtil.isEmpty(itemExt.getQuery01())) {
                    return Result.error("C208(28):[query01]预留不能有值");
                }
                if (!StringUtil.isEmpty(itemExt.getQuery02())) {
                    return Result.error("C208(29):[query02]预留项目不能有值");
                }
            }
//            lwDocumentItemService.save(itemExt);
            String matnr = itemExt.getMatnr();
            String maktx = itemExt.getMaktx();
            String menge = itemExt.getMenge();
            String lmein = itemExt.getLmein();
            String factory = itemExt.getFactory();
            String lgort = itemExt.getLgort();
            String statusitem = itemExt.getStatusitem();
            String procharg = itemExt.getProcharg();
            String charg = itemExt.getCharg();
            String procode = itemExt.getProcode();
            String boxno = itemExt.getBoxno();
            String binv = itemExt.getBinv();
            String supplierMaterialNumber = itemExt.getSupplierMaterialNumber();
            String knttp = itemExt.getKnttp();
            String supplierCode = itemExt.getLifnr();
            String asscode = itemExt.getAsscode();
//            预留
            String query01 = itemExt.getQuery01();
//            预留行项目
            String query02 = itemExt.getQuery02();
            //储位
            String binNo = itemExt.getWhltn();
            String loekz = itemExt.getLoekz();
            String source = itemExt.getEkorg();//来源仓库
            String qrcode = itemExt.getQrcode();//单件码
            //标识
            String drbs = itemExt.getId();
            if(StringUtil.isEmpty(source)){
                source= SystemConstant.SYS_MES;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("procode", procode);//生产订单号
            jsonObject.put("factory", factory);//工厂
            jsonObject.put("lgort", lgort);//库存地点
            jsonObject.put("materialCode", matnr);//物料编码
            jsonObject.put("materialName", maktx);//物料名称
            jsonObject.put("boxNum", menge);//数量
            jsonObject.put("unit", lmein);//单位
            jsonObject.put("statusitem", statusitem);//状态
            jsonObject.put("procharg", procharg);//生产批次
            jsonObject.put("charg", charg);//生产批次
            jsonObject.put("boxNo", boxno);//箱码
            jsonObject.put("type", type);//类型
            jsonObject.put("source", source);
            jsonObject.put("breed", "1");//品种
            jsonObject.put("binv", binv);//bin值
            // 对应收货状态
            jsonObject.put("attr2", CommonConstantLW.TASK_STATUS_YWC_EN);
            jsonObject.put("attr3", knttp);//库存类型
            jsonObject.put("attr4", supplierMaterialNumber);//客户编码/供应商编码
            jsonObject.put("rsnum", query01);// 预留
            jsonObject.put("rspos", query02);// 预留行项目
            jsonObject.put("supplierCode", supplierCode);// 供应商编码
            jsonObject.put("loekz", loekz);// 删除标识
            jsonObject.put("binNo", binNo);// 储位
            jsonObject.put("drbs", drbs);// 导入标识
            jsonObject.put("qrCode", qrcode);// 单件码
            if("dbruku".equals(type)){
                jsonObject.put("linkNo", boxno);//生产订单号
            }else{
                jsonObject.put("linkNo", asscode);//生产订单号
            }
            //调用
            jsonArray.add(jsonObject);
        }
        jsonObjectAll.put("list", jsonArray);
        long start = System.currentTimeMillis();
        log.info("sBoxNoApi投料退料接口类型:" + type11 + "开始时间:" + start);
        Result<?> result = sysRemoteApi.saveBusiImBoxList(jsonObjectAll);
        long end = System.currentTimeMillis();
        log.info("sBoxNoApi投料退料接口耗时:" + (end - start) + " 开始时间:" + start);
        return result;
    }

//

    //箱码查询接口
//    @AutoApiLog(value = "queryBoxNo")
    @ApiOperation(value = "queryBoxNo", notes = "queryBoxNo")
    @PostMapping(value = "/queryBoxNo")
    public Result<?> queryBoxNo(@RequestBody LwDocumentItemExt itemExt) {
        String boxno = itemExt.getBoxno();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("boxNo", boxno);
        //调用
        Result<?> result = sysRemoteApi.queryListBusiImBox(jsonObject);
        return result;
    }

}
