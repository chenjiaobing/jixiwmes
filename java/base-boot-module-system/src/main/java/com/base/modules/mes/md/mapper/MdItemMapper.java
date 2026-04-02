package com.base.modules.mes.md.mapper;

import java.util.List;
import com.base.modules.mes.md.domain.MdItem;

/**
 * 物料主数据 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdItemMapper 
{
    /**
     * 查询物料主数据
     * 
     * @param itemId 物料 ID
     * @return 物料主数据
     */
    MdItem selectMdItemByItemId(Long itemId);

    /**
     * 查询物料主数据列表
     * 
     * @param mdItem 物料主数据
     * @return 物料主数据集合
     */
    List<MdItem> selectMdItemList(MdItem mdItem);

    /**
     * 新增物料主数据
     * 
     * @param mdItem 物料主数据
     * @return 结果
     */
    int insertMdItem(MdItem mdItem);

    /**
     * 修改物料主数据
     * 
     * @param mdItem 物料主数据
     * @return 结果
     */
    int updateMdItem(MdItem mdItem);

    /**
     * 删除物料主数据
     * 
     * @param itemId 物料主键
     * @return 结果
     */
    int deleteMdItemByItemId(Long itemId);

    /**
     * 批量删除物料主数据
     * 
     * @param itemIds 需要删除的物料主键集合
     * @return 结果
     */
    int deleteMdItemByItemIds(Long[] itemIds);

    /**
     * 校验物料编码唯一性
     * @param mdItem 物料主数据
     * @return 结果
     */
    MdItem checkItemCodeUnique(MdItem mdItem);
}
