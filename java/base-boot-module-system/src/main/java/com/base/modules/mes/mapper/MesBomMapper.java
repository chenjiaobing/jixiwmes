package com.base.modules.mes.mapper;

import com.base.modules.mes.domain.MesBomRelation;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 产品 BOM 关系 Mapper 接口
 *
 * @author MES
 * @date 2026-03-28
 */
@Mapper
public interface MesBomMapper {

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
     * @param mesBomRelation 产品 BOM 关系
     * @return 产品 BOM 关系集合
     */
    List<MesBomRelation> selectMesBomRelationList(MesBomRelation mesBomRelation);

    /**
     * 新增产品 BOM 关系
     *
     * @param mesBomRelation 产品 BOM 关系
     * @return 结果
     */
    int insertMesBomRelation(MesBomRelation mesBomRelation);

    /**
     * 修改产品 BOM 关系
     *
     * @param mesBomRelation 产品 BOM 关系
     * @return 结果
     */
    int updateMesBomRelation(MesBomRelation mesBomRelation);

    /**
     * 删除产品 BOM 关系
     *
     * @param bomIds 需要删除的产品 BOM 关系主键集合
     * @return 结果
     */
    int deleteMesBomRelationByBomIds(Long[] bomIds);

    /**
     * 删除产品 BOM 关系信息
     *
     * @param bomId 产品 BOM 关系主键
     * @return 结果
     */
    int deleteMesBomRelationByBomId(Long bomId);

    /**
     * 查询所有 BOM 数据（用于闭环检测）
     *
     * @return 所有 BOM 记录
     */
    List<MesBomRelation> selectAll();
}