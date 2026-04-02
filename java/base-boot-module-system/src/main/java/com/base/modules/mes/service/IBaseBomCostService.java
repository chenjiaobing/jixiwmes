package com.base.modules.mes.service;

import com.base.modules.mes.domain.BaseBomCost;
import java.util.List;
import java.util.Map;

/**
 * BOM 成本计算 Service 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IBaseBomCostService {

    /**
     * 计算物料成本（自底向上递归累加）
     * @param itemId 物料 ID
     * @return 物料成本明细
     */
    Map<String, Object> calculateMaterialCost(Long itemId);

    /**
     * 分摊人工成本（按工序工时比例）
     * @param bomId BOM ID
     * @return 人工成本分摊结果
     */
    Map<String, Object> allocateLaborCost(Long bomId);

    /**
     * 分摊制造费用（按机器工时/产量）
     * @param bomId BOM ID
     * @param allocationMethod 分摊方法（MACHINE_HOUR-机器工时，OUTPUT-产量）
     * @return 制造费用分摊结果
     */
    Map<String, Object> allocateManufacturingCost(Long bomId, String allocationMethod);

    /**
     * 核算成品综合成本（物料 + 人工 + 制造费用）
     * @param itemId 物料 ID
     * @return 成品总成本
     */
    Map<String, Object> calculateTotalCost(Long itemId);

    /**
     * 查询 BOM 成本明细
     * @param bomId BOM ID
     * @return 成本明细列表
     */
    List<BaseBomCost> selectBomCostDetail(Long bomId);

    /**
     * 保存 BOM 成本
     * @param bomCost BOM 成本对象
     * @return 结果
     */
    int insertBomCost(BaseBomCost bomCost);

    /**
     * 更新 BOM 成本
     * @param bomCost BOM 成本对象
     * @return 结果
     */
    int updateBomCost(BaseBomCost bomCost);
}
