package com.base.modules.mes.md.service;

import java.util.List;
import com.base.modules.mes.md.domain.MdBomItem;

/**
 * BOM 子项 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
public interface IMdBomItemService 
{
    /**
     * 查询 BOM 子项
     * 
     * @param bomItemId BOM 子项主键
     * @return BOM 子项
     */
    MdBomItem selectMdBomItemByBomItemId(Long bomItemId);

    /**
     * 查询 BOM 子项列表
     * 
     * @param mdBomItem BOM 子项
     * @return BOM 子项集合
     */
    List<MdBomItem> selectMdBomItemList(MdBomItem mdBomItem);

    /**
     * 新增 BOM 子项
     * 
     * @param mdBomItem BOM 子项
     * @return 结果
     */
    int insertMdBomItem(MdBomItem mdBomItem);

    /**
     * 修改 BOM 子项
     * 
     * @param mdBomItem BOM 子项
     * @return 结果
     */
    int updateMdBomItem(MdBomItem mdBomItem);

    /**
     * 批量删除 BOM 子项
     * 
     * @param bomItemIds 需要删除的 BOM 子项主键集合
     * @return 结果
     */
    int deleteMdBomItemByBomItemIds(Long[] bomItemIds);

    /**
     * 删除 BOM 子项信息
     * 
     * @param bomItemId BOM 子项主键
     * @return 结果
     */
    int deleteMdBomItemByBomItemId(Long bomItemId);
}
