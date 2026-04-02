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
import com.base.modules.mes.md.domain.MdMachine;
import com.base.modules.mes.md.service.IMdMachineService;
import com.base.common.utils.poi.ExcelUtil;
import com.base.common.core.page.TableDataInfo;

/**
 * 设备台账 Controller
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@RestController
@RequestMapping("/mes/md/machine")
public class MdMachineController extends BaseController
{
    @Autowired
    private IMdMachineService mdMachineService;

    /**
     * 查询设备台账列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:machine:list')")
    @GetMapping("/list")
    public TableDataInfo list(MdMachine mdMachine)
    {
        startPage();
        List<MdMachine> list = mdMachineService.selectMdMachineList(mdMachine);
        return getDataTable(list);
    }

    /**
     * 导出设备台账列表
     */
    @PreAuthorize("@ss.hasPermi('mes:md:machine:export')")
    @Log(title = "设备台账", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdMachine mdMachine)
    {
        List<MdMachine> list = mdMachineService.selectMdMachineList(mdMachine);
        ExcelUtil<MdMachine> util = new ExcelUtil<MdMachine>(MdMachine.class);
        util.exportExcel(response, list, "设备台账");
    }

    /**
     * 获取设备台账详细信息
     */
    @PreAuthorize("@ss.hasPermi('mes:md:machine:query')")
    @GetMapping(value = "/{machineId}")
    public AjaxResult getInfo(@PathVariable("machineId") Long machineId)
    {
        return AjaxResult.success(mdMachineService.selectMdMachineByMachineId(machineId));
    }

    /**
     * 新增设备台账
     */
    @PreAuthorize("@ss.hasPermi('mes:md:machine:add')")
    @Log(title = "设备台账", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MdMachine mdMachine)
    {
        return toAjax(mdMachineService.insertMdMachine(mdMachine));
    }

    /**
     * 修改设备台账
     */
    @PreAuthorize("@ss.hasPermi('mes:md:machine:edit')")
    @Log(title = "设备台账", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MdMachine mdMachine)
    {
        return toAjax(mdMachineService.updateMdMachine(mdMachine));
    }

    /**
     * 删除设备台账
     */
    @PreAuthorize("@ss.hasPermi('mes:md:machine:remove')")
    @Log(title = "设备台账", businessType = BusinessType.DELETE)
	@DeleteMapping("/{machineIds}")
    public AjaxResult remove(@PathVariable Long[] machineIds)
    {
        return toAjax(mdMachineService.deleteMdMachineByMachineIds(machineIds));
    }
}
