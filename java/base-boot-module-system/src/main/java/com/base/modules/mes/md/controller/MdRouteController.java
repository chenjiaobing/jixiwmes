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
import com.base.modules.mes.md.domain.MdRoute;
import com.base.modules.mes.md.service.IMdRouteService;
import com.base.common.utils.poi.ExcelUtil;
import com.base.common.core.page.TableDataInfo;

/**
 * 工艺路线 Controller
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
@RestController
@RequestMapping("/mes/md/route")
public class MdRouteController extends BaseController
{
    @Autowired
    private IMdRouteService mdRouteService;

    /**
     * 查询工艺路线列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:route:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdRoute mdRoute)
    {
        startPage();
        List<MdRoute> list = mdRouteService.selectMdRouteList(mdRoute);
        return getDataTable(list);
    }

    /**
     * 导出工艺路线列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:route:export')")
    @Log(title = "工艺路线", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdRoute mdRoute)
    {
        List<MdRoute> list = mdRouteService.selectMdRouteList(mdRoute);
        ExcelUtil<MdRoute> util = new ExcelUtil<MdRoute>(MdRoute.class);
        util.exportExcel(response, list, "工艺路线");
    }

    /**
     * 获取工艺路线详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:route:query')")
    @GetMapping(value = "/{routeId}")
    public AjaxResult getInfo(@PathVariable("routeId") Long routeId)
    {
        return AjaxResult.success(mdRouteService.selectMdRouteByRouteId(routeId));
    }

    /**
     * 新增工艺路线
     */
    @PreAuthorize("@ss.hasPermi('mes:md:route:add')")
    @Log(title = "工艺路线", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdRoute mdRoute)
    {
        // 校验工艺路线编码唯一性
        String uniqueCode = mdRouteService.checkRouteCodeUnique(mdRoute);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("新增工艺路线'" + mdRoute.getRouteCode() + "'失败，工艺路线编码已存在");
        }
        return toAjax(mdRouteService.insertMdRoute(mdRoute));
    }

    /**
     * 修改工艺路线
     */
    @PreAuthorize("@ss.hasPermi('mes:md:route:edit')")
    @Log(title = "工艺路线", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdRoute mdRoute)
    {
        // 校验工艺路线编码唯一性
        String uniqueCode = mdRouteService.checkRouteCodeUnique(mdRoute);
        if (!"UNIQUE".equals(uniqueCode)) {
            return error("修改工艺路线'" + mdRoute.getRouteCode() + "'失败，工艺路线编码已存在");
        }
        return toAjax(mdRouteService.updateMdRoute(mdRoute));
    }

    /**
     * 删除工艺路线
     */
    @PreAuthorize("@ss.hasPermi('mes:md:route:remove')")
    @Log(title = "工艺路线", businessType = BusinessType.DELETE)
	@DeleteMapping("/{routeIds}")
    public AjaxResult remove(@PathVariable Long[] routeIds)
    {
        return toAjax(mdRouteService.deleteMdRouteByRouteIds(routeIds));
    }
}
