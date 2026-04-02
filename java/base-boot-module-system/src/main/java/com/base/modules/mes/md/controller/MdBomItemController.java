package com.base.modules.mes.md.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.base.common.annotation.Log;
import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.enums.BusinessType;
import com.base.modules.mes.md.domain.MdBomItem;
import com.base.modules.mes.md.service.IMdBomItemService;
import com.base.common.utils.poi.ExcelUtil;
import com.base.common.core.page.TableDataInfo;

/**
 * BOM 子项 Controller
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@RestController
@RequestMapping("/mes/md/bomitem")
public class MdBomItemController extends BaseController
{
    @Autowired
    private IMdBomItemService mdBomItemService;

    /**
     * 查询 BOM 子项列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bomitem:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdBomItem mdBomItem)
    {
        startPage();
        List<MdBomItem> list = mdBomItemService.selectMdBomItemList(mdBomItem);
        return getDataTable(list);
    }

    /**
     * 导出 BOM 子项列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bomitem:export')")
    @Log(title = "BOM 子项", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdBomItem mdBomItem)
    {
        List<MdBomItem> list = mdBomItemService.selectMdBomItemList(mdBomItem);
        ExcelUtil<MdBomItem> util = new ExcelUtil<MdBomItem>(MdBomItem.class);
        util.exportExcel(response, list, "BOM 子项");
    }

    /**
     * 获取 BOM 子项详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bomitem:query')")
    @GetMapping(value = "/{bomItemId}")
    public AjaxResult getInfo(@PathVariable("bomItemId") Long bomItemId)
    {
        return AjaxResult.success(mdBomItemService.selectMdBomItemByBomItemId(bomItemId));
    }

    /**
     * 新增 BOM 子项
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bomitem:add')")
    @Log(title = "BOM 子项", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdBomItem mdBomItem)
    {
        return toAjax(mdBomItemService.insertMdBomItem(mdBomItem));
    }

    /**
     * 修改 BOM 子项
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bomitem:edit')")
    @Log(title = "BOM 子项", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdBomItem mdBomItem)
    {
        return toAjax(mdBomItemService.updateMdBomItem(mdBomItem));
    }

    /**
     * 删除 BOM 子项
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bomitem:remove')")
    @Log(title = "BOM 子项", businessType = BusinessType.DELETE)
	@DeleteMapping("/{bomItemIds}")
    public AjaxResult remove(@PathVariable Long[] bomItemIds)
    {
        return toAjax(mdBomItemService.deleteMdBomItemByBomItemIds(bomItemIds));
    }
}
