package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.common.util.lwutil.constant.ReqTypeConstant;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiStockMapper;
import com.base.modules.wms.busi.mapper.BusiTaskYikuMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.service.impl.ConfStorTypeServiceImpl;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Service
@Slf4j
public class BusiStockServiceImpl extends ServiceImpl<BusiStockMapper, BusiStock> implements IBusiStockService {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private BusiTaskYikuMapper  busiTaskYikuMapper;
    @Autowired
    private BusiStockMapper stockMapper;
    @Autowired
    private IBusiTaskYikuHisService taskYikuHisService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseBomChildrenService bomChildrenService;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private IBusiTaskShengjuService taskShangjuService;

    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private IBusiStockWvService stockWvService;

    @Resource
    private IBusiStockSeqService stockSeqService;

    @Autowired
    private IBusiStockTrimLogService stockTrimLogService;
    @Autowired
    private IActBusinessService actBusinessService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private IBusiWorkService workService;
    @Autowired
    private IBusiWorkInfoService workInfoService;
    @Autowired
    private IBusiOmInfoService omInfoService;

    @Autowired
    private IBaseSupplyService supplyService;
    @Autowired
    private IBusiUnnormalService unnormalService;
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;

//    @Autowired
//    private BdtPushInterface bdtPushInterface;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private IBusiXxScanLogService xxScanLogService;

    @Autowired
    public IBaseBinService baseBinService;
    @Autowired
    private WmsBuisyikuUtil wmsBuisyikuUtil;

    @Autowired
    private IBusiStockService busiStockService;
    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private ConfStorTypeServiceImpl confStorTypeService;

    @Override
    public void deleteZW(String materialCode, String binNo, String batchNo, String stockStatusZw) {
        stockMapper.deleteZW(materialCode, binNo, batchNo, stockStatusZw);
    }
    @Override
    public String saveStock(BusiImInfo imInfo, BusiTaskIm taskIm, String stockType, BigDecimal storNum, BigDecimal useableNum) {
        // 新增在途库存状态，库存数量，托盘码

        String binNo = "";
        String storTypeNo = "";
        if (storNum.compareTo(BigDecimal.ZERO) >= 0) {
            binNo = taskIm.getTarStorage();
            storTypeNo = taskIm.getTarType();
        } else {
            binNo = taskIm.getSourceStorage();
            storTypeNo = taskIm.getSourceType();
        }

        BusiStockWv stockWv = new BusiStockWv();
        try{
            LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
            qwStock.eq(BusiStockWv::getUniqueNo, taskIm.getAttr4());
            stockWv = stockWvService.getOne(qwStock, false);
        }catch (Exception e){}

        BusiStock stock = new BusiStock();
        if (stockWv != null) {
            if (StringUtils.isBlank(stockWv.getBinv())) {
                stockWv.setBinv(taskIm.getBinv());
            }
            if (StringUtils.isNotBlank(stockType)) {
                stockWv.setStorageType(stockType);
            }
            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if (STOCK_STATUS_JY.equals(stockWv.getStorageType()) || STOCK_STATUS_TH.equals(stockWv.getStorageType()) || (STOCK_STATUS_BLP.equals(stockWv.getStorageType()) && TASK_TYPE_CHECK.equals(taskTypeCheck))) {
                useableNum = BigDecimal.ZERO;
            }
            BeanUtils.copyProperties(stockWv, stock);
        }else{
            stock.setStorageType(stockType);
        }
        stock.setBinv(taskIm.getBinv());
        stock.setMaterialCode(taskIm.getMaterialCode());
        try {
            LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseGoods::getMaterialCode, taskIm.getMaterialCode());
            BaseGoods baseGoods = baseGoodsService.getOne(qw);
            stock.setBarCode(baseGoods.getBarCode());
        } catch (Exception e) {

        }
        stock.setMaterialName(taskIm.getMaterialName());

        BaseBin bin = binService.getByBinNoOrRfid(binNo);

        if (bin == null) {
            stock.setStorageCode(binNo);
        } else {
            stock.setStorageCode(bin.getBinNo());
        }
        stock.setStorTypeNo(storTypeNo);

        ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), storTypeNo, null, null, null, null, null, null, null, null);

        stock.setStorTypeName(confStockTye.getStorTypeName());

        stock.setSupplierCode(taskIm.getSupplierCode());
        stock.setSupplierName(taskIm.getSupplierName());
        stock.setProduceBatchNo(taskIm.getProduceBatchNo());
        stock.setImBatchNo(taskIm.getImBatchNo());
        stock.setStockNum(storNum);
        stock.setUseableNum(useableNum);

        stock.setStackNo(taskIm.getStackNo());
        stock.setUnit(taskIm.getTaskUnit());
        if (StringUtils.isNotBlank(stockType)) {
            stock.setStorageType(stockType);
        }
        stock.setImNo(taskIm.getLinkNo());
        stock.setWarehouseCode(taskIm.getWarehouseCode());
        stock.setUseType(taskIm.getImGoodsType());
        stock.setFxFlag(taskIm.getFxFlag());
        stock.setImDate(taskIm.getImDate());
        String stockNo = WmsStockUtil.getUniqueNo(stock);
        stock.setUniqueNo(stockNo);
        stock.setOmsOrderid(taskIm.getOmsOrderid());
        stockMapper.insert(stock);
