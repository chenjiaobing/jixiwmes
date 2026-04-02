package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsReconciliation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;

/**
 * @Description: 对账管理 Service 接口
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
public interface IBmsReconciliationService extends IService<BmsReconciliation> {

    /**
     * 执行自动对账
     * @param reconDate 对账日期
     * @param reconType 对账类型
     * @return 对账结果数量
     */
    int executeAutoReconciliation(Date reconDate, String reconType);

    /**
     * 处理对账差异
     * @param reconId 对账 ID
     * @param handleResult 处理结果
     * @param handler 处理人
     * @return 是否成功
     */
    boolean handleVariance(Long reconId, String handleResult, String handler);

    /**
     * 查询某日期的对账记录
     * @param reconDate 对账日期
     * @return 对账记录列表
     */
    List<BmsReconciliation> listByDate(Date reconDate);
}
