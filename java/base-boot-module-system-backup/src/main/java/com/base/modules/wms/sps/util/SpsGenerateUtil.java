package com.base.modules.wms.sps.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.constant.CommonConstant;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseBomChildrenService;
import com.base.modules.wms.base.service.IBaseBomService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.service.ISpsAgvAddrService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

@Slf4j
@Component
public class SpsGenerateUtil {

    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private IBaseBomService bomService;
    @Autowired
    private IBaseBomChildrenService bomChildrenService;
    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private IBusiPlanInfoService planInfoService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiTaskFanbaoService fanbaoService;
    @Autowired
    private ISpsAgvAddrService agvAddrService;
    @Autowired
    private IBaseGoodsTransportStorService goodsTransportStorService;
    @Autowired
    private IBusiMesJoinEpcService joinEpcService;
    @Autowired
    private ISysLogService logService;

    /**
     * 应该在每次上线的时候在生成
     * @param mesNo
     * @param theNum
     * @return
     */
    @Async
    public String generateOmByMesNo(String mesNo,int theNum) {
        Page<BusiMesJoinEpc> page = new Page<>(1,theNum);
        LambdaQueryWrapper<BusiMesJoinEpc> qwPlanInfo = new LambdaQueryWrapper<>();
        qwPlanInfo.eq(BusiMesJoinEpc::getAttr5,BUSI_PLAN_STATUS_WSC);
        qwPlanInfo.orderByAsc(BusiMesJoinEpc::getSeq,BusiMesJoinEpc::getVin);
        List<BusiMesJoinEpc> records = joinEpcService.page(page, qwPlanInfo).getRecords();

        if (CollectionUtils.isEmpty(records)){
            return "请添加VIN";
        }

        for (BusiMesJoinEpc epc : records) {
            generateOmSps(epc);
        }
        return null;
    }


