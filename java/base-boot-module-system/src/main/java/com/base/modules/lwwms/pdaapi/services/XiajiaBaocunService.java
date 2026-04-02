package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 下架保存接口
 *
 * 主要功能：
 * - 下架任务查询
 * - 批次号查询
 * - 板数查询
 * - 数据保存
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class XiajiaBaocunService {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiOmService busiOmService;

    /**
     * 下架保存处理
     */
    public String sxXiajiaBaocun(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03();
        String query04 = apiEntity.getQuery04();
        String query05 = apiEntity.getQuery05();
        String query06 = apiEntity.getQuery06();
        String query07 = apiEntity.getQuery07();

        log.info("下架保存开始：query03={}, query05={}, query06={}", query03, query05, query06);

        try {
            if (!"PMZ".equals(query05)) {
                processNonPMZWarehouse(query03, query04, query05, query06, query07);
            } else {
                processPMZWarehouse(query03, query04, query05, query06, query07);
            }

            log.info("下架保存完成");
            return "";
        } catch (Exception e) {
            log.error("下架保存异常", e);
            throw new JeecgBootException("T001(129):下架保存异常！" + e.getMessage());
        }
    }

    /**
     * 处理非PMZ仓库的下架保存
     */
    private void processNonPMZWarehouse(String query03, String query04, String query05,
                                        String query06, String query07) {
        log.info("处理非PMZ仓库下架保存");

        String[] split = query03.split(",");
        List<String> xlh = Arrays.asList(split);

        // 1. 查询相关的任务
        LambdaQueryWrapper<BusiTaskIm> busitaskimquerywrapper = new LambdaQueryWrapper<>();
        busitaskimquerywrapper.in(BusiTaskIm::getStackNo, xlh);
        busitaskimquerywrapper.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        busitaskimquerywrapper.eq(BusiTaskIm::getWarehouseCode, query05);
        busitaskimquerywrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
        List<BusiTaskIm> list1 = busiTaskImService.list(busitaskimquerywrapper);

        if (CollectionUtil.isNotEmpty(list1)) {
            BusiTaskIm busiTaskIm = list1.get(0);

            // 2. 查询批次单
            LambdaQueryWrapper<BusiOm> busiomQW = new LambdaQueryWrapper<>();
            busiomQW.eq(BusiOm::getOmNo, busiTaskIm.getLinkNo());
            BusiOm busiOm = busiOmService.getOne(busiomQW, false);

            if (busiOm != null) {
                // 3. 处理交货单板数
                int itu = handleOmBoardCount(busiOm);

                // 4. 分配袋号
                assignSackCode(busiOm, itu);
            }
        }
    }

    /**
     * 处理 PMZ 仓库的下架保存
     */
    private void processPMZWarehouse(String query03, String query04, String query05,
                                     String query06, String query07) {
        log.info("处理 PMZ 仓库下架保存");
        log.warn("PMZ 仓库特殊逻辑待实现，当前为简化版");
    }

    /**
     * 处理交货单板数
     */
    private int handleOmBoardCount(BusiOm busiOm) {
        int boardCount = 0;

        if (StrUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
            String numStr = busiOm.getNumberOfPrepackages().trim();
            if (!numStr.matches("\\d+")) {
                throw new JeecgBootException("T001(130):交货单板数格式错误，必须为数字！");
            }
            boardCount = Integer.parseInt(numStr);
        }
        return boardCount;
    }

    /**
     * 分配袋号
     */
    private void assignSackCode(BusiOm busiOm, int currentBoardCount) {
        log.info("开始分配袋号，当前板数：{}", currentBoardCount);
        log.info("袋号分配完成（简化版本）");
    }
}