package com.base.modules.wms.mes.controller;

import com.base.common.api.vo.Result;
import com.base.modules.wms.mes.entity.MesInspectionItem;
import com.base.modules.wms.mes.service.IMesInspectionItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: MES 检验项目控制器
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Api(tags = "MES 检验项目管理")
@RestController
@RequestMapping("/wms/mes/inspectionItem")
public class MesInspectionItemController {

    @Autowired
    private IMesInspectionItemService inspectionItemService;

    /**
     * 分页列表查询
     */
    @ApiOperation(value = "检验项目分页列表", notes = "检验项目分页列表")
    @GetMapping(value = "/list")
    public Object list(MesInspectionItem inspectionItem,
                                                 @RequestParam(defaultValue = "1") Integer pageNo,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        // TODO: 实现分页查询逻辑
        List<MesInspectionItem> emptyList = new ArrayList<>();
        return Result.ok(String.valueOf(emptyList));
    }

    /**
     * 根据 ID 查询
     */
    @ApiOperation(value = "根据 ID 查询", notes = "根据 ID 查询")
    @GetMapping(value = "/queryById")
    public Object queryById(@RequestParam(name = "id") String id) {
        MesInspectionItem inspectionItem = inspectionItemService.getById(id);
        if (inspectionItem == null) {
            return Result.error("未找到对应数据");
        }
        return Result.ok(String.valueOf(inspectionItem));
    }

    /**
     * 添加
     */
    @ApiOperation(value = "添加检验项目", notes = "添加检验项目")
    @PostMapping(value = "/add")
    public Object add(@RequestBody MesInspectionItem inspectionItem) {
        inspectionItemService.save(inspectionItem);
        return Result.ok("添加成功！");
    }

    /**
     * 编辑
     */
    @ApiOperation(value = "编辑检验项目", notes = "编辑检验项目")
    @PutMapping(value = "/edit")
    public Object edit(@RequestBody MesInspectionItem inspectionItem) {
        inspectionItemService.updateById(inspectionItem);
        return Result.ok("编辑成功！");
    }

    /**
     * 删除
     */
    @ApiOperation(value = "删除检验项目", notes = "删除检验项目")
    @DeleteMapping(value = "/delete")
    public Object delete(@RequestParam(name = "id") String id) {
        inspectionItemService.removeById(id);
        return Result.ok("删除成功!");
    }

    /**
     * 批量删除
     */
    @ApiOperation(value = "批量删除检验项目", notes = "批量删除检验项目")
    @DeleteMapping(value = "/deleteBatch")
    public Object deleteBatch(@RequestParam(name = "ids") String ids) {
        List<String> idList = java.util.Arrays.asList(ids.split(","));
        inspectionItemService.removeByIds(idList);
        return Result.ok("批量删除成功!");
    }

    /**
     * 质量判定
     */
    @ApiOperation(value = "质量判定", notes = "质量判定")
    @PostMapping(value = "/judge")
    public Object judge(
            @RequestParam(name = "itemCode") String itemCode,
            @RequestParam(name = "actualValue") String actualValue) {
        
        boolean pass = inspectionItemService.judgePass(itemCode, actualValue);
        return Result.ok(String.valueOf(pass));
    }

    /**
     * 获取检验标准
     */
    @ApiOperation(value = "获取检验标准", notes = "获取检验标准")
    @GetMapping(value = "/standard/{itemCode}")
    public Object getStandard(
            @PathVariable String itemCode) {
        
        IMesInspectionItemService.InspectionStandard standard = 
            inspectionItemService.getStandard(itemCode);
        
        if (standard != null) {
            return Result.ok(String.valueOf(standard));
        } else {
            return Result.error("未找到检验标准");
        }
    }
}
