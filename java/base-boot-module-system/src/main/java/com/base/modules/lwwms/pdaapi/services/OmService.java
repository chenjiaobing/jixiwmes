package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * OM相关服务
 *
 * 功能描述：仓库OM相关业务逻辑
 * - OM 操作
 * - 状态更新
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OmService {

    private final IBusiTaskImService busiTaskImService;

    /**
     * OM 操作方法
     *
     * @param apiEntity API 请求参数
     * @return 空字符串
     */
    public String om(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 任务/箱号
        String query04 = apiEntity.getQuery04(); // 批次号

        log.info("OM 操作开始：query02={}, query03={}, query04={}", query02, query03, query04);

        try {
            // 1. 查询 OM 任务
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getAttr2, "OM_CAOZUO");
            if (StrUtil.isNotEmpty(query03)) {
                qwTaskIm.in(BusiTaskIm::getStackNo, Arrays.asList(query03.split(",")));
            }
            if (StrUtil.isNotEmpty(query04)) {
                qwTaskIm.eq(BusiTaskIm::getImBatchNo, query04);
            }
            List<BusiTaskIm> taskList = busiTaskImService.list(qwTaskIm);

            if (taskList.isEmpty()) {
                throw new RuntimeException("查询不到 OM 任务");
            }

            // 2. 处理 OM 任务
            for (BusiTaskIm taskIm : taskList) {
                // TODO: 根据实际业务需求实现 OM 操作逻辑
                taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                busiTaskImService.updateById(taskIm);
            }

            log.info("OM 操作完成，处理任务数：{}", taskList.size());
            return "";
        } catch (Exception e) {
            log.error("OM 操作失败", e);
            throw new RuntimeException("OM 操作失败：" + e.getMessage());
        }
    }
}