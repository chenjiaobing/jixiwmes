package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.base.modules.wms.busi.entity.BusiScanLog;
import com.base.modules.wms.busi.service.IBusiScanLogService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 序列号移动服务类
 *
 * 功能描述：仓库PDA 序列号移动业务逻辑
 * - 负序列号添加
 * - 正序列号添加
 * - 批量保存
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SerialMoveService {

    private final IBusiScanLogService busiScanLogService;

    /**
     * 序列号移动方法
     */
    public String sxXuliehaoYidong(List<BusiScanLogWv> busiScanLogList, String toWZ, String toXB) {
        log.info("sxXuliehaoYidong 移动开始数量{} 开始标记{}", busiScanLogList.size(), System.currentTimeMillis());

        List<BusiScanLog> saveList = new ArrayList<>();

        // 1. 添加负的序列号
        for (BusiScanLogWv busiscanlogwv : busiScanLogList) {
            BusiScanLog busiScanLog = new BusiScanLog();
            BeanUtils.copyProperties(busiscanlogwv, busiScanLog);

            BusiScanLog negateLog = new BusiScanLog();
            BeanUtils.copyProperties(busiScanLog, negateLog);
            BigDecimal negate = new BigDecimal(1).negate();
            if (StrUtil.isNotEmpty(busiScanLog.getAttr5())) {
                negate = new BigDecimal(busiScanLog.getAttr5()).negate().setScale(3, RoundingMode.UP);
            }
            negateLog.setAttr5(negate.toString());
            negateLog.setId(null);
            negateLog.setCreateBy(null);
            negateLog.setCreateTime(null);
            negateLog.setUpdateBy(null);
            negateLog.setUpdateTime(null);
            saveList.add(negateLog);
        }

        // 2. 添加正数序列号
        for (BusiScanLogWv busiscanlogwv : busiScanLogList) {
            BusiScanLog busiScanLog = new BusiScanLog();
            BeanUtils.copyProperties(busiscanlogwv, busiScanLog);

            BusiScanLog logEntity = new BusiScanLog();
            BeanUtils.copyProperties(busiScanLog, logEntity);
            logEntity.setId(null);
            logEntity.setCreateBy(null);
            logEntity.setCreateTime(null);
            logEntity.setUpdateBy(null);
            logEntity.setUpdateTime(null);
            if (StrUtil.isNotEmpty(toXB)) {
                logEntity.setLinkNo(toXB);
            }
            logEntity.setMarkType(toWZ);
            saveList.add(logEntity);
        }

        // 3. 批量保存
        busiScanLogService.saveBatch(saveList);
        log.info("sxXuliehaoYidong 移动结束保存条数:{} 结束标记:{}", saveList.size(), System.currentTimeMillis());

        return "";
    }

    /**
     * 序列号移动方法2（简化版）
     */
    public String sxXuliehaoYidong2(List<BusiScanLogWv> busiScanLogList, String toWZ) {
        log.info("sxXuliehaoYidong2 移动开始数量：{}", busiScanLogList.size());

        // TODO: 实现简化的移动逻辑
        log.warn("序列号移动方法2（简化版）待实现，当前仅记录日志");

        log.info("sxXuliehaoYidong2 移动完成");
        return "";
    }

    /**
     * 序列号移动方法3（完整版）
     */
    public String sxXuliehaoYidong3(List<BusiScanLogWv> busiScanLogList, String toWZ, String toXB) {
        log.info("sxXuliehaoYidong3 移动开始数量：{}", busiScanLogList.size());

        // TODO: 实现完整的移动逻辑
        log.warn("序列号移动方法3（完整版）待实现，当前仅记录日志");

        log.info("sxXuliehaoYidong3 移动完成");
        return "";
    }
}