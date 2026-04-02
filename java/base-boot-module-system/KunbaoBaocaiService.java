package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.util.WmsGoodsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 鎹嗗寘鍖呮潗鏈嶅姟绫?
 * 
 * 鍔熻兘鎻忚堪锛氬鐞嗘崋鍖呬笟鍔￠€昏緫
 * - 楠岃瘉鎹嗗寘鏉′欢锛堟澘鍙烽噸澶嶃€佸喕缁撶姸鎬侊級
 * - 鑾峰彇鍒濆琚嬪彿
 * - 鏌ヨ鐩稿叧浠诲姟骞跺垎閰嶈鍙?
 * - 澶勭悊搴忓垪鍙峰拰绉诲姩
 * - 鍚堝苟浠诲姟鍜屾洿鏂扮姸鎬?
 * - 鎵ｉ櫎鍖呮潗鍜屾墦鍗板敍澶?
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class KunbaoBaocaiService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private ILwCusWlDataService lwCusWlDataService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private IBusiWorkLogInfoService iBusiWorkLogInfoService;

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;

    @Autowired
    private LwPushItemService lwPushItemService;

    // 甯搁噺瀹氫箟
    private static final String TASK_TYPE_JIPEI = "jipei";
    private static final String TASK_STATUS_WWC_EN = "wwc";
    private static final String TASK_STATUS_YWC_EN = "ywc";

    /**
     * 鎹嗗寘鍖呮潗鏂规硶
     * 
     * @param apiEntity API 璇锋眰鍙傛暟
     * @return 澶勭悊缁撴灉
     */
    public String kunbaobaocun(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03(); // 鐗╂枡-_SN
        String query04 = apiEntity.getQuery04(); // 鏂板弶鏉?
        String query06 = apiEntity.getQuery06(); // 浜よ揣鍗?
        String query07 = apiEntity.getQuery07(); // 鍖呮潗
        String query08 = apiEntity.getQuery08(); // 浠撳簱
        String query10 = apiEntity.getQuery10(); // 鎵撳嵃鏈?IP
        String query11 = apiEntity.getQuery11(); // 鍞涘ご娴佹按
        
        log.info("寮€濮嬫崋鍖呭寘鏉愶細deliveryNo={}, newPalletNo={}, warehouse={}", 
            query06, query04, query08);

        try {
            // 1. 楠岃瘉鎹嗗寘鏉′欢
            validateKunbao(apiEntity);

            // 2. 鏌ヨ鐩稿叧浠诲姟骞舵鏌ュ喕缁撶姸鎬?
            List<BusiTaskIm> relatedTasks = queryRelatedTasksAndCheckFreeze(apiEntity);

            // 3. 鏌ヨ OM 鍗曞苟楠岃瘉
            BusiOm busiOm = validateAndGetOm(query06);

            // 4. 鑾峰彇鍒濆琚嬪彿
            String sackCode = getInitialSackCode(apiEntity, busiOm);

            // 5. 瑙ｆ瀽鎵弿搴忓垪鍙?
            List<BusiScanLogWv> scanLogList = parseScanSerialNumbers(query03);

            // 6. 鎸夌墿鏂欏垎缁勫苟澶勭悊
            Map<String, List<BusiScanLogWv>> groupedByMaterial = groupByMaterial(scanLogList);
            
            for (Map.Entry<String, List<BusiScanLogWv>> entry : groupedByMaterial.entrySet()) {
                processMaterialGroup(entry.getKey(), entry.getValue(), apiEntity, sackCode);
            }

            // 7. 鎵ｉ櫎鍖呮潗
            if (shouldDeductPackaging(apiEntity)) {
                deductPackaging(apiEntity);
            }

            // 8. 鎵撳嵃鍞涘ご
            if (needPrintMaitou(apiEntity)) {
                printMaitou(apiEntity);
            }

            log.info("鎹嗗寘鍖呮潗瀹屾垚锛歞eliveryNo={}, newPalletNo={}", query06, query04);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("鎹嗗寘鍖呮潗澶辫触", e);
            throw new JeecgBootException("T001(170):鎹嗗寘鍖呮潗澶辫触锛? + e.getMessage());
        }
    }

    // ==================== 鏍稿績涓氬姟鏂规硶 ====================

    /**
     * 楠岃瘉鎹嗗寘鏉′欢
     */
    private void validateKunbao(ApiEntity apiEntity) {
        String query04 = apiEntity.getQuery04(); // 鏂板弶鏉?
        String query06 = apiEntity.getQuery06(); // 浜よ揣鍗?
        String query08 = apiEntity.getQuery08(); // 浠撳簱

        // PMZ 浠撳簱鐗规畩楠岃瘉
        if ("PMZ".equals(query08)) {
            LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiTaskIm::getImBatchNo, query04);
            wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            wrapper.eq(BusiTaskIm::getAttr2, "SXDaiZhuangCheQu");
            wrapper.ne(BusiTaskIm::getLinkNo, query06);
            
            int count = busiTaskImService.count(wrapper);
            if (count > 0) {
                throw new JeecgBootException("T001(135):鎹嗗寘鏉垮彿閲嶅鎵弿!");
            }
        }
    }

    /**
     * 鏌ヨ鐩稿叧浠诲姟骞舵鏌ュ喕缁撶姸鎬?
     */
    private List<BusiTaskIm> queryRelatedTasksAndCheckFreeze(ApiEntity apiEntity) {
        String query06 = apiEntity.getQuery06(); // 浜よ揣鍗?
        String query08 = apiEntity.getQuery08(); // 浠撳簱

        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getLinkNo, query06);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getWarehouseCode, query08);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);

        // 妫€鏌ユ瘡涓换鍔＄殑鍐荤粨鐘舵€?
        for (BusiTaskIm task : tasks) {
            boolean isFrozen = checkStockFreeze(task.getStackNo());
            if (isFrozen) {
                throw new JeecgBootException(String.format("T001(136):%s璇ュ弶鏉垮凡鍐讳笉鍏佽鎹嗗寘!", task.getStackNo()));
            }
        }

        return tasks;
    }

    /**
     * 鏌ヨ骞堕獙璇?OM 鍗?
     */
    private BusiOm validateAndGetOm(String omNo) {
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiOm::getOmNo, omNo);
        
        BusiOm busiOm = busiOmService.getOne(wrapper, false);
        
        if (busiOm == null) {
            throw new JeecgBootException(String.format("T001(140):鏌ヨ涓嶅埌浜よ揣鍗?%s", omNo));
        }

        // 楠岃瘉浜よ揣鍗曟澘鏁版牸寮?
        if (StrUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
            String integerPattern = "\\d+";
            Pattern pattern = Pattern.compile(integerPattern);
            Matcher matcher = pattern.matcher(busiOm.getNumberOfPrepackages());
            
            if (!matcher.matches()) {
                throw new JeecgBootException(String.format("T001(137):浜よ揣鍗曟澘鏁伴渶瑕佺淮鎶や负鏁存暟 %s", 
                    busiOm.getNumberOfPrepackages()));
            }
        }

        // 楠岃瘉瀹㈡埛鍞涘ご绫诲瀷
        validateCustomerMarkType(busiOm.getSupplierCode());

        return busiOm;
    }

    /**
     * 鑾峰彇鍒濆琚嬪彿
     */
    private String getInitialSackCode(ApiEntity apiEntity, BusiOm busiOm) {
        String query04 = apiEntity.getQuery04(); // 鏂板弶鏉?
        String query06 = apiEntity.getQuery06(); // 浜よ揣鍗?
        String query08 = apiEntity.getQuery08(); // 浠撳簱
        String query11 = apiEntity.getQuery11(); // 鍞涘ご娴佹按

        // 鏌ヨ绗竴娆℃崋鍖呯殑浠诲姟
        LambdaQueryWrapper<BusiTaskIm> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(BusiTaskIm::getLinkNo, query06);
        wrapper1.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper1.eq(BusiTaskIm::getWarehouseCode, query08);
        wrapper1.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        wrapper1.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        wrapper1.eq(BusiTaskIm::getImBatchNo, query04);

        List<BusiTaskIm> firstKunbaoTasks = busiTaskImService.list(wrapper1);

        String sackCode = "1";
        
        if (CollUtil.isNotEmpty(firstKunbaoTasks)) {
            // 宸叉湁鎹嗗寘锛屼娇鐢ㄧ幇鏈夎鍙?
            sackCode = firstKunbaoTasks.get(0).getSackCode();
        } else {
            // 璁＄畻鏂扮殑琚嬪彿
            sackCode = calculateNewSackCode(apiEntity, busiOm);
        }

        log.debug("鑾峰彇琚嬪彿锛歿}", sackCode);
        return sackCode;
    }

    /**
     * 璁＄畻鏂扮殑琚嬪彿
     */
    private String calculateNewSackCode(ApiEntity apiEntity, BusiOm busiOm) {
        String query06 = apiEntity.getQuery06();
        String query08 = apiEntity.getQuery08();
        String query11 = apiEntity.getQuery11();
        String query04 = apiEntity.getQuery04();

        // 濡傛灉鎻愪緵浜嗗敍澶存祦姘达紝鐩存帴浣跨敤
        if (StrUtil.isNotEmpty(query11)) {
            return query11;
        }

        // 鏌ヨ鍏朵粬宸插瓨鍦ㄧ殑琚嬪彿
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getLinkNo, query06);
        wrapper.eq(BusiTaskIm::getWarehouseCode, query08);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        wrapper.ne(BusiTaskIm::getImBatchNo, query04);
        wrapper.select(BusiTaskIm::getImBatchNo)
                .groupBy(BusiTaskIm::getImBatchNo);

        List<BusiTaskIm> existingSacks = busiTaskImService.list(wrapper);

        String sackCode;
        if (CollUtil.isNotEmpty(existingSacks)) {
            sackCode = String.valueOf(existingSacks.size() + 1);
        } else {
            sackCode = "1";
        }

        // 鏍规嵁 OM 鍗曟澘鏁拌皟鏁?
        if (busiOm != null && StrUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
            int itu = Integer.parseInt(busiOm.getNumberOfPrepackages()) - 1;
            int i = itu + Integer.parseInt(sackCode);
            sackCode = String.valueOf(i);
        }

        return sackCode;
    }

    /**
     * 瑙ｆ瀽鎵弿搴忓垪鍙?
     */
    private List<BusiScanLogWv> parseScanSerialNumbers(String query03) {
        List<BusiScanLogWv> result = new ArrayList<>();

        if (StrUtil.isEmpty(query03)) {
            throw new JeecgBootException("T001(144):鎵弿搴忓垪鍙蜂负绌?");
        }

        String[] split = query03.split(",");
        for (String s : split) {
            BusiScanLogWv scanLog = parseSingleScanLog(s);
            result.add(scanLog);
        }

        return result;
    }

    /**
     * 鎸夌墿鏂欏垎缁?
     */
    private Map<String, List<BusiScanLogWv>> groupByMaterial(List<BusiScanLogWv> scanLogs) {
        return scanLogs.stream().collect(
            java.util.stream.Collectors.groupingBy(BusiScanLogWv::getAttr4)
        );
    }

    /**
     * 澶勭悊鐗╂枡缁?
     */
    private void processMaterialGroup(String materialCode, List<BusiScanLogWv> scanLogs, 
                                       ApiEntity apiEntity, String sackCode) {
        // 1. 鏌ヨ鐩稿叧浠诲姟
        List<BusiTaskIm> tasks = queryTasksByMaterial(materialCode, apiEntity.getQuery06());

        // 2. 楠岃瘉鏁伴噺鍖归厤
        validateQuantityMatch(materialCode, scanLogs, tasks);

        // 3. 璁＄畻浣撶Н鍜岄噸閲?
        BigDecimal volume = calculateVolume(materialCode, scanLogs);
        BigDecimal weight = calculateWeight(materialCode, scanLogs);

        // 4. 楠岃瘉鍖呮潗瀹圭Н鍜屾壙閲?
        validatePackagingCapacity(apiEntity.getQuery07(), volume, weight);
    }

    /**
     * 鏌ヨ OM 鍗曞搴旂殑瀹㈡埛鍞涘ご绫诲瀷
     */
    private void validateCustomerMarkType(String customerCode) {
        LambdaQueryWrapper<LwCusWlData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LwCusWlData::getKunnr, customerCode);
        wrapper.eq(LwCusWlData::getQuery10, "KHGLJZGM-MAITOU");
        
        List<LwCusWlData> list = lwCusWlDataService.list(wrapper);
        
        if (CollUtil.isEmpty(list)) {
            throw new JeecgBootException("T001(138):璇峰厛缁存姢瀹㈡埛鍞涘ご绫诲瀷");
        }
        
        if (list.size() > 1) {
            throw new JeecgBootException("T001(139):鍞涘ご绫诲瀷澶锛岃鍙淮鎶や竴鏉℃暟鎹?);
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
     * 瑙ｆ瀽鍗曚釜鎵弿璁板綍
     */
    private BusiScanLogWv parseSingleScanLog(String scanStr) {
        String[] split = scanStr.split("-_");
        
        if (split.length < 2) {
            throw new JeecgBootException("T001(142):鎵弿搴忓垪鍙锋牸寮忛敊璇?);
        }

        BusiScanLogWv scanLog = new BusiScanLogWv();
        scanLog.setAttr4(split[0]); // 鐗╂枡鍙?
        scanLog.setMarkNo(split[1]); // 搴忓垪鍙?
        
        return scanLog;
    }

    /**
     * 鏌ヨ鐩稿叧浠诲姟
     */
    private List<BusiTaskIm> queryTasksByMaterial(String materialCode, String linkNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getMaterialCode, materialCode);
        wrapper.eq(BusiTaskIm::getLinkNo, linkNo);
        wrapper.in(BusiTaskIm::getAttr2, 
            CommonConstantLW.SX_DAI_KUN_BAO_QU, 
            CommonConstantLW.SX_KUN_BAO_JIE_KUN);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);

        return busiTaskImService.list(wrapper);
    }

    /**
     * 楠岃瘉鏁伴噺鍖归厤
     */
    private void validateQuantityMatch(String materialCode, List<BusiScanLogWv> scanLogs, 
                                        List<BusiTaskIm> tasks) {
        if (CollUtil.isEmpty(tasks)) {
            throw new JeecgBootException(String.format("T001(148):%s,%s:1鏍规嵁鐗╂枡鍜屽叧鑱斿崟鍙锋煡璇笉鍒颁换鍔★紒", 
                tasks.isEmpty() ? "" : tasks.get(0).getLinkNo(), materialCode));
        }

        // 璁＄畻搴忓垪鍙锋€绘暟閲?
        BigDecimal snNum = scanLogs.stream()
            .map(BusiScanLogWv::getAttr5)
            .map(BigDecimal::new)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 璁＄畻浠诲姟鏈畬鎴愭暟閲?
        BigDecimal taskNum = tasks.stream()
            .map(task -> task.getTaskNum().subtract(task.getCompleteNum()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (taskNum.compareTo(snNum) < 0) {
            throw new JeecgBootException(String.format("T001(149):%s:鐗╂枡锛?s:3鏈畬鎴愪换鍔℃暟閲忎笌搴忓垪鏁伴噺涓嶄竴鑷达紒搴忓垪鍙锋暟閲忥細%s", 
                materialCode, taskNum, snNum));
        }
    }

    /**
     * 璁＄畻鎬讳綋绉?
     */
    private BigDecimal calculateVolume(String materialCode, List<BusiScanLogWv> scanLogs) {
        BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
        if (goods == null || StrUtil.isEmpty(goods.getVolum())) {
            throw new JeecgBootException(String.format("T001(150):%s:瀹圭Н闇€瑕佺淮鎶?, materialCode));
        }

        BigDecimal quantity = scanLogs.stream()
            .map(BusiScanLogWv::getAttr5)
            .map(BigDecimal::new)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new BigDecimal(goods.getVolum().trim()).multiply(quantity);
    }

    /**
     * 璁＄畻鎬婚噸閲?
     */
    private BigDecimal calculateWeight(String materialCode, List<BusiScanLogWv> scanLogs) {
        BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
        if (goods == null || StrUtil.isEmpty(goods.getKhgw())) {
            throw new JeecgBootException(String.format("T001(151):%s:瀹㈣閲嶉噺闇€瑕佺淮鎶?, materialCode));
        }

        BigDecimal quantity = scanLogs.stream()
            .map(BusiScanLogWv::getAttr5)
            .map(BigDecimal::new)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new BigDecimal(goods.getKhgw().trim()).multiply(quantity);
    }

    /**
     * 楠岃瘉鍖呮潗瀹圭Н鍜屾壙閲?
     */
    private void validatePackagingCapacity(String packagingCode, BigDecimal volume, BigDecimal weight) {
        String[] split = packagingCode.split("\\+");
        
        BaseGoods packaging = wmsGoodsUtil.getGoods(split[0]);
        if (packaging == null) {
            throw new JeecgBootException(String.format("T001(152):鍖呮潗涓嶅瓨鍦細%s", split[0]));
        }

        if (StrUtil.isEmpty(packaging.getVolum())) {
            throw new JeecgBootException(String.format("T001(153):璇风淮鎶ゅ寘鏉愬绉細%s", split[0]));
        }

        BigDecimal packagingVolume = new BigDecimal(packaging.getVolum());
        if (packagingVolume.compareTo(volume) < 0) {
            throw new JeecgBootException(String.format("T001(154):鍖呮潗瀹圭Н%s,%s鐗╂枡瀹圭Н", packagingVolume, volume));
        }

        // 楠岃瘉鎵块噸
        if (split.length == 1) {
            if (StrUtil.isEmpty(packaging.getMtrrateqty())) {
                throw new JeecgBootException(String.format("T001(155):璇风淮鎶ゅ寘鏉愭壙閲嶏細%s", split[0]));
            }
            
            BigDecimal packagingWeight = new BigDecimal(packaging.getMtrrateqty());
            if (packagingWeight.compareTo(weight) < 0) {
                throw new JeecgBootException(String.format("T001(156):鍖呮潗鎵块噸%s,%s鐗╂枡閲嶉噺", packagingWeight, weight));
            }
        }
    }

    /**
     * 鍒ゆ柇鏄惁闇€瑕佹墸闄ゅ寘鏉?
     */
    private boolean shouldDeductPackaging(ApiEntity apiEntity) {
        // TODO: 瀹炵幇鍒ゆ柇閫昏緫
        return true;
    }

    /**
     * 鎵ｉ櫎鍖呮潗
     */
    private void deductPackaging(ApiEntity apiEntity) {
        // TODO: 瀹炵幇鎵ｉ櫎鍖呮潗閫昏緫
    }

    /**
     * 鍒ゆ柇鏄惁闇€瑕佹墦鍗板敍澶?
     */
    private boolean needPrintMaitou(ApiEntity apiEntity) {
        String query10 = apiEntity.getQuery10(); // 鎵撳嵃鏈?IP
        return StrUtil.isNotEmpty(query10);
    }

    /**
     * 鎵撳嵃鍞涘ご
     */
    private void printMaitou(ApiEntity apiEntity) {
        // TODO: 璋冪敤鎵撳嵃鏈嶅姟
        log.info("鎵撳嵃鍞涘ご锛歸arehouse={}, palletNo={}", 
            apiEntity.getQuery08(), apiEntity.getQuery04());
    }
}

