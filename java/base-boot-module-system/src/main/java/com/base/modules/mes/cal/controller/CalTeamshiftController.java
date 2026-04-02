package com.base.modules.mes.cal.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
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
import com.base.modules.mes.cal.domain.CalTeamshift;
import com.base.modules.mes.cal.service.ICalTeamshiftService;
import com.base.common.utils.poi.ExcelUtil;
import com.base.common.core.page.TableDataInfo;

/**
 * 班组排班 Controller
 * 
 * @author yinjinlu
 * @date 2022-06-11
 */
@RestController
@RequestMapping("/mes/cal/teamshift")
public class CalTeamshiftController extends BaseController
{
    @Autowired
    private ICalTeamshiftService calTeamshiftService;

    /**
     * 查询班组排班列表
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:teamshift:list')")
    @GetMapping("/list")
    public TableDataInfo list(CalTeamshift calTeamshift)
    {
        startPage();
        List<CalTeamshift> list = calTeamshiftService.selectCalTeamshiftList(calTeamshift);
        return getDataTable(list);
    }

    /**
     * 根据计划 ID 查询班组排班列表
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:teamshift:list')")
    @GetMapping("/listByPlanId/{planId}")
    public TableDataInfo listByPlanId(@PathVariable("planId") Long planId)
    {
        List<CalTeamshift> list = calTeamshiftService.selectCalTeamshiftListByPlanId(planId);
        return getDataTable(list);
    }

    /**
     * 导出班组排班列表
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:teamshift:export')")
    @Log(title = "班组排班", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CalTeamshift calTeamshift)
    {
        List<CalTeamshift> list = calTeamshiftService.selectCalTeamshiftList(calTeamshift);
        ExcelUtil<CalTeamshift> util = new ExcelUtil<CalTeamshift>(CalTeamshift.class);
        util.exportExcel(response, list, "班组排班数据");
    }

    /**
     * 获取班组排班详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:teamshift:query')")
    @GetMapping(value = "/{recordId}")
    public AjaxResult getInfo(@PathVariable("recordId") Long recordId)
    {
        return AjaxResult.success(calTeamshiftService.selectCalTeamshiftByRecordId(recordId));
    }

    /**
     * 新增班组排班
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:teamshift:add')")
    @Log(title = "班组排班", businessType = BusinessType.INSERT)
    @Transactional
    @PostMapping
    public AjaxResult add(@RequestBody CalTeamshift calTeamshift)
    {
        return toAjax(calTeamshiftService.insertCalTeamshift(calTeamshift));
    }

    /**
     * 修改班组排班
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:teamshift:edit')")
    @Log(title = "班组排班", businessType = BusinessType.UPDATE)
    @Transactional
    @PutMapping
    public AjaxResult edit(@RequestBody CalTeamshift calTeamshift)
    {
        return toAjax(calTeamshiftService.updateCalTeamshift(calTeamshift));
    }

    /**
     * 删除班组排班
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:teamshift:remove')")
    @Log(title = "班组排班", businessType = BusinessType.DELETE)
    @Transactional
	@DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds)
    {
        return toAjax(calTeamshiftService.deleteCalTeamshiftByRecordIds(recordIds));
    }

    /**
     * 生成排班记录
     */
    @PreAuthorize("@ss.hasPermi('mes:cal:calplan:edit')")
    @Log(title = "生成排班记录", businessType = BusinessType.OTHER)
    @Transactional
    @PostMapping("/genRecords/{planId}")
    public AjaxResult genRecords(@PathVariable("planId") Long planId)
    {
        try
        {
            calTeamshiftService.genRecords(planId);
            return AjaxResult.success("生成成功");
        }
        catch (Exception e)
        {
            return AjaxResult.error("生成失败：" + e.getMessage());
        }
    }
}
