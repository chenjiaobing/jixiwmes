package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstantLW;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.ISxBusiYckXlhService;
import com.base.modules.wms.busi.service.ISxpmzChztsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 加工主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "产业出荷状态报表")
@RestController
@RequestMapping("/busi/SxYckXlh")
@Slf4j
public class SxBusiYckXlhController {


    @Autowired
    ISxBusiYckXlhService iSxBusiYckXlhService;


    @AutoLog(value = "明细库存-分页列表查询")
    @ApiOperation(value = "明细库存-分页列表查询", notes = "明细库存-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(SXBusiYckXlh sxBusiYckXlh,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<SXBusiYckXlh> queryWrapper = QueryGenerator.initQueryWrapper(sxBusiYckXlh, req.getParameterMap());
        Page<SXBusiYckXlh> page = new Page<SXBusiYckXlh>(pageNo, pageSize);
        IPage<SXBusiYckXlh> pageList = iSxBusiYckXlhService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SXBusiYckXlh sxBusiYckXlh) {
        // Step.1 组装查询条件查询数据
//        QueryWrapper<SXBusiYckXlh> queryWrapper = QueryGenerator.initQueryWrapper(sxBusiYckXlh, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        QueryWrapper<SXBusiYckXlh> queryWrapper = QueryGenerator.initQueryWrapper(sxBusiYckXlh, request.getParameterMap());
        //Step.2 获取导出数据
        List<SXBusiYckXlh> queryList = iSxBusiYckXlhService.list(queryWrapper);
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "已出库序列号");
        mv.addObject(NormalExcelConstants.CLASS, SXBusiYckXlh.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("已出库序列号", "导出人:" + sysUser.getRealname(), "已出库序列号"));
        mv.addObject(NormalExcelConstants.DATA_LIST, queryList);
        return mv;
    }
}
