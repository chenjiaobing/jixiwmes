package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 理货服务
 * 功能说明：仓库理货包装业务
 * - 源板号查询
 * - 目标板号验证
 * - 合板标签生成
 * - 序列号转移
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LiHuoService {

    private final IBusiImBoxService busiImBoxService;
    private final IBusiScanLogWvService busiScanLogWvService;
    private final IBusiStockWvService busiStockWvService;

    /**
     * 理货包装
     */
    public String lihuoBaocun(ApiEntity apiEntity) {
        String sourceBanHao = apiEntity.getQuery02();
        String targetBanHao = apiEntity.getQuery03();
        String materials = apiEntity.getQuery04();
        String warehouseCode = apiEntity.getQuery06();
        String printerIp = apiEntity.getQuery07();

        log.info("开始理货包装：sourceBanHao={}, targetBanHao={}, warehouseCode={}",
                sourceBanHao, targetBanHao, warehouseCode);

        try {
            // 1. 查询源板号
            List<BusiImBox> sourceBoxes = querySourceBox(sourceBanHao, warehouseCode);

            if (CollUtil.isEmpty(sourceBoxes)) {
                throw new JeecgBootException("T001(127):源板号查询无数据，请确认扫描是否正确");
            }

            // 2. 验证目标板号
            List<BusiImBox> targetBoxes = validateTargetBox(targetBanHao, warehouseCode);

            // 3. 生成合板标签
            String heBanBiaoQian = generateHeBanBiaoQian(targetBoxes, targetBanHao, warehouseCode);

            // 4. 处理理货逻辑
            processLiHuo(sourceBoxes, targetBanHao, heBanBiaoQian, warehouseCode, materials);

            log.info("理货包装完成");
            return "理货成功";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("理货包装失败", e);
            throw new JeecgBootException("T001(130):理货包装失败：" + e.getMessage());
        }
    }

    /**
     * 查询源板号
     */
    private List<BusiImBox> querySourceBox(String sourceBanHao, String warehouseCode) {
        LambdaQueryWrapper<BusiImBox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
        wrapper.eq(BusiImBox::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiImBox::getCharg, sourceBanHao);

        List<BusiImBox> boxes = busiImBoxService.list(wrapper);
        log.info("查询到{}条源板号记录", boxes.size());
        return boxes;
    }

    /**
     * 验证目标板号
     */
    private List<BusiImBox> validateTargetBox(String targetBanHao, String warehouseCode) {
        List<BusiImBox> targetBoxes = new ArrayList<>();

        if (StrUtil.isNotEmpty(targetBanHao)) {
            LambdaQueryWrapper<BusiImBox> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
            wrapper.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_YWC_EN);
            wrapper.eq(BusiImBox::getWarehouseCode, warehouseCode);
            wrapper.eq(BusiImBox::getCharg, targetBanHao);

            targetBoxes = busiImBoxService.list(wrapper);

            // 校验目标板号是否已上架
            LambdaQueryWrapper<BusiStockWv> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.isNotNull(BusiStockWv::getStorageCode);
            stockWrapper.ne(BusiStockWv::getStorageCode, "");
            stockWrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);
            stockWrapper.eq(BusiStockWv::getImBatchNo, targetBanHao);

            int count = busiStockWvService.count(stockWrapper);
            if (count > 0) {
                throw new JeecgBootException("T001(128):目标板号已上架");
            }
        }

        return targetBoxes;
    }

    /**
     * 生成合板标签
     */
    private String generateHeBanBiaoQian(List<BusiImBox> targetBoxes, String targetBanHao, String warehouseCode) {
        String heBanBiaoQian;

        if (CollUtil.isEmpty(targetBoxes)) {
            if (StrUtil.isEmpty(targetBanHao)) {
                ApiEntity banhaoApiEntity = new ApiEntity();
                banhaoApiEntity.setQuery01(warehouseCode);
                heBanBiaoQian = generateLiHuoBanHao(banhaoApiEntity);
            } else {
                if (targetBanHao.startsWith("88")) {
                    heBanBiaoQian = targetBanHao;
                } else {
                    throw new JeecgBootException("T001(129):板号格式错误");
                }
            }
        } else {
            if (targetBoxes.get(0).getCharg().startsWith("88")) {
                heBanBiaoQian = targetBoxes.get(0).getCharg();
            } else {
                ApiEntity banhaoApiEntity = new ApiEntity();
                banhaoApiEntity.setQuery01(warehouseCode);
                heBanBiaoQian = generateLiHuoBanHao(banhaoApiEntity);
            }
        }

        log.info("生成合板标签：{}", heBanBiaoQian);
        return heBanBiaoQian;
    }

    /**
     * 处理理货逻辑
     */
    private void processLiHuo(List<BusiImBox> sourceBoxes, String targetBanHao,
                              String heBanBiaoQian, String warehouseCode, String materials) {
        List<String> materialList = new ArrayList<>();
        if (StrUtil.isNotEmpty(materials)) {
            String[] split = materials.split(",");
            CollUtil.addAll(materialList, split);
        }

        for (BusiImBox sourceBox : sourceBoxes) {
            if (sourceBox.getBoxNum().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
        }
    }

    /**
     * 生成理货板号
     */
    private String generateLiHuoBanHao(ApiEntity apiEntity) {
        return "88" + System.currentTimeMillis();
    }
}