package com.base.modules.wms.config.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.config.entity.ComconfWfFaq;
import com.base.modules.wms.config.service.IComconfWfFaqService;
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
 * @Description: 常见问题 FAQ
 * @Author: base-boot
 * @Date:   2026-03-31
 * @Version: V1.0
 */
@Api(tags = "常见问题 FAQ")
@RestController
@RequestMapping("/wmsConfig/comconfWfFaq")
@Slf4j
public class ComconfWfFaqController extends BaseController<ComconfWfFaq, IComconfWfFaqService> {

    @Autowired
    private IComconfWfFaqService comconfWfFaqService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "常见问题 FAQ - 分页列表查询")
    @ApiOperation(value = "常见问题 FAQ - 分页列表查询", notes = "常见问题 FAQ - 分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(ComconfWfFaq comconfWfFaq,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<ComconfWfFaq> queryWrapper = QueryGenerator.initQueryWrapper(comconfWfFaq, req.getParameterMap());
        queryWrapper.orderByDesc("sort_order"); // 按排序降序
        Page<ComconfWfFaq> page = new Page<>(pageNo, pageSize);
        IPage<ComconfWfFaq> pageList = comconfWfFaqService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     */
    @AutoLog(value = "常见问题 FAQ - 添加")
    @ApiOperation(value = "常见问题 FAQ - 添加", notes = "常见问题 FAQ - 添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody ComconfWfFaq comconfWfFaq) {
        comconfWfFaqService.save(comconfWfFaq);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "常见问题 FAQ - 编辑")
    @ApiOperation(value = "常见问题 FAQ - 编辑", notes = "常见问题 FAQ - 编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody ComconfWfFaq comconfWfFaq) {
        comconfWfFaqService.updateById(comconfWfFaq);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过 id 删除
     */
    @AutoLog(value = "常见问题 FAQ - 通过 id 删除")
    @ApiOperation(value = "常见问题 FAQ - 通过 id 删除", notes = "常见问题 FAQ - 通过 id 删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        comconfWfFaqService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "常见问题 FAQ - 批量删除")
    @ApiOperation(value = "常见问题 FAQ - 批量删除", notes = "常见问题 FAQ - 批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.comconfWfFaqService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过 id 查询
     */
    @AutoLog(value = "常见问题 FAQ - 通过 id 查询")
    @ApiOperation(value = "常见问题 FAQ - 通过 id 查询", notes = "常见问题 FAQ - 通过 id 查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        ComconfWfFaq comconfWfFaq = comconfWfFaqService.getById(id);
        if (comconfWfFaq == null) {
            return Result.error("未找到对应数据");
        }
        // 增加浏览次数
        comconfWfFaq.setViewCount(comconfWfFaq.getViewCount() + 1);
        comconfWfFaqService.updateById(comconfWfFaq);
        return Result.OK(comconfWfFaq);
    }

    /**
     * 按模块编码查询 FAQ
     */
    @AutoLog(value = "常见问题 FAQ - 按模块查询")
    @ApiOperation(value = "常见问题 FAQ - 按模块查询", notes = "根据模块编码查询对应的 FAQ 配置")
    @GetMapping(value = "/queryByModule")
    public Result<?> queryByModule(
            @RequestParam(name = "moduleCode", required = true) String moduleCode,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "isHot", required = false) String isHot) {
        
        try {
            QueryWrapper<ComconfWfFaq> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("module_code", moduleCode);
            queryWrapper.eq("is_del", "0");
            queryWrapper.orderByDesc("sort_order"); // 按排序降序
            
            // 可选条件
            if (category != null && !category.isEmpty()) {
                queryWrapper.eq("category", category);
            }
            
            if ("1".equals(isHot)) {
                queryWrapper.eq("is_hot", "1"); // 只查询热门
            }
            
            List<ComconfWfFaq> list = comconfWfFaqService.list(queryWrapper);
            
            if (list.isEmpty()) {
                Map<String, Object> emptyResult = new HashMap<>();
                emptyResult.put("moduleCode", moduleCode);
                emptyResult.put("configured", false);
                emptyResult.put("message", "该模块暂未配置 FAQ");
                return Result.OK(emptyResult);
            }
            
            // 增加每条 FAQ 的浏览次数
            for (ComconfWfFaq faq : list) {
                faq.setViewCount(faq.getViewCount() + 1);
            }
            comconfWfFaqService.updateBatchById(list);
            
            log.info("查询 FAQ 成功 - 模块:{}, 记录数:{}", moduleCode, list.size());
            return Result.OK(list);
            
        } catch (Exception e) {
            log.error("查询 FAQ 失败 - 模块:" + moduleCode, e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 搜索 FAQ（支持问题关键字）
     */
    @AutoLog(value = "常见问题 FAQ - 搜索")
    @ApiOperation(value = "常见问题 FAQ - 搜索", notes = "根据关键字搜索 FAQ")
    @GetMapping(value = "/search")
    public Result<?> search(
            @RequestParam(name = "keyword", required = true) String keyword,
            @RequestParam(name = "moduleCode", required = false) String moduleCode) {
        
        try {
            QueryWrapper<ComconfWfFaq> queryWrapper = new QueryWrapper<>();
            queryWrapper.and(wrapper -> 
                wrapper.like("question", keyword).or().like("answer", keyword)
            );
            queryWrapper.eq("is_del", "0");
            
            if (moduleCode != null && !moduleCode.isEmpty()) {
                queryWrapper.eq("module_code", moduleCode);
            }
            
            queryWrapper.orderByDesc("view_count"); // 按浏览量降序
            
            List<ComconfWfFaq> list = comconfWfFaqService.list(queryWrapper);
            log.info("搜索 FAQ 成功 - 关键字:{}, 记录数:{}", keyword, list.size());
            return Result.OK(list);
            
        } catch (Exception e) {
            log.error("搜索 FAQ 失败 - 关键字:" + keyword, e);
            return Result.error("搜索失败：" + e.getMessage());
        }
    }

    /**
     * 导出 excel
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ComconfWfFaq comconfWfFaq) {
        return super.exportXls(request, comconfWfFaq, ComconfWfFaq.class, "常见问题 FAQ");
    }

    /**
     * 通过 excel 导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ComconfWfFaq.class);
    }
}
