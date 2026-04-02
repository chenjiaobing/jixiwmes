package com.base.modules.wms.mes.service;

import com.base.modules.wms.mes.entity.MesOperationPlan;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: MES 工序计划服务接口
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
public interface IMesOperationPlanService extends IService<MesOperationPlan> {

    /**
     * 根据工单号获取工序列表
     * @param orderNo 工单编号
     * @return 工序列表
     */
    List<MesOperationPlan> getOperationsByOrder(String orderNo);

    /**
     * 开始工序
     * @param id 工序 ID
     * @return 是否成功
     */
    boolean startOperation(String id);

    /**
     * 暂停工序
     * @param id 工序 ID
     * @return 是否成功
     */
    boolean pauseOperation(String id);

    /**
     * 恢复工序
     * @param id 工序 ID
     * @return 是否成功
     */
    boolean resumeOperation(String id);

    /**
     * 完成工序
     * @param id 工序 ID
     * @param passQty 合格数量
     * @param rejectQty 不合格数量
     * @param scrapQty 报废数量
     * @return 是否成功
     */
    boolean completeOperation(String id, Integer passQty, Integer rejectQty, Integer scrapQty);

    /**
     * 报工
     * @param id 工序 ID
     * @param actualTime 实际工时 (分钟)
     * @param operatorCode 操作工编码
     * @return 是否成功
     */
    boolean reportWork(String id, Double actualTime, String operatorCode);

    /**
     * 获取工序进度
     * @param id 工序 ID
     * @return 进度信息
     */
    Map<String, Object> getOperationProgress(String id);

    /**
     * 批量创建工序计划
     * @param operationPlans 工序计划列表
     * @return 是否成功
     */
    boolean batchCreateOperations(List<MesOperationPlan> operationPlans);
}