//        Boolean zdjy = wmsCheckUtil.getZdjy();
//        if (zdjy) {
//            try {
//                executor.execute(new Runnable() {
//                    @Override
//                    public void run() {
//
//                        //推送库存
//                        bdtPushInterface.pashStockWvList(stock);
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
        return stockNo;
    }

    @Override
    public String saveStock(BusiTaskFanbao taskIm, String stockType, BigDecimal storNum, BigDecimal useableNum) {
        // 新增在途库存状态，库存数量，托盘码
        String binNo = "";
        String storTypeNo = "";

        binNo = taskIm.getTarStorage();
        storTypeNo = taskIm.getTarType();

        BusiStock stock = new BusiStock();
        stock.setMaterialCode(taskIm.getMaterialCode());
        stock.setMaterialName(taskIm.getMaterialName());
        try {
            LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseGoods::getMaterialCode, taskIm.getMaterialCode());
            BaseGoods baseGoods = baseGoodsService.getOne(qw);
            stock.setBarCode(baseGoods.getBarCode());
        } catch (Exception e) {

        }
        BaseBin bin = binService.getByBinNoOrRfid(binNo);

        if (bin == null) {
            stock.setStorageCode(binNo);
        } else {
            stock.setStorageCode(bin.getBinNo());
        }
        stock.setStorTypeNo(storTypeNo);

        ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), storTypeNo, null, null, null, null, null, null, null, null);

        if (confStockTye != null) {
            stock.setStorTypeName(confStockTye.getStorTypeName());
        }

        stock.setSupplierCode(taskIm.getSupplierCode());
        stock.setSupplierName(taskIm.getSupplierName());
        stock.setProduceBatchNo(taskIm.getProduceBatchNo());
        stock.setImBatchNo(taskIm.getImBatchNo());
        stock.setStockNum(storNum);
        stock.setUseableNum(useableNum);
        stock.setStackNo(taskIm.getStackNo());
        stock.setUnit(taskIm.getTaskUnit());
        stock.setStorageType(stockType);
        stock.setImNo(taskIm.getLinkNo());
        stock.setWarehouseCode(taskIm.getWarehouseCode());
        stock.setUseType(taskIm.getImGoodsType());
        String stockNo = WmsStockUtil.getUniqueNo(stock);
        stock.setUniqueNo(stockNo);
        stockMapper.insert(stock);
        return stockNo;
    }

    @Override
    public String saveStock(BusiStockWv stockWv, BigDecimal stockNum, BigDecimal useableNum, String storageTyp) {
        BusiStock stockz = new BusiStock();
        BeanUtils.copyProperties(stockWv, stockz);
        stockz.setStockNum(stockNum);
        stockz.setUseableNum(useableNum);
        stockz.setStorageType(storageTyp);
        String stockNo = WmsStockUtil.getUniqueNo(stockz);
        stockz.setUniqueNo(stockNo);
        try {
            LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseGoods::getMaterialCode, stockz.getMaterialCode());
            BaseGoods baseGoods = baseGoodsService.getOne(qw);
            stockz.setBarCode(baseGoods.getBarCode());
        } catch (Exception e) {

        }

        save(stockz);
        return stockNo;
    }

    @Override
    public BigDecimal getSumStockNumByStackNo(String tarStorage, String stockType, String stackNo) {
        return stockMapper.getSumStockNumByStackNo(tarStorage, stockType, stackNo);
    }

    @Override
    public List<BusiStock> getMergeStock(String materialCode) {
        return stockMapper.getMergeStock(materialCode);
    }

    @Override
    public List<BusiStock> getStockDetailList(BusiStock busiStock) {
        return stockMapper.getStockDetailList(busiStock);
    }

    @Override
    public IPage<BusiStock> getViewPage(Page<BusiStock> page, BusiStock busiStock) {
        return stockMapper.getViewPage(page, busiStock);
    }

    @Override
    public IPage<BusiStock> getStockTotal(Page<BusiStock> page, BusiStock busiStock) {
        return stockMapper.getStockTotal(page, busiStock);
    }

    @Override
    public BusiStock getViewPage2(String imNo) {
        return stockMapper.getViewPage2(imNo);
    }

    @Override
    public List<BusiStock> getJyStockByImNoAndGoods(String imNo, String materialCode) {
        return stockMapper.getJyStockByImNoAndGoods(imNo, materialCode);
    }

    @Override
    public List<BusiStock> getMergeJyStockByImNoGoodsNo(String imNo, String materialCode) {
        return stockMapper.getMergeJyStockByImNoGoodsNo(imNo, materialCode);
    }

    @Override
    public Integer getBinIsFull(String warehouseCode, String supplierCode) {
        return stockMapper.getBinIsFull(warehouseCode, supplierCode);
    }

    @Override
    public Integer getCountByBinNo(String binNo) {
        return stockMapper.getCountByBinNo(binNo);
    }

    @Override
    public List<BusiStock> getStockByBinNoAndStackNo(String sourceStorage, String stackNo, String materialCode) {
        return stockMapper.getStockByBinNoAndStackNo(sourceStorage, stackNo, materialCode);
    }

    @Override
    public void yikuUpdateStock(String id, String newGoodsNo) {
        BusiTaskYiku yiku = busiTaskYikuMapper.selectById(id);
        yikuUpdateStock1(yiku,newGoodsNo);
    }

    @Override
    public void yikuUpdateStock1(BusiTaskYiku yiku, String newGoodsNo) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (Objects.isNull(login)){
            login = new LoginUser();
            login.setWorkNo("admin");
            login.setUsername("admin");
        }
        BaseContainerType containerType = containerTypeService.getByStackNo(yiku.getStackNo());
        BaseContainerType tarContainerType = containerTypeService.getByStackNo(yiku.getTarStackNo());

        if (containerType != null) {
            yiku.setStackNo(containerType.getContainerNo());
        }

        if (tarContainerType != null) {
            yiku.setTarStackNo(tarContainerType.getContainerNo());
        }

        if (BASE_YKLX_XBTK.equals(yiku.getLinkType())) {

            BigDecimal completeNum = yiku.getCompleteNum();

            if (completeNum.compareTo(yiku.getTaskNum()) != 0) {
                BusiTaskIm taskIm = new BusiTaskIm();
                BeanUtils.copyProperties(yiku, taskIm);
                // 上报异常
                unnormalService.generateUnnormalslyc(taskIm, UNNORMAL_DESC_XBTHSLBF, UNNORMAL_TYPE_FHSLBF);
            }

            List<BusiStockWv> zyStockWvs = stockWvService.getByStackNo(yiku.getStackNo(), STOCK_STATUS_ZY);

            BusiStockWv store = zyStockWvs.get(0);

            List<BusiStockWv> binStockNum = stockWvService.getByBinNo(yiku.getSourceStorage(), STOCK_STATUS_LP);

            BigDecimal temp = completeNum;
            BigDecimal big = BigDecimal.ZERO;

            // 将线边记录的良品库存移动
            boolean flag = false;
            for (BusiStockWv lpkc : binStockNum) {
                BigDecimal lpBig = BigDecimal.ZERO;
                if (completeNum.compareTo(lpkc.getStockNum()) <= 0) {
                    lpBig = completeNum;
                    big = big.add(completeNum);
                    temp = BigDecimal.ZERO;
                    this.saveFkc(lpkc.getUniqueNo(), completeNum, yiku.getTaskNo());
                    flag = true;
                } else {
                    lpBig = lpkc.getStockNum();
                    temp = temp.subtract(lpkc.getStockNum());
                    big = big.add(lpkc.getStockNum());
                    this.saveFkc(lpkc.getUniqueNo(), lpkc.getStockNum(), yiku.getTaskNo());
                }

                // 在目的地插入良品库存
                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(store, newStock1);
                newStock1.setStockNum(lpBig);
                newStock1.setStackNo(yiku.getTarStackNo());
                newStock1.setUseableNum(lpBig);
                newStock1.setStorageCode(login.getWorkNo());
                newStock1.setStorageType(STOCK_STATUS_LP);
                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);
                newStock1.setCreateTime(null);
                newStock1.setCreateBy(null);
                this.save(newStock1);

                if (flag) {
                    break;
                }
            }

            String stockNo = null;
            // 在目的地插入占用库存
            if (temp.compareTo(BigDecimal.ZERO) > 0) {
                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(store, newStock1);
                newStock1.setStockNum(temp);
                newStock1.setStackNo(yiku.getTarStackNo());
                newStock1.setUseableNum(temp);
                newStock1.setStorageCode(login.getWorkNo());
                stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);
                newStock1.setCreateTime(null);
                newStock1.setCreateBy(null);
                this.save(newStock1);
            }

            BigDecimal zyNum = store.getStockNum();

            // 在源仓位插入占用负库存
            this.saveFkc(store.getUniqueNo(), store.getStockNum(), yiku.getTaskNo());

            // 实际下线的数量
            if (zyNum.compareTo(temp) > 0) {
                BusiStock stockXX = new BusiStock();
                BeanUtils.copyProperties(store, stockXX);
                stockXX.setStockNum(zyNum.subtract(temp));
                stockXX.setUseableNum(BigDecimal.ZERO);
                stockXX.setStackNo(null);
                stockXX.setStorageType(STOCK_STATUS_XX);
                stockXX.setStackNo("xx00001");
                stockNo = WmsStockUtil.getUniqueNo(stockXX);
                stockXX.setUniqueNo(stockNo);
                save(stockXX);
            }

            yiku.setOperUser(login.getWorkNo());
            yiku.setOperTime(new Date());


            yiku.setAttr3(stockNo);
            yiku.setAttr4(stockNo);
            busiTaskYikuMapper.updateById(yiku);

        } else {
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo, yiku.getStackNo());
            qwStockWv.eq(BusiStockWv::getMaterialCode, yiku.getMaterialCode());
            if (StringUtils.isNotBlank(yiku.getAttr1())) {
                qwStockWv.eq(BusiStockWv::getStorageType, yiku.getAttr1());
            }
            if (StringUtils.isNotBlank(yiku.getUseType())) {
                qwStockWv.eq(BusiStockWv::getUseType, yiku.getUseType());
            }
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> stores = stockWvService.list(qwStockWv);

            if (stores == null || stores.size() == 0) {
                throw new JeecgBootException("S016(01):未找到对应库存");
            }

            BusiStockWv store = stores.get(0);

            BigDecimal stockNum = store.getStockNum();
            yiku.setAttr4(store.getUniqueNo());
            BigDecimal taskNum = yiku.getCompleteNum();

            if (stockNum.compareTo(taskNum) < 0) {
                throw new JeecgBootException(String.format("S016(02):移库数量不能大于:%s",stockNum));
            }

            // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息
            LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
            qwTaskfl.eq(BusiTaskIm::getAttr4, store.getUniqueNo());
            qwTaskfl.eq(BusiTaskIm::getStackNo, store.getStackNo());
            qwTaskfl.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC);
            qwTaskfl.apply("task_num > complete_num");
            List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
            Map<String, List<BusiTaskIm>> taskMap = flTaskIms.stream().collect(Collectors.groupingBy(BusiTaskIm::getTaskType, Collectors.toList()));
            List<BusiTaskIm> taskIms = taskMap.get(TASK_TYPE_JIANYAN);
            if (taskIms != null && taskMap.size() > 0) {
                throw new JeecgBootException("S016(03):请先完成检验任务");
            }
            BaseBin bin = null;
            if (StringUtil.isNotEmpty(yiku.getTarStorage())) {
                bin = binService.getByBinNoOrRfid(yiku.getTarStorage());
                if (bin == null) {
                    throw new JeecgBootException("S016(04):仓位不存在");
                }
            }
            if (store.getStockNum().compareTo(taskNum) < 0) {
                taskNum = store.getStockNum();
                yiku.setCompleteNum(taskNum);
            }

            if (yiku.getTaskNum() == null || yiku.getTaskNum().compareTo(BigDecimal.ZERO) == 0) {
                yiku.setTaskNum(yiku.getCompleteNum());
            }

            if (taskNum.compareTo(yiku.getTaskNum()) != 0 && yiku.getSourceType().equals(BASE_STORETYPE_XIANBIAN)) {
                BusiTaskIm taskIm = new BusiTaskIm();
                BeanUtils.copyProperties(yiku, taskIm);
                // 上报异常
                unnormalService.generateUnnormalslyc(taskIm, UNNORMAL_DESC_XBTHSLBF, UNNORMAL_TYPE_FHSLBF);
            } else if (taskNum.compareTo(yiku.getTaskNum()) != 0) {
                BusiTaskIm taskIm = new BusiTaskIm();
                BeanUtils.copyProperties(yiku, taskIm);
                // 上报异常
                unnormalService.generateUnnormalslyc(taskIm, UNNORMAL_DESC_YKRWSLBF, UNNORMAL_TYPE_FHSLBF);
            }

            yiku.setOperUser(login.getWorkNo());
            yiku.setOperTime(new Date());

            this.saveFkc(store.getUniqueNo(), taskNum, yiku.getTaskNo());

            BusiStock newStock1 = new BusiStock();
            BeanUtils.copyProperties(store, newStock1);
            newStock1.setStockNum(taskNum);
