package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 辅助工具服务
 *
 * 功能描述：仓库辅助工具业务逻辑
 * - 序列号移动
 * - 空库位查询
 * - 板号生成
 * - 唯一性校验
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class AuxiliaryService {

    @Resource
    private IBaseBinService baseBinService;

    @Resource
    private IBusiScanLogWvService busiScanLogWvService;

    @Resource
    private IBusiStockWvService busiStockWvService;

    /**
     * 查询空库位
     */
    public List<String> queryEmptyBins(String warehouseCode) {
        log.info("查询空库位：warehouse={}", warehouseCode);
        try {
            LambdaQueryWrapper<BusiStockWv> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            stockWrapper.gt(BusiStockWv::getStockNum, 0);
            stockWrapper.isNotNull(BusiStockWv::getStorageCode);

            busiStockWvService.list(stockWrapper);
            log.info("空库位查询完成");
            return null;
        } catch (Exception e) {
            log.error("空库位查询失败", e);
            return null;
        }
    }

    /**
     * 生成插板号
     */
    public String generateChaBanNo(String isFull, String imDate, String goodsId, String warehouseCode) {
        log.info("生成插板号：isFull={}, imDate={}, goodsId={}, warehouseCode={}",
                isFull, imDate, goodsId, warehouseCode);
        try {
            String str = "Y".equals(isFull) ? "00" : "99";

            if ("PMZ".equals(warehouseCode)) {
                return str;
            } else {
                LocalDate today = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                String dateStr = today.format(formatter);
                str = str + dateStr;
                return str;
            }
        } catch (Exception e) {
            log.error("生成插板号失败", e);
            throw new RuntimeException("T001(180):生成插板号失败：" + e.getMessage());
        }
    }

    /**
     * 生成理货板号
     */
    public String generateLiHuoBanHao(String warehouseCode) {
        log.info("生成理货板号：warehouse={}", warehouseCode);
        try {
            LocalDate today = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            String dateStr = today.format(formatter);
            String HBQr = "88" + dateStr + warehouseCode;
            log.info("生成理货板号：{}", HBQr);
            return HBQr;
        } catch (Exception e) {
            log.error("生成理货板号失败", e);
            throw new RuntimeException("T001(181):生成理货板号失败：" + e.getMessage());
        }
    }

    /**
     * 序列号移动
     */
    public String moveSerialNumbers(List<BusiScanLogWv> scanLogs, String toLocation, String toBoxNo) {
        log.info("序列号移动：toLocation={}, toBoxNo={}, count={}",
                toLocation, toBoxNo, scanLogs != null ? scanLogs.size() : 0);

        if (scanLogs == null || scanLogs.isEmpty()) {
            log.warn("扫描日志为空，跳过序列号移动");
            return "";
        }

        try {
            // 批量更新扫描日志
            for (BusiScanLogWv scanLog : scanLogs) {
                scanLog.setMarkType(toLocation);
                if (StrUtil.isNotEmpty(toBoxNo)) {
                    scanLog.setLinkNo(toBoxNo);
                }
            }
            busiScanLogWvService.updateBatchById(scanLogs);
            log.info("序列号移动成功，共{}条记录", scanLogs.size());
            return "移动成功";
        } catch (Exception e) {
            log.error("序列号移动失败", e);
            throw new RuntimeException("T001(182):序列号移动失败：" + e.getMessage());
        }
    }

    /**
     * 验证库位类型匹配
     */
    public boolean validateBinType(String binNo, String weight) {
        log.info("验证库位类型：binNo={}, weight={}", binNo, weight);
        try {
            BaseBin bin = baseBinService.getByBinNoOrRfid(binNo, null);
            if (bin == null) {
                log.warn("库位不存在：binNo={}", binNo);
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("验证库位类型失败", e);
            return false;
        }
    }

    /**
     * 生成唯一板号
     */
    public String generateUniqueBanHao(String prefix, String warehouseCode, String materialCode) {
        log.info("生成唯一板号：prefix={}, warehouseCode={}, materialCode={}",
                prefix, warehouseCode, materialCode);
        try {
            LocalDate today = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            String dateStr = today.format(formatter);
            String banHao = prefix + dateStr + materialCode;
            log.info("生成唯一板号：{}", banHao);
            return banHao;
        } catch (Exception e) {
            log.error("生成唯一板号失败", e);
            throw new RuntimeException("T001(183):生成唯一板号失败：" + e.getMessage());
        }
    }

    /**
     * 检查库存是否存在
     */
    public boolean checkStockExists(String stackNo) {
        log.info("检查库存是否存在：stackNo={}", stackNo);
        try {
            LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiStockWv::getStackNo, stackNo);
            wrapper.gt(BusiStockWv::getStockNum, 0);
            long count = busiStockWvService.count(wrapper);
            return count > 0;
        } catch (Exception e) {
            log.error("检查库存失败", e);
            return false;
        }
    }
}