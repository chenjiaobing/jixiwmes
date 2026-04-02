package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdItem;
import com.base.modules.mes.md.mapper.MdItemMapper;
import com.base.modules.mes.md.service.IMdItemService;

/**
 * 物料主数据 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
@Service
public class MdItemServiceImpl implements IMdItemService 
{
    @Autowired
    private MdItemMapper mdItemMapper;

    /**
     * 查询物料主数据
     * 
     * @param itemId 物料 ID
     * @return 物料主数据
     */
    @Override
    public MdItem selectMdItemByItemId(Long itemId)
    {
        return mdItemMapper.selectMdItemByItemId(itemId);
    }

    /**
     * 查询物料主数据列表
     * 
     * @param mdItem 物料主数据
     * @return 物料主数据
     */
    @Override
    public List<MdItem> selectMdItemList(MdItem mdItem)
    {
        return mdItemMapper.selectMdItemList(mdItem);
    }

    /**
     * 新增物料主数据
     * 
     * @param mdItem 物料主数据
     * @return 结果
     */
    @Override
    @Transactional
    public int insertMdItem(MdItem mdItem)
    {
        return mdItemMapper.insertMdItem(mdItem);
    }

    /**
     * 修改物料主数据
     * 
     * @param mdItem 物料主数据
     * @return 结果
     */
    @Override
    @Transactional
    public int updateMdItem(MdItem mdItem)
    {
        return mdItemMapper.updateMdItem(mdItem);
    }

    /**
     * 批量删除物料主数据
     * 
     * @param itemIds 需要删除的物料 ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteMdItemByItemIds(Long[] itemIds)
    {
        return mdItemMapper.deleteMdItemByItemIds(itemIds);
    }

    /**
     * 删除物料主数据信息
     * 
     * @param itemId 物料 ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteMdItemByItemId(Long itemId)
    {
        return mdItemMapper.deleteMdItemByItemId(itemId);
    }

    /**
     * 校验物料编码唯一性
     * @param mdItem 物料主数据
     * @return 结果
     */
    @Override
    public String checkItemCodeUnique(MdItem mdItem)
    {
        Long itemId = mdItem.getItemId() == null ? -1L : mdItem.getItemId();
        MdItem info = mdItemMapper.checkItemCodeUnique(mdItem);
        if (info != null && info.getItemId().longValue() != itemId.longValue())
        {
            return "NOT_UNIQUE";
        }
        return "UNIQUE";
    }
}
