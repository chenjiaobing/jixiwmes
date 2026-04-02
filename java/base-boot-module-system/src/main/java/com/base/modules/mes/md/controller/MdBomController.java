package com.base.modules.mes.md.controller;

import com.base.common.annotation.Log;
import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.common.enums.BusinessType;
import com.base.common.utils.poi.ExcelUtil;
import com.base.modules.mes.md.domain.MdBom;
import com.base.modules.mes.md.service.IMdBomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * BOM 主表 Controller
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
@RestController
@RequestMapping("/mes/md/bom")
public class MdBomController extends BaseController
{
    @Autowired
    private IMdBomService mdBomService;

    /**
     * 查询 BOM 主表列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bom:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdBom mdBom)
    {
        startPage();
        List<MdBom> list = mdBomService.selectMdBomList(mdBom);
        return getDataTable(list);
    }

    /**
     * 导出 BOM 主表列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bom:export')")
    @Log(title = "BOM 主表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdBom mdBom)
    {
        List<MdBom> list = mdBomService.selectMdBomList(mdBom);
        ExcelUtil<MdBom> util = new ExcelUtil<MdBom>(MdBom.class);
        util.exportExcel(response, list, "BOM 主表");
    }

    /**
     * 获取 BOM 主数据详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bom:query')")
    @GetMapping(value = "/{bomId}")
    public AjaxResult getInfo(@PathVariable("bomId") Long bomId)
    {
        return AjaxResult.success(mdBomService.selectMdBomByBomId(bomId));
    }

    /**
     * 新增 BOM 主表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bom:add')")
    @Log(title = "BOM 主表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdBom mdBom)
    {
        // 校验 BOM 编码唯一性
        String uniqueCode = mdBomService.checkBomCodeUnique(mdBom);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("新增 BOM'" + mdBom.getBomCode() + "'失败，BOM 编码已存在");
        }
        return toAjax(mdBomService.insertMdBom(mdBom));
    }

    /**
     * 修改 BOM 主表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bom:edit')")
    @Log(title = "BOM 主表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdBom mdBom)
    {
        // 校验 BOM 编码唯一性
        String uniqueCode = mdBomService.checkBomCodeUnique(mdBom);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("修改 BOM'" + mdBom.getBomCode() + "'失败，BOM 编码已存在");
        }
        return toAjax(mdBomService.updateMdBom(mdBom));
    }

    /**
     * 删除 BOM 主表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:bom:remove')")
    @Log(title = "BOM 主表", businessType = BusinessType.DELETE)
	@DeleteMapping("/{bomIds}")
    public AjaxResult remove(@PathVariable Long[] bomIds)
    {
        return toAjax(mdBomService.deleteMdBomByBomIds(bomIds));
    }
}
