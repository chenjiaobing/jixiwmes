package com.base.modules.wms.busi.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskFanbao;
import com.base.modules.wms.busi.mapper.BusiTaskFanbaoMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.comconf.entity.ComconfShift;
import com.base.modules.wms.comconf.service.IComconfShiftService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.STOCK_STATUS_ZY;

/**
 * @Description: SPS任务-分拣
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Slf4j
@Service
public class BusiTaskFanbaoServiceImpl extends ServiceImpl<BusiTaskFanbaoMapper, BusiTaskFanbao> implements IBusiTaskFanbaoService {

    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private ISysLogService logService;
    @Autowired
    private IBaseGoodsTransportStorService baseGoodsTransportStorService;
    @Autowired
    private IComconfShiftService comconfShiftService;

    @Override
    public void generateSpsFJTask(String omNo) {
        List<BaseGoods> goodsList = goodsService.list();
        Map<String, List<BaseGoods>> listMap = goodsList.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));
        BusiOm om = omService.getByOmNo(omNo);
        List<BusiOmInfo> omInfos = omInfoService.selectByMainId(omNo);
        List<BusiTaskFanbao> fjs = new ArrayList<>();
        for (BusiOmInfo omInfo : omInfos) {
            if ("1".equals(omInfo.getIsGenerate())){
                continue;
            }
            String goodsNo = omInfo.getMaterialCode();
            BigDecimal planNum = omInfo.getPlanNum();

            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getWarehouseCode,om.getWarehouseCode());
            qwStockWv.eq(BusiStockWv::getMaterialCode,goodsNo);
            qwStockWv.eq(BusiStockWv::getStorTypeNo,CommonConstant.BASE_STORETYPE_SPSFJQ);
            qwStockWv.gt(BusiStockWv::getStockNum,0);
            List<BusiStockWv> stockWvs = stockWvService.list(qwStockWv);

            BigDecimal tempPlanNum = omInfo.getPlanNum();

            if (CollectionUtils.isEmpty(stockWvs)) {
                continue;
            }

            for (BusiStockWv stockWv : stockWvs) {
                BigDecimal stockNum = stockWv.getStockNum();
                if (tempPlanNum.compareTo(stockNum) > 0){
                    stockService.saveFkc(stockWv.getUniqueNo(),stockNum,omNo);
                    tempPlanNum = tempPlanNum.subtract(stockNum);
                }else {
                    stockService.saveFkc(stockWv.getUniqueNo(),tempPlanNum,omNo);
                    tempPlanNum = BigDecimal.ZERO;
                    break;
                }
            }
            BusiStockWv stockWv = stockWvs.get(0);

            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_FANBAO, CommonConstant.TASK_TYPE_SPSFJ);
            BusiTaskFanbao fj = new BusiTaskFanbao();
            fj.setTaskNo(code);
            fj.setTaskType(CommonConstant.TASK_TYPE_SPSFJ);
            fj.setLinkName("");
            fj.setSourceType(stockWv.getStorTypeNo());

            fj.setSourceStorage(stockWv.getStorageCode());
            BaseBin bin = binService.getByBinNoOrRfid(stockWv.getStorageCode());
            fj.setBelongLine(bin.getBinGroup());
            List<BaseGoods> goodss = listMap.get(goodsNo);
            BaseGoods goods = goodss.get(0);
//            String storeType = imService.getWhStrategy(stockWv.getWarehouseCode(), CommonConstant.TASK_TYPE_SPSFJ, goods.getMaterialType(), stockWv.getStorageType(),"0",om.getOmType());
            BaseGoodsTransportStor trans = wmsGoodsUtil.getGoodsTrans(stockWv.getWarehouseCode(), stockWv.getMaterialCode(), stockWv.getSupplierCode(), "1310");

            fj.setTarType("1310");
            fj.setTarStorage(trans.getFixedBin());

            fj.setTaskNum(planNum);
            fj.setMaterialCode(goodsNo);
            fj.setMaterialName(omInfo.getMaterialName());
            fj.setTaskUnit(CommonConstant.DEFAULT_GOODS_UNIT);
            fj.setCompleteNum(new BigDecimal("0"));
            fj.setIsChange(0);

            String bc = WmsUtil.getBc(new Date());
            fj.setWorkClass(bc);
            fj.setReqUser(CommonConstant.USER_DATA_AUTH_ADMIN);
            fj.setReqTime(new Date());
            fj.setOperUser(CommonConstant.USER_DATA_AUTH_ADMIN);
            fj.setOperTime(new Date());
            fj.setStandardHour(BigDecimal.ZERO);
            // 根据计划数量计算工时数量
//            BigDecimal divide = imService.getWorkTime(planNum, goodsNo, om.getWarehouseCode(),CommonConstant.TASK_TYPE_SPSFJ);
            fj.setLimitHour(BigDecimal.ZERO);
            fj.setPriority("0");

            fj.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
            fj.setLinkNo(omNo);
            fj.setLinkLineItemNo(omInfo.getLineItemNo());
            String lineItemNo = generateTaskLineItemNo(omNo);
            fj.setLineItemNo(lineItemNo);

            fj.setSupplierCode(stockWv.getSupplierCode());
            fj.setSupplierName(stockWv.getSupplierName());
            fj.setImMaterialType(stockWv.getUseType());
            fj.setImBatchNo(stockWv.getImBatchNo());
            fj.setProduceBatchNo(stockWv.getProduceBatchNo());
            fj.setWarehouseCode(stockWv.getWarehouseCode());

            String stockNo = stockService.saveStock(stockWv,planNum,planNum,STOCK_STATUS_ZY);
            fj.setAttr4(stockNo);
            fjs.add(fj);

            omInfo.setIsGenerate("1");
        }
        this.saveBatch(fjs);
        omInfoService.updateBatchById(omInfos);
    }

    @Override
    public BusiTaskFanbao generateSpsFJTask(BusiOmInfo omInfo,BusiOm om) {
        String omNo = omInfo.getOmNo();
        if ("1".equals(omInfo.getIsGenerate())){
            return null;
        }
        String goodsNo = omInfo.getMaterialCode();
        BigDecimal planNum = omInfo.getPlanNum();

        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getWarehouseCode,om.getWarehouseCode());
        qwStockWv.eq(BusiStockWv::getMaterialCode,goodsNo);
        qwStockWv.eq(BusiStockWv::getStorTypeNo,CommonConstant.BASE_STORETYPE_SPSFJQ);
        qwStockWv.eq(BusiStockWv::getStorageType,CommonConstant.STOCK_STATUS_DFJ);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        List<BusiStockWv> stockWvs = stockWvService.list(qwStockWv);

        BigDecimal tempPlanNum = omInfo.getPlanNum();

        if (CollectionUtils.isEmpty(stockWvs)) {
            log.info("SPS生成未找到库存，查询条件：{},{},{},{}",om.getWarehouseCode(),goodsNo,CommonConstant.BASE_STORETYPE_SPSFJQ,CommonConstant.STOCK_STATUS_DFJ);
            JSONArray jsonArray = new JSONArray();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("whNo",om.getWarehouseCode());
            jsonObject.put("goodsNo",goodsNo);
            jsonObject.put("storTypeNo",CommonConstant.BASE_STORETYPE_SPSFJQ);
            jsonObject.put("storageType",CommonConstant.STOCK_STATUS_DFJ);
            jsonArray.add(jsonObject);
            logService.saveSFZData(jsonArray,"SPS生成","未找到库存",0);
            return null;
        }
        BigDecimal sum = stockWvs.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (planNum.doubleValue() > sum.doubleValue()){
            log.info("SPS生成库存不足，查询条件：{},{},{},{}",om.getWarehouseCode(),goodsNo,CommonConstant.BASE_STORETYPE_SPSFJQ,CommonConstant.STOCK_STATUS_DFJ);
            JSONArray jsonArray = new JSONArray();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("whNo",om.getWarehouseCode());
            jsonObject.put("goodsNo",goodsNo);
            jsonObject.put("storTypeNo",CommonConstant.BASE_STORETYPE_SPSFJQ);
            jsonObject.put("storageType",CommonConstant.STOCK_STATUS_DFJ);
            jsonArray.add(jsonObject);
            logService.saveSFZData(jsonArray,"SPS生成","库存不足",0);
            return null;
        }

        for (BusiStockWv stockWv : stockWvs) {
            BigDecimal stockNum = stockWv.getStockNum();
            if (tempPlanNum.compareTo(stockNum) > 0){
                stockService.saveFkc(stockWv.getUniqueNo(),stockNum,omNo);
                tempPlanNum = tempPlanNum.subtract(stockNum);
            }else {
                stockService.saveFkc(stockWv.getUniqueNo(),tempPlanNum,omNo);
                tempPlanNum = BigDecimal.ZERO;
                break;
            }
        }
        BusiStockWv stockWv = stockWvs.get(0);

        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_FANBAO, CommonConstant.TASK_TYPE_SPSFJ);
        BusiTaskFanbao fj = new BusiTaskFanbao();
        fj.setTaskNo(code);
        fj.setTaskType(CommonConstant.TASK_TYPE_SPSFJ);
        fj.setLinkName("");
        fj.setSourceType(stockWv.getStorTypeNo());

        fj.setSourceStorage(stockWv.getStorageCode());
        BaseBin bin = binService.getByBinNoOrRfid(stockWv.getStorageCode());
        fj.setBelongLine(bin.getBinGroup());
        BaseGoodsTransportStor trans = wmsGoodsUtil.getGoodsTrans(stockWv.getWarehouseCode(), stockWv.getMaterialCode(), stockWv.getSupplierCode(), "1310");
        fj.setTarType("1310");
        fj.setTarStorage(trans.getFixedBin());

        fj.setTaskNum(planNum);
        fj.setMaterialCode(goodsNo);
        fj.setMaterialName(omInfo.getMaterialName());
        fj.setTaskUnit(CommonConstant.DEFAULT_GOODS_UNIT);
        fj.setCompleteNum(new BigDecimal("0"));
        fj.setIsChange(0);

        String bc = WmsUtil.getBc(new Date());
        fj.setWorkClass(bc);
        fj.setReqUser(CommonConstant.USER_DATA_AUTH_ADMIN);
        fj.setReqTime(new Date());
        fj.setOperUser(CommonConstant.USER_DATA_AUTH_ADMIN);
        fj.setOperTime(new Date());
        fj.setStandardHour(BigDecimal.ZERO);
        // 根据计划数量计算工时数量
        fj.setLimitHour(BigDecimal.ZERO);
        fj.setPriority("0");

        fj.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        fj.setLinkNo(omNo);
        fj.setLinkLineItemNo(omInfo.getLineItemNo());
        String lineItemNo = generateTaskLineItemNo(omNo);
        fj.setLineItemNo(lineItemNo);

        fj.setSupplierCode(stockWv.getSupplierCode());
        fj.setSupplierName(stockWv.getSupplierName());
        fj.setImMaterialType(stockWv.getUseType());
        fj.setImBatchNo(stockWv.getImBatchNo());
        fj.setProduceBatchNo(stockWv.getProduceBatchNo());
        fj.setWarehouseCode(stockWv.getWarehouseCode());

        String stockNo = stockService.saveStock(stockWv,planNum,planNum,STOCK_STATUS_ZY);
        fj.setAttr4(stockNo);
        omInfo.setIsGenerate("1");
        return fj;
    }

    @Override
    public List<BusiTaskFanbao> generateSpsFJTask(List<BusiOmInfo> omInfos,BusiOm om) {
        if (omInfos == null || omInfos.isEmpty()){
            log.info("SPS生成bom为空");
            return new ArrayList<>();
        }
        long start = System.currentTimeMillis();
        List<String> goodsList = omInfos.stream().map(BusiOmInfo::getMaterialCode).collect(Collectors.toList());
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getWarehouseCode,om.getWarehouseCode());
        qwStockWv.in(BusiStockWv::getMaterialCode,goodsList);
        qwStockWv.eq(BusiStockWv::getStorTypeNo,CommonConstant.BASE_STORETYPE_SPSFJQ);
        qwStockWv.eq(BusiStockWv::getStorageType,CommonConstant.STOCK_STATUS_DFJ);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        List<BusiStockWv> stockWvsAll = stockWvService.list(qwStockWv);
        if (stockWvsAll == null || stockWvsAll.isEmpty()){
            log.info("SPS生成未找到库存，查询条件：{},{},{}",om.getWarehouseCode(),CommonConstant.BASE_STORETYPE_SPSFJQ,CommonConstant.STOCK_STATUS_DFJ);
            return new ArrayList<>();
        }
        List<String> binNoList = stockWvsAll.stream().map(BusiStockWv::getStorageCode).collect(Collectors.toList());
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.in(BaseBin::getBinNo,binNoList);
        qwBin.eq(BaseBin::getWarehouseCode,om.getWarehouseCode());
        List<BaseBin> binList = binService.list(qwBin);
        Map<String, List<BaseBin>> binMap = binList.stream().collect(Collectors.groupingBy(BaseBin::getBinNo, Collectors.toList()));
        Map<String, List<BusiStockWv>> stockMap = stockWvsAll.stream().collect(Collectors.groupingBy(BusiStockWv::getMaterialCode, Collectors.toList()));
        LambdaQueryWrapper<BaseGoodsTransportStor> qwTran = new LambdaQueryWrapper<>();
        qwTran.eq(BaseGoodsTransportStor::getWarehouseCode,om.getWarehouseCode());
        qwTran.in(BaseGoodsTransportStor::getMaterialCode,goodsList);
        qwTran.eq(BaseGoodsTransportStor::getStorTypeNo,"1310");
        List<BaseGoodsTransportStor> tranList = baseGoodsTransportStorService.list(qwTran);
        Map<String, List<BaseGoodsTransportStor>> tranMap = tranList.stream().collect(Collectors.groupingBy(BaseGoodsTransportStor::getMaterialCode, Collectors.toList()));
        List<ComconfShift> shifts = comconfShiftService.list();
        long end = System.currentTimeMillis();
        log.info("分拣任务前置查询耗时:"+ (end-start));
        List<BusiTaskFanbao> saveFjList = new ArrayList<>();
        List<BusiStock> savekcList = new ArrayList<>();
        long start1 = System.currentTimeMillis();

        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_FANBAO, CommonConstant.TASK_TYPE_SPSFJ);

        int j = 0;
        int j1 = 0;
        int i = 0;
        for (BusiOmInfo omInfo : omInfos) {
            String omNo = omInfo.getOmNo();
            if ("1".equals(omInfo.getIsGenerate())){
                return null;
            }
            String goodsNo = omInfo.getMaterialCode();
            BigDecimal planNum = omInfo.getPlanNum();
            BigDecimal tempPlanNum = omInfo.getPlanNum();
            List<BusiStockWv> stockWvs = stockMap.get(omInfo.getMaterialCode());
            if (CollectionUtils.isEmpty(stockWvs)) {
                log.info("SPS生成未找到库存，查询条件：{},{},{},{}",om.getWarehouseCode(),goodsNo,CommonConstant.BASE_STORETYPE_SPSFJQ,CommonConstant.STOCK_STATUS_DFJ);
                continue;
            }
            BigDecimal sum = stockWvs.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (planNum.doubleValue() > sum.doubleValue()){
                log.info("SPS生成库存不足，查询条件：{},{},{},{}",om.getWarehouseCode(),goodsNo,CommonConstant.BASE_STORETYPE_SPSFJQ,CommonConstant.STOCK_STATUS_DFJ);
                continue;
            }

            Map<String, List<BusiStockWv>> listMap = stockWvs.stream().collect(Collectors.groupingBy(BusiStockWv::getStorageCode, Collectors.toList()));
            for (Map.Entry<String, List<BusiStockWv>> entry : listMap.entrySet()) {
                List<BusiStockWv> stockWvs1 = entry.getValue();
                BigDecimal big = BigDecimal.ZERO;
                for (BusiStockWv stockWv : stockWvs1) {
                    BigDecimal stockNum = stockWv.getStockNum();
                    if (stockNum.compareTo(BigDecimal.ZERO) <= 0){
                        continue;
                    }
                    if (tempPlanNum.compareTo(stockNum) > 0){
                        BusiStock stock = new BusiStock();
                        BeanUtils.copyProperties(stockWv, stock);
                        stock.setAttr1("sps分拣占用");
                        stock.setImNo(omNo);
                        stock.setStockNum(stockNum.negate());
                        stock.setUseableNum(stockNum.negate());
                        savekcList.add(stock);

                        tempPlanNum = tempPlanNum.subtract(stockNum);
                        big = big.add(stockNum);
                    }else {
                        BusiStock stock = new BusiStock();
                        BeanUtils.copyProperties(stockWv, stock);
                        stock.setAttr1("sps分拣占用");
                        stock.setImNo(omNo);
                        stock.setStockNum(tempPlanNum.negate());
                        stock.setUseableNum(tempPlanNum.negate());
                        savekcList.add(stock);
                        big = big.add(tempPlanNum);
                        tempPlanNum = BigDecimal.ZERO;
                        break;
                    }
                }
                BusiStockWv stockWv1 = stockWvs1.get(0);
                BusiTaskFanbao fj = new BusiTaskFanbao();
                i++;
                fj.setTaskNo(code + i);
                fj.setTaskType(CommonConstant.TASK_TYPE_SPSFJ);
                fj.setLinkName("");
                fj.setSourceType(stockWv1.getStorTypeNo());

                fj.setSourceStorage(stockWv1.getStorageCode());
                List<BaseBin> bins = binMap.get(stockWv1.getStorageCode());
                if (bins != null && !bins.isEmpty()){
                    BaseBin bin = bins.get(0);
                    fj.setBelongLine(bin.getBinGroup());
                }
                List<BaseGoodsTransportStor> tarns = tranMap.get(omInfo.getMaterialCode());
                if (tarns != null && !tarns.isEmpty()) {
                    BaseGoodsTransportStor trans = tarns.get(0);
                    fj.setTarStorage(trans.getFixedBin());
                }
                fj.setTarType("1310");

                fj.setTaskNum(big);
                fj.setMaterialCode(goodsNo);
                fj.setMaterialName(omInfo.getMaterialName());
                fj.setTaskUnit(CommonConstant.DEFAULT_GOODS_UNIT);
                fj.setCompleteNum(new BigDecimal("0"));
                fj.setIsChange(0);

                String bc = WmsUtil.getBc(new Date(),shifts);
                fj.setWorkClass(bc);
                fj.setReqUser(CommonConstant.USER_DATA_AUTH_ADMIN);
                fj.setReqTime(new Date());
                fj.setOperUser(CommonConstant.USER_DATA_AUTH_ADMIN);
                fj.setOperTime(new Date());
                fj.setStandardHour(BigDecimal.ZERO);
                // 根据计划数量计算工时数量
                fj.setLimitHour(BigDecimal.ZERO);
                fj.setPriority("0");

                fj.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
                fj.setLinkNo(omNo);
                fj.setLinkLineItemNo(omInfo.getLineItemNo());
                if (om.getOmNo().equals(omNo)){
                    j += 10;
                    fj.setLineItemNo(j+"");
                }else{
                    j1 += 10;
                    fj.setLineItemNo(j1+"");
                }
                fj.setSupplierCode(stockWv1.getSupplierCode());
                fj.setSupplierName(stockWv1.getSupplierName());
                fj.setImMaterialType(stockWv1.getUseType());
                fj.setImBatchNo(stockWv1.getImBatchNo());
                fj.setProduceBatchNo(stockWv1.getProduceBatchNo());
                fj.setWarehouseCode(stockWv1.getWarehouseCode());
                fj.setLinkType(omInfo.getAttr4());

                BusiStock stockz = new BusiStock();
                BeanUtils.copyProperties(stockWv1, stockz);
                stockz.setStockNum(planNum);
                stockz.setUseableNum(planNum);
                stockz.setStorageType(STOCK_STATUS_ZY);
                String stockNo = WmsStockUtil.getUniqueNo(stockz);
                stockz.setUniqueNo(stockNo);
                savekcList.add(stockz);
                fj.setAttr4(stockNo);
                saveFjList.add(fj);
                if (tempPlanNum.compareTo(BigDecimal.ZERO) == 0){
                    break;
                }
            }
            omInfo.setIsGenerate("1");
        }
        long end1 = System.currentTimeMillis();
        log.info("分拣任务生成耗时:"+ (end1-start1));
        stockService.saveBatch(savekcList);
        return saveFjList;
    }


    public String generateTaskLineItemNo(String omNo){
        Page<BusiTaskFanbao> page = new Page<>(1, 1);
        QueryWrapper<BusiTaskFanbao> qw = new QueryWrapper<>();
        qw.eq("link_no",omNo);
        qw.last("ORDER BY cast(line_item_no as  DECIMAL (10, 0)) DESC");
        List<BusiTaskFanbao> taskIms = this.page(page,qw).getRecords();
        int lineItemNo = 10;
        if (taskIms != null && taskIms.size() > 0){
            lineItemNo += Integer.parseInt(taskIms.get(0).getLineItemNo()) ;
        }
        return lineItemNo + "";
    }

}
