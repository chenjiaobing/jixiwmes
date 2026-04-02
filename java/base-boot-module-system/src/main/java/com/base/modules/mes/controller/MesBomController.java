package com.base.modules.mes.controller;

import com.base.modules.mes.domain.MesBomRelation;
import com.base.modules.mes.service.IMesBomService;
import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品 BOM 关系 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Api(tags = "产品 BOM 管理")
@RestController("mesMesBomController")
@RequestMapping("/mes/md/bom")
public class MesBomController extends BaseController {

    @Autowired
    private IMesBomService mesBomService;

    /**
     * 查询产品 BOM 关系列表
     */
    @ApiOperation("查询产品 BOM 关系列表")
    @GetMapping("/list")
    public TableDataInfo list(MesBomRelation baseBom) {
        startPage();
        List<MesBomRelation> list = mesBomService.selectMesBomRelationList(baseBom);
        return getDataTable(list);
    }

    /**
     * 获取产品 BOM 关系详细信息
     */
    @ApiOperation("获取产品 BOM 关系详细信息")
    @GetMapping(value = "/{bomId}")
    public AjaxResult getInfo(@PathVariable("bomId") Long bomId) {
        return AjaxResult.success(mesBomService.selectMesBomRelationByBomId(bomId));
    }

    /**
     * 新增产品 BOM 关系
     */
    @ApiOperation("新增产品 BOM 关系")
    @PostMapping
    public AjaxResult add(@RequestBody MesBomRelation mesBomRelation) {
        // 检查是否自身
        if (mesBomRelation.getItemId().equals(mesBomRelation.getBomItemId())) {
            return AjaxResult.error("产品不能作为自身的 BOM 物料！");
        }
        return mesBomService.insertMesBomRelation(mesBomRelation);
    }

    /**
     * 修改产品 BOM 关系
     */
    @ApiOperation("修改产品 BOM 关系")
    @PutMapping
    public AjaxResult edit(@RequestBody MesBomRelation mesBomRelation) {
        return toAjax(mesBomService.updateMesBomRelation(mesBomRelation));
    }

    /**
     * 删除产品 BOM 关系
     */
    @ApiOperation("删除产品 BOM 关系")
    @DeleteMapping("/{bomIds}")
    public AjaxResult remove(@PathVariable Long[] bomIds) {
        return toAjax(mesBomService.deleteMesBomRelationByBomIds(bomIds));
    }
}
