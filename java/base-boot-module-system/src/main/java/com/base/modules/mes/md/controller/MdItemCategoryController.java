package com.base.modules.mes.md.controller;

import com.base.common.annotation.Log;
import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.common.enums.BusinessType;
import com.base.common.utils.poi.ExcelUtil;
import com.base.modules.mes.md.domain.MdItemCategory;
import com.base.modules.mes.md.service.IMdItemCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 物料分类 Controller
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@RestController
@RequestMapping("/mes/md/itemcategory")
public class MdItemCategoryController extends BaseController
{
    @Autowired
    private IMdItemCategoryService mdItemCategoryService;

    /**
     * 查询物料分类列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:itemcategory:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdItemCategory mdItemCategory)
    {
        startPage();
        List<MdItemCategory> list = mdItemCategoryService.selectMdItemCategoryList(mdItemCategory);
        return getDataTable(list);
    }

    /**
     * 导出物料分类列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:itemcategory:export')")
    @Log(title = "物料分类", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdItemCategory mdItemCategory)
    {
        List<MdItemCategory> list = mdItemCategoryService.selectMdItemCategoryList(mdItemCategory);
        ExcelUtil<MdItemCategory> util = new ExcelUtil<MdItemCategory>(MdItemCategory.class);
        util.exportExcel(response, list, "物料分类");
    }

    /**
     * 获取物料分类详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:itemcategory:query')")
    @GetMapping(value = "/{categoryId}")
    public AjaxResult getInfo(@PathVariable("categoryId") Long categoryId)
    {
        return AjaxResult.success(mdItemCategoryService.selectMdItemCategoryByCategoryId(categoryId));
    }

    /**
     * 新增物料分类
     */
    @PreAuthorize("@ss.hasPermi('mes:md:itemcategory:add')")
    @Log(title = "物料分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdItemCategory mdItemCategory)
    {
        // 校验物料分类编码唯一性
        String uniqueCode = mdItemCategoryService.checkCategoryCodeUnique(mdItemCategory);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("新增物料分类'" + mdItemCategory.getCategoryCode() + "'失败，物料分类编码已存在");
        }
        return toAjax(mdItemCategoryService.insertMdItemCategory(mdItemCategory));
    }

    /**
     * 修改物料分类
     */
    @PreAuthorize("@ss.hasPermi('mes:md:itemcategory:edit')")
    @Log(title = "物料分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdItemCategory mdItemCategory)
    {
        // 校验物料分类编码唯一性
        String uniqueCode = mdItemCategoryService.checkCategoryCodeUnique(mdItemCategory);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("修改物料分类'" + mdItemCategory.getCategoryCode() + "'失败，物料分类编码已存在");
        }
        return toAjax(mdItemCategoryService.updateMdItemCategory(mdItemCategory));
    }

    /**
     * 删除物料分类
     */
    @PreAuthorize("@ss.hasPermi('mes:md:itemcategory:remove')")
    @Log(title = "物料分类", businessType = BusinessType.DELETE)
	@DeleteMapping("/{categoryIds}")
    public AjaxResult remove(@PathVariable Long[] categoryIds)
    {
        return toAjax(mdItemCategoryService.deleteMdItemCategoryByCategoryIds(categoryIds));
    }
}
