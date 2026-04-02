package com.base.modules.lwwms.pdaapi;

import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.lwwms.pda.service.IBusiLwPda01Service;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
public class LWWmsScanUtil {

    private final ExecutorService executor = Executors.newFixedThreadPool(100);

    private final IBusiLwPda01Service busiLwPda01Service;
    private final IBusiScanLogService busiScanLogService;
    private final IBusiStockWvService busiStockWvService;
    private final IBusiStockService busiStockService;
    private final IBusiTaskImService busiTaskImService;
    private final IBusiTaskImHisService busiTaskImHisService;
    private final WmsGenerateCodeUtil generateCodeUtil;
    private final WmsCheckUtil wmsCheckUtil;
    private final WmsGoodsUtil wmsGoodsUtil;
    private final LwWmsPdaUtil lwWmsPdaUtil;
    private final WmsRedisUtil wmsRedisUtil;
    private final WmsBusiboxUtil wmsBusiboxUtil;
    private final IBusiImBoxService busiImBoxService;
    private final IBusiScanLogWvService busiScanLogWvService;

    public LWWmsScanUtil(IBusiLwPda01Service busiLwPda01Service,
                         IBusiScanLogService busiScanLogService,
                         IBusiStockWvService busiStockWvService,
                         IBusiStockService busiStockService,
                         IBusiTaskImService busiTaskImService,
                         IBusiTaskImHisService busiTaskImHisService,
                         WmsGenerateCodeUtil generateCodeUtil,
                         WmsCheckUtil wmsCheckUtil,
                         WmsGoodsUtil wmsGoodsUtil,
                         LwWmsPdaUtil lwWmsPdaUtil,
                         WmsRedisUtil wmsRedisUtil,
                         WmsBusiboxUtil wmsBusiboxUtil,
                         IBusiImBoxService busiImBoxService,
                         IBusiScanLogWvService busiScanLogWvService) {
        this.busiLwPda01Service = busiLwPda01Service;
        this.busiScanLogService = busiScanLogService;
        this.busiStockWvService = busiStockWvService;
        this.busiStockService = busiStockService;
        this.busiTaskImService = busiTaskImService;
        this.busiTaskImHisService = busiTaskImHisService;
        this.generateCodeUtil = generateCodeUtil;
        this.wmsCheckUtil = wmsCheckUtil;
        this.wmsGoodsUtil = wmsGoodsUtil;
        this.lwWmsPdaUtil = lwWmsPdaUtil;
        this.wmsRedisUtil = wmsRedisUtil;
        this.wmsBusiboxUtil = wmsBusiboxUtil;
        this.busiImBoxService = busiImBoxService;
        this.busiScanLogWvService = busiScanLogWvService;
    }

    /**
     * 通用扫描处理
     */
    public void scan(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query02 = apiEntity.getQuery02();
        String query04 = apiEntity.getQuery04();
        String query06 = apiEntity.getQuery06();
        String query09 = apiEntity.getQuery09();
        String query10 = apiEntity.getQuery10();
        String query11 = apiEntity.getQuery11();
        String query12 = apiEntity.getQuery12();
        String query29 = apiEntity.getListType();

        BusiScanLog busiScanLog = new BusiScanLog();
        busiScanLog.setTaskNo(query01);
        busiScanLog.setMaterialCode(query04);
        busiScanLog.setSupplierCode(query02);
        busiScanLog.setBinNo(query09);
        busiScanLog.setBatchNo(query10);
        busiScanLog.setStackNo(query11);
        busiScanLog.setStorageCode(query06);
        busiScanLog.setScanType(query29);
        busiScanLog.setScanTime(new Date());
        busiScanLog.setCreateTime(new Date());
        busiScanLog.setCreateBy(apiEntity.getUserNO());
        busiScanLogService.save(busiScanLog);

        BusiLwPda01 pda01 = new BusiLwPda01();
        pda01.setQuery01(query01);
        pda01.setQuery02(query02);
        pda01.setQuery04(query04);
        pda01.setQuery06(query06);
        pda01.setQuery09(query09);
        pda01.setQuery10(query10);
        pda01.setQuery11(query11);
        pda01.setQuery12(query12);
        pda01.setQuery29(query29);
        pda01.setCreateBy(apiEntity.getUserNO());
        pda01.setCreateTime(new Date());
        busiLwPda01Service.save(pda01);
    }

