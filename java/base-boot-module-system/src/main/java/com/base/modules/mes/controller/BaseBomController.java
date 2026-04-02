package com.base.modules.mes.controller;

import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.modules.mes.domain.BaseBom;
import com.base.modules.mes.service.IBaseBomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品 BOM 关系 Controller (统一版本)
 * 集成原有 MES 功能和 WMS 功能
 * 
 * @author base-team
 * @date 2026-04-01
 */
@Api(tags = "BOM 管理系统")
@RestController("baseBomController")
@RequestMapping("/base/bom")
public class BaseBomController extends BaseController {

    @Autowired
    private IBaseBomService baseBomService;

    // ==================== 基础 CRUD 操作 ====================

    /**
     * 查询 BOM 列表
     */
    @ApiOperation("查询 BOM 列表")
    @GetMapping("/list")
    public TableDataInfo list(BaseBom baseBom) {
        startPage();
        List<BaseBom> list = baseBomService.selectBaseBomList(baseBom);
        return getDataTable(list);
    }

    /**
     * 获取 BOM 详细信息
     */
    @ApiOperation("获取 BOM 详细信息")
    @GetMapping(value = "/{bomId}")
    public AjaxResult getInfo(@PathVariable("bomId") Long bomId) {
        return AjaxResult.success(baseBomService.selectBaseBomByBomId(bomId));
    }

    /**
     * 新增 BOM
     */
    @ApiOperation("新增 BOM")
    @PostMapping
    public AjaxResult add(@RequestBody BaseBom baseBom) {
        // 检查是否自环
        if (baseBom.getItemId().equals(baseBom.getBomItemId())) {
            return AjaxResult.error("产品不能作为自身的 BOM 物料！");
        }
        return baseBomService.insertBaseBom(baseBom);
    }

    /**
     * 修改 BOM
     */
    @ApiOperation("修改 BOM")
    @PutMapping
    public AjaxResult edit(@RequestBody BaseBom baseBom) {
        return toAjax(baseBomService.updateBaseBom(baseBom));
    }

    /**
     * 删除 BOM
     */
    @ApiOperation("删除 BOM")
    @DeleteMapping("/{bomIds}")
    public AjaxResult remove(@PathVariable Long[] bomIds) {
        return toAjax(baseBomService.deleteBaseBomByBomIds(bomIds));
    }

    // ==================== 销售计划驱动 API ====================

    /**
     * 根据产品编码获取 BOM
     */
    @ApiOperation("根据产品编码获取 BOM")
    @GetMapping("/getBomByProductCode")
    public AjaxResult getBomByProductCode(@RequestParam String productCode) {
        List<BaseBom> bomList = baseBomService.getBomByProductCode(productCode);
        return AjaxResult.success(bomList);
    }

    /**
     * 计算物料需求 (递归展开 BOM)
     */
    @ApiOperation("计算物料需求 (递归展开 BOM)")
    @GetMapping("/calculateMaterialRequirement")
    public AjaxResult calculateMaterialRequirement(
            @RequestParam String productCode,
            @RequestParam Integer quantity) {
        List<BaseBom> requirementList = baseBomService.calculateMaterialRequirement(productCode, quantity);
        return AjaxResult.success(requirementList);
    }
}
