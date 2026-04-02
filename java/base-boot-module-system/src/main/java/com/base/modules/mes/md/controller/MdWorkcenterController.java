package com.base.modules.mes.md.controller;

import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.common.enums.BusinessType;
import com.base.common.system.base.controller.BaseController;
import com.base.common.utils.poi.ExcelUtil;
import com.base.modules.mes.md.domain.MdWorkcenter;
import com.base.modules.mes.md.service.IMdWorkcenterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 工作中心 Controller
 *
 * @author yinjinlu
 * @date 2026-03-29
 */
@Slf4j
@RestController
@RequestMapping("/mes/md/workcenter")
public class MdWorkcenterController extends BaseController
{
    @Autowired
    private IMdWorkcenterService mdWorkcenterService;

    /**
     * 查询工作中心列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:workcenter:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdWorkcenter mdWorkcenter)
    {
        startPage();
        List<MdWorkcenter> list = mdWorkcenterService.selectMdWorkcenterList(mdWorkcenter);
        return getDataTable(list);
    }

    private TableDataInfo getDataTable(List<MdWorkcenter> list) {
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(0);
        rspData.setMsg("查询成功");
        rspData.setRows(list);
        rspData.setTotal(list.size());
        return rspData;
    }

    /**
     * 导出工作中心列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:workcenter:export')")
    @com.base.common.annotation.Log(title = "工作中心", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdWorkcenter mdWorkcenter)
    {
        List<MdWorkcenter> list = mdWorkcenterService.selectMdWorkcenterList(mdWorkcenter);
        ExcelUtil<MdWorkcenter> util = new ExcelUtil<>(MdWorkcenter.class);
        util.exportExcel(response, list, "工作中心数据");
    }

    /**
     * 获取工作中心详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:workcenter:query')")
    @GetMapping(value = "/{workcenterId}")
    public AjaxResult getInfo(@PathVariable("workcenterId") Long workcenterId)
    {
        return AjaxResult.success(mdWorkcenterService.selectMdWorkcenterByWorkcenterId(workcenterId));
    }

    /**
     * 新增工作中心
     */
    @PreAuthorize("@ss.hasPermi('mes:md:workcenter:add')")
    @com.base.common.annotation.Log(title = "工作中心", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdWorkcenter mdWorkcenter)
    {
        // 校验工作中心编码唯一性
        String uniqueCode = mdWorkcenterService.checkWorkcenterCodeUnique(mdWorkcenter);
        if (!"UNIQUE".equals(uniqueCode)) {
            return AjaxResult.error("新增工作中心'" + mdWorkcenter.getWorkcenterCode() + "'失败，工作中心编码已存在");
        }
        return toAjax(mdWorkcenterService.insertMdWorkcenter(mdWorkcenter));
    }

    private AjaxResult toAjax(int i) {
        return i > 0 ? AjaxResult.success() : AjaxResult.error();
    }

    /**
     * 修改工作中心
     */
    @PreAuthorize("@ss.hasPermi('mes:md:workcenter:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody MdWorkcenter mdWorkcenter)
    {
        // 校验工作中心编码唯一性
        String uniqueCode = mdWorkcenterService.checkWorkcenterCodeUnique(mdWorkcenter);
        if (!"UNIQUE".equals(uniqueCode)) {
            return AjaxResult.error("修改工作中心'" + mdWorkcenter.getWorkcenterCode() + "'失败，工作中心编码已存在");
        }
        return toAjax(mdWorkcenterService.updateMdWorkcenter(mdWorkcenter));
    }

    /**
     * 删除工作中心
     */
    @PreAuthorize("@ss.hasPermi('mes:md:workcenter:remove')")
    @com.base.common.annotation.Log(title = "工作中心", businessType = BusinessType.DELETE)
    @DeleteMapping("/{workcenterIds}")
    public AjaxResult remove(@PathVariable Long[] workcenterIds)
    {
        // 增加业务校验：检查是否被关联使用
        for (Long workcenterId : workcenterIds) {
            boolean isUsed = mdWorkcenterService.checkWorkcenterInUse(workcenterId);
            if (isUsed) {
                return AjaxResult.error("工作中心ID:" + workcenterId + "已被使用，无法删除");
            }
        }
        return toAjax(mdWorkcenterService.deleteMdWorkcenterByWorkcenterIds(workcenterIds));
    }
}