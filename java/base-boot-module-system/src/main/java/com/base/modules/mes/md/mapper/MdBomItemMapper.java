package com.base.modules.mes.md.mapper;

import com.base.modules.mes.md.domain.MdBomItem;

import java.util.List;

/**
 * BOM 子项 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdBomItemMapper 
{
    MdBomItem selectMdBomItemByBomItemId(Long bomItemId);
    List<MdBomItem> selectMdBomItemList(MdBomItem mdBomItem);
    int insertMdBomItem(MdBomItem mdBomItem);
    int updateMdBomItem(MdBomItem mdBomItem);
    int deleteMdBomItemByBomItemIds(Long[] bomItemIds);
    int deleteMdBomItemByBomItemId(Long bomItemId);
}