    /**
     * 序列号扫描处理
     */
    public void serialNumber(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query02 = apiEntity.getQuery02();
        String query04 = apiEntity.getQuery04();
        String query06 = apiEntity.getQuery06();
        String query09 = apiEntity.getQuery09();
        String query10 = apiEntity.getQuery10();
        String query11 = apiEntity.getQuery11();
        String query12 = apiEntity.getQuery12();
        String query29 = apiEntity.getListType();
        String query30 = apiEntity.getQuery30();

        if (StringUtils.isNotBlank(query30)) {
            String[] split = query30.split(",");
            for (String s : split) {
                if (StringUtils.isNotBlank(s)) {
                    BusiScanLogWv scanLogWv = new BusiScanLogWv();
                    scanLogWv.setTaskNo(query01);
                    scanLogWv.setMaterialCode(query04);
                    scanLogWv.setSupplierCode(query02);
                    scanLogWv.setBinNo(query09);
                    scanLogWv.setBatchNo(query10);
                    scanLogWv.setStackNo(query11);
                    scanLogWv.setStorageCode(query06);
                    scanLogWv.setScanType(query29);
                    scanLogWv.setSerialNumber(s);
                    scanLogWv.setScanTime(new Date());
                    scanLogWv.setCreateTime(new Date());
                    scanLogWv.setCreateBy(apiEntity.getUserNO());
                    busiScanLogWvService.save(scanLogWv);
                }
            }
        }
    }

    /**
     * 下架扫描处理
     */
    public void xiajia(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query02 = apiEntity.getQuery02();
        String query04 = apiEntity.getQuery04();
        String query06 = apiEntity.getQuery06();
        String query09 = apiEntity.getQuery09();
        String query10 = apiEntity.getQuery10();
        String query11 = apiEntity.getQuery11();
        String query12 = apiEntity.getQuery12();
        String query30 = apiEntity.getQuery30();

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            List<BusiTaskIm> list = busiTaskImService.lambdaQuery()
                    .in(BusiTaskIm::getLinkNo, query01.split(","))
                    .eq(BusiTaskIm::getMaterialCode, query04)
                    .eq(StringUtil.isNotEmpty(query02), BusiTaskIm::getSupplierCode, query02)
                    .eq(StringUtil.isNotEmpty(query09), BusiTaskIm::getBinv, query09)
                    .eq(StringUtil.isNotEmpty(query10), BusiTaskIm::getImBatchNo, query10)
                    .eq(BusiTaskIm::getSourceStorage, query06)
                    .eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN)
                    .list();

            if (!CollectionUtils.isEmpty(list)) {
                for (BusiTaskIm busiTaskIm : list) {
                    busiTaskIm.setOperUser(apiEntity.getUserNO());
                    busiTaskIm.setOperTime(new Date());
                    busiTaskIm.setCompleteNum(busiTaskIm.getTaskNum());
                    busiTaskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                    busiTaskImService.updateById(busiTaskIm);
                    busiTaskImHisService.saveTaskImHis(busiTaskIm);
                    busiStockService.updateStockStorageCode(query11, null);
                }
            }
        }
    }

    /**
     * 检验扫描处理
     */
    public void scanCheck(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();
        String query04 = apiEntity.getQuery04();
        String query05 = apiEntity.getQuery05();
        String query07 = apiEntity.getQuery07();
        String query08 = apiEntity.getQuery08();
        String query09 = apiEntity.getQuery09();
        String query10 = apiEntity.getQuery10();
        String query26 = apiEntity.getQuery26();
        String query29 = apiEntity.getListType();
        String query30 = apiEntity.getQuery30();

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            BusiLwPda01 pda01 = new BusiLwPda01();
            pda01.setQuery01(query01);
            pda01.setQuery02(query02);
            pda01.setQuery03(query03);
            pda01.setQuery04(query04);
            pda01.setQuery05(query05);
            pda01.setQuery07(query07);
            pda01.setQuery08(query08);
            pda01.setQuery09(query09);
            pda01.setQuery10(query10);
            pda01.setQuery26(query26);
            pda01.setQuery29(query29);
            pda01.setCreateBy(apiEntity.getUserNO());
            pda01.setCreateTime(new Date());
            busiLwPda01Service.save(pda01);
        }
    }

    /**
     * 到货审核扫描处理
     */
    public void arrivalCheck(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query29 = apiEntity.getListType();
        String query30 = apiEntity.getQuery30();

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            BusiLwPda01 pda01 = new BusiLwPda01();
            pda01.setQuery01(query01);
            pda01.setQuery29(query29);
            pda01.setCreateBy(apiEntity.getUserNO());
            pda01.setCreateTime(new Date());
            busiLwPda01Service.save(pda01);
        }
    }

    /**
     * 收货扫描处理
     */
    public void receiveScan(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query06 = apiEntity.getQuery06();
        String query07 = apiEntity.getQuery07();
        String query08 = apiEntity.getQuery08();
        String query29 = apiEntity.getListType();
        String query30 = apiEntity.getQuery30();

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            BusiLwPda01 pda01 = new BusiLwPda01();
            pda01.setQuery01(query01);
            pda01.setQuery06(query06);
            pda01.setQuery07(query07);
            pda01.setQuery08(query08);
            pda01.setQuery29(query29);
            pda01.setCreateBy(apiEntity.getUserNO());
            pda01.setCreateTime(new Date());
            busiLwPda01Service.save(pda01);
        }
    }
}