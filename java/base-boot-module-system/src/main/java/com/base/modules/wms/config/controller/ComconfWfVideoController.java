package com.base.modules.wms.config.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.config.entity.ComconfWfVideo;
import com.base.modules.wms.config.service.IComconfWfVideoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 操作视频指引
 * @Author: base-boot
 * @Date:   2026-03-31
 * @Version: V1.0
 */
@Api(tags = "操作视频指引")
@RestController
@RequestMapping("/wmsConfig/comconfWfVideo")
@Slf4j
public class ComconfWfVideoController extends BaseController<ComconfWfVideo, IComconfWfVideoService> {

    @Autowired
    private IComconfWfVideoService comconfWfVideoService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "操作视频指引 - 分页列表查询")
    @ApiOperation(value = "操作视频指引 - 分页列表查询", notes = "操作视频指引 - 分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(ComconfWfVideo comconfWfVideo,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<ComconfWfVideo> queryWrapper = QueryGenerator.initQueryWrapper(comconfWfVideo, req.getParameterMap());
        Page<ComconfWfVideo> page = new Page<>(pageNo, pageSize);
        IPage<ComconfWfVideo> pageList = comconfWfVideoService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     */
    @AutoLog(value = "操作视频指引 - 添加")
    @ApiOperation(value = "操作视频指引 - 添加", notes = "操作视频指引 - 添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody ComconfWfVideo comconfWfVideo) {
        comconfWfVideoService.save(comconfWfVideo);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "操作视频指引 - 编辑")
    @ApiOperation(value = "操作视频指引 - 编辑", notes = "操作视频指引 - 编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody ComconfWfVideo comconfWfVideo) {
        comconfWfVideoService.updateById(comconfWfVideo);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过 id 删除
     */
    @AutoLog(value = "操作视频指引 - 通过 id 删除")
    @ApiOperation(value = "操作视频指引 - 通过 id 删除", notes = "操作视频指引 - 通过 id 删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        comconfWfVideoService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "操作视频指引 - 批量删除")
    @ApiOperation(value = "操作视频指引 - 批量删除", notes = "操作视频指引 - 批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.comconfWfVideoService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过 id 查询
     */
    @AutoLog(value = "操作视频指引 - 通过 id 查询")
    @ApiOperation(value = "操作视频指引 - 通过 id 查询", notes = "操作视频指引 - 通过 id 查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        ComconfWfVideo comconfWfVideo = comconfWfVideoService.getById(id);
        if (comconfWfVideo == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(comconfWfVideo);
    }

    /**
     * 按模块编码查询视频指引
     */
    @AutoLog(value = "操作视频指引 - 按模块查询")
    @ApiOperation(value = "操作视频指引 - 按模块查询", notes = "根据模块编码查询对应的视频指引配置")
    @GetMapping(value = "/queryByModule")
    public Result<?> queryByModule(
            @RequestParam(name = "moduleCode", required = true) String moduleCode,
            @RequestParam(name = "role", required = false) String role,
            @RequestParam(name = "type", required = false) String type) {
        
        try {
            QueryWrapper<ComconfWfVideo> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("module_code", moduleCode);
            queryWrapper.eq("is_del", "0");
            
            // 可选条件
            if (role != null && !role.isEmpty()) {
                queryWrapper.and(wrapper -> 
                    wrapper.eq("role", role).or().isNull("role").or().eq("role", "")
                );
            }
            
            if (type != null && !type.isEmpty()) {
                queryWrapper.and(wrapper -> 
                    wrapper.eq("type", type).or().isNull("type").or().eq("type", "")
                );
            }
            
            // 按播放次数降序，取第一条（最热门的）
            queryWrapper.orderByDesc("play_count");
            
            List<ComconfWfVideo> list = comconfWfVideoService.list(queryWrapper);
            
            if (list.isEmpty()) {
                Map<String, Object> emptyResult = new HashMap<>();
                emptyResult.put("moduleCode", moduleCode);
                emptyResult.put("configured", false);
                emptyResult.put("message", "该模块暂未配置视频指引");
                return Result.OK(emptyResult);
            }
            
            // 增加播放次数
            ComconfWfVideo video = list.get(0);
            video.setPlayCount(video.getPlayCount() + 1);
            comconfWfVideoService.updateById(video);
            
            // 返回第一条配置
            Map<String, Object> result = new HashMap<>();
            result.put("moduleCode", video.getModuleCode());
            result.put("moduleName", video.getModuleName());
            result.put("videoUrl", video.getVideoUrl());
            result.put("coverImage", video.getCoverImage());
            result.put("duration", video.getDuration());
            result.put("fileSize", video.getFileSize());
            result.put("remark", video.getRemark());
            result.put("configured", true);
            
            log.info("查询视频指引成功 - 模块:{}, 播放次数:{}", moduleCode, video.getPlayCount());
            return Result.OK(result);
            
        } catch (Exception e) {
            log.error("查询视频指引失败 - 模块:" + moduleCode, e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 导出 excel
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ComconfWfVideo comconfWfVideo) {
        return super.exportXls(request, comconfWfVideo, ComconfWfVideo.class, "操作视频指引");
    }

    /**
     * 通过 excel 导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ComconfWfVideo.class);
    }
}
