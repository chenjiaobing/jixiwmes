package com.base.boot.basecloud.wms.basic.service.impl;

import com.base.boot.basecloud.wms.basic.service.IBinCodeGeneratorService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: 仓位编码生成服务实现
 * @Author: base-boot
 * @Date:   2024-01-01
 * @Version: V1.0
 */
@Service
public class BinCodeGeneratorServiceImpl implements IBinCodeGeneratorService {

    @Override
    public String generateHighRackBinCode(String prefix, int channelGroup, int level, int binNumber) {
        // 高架库编码格式：X01-1-01
        // 第一位：X（自定义前缀）
        // 第2-3位：通道组别（两位数字，从01开始）
        // 第四位：货位层数（一位数字，从1开始）
        // 最后两位：货位编号（两位数字，从01开始）
        return String.format("%s%02d-%d-%02d", prefix, channelGroup, level, binNumber);
    }

    @Override
    public String generateFlatWarehouseBinCode(String prefix, int binGroup, int binSequence, String side) {
        // 平库编码格式：X01-01-L
        // 第一位：X（自定义前缀）
        // 第2-3位：库位组别（两位数字，从01开始）
        // 第4-5位：库位序列（两位数字，从01开始）
        // 最后一位：左右标识（L/R）
        return String.format("%s%02d-%02d-%s", prefix, binGroup, binSequence, side);
    }

    @Override
    public List<String> batchGenerateBinCodes(String prefix, String warehouseType, Map<String, Object> params) {
        List<String> binCodes = new ArrayList<>();

        if ("G".equals(warehouseType)) {
            // 高架库批量生成
            int startChannelGroup = (int) params.getOrDefault("startChannelGroup", 1);
            int endChannelGroup = (int) params.getOrDefault("endChannelGroup", 1);
            int startLevel = (int) params.getOrDefault("startLevel", 1);
            int endLevel = (int) params.getOrDefault("endLevel", 1);
            int startBinNumber = (int) params.getOrDefault("startBinNumber", 1);
            int endBinNumber = (int) params.getOrDefault("endBinNumber", 1);

            for (int channelGroup = startChannelGroup; channelGroup <= endChannelGroup; channelGroup++) {
                for (int level = startLevel; level <= endLevel; level++) {
                    for (int binNumber = startBinNumber; binNumber <= endBinNumber; binNumber++) {
                        binCodes.add(generateHighRackBinCode(prefix, channelGroup, level, binNumber));
                    }
                }
            }
        } else if ("A".equals(warehouseType)) {
            // 平库批量生成
            int startBinGroup = (int) params.getOrDefault("startBinGroup", 1);
            int endBinGroup = (int) params.getOrDefault("endBinGroup", 1);
            int startBinSequence = (int) params.getOrDefault("startBinSequence", 1);
            int endBinSequence = (int) params.getOrDefault("endBinSequence", 1);
            List<String> sides = (List<String>) params.getOrDefault("sides", Arrays.asList("L", "R"));

            for (int binGroup = startBinGroup; binGroup <= endBinGroup; binGroup++) {
                for (int binSequence = startBinSequence; binSequence <= endBinSequence; binSequence++) {
                    for (String side : sides) {
                        binCodes.add(generateFlatWarehouseBinCode(prefix, binGroup, binSequence, side));
                    }
                }
            }
        }

        return binCodes;
    }

}