//            newStock1.setStackNo(yiku.getTarStackNo());
            newStock1.setUseableNum(taskNum);
            if (BASE_YKLX_BLPTK.equals(yiku.getLinkType())) {
                newStock1.setStorageType(STOCK_STATUS_BLP);
            }

            if (StringUtil.isNotEmpty(yiku.getTarWhNo())) {
                newStock1.setWarehouseCode(yiku.getTarWhNo());
            }
            if (StringUtil.isNotEmpty(yiku.getTarGoodsNo())) {
                newStock1.setMaterialCode(yiku.getTarGoodsNo());
            }
            if (StringUtil.isNotEmpty(yiku.getTarGoodsName())) {
                newStock1.setMaterialName(yiku.getTarGoodsName());
            }
            if (StringUtil.isNotEmpty(yiku.getTarSuplyCode())) {
                newStock1.setSupplierCode(yiku.getTarSuplyCode());
            }
            if (StringUtil.isNotEmpty(yiku.getTarSuplyName())) {
                newStock1.setSupplierName(yiku.getTarSuplyName());
            }
            if (StringUtil.isNotEmpty(yiku.getTarImBatchNo())) {
                newStock1.setImBatchNo(yiku.getTarImBatchNo());
            }
            if (StringUtil.isNotEmpty(yiku.getTarProduceBatchNo())) {
                newStock1.setProduceBatchNo(yiku.getTarProduceBatchNo());
            }
            if (StringUtil.isNotEmpty(yiku.getTarStackNo())) {
                newStock1.setStackNo(yiku.getTarStackNo());
            }
            if (StringUtil.isNotEmpty(yiku.getTarStorage())) {
                if (bin != null) {
                    ConfStorType confStorType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
                    newStock1.setWarehouseCode(bin.getWarehouseCode());
                    if (confStorType != null) {
                        newStock1.setStorTypeName(confStorType.getStorTypeName());
                    }
                    newStock1.setStorTypeNo(bin.getGoodsStorTypeNo());
                    newStock1.setStorageCode(bin.getBinNo());
                    if (StringUtils.isBlank(yiku.getTarWhNo())) {
                        yiku.setTarWhNo(bin.getWarehouseCode());
                    }
                }else{
                    newStock1.setStorageCode(yiku.getTarStorage());
                }
            } else {
                newStock1.setStorageCode(login.getWorkNo());
            }
            String stockNo = WmsStockUtil.getUniqueNo(newStock1);
            newStock1.setUniqueNo(stockNo);
            if (StringUtil.isNotEmpty(newGoodsNo)) {
                newStock1.setMaterialCode(newGoodsNo);
                BaseGoods goods = wmsGoodsUtil.getGoods(newGoodsNo);
                if (goods != null) {
                    newStock1.setMaterialName(goods.getMaterialName());
                }
            }
            this.save(newStock1);

            BigDecimal temp = taskNum;

            if (!BASE_YKLX_BLPTK.equals(yiku.getLinkType())) {
                for (Map.Entry<String, List<BusiTaskIm>> entry : taskMap.entrySet()) {
                    List<BusiTaskIm> value = entry.getValue();
                    for (BusiTaskIm fl : value) {
                        if (STOCK_STATUS_LP.equals(store.getStorageType())){
                            if (TASK_TYPE_JIPEI.equals(fl.getTaskType())){
                                continue;
                            }
                        }
                        BigDecimal big = fl.getTaskNum().subtract(fl.getCompleteNum());
                        BigDecimal big1 = fl.getTaskNum();
                        if (big.compareTo(BigDecimal.ZERO) > 0) {
                            if (temp.compareTo(BigDecimal.ZERO) > 0) {
                                if (temp.compareTo(big) >= 0) {
                                    copyTask(fl, big, newStock1);
                                    fl.setTaskNum(big1.subtract(big));
                                    fl.setTaskStatus(TASK_STATUS_YWC);
                                    fl.setRemark(String.format("移库取消数量：%s", big));
                                    taskImService.updateById(fl);
                                    temp = temp.subtract(big);
                                    if (temp.compareTo(BigDecimal.ZERO) == 0){
                                        break;
                                    }
                                } else {
                                    copyTask(fl, temp, newStock1);
                                    fl.setTaskNum(big1.subtract(temp));
                                    fl.setRemark(String.format("移库取消数量：%s", temp));
                                    if (fl.getTaskNum().compareTo(fl.getCompleteNum()) == 0){
                                        fl.setTaskStatus(TASK_STATUS_YWC);
                                    }
                                    taskImService.updateById(fl);
                                    temp = BigDecimal.ZERO;
                                    break;
                                }
                            }
                        } else {
                            fl.setTaskNum(big1.subtract(big));
                            fl.setTaskStatus(TASK_STATUS_YWC);
                            fl.setRemark(String.format("移库取消数量：%s", big));
                            taskImService.updateById(fl);
                        }
                    }
                }
            }

            yiku.setAttr3(stockNo);
            yiku.setAttr4(stockNo);
            busiTaskYikuMapper.updateById(yiku);
        }
    }


    @Override
    public IPage<BusiStock> getListkccx(Page<BusiStock> page, Map<String, Object> params) {
            return page.setRecords(stockMapper.getListkccx(page, params));
    }

    public void copyTask(BusiTaskIm source, BigDecimal taskNum, BusiStock stock) {
        BusiTaskIm tarTask = new BusiTaskIm();
        BeanUtils.copyProperties(source, tarTask);
        String taskNo = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
        String lineItemNo = this.generateTaskLineItemNo(tarTask.getLinkNo(), tarTask.getLinkType());

        tarTask.setId(null);
        tarTask.setCreateBy(null);
        tarTask.setCreateTime(null);
        tarTask.setUpdateBy(null);
        tarTask.setUpdateTime(null);
        tarTask.setTaskNum(taskNum);
        tarTask.setTaskNo(taskNo);
        tarTask.setLineItemNo(lineItemNo);
        tarTask.setCompleteNum(BigDecimal.ZERO);
        tarTask.setStackNo(stock.getStackNo());
        tarTask.setSourceType(stock.getStorTypeNo());
        tarTask.setSourceStorage(stock.getStorageCode());
        tarTask.setAttr4(stock.getUniqueNo());
        tarTask.setTaskStatus(TASK_STATUS_WWC);
        tarTask.setAttr3(null);
        tarTask.setRemark("移库生成");
        taskImService.save(tarTask);
    }
    public String generateTaskLineItemNo(String omNo, String linkType){

        Page<BusiTaskIm> page = new Page<>(1, 1);
        QueryWrapper<BusiTaskIm> qw = new QueryWrapper<>();
        qw.eq("link_no",omNo);
        qw.last("ORDER BY cast(line_item_no as  DECIMAL (10, 0)) DESC");
        List<BusiTaskIm> taskIms = taskImService.page(page,qw).getRecords();
        int lineItemNo = 10;
        if (taskIms != null && taskIms.size() > 0){
            lineItemNo += Integer.parseInt(taskIms.get(0).getLineItemNo()) ;
        }
        return lineItemNo + "";
    }

    @Override
    public void fulfilYiku(String id, String newGoodsNo) {
        BusiTaskYiku yiku = busiTaskYikuMapper.selectById(id);
        fulfilYiku1(yiku,newGoodsNo);
    }

    @Override
    public void fulfilYiku1(BusiTaskYiku yiku, String newGoodsNo) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String materialName = "";
        String tarStorage = yiku.getTarStorage();
        BaseBin bin = binService.getByBinNoOrRfid(tarStorage);
        if (bin == null) {
            throw new JeecgBootException("S016(05):仓位不存在");
        }

        LambdaQueryWrapper<BusiStockWv> qwStore1 = new LambdaQueryWrapper<>();
        qwStore1.ne(BusiStockWv::getStorageCode, yiku.getOperUser());
        qwStore1.ne(BusiStockWv::getStorageCode, bin.getBinNo());
        qwStore1.eq(BusiStockWv::getStackNo, yiku.getTarStackNo());
        qwStore1.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> list1 = stockWvService.list(qwStore1);
        if (list1 != null && !list1.isEmpty()){
            BusiStockWv stockWv = list1.get(0);
            throw new JeecgBootException(String.format("S016(06):移库扫描的目标托盘码在仓位:%s有库存，请更换其他空器具！",stockWv.getStorageCode()));
        }

        LambdaQueryWrapper<BusiStockWv> qwStore = new LambdaQueryWrapper<>();
        qwStore.eq(BusiStockWv::getMaterialCode, yiku.getMaterialCode());
        qwStore.eq(BusiStockWv::getStorageCode, yiku.getOperUser());
        qwStore.eq(BusiStockWv::getStackNo, yiku.getTarStackNo());
        qwStore.gt(BusiStockWv::getStockNum, 0);

        yiku.setTarType(bin.getGoodsStorTypeNo());
        if (StringUtils.isBlank(yiku.getTarWhNo())) {
            yiku.setTarWhNo(bin.getWarehouseCode());
        }

        List<BusiStockWv> list = stockWvService.list(qwStore);
        for (BusiStockWv stockWv : list) {

            this.saveFkc(stockWv.getUniqueNo(), stockWv.getStockNum(), null);

            BusiStock stock = new BusiStock();
            BeanUtils.copyProperties(stockWv, stock);

            String goodsStorTypeNo = bin.getGoodsStorTypeNo();
            ConfStorType confStorType = wmsRedisUtil.queryStorType(goodsStorTypeNo, stock.getWarehouseCode());
            stock.setStorageCode(bin.getBinNo());
            stock.setWarehouseCode(bin.getWarehouseCode());
            if (STOCK_STATUS_XX.equals(stockWv.getStorageType())){
                stock.setStorageType(confStorType.getStockType());
            }
            stock.setStorTypeNo(bin.getGoodsStorTypeNo());
            stock.setStorTypeName(confStorType.getStorTypeName());
            if (StringUtil.isNotEmpty(newGoodsNo)) {
                stock.setMaterialCode(newGoodsNo);
                BaseGoods goods = wmsGoodsUtil.getGoods(newGoodsNo);
                if (goods != null) {
                    materialName = goods.getMaterialName();
                    stock.setMaterialName(materialName);
                }

            }
            String stockNo = WmsStockUtil.getUniqueNo(stock);
            stock.setUniqueNo(stockNo);
            this.save(stock);

            // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息
            LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
            qwTaskfl.eq(BusiTaskIm::getStackNo, stock.getStackNo());
            qwTaskfl.eq(BusiTaskIm::getSourceStorage, yiku.getOperUser());
            qwTaskfl.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC);
            List<BusiTaskIm> taskIms = taskImService.list(qwTaskfl);
            for (BusiTaskIm taskIm : taskIms) {
                taskIm.setAttr4(stockNo);
                taskIm.setSourceType(stock.getStorTypeNo());
                taskIm.setSourceStorage(stock.getStorageCode());
                taskImService.updateById(taskIm);
            }

