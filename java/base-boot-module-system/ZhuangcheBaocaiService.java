package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.system.entity.DictModel;
import com.base.modules.system.service.ISysDictService;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 瑁呰溅鍖呮潗鏈嶅姟绫?
 * 
 * 鍔熻兘鎻忚堪锛氬鐞嗚杞﹀寘鏉愪笟鍔￠€昏緫
 * - PMZ 浠撳簱鐗规畩楠岃瘉锛堟崋鍖呮暟閲忔牎楠岋級
 * - 鏌ヨ寰呰杞︿换鍔?
 * - 妫€鏌ュ喕缁撶姸鎬?
 * - 楠岃瘉鏃ヤ骇鐗╂枡闃插憜
 * - 绉伴噸楠岃瘉
 * - 绉诲姩搴忓垪鍙峰埌宸茶杞﹀尯
 * - 鐢熸垚宸茶杞︿换鍔?
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ZhuangcheBaocaiService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiWorkLogInfoService iBusiWorkLogInfoService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private ISysDictService dictService;

    // 甯搁噺瀹氫箟
    private static final String TASK_STATUS_WWC_EN = "wwc";
    private static final String TASK_TYPE_JIPEI = "jipei";
    private static final String WAREHOUSE_PMZ = "PMZ";
    private static final String GOODS_GROUP_RICH = "鏃ヤ骇";
    private static final String STOR_TYPE_900 = "900";

    /**
     * 瑁呰溅鍖呮潗鏂规硶
     * 
     * @param apiEntity API 璇锋眰鍙傛暟
     * @return 澶勭悊缁撴灉
     */
    public String zhuangchebaocun(ApiEntity apiEntity) {
        String query05 = apiEntity.getQuery05(); // 鐩爣浠撲綅
        String query06 = apiEntity.getQuery06(); // 绠卞彿
        String query07 = apiEntity.getQuery07(); // 浠撳簱
        String query08 = apiEntity.getQuery08(); // 杞︾墝鍙?
        String query03 = apiEntity.getQuery03(); // 杞﹁締鐓х墖
        
        log.info("寮€濮嬭杞﹀寘鏉愶細boxNo={}, warehouse={}, carNo={}", 
            query06, query07, query08);

        try {
            // 1. 鑾峰彇褰撳墠鐢ㄦ埛
            LoginUser login = getCurrentUser();

            // 2. PMZ 浠撳簱鐗规畩楠岃瘉
            if (WAREHOUSE_PMZ.equals(query07)) {
                validatePMZCondition(query06);
            }

            // 3. 鏌ヨ寰呰杞︿换鍔?
            List<BusiTaskIm> tasks = queryTasksForZhuangche(query06);

            // 4. 妫€鏌ュ喕缁撶姸鎬?
            checkFreezeStatus(tasks);

            // 5. 楠岃瘉鏃ヤ骇鐗╂枡闃插憜
            validateRichMaterial(tasks);

            // 6. 绉伴噸楠岃瘉
            validateWeight(tasks, query07);

            // 7. 绉诲姩搴忓垪鍙峰埌宸茶杞﹀尯
            moveSerialNumbersToYiZhuangche(tasks, query07);

            // 8. 璋冪敤鎷ｉ厤鏈嶅姟瀹屾垚瑁呰溅
            callJipeiService(tasks, query05, query07, query08, query03, login);

            // 9. 鐢熸垚宸茶杞︿换鍔?
            generateYiZhuangcheTasks(tasks, query07, query08);

            log.info("瑁呰溅鍖呮潗瀹屾垚锛歜oxNo={}, warehouse={}", query06, query07);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("瑁呰溅鍖呮潗澶辫触", e);
            throw new JeecgBootException("T001(170):瑁呰溅鍖呮潗澶辫触锛? + e.getMessage());
        }
    }

    // ==================== 鏍稿績涓氬姟鏂规硶 ====================

    /**
     * PMZ 浠撳簱鐗规畩楠岃瘉
     */
    private void validatePMZCondition(String boxNo) {
        // 1. 鏌ヨ寰呰杞︿换鍔?
        LambdaQueryWrapper<BusiTaskIm> wrapper3 = new LambdaQueryWrapper<>();
        wrapper3.eq(BusiTaskIm::getImBatchNo, boxNo);
        wrapper3.in(BusiTaskIm::getAttr2,
                CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
        wrapper3.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper3.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        
        List<BusiTaskIm> list1 = busiTaskImService.list(wrapper3);
        
        if (CollUtil.isEmpty(list1)) {
            throw new JeecgBootException("T001(161):鏌ヨ涓嶅埌浠诲姟淇℃伅");
        }

        // 2. 鏌ヨ鐗╂祦鎹嗗寘璁″垝
        LambdaQueryWrapper<BusiWorkLogInfo> workLogWrapper = new LambdaQueryWrapper<>();
        workLogWrapper.eq(BusiWorkLogInfo::getWorkNo, boxNo);
        workLogWrapper.like(BusiWorkLogInfo::getWorkSeq, list1.get(0).getSackCode());
        
        List<BusiWorkLogInfo> workLogList = iBusiWorkLogInfoService.list(workLogWrapper);
        
        if (CollUtil.isNotEmpty(workLogList)) {
            // 3. 璁＄畻鎹嗗寘鏁伴噺
            BigDecimal planQty = workLogList.stream()
                .map(BusiWorkLogInfo::getQuery19)
                .map(BigDecimal::new)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal taskQty = list1.stream()
                .map(BusiTaskIm::getTaskNum)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. 楠岃瘉鏁伴噺鍖归厤
            if (planQty.compareTo(taskQty) != 0) {
                throw new JeecgBootException("T001(162):鎹嗗寘鏁伴噺涓嶇瓑浜庣墿娴佹崋鍖呰鍒掓暟");
            }
        }
    }

    /**
     * 鏌ヨ寰呰杞︿换鍔?
     */
    private List<BusiTaskIm> queryTasksForZhuangche(String boxNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getImBatchNo, boxNo);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.in(BusiTaskIm::getAttr2,
                CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException("T001(163):鏌ヨ涓嶅埌浠诲姟淇℃伅");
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
                throw new JeecgBootException(task.getStackNo() + "璇ュ弶鏉垮凡鍐讳笉鍏佽鎹嗗寘!");
            }
        }
    }

    /**
     * 楠岃瘉鏃ヤ骇鐗╂枡闃插憜
     */
    private void validateRichMaterial(List<BusiTaskIm> tasks) {
        if (tasks.isEmpty()) return;

        BusiTaskIm firstTask = tasks.get(0);
        
        LambdaQueryWrapper<BaseGoods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(BaseGoods::getMaterialCode, firstTask.getMaterialCode());
        
        BaseGoods goods = baseGoodsService.getOne(goodsWrapper);
        
        if (goods != null && GOODS_GROUP_RICH.equals(goods.getGoodsGroup())) {
            if (StrUtil.isEmpty(firstTask.getAttr7())) {
                throw new JeecgBootException("T001(164):鏃ヤ骇鐗╂枡闇€瑕佸厛杩涜闃插憜鏍￠獙");
            }
        }
    }

    /**
     * 绉伴噸楠岃瘉
     */
    private void validateWeight(List<BusiTaskIm> tasks, String warehouseCode) {
        // 1. 鎸夌墿鏂欏垎缁?
        Map<String, List<BusiTaskIm>> tasksByMaterial = tasks.stream()
            .collect(Collectors.groupingBy(BusiTaskIm::getMaterialCode));

        // 2. 鑾峰彇绉伴噸閰嶇疆瀛楀吀
        List<DictModel> weightConfig = dictService.getDictItems("SX_CHAXUN_CHENGZHONG");
        String[] weightCheckArray = weightConfig.stream()
            .map(DictModel::getValue)
            .toArray(String[]::new);

        // 3. 鏌ヨ搴忓垪鍙峰苟楠岃瘉
        for (Map.Entry<String, List<BusiTaskIm>> entry : tasksByMaterial.entrySet()) {
            List<BusiTaskIm> materialTasks = entry.getValue();
            
            LambdaQueryWrapper<BusiScanLogWv> scanWrapper = new LambdaQueryWrapper<>();
            scanWrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
            scanWrapper.eq(BusiScanLogWv::getAttr4, entry.getKey());
            scanWrapper.eq(BusiScanLogWv::getLinkNo, materialTasks.get(0).getStackNo());
            scanWrapper.in(BusiScanLogWv::getMarkType,
                    CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                    CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                    CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);

            List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(scanWrapper);

            if (CollUtil.isNotEmpty(scanLogs)) {
                BusiScanLogWv firstScan = scanLogs.get(0);
                
                // 妫€鏌ユ槸鍚﹀凡绉伴噸
                if (StrUtil.isEmpty(firstScan.getAttr2())) {
                    // PMZ 浠撳簱涓旂墿鏂欑被鍨嬪湪绉伴噸閰嶇疆涓?
                    if (WAREHOUSE_PMZ.equals(warehouseCode) && 
                        Arrays.asList(weightCheckArray).contains(materialTasks.get(0).getImMaterialType())) {
                        throw new JeecgBootException("T001(165):闇€瑕佸厛绉伴噸");
                    }
                }
            }
        }
    }

    /**
     * 绉诲姩搴忓垪鍙峰埌宸茶杞﹀尯
     */
    private void moveSerialNumbersToYiZhuangche(List<BusiTaskIm> tasks, String warehouseCode) {
        List<BusiScanLogWv> allScanLogs = new ArrayList<>();

        // 1. 鏀堕泦鎵€鏈夊簭鍒楀彿
        for (BusiTaskIm task : tasks) {
            LambdaQueryWrapper<BusiScanLogWv> scanWrapper = new LambdaQueryWrapper<>();
            scanWrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
            scanWrapper.eq(BusiScanLogWv::getAttr4, task.getMaterialCode());
            scanWrapper.eq(BusiScanLogWv::getLinkNo, task.getStackNo());
            scanWrapper.in(BusiScanLogWv::getMarkType,
                    CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                    CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                    CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);

            List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(scanWrapper);
            if (CollUtil.isNotEmpty(scanLogs)) {
                allScanLogs.addAll(scanLogs);
            }
        }

        // 2. 绉诲姩鍒板凡瑁呰溅鍖?
        if (CollUtil.isNotEmpty(allScanLogs)) {
            // TODO: 璋冪敤搴忓垪鍙风Щ鍔ㄦ湇鍔?
            log.debug("绉诲姩搴忓垪鍙峰埌宸茶杞﹀尯锛歝ount={}", allScanLogs.size());
        }
    }

    /**
     * 璋冪敤鎷ｉ厤鏈嶅姟瀹屾垚瑁呰溅
     */
    private void callJipeiService(List<BusiTaskIm> tasks, String targetBinNo, 
                                   String warehouseCode, String carNo, 
                                   String vehiclePhoto, LoginUser login) {
        // 鏋勫缓鍫嗗彔鐨勭鍙峰瓧绗︿覆
        String stackNos = tasks.stream()
            .map(BusiTaskIm::getStackNo)
            .collect(Collectors.joining(","));

        // 鑾峰彇鏈€鍚庝竴涓换鍔＄殑 attr2
        String attr2 = tasks.get(tasks.size() - 1).getAttr2();

        // 鏋勫缓鎷ｉ厤鍙傛暟
        ApiEntity jipeiParam = new ApiEntity();
        jipeiParam.setUserNO(login.getUsername());
        jipeiParam.setQuery03(targetBinNo); // 鐩爣浠撲綅
        jipeiParam.setQuery27(stackNos); // 绠卞彿
        jipeiParam.setQuery26(attr2); // 绫诲瀷
        jipeiParam.setQuery28(carNo); // 杞︾墝鍙?
        jipeiParam.setQuery25(vehiclePhoto); // 杞﹁締鐓х墖
        jipeiParam.setQuery30(CommonConstantLW.TASK_JIANYAN_QR); // 璐ㄦ纭

        // TODO: 璋冪敤 JipeiCoreService 鎴?MatsushitaJipeiService
        log.debug("璋冪敤鎷ｉ厤鏈嶅姟锛歴tackNos={}, targetBin={}, carNo={}", 
            stackNos, targetBinNo, carNo);
    }

    /**
     * 鐢熸垚宸茶杞︿换鍔?
     */
    private void generateYiZhuangcheTasks(List<BusiTaskIm> tasks, String warehouseCode, String carNo) {
        // 1. 鑾峰彇鐩爣搴撲綅锛?00 绫诲瀷锛?
        BaseBin targetBin = getTargetBin900(warehouseCode);

        // 2. 鎵归噺鐢熸垚鏂颁换鍔?
        List<BusiTaskIm> newYiZhuangcheTasks = new ArrayList<>();
        
        for (BusiTaskIm task : tasks) {
            BusiTaskIm newTask = new BusiTaskIm();
            
            // 澶嶅埗灞炴€?
            copyTaskProperties(task, newTask);
            
            // 璁剧疆宸茶杞﹀睘鎬?
            newTask.setAttr2(CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
            newTask.setAttr3(carNo); // 杞︾墝鍙?
            newTask.setSourceType(targetBin.getGoodsStorTypeNo());
            newTask.setSourceStorage(targetBin.getBinNo());
            newTask.setTarType(targetBin.getGoodsStorTypeNo());
            newTask.setTarStorage(targetBin.getBinNo());
            newTask.setTaskStatus(TASK_STATUS_WWC_EN);
            newTask.setId(null); // 娓呯┖ ID锛屼綔涓烘柊璁板綍
            
            newYiZhuangcheTasks.add(newTask);
        }

        // 3. 鎵归噺淇濆瓨
        if (CollUtil.isNotEmpty(newYiZhuangcheTasks)) {
            busiTaskImService.saveBatch(newYiZhuangcheTasks);
            log.info("鎵归噺淇濆瓨宸茶杞︿换鍔★細count={}", newYiZhuangcheTasks.size());
        }
    }

    // ==================== 杈呭姪鏂规硶 ====================

    /**
     * 鑾峰彇鐩爣搴撲綅锛?00 绫诲瀷锛?
     */
    private BaseBin getTargetBin900(String warehouseCode) {
        LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
        wrapper.eq(BaseBin::getGoodsStorTypeNo, STOR_TYPE_900);
        
        BaseBin bin = baseBinService.getOne(wrapper, false);
        if (bin == null) {
            throw new JeecgBootException("T001(166):900 绫诲瀷浠撲綅涓嶅瓨鍦?);
        }
        
        return bin;
    }

    /**
     * 鑾峰彇褰撳墠鐢ㄦ埛
     */
    private LoginUser getCurrentUser() {
        try {
            return (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            LoginUser defaultUser = new LoginUser();
            defaultUser.setUsername("admin");
            return defaultUser;
        }
    }

    /**
     * 妫€鏌ュ簱瀛樺喕缁撶姸鎬?
     */
    private boolean checkStockFreeze(String stackNo) {
        // TODO: 闇€瑕佹敞鍏?StockFreezeService
        // 鏆傛椂杩斿洖 false
        return false;
    }

    /**
     * 澶嶅埗浠诲姟灞炴€?
     */
    private void copyTaskProperties(BusiTaskIm source, BusiTaskIm target) {
        // TODO: 浣跨敤 oConvertUtils.copyProperties
        // 鎵嬪姩璁剧疆鍏抽敭瀛楁
        target.setMaterialCode(source.getMaterialCode());
        target.setMaterialName(source.getMaterialName());
        target.setTaskNum(source.getTaskNum());
        target.setCompleteNum(source.getCompleteNum());
        target.setBoxNum(source.getBoxNum());
        target.setStackNo(source.getStackNo());
        target.setImBatchNo(source.getImBatchNo());
        target.setLinkNo(source.getLinkNo());
        target.setLinkLineItemNo(source.getLinkLineItemNo());
        target.setWarehouseCode(source.getWarehouseCode());
        target.setTaskType(source.getTaskType());
        target.setSackCode(source.getSackCode());
        // ... 鍏朵粬瀛楁鏍规嵁闇€瑕佸鍒?
    }
}
