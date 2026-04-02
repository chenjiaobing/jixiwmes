package com.base.modules.lwwms.pdaapi.services;

import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 期初盘点服务
 *
 * 功能描述：仓库期初盘点业务逻辑
 * - 更新盘点数据
 * - 设置库位信息
 * - 标记盘点状态
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QichuPandianService {

    private final IBusiImBoxService busiImBoxService;

    /**
     * 期初盘点方法
     *
     * @param apiEntity API 请求参数
     */
    public void qcpd(ApiEntity apiEntity) {
        String id = apiEntity.getId();        // 主键ID
        String query10 = apiEntity.getQuery10(); // 数量
        String query11 = apiEntity.getQuery11(); // 库位

        log.info("开始期初盘点：id={}, binNo={}, num={}", id, query11, query10);

        try {
            // 1. 查询盘点箱
            BusiImBox box = busiImBoxService.getById(id);
            if (box == null) {
                throw new RuntimeException("未找到盘点箱：" + id);
            }

            // 2. 更新盘点信息
            box.setBinNo(query11);                        // 设置库位
            box.setSource("PDA 期初已盘点");              // 标记来源
            box.setPdNum(new BigDecimal(query10));       // 盘点数量
            box.setBoxNum(new BigDecimal(query10));      // 箱数

            // 3. 保存更新
            busiImBoxService.updateById(box);

            log.info("期初盘点完成：id={}, binNo={}", id, query11);
        } catch (Exception e) {
            log.error("期初盘点失败", e);
            throw new RuntimeException("期初盘点失败：" + e.getMessage());
        }
    }
}