//            try {
//                executor.execute(new Runnable() {
//                    @Override
//                    public void run() {
//                        //查询项目区分字典
//                        if (wmsCheckUtil.getZdjy()) {
//                            //推送库存
//                            bdtPushInterface.pashStockWvList(stock);
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
        }

        BaseContainerType containerType = wmsContainerUtil.getByStackNo(yiku.getTarStackNo());
        if (containerType != null) {
            containerType.setNowAddr(bin.getBinNo());
            containerTypeService.updateById(containerType);
        }

        yiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
        busiTaskYikuMapper.updateById(yiku);

        BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
        BeanUtils.copyProperties(yiku, yikuHis);
        yikuHis.setId("");
        yikuHis.setCreateBy("");
        yikuHis.setCreateTime(null);
        yikuHis.setUpdateBy("");
        yikuHis.setUpdateTime(null);
        if(StringUtil.isNotEmpty(newGoodsNo)){
            yikuHis.setMaterialCode(newGoodsNo);
            yikuHis.setMaterialName(materialName);
        }
        taskYikuHisService.save(yikuHis);

    }

    @Override
    public IPage<BusiStock> getStockListPage(Page<BusiStock> page, BusiStock busiStock) {
        return stockMapper.getStockListPage(page, busiStock);
    }

    @Override
    public IPage<BusiStock> getSXFreezeZero(Page<BusiStock> page,BusiStock busiStock) {
        return stockMapper.getSXFreezeZero(page,busiStock);
    }

    @Override
    public IPage<BusiStock> getgoodsBystock(Page<BusiStock> page, BusiStock busiStock) {
        return stockMapper.getgoodsBystock(page, busiStock);
    }

    @Override
    public Integer getZjcBinIsFull(String zjcNo) {
        return stockMapper.getZjcBinIsFull(zjcNo);
    }

    @Override
    public Integer getGoodsNum(String materialCode, String supplierCode) {
        return stockMapper.getGoodsNum(materialCode, supplierCode);
    }


    @Override
    public void updateXbStock(String mesNo, String macId, String macNo, Map<String, List<BaseGoods>> goodsMap, String isSps) {

        log.info("开始执行扣减库存逻辑，当前工位：{}", macId);

        BusiPlan plan = planService.getByMesNo(mesNo);
        String warehouseCode = plan.getWarehouseCode();
        // 有bom 查询对应bom子件的库存
        List<BaseBomChildren> bomChildrens = bomChildrenService.listGroup(mesNo, macId);
        // 根据当前工位查询需要扣除库存的物料
        for (BaseBomChildren bomChildren : bomChildrens) {
            String sonNo1 = bomChildren.getSonNo1();
            // 一个总成需要的数量
            // 子件数量
            BigDecimal big3 = new BigDecimal(bomChildren.getBomNum());

            boolean flag = false;

            String oneBinNo = sysDictService.queryDictTextByKey(DICT_XIANBIAN_BIN, BUSI_XIANBIAN_FIRST_BIN);
            if (StringUtils.isBlank(oneBinNo)) {
                oneBinNo = BUSI_XIANBIAN_BIN_ONE;
            }

            if (!oneBinNo.equalsIgnoreCase(macId)) {

                int attr4 = plan.getAttr4() != null ? Integer.parseInt(plan.getAttr4()) : 0;

                LambdaQueryWrapper<BusiXxScanLog> qwXx = new LambdaQueryWrapper<>();
                qwXx.eq(BusiXxScanLog::getAttr4, mesNo);
                qwXx.eq(BusiXxScanLog::getBinNo, macNo);
                qwXx.eq(BusiXxScanLog::getScanType, BUSI_SCAN_TYPE_RBGD);
                qwXx.eq(BusiXxScanLog::getAttr1, BUSI_DEFAULT_STATUS_2);
                int xxCount = xxScanLogService.count(qwXx);
                if (xxCount >= attr4) {
                    int count = bomChildrenService.checkNeedGoods(plan.getNeedDate(), sonNo1, macId);
                    if (count == 0) {
                        flag = true;
                    }
                }
            }
            updateStock2(warehouseCode, sonNo1, big3, StringUtil.replaceLR(bomChildren.getVspvb()), BASE_DEFAULT_factory_1000, flag, mesNo, goodsMap, isSps);
            log.info("结束执行扣减库存逻辑，当前工位：{},物料编码：{},扣减数量：{}", bomChildren.getVspvb(), bomChildren.getSonNo1(), big3);
        }

        log.info("结束执行扣减库存逻辑");
    }

    public String updateStock2(String warehouseCode, String materialCode, BigDecimal big3, String storageCode, String storTypeNo, boolean flag, String mesNo, Map<String, List<BaseGoods>> goodsMap, String isSps) {
        List<BaseGoods> goodss = goodsMap.get(materialCode);
        BaseGoods goods = goodss.get(0);
        String property = goods.getGoodsProperty();

        LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
        qwStockWv2.eq(BusiStockWv::getWarehouseCode, warehouseCode);
        qwStockWv2.eq(BusiStockWv::getMaterialCode, materialCode);
        qwStockWv2.eq(BusiStockWv::getStorTypeNo, storTypeNo);
        if (GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps)) {
            qwStockWv2.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
        } else {
            qwStockWv2.eq(BusiStockWv::getStorageType, STOCK_STATUS_TEMP);
        }
        qwStockWv2.likeRight(BusiStockWv::getStorageCode, storageCode);
        qwStockWv2.gt(BusiStockWv::getStockNum, 0);
        qwStockWv2.orderByAsc(BusiStockWv::getUpdateTime);
        List<BusiStockWv> stocks = stockWvService.list(qwStockWv2);


        String unique = "";
        BusiStock stock1 = new BusiStock();
        for (BusiStockWv stock : stocks) {
            unique = stock.getUniqueNo(); // 库存唯一编号
            BigDecimal stockNum = stock.getStockNum();
            BeanUtils.copyProperties(stock, stock1);

            BusiStock stockXx = new BusiStock();
            BeanUtils.copyProperties(stock, stockXx);

            if (big3.subtract(stockNum).compareTo(BigDecimal.ZERO) > 0) {
                saveFkc(stock.getUniqueNo(), stockNum, null);
                // 下线数量
                stockXx.setStockNum(stockNum);
                stockXx.setUseableNum(BigDecimal.ZERO);
                if (GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps)) {
                    stockXx.setStorageType(STOCK_STATUS_ZY);
                } else {
                    stockXx.setStorageType(STOCK_STATUS_TEMPXX);
                }
                stockXx.setStackNo(mesNo);
                String stockNo = WmsStockUtil.getUniqueNo(stockXx);
                stockXx.setUniqueNo(stockNo);
                big3 = big3.subtract(stockNum);
                this.save(stockXx);
                // 盛具为空时生成盛具回空任务
                if (!(GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps))) {
                    taskShangjuService.generateShangjuhuikong(stock1);
                }
            } else {
                saveFkc(stock.getUniqueNo(), big3, null);
                // 下线数量
                stockXx.setStockNum(big3);
                stockXx.setUseableNum(BigDecimal.ZERO);
                if (GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps)) {
                    stockXx.setStorageType(STOCK_STATUS_ZY);
                } else {
                    stockXx.setStorageType(STOCK_STATUS_TEMPXX);
                }
                stockXx.setStackNo(mesNo);
                String stockNo = WmsStockUtil.getUniqueNo(stockXx);
                stockXx.setUniqueNo(stockNo);
                this.save(stockXx);
                if (big3.compareTo(stockNum) == 0) {
                    // 盛具为空时生成盛具回空任务
                    if (!(GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps))) {
                        taskShangjuService.generateShangjuhuikong(stock1);
                    }
                }
                big3 = BigDecimal.ZERO;
                break;
            }
        }
        // 切换车型的时候把现有库存移走同时清空临时库存
        if (flag && !(GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps))) {
            LambdaQueryWrapper<BusiStockWv> qwStockWv3 = new LambdaQueryWrapper<>();
            qwStockWv3.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            qwStockWv3.eq(BusiStockWv::getMaterialCode, materialCode);
            qwStockWv3.eq(BusiStockWv::getStorTypeNo, storTypeNo);
            qwStockWv3.eq(BusiStockWv::getStorageType, STOCK_STATUS_TEMP);
            qwStockWv3.likeRight(BusiStockWv::getStorageCode, storageCode);
            qwStockWv3.gt(BusiStockWv::getStockNum, 0);
            qwStockWv3.orderByAsc(BusiStockWv::getStockNum);
            List<BusiStockWv> stocks1 = stockWvService.list(qwStockWv3);
            for (BusiStockWv stockWv : stocks1) {
                // 生成移库任务将多余库存移动到集配区
                wmsBuisyikuUtil.generateTaskYikuByUniqueNo(stockWv);
                // 同时清空临时库存
                saveFkc(stockWv.getUniqueNo(), stockWv.getStockNum(), null);
            }
        }

        if (big3.compareTo(BigDecimal.ZERO) > 0 && !(GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps))) {

            log.info("线边库存不足查询库内是否有库存");
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            qwStockWv.eq(BusiStockWv::getMaterialCode, materialCode);
            qwStockWv.eq(BusiStockWv::getStorageType, CommonConstant.STOCK_STATUS_ZY);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> list = stockWvService.list(qwStockWv);
            if (!CollectionUtils.isEmpty(list)) {

                int sum = list.stream().mapToInt(item -> item.getStockNum().intValue()).sum();
                log.info("库内库存数量：{}", sum);

                LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
                qwStockWv1.eq(BusiStockWv::getWarehouseCode, warehouseCode);
                qwStockWv1.eq(BusiStockWv::getMaterialCode, materialCode);
                qwStockWv1.eq(BusiStockWv::getStorageCode, storageCode);
                qwStockWv1.eq(BusiStockWv::getStorageType, STOCK_STATUS_QL);
                qwStockWv1.gt(BusiStockWv::getStockNum, 0);

                List<BusiStockWv> list1 = stockWvService.list(qwStockWv1);
                int sum1 = 0;
                if (!CollectionUtils.isEmpty(list1)) {
                    sum1 = list1.stream().mapToInt(item -> item.getStockNum().intValue()).sum();
                }
                if ((sum -= sum1) > 0) {
                    if (sum - big3.intValue() > 0) {
//                            storageCode,materialCode,storTypeNo
                        BusiStock stock = new BusiStock();

                        stock.setMaterialCode(materialCode);
                        stock.setStorageCode(storageCode);
                        stock.setStockNum(big3);
                        stock.setUseableNum(BigDecimal.ZERO);
                        stock.setStorageType(CommonConstant.STOCK_STATUS_QL);
                        stock.setStackNo(mesNo);
                        stock.setWarehouseCode(warehouseCode);
                        String stockNo = WmsStockUtil.getUniqueNo(stock);
                        stock.setUniqueNo(stockNo);
                        this.save(stock);
                        log.info("生成线边的欠料库存数量：{}", big3);
                        big3 = BigDecimal.ZERO;
                    } else {
                        BusiStock stock = new BusiStock();
                        stock.setMaterialCode(materialCode);
                        stock.setStorageCode(storageCode);
                        stock.setStockNum(new BigDecimal(sum));
                        stock.setUseableNum(BigDecimal.ZERO);
                        stock.setStorageType(CommonConstant.STOCK_STATUS_QL);
                        stock.setStackNo(mesNo);
                        stock.setWarehouseCode(warehouseCode);
                        String stockNo = WmsStockUtil.getUniqueNo(stock);
                        stock.setUniqueNo(stockNo);
                        this.save(stock);
                        big3 = big3.subtract(new BigDecimal(sum));
                        log.info("生成线边的欠料库存数量：{}", sum);
                    }
                }


            }
        }

        if (big3.compareTo(BigDecimal.ZERO) > 0 && !(GOODS_SPS_PROP.equals(property) && BUSI_STATUS_ONE.equals(isSps))) {
            // 生成迂回计划的时候 证明库内没有占用库存，就代表越库任务还没收，这时应该取消对应数量的越库任务

            log.info("库内库存不足生成迂回日计划 迂回数量：{}", big3);
            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_DAY_PLAN, BASE_DEFAULT_CODE_TYPE_10);
            // 生成迂回日计划
            BusiDayPlan dayPlan = new BusiDayPlan();

            dayPlan.setWhCusCode(BUSI_DEFAULT_warehouseCode_100);
            dayPlan.setWarehouseCode(warehouseCode);
            dayPlan.setPlanId(code);
            dayPlan.setNum(big3.intValue());

            if (goods != null) {
                dayPlan.setPartName(goods.getMaterialName());
            }
            dayPlan.setPartCode(materialCode);
            dayPlan.setSupCusCode("");
            dayPlan.setSupCusName("");
            dayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
            dayPlan.setTypeoforder(PLAN_TYPE_YHJH);
            dayPlan.setPlanType(CommonConstant.PLAN_TYPE_YHJH);
            dayPlan.setNeedTime(new Date());
            dayPlan.setArriDate(new Date());
            dayPlan.setFaliaoDate(new Date());
            dayPlan.setTqzbDate(BUSI_DEFAULT_STATUS_0);
            dayPlan.setHyProxy(BUSI_HYPROXY_C016);
            dayPlan.setHyProxyName(BUSI_HYPROXY_NAME);
            dayPlan.setFacName(BASE_DEFAULT_factory_1000);
            dayPlan.setDatee(new Date());
            dayPlan.setPlanMen(USER_DATA_AUTH_ADMIN);
            dayPlan.setDhTime(DateUtil.convert2String(new Date(), "HHmmss"));
            dayPlan.setArriDate(new Date());

            dayPlanService.save(dayPlan);
            List<BusiTaskIm> taskYuekus = taskImService.getYuekuListByGoodsNo(materialCode,null, dayPlan.getWhCusCode());

            for (BusiTaskIm yuekus : taskYuekus) {
                BigDecimal taskNum = yuekus.getTaskNum().subtract(yuekus.getCompleteNum());
                if (big3.compareTo(taskNum) > 0) {
                    yuekus.setCompleteNum(yuekus.getCompleteNum().add(taskNum));
                    yuekus.setTaskStatus(TASK_STATUS_YWC);
                    taskImService.updateById(yuekus);
                    big3 = big3.subtract(taskNum);
                } else {
                    yuekus.setCompleteNum(yuekus.getCompleteNum().add(big3));
                    taskImService.updateById(yuekus);
                    big3 = BigDecimal.ZERO;
                    break;
                }
            }

        }
        return unique;
    }

    @Override
    public void spsTransferStockBath(String stackNo, String tarBinNo) {
//        BaseBin bin = binService.getByBinNoOrRfid(tarBinNo);
        List<BusiStockWv> stockWvs = stockWvService.getListByStackNo(stackNo);
        List<BusiStock> saveList = new ArrayList<>();
        for (BusiStockWv stockWv : stockWvs) {
            // 插入负库存
            BusiStock stock = new BusiStock();
            BeanUtils.copyProperties(stockWv, stock);
            stock.setStockNum(stockWv.getStockNum().negate());
            stock.setUseableNum(stockWv.getUseableNum().negate());
            saveList.add(stock);

            // 插入正库存
//            BusiStock newStock = new BusiStock();
//            BeanUtils.copyProperties(stockWv, newStock);
//            String stockNo = WmsStockUtil.getUniqueNo(newStock);
//            newStock.setUniqueNo(stockNo);
//            newStock.setStorageType(bin.getBinNo());
//            newStock.setStorTypeNo(bin.getGoodsStorTypeNo());
//            ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
//            newStock.setStorTypeName(storType.getStorTypeName());
//            this.save(newStock);
        }
        this.saveBatch(saveList);
    }

    @Override
    public BusiStock getStockCountByBinNo(String binNo) {

        return stockMapper.getStockCountByBinNo(null, binNo, null);
    }

    @Override
    public BusiStock getStockCountByBinNo(String warehouseCode, String binNo, String stackNo) {

        return stockMapper.getStockCountByBinNo(warehouseCode, binNo, stackNo);
    }

    @Override
    public IPage<BusiStock> getStockSummary(Page<BusiStock> page, HashMap<String, String> map) {
        return stockMapper.getStockSummary(page, map);
    }

    @Override
    public void updateStockTime(BusiStock stockHis) {
        if (StringUtils.isNotBlank(stockHis.getStackNo())
                && StringUtils.isNotBlank(stockHis.getStorageCode())
                && stockHis.getStockNum().compareTo(BigDecimal.ZERO) > 0) {
            // 更新库存排序表
            BusiStockSeq stockSeq = stockSeqService.getByBinNoAndStackNo(stockHis.getStackNo(), stockHis.getStorageCode());
            if (stockSeq == null) {
                BusiStockSeq seq = new BusiStockSeq();
                seq.setBinNo(stockHis.getStorageCode());
                seq.setStackNo(stockHis.getStackNo());
                seq.setUpdateTime(new Date());
                stockSeqService.save(seq);
            } else {
                stockSeq.setUpdateTime(new Date());
                stockSeqService.updateById(stockSeq);
            }
        }
    }

    @Override
    public void changeStorageType(List<BusiStockWv> list, String busiStockTypeLp) {
        List<BusiStock> saveList = new ArrayList<>();
        for (BusiStockWv stockWv : list) {
            BusiStock fkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, fkc);
            fkc.setStockNum(stockWv.getStockNum().negate());
            fkc.setUseableNum(stockWv.getUseableNum().negate());
            saveList.add(fkc);

            if (StringUtils.isNotBlank(busiStockTypeLp)) {
                BusiStock zkc = new BusiStock();
                BeanUtils.copyProperties(stockWv, zkc);
                zkc.setStorageType(busiStockTypeLp);
                zkc.setUseableNum(stockWv.getStockNum());
                String stockNo = WmsStockUtil.getUniqueNo(zkc);
                zkc.setUniqueNo(stockNo);
                saveList.add(zkc);
            }
        }
        this.saveBatch(saveList);
    }


    @Override
    public int getBinIsFull1(String warehouseCode, String supplierCode) {
        return stockMapper.getBinIsFull1(warehouseCode, supplierCode);
    }

    @Override
    public String stockYD1(BusiTaskIm taskIm, String linkNo, String binNo) {

        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        BaseBin bin = null;
        if (StringUtils.isNotBlank(binNo)) {
            if (!wmsCheckUtil.getProdLw()) {
                LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
                qwBin.likeRight(BaseBin::getBinNo, binNo)
                        .or().eq(BaseBin::getBinBarCode, binNo)
                        .or().eq(BaseBin::getRfid, binNo);
                bin = binService.getOne(qwBin, false);
            }else{
                bin = binService.getByBinNoOrRfid(binNo);
            }
        }
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, taskIm.getStackNo());
        qwStockWv.eq(BusiStockWv::getMaterialCode, taskIm.getMaterialCode());
        qwStockWv.eq(BusiStockWv::getSupplierCode, taskIm.getSupplierCode());
        qwStockWv.eq(BusiStockWv::getImBatchNo, taskIm.getImBatchNo());
        qwStockWv.eq(BusiStockWv::getProduceBatchNo, taskIm.getProduceBatchNo());
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);

        String stockNo = "";
        for (BusiStockWv stockWv : list) {
            BusiStock fkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, fkc);
            fkc.setStockNum(stockWv.getStockNum().negate());
            fkc.setUseableNum(stockWv.getUseableNum().negate());
            fkc.setImNo(linkNo);
            save(fkc);

            BusiStock ydkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, ydkc);
            if (bin != null) {
                if (BASE_STORETYPE_XIANBIAN.equals(bin.getGoodsStorTypeNo())) {
                    binNo = StringUtil.replaceLR(bin.getBinNo());
                } else {
                    binNo = bin.getBinNo();
                }
                ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
                ydkc.setStorTypeNo(bin.getGoodsStorTypeNo());
                if (storType != null) {
                    ydkc.setStorTypeName(storType.getStorTypeName());
                }
                ydkc.setStorageCode(binNo);
                ydkc.setWarehouseCode(bin.getWarehouseCode());
            } else {
                ydkc.setStorageCode(loginUser.getWorkNo());
            }
            String stockNo1 = WmsStockUtil.getUniqueNo(ydkc);
            if (STOCK_STATUS_ZY.equals(ydkc.getStorageType())) {
                stockNo = stockNo1;
                taskIm.setAttr4(stockNo1);
            }
            ydkc.setUniqueNo(stockNo1);
            ydkc.setImNo(linkNo);

            try {
                LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseGoods::getMaterialCode, ydkc.getMaterialCode());
                BaseGoods baseGoods = baseGoodsService.getOne(qw);
                ydkc.setBarCode(baseGoods.getBarCode());
            } catch (Exception e) {

            }
            save(ydkc);
        }
        return stockNo;
    }

    @Override
    public List<BusiStockWv> getStockList(BusiStock stock) {
        return stockMapper.getStockList(stock);
    }


    //    下线扫描同时更新线边库存
    @Override
    public void updateXbStock(BusiXxScanLog busiScanLog) {
        String macId = busiScanLog.getBinNo(); // 工位
        String markNo = busiScanLog.getVin(); // vin
        String operResult = busiScanLog.getNum(); // 数量
        String markType = busiScanLog.getStackNo(); // 盛具编码
        String workNo = busiScanLog.getWorkNo(); // 加工编号
        String stackNos = busiScanLog.getAttr1(); // 子件托盘号
        BaseBom bom = wmsGoodsUtil.getBOM("", markNo);
        // 存储类型
        BaseBin bin = binService.getByBinNoOrRfid(macId);
        if (bin == null) {
            throw new JeecgBootException("S016(07):仓位不存在");
        }
        if (StringUtils.isBlank(stackNos)) {
            throw new JeecgBootException("S016(08):未扫子件托盘");
        }
        List<String> stackNoList = Arrays.asList(stackNos.split(","));

        busiScanLog.setBinNo(bin.getBinNo());
        String storTypeNo = bin.getGoodsStorTypeNo();
        ConfStorType storType = wmsRedisUtil.queryStorType(storTypeNo, bin.getWarehouseCode());

        BaseContainerType conType = containerTypeService.getByStackNo(markType);
        if (conType == null) {
            throw new JeecgBootException("S016(09):盛具不存在");
        }
        markType = conType.getContainerNo();

        BigDecimal stackNum = this.getSumStockNumByStackNo(null, null, markType);

        if (stackNum != null && stackNum.compareTo(BigDecimal.ZERO) > 0) {
            throw new JeecgBootException("S016(10):请勿重复使用盛具");
        }


        BusiWork work = workService.getByWorkNo(workNo);

        BigDecimal conpleteNum = work.getConpleteNum() != null ? work.getConpleteNum() : BigDecimal.ZERO;
        BigDecimal jgsl = new BigDecimal(operResult);

        if (jgsl.compareTo(BigDecimal.ZERO) == 0) {
            throw new JeecgBootException("S016(11):下线数量不能为零");
        }

        BigDecimal big = conpleteNum.add(jgsl);
        if (work.getPlanNum().compareTo(big) < 0) {
            throw new JeecgBootException("S016(12):下线数量不能超过加工单数量");
        } else if (work.getPlanNum().compareTo(big) == 0) {
            work.setStatus(TASK_DAYPLAN_STATUS_YWC);
        }

        // 有bom 查询对应bom子件的库存
        List<BaseBomChildren> bomChildrens = bomChildrenService.selectByMainId(bom.getSeq());

        for (BaseBomChildren bomChildren : bomChildrens) {
            String sonNo1 = bomChildren.getSonNo1();
            String supplyNo = bomChildren.getZjSupplyNo();
            // 一个总成需要的数量
            BigDecimal big4 = new BigDecimal(bomChildren.getBomNum());
            // 子件数量
            BigDecimal big3 = new BigDecimal(operResult).multiply(big4);

            LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
            qwWorkInfo.eq(BusiWorkInfo::getWorkNo, workNo);
            qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, sonNo1);
            BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);

            LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
            qwStockWv2.eq(BusiStockWv::getMaterialCode, sonNo1);
            qwStockWv2.eq(BusiStockWv::getStorageType, STOCK_STATUS_JGZ);
            qwStockWv2.gt(BusiStockWv::getStockNum, 0);
            qwStockWv2.eq(BusiStockWv::getSupplierCode, workInfo.getSupplierCode());
            qwStockWv2.in(BusiStockWv::getStackNo, stackNoList);
            qwStockWv2.orderByAsc(BusiStockWv::getStockNum);
            List<BusiStockWv> stocks = stockWvService.list(qwStockWv2);

            // 查找对应库存并减去
            if (CollectionUtils.isEmpty(stocks)) {
                throw new JeecgBootException("S016(13):可用子件不足！");
            }

            int sum = stocks.stream().mapToInt(item -> item.getStockNum().intValue()).sum();

            if (big3.intValue() > sum) {
                throw new JeecgBootException("S016(14):可用子件不足！");
            }
        }

        work.setConpleteNum(big);
        workService.updateById(work);

        busiScanLog.setLinkType(DEFAULT_SUPPLY_E9998);
        busiScanLog.setLinkNo(work.getLinkNo());
        for (BaseBomChildren bomChildren : bomChildrens) {
            String sonNo1 = bomChildren.getSonNo1();
            String supplyNo = bomChildren.getZjSupplyNo();
            // 一个总成需要的数量
            BigDecimal big4 = new BigDecimal(bomChildren.getBomNum());
            // 子件数量
            BigDecimal big3 = new BigDecimal(operResult).multiply(big4);
            BigDecimal big5 = new BigDecimal(operResult).multiply(big4);

            LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
            qwWorkInfo.eq(BusiWorkInfo::getWorkNo, workNo);
            qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, sonNo1);
            BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);

            LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
            qwStockWv2.eq(BusiStockWv::getMaterialCode, sonNo1);
            qwStockWv2.eq(BusiStockWv::getStorageType, STOCK_STATUS_JGZ);
            qwStockWv2.gt(BusiStockWv::getStockNum, 0);
            qwStockWv2.eq(BusiStockWv::getSupplierCode, workInfo.getSupplierCode());
            qwStockWv2.in(BusiStockWv::getStackNo, stackNoList);
            qwStockWv2.orderByAsc(BusiStockWv::getStockNum);
            List<BusiStockWv> stocks = stockWvService.list(qwStockWv2);

            boolean flag = false;
            for (BusiStockWv stock : stocks) {
                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(stock, newStock);
                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(stock, newStock1);

                BigDecimal stockNum = stock.getStockNum();

                if (big3.subtract(stockNum).compareTo(BigDecimal.ZERO) > 0) {
                    newStock.setStockNum(stockNum.negate());
                    newStock.setUseableNum(newStock.getUseableNum().negate());
                    big3 = big3.subtract(stockNum);
                } else {
                    newStock.setStockNum(big3.negate());
                    newStock.setUseableNum(big3.negate());
                    flag = true;
                }
                this.save(newStock);
                BusiStock xx = new BusiStock();
                BeanUtils.copyProperties(newStock, xx);
                xx.setId(null);
                xx.setCreateBy(null);
                xx.setCreateTime(null);
                xx.setStockNum(newStock.getStockNum().negate());
                xx.setUseableNum(BigDecimal.ZERO);
                xx.setStorageCode(STACK_NO_FZQ001);
                xx.setStorageType(STOCK_STATUS_XX);
                xx.setStackNo("xx00001");
                xx.setStorTypeNo(BASE_STORETYPE_FZQ);
                ConfStorType storType1 = wmsRedisUtil.queryStorType(BASE_STORETYPE_FZQ, newStock.getWarehouseCode());
                if (storType1 != null) {
                    xx.setStorTypeName(storType1.getStorTypeName());
                }
                xx.setStackNo(null);
                String stockNo = WmsStockUtil.getUniqueNo(xx);
                xx.setUniqueNo(stockNo);
                this.save(xx);
                if (flag) {
                    break;
                }
            }

            String attr4 = workInfo.getAttr4() != null ? workInfo.getAttr4() : "0";
            workInfo.setAttr4(big5.add(new BigDecimal(attr4)).intValue() + "");
            workInfoService.updateById(workInfo);
        }

        BusiStock stock = new BusiStock();
        stock.setMaterialCode(markNo);
        stock.setMaterialName(bom.getWholeZhName());
        stock.setIsXuni(1);
        stock.setStorageCode(bin.getBinNo());
        stock.setStockNum(new BigDecimal(operResult));
        stock.setUseableNum(new BigDecimal(operResult));
        String str = null;
        try {
            str = DateUtils.date2Str(DateUtils.date_sdf.get());
        } catch (Exception e) {
            e.printStackTrace();
        }
        stock.setProduceBatchNo(str);
        stock.setUnit("个");
        stock.setImBatchNo(str);
        stock.setSupplierCode(bom.getWholeSupplyNo());
        stock.setSupplierName(bom.getWholeSupply());
        stock.setStorageType(CommonConstant.STOCK_STATUS_LP);
        stock.setStorTypeNo(storTypeNo);
        stock.setStorTypeName(storType.getStorTypeName());
        stock.setStackNo(markType);
        if (StringUtils.isNotBlank(work.getAttr3())) {
            stock.setUseType(work.getAttr3());
        }else{
            stock.setUseType(STOCK_USE_TYPE_LCJ);
        }
        String stockNo = WmsStockUtil.getUniqueNo(stock);
        stock.setUniqueNo(stockNo);
        stock.setWarehouseCode(bin.getWarehouseCode());
        stockMapper.insert(stock);
        // 生成集配任务
        try {
            // 查询是否有未导入计划生成对应集配任务
            List<BusiTaskIm> taskYuekus = taskImService.getYuekuListByGoodsNo(stock.getMaterialCode(),stock.getSupplierCode(), stock.getWarehouseCode());
            BigDecimal stockNum = stock.getStockNum();
            BigDecimal taskNum = stock.getStockNum();
            for (BusiTaskIm taskYueku : taskYuekus) {
                // 通过越库任务的关联单号查询对应的出库信息生成发料任务
                String linkNo = taskYueku.getLinkNo();
                String linkLineItemNo = taskYueku.getLinkLineItemNo();
                LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                qwOmInfo.eq(BusiOmInfo::getOmNo, linkNo);
                qwOmInfo.eq(BusiOmInfo::getLineItemNo, linkLineItemNo);
                BusiOmInfo omInfo = omInfoService.getOne(qwOmInfo);
                boolean flag1 = false;
                if (omInfo != null) {
                    BigDecimal completeNum = taskYueku.getCompleteNum() != null ? taskYueku.getCompleteNum() : BigDecimal.ZERO;
                    BigDecimal wqNum = taskYueku.getTaskNum().subtract(completeNum);
                    BigDecimal tempNum = BigDecimal.ZERO;
                    if (wqNum.compareTo(taskNum) >= 0) {
                        tempNum = taskNum;
                        flag1 = true;
                        taskNum = BigDecimal.ZERO;
                    } else {
                        tempNum = wqNum;
                        taskYueku.setTaskStatus(TASK_STATUS_YWC);
                        taskNum = taskNum.subtract(wqNum);

                        BusiTaskImHis taskYuekuHis = new BusiTaskImHis();
                        BeanUtils.copyProperties(taskYueku, taskYuekuHis);
                        taskYuekuHis.setId("");
                        taskYuekuHis.setCreateBy("");
                        taskYuekuHis.setCreateTime(new Date());
                        taskYuekuHis.setUpdateBy("");
                        taskYuekuHis.setUpdateTime(new Date());
                        taskYuekuHis.setBakTime(new Date());
                        taskYuekuHis.setLinkId(taskYueku.getLinkId());
                        taskYuekuHis.setCompleteNum(taskYuekuHis.getTaskNum());
                        taskImHisService.save(taskYuekuHis);
                    }
                    taskYueku.setCompleteNum(completeNum.add(tempNum));
                    if (taskYueku.getTaskNum().compareTo(taskYueku.getCompleteNum()) <= 0) {
                        taskYueku.setTaskStatus(TASK_STATUS_YWC);
                    }
                    taskImService.updateById(taskYueku);
                    // 只生成当前上架的量
                    omInfo.setPlanNum(tempNum);
                    // 重新生成发料任务
                    try {
                        wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo, null, null);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (flag1) {
                        break;
                    }
                }
            }

        } catch (Exception e) {
            throw new JeecgBootException(e);
        }
    }

    public void startShangxian(String warehouseCode, String materialCode, String supplyNo) {
        // 查询当前物料最大存储类型的仓位上限 bom子件的最大存储类型应该是分装区，bom的是线边

        BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTransLast(warehouseCode, materialCode, supplyNo);
        int maxBin = Integer.parseInt(StringUtils.isNotBlank(transportStor.getMaxBin()) ? transportStor.getMaxBin() : "0"); // 仓位上限
        int minBin = Integer.parseInt(StringUtils.isNotBlank(transportStor.getMinBin()) ? transportStor.getMinBin() : "0"); // 仓位上限

        // 查询当前物料的上线任务
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getMaterialCode, materialCode);
        qwTask.eq(BusiTaskIm::getSupplierCode, supplyNo);
        qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_WWC);
        qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_SHANGXIAN);

        String bc = WmsUtil.getBc(new Date());
        qwTask.eq(BusiTaskIm::getWorkClass, bc);
        qwTask.apply("DateDiff(dd,work_class_date,getdate())=0");

        // 查询当天的

        qwTask.orderByDesc(BusiTaskIm::getSourceStorage);
        List<BusiTaskIm> taskIms = taskImService.list(qwTask);

