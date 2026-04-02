package com.base.modules.mes.md.mapper;

import java.util.List;
import com.base.modules.mes.md.domain.MdItemCategory;

/**
 * 物料分类 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdItemCategoryMapper 
{
    MdItemCategory selectMdItemCategoryByCategoryId(Long categoryId);
    List<MdItemCategory> selectMdItemCategoryList(MdItemCategory mdItemCategory);
    int insertMdItemCategory(MdItemCategory mdItemCategory);
    int updateMdItemCategory(MdItemCategory mdItemCategory);
    int deleteMdItemCategoryByCategoryIds(Long[] categoryIds);
    int deleteMdItemCategoryByCategoryId(Long categoryId);
    List<MdItemCategory> selectMdItemCategoryByCategoryCode(String categoryCode);
}
