package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdItemCategory;
import com.base.modules.mes.md.mapper.MdItemCategoryMapper;
import com.base.modules.mes.md.service.IMdItemCategoryService;
import com.base.common.utils.StringUtils;

/**
 * 物料分类 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Service
public class MdItemCategoryServiceImpl implements IMdItemCategoryService 
{
    @Autowired
    private MdItemCategoryMapper mdItemCategoryMapper;

    /**
     * 查询物料分类
     * 
     * @param categoryId 物料分类主键
     * @return 物料分类
     */
    @Override
    public MdItemCategory selectMdItemCategoryByCategoryId(Long categoryId)
    {
        return mdItemCategoryMapper.selectMdItemCategoryByCategoryId(categoryId);
    }

    /**
     * 查询物料分类列表
     * 
     * @param mdItemCategory 物料分类
     * @return 物料分类
     */
    @Override
    public List<MdItemCategory> selectMdItemCategoryList(MdItemCategory mdItemCategory)
    {
        return mdItemCategoryMapper.selectMdItemCategoryList(mdItemCategory);
    }

    /**
     * 新增物料分类
     * 
     * @param mdItemCategory 物料分类
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertMdItemCategory(MdItemCategory mdItemCategory)
    {
        return mdItemCategoryMapper.insertMdItemCategory(mdItemCategory);
    }

    /**
     * 修改物料分类
     * 
     * @param mdItemCategory 物料分类
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateMdItemCategory(MdItemCategory mdItemCategory)
    {
        return mdItemCategoryMapper.updateMdItemCategory(mdItemCategory);
    }

    /**
     * 批量删除物料分类
     * 
     * @param categoryIds 需要删除的物料分类主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdItemCategoryByCategoryIds(Long[] categoryIds)
    {
        return mdItemCategoryMapper.deleteMdItemCategoryByCategoryIds(categoryIds);
    }

    /**
     * 删除物料分类信息
     * 
     * @param categoryId 物料分类主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdItemCategoryByCategoryId(Long categoryId)
    {
        return mdItemCategoryMapper.deleteMdItemCategoryByCategoryId(categoryId);
    }

    /**
     * 校验物料分类编码唯一性
     * 
     * @param mdItemCategory 物料分类
     * @return 结果
     */
    @Override
    public String checkCategoryCodeUnique(MdItemCategory mdItemCategory)
    {
        Long categoryId = StringUtils.isNull(mdItemCategory.getCategoryId()) ? -1L : mdItemCategory.getCategoryId();
        List<MdItemCategory> list = mdItemCategoryMapper.selectMdItemCategoryByCategoryCode(mdItemCategory.getCategoryCode());
        if (list.size() > 0) {
            for (MdItemCategory ic : list) {
                if (ic.getCategoryId().longValue() != categoryId.longValue()) {
                    return "NOT_UNIQUE";
                }
            }
        }
        return "UNIQUE";
    }
}