//                int syNum = plan.getPlanNum().subtract(plan.getCxxhNum() != null ? plan.getCxxhNum() : BigDecimal.ZERO).intValue();
        String storTypeNo = transportStor.getStorTypeNo();
        List<BusiStock> stocks = this.getXbStock(null, materialCode, storTypeNo);

        int sum = 0;
        if (stocks != null && stocks.size() > 0) {
            sum = stocks.stream().mapToInt(q -> q.getStockNum().intValue()).sum();
        }

        // 超过仓位下限开启上线任务
        if (minBin > sum) {

            maxBin -= sum;

            // 根据仓位上限启动对应数量的任务
            boolean flag = false;
            for (BusiTaskIm taskIm : taskIms) {
                int taskNum = taskIm.getTaskNum().intValue();
                if (maxBin - taskNum > 0) {
                    maxBin = maxBin - taskNum;

                    // 重新计算一下送到哪
                    String binNo = null;
                    try {
                        binNo = wmsGoodsUtil.getFixedBinNogiSup(taskIm.getWarehouseCode(), storTypeNo, taskIm.getMaterialCode(), taskIm.getSupplierCode(),null,null,null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (StringUtils.isNotBlank(binNo)) {
                        taskIm.setTarStorage(binNo);
                    }
                    taskIm.setTaskStatus(CommonConstant.TASK_STATUS_DSX);
                    taskImService.updateById(taskIm);
                } else { // 不足一个任务的数量就停止

                    maxBin = 0;
                    break;
                }
            }
        }

    }


    public String updateStock1(String warehouseCode, String materialCode, BigDecimal big3, String storageCode, String storTypeNo, String supplyNo) {

        // 通过工位查询对应物料运输信息中的固定储位

        BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(warehouseCode, materialCode, supplyNo, "900", storageCode);
        List<String> list2 = Arrays.asList(transportStor.getFixedBin().split(","));


        LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
        qwStockWv2.eq(BusiStockWv::getMaterialCode, materialCode);
        qwStockWv2.eq(BusiStockWv::getStorTypeNo, storTypeNo);
        qwStockWv2.in(BusiStockWv::getStorageCode, list2);
        List<BusiStockWv> stocks = stockWvService.list(qwStockWv2);

        // 查找对应库存并减去
//        List<BusiStock> stocks = this.getXbStock(storageCode,materialCode,storTypeNo);

        String unique = "";
        BusiStock stock1 = new BusiStock();
        if (!CollectionUtils.isEmpty(stocks)) {
            for (BusiStockWv stock : stocks) {
                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(stock, newStock);
                newStock.setId("");
                newStock.setCreateBy("");
                newStock.setCreateTime(new Date());
                newStock.setUpdateBy("");
                newStock.setUpdateTime(new Date());
                newStock.setSysOrgCode("");
                unique = stock.getUniqueNo(); // 库存唯一编号
                BigDecimal stockNum = stock.getStockNum();
                String stackNo = stock.getStackNo();
                BeanUtils.copyProperties(stock, stock1);

                if (big3.subtract(stockNum).compareTo(BigDecimal.ZERO) > 0) {
                    newStock.setStockNum(stockNum.negate());
                    newStock.setUseableNum(newStock.getUseableNum().negate());
                    big3 = big3.subtract(stockNum);

                    // TODO 盛具为空时生成盛具回空任务
                    taskShangjuService.generateShangjuhuikong(stock1);


                } else {
                    newStock.setStockNum(big3.negate());
                    newStock.setUseableNum(big3.negate());
                    big3 = BigDecimal.ZERO;
                }
                this.save(newStock);
            }
        }

        if (big3.compareTo(BigDecimal.ZERO) > 0) {
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getMaterialCode, materialCode);
            qwStockWv.eq(BusiStockWv::getStorageType, CommonConstant.STOCK_STATUS_ZY);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> list = stockWvService.list(qwStockWv);
            if (CollectionUtils.isEmpty(list)) {

                int sum = list.stream().mapToInt(item -> item.getStockNum().intValue()).sum();

                LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
                qwStockWv1.eq(BusiStockWv::getMaterialCode, materialCode);
                qwStockWv1.eq(BusiStockWv::getStorageCode, storageCode);
                qwStockWv1.lt(BusiStockWv::getStockNum, 0);
                qwStockWv1.isNull(BusiStockWv::getUniqueNo);

                List<BusiStockWv> list1 = stockWvService.list(qwStockWv1);
                if (!CollectionUtils.isEmpty(list1)) {
                    int sum1 = list1.stream().mapToInt(item -> item.getStockNum().intValue()).sum();
                    if ((sum -= sum1) > 0) {
                        if (sum - big3.intValue() > 0) {
//                            storageCode,materialCode,storTypeNo
                            BusiStock stock = new BusiStock();

                            stock.setMaterialCode(materialCode);
                            stock.setStorageCode(storageCode);
                            stock.setStockNum(big3);
                            stock.setUseableNum(BigDecimal.ZERO);
                            stock.setStorageType(CommonConstant.STOCK_STATUS_QL);
                            stock.setWarehouseCode(warehouseCode);
                            String stockNo = WmsStockUtil.getUniqueNo(stock);
                            stock.setUniqueNo(stockNo);
                            this.save(stock);
                            big3 = BigDecimal.ZERO;
                        } else {
                            BusiStock stock = new BusiStock();
                            stock.setMaterialCode(materialCode);
                            stock.setStorageCode(storageCode);
                            stock.setStockNum(new BigDecimal(sum));
                            stock.setUseableNum(BigDecimal.ZERO);
                            stock.setStorageType(CommonConstant.STOCK_STATUS_QL);
                            stock.setWarehouseCode(warehouseCode);
                            String stockNo = WmsStockUtil.getUniqueNo(stock);
                            stock.setUniqueNo(stockNo);
                            this.save(stock);
                            big3 = big3.subtract(new BigDecimal(sum));
                        }
                    }

                }

            }
        }

        if (big3.compareTo(BigDecimal.ZERO) > 0) {
            String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_DAY_PLAN, BASE_DEFAULT_CODE_TYPE_10);
            // 生成迂回日计划
            BusiDayPlan dayPlan = new BusiDayPlan();

            dayPlan.setWhCusCode(BUSI_DEFAULT_warehouseCode_100);
            dayPlan.setWarehouseCode(BUSI_DEFAULT_warehouseCode_100);
            dayPlan.setFacName("");
            dayPlan.setPlanId(code);
            dayPlan.setNum(big3.intValue());

            BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
            BaseSupply supply = supplyService.getBySuplyCode(supplyNo);

            dayPlan.setPartCode(materialCode);
            dayPlan.setPartName(goods.getMaterialName());
            dayPlan.setSupCusCode(supplyNo);
            dayPlan.setSupCusName(supply.getSupplyZhName());
            dayPlan.setPlanType(CommonConstant.PLAN_TYPE_YHJH);
            dayPlan.setNeedTime(new Date());
            dayPlan.setArriDate(new Date());
            dayPlan.setFaliaoDate(new Date());
            dayPlan.setTqzbDate("0");
            dayPlanService.save(dayPlan);

        }


        return unique;
    }


    public String updateStock(String materialCode, BigDecimal big3, String storageCode, String storTypeNo, String workNo) {

        // 通过工位查询对应物料运输信息中的固定储位
        List<String> list2 = Arrays.asList(storageCode.split(","));

        LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
        qwWorkInfo.eq(BusiWorkInfo::getWorkNo, workNo);
        qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, materialCode);
        BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);

        LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
        qwStockWv2.eq(BusiStockWv::getMaterialCode, materialCode);
        qwStockWv2.eq(BusiStockWv::getStorTypeNo, storTypeNo);
        qwStockWv2.eq(BusiStockWv::getStorageType, "zy");
        qwStockWv2.gt(BusiStockWv::getStockNum, 0);
        qwStockWv2.eq(BusiStockWv::getSupplierCode, workInfo.getSupplierCode());
        qwStockWv2.in(BusiStockWv::getStorageCode, list2);
        List<BusiStockWv> stocks = stockWvService.list(qwStockWv2);

        // 查找对应库存并减去
