package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.MesBomRelation;
import com.base.modules.mes.mapper.MesBomMapper;
import com.base.modules.mes.service.IMesBomService;
import com.base.modules.wms.base.entity.BaseBom;
import com.base.common.core.domain.AjaxResult;
import com.base.common.utils.DateUtils;
import com.base.common.utils.MapCircleUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 产品 BOM 关系 Service 业务层处理
 *
 * @author MES
 * @date 2026-03-28
 */
@Service
public class MesBomServiceImpl implements IMesBomService {

    @Autowired
    private MesBomMapper mesBomMapper;

    /**
     * 查询产品 BOM 关系
     *
     * @param bomId 产品 BOM 关系主键
     * @return 产品 BOM 关系
     */
    @Override
    public MesBomRelation selectMesBomRelationByBomId(Long bomId) {
        return mesBomMapper.selectMesBomRelationByBomId(bomId);
    }

    @Override
    public List<BaseBom> selectBaseBomList(BaseBom baseBom) {
        return Collections.emptyList();
    }

    @Override
    public AjaxResult insertBaseBom(BaseBom baseBom) {
        return null;
    }

    @Override
    public int updateBaseBom(BaseBom baseBom) {
        return 0;
    }

    @Override
    public int deleteBaseBomByBomIds(Long[] bomIds) {
        return 0;
    }

    @Override
    public int deleteBaseBomByBomId(Long bomId) {
        return 0;
    }

    /**
     * 查询产品 BOM 关系列表
     *
     * @param mesBomRelation 产品 BOM 关系
     * @return 产品 BOM 关系
     */
    @Override
    public List<MesBomRelation> selectMesBomRelationList(MesBomRelation mesBomRelation) {
        return mesBomMapper.selectMesBomRelationList(mesBomRelation);
    }

    /**
     * 新增产品 BOM 关系
     *
     * @param mesBomRelation 产品 BOM 关系
     * @return 结果
     */
    @Override
    public AjaxResult insertMesBomRelation(MesBomRelation mesBomRelation) {
        // 首先构建图数据
        MapCircleUtils mapCircleUtils = MapCircleUtils.createInstance();
        List<MesBomRelation> mesBomRelations = selectAll();

        // 将相关数据构建成图结构
        mesBomRelations.forEach(item -> {
            mapCircleUtils.addEdge(item.getItemId(), item.getBomItemId());
        });
        mapCircleUtils.addEdge(mesBomRelation.getItemId(), mesBomRelation.getBomItemId());

        // 查询图结构是否存在闭环
        if (mapCircleUtils.hasCycle()) {
            // 存在闭环，无法新增
            return AjaxResult.error("BOM 物料存在闭环，无法新增");
        }

        // 不存在闭环，可以新增
        mesBomRelation.setCreateTime(DateUtils.getNowDate());
        return AjaxResult.success(mesBomMapper.insertMesBomRelation(mesBomRelation));
    }

    /**
     * 修改产品 BOM 关系
     *
     * @param mesBomRelation 产品 BOM 关系
     * @return 结果
     */
    @Override
    public int updateMesBomRelation(MesBomRelation mesBomRelation) {
        mesBomRelation.setUpdateTime(DateUtils.getNowDate());
        return mesBomMapper.updateMesBomRelation(mesBomRelation);
    }

    /**
     * 批量删除产品 BOM 关系
     *
     * @param bomIds 需要删除的产品 BOM 关系主键
     * @return 结果
     */
    @Override
    public int deleteMesBomRelationByBomIds(Long[] bomIds) {
        return mesBomMapper.deleteMesBomRelationByBomIds(bomIds);
    }

    /**
     * 删除产品 BOM 关系信息
     *
     * @param bomId 产品 BOM 关系主键
     * @return 结果
     */
    @Override
    public int deleteMesBomRelationByBomId(Long bomId) {
        return mesBomMapper.deleteMesBomRelationByBomId(bomId);
    }

    /**
     * 查询所有 BOM 数据
     *
     * @return 所有 BOM 记录
     */
    @Override
    public List<MesBomRelation> selectAll() {
        return mesBomMapper.selectAll();
    }
}