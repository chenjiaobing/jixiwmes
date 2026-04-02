package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdBomItem;
import com.base.modules.mes.md.mapper.MdBomItemMapper;
import com.base.modules.mes.md.service.IMdBomItemService;

/**
 * BOM 子项 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Service
public class MdBomItemServiceImpl implements IMdBomItemService 
{
    @Autowired
    private MdBomItemMapper mdBomItemMapper;

    /**
     * 查询 BOM 子项
     * 
     * @param bomItemId BOM 子项主键
     * @return BOM 子项
     */
    @Override
    public MdBomItem selectMdBomItemByBomItemId(Long bomItemId)
    {
        return mdBomItemMapper.selectMdBomItemByBomItemId(bomItemId);
    }

    /**
     * 查询 BOM 子项列表
     * 
     * @param mdBomItem BOM 子项
     * @return BOM 子项
     */
    @Override
    public List<MdBomItem> selectMdBomItemList(MdBomItem mdBomItem)
    {
        return mdBomItemMapper.selectMdBomItemList(mdBomItem);
    }

    /**
     * 新增 BOM 子项
     * 
     * @param mdBomItem BOM 子项
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertMdBomItem(MdBomItem mdBomItem)
    {
        return mdBomItemMapper.insertMdBomItem(mdBomItem);
    }

    /**
     * 修改 BOM 子项
     * 
     * @param mdBomItem BOM 子项
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateMdBomItem(MdBomItem mdBomItem)
    {
        return mdBomItemMapper.updateMdBomItem(mdBomItem);
    }

    /**
     * 批量删除 BOM 子项
     * 
     * @param bomItemIds 需要删除的 BOM 子项主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdBomItemByBomItemIds(Long[] bomItemIds)
    {
        return mdBomItemMapper.deleteMdBomItemByBomItemIds(bomItemIds);
    }

    /**
     * 删除 BOM 子项信息
     * 
     * @param bomItemId BOM 子项主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdBomItemByBomItemId(Long bomItemId)
    {
        return mdBomItemMapper.deleteMdBomItemByBomItemId(bomItemId);
    }
}