//        List<BusiStock> stocks = this.getXbStock(storageCode,materialCode,storTypeNo);

        if (CollectionUtils.isEmpty(stocks)) {
            throw new JeecgBootException("S016(15):可用子件不足！");
        }

        int sum = stocks.stream().mapToInt(item -> item.getStockNum().intValue()).sum();

        if (big3.intValue() > sum) {
            throw new JeecgBootException("S016(16):可用子件不足！");
        }

        String unique = "";
        boolean flag = false;
        for (BusiStockWv stock : stocks) {
            BusiStock newStock = new BusiStock();
            BeanUtils.copyProperties(stock, newStock);
            BusiStock newStock1 = new BusiStock();
            BeanUtils.copyProperties(stock, newStock1);

            unique = stock.getUniqueNo();
            BigDecimal stockNum = stock.getStockNum();
            String stackNo = stock.getStackNo();

            if (big3.subtract(stockNum).compareTo(BigDecimal.ZERO) > 0) {
                newStock.setStockNum(stockNum.negate());
                newStock.setUseableNum(newStock.getUseableNum().negate());
                big3 = big3.subtract(stockNum);

                // TODO 盛具为空时生成盛具回空任务
                taskShangjuService.generateShangjuhuikong(newStock1);
//                BaseContainerType containerType1 = containerTypeService.getByStackNo(stackNo);
//                containerType1.setIsUse("0");
//                containerTypeService.updateById(containerType1);

            } else {
                newStock.setStockNum(big3.negate());
                newStock.setUseableNum(big3.negate());
                flag = true;
            }
            this.save(newStock);
            if (flag) {
                return unique;
            }
        }
        return unique;
    }

    @Override
    public List<BusiStock> getXbStock(String storageCode, String materialCode, String storTypeNo) {
        return stockMapper.getXbStock(storageCode, materialCode, storTypeNo);
    }

    @Override
    public IPage<BusiStock> getStockJxq(Page<BusiStock> page, BusiStock busiStock) {
        return stockMapper.getStockJxq(page, busiStock);
    }

    @Override
    public void saveFkc(BusiStock stock, BigDecimal taskNum, String linkNo) {
        BusiStockWv stockWv = new BusiStockWv();
        BeanUtils.copyProperties(stock, stockWv);
        saveFkc(stockWv, taskNum, linkNo);
    }

    @Override
    public void saveFkc(BusiStockWv stockWv, BigDecimal taskNum, String linkNo) {
        saveFkc(stockWv,taskNum,null,linkNo);
    }

    @Override
    public void saveFkc(BusiStockWv stockWv, BigDecimal taskNum, BigDecimal useNum, String linkNo) {
        BusiStock stock = new BusiStock();
        BeanUtils.copyProperties(stockWv, stock);
        stock.setAttr1(stockWv.getRemark());
        if(StringUtil.isEmpty(stock.getBarCode())){
            try {
                LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseGoods::getMaterialCode, stock.getMaterialCode());
                BaseGoods baseGoods = baseGoodsService.getOne(qw);
                stock.setBarCode(baseGoods.getBarCode());
            } catch (Exception e) {

            }
        }

        stock.setImNo(linkNo);
        stock.setStockNum(taskNum.negate());
        if (useNum == null) {
            if (stockWv.getUseableNum().compareTo(BigDecimal.ZERO) > 0) {
                stock.setUseableNum(taskNum.negate());
            }else{
                stock.setUseableNum(BigDecimal.ZERO);
            }
        }else{
            stock.setUseableNum(useNum.negate());
        }
        this.save(stock);
