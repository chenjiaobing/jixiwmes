package com.base.modules.mes.service.impl;

import com.base.common.core.domain.AjaxResult;
import com.base.common.utils.DateUtils;
import com.base.modules.mes.domain.BaseBom;
import com.base.modules.mes.service.IBaseBomService;
import com.base.modules.mes.utils.MapCircleUtils;
import com.base.modules.wms.base.mapper.BaseBomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 产品 BOM 关系 Service 业务层处理 (MES 版本)
 * 
 * @author MES
 * @date 2026-03-28
 */
@Service("mesBaseBomServiceImpl")
public class BaseBomServiceImpl implements IBaseBomService {

    @Autowired
    private BaseBomMapper baseBomMapper;

    /**
     * 查询产品 BOM 关系
     * 
     * @param bomId 产品 BOM 关系主键
     * @return 产品 BOM 关系
     */
    @Override
    public BaseBom selectBaseBomByBomId(Long bomId) {
        return baseBomMapper.selectBaseBomByBomId(bomId);
    }

    /**
     * 查询产品 BOM 关系列表
     * 
     * @param baseBom 产品 BOM 关系
     * @return 产品 BOM 关系
     */
    @Override
    public List<BaseBom> selectBaseBomList(BaseBom baseBom) {
        return baseBomMapper.selectBaseBomList(baseBom);
    }

    /**
     * 新增产品 BOM 关系
     *
     * @param baseBom 产品 BOM 关系
     * @return 结果
     */
    @Override
    public AjaxResult insertBaseBom(BaseBom baseBom) {
        // 首先构建图数据
        MapCircleUtils mapCircleUtils = MapCircleUtils.createInstance();
        List<BaseBom> baseBoms = selectAll();
        
        // 将相关数据构建成图结构
        baseBoms.forEach(item -> {
            mapCircleUtils.addEdge(item.getItemId(), item.getBomItemId());
        });
        mapCircleUtils.addEdge(baseBom.getItemId(), baseBom.getBomItemId());
        
        // 查询图结构是否存在闭环
        if (mapCircleUtils.hasCycle()) {
            // 存在闭环，无法新增
            return AjaxResult.error("BOM 物料存在闭环，无法新增");
        }

        // 不存在闭环，可以新增
        baseBom.setCreateTime(DateUtils.getNowDate());
        return AjaxResult.success(baseBomMapper.insertBaseBom(baseBom));
    }

    /**
     * 修改产品 BOM 关系
     * 
     * @param baseBom 产品 BOM 关系
     * @return 结果
     */
    @Override
    public int updateBaseBom(BaseBom baseBom) {
        baseBom.setUpdateTime(DateUtils.getNowDate());
        return baseBomMapper.updateBaseBom(baseBom);
    }

    /**
     * 批量删除产品 BOM 关系
     * 
     * @param bomIds 需要删除的产品 BOM 关系主键
     * @return 结果
     */
    @Override
    public int deleteBaseBomByBomIds(Long[] bomIds) {
        return baseBomMapper.deleteBaseBomByBomIds(bomIds);
    }

    /**
     * 删除产品 BOM 关系信息
     * 
     * @param bomId 产品 BOM 关系主键
     * @return 结果
     */
    @Override
    public int deleteBaseBomByBomId(Long bomId) {
        return baseBomMapper.deleteBaseBomByBomId(bomId);
    }

    /**
     * 查询所有 BOM 数据
     * @return 所有 BOM 记录
     */
    @Override
    public List<BaseBom> selectAll() {
        return baseBomMapper.selectAll();
    }

    // ==================== 销售计划驱动新增方法 ====================

    /**
     * 根据产品编码获取 BOM
     * @param productCode 产品编码
     * @return BOM 列表
     */
    @Override
    public List<BaseBom> getBomByProductCode(String productCode) {
        if (productCode == null || productCode.isEmpty()) {
            return new ArrayList<>();
        }
        
        BaseBom query = new BaseBom();
        query.setItemId(Long.parseLong(productCode));
        return selectBaseBomList(query);
    }

    /**
     * 获取 BOM 子项
     * @param bomId BOM 主键 ID
     * @return BOM 子项列表
     */
    @Override
    public List<BaseBom> getBomChildren(Long bomId) {
        if (bomId == null) {
            return new ArrayList<>();
        }
        
        BaseBom query = new BaseBom();
        query.setItemId(bomId);
        return selectBaseBomList(query);
    }

    /**
     * 计算物料需求 (递归展开 BOM)
     * @param productCode 产品编码
     * @param quantity 产品数量
     * @return 物料需求列表
     */
    @Override
    public List<BaseBom> calculateMaterialRequirement(String productCode, Integer quantity) {
        List<BaseBom> result = new ArrayList<>();
        
        if (productCode == null || quantity == null || quantity <= 0) {
            return result;
        }
        
        try {
            // 1. 获取顶层 BOM
            List<BaseBom> topBomList = getBomByProductCode(productCode);
            
            if (topBomList.isEmpty()) {
                return result;
            }
            
            // 2. 递归展开 BOM
            for (BaseBom bom : topBomList) {
                expandBom(bom, quantity, result, 1);
            }
            
            // 3. 合并相同物料的需求
            return consolidateMaterialRequirements(result);
            
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 递归展开 BOM
     * @param bom 当前 BOM 项
     * @param parentQuantity 父级数量
     * @param result 结果列表
     * @param level 层级
     */
    private void expandBom(BaseBom bom, Integer parentQuantity, List<BaseBom> result, int level) {
        if (bom == null || bom.getQuantity() == null) {
            return;
        }
        
        // 计算当前层级的需求数量
        BigDecimal currentQty = bom.getQuantity().multiply(new BigDecimal(parentQuantity));
        
        // 创建新的 BOM 记录，更新数量
        BaseBom newBom = new BaseBom();
        newBom.setBomId(bom.getBomId());
        newBom.setItemId(bom.getItemId());
        newBom.setBomItemId(bom.getBomItemId());
        newBom.setBomItemCode(bom.getBomItemCode());
        newBom.setBomItemName(bom.getBomItemName());
        newBom.setBomItemSpec(bom.getBomItemSpec());
        newBom.setUnitOfMeasure(bom.getUnitOfMeasure());
        newBom.setUnitName(bom.getUnitName());
        newBom.setItemOrProduct(bom.getItemOrProduct());
        newBom.setQuantity(currentQty);
        newBom.setMaterialLevel(level);
        
        result.add(newBom);
        
        // 如果当前项还有子 BOM，继续递归
        List<BaseBom> children = getBomChildren(bom.getBomItemId());
        if (children != null && !children.isEmpty()) {
            for (BaseBom child : children) {
                expandBom(child, currentQty.intValue(), result, level + 1);
            }
        }
    }

    /**
     * 合并相同物料的需求
     * @param requirements 需求列表
     * @return 合并后的需求列表
     */
    private List<BaseBom> consolidateMaterialRequirements(List<BaseBom> requirements) {
        Map<String, BaseBom> consolidatedMap = new LinkedHashMap<>();
        
        for (BaseBom bom : requirements) {
            String key = bom.getBomItemCode();
            
            if (!consolidatedMap.containsKey(key)) {
                consolidatedMap.put(key, bom);
            } else {
                BaseBom existing = consolidatedMap.get(key);
                existing.setQuantity(existing.getQuantity().add(bom.getQuantity()));
            }
        }
        
        return new ArrayList<>(consolidatedMap.values());
    }
}
