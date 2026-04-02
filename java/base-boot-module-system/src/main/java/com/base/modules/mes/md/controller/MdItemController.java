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
import com.base.modules.mes.md.domain.MdItem;
import com.base.modules.mes.md.service.IMdItemService;
import com.base.common.utils.poi.ExcelUtil;
import com.base.common.core.page.TableDataInfo;

/**
 * 物料主数据 Controller
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
@RestController
@RequestMapping("/mes/md/item")
public class MdItemController extends BaseController
{
    @Autowired
    private IMdItemService mdItemService;

    /**
     * 查询物料主数据列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:item:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdItem mdItem)
    {
        startPage();
        List<MdItem> list = mdItemService.selectMdItemList(mdItem);
        return getDataTable(list);
    }

    /**
     * 导出物料主数据列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:item:export')")
    @Log(title = "物料主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdItem mdItem)
    {
        List<MdItem> list = mdItemService.selectMdItemList(mdItem);
        ExcelUtil<MdItem> util = new ExcelUtil<MdItem>(MdItem.class);
        util.exportExcel(response, list, "物料主数据");
    }

    /**
     * 获取物料主数据详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:item:query')")
    @GetMapping(value = "/{itemId}")
    public AjaxResult getInfo(@PathVariable("itemId") Long itemId)
    {
        return AjaxResult.success(mdItemService.selectMdItemByItemId(itemId));
    }

    /**
     * 新增物料主数据
     */
    @PreAuthorize("@ss.hasPermi('mes:md:item:add')")
    @Log(title = "物料主数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdItem mdItem)
    {
        // 校验物料编码唯一性
        String uniqueCode = mdItemService.checkItemCodeUnique(mdItem);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("新增物料'" + mdItem.getItemCode() + "'失败，物料编码已存在");
        }
        return toAjax(mdItemService.insertMdItem(mdItem));
    }

    /**
     * 修改物料主数据
     */
    @PreAuthorize("@ss.hasPermi('mes:md:item:edit')")
    @Log(title = "物料主数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdItem mdItem)
    {
        // 校验物料编码唯一性
        String uniqueCode = mdItemService.checkItemCodeUnique(mdItem);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("修改物料'" + mdItem.getItemCode() + "'失败，物料编码已存在");
        }
        return toAjax(mdItemService.updateMdItem(mdItem));
    }

    /**
     * 删除物料主数据
     */
    @PreAuthorize("@ss.hasPermi('mes:md:item:remove')")
    @Log(title = "物料主数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/{itemIds}")
    public AjaxResult remove(@PathVariable Long[] itemIds)
    {
        return toAjax(mdItemService.deleteMdItemByItemIds(itemIds));
    }
}
