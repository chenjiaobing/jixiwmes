package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 库位查询服务
 *
 * 功能描述：仓库库位查询业务逻辑
 * - 可用库位查询
 * - 库位状态检查
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KuCWeiQueryService {

    private final IBaseBinService binService;

    /**
     * 查询可用库位方法
     *
     * @param query02 查询参数（仓库编号）
     * @return 库位编号字符串，逗号分隔
     */
    public String sxChaxunKeyongChangwei(String query02) {
        log.info("查询可用库位开始：query02={}", query02);

        try {
            // 1. 查询可用库位（未停用）
            LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
            qwBin.eq(BaseBin::getStopUsing, 0);

            if (query02 != null && !query02.isEmpty()) {
                qwBin.eq(BaseBin::getWarehouseCode, query02);
            }

            List<BaseBin> binList = binService.list(qwBin);
            if (CollectionUtil.isEmpty(binList)) {
                throw new RuntimeException("没有可用库位");
            }

            // 2. 拼接库位编号返回
            String binNos = binList.stream()
                    .map(BaseBin::getBinNo)
                    .collect(Collectors.joining(","));

            log.info("查询可用库位完成，库位数：{}", binList.size());
            return binNos;
        } catch (Exception e) {
            log.error("查询可用库位失败", e);
            throw new RuntimeException("查询可用库位失败：" + e.getMessage());
        }
    }
}