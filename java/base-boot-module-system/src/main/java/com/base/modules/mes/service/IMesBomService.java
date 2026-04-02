package com.base.modules.mes.service;

import com.base.modules.wms.base.entity.BaseBom;
import com.base.modules.mes.domain.MesBomRelation;
import com.base.common.core.domain.AjaxResult;

import java.util.List;

/**
 * 产品 BOM 关系 Service 接口
 *
 * @author MES
 * @date 2026-03-28
 */
public interface IMesBomService {

    /**
     * 查询产品 BOM 关系
     *
     * @param bomId 产品 BOM 关系主键
     * @return 产品 BOM 关系
     */
    MesBomRelation selectMesBomRelationByBomId(Long bomId);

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

    List<MesBomRelation> selectMesBomRelationList(MesBomRelation mesBomRelation);

    AjaxResult insertMesBomRelation(MesBomRelation mesBomRelation);

    int updateMesBomRelation(MesBomRelation mesBomRelation);

    int deleteMesBomRelationByBomIds(Long[] bomIds);

    int deleteMesBomRelationByBomId(Long bomId);

    /**
     * 查询所有 BOM 数据
     *
     * @return 所有 BOM 记录
     */
    List<MesBomRelation> selectAll();
}