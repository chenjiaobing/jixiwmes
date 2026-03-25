package com.base.modules.jeewl.controller;

import java.util.Arrays;
import java.util.Date;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.date.DateUtil;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.apache.commons.lang3.StringUtils;
import com.base.modules.jeewl.entity.WlCus;
import com.base.modules.jeewl.service.IWlCusService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

/**
 * @Description: 客户表
 * @Author: base-boot
 * @Date: 2022-03-15
 * @Version: V1.0
 */
@Api(tags = "客户表")
@RestController
@RequestMapping("/jeewl/wlCus")
@Slf4j
public class WlCusController extends BaseController<WlCus, IWlCusService> {
    @Autowired
    private IWlCusService wlCusService;

    /**
     * 分页列表查询
     *
     * @param wlCus
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "客户表-分页列表查询")
    @ApiOperation(value = "客户表-分页列表查询", notes = "客户表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(WlCus wlCus,
                                   @RequestParam(name = "date", required = false) String date,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<WlCus> queryWrapper = QueryGenerator.initQueryWrapper(wlCus, req.getParameterMap());
        Page<WlCus> page = new Page<WlCus>(pageNo, pageSize);

        if (StringUtils.isNotEmpty(date) && !",".equals(date)) {
            String beginDates = date.split(",")[0];
            String endDates = date.split(",")[1];
            Date beginDate = DateUtil.parse(beginDates, "yyyy-MM-dd");
            Date endDate = DateUtil.parse(endDates, "yyyy-MM-dd");
            queryWrapper.lt("create_time", endDate);
            queryWrapper.gt("create_time", beginDate);
        }
        queryWrapper.orderByDesc("create_time");
        IPage<WlCus> pageList = wlCusService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param wlCus
     * @return
     */
    @AutoLog(value = "客户表-添加")
    @ApiOperation(value = "客户表-添加", notes = "客户表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody WlCus wlCus) {
        wlCusService.saveWlCus(wlCus);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param wlCus
     * @return
     */
    @AutoLog(value = "客户表-编辑")
    @ApiOperation(value = "客户表-编辑", notes = "客户表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody WlCus wlCus) {
        wlCusService.updateById(wlCus);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "客户表-通过id删除")
    @ApiOperation(value = "客户表-通过id删除", notes = "客户表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        wlCusService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "客户表-批量删除")
    @ApiOperation(value = "客户表-批量删除", notes = "客户表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.wlCusService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "客户表-通过id查询")
    @ApiOperation(value = "客户表-通过id查询", notes = "客户表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        WlCus wlCus = wlCusService.getById(id);
        if (wlCus == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(wlCus);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param wlCus
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, WlCus wlCus) {
        return super.exportXls(request, wlCus, WlCus.class, "客户表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, WlCus.class);
    }

}
