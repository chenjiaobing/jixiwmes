package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 序列号移动服务类
 * 
 * 功能描述：处理序列号移动逻辑
 * - 查询序列号
 * - 移动到目标区域
 * - 更新库位信息
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class SerialNumberMover {

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    /**
     * 查询序列号列表
     * 
     * @param markNos 序列号标记列表
     * @param warehouseCode 仓库编号
     * @param materialCode 物料号
     * @param markType 标记类型
     * @return 序列号列表
     */
    public List<BusiScanLogWv> querySerialNumbers(List<String> markNos, String warehouseCode, 
                                                   String materialCode, String markType) {
        LambdaQueryWrapper<BusiScanLogWv> qwScan = new LambdaQueryWrapper<>();
        
        // 添加查询条件
        if (markNos != null && !markNos.isEmpty()) {
            qwScan.in(BusiScanLogWv::getMarkNo, markNos);
        }
        
        if (StrUtil.isNotEmpty(warehouseCode)) {
            qwScan.eq(BusiScanLogWv::getAttr3, warehouseCode);
        }
        
        if (StrUtil.isNotEmpty(materialCode)) {
            qwScan.eq(BusiScanLogWv::getAttr4, materialCode);
        }
        
        if (StrUtil.isNotEmpty(markType)) {
            qwScan.eq(BusiScanLogWv::getMarkType, markType);
        }
        
        List<BusiScanLogWv> resultList = busiScanLogWvService.list(qwScan);
        log.debug("查询序列号：markNos={}, warehouseCode={}, resultCount={}", 
                  markNos, warehouseCode, resultList.size());
        
        return resultList;
    }

    /**
     * 移动序列号到目标区域
     * 
     * @param scanLogs 序列号列表
     * @param targetArea 目标区域
     * @param targetStorage 目标储位（可选）
     */
    public void moveToArea(List<BusiScanLogWv> scanLogs, String targetArea, String targetStorage) {
        if (scanLogs == null || scanLogs.isEmpty()) {
            log.warn("没有需要移动的序列号");
            return;
        }

        log.info("开始移动序列号：count={}, targetArea={}, targetStorage={}", 
                 scanLogs.size(), targetArea, targetStorage);

        try {
            for (BusiScanLogWv scanLog : scanLogs) {
                // 设置目标区域
                scanLog.setAttr1(targetArea);
                
                // 如果有目标储位，也设置
                if (StrUtil.isNotEmpty(targetStorage)) {
                    // 根据实际字段名调用
                    // scanLog.setTargetStorage(targetStorage);
                }
            }

            // 批量更新
            busiScanLogWvService.updateBatchById(scanLogs);
            log.info("序列号移动完成：count={}, targetArea={}", scanLogs.size(), targetArea);
        } catch (Exception e) {
            log.error("移动序列号失败", e);
            throw new RuntimeException("移动序列号失败：" + e.getMessage());
        }
    }

    /**
     * 移动到待捆包区
     */
    public void moveToDaiKunBaoQu(List<BusiScanLogWv> scanLogs, String targetStorage) {
        moveToArea(scanLogs, CommonConstantLW.SX_DAI_KUN_BAO_QU, targetStorage);
    }

    /**
     * 移动到装车区
     */
    public void moveToDaiZhuangCheQu(List<BusiScanLogWv> scanLogs, String targetStorage) {
        moveToArea(scanLogs, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU, targetStorage);
    }

    /**
     * 移动到出库区
     */
    public void moveToChuKuQu(List<BusiScanLogWv> scanLogs, String targetStorage) {
        moveToArea(scanLogs, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, targetStorage);
    }
}
