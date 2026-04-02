package com.base.modules.wms.mes.controller;

import com.base.common.api.vo.Result;
import com.base.modules.wms.mes.entity.MesProcessRoute;
import com.base.modules.wms.mes.service.IMesProcessRouteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description: MES 工艺路线控制器
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Api(tags = "MES 工艺路线管理")
@RestController
@RequestMapping("/wms/mes/processRoute")
public class MesProcessRouteController {

    @Autowired
    private IMesProcessRouteService processRouteService;

    /**
     * 分页列表查询
     */
    @ApiOperation(value = "工艺路线分页列表", notes = "工艺路线分页列表")
    @GetMapping(value = "/list")
    public Object list(MesProcessRoute processRoute,
                                               @RequestParam(defaultValue = "1") Integer pageNo,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        // TODO: 实现分页查询逻辑
        return Result.ok(null);
    }

    /**
     * 根据 ID 查询
     */
    @ApiOperation(value = "根据 ID 查询", notes = "根据 ID 查询")
    @GetMapping(value = "/queryById")
    public Object queryById(@RequestParam(name = "id") String id) {
        MesProcessRoute processRoute = processRouteService.getById(id);
        if (processRoute == null) {
            return Result.error("未找到对应数据");
        }
        return Result.ok(String.valueOf(processRoute));
    }

    /**
     * 添加
     */
    @ApiOperation(value = "添加工艺路线", notes = "添加工艺路线")
    @PostMapping(value = "/add")
    public Object add(@RequestBody MesProcessRoute processRoute) {
        processRouteService.save(processRoute);
        return Result.ok("添加成功！");
    }

    /**
     * 编辑
     */
    @ApiOperation(value = "编辑工艺路线", notes = "编辑工艺路线")
    @PutMapping(value = "/edit")
    public Object edit(@RequestBody MesProcessRoute processRoute) {
        processRouteService.updateById(processRoute);
        return Result.ok("编辑成功！");
    }

    /**
     * 删除
     */
    @ApiOperation(value = "删除工艺路线", notes = "删除工艺路线")
    @DeleteMapping(value = "/delete")
    public Object delete(@RequestParam(name = "id") String id) {
        processRouteService.removeById(id);
        return Result.ok("删除成功!");
    }

    /**
     * 批量删除
     */
    @ApiOperation(value = "批量删除工艺路线", notes = "批量删除工艺路线")
    @DeleteMapping(value = "/deleteBatch")
    public Object deleteBatch(@RequestParam(name = "ids") String ids) {
        List<String> idList = java.util.Arrays.asList(ids.split(","));
        processRouteService.removeByIds(idList);
        return Result.ok("批量删除成功!");
    }

    /**
     * 发布工艺路线
     */
    @ApiOperation(value = "发布工艺路线", notes = "发布工艺路线")
    @PostMapping(value = "/publish")
    public Object publish(@RequestParam(name = "routeCode") String routeCode) {
        boolean success = processRouteService.publish(routeCode);
        if (success) {
            return Result.ok("发布成功！");
        } else {
            return Result.error("发布失败！");
        }
    }

    /**
     * 停用工艺路线
     */
    @ApiOperation(value = "停用工艺路线", notes = "停用工艺路线")
    @PostMapping(value = "/disable")
    public Object disable(@RequestParam(name = "routeCode") String routeCode) {
        boolean success = processRouteService.disable(routeCode);
        if (success) {
            return Result.ok("停用成功！");
        } else {
            return Result.error("停用失败！");
        }
    }

    /**
     * 复制工艺路线
     */
    @ApiOperation(value = "复制工艺路线", notes = "复制工艺路线")
    @PostMapping(value = "/copy")
    public Object copy(@RequestParam(name = "sourceRouteCode") String sourceRouteCode,
                               @RequestParam(name = "newRouteCode") String newRouteCode) {
        String newId = processRouteService.copyRoute(sourceRouteCode, newRouteCode);
        if (newId != null) {
            return Result.ok("复制成功！新 ID: " + newId);
        } else {
            return Result.error("复制失败！");
        }
    }
}
