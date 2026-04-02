package com.base.modules.mes.md.controller;

import com.base.common.annotation.Log;
import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.common.enums.BusinessType;
import com.base.common.utils.poi.ExcelUtil;
import com.base.modules.mes.md.domain.MdRouteProcess;
import com.base.modules.mes.md.service.IMdRouteProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 工艺路线工序明细 Controller
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@RestController
@RequestMapping("/mes/md/routeprocess")
public class MdRouteProcessController extends BaseController
{
    @Autowired
    private IMdRouteProcessService mdRouteProcessService;

    /**
     * 查询工艺路线工序明细列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:routeprocess:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdRouteProcess mdRouteProcess)
    {
        startPage();
        List<MdRouteProcess> list = mdRouteProcessService.selectMdRouteProcessList(mdRouteProcess);
        return getDataTable(list);
    }

    /**
     * 导出工艺路线工序明细列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:routeprocess:export')")
    @Log(title = "工艺路线工序明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdRouteProcess mdRouteProcess)
    {
        List<MdRouteProcess> list = mdRouteProcessService.selectMdRouteProcessList(mdRouteProcess);
        ExcelUtil<MdRouteProcess> util = new ExcelUtil<MdRouteProcess>(MdRouteProcess.class);
        util.exportExcel(response, list, "工艺路线工序明细");
    }

    /**
     * 获取工艺路线工序明细详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:routeprocess:query')")
    @GetMapping(value = "/{routeProcessId}")
    public AjaxResult getInfo(@PathVariable("routeProcessId") Long routeProcessId)
    {
        return AjaxResult.success(mdRouteProcessService.selectMdRouteProcessByRouteProcessId(routeProcessId));
    }

    /**
     * 新增工艺路线工序明细
     */
    @PreAuthorize("@ss.hasPermi('mes:md:routeprocess:add')")
    @Log(title = "工艺路线工序明细", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdRouteProcess mdRouteProcess)
    {
        return toAjax(mdRouteProcessService.insertMdRouteProcess(mdRouteProcess));
    }

    /**
     * 修改工艺路线工序明细
     */
    @PreAuthorize("@ss.hasPermi('mes:md:routeprocess:edit')")
    @Log(title = "工艺路线工序明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdRouteProcess mdRouteProcess)
    {
        return toAjax(mdRouteProcessService.updateMdRouteProcess(mdRouteProcess));
    }

    /**
     * 删除工艺路线工序明细
     */
    @PreAuthorize("@ss.hasPermi('mes:md:routeprocess:remove')")
    @Log(title = "工艺路线工序明细", businessType = BusinessType.DELETE)
	@DeleteMapping("/{routeProcessIds}")
    public AjaxResult remove(@PathVariable Long[] routeProcessIds)
    {
        return toAjax(mdRouteProcessService.deleteMdRouteProcessByRouteProcessIds(routeProcessIds));
    }
}
