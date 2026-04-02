package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.webapi.entity.*;
import com.base.modules.wms.busi.webapi.service.*;
import com.base.modules.wms.busi.webapi.entity.ConfStorType;
import com.base.modules.wms.util.WmsRedisUtil;
import com.base.modules.wms.util.WmsStockUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 鍙栨秷瑁呰溅鏈嶅姟绫?
 * 
 * 鍔熻兘鎻忚堪锛氬鐞嗗彇娑堣杞︿笟鍔￠€昏緫
 * - 鏌ヨ宸茶杞︿换鍔?
 * - 鎵惧洖搴忓垪鍙凤紙鏀寔鍘嗗彶琛級
 * - 绉诲姩搴忓垪鍙峰埌閫€鍥炲尯
 * - 鍥為€€宸茶杞︿换鍔?
 * - 鎵ｅ噺搴撳瓨骞剁敓鎴愭柊搴撳瓨
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ZhuangcheCancelService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private com.base.modules.wms.busi.webapi.service.IBusiScanLogWvHisService busiScanLogWvHisService;

    @Autowired
    private com.base.modules.wms.busi.webapi.service.IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    // 甯搁噺瀹氫箟
    private static final String TASK_STATUS_WWC_EN = "wwc";
    private static final String STOCK_STATUS_ZY = "ZY";
    private static final String STOR_TYPE_800 = "800";
    private static final String STOR_TYPE_900 = "900";
    private static final String WAREHOUSE_PMZ = "PMZ";

    /**
     * 鍙栨秷瑁呰溅鏂规硶
     * 
     * @param apiEntity API 璇锋眰鍙傛暟
     * @return 澶勭悊缁撴灉
     */
    public String quxiaozhuangche(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 浠撳簱
        String query03 = apiEntity.getQuery03(); // 鏌滃彿
        String query04 = apiEntity.getQuery04(); // 鍙夋澘鍙?
        
        log.info("寮€濮嬪彇娑堣杞︼細warehouse={}, containerNo={}, palletNo={}", 
            query02, query03, query04);

        try {
            // 1. 鏌ヨ宸茶杞︿换鍔?
            List<BusiTaskIm> tasks = queryYiZhuangcheTasks(query02, query04);

            // 2. 鎵惧洖搴忓垪鍙凤紙鏀寔鍘嗗彶琛級
            List<BusiScanLogWv> scanLogs = recoverSerialNumbers(query02, tasks);

            // 3. 绉诲姩搴忓垪鍙峰埌閫€鍥炲尯
            moveSerialNumbersToTuihui(scanLogs, query02);

            // 4. 鑾峰彇鐩爣搴撲綅锛?00 绫诲瀷锛?
            BaseBin targetBin = getTargetBin800(query02);
            ConfStorType storType = getStorType(targetBin);

            // 5. 鍥為€€宸茶杞︿换鍔″苟鐢熸垚鏂颁换鍔?
            rollbackTasks(tasks, targetBin, query02);

            // 6. 鎵ｅ噺搴撳瓨骞剁敓鎴愭柊搴撳瓨
            deductAndGenerateStock(tasks, targetBin, storType);

            log.info("鍙栨秷瑁呰溅瀹屾垚锛歸arehouse={}, palletNo={}", query02, query04);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("鍙栨秷瑁呰溅澶辫触", e);
            throw new JeecgBootException("T001(170):鍙栨秷瑁呰溅澶辫触锛? + e.getMessage());
        }
    }

    // ==================== 鏍稿績涓氬姟鏂规硶 ====================

    /**
     * 鏌ヨ宸茶杞︿换鍔?
     */
    private List<BusiTaskIm> queryYiZhuangcheTasks(String warehouseCode, String palletNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getImBatchNo, palletNo);
        wrapper.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getSourceType, STOR_TYPE_900);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException("T001(166):浠诲姟鏌ヨ澶辫触");
        }

        return tasks;
    }

    /**
     * 鎵惧洖搴忓垪鍙凤紙鏀寔鍘嗗彶琛級
     */
    private List<BusiScanLogWv> recoverSerialNumbers(String warehouseCode, List<BusiTaskIm> tasks) {
        // 1. 鏀堕泦鎵€鏈夌鍙?
        String stackNos = tasks.stream()
            .map(BusiTaskIm::getStackNo)
            .collect(Collectors.joining(","));

        // 2. 鏌ヨ褰撳墠搴忓垪鍙?
        LambdaQueryWrapper<BusiScanLogWv> currentWrapper = new LambdaQueryWrapper<>();
        currentWrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
        currentWrapper.in(BusiScanLogWv::getLinkNo, Arrays.asList(stackNos.split(",")));
        currentWrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_YI_ZHUANG_CHE_QU);

        List<BusiScanLogWv> currentList = busiScanLogWvService.list(currentWrapper);

        // 3. 濡傛灉褰撳墠娌℃湁锛屾煡璇㈠巻鍙茶〃
        List<BusiScanLogWv> recoveredList = new ArrayList<>();
        
        if (CollUtil.isEmpty(currentList)) {
            LambdaQueryWrapper<BusiScanLogWvHis> hisWrapper = new LambdaQueryWrapper<>();
            hisWrapper.eq(BusiScanLogWvHis::getAttr3, warehouseCode);
            hisWrapper.in(BusiScanLogWvHis::getLinkNo, Arrays.asList(stackNos.split(",")));
            
            List<BusiScanLogWvHis> hisList = busiScanLogWvHisService.list(hisWrapper);
            
            if (CollUtil.isNotEmpty(hisList)) {
                // 浠庡巻鍙茶〃鎭㈠鍒板綋鍓嶈〃
                for (BusiScanLogWvHis hisRecord : hisList) {
                    BusiScanLogWv currentRecord = new BusiScanLogWv();
                    oConvertUtils.copyProperties(hisRecord, currentRecord);
                    recoveredList.add(currentRecord);
                }
                log.info("浠庡巻鍙茶〃鎭㈠搴忓垪鍙凤細count={}", recoveredList.size());
            }
        } else {
            recoveredList.addAll(currentList);
        }

        if (CollUtil.isEmpty(recoveredList)) {
            throw new JeecgBootException("T001(167):搴忓垪鍙锋壘鍥炲け璐?);
        }

        return recoveredList;
    }

    /**
     * 绉诲姩搴忓垪鍙峰埌閫€鍥炲尯
     */
    private void moveSerialNumbersToTuihui(List<BusiScanLogWv> scanLogs, String warehouseCode) {
        // 纭畾閫€鍥炵被鍨?
        String targetType = WAREHOUSE_PMZ.equals(warehouseCode) 
            ? CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE 
            : CommonConstantLW.SX_XIA_JIA_TUI_HUI;

        // TODO: 璋冪敤搴忓垪鍙风Щ鍔ㄦ湇鍔?
        log.debug("绉诲姩搴忓垪鍙峰埌閫€鍥炲尯锛歝ount={}, targetType={}", scanLogs.size(), targetType);
    }

    /**
     * 鑾峰彇鐩爣搴撲綅锛?00 绫诲瀷锛?
     */
    private BaseBin getTargetBin800(String warehouseCode) {
        LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
        wrapper.eq(BaseBin::getGoodsStorTypeNo, STOR_TYPE_800);
        
        BaseBin bin = baseBinService.getOne(wrapper, false);
        if (bin == null) {
            throw new JeecgBootException("T001(168):800 绫诲瀷浠撲綅涓嶅瓨鍦?);
        }
        
        return bin;
    }

    /**
     * 鑾峰彇鍌ㄥ瀷淇℃伅
     */
    private ConfStorType getStorType(BaseBin bin) {
        return wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
    }

    /**
     * 鍥為€€宸茶杞︿换鍔″苟鐢熸垚鏂颁换鍔?
     */
    private void rollbackTasks(List<BusiTaskIm> tasks, BaseBin targetBin, String warehouseCode) {
        // 纭畾鏂颁换鍔＄殑 attr2 鍊?
        String newAttr2 = WAREHOUSE_PMZ.equals(warehouseCode) 
            ? CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE 
            : CommonConstantLW.SX_XIA_JIA_TUI_HUI;

        for (BusiTaskIm task : tasks) {
            // 1. 璋冪敤鎷ｉ厤鏈嶅姟鍥為€€
            callJipeiForRollback(task, targetBin);

            // 2. 鐢熸垚鏂颁换鍔?
            generateNewTask(task, targetBin, newAttr2);
        }
    }

    /**
     * 璋冪敤鎷ｉ厤鏈嶅姟鍥為€€
     */
    private void callJipeiForRollback(BusiTaskIm task, BaseBin targetBin) {
        ApiEntity jipeiParam = new ApiEntity();
        jipeiParam.setQuery03(targetBin.getBinNo()); // 鐩爣浠撲綅
        jipeiParam.setQuery27(task.getStackNo()); // 绠卞彿
        jipeiParam.setQuery28(null); // 杞︾墝鍙锋竻绌?
        jipeiParam.setQuery26(CommonConstantLW.SX_YI_ZHUANG_CHE_QU); // 绫诲瀷
        jipeiParam.setQuery30(CommonConstantLW.TASK_JIANYAN_QR); // 璐ㄦ纭

        // TODO: 璋冪敤 JipeiCoreService 鎴?MatsushitaJipeiService
        log.debug("璋冪敤鎷ｉ厤鏈嶅姟鍥為€€锛歜oxNo={}, targetBin={}", task.getStackNo(), targetBin.getBinNo());
    }

    /**
     * 鐢熸垚鏂颁换鍔?
     */
    private void generateNewTask(BusiTaskIm sourceTask, BaseBin targetBin, String newAttr2) {
        BusiTaskIm newTask = new BusiTaskIm();
        
        // 澶嶅埗灞炴€?
        oConvertUtils.copyProperties(sourceTask, newTask);
        
        // 璁剧疆鏂板睘鎬?
        newTask.setSourceStackNo(sourceTask.getStackNo());
        newTask.setCompleteNum(BigDecimal.ZERO);
        newTask.setAttr2(newAttr2);
        newTask.setTarType(targetBin.getGoodsStorTypeNo());
        newTask.setTarStorage(targetBin.getBinNo());
        newTask.setSourceType(targetBin.getGoodsStorTypeNo());
        newTask.setSourceStorage(targetBin.getBinNo());
        newTask.setId("");
        newTask.setCreateTime(null);
        newTask.setCreateBy("");
        
        busiTaskImService.save(newTask);
        log.debug("鐢熸垚鏂颁换鍔★細taskNo={}, attr2={}", newTask.getId(), newAttr2);
    }

    /**
     * 鎵ｅ噺搴撳瓨骞剁敓鎴愭柊搴撳瓨
     */
    private void deductAndGenerateStock(List<BusiTaskIm> tasks, BaseBin targetBin, ConfStorType storType) {
        int i = 0;
        
        for (BusiTaskIm task : tasks) {
            // 1. 鏌ヨ婧愬簱瀛橈紙900 绫诲瀷鍗犵敤搴撳瓨锛?
            LambdaQueryWrapper<BusiStockWv> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(BusiStockWv::getStackNo, task.getStackNo());
            stockWrapper.eq(BusiStockWv::getMaterialCode, task.getMaterialCode());
            stockWrapper.eq(BusiStockWv::getStorTypeNo, STOR_TYPE_900);
            stockWrapper.gt(BusiStockWv::getStockNum, 0);
            stockWrapper.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);

            List<BusiStockWv> stockList = busiStockWvService.list(stockWrapper);
            
            log.info("鍙栨秷瑁呰溅锛氬簱瀛樻潯鏁帮細{}-绗瑊}娆″惊鐜?, stockList.size(), i++);

            // 2. 鎵ｅ噺骞剁敓鎴愭柊搴撳瓨
            if (CollUtil.isNotEmpty(stockList)) {
                for (BusiStockWv stock : stockList) {
                    // 鎵ｅ噺鍗犵敤搴撳瓨
                    busiStockService.saveFkc(stock, stock.getStockNum(), task.getLinkNo());
                    
                    // 鐢熸垚鏂板簱瀛橈紙800 绫诲瀷锛?
                    generateNewStock(stock, targetBin, storType);
                }
            }
        }
    }

    /**
     * 鐢熸垚鏂板簱瀛?
     */
    private void generateNewStock(BusiStockWv sourceStock, BaseBin targetBin, ConfStorType storType) {
        BusiStock newStock = new BusiStock();
        
        // 澶嶅埗灞炴€?
        oConvertUtils.copyProperties(sourceStock, newStock);
        
        // 璁剧疆鏂板睘鎬?
        newStock.setStorageCode(targetBin.getBinNo());
        newStock.setStorTypeNo(targetBin.getGoodsStorTypeNo());
        newStock.setStorTypeName(storType.getStorTypeName());
        newStock.setUniqueNo(WmsStockUtil.getUniqueNo(newStock));
        
        busiStockService.save(newStock);
        log.debug("鐢熸垚鏂板簱瀛橈細materialCode={}, binNo={}, qty={}", 
            sourceStock.getMaterialCode(), targetBin.getBinNo(), sourceStock.getStockNum());
    }
}
