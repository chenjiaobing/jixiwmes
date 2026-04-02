package com.base.modules.mes.md.service;

import java.util.List;
import com.base.modules.mes.md.domain.MdItem;

/**
 * 物料主数据 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface IMdItemService 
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
     * 批量删除物料主数据
     * 
     * @param itemIds 需要删除的物料 ID
     * @return 结果
     */
    int deleteMdItemByItemIds(Long[] itemIds);

    /**
     * 删除物料主数据信息
     * 
     * @param itemId 物料 ID
     * @return 结果
     */
    int deleteMdItemByItemId(Long itemId);

    /**
     * 校验物料编码唯一性
     * @param mdItem 物料主数据
     * @return 结果
     */
    String checkItemCodeUnique(MdItem mdItem);
}
