package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.util.StrUtil;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 序列号解析服务类
 * 
 * 功能描述：解析和处理序列号数据
 * - 解析物料 - 序列号对
 * - 按物料分组序列号
 * - 提取序列号标记
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class SerialNumberParser {

    /**
     * 解析序列号字符串
     * 格式：物料_序列号，物料-_序列号
     * 
     * @param serialNumberStr 序列号字符串
     * @return 解析后的 BusiScanLogWv 列表
     */
    public List<BusiScanLogWv> parseSerialNumbers(String serialNumberStr) {
        if (StrUtil.isEmpty(serialNumberStr)) {
            log.warn("序列号字符串为空");
            return new ArrayList<>();
        }

        List<BusiScanLogWv> resultList = new ArrayList<>();
        
        try {
            // 1. 分割每个物料 - 序列号对
            String[] pairs = serialNumberStr.split(",");
            
            for (String pair : pairs) {
                // 2. 分割物料和序列号
                String[] parts = pair.split("-_");
                
                if (parts.length >= 2) {
                    BusiScanLogWv scanLog = new BusiScanLogWv();
                    scanLog.setAttr4(parts[0]); // 物料号
                    scanLog.setMarkNo(parts[1]); // 序列号标记
                    resultList.add(scanLog);
                } else {
                    log.warn("无效的序列号对：{}", pair);
                }
            }
            
            log.info("成功解析{}个序列号", resultList.size());
        } catch (Exception e) {
            log.error("解析序列号失败：serialNumberStr={}", serialNumberStr, e);
        }
        
        return resultList;
    }

    /**
     * 从列表中按物料提取序列号
     * 
     * @param allSerialNumbers 所有序列号列表
     * @param materialCode 物料号
     * @param count 需要提取的数量
     * @return 提取的序列号列表
     */
    public List<BusiScanLogWv> extractByMaterial(List<BusiScanLogWv> allSerialNumbers, 
                                                   String materialCode, int count) {
        List<BusiScanLogWv> result = new ArrayList<>();
        
        if (allSerialNumbers == null || allSerialNumbers.isEmpty()) {
            return result;
        }

        // 遍历并提取匹配的序列号
        for (BusiScanLogWv scanLog : allSerialNumbers) {
            if (result.size() >= count) {
                break;
            }
            
            if (materialCode.equals(scanLog.getAttr4())) {
                result.add(scanLog);
            }
        }
        
        log.debug("从{}个序列号中提取了{}个物料{}的序列号", 
                  allSerialNumbers.size(), result.size(), materialCode);
        
        return result;
    }

    /**
     * 将序列号列表转换为逗号分隔的字符串
     * 
     * @param scanLogs 序列号列表
     * @return 逗号分隔的标记字符串
     */
    public String joinMarkNos(List<BusiScanLogWv> scanLogs) {
        if (scanLogs == null || scanLogs.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (BusiScanLogWv scanLog : scanLogs) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(scanLog.getMarkNo());
        }
        
        String result = sb.toString();
        log.debug("连接序列号标记：count={}, result={}", scanLogs.size(), result);
        return result;
    }

    /**
     * 从原始列表中移除已使用的序列号
     * 
     * @param allSerialNumbers 所有序列号（可修改的列表）
     * @param usedSerialNumbers 已使用的序列号
     */
    public void removeUsedSerialNumbers(List<BusiScanLogWv> allSerialNumbers, 
                                        List<BusiScanLogWv> usedSerialNumbers) {
        if (allSerialNumbers == null || usedSerialNumbers == null) {
            return;
        }

        allSerialNumbers.removeAll(usedSerialNumbers);
        log.debug("移除{}个已使用的序列号，剩余{}个", 
                  usedSerialNumbers.size(), allSerialNumbers.size());
    }
}
