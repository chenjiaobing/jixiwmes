package com.base.modules.mes.md.service;

import java.util.List;
import com.base.modules.mes.md.domain.MdItemCategory;

/**
 * 物料分类 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
public interface IMdItemCategoryService 
{
    /**
     * 查询物料分类
     * 
     * @param categoryId 物料分类主键
     * @return 物料分类
     */
    MdItemCategory selectMdItemCategoryByCategoryId(Long categoryId);

    /**
     * 查询物料分类列表
     * 
     * @param mdItemCategory 物料分类
     * @return 物料分类集合
     */
    List<MdItemCategory> selectMdItemCategoryList(MdItemCategory mdItemCategory);

    /**
     * 新增物料分类
     * 
     * @param mdItemCategory 物料分类
     * @return 结果
     */
    int insertMdItemCategory(MdItemCategory mdItemCategory);

    /**
     * 修改物料分类
     * 
     * @param mdItemCategory 物料分类
     * @return 结果
     */
    int updateMdItemCategory(MdItemCategory mdItemCategory);

    /**
     * 批量删除物料分类
     * 
     * @param categoryIds 需要删除的物料分类主键集合
     * @return 结果
     */
    int deleteMdItemCategoryByCategoryIds(Long[] categoryIds);

    /**
     * 删除物料分类信息
     * 
     * @param categoryId 物料分类主键
     * @return 结果
     */
    int deleteMdItemCategoryByCategoryId(Long categoryId);

    /**
     * 校验物料分类编码唯一性
     * 
     * @param mdItemCategory 物料分类
     * @return 结果
     */
    String checkCategoryCodeUnique(MdItemCategory mdItemCategory);
}
