package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * 鐞嗚揣鍖呮潗鏈嶅姟绫?
 * 
 * 鍔熻兘鎻忚堪锛氬鐞嗙悊璐у寘鏉愪笟鍔￠€昏緫
 * - 鏌ヨ寰呯悊璐т换鍔?
 * - 楠岃瘉鐞嗚揣鏉′欢
 * - 绉诲姩搴忓垪鍙?
 * - 鐢熸垚鐞嗚揣璁板綍
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class LihuoBaocaiService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    // 甯搁噺瀹氫箟
    private static final String TASK_STATUS_WWC_EN = "wwc";

    /**
     * 鐞嗚揣鍖呮潗鏂规硶
     * 
     * @param apiEntity API 璇锋眰鍙傛暟
     * @return 澶勭悊缁撴灉
     */
    public String lihuobaocun(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 浠撳簱
        String query03 = apiEntity.getQuery03(); // 绠卞彿
        String query04 = apiEntity.getQuery04(); // 浠撲綅
        
        log.info("寮€濮嬬悊璐у寘鏉愶細warehouse={}, boxNo={}, binNo={}", query02, query03, query04);

        try {
            // 1. 楠岃瘉鐩爣搴撲綅
            BaseBin targetBin = validateTargetBin(query04, query02);

            // 2. 鏌ヨ寰呯悊璐т换鍔?
            List<BusiTaskIm> tasks = queryLihuoTasks(query03, query02);

            // 3. 妫€鏌ュ喕缁撶姸鎬?
            checkFreezeStatus(tasks);

            // 4. 绉诲姩搴忓垪鍙峰埌鐞嗚揣鍖?
            moveSerialNumbersToLihuo(tasks, query02);

            // 5. 鐢熸垚鐞嗚揣璁板綍
            generateLihuoRecord(tasks, targetBin);

            log.info("鐞嗚揣鍖呮潗瀹屾垚锛歸arehouse={}, boxNo={}", query02, query03);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("鐞嗚揣鍖呮潗澶辫触", e);
            throw new JeecgBootException("T001(175):鐞嗚揣鍖呮潗澶辫触锛? + e.getMessage());
        }
    }

    // ==================== 鏍稿績涓氬姟鏂规硶 ====================

    /**
     * 楠岃瘉鐩爣搴撲綅
     */
    private BaseBin validateTargetBin(String binNo, String warehouseCode) {
        LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
        wrapper.eq(BaseBin::getBinNo, binNo);
        
        BaseBin bin = baseBinService.getOne(wrapper, false);
        if (bin == null) {
            throw new JeecgBootException("T001(176):浠撲綅涓嶅瓨鍦?);
        }
        return bin;
    }

    /**
     * 鏌ヨ寰呯悊璐т换鍔?
     */
    private List<BusiTaskIm> queryLihuoTasks(String boxNo, String warehouseCode) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getImBatchNo, boxNo);
        wrapper.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        // TODO: 鏍规嵁瀹為檯闇€姹傛坊鍔?attr2 鏉′欢
        
        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException("T001(177):鏌ヨ涓嶅埌浠诲姟");
        }

        return tasks;
    }

    /**
     * 妫€鏌ュ喕缁撶姸鎬?
     */
    private void checkFreezeStatus(List<BusiTaskIm> tasks) {
        for (BusiTaskIm task : tasks) {
            boolean isFrozen = checkStockFreeze(task.getStackNo());
            if (isFrozen) {
                throw new JeecgBootException(task.getStackNo() + "璇ュ弶鏉垮凡鍐荤粨锛屼笉鍏佽鐞嗚揣!");
            }
        }
    }

    /**
     * 绉诲姩搴忓垪鍙峰埌鐞嗚揣鍖?
     */
    private void moveSerialNumbersToLihuo(List<BusiTaskIm> tasks, String warehouseCode) {
        List<BusiScanLogWv> allScanLogs = new ArrayList<>();

        for (BusiTaskIm task : tasks) {
            LambdaQueryWrapper<BusiScanLogWv> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
            wrapper.eq(BusiScanLogWv::getAttr4, task.getMaterialCode());
            wrapper.in(BusiScanLogWv::getLinkNo, task.getStackNo());
            // TODO: 鏍规嵁瀹為檯闇€姹傛坊鍔?markType 鏉′欢

            List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(wrapper);
            if (CollUtil.isNotEmpty(scanLogs)) {
                allScanLogs.addAll(scanLogs);
            }
        }

        if (CollUtil.isNotEmpty(allScanLogs)) {
            // TODO: 璋冪敤搴忓垪鍙风Щ鍔ㄦ湇鍔?
            log.debug("绉诲姩搴忓垪鍙峰埌鐞嗚揣鍖猴細count={}", allScanLogs.size());
        }
    }

    /**
     * 鐢熸垚鐞嗚揣璁板綍
     */
    private void generateLihuoRecord(List<BusiTaskIm> tasks, BaseBin targetBin) {
        // TODO: 瀹炵幇鐞嗚揣璁板綍鐢熸垚閫昏緫
        log.debug("鐢熸垚鐞嗚揣璁板綍锛歵askCount={}, binNo={}", tasks.size(), targetBin.getBinNo());
    }

    /**
     * 妫€鏌ュ簱瀛樺喕缁撶姸鎬?
     */
    private boolean checkStockFreeze(String stackNo) {
        // TODO: 闇€瑕佹敞鍏?StockFreezeService
        return false;
    }
}
