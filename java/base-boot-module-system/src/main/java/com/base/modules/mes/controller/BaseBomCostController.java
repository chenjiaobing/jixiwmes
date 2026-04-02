package com.base.modules.mes.controller;

import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.modules.mes.domain.BaseBomCost;
import com.base.modules.mes.service.IBaseBomCostService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * BOM 成本计算 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Api(tags = "BOM 成本计算管理")
@RestController
@RequestMapping("/mes/bom/cost")
public class BaseBomCostController extends BaseController {

    @Autowired
    private IBaseBomCostService baseBomCostService;

    /**
     * 计算物料成本
     */
    @ApiOperation("计算物料成本")
    @GetMapping(value = "/material/{itemId}")
    public AjaxResult calculateMaterialCost(@PathVariable Long itemId) {
        Map<String, Object> result = baseBomCostService.calculateMaterialCost(itemId);
        return AjaxResult.success(result);
    }

    /**
     * 分摊人工成本
     */
    @ApiOperation("分摊人工成本")
    @PostMapping(value = "/labor/{bomId}")
    public AjaxResult allocateLaborCost(@PathVariable Long bomId) {
        Map<String, Object> result = baseBomCostService.allocateLaborCost(bomId);
        return AjaxResult.success(result);
    }

    /**
     * 分摊制造费用
     */
    @ApiOperation("分摊制造费用")
    @PostMapping(value = "/manufacturing/{bomId}")
    public AjaxResult allocateManufacturingCost(
            @PathVariable Long bomId,
            @RequestParam(defaultValue = "MACHINE_HOUR") String allocationMethod) {
        Map<String, Object> result = baseBomCostService.allocateManufacturingCost(bomId, allocationMethod);
        return AjaxResult.success(result);
    }

    /**
     * 核算成品综合成本
     */
    @ApiOperation("核算成品综合成本")
    @GetMapping(value = "/total/{itemId}")
    public AjaxResult calculateTotalCost(@PathVariable Long itemId) {
        Map<String, Object> result = baseBomCostService.calculateTotalCost(itemId);
        return AjaxResult.success(result);
    }

    /**
     * 查询 BOM 成本明细列表
     */
    @ApiOperation("查询 BOM 成本明细列表")
    @GetMapping(value = "/detail/{bomId}")
    public TableDataInfo detail(@PathVariable Long bomId) {
        startPage();
        List<BaseBomCost> list = baseBomCostService.selectBomCostDetail(bomId);
        return getDataTable(list);
    }

    /**
     * 新增 BOM 成本
     */
    @ApiOperation("新增 BOM 成本")
    @PostMapping
    public AjaxResult add(@RequestBody BaseBomCost baseBomCost) {
        return toAjax(baseBomCostService.insertBomCost(baseBomCost));
    }

    /**
     * 修改 BOM 成本
     */
    @ApiOperation("修改 BOM 成本")
    @PutMapping
    public AjaxResult edit(@RequestBody BaseBomCost baseBomCost) {
        return toAjax(baseBomCostService.updateBomCost(baseBomCost));
    }
}
