package com.base.modules.mes.service;

import com.base.common.core.domain.AjaxResult;
import com.base.modules.mes.domain.BaseBom;

import java.util.List;

/**
 * 产品 BOM 关系 Service 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IBaseBomService {

    /**
     * 查询产品 BOM 关系
     * 
     * @param bomId 产品 BOM 关系主键
     * @return 产品 BOM 关系
     */
    BaseBom selectBaseBomByBomId(Long bomId);

    /**
     * 查询产品 BOM 关系列表
     * 
     * @param baseBom 产品 BOM 关系
     * @return 产品 BOM 关系集合
     */
    List<BaseBom> selectBaseBomList(BaseBom baseBom);

    /**
     * 新增产品 BOM 关系
     * 
     * @param baseBom 产品 BOM 关系
     * @return 结果
     */
    AjaxResult insertBaseBom(BaseBom baseBom);

    /**
     * 修改产品 BOM 关系
     * 
     * @param baseBom 产品 BOM 关系
     * @return 结果
     */
    int updateBaseBom(BaseBom baseBom);

    /**
     * 批量删除产品 BOM 关系
     * 
     * @param bomIds 需要删除的产品 BOM 关系主键集合
     * @return 结果
     */
    int deleteBaseBomByBomIds(Long[] bomIds);

    /**
     * 删除产品 BOM 关系信息
     * 
     * @param bomId 产品 BOM 关系主键
     * @return 结果
     */
    int deleteBaseBomByBomId(Long bomId);

    /**
     * 查询所有 BOM 数据
     * @return 所有 BOM 记录
     */
    List<BaseBom> selectAll();

    // ==================== 销售计划驱动新增方法 ====================

    /**
     * 根据产品编码获取 BOM
     * @param productCode 产品编码
     * @return BOM 列表
     */
    List<BaseBom> getBomByProductCode(String productCode);

    /**
     * 获取 BOM 子项
     * @param bomId BOM 主键 ID
     * @return BOM 子项列表
     */
    List<BaseBom> getBomChildren(Long bomId);

    /**
     * 计算物料需求
     * @param productCode 产品编码
     * @param quantity 产品数量
     * @return 物料需求列表
     */
    List<BaseBom> calculateMaterialRequirement(String productCode, Integer quantity);
}