    /**
     * 每次上线的时候在生成
     * @return
     */
    public void generateOmSps(BusiMesJoinEpc epc) {
        String mesNo = epc.getMesNo();
        if (CommonConstant.BUSI_PLAN_STATUS_YSC.equals(epc.getAttr5())){
            epc.setAttr5(TASK_STATUS_YWC);
            joinEpcService.updateById(epc);
            return;
        }
        BusiPlan plan = planService.getByMesNo(mesNo);

        long start = System.currentTimeMillis();
        List<BaseBomChildren> childrens = wmsGoodsUtil.getBOMChildren(mesNo);
        long end = System.currentTimeMillis();
        log.info("查询bom自件耗时:"+ (end-start));
        if (childrens == null || childrens.isEmpty()){
            log.info("未找到bom自件！");
            return;
        }
        List<String> goodsNoList = childrens.stream().map(BaseBomChildren::getSonNo1).collect(Collectors.toList());

        LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
        qwGoods.isNotNull(BaseGoods::getMaterialCode);
        qwGoods.isNotNull(BaseGoods::getMaterialType);
        qwGoods.in(BaseGoods::getMaterialCode,goodsNoList);
        long start1 = System.currentTimeMillis();
        List<BaseGoods> goodsList = goodsService.list(qwGoods);
        long end1 = System.currentTimeMillis();
        log.info("查询物料主数据耗时:"+ (end1-start1));
        Map<String, List<BaseGoods>> goodsNoMap = goodsList.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));

        Map<String, List<BaseBomChildren>> listMap = childrens.stream().collect(Collectors.groupingBy(BaseBomChildren::getSonNo1, Collectors.toList()));
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, "10");
        String code2 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, "10");

        BusiOm om = new BusiOm();
        BusiOm om2 = new BusiOm();
        om.setOmNo(code);
        om.setPlanNo(epc.getMesNo());
        om.setPlanId(epc.getMesNo());
        om.setEndTime(new Date());
        om.setPlanTime(new Date());
        om.setPlanUser("admin");
        om.setRemark("");
        om.setStatus(TASK_DAYPLAN_STATUS_WWC);
        om.setOmType(PLAN_TYPE_SPSSX);
        om.setPriority("0");
        if (plan != null) {
            om.setWarehouseCode(plan.getWarehouseCode());
        }else{
            om.setWarehouseCode("100");
        }
        om.setLinkNo(epc.getVin());
        om.setLinkType("1");
        om.setFileId("");
        om.setPrintNum(0);
        om.setIsGenerate("1");
        om.setOutmType(TASK_BUSIOM_NEED_ZJC);
        om.setNeedDept(TASK_BUSIOM_NEED_ZZ);
        om.setWorkClass(WmsUtil.getBc(new Date()));
        om.setIsSync("1");
        om.setIsSync1("1");
        om.setTypeoforder(PLAN_TYPE_SPSSX);
        om.setAttr5(SPS_OM_STATUS_DDZ);

        BeanUtils.copyProperties(om,om2);
        om2.setOmNo(code2);
        om2.setLinkType("2");

        List<BusiOmInfo> omInfos = new ArrayList<>();
        List<BusiOm> oms = new ArrayList<>();

        oms.add(om);
        oms.add(om2);
        int i = 10;
        long start3 = System.currentTimeMillis();
        for (Map.Entry<String, List<BaseBomChildren>> entry : listMap.entrySet()) {
            List<BaseBomChildren> list = entry.getValue();

            BaseBomChildren children = list.get(0);

            List<BaseGoods> baseGoods = goodsNoMap.get(children.getSonNo1());
            String goodsProperty = null;
            String line = null;
            BaseGoods goods = null;
            if (baseGoods != null && baseGoods.size() > 0) {
                goods = baseGoods.get(0);
                goodsProperty = goods.getGoodsProperty();
                line = goods.getAttr5();
            }

            if (!GOODS_SPS_PROP.equalsIgnoreCase(goodsProperty)){
                // 不是sps物料就跳过
                continue;
            }

            int sum = list.stream().mapToInt(item -> Integer.parseInt(StringUtils.isNotBlank(item.getBomNum()) ? item.getBomNum() : "0")).sum();
            children.setBomNum(sum+"");

            BusiOmInfo omInfo = new BusiOmInfo();
            if (StringUtils.isNotBlank(line)) {
                if ("1".equals(line)) {
                    omInfo.setOmNo(code);
                    omInfo.setAttr4("1");
                }else{
                    omInfo.setOmNo(code2);
                    omInfo.setAttr4("2");
                }
            }else{
                BaseGoodsTransportStor trans = wmsGoodsUtil.getGoodsTrans(om.getWarehouseCode(), children.getSonNo1(), null, BASE_STORETYPE_SPSFJQ);
                String fixedBin = trans.getFixedBin();
                if (StringUtils.isBlank(fixedBin)){
                    log.info("SPS未找到物料运输仓位固定仓位");
                    JSONArray jsonArray = new JSONArray();
                    JSONObject jsonObject = new JSONObject();
                    jsonArray.add(jsonObject);
                    logService.saveSFZData(jsonArray,"SPS生成","未找到物料运输仓位固定仓位",0);
                    continue;
                }
                String[] split = fixedBin.split(",");
                String binNo = split[0];
                SpsAgvAddr agvAddr = agvAddrService.getByStationArea(binNo);
                if (agvAddr == null) {
                    log.info("SPS未找到物料所属路线");
                    JSONArray jsonArray = new JSONArray();
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("stationArea",binNo);
                    jsonArray.add(jsonObject);
                    logService.saveSFZData(jsonArray,"SPS生成","物料所属路线",0);
                    continue;
                }
                String belongLine = agvAddr.getBelongLine();
                goods.setAttr5(belongLine);
                goodsService.updateById(goods);
            }
            omInfo.setMaterialCode(children.getSonNo1());
            omInfo.setMaterialName(children.getGoodsZhName());
            omInfo.setPlanNum(new BigDecimal(children.getBomNum()));
            omInfo.setUnit(DEFAULT_GOODS_UNIT);
            omInfo.setCompleteNum(new BigDecimal("0"));
            omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
            omInfo.setClearNum(new BigDecimal("0"));
            omInfo.setRemark("");
            omInfo.setLineItemNo(i+"");
            i+=10;
            omInfo.setIsReverse(0);
            omInfo.setBoxNum(new BigDecimal("0"));
            omInfo.setBoxNo("");
            omInfo.setSupplierCode(children.getZjSupplyNo());
            omInfo.setSupplierName(children.getZjSupply());
            omInfo.setBcNo("");
            omInfo.setBatchNo("");
            omInfo.setUniqueNo("");
            omInfo.setLinkNo("");
            omInfo.setIsXuni("");
            omInfo.setImMaterialType("");
            omInfo.setExpressNo("");
            omInfo.setOmStutas("");
            omInfo.setOmsOrderid("");
            omInfo.setKclx("");
            omInfo.setPlanNum2("");
            omInfo.setIsGenerate("0");
            omInfos.add(omInfo);
        }
        List<BusiTaskFanbao> fjs = fanbaoService.generateSpsFJTask(omInfos, om);
        long end3 = System.currentTimeMillis();
        log.info("生成所有分拣任务耗时:"+ (end3-start3));

        if (!omInfos.isEmpty()){
            long start4 = System.currentTimeMillis();
            omService.saveBatch(oms);
            omInfoService.saveBatch(omInfos);
            fanbaoService.saveBatch(fjs);
            long end4 = System.currentTimeMillis();
            log.info("保存任务耗时:"+ (end4-start4));

            epc.setAttr5(BUSI_PLAN_STATUS_YSC);
            joinEpcService.updateById(epc);
        }
    }

    public void generateFjBy(){

        QueryWrapper<BusiMesJoinEpc> qwPlanInfo = new QueryWrapper<>();
        qwPlanInfo.select(" TOP 1 * ");
        qwPlanInfo.eq("attr5",BUSI_PLAN_STATUS_WSC);
        qwPlanInfo.orderByAsc("seq");
        BusiMesJoinEpc epc = joinEpcService.getOne(qwPlanInfo);

        if (epc ==  null){
            return ;
        }
        String mesNo = epc.getMesNo();
        BusiPlan plan = planService.getByMesNo(mesNo);

        LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
        qwGoods.isNotNull(BaseGoods::getMaterialCode);
        qwGoods.isNotNull(BaseGoods::getMaterialType);
        List<BaseGoods> goodsList = goodsService.list(qwGoods);
        Map<String, List<BaseGoods>> goodsNoMap = goodsList.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));

        List<BaseBomChildren> childrens = wmsGoodsUtil.getBOMChildren(mesNo);

        Map<String, List<BaseBomChildren>> listMap = childrens.stream().collect(Collectors.groupingBy(BaseBomChildren::getSonNo1, Collectors.toList()));
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, "10");
        String code2 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_OM, "10");

        BusiOm om = new BusiOm();
        BusiOm om2 = new BusiOm();
        om.setOmNo(code);
        om.setPlanNo(mesNo);
        om.setPlanId(mesNo);
        om.setEndTime(new Date());
        om.setPlanTime(new Date());
        om.setPlanUser("admin");
        om.setRemark("");
        om.setStatus(TASK_DAYPLAN_STATUS_WWC);
        om.setOmType(PLAN_TYPE_SPSSX);
        om.setPriority("0");
        om.setWarehouseCode(plan.getWarehouseCode());
        om.setLinkNo(epc.getVin());
        om.setLinkType("1");
        om.setFileId("");
        om.setPrintNum(0);
        om.setIsGenerate("1");
        om.setOutmType(TASK_BUSIOM_NEED_ZJC);
        om.setNeedDept(TASK_BUSIOM_NEED_ZZ);
        om.setWorkClass(WmsUtil.getBc(new Date()));
        om.setIsSync("1");
        om.setIsSync1("1");
        om.setTypeoforder(PLAN_TYPE_SPSSX);
        om.setAttr5(SPS_OM_STATUS_DDZ);

        BeanUtils.copyProperties(om,om2);
        om2.setOmNo(code2);
        om2.setLinkType("2");

        List<BusiOmInfo> omInfos = new ArrayList<>();
        List<BusiOm> oms = new ArrayList<>();

        oms.add(om);
        oms.add(om2);
        int i = 10;
        for (Map.Entry<String, List<BaseBomChildren>> entry : listMap.entrySet()) {
            List<BaseBomChildren> list = entry.getValue();

            BaseBomChildren children = list.get(0);

            List<BaseGoods> baseGoods = goodsNoMap.get(children.getSonNo1());
            String goodsProperty = null;
            String line = null;
            BaseGoods goods = null;
            if (baseGoods != null && baseGoods.size() > 0) {
                goods = baseGoods.get(0);
                goodsProperty = goods.getGoodsProperty();
                line = goods.getAttr5();
            }

            if (!GOODS_SPS_PROP.equalsIgnoreCase(goodsProperty)){
                // 不是sps物料就跳过
                continue;
            }

            int sum = list.stream().mapToInt(item -> Integer.parseInt(StringUtils.isNotBlank(item.getBomNum()) ? item.getBomNum() : "0")).sum();
            children.setBomNum(sum+"");

            BusiOmInfo omInfo = new BusiOmInfo();
            if (StringUtils.isNotBlank(line)) {
                if ("1".equals(line)) {
                    omInfo.setOmNo(code);
                }else{
                    omInfo.setOmNo(code2);
                }
            }else{
                BaseGoodsTransportStor trans = wmsGoodsUtil.getGoodsTrans(om.getWarehouseCode(), children.getSonNo1(), null, BASE_STORETYPE_SPSFJQ);
                String fixedBin = trans.getFixedBin();
                if (StringUtils.isBlank(fixedBin)){
                    continue;
                }
                String[] split = fixedBin.split(",");
                String binNo = split[0];
                SpsAgvAddr agvAddr = agvAddrService.getByStationArea(binNo);
                if (agvAddr == null) {
//                        trans.setFixedBin("");
//                        goodsTransportStorService.updateById(trans);
                    continue;
                }
                String belongLine = agvAddr.getBelongLine();
                goods.setAttr5(belongLine);
                goodsService.updateById(goods);
            }
            omInfo.setMaterialCode(children.getSonNo1());
            omInfo.setMaterialName(children.getGoodsZhName());
            omInfo.setPlanNum(new BigDecimal(children.getBomNum()));
            omInfo.setUnit(DEFAULT_GOODS_UNIT);
            omInfo.setCompleteNum(new BigDecimal("0"));
            omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
            omInfo.setClearNum(new BigDecimal("0"));
            omInfo.setRemark("");
            omInfo.setLineItemNo(i+"");
            i+=10;
            omInfo.setIsReverse(0);
            omInfo.setBoxNum(new BigDecimal("0"));
            omInfo.setBoxNo("");
            omInfo.setSupplierCode(children.getZjSupplyNo());
            omInfo.setSupplierName(children.getZjSupply());
            omInfo.setBcNo("");
            omInfo.setBatchNo("");
            omInfo.setUniqueNo("");
            omInfo.setLinkNo("");
            omInfo.setIsXuni("");
            omInfo.setImMaterialType("");
            omInfo.setIsGenerate("0");
            omInfo.setExpressNo("");
            omInfo.setOmStutas("");
            omInfo.setOmsOrderid("");
            omInfo.setKclx("");
            omInfo.setPlanNum2("");

            omInfos.add(omInfo);
        }

        if (omInfos.size() > 0){
            omService.saveBatch(oms);
            omInfoService.saveBatch(omInfos);
            fanbaoService.generateSpsFJTask(code);
            fanbaoService.generateSpsFJTask(code2);

            epc.setAttr5(TASK_STATUS_YWC);
            joinEpcService.updateById(epc);
        }
    }
}