//        try {
//            executor.execute(new Runnable() {
//                @Override
//                public void run() {
//                    //查询项目区分字典
//                    if (wmsCheckUtil.getZdjy()) {
//                        //推送库存
//                        bdtPushInterface.pashStockWvList(stock);
//                    }
//                }
//            });
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    /**
     * 下线库存
     * @param stackNo
     */
    @Override
    public void updateStock(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);
        for (BusiStockWv stockWv : list) {
            saveFkc(stockWv,stockWv.getStockNum(),stockWv.getUseableNum(),null);
            BusiStock xx = new BusiStock();
            BeanUtils.copyProperties(stockWv,xx);
            xx.setStockNum(stockWv.getStockNum());
            xx.setUseableNum(BigDecimal.ZERO);
            xx.setStorageCode(stockWv.getStorTypeNo());
            xx.setStorageType(STOCK_STATUS_XX);
            xx.setStackNo("xx00001");
            xx.setStorTypeNo(stockWv.getStorTypeNo());
            String stockNo = WmsStockUtil.getUniqueNo(xx);
            xx.setUniqueNo(stockNo);
            busiStockService.save(xx);
        }
    }

    @Override
    public BusiStockWv saveFkc(String uniqueNo, BigDecimal taskNum, String linkNo) {
        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.eq(BusiStockWv::getUniqueNo, uniqueNo);
        qwStock.gt(BusiStockWv::getStockNum, 0);
        BusiStockWv stockWv = stockWvService.getOne(qwStock, false);
        if (stockWv == null) {
            log.info("保存负库存错误==》未找到库存:"+uniqueNo+":"+linkNo);
            throw new JeecgBootException("S016(17):未找到库存！");
        }
        saveFkc(stockWv, taskNum, linkNo);
        return stockWv;
    }

    @Override
    public void stockYD(List<BusiStockWv> stockWvs, String binNo, String stackNo,String imBatchNo) {
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        BusiStockWv wv = stockWvs.get(0);
        for (BusiStockWv stockWv : stockWvs) {
            BusiStock fkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, fkc);
            fkc.setStockNum(stockWv.getStockNum().negate());
            fkc.setUseableNum(stockWv.getUseableNum().negate());
            fkc.setAttr1("拆包扣除库存:"+stackNo);
            save(fkc);
            BusiStock ydkc = new BusiStock();
            BeanUtils.copyProperties(wv, ydkc);
            ydkc.setStackNo(stackNo);
            ydkc.setStockNum(stockWv.getStockNum());
            ydkc.setUseableNum(stockWv.getUseableNum());
            if(StringUtil.isNotEmpty(imBatchNo)){
                ydkc.setProduceBatchNo(imBatchNo);
            }
            if (bin != null) {
                binNo = bin.getBinNo();
                ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
                ydkc.setStorTypeNo(bin.getGoodsStorTypeNo());
                ydkc.setStorTypeName(storType.getStorTypeName());
                ydkc.setStorageCode(binNo);
                ydkc.setWarehouseCode(bin.getWarehouseCode());
            }else{
                ydkc.setStorageCode("");
            }
            ydkc.setStorageType(STOCK_STATUS_LP);
            String stockNo1 = WmsStockUtil.getUniqueNo(ydkc);
            ydkc.setUniqueNo(stockNo1);
            //清空原有的
            ydkc.setCreateBy(null);
            ydkc.setCreateTime(null);
            ydkc.setAttr1("拆包增加库存:"+stockWv.getStackNo());
            save(ydkc);
        }
    }

    @Override
    public String stockYD(String stackNo, String linkNo, String binNo) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        BaseBin bin = null;
        if (StringUtils.isNotBlank(binNo)) {
            if (!wmsCheckUtil.getProdLw()) {
                LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
                qwBin.likeRight(BaseBin::getBinNo, binNo)
                        .or().eq(BaseBin::getBinBarCode, binNo)
                        .or().eq(BaseBin::getRfid, binNo);
                bin = binService.getOne(qwBin, false);
            }else{
                bin = binService.getByBinNoOrRfid(binNo);
            }
        }
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);

        String stockNo = "";
        for (BusiStockWv stockWv : list) {
            BusiStock fkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, fkc);
            fkc.setStockNum(stockWv.getStockNum().negate());
            fkc.setUseableNum(stockWv.getUseableNum().negate());
            fkc.setImNo(linkNo);
            save(fkc);

            BusiStock ydkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, ydkc);
            if (bin != null) {
                if (BASE_STORETYPE_XIANBIAN.equals(bin.getGoodsStorTypeNo())) {
                    binNo = StringUtil.replaceLR(bin.getBinNo());
                } else {
                    binNo = bin.getBinNo();
                }
                ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
                ydkc.setStorTypeNo(bin.getGoodsStorTypeNo());
                if (storType != null) {
                    ydkc.setStorTypeName(storType.getStorTypeName());
                }
                ydkc.setStorageCode(binNo);
                ydkc.setWarehouseCode(bin.getWarehouseCode());
            } else {
                ydkc.setStorageCode(loginUser.getWorkNo());
            }
            String stockNo1 = WmsStockUtil.getUniqueNo(ydkc);
            if (STOCK_STATUS_ZY.equals(ydkc.getStorageType())) {
                stockNo = stockNo1;
            }
            ydkc.setUniqueNo(stockNo1);
            ydkc.setImNo(linkNo);

            try {
                LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseGoods::getMaterialCode, ydkc.getMaterialCode());
                BaseGoods baseGoods = baseGoodsService.getOne(qw);
                ydkc.setBarCode(baseGoods.getBarCode());
            } catch (Exception e) {

            }
            save(ydkc);
        }
        return stockNo;
    }

    @Override
    public String stockYD(String stackNo, String linkNo, String binNo,String warehouseCode) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        BaseBin bin = null;
        if (StringUtils.isNotBlank(binNo)) {
            if (!wmsCheckUtil.getProdLw()) {
                LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
                qwBin.likeRight(BaseBin::getBinNo, binNo)
                        .or().eq(BaseBin::getBinBarCode, binNo)
                        .or().eq(BaseBin::getRfid, binNo);
                bin = binService.getOne(qwBin, false);
            }else{
                if (StringUtil.isNotEmpty(warehouseCode)){
                    bin = binService.getByBinNoOrRfid(binNo,warehouseCode);
                }else {
                    bin = binService.getByBinNoOrRfid(binNo);
                }
            }
        }
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);

        String stockNo = "";
        for (BusiStockWv stockWv : list) {
            BusiStock fkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, fkc);
            fkc.setStockNum(stockWv.getStockNum().negate());
            fkc.setUseableNum(stockWv.getUseableNum().negate());
            fkc.setImNo(linkNo);
            save(fkc);

            BusiStock ydkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, ydkc);
            if (bin != null) {
                if (BASE_STORETYPE_XIANBIAN.equals(bin.getGoodsStorTypeNo())) {
                    binNo = StringUtil.replaceLR(bin.getBinNo());
                } else {
                    binNo = bin.getBinNo();
                }
                ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
                ydkc.setStorTypeNo(bin.getGoodsStorTypeNo());
                if (storType != null) {
                    ydkc.setStorTypeName(storType.getStorTypeName());
                }
                ydkc.setStorageCode(binNo);
                ydkc.setWarehouseCode(bin.getWarehouseCode());
            } else {
                ydkc.setStorageCode(loginUser.getWorkNo());
            }
            String stockNo1 = WmsStockUtil.getUniqueNo(ydkc);
            if (STOCK_STATUS_ZY.equals(ydkc.getStorageType())) {
                stockNo = stockNo1;
            }
            ydkc.setUniqueNo(stockNo1);
            ydkc.setImNo(linkNo);
            ydkc.setStorageType("lp");
            try {
                LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                qw.eq(BaseGoods::getMaterialCode, ydkc.getMaterialCode());
                BaseGoods baseGoods = baseGoodsService.getOne(qw);
                ydkc.setBarCode(baseGoods.getBarCode());
            } catch (Exception e) {

            }
            save(ydkc);
        }
        return stockNo;
    }

    @Override
    public void lwStockYD(String stackNo, String linkNo, String binNo,String linkType,String supCode,String supName,String taskNum) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        BaseBin bin = null;
        if (StringUtils.isNotBlank(binNo)) {
            bin = binService.getByBinNoOrRfid(binNo);
        }
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);

        synchronized (this) {
            List<BusiStockWv> list = stockWvService.list(qwStockWv);
            for (BusiStockWv stockWv : list) {
                BusiStock fkc = new BusiStock();
                BeanUtils.copyProperties(stockWv, fkc);
                fkc.setStockNum(stockWv.getStockNum().negate());
                fkc.setUseableNum(stockWv.getUseableNum().negate());
                fkc.setImNo(linkNo);
                save(fkc);

                BusiStock ydkc = new BusiStock();
                BeanUtils.copyProperties(stockWv, ydkc);
                if (bin != null) {
                    ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
                    ydkc.setStorTypeNo(bin.getGoodsStorTypeNo());
                    ydkc.setStorTypeName(storType.getStorTypeName());
                    ydkc.setStorageCode(bin.getBinNo());
                    if (wmsCheckUtil.getProdHL()){
                        ydkc.setStorageType(STOCK_STATUS_LP);
                    }else {
                        ydkc.setStorageType(storType.getStockType());
                    }
                    ydkc.setWarehouseCode(bin.getWarehouseCode());
                }
                if (StringUtil.isNotEmpty(linkType)&& linkType.contains(ReqTypeConstant.REQ_TYPE_PLD)
                        ) {
                    if(StringUtil.isNotEmpty(ydkc.getUseType())&&ydkc.getUseType().toUpperCase().contains("K")){
                        ydkc.setUseType("");
                    }

                }
                if(StringUtil.isNotEmpty(supCode)){
                    ydkc.setSupplierCode(supCode);
                }
                if(StringUtil.isNotEmpty(supName)){
                    ydkc.setSupplierName(supName);
                }
                if (wmsCheckUtil.getProdHL()){
                    if ("HPD".equals(linkType)){
                        ydkc.setStockNum(new BigDecimal(taskNum));
                        ydkc.setUseableNum(new BigDecimal(taskNum));
                    }
                }
                String stockNo1 = WmsStockUtil.getUniqueNo(ydkc);
                ydkc.setUniqueNo(stockNo1);
                ydkc.setImNo(linkNo);
                save(ydkc);
            }
        }
    }

    @Override
    public void changeStockNum(BusiStockTrimLog stockTrimLog) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String workNo = login.getWorkNo();
        stockTrimLog.setTrimTime(new Date());
        stockTrimLog.setTrimUser(login.getWorkNo());
        stockTrimLogService.save(stockTrimLog);
        // 发起审批流程
        actBusinessService.startAct(CommonConstant.ACT_LC_KEY_TZSP, CommonConstant.TABLE_NAME_BUSI_STOCK_TRIM_LOG, stockTrimLog.getId(), 0, null);
    }

    @Override
    public void updateStockNum(String tableId) {
        BusiStockTrimLog stockTrimLog = stockTrimLogService.getById(tableId);
        BusiStock stock = new BusiStock();
        BeanUtils.copyProperties(stockTrimLog, stock);
        stock.setId("");
        stock.setCreateBy("");
        stock.setCreateTime(new Date());
        stock.setUpdateBy("");
        stock.setUpdateTime(new Date());
        BigDecimal trimStockNum = stockTrimLog.getTrimStockNum();
        stock.setStockNum(trimStockNum);
        if (CommonConstant.STOCK_STATUS_LP.equals(stock.getStorageType()) || CommonConstant.STOCK_STATUS_ZY.equals(stock.getStorageType())) {
            stock.setUseableNum(trimStockNum);
        }
        try {
            LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseGoods::getMaterialCode, stock.getMaterialCode());
            BaseGoods baseGoods = baseGoodsService.getOne(qw);
            stock.setBarCode(baseGoods.getBarCode());
        } catch (Exception e) {

        }
        this.save(stock);
    }

    @Override
    public List<BusiStock> getMergeStockByUnique(String uniqueNo) {
        return stockMapper.getMergeStockByUnique(uniqueNo);
    }

    @Override
    public IPage<BusiStock> getStockKwkc(Page<BusiStock> page, BusiStock stock) {
        return stockMapper.getStockKwkc(page, stock);
    }
    @Override
    public List<BusiStock> getStockKwkceq(BusiStock busiStock) {
        return stockMapper.getStockKwkceq(busiStock);
    }

    @Override
    public void updateStockStorageCode(String stackNo, String storageCode) {
        LambdaQueryWrapper<BusiStock> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiStock::getStackNo, stackNo);
        List<BusiStock> stocks = this.list(qw);
        for (BusiStock stock : stocks) {
            stock.setStorageCode(storageCode);
            this.updateById(stock);
        }
    }

    @Override
    public IPage<BusiStock> getSXStockKwkc(Page<BusiStock> page, BusiStock stock) {
        return stockMapper.getSXStockKwkc(page, stock);
    }

    @Override
    public IPage<BusiStock> getStockKwkcOracle(Page<BusiStock> page, BusiStock busiStock) {
        return stockMapper.getStockKwkcOracle(page, busiStock);
    }

    @Override
    public List<BusiStock> getMergeStockBinNo(String macBin) {
        return stockMapper.getMergeStockBinNo(macBin);
    }

    @Override
    public List<BusiStock> getMergeStock1(String warehouseCode, String materialCode, String batchNo, String useType, String storTypeNos, String binv, String supplierCode, String macBin) {
        List<BusiStock> mergeStock1 = null;
        if (!wmsCheckUtil.getProdLw() && !wmsCheckUtil.getProdHL()) {
            mergeStock1 = stockMapper.getMergeStock1(warehouseCode, materialCode, batchNo, useType, storTypeNos, binv, supplierCode);
        } else {
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
                mergeStock1 = stockMapper.getMergeStockLwOracle(warehouseCode, materialCode, batchNo, useType, storTypeNos, binv, supplierCode,macBin);
            }else {
                // 是否排除冻结库存数据字典
                String isDongJie = sysDictService.queryDictTextByKey(SX_IS_DONGJIE, "SXPAICHU");
                if(StringUtils.isNotBlank(isDongJie)){
                    mergeStock1 = stockMapper.getMergeStockSX(warehouseCode, materialCode, batchNo, useType, storTypeNos, binv, supplierCode,macBin);
                }else {
                    mergeStock1 = stockMapper.getMergeStockLw(warehouseCode, materialCode, batchNo, useType, storTypeNos, binv, supplierCode,macBin);
                }
            }
        }
        return mergeStock1;
    }
    @Override
    public List<BusiStock> getMergeStockLw(String warehouseCode, String materialCode, String batchNo, String useType, String storTypeNos, String binv, String supplierCode, String macBin) {
        return stockMapper.getMergeStockLw(warehouseCode, materialCode, batchNo, useType, storTypeNos, binv, supplierCode,macBin);
    }
    @Override
    public List<BusiStock> getMergeStockSX(String warehouseCode, String materialCode, String batchNo, String useType, String storTypeNos, String binv, String supplierCode, String macBin) {
        return stockMapper.getMergeStockSX(warehouseCode, materialCode, batchNo, useType, storTypeNos, binv, supplierCode,macBin);
    }

    @Override
    public List<BusiStock> getMergeStock3(String warehouseCode, String materialCode, String batchNo, String useType, String uniqueNo) {
        return stockMapper.getMergeStock3(warehouseCode, materialCode, batchNo, useType, uniqueNo);
    }

    @Override
    public List<BusiStock> getMergeStock2(String warehouseCode, String materialCode, String batchNo, String useType, String storageType, String storTypeNos) {
        return stockMapper.getMergeStock2(warehouseCode, materialCode, batchNo, useType, storageType,storTypeNos);
    }




    @Override
    public void saveFkcTH(String linkLineItemNo, BigDecimal storNum) {
        BusiOmInfo omInfo = omInfoService.getById(linkLineItemNo);
        if (omInfo != null) {
            String omNo = omInfo.getOmNo();
            String lineItemNo = omInfo.getLineItemNo();

            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getLinkNo, omNo);
            qwTask.eq(BusiTaskIm::getLinkLineItemNo, lineItemNo);
            qwTask.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            BusiTaskIm taskIm = taskImService.getOne(qwTask, false);
            String attr3 = taskIm.getAttr3();

            BusiStockWv stockWv = stockWvService.getByUnique(attr3).get(0);
            if (stockWv != null) {
                BusiStock stock = new BusiStock();
                BeanUtils.copyProperties(stockWv, stock);
                stock.setStockNum(storNum.negate());
                if (stockWv.getUseableNum().compareTo(BigDecimal.ZERO) > 0) {
                    stock.setUseableNum(storNum.negate());
                }
                try {
                    LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
                    qw.eq(BaseGoods::getMaterialCode, stock.getMaterialCode());
                    BaseGoods baseGoods = baseGoodsService.getOne(qw);
                    stock.setBarCode(baseGoods.getBarCode());
                } catch (Exception e) {

                }
                this.save(stock);
            }

        }
    }

    @Override
    public List<BusiStock> getListByStorTypeNo(String materialCode, String supplyNo, String storTypeNo, String orderBy) {
        return stockMapper.getListByStorTypeNo(materialCode, supplyNo, storTypeNo, orderBy);
    }



    @Override
    public BusiStock getListByStorTypeNoStockNum(String materialCode, String supply, String storTypeNo, int intValue) {
        return stockMapper.getListByStorTypeNoStockNum(materialCode, supply, storTypeNo, intValue);
    }

    /**
     * 取消指定的占用库存
     *
     * @param attr4
     */
    @Override
    public void cancelZyKu(String attr4) {

        BusiStockWv stockWv = stockWvService.getByUnique(attr4).get(0);
        Assert.notNull(stockWv, "指定库存不存在");


        // 插入负库存冲掉当前的占用库存
        this.saveFkc(stockWv.getUniqueNo(), stockWv.getStockNum(), stockWv.getUniqueNo());

        // 先判断当前托盘上是否有良品有就加上
        LambdaQueryWrapper<BusiStockWv> qwStowv = new LambdaQueryWrapper<>();
        qwStowv.gt(BusiStockWv::getStockNum, 0);
        qwStowv.eq(BusiStockWv::getStorageType, STOCK_STATUS_LP);
        qwStowv.eq(BusiStockWv::getStorageCode, stockWv.getStorageCode());
        qwStowv.eq(BusiStockWv::getStackNo, stockWv.getStackNo());
        BusiStockWv stockWvLp = stockWvService.getOne(qwStowv, false);

        // 插入正库存
        BusiStock newLp = new BusiStock();
        if (stockWvLp != null) {
            BeanUtils.copyProperties(stockWvLp, newLp);
            newLp.setStockNum(stockWv.getStockNum());
            newLp.setUseableNum(stockWv.getUseableNum());
        } else {
//            String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
            String stockNo = WmsStockUtil.getUniqueNo(newLp);
            BeanUtils.copyProperties(stockWv, newLp);
            newLp.setUniqueNo(stockNo);
        }
        try {
            LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseGoods::getMaterialCode, newLp.getMaterialCode());
            BaseGoods baseGoods = baseGoodsService.getOne(qw);
            newLp.setBarCode(baseGoods.getBarCode());
        } catch (Exception e) {

        }
        save(newLp);

    }


}
