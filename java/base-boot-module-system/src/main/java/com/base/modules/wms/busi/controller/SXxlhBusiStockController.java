package com.base.modules.wms.busi.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.SXBusiStock;
import com.base.modules.wms.busi.entity.SxBusistockxlh;
import com.base.modules.wms.busi.service.ISXBusiStockService;
import com.base.modules.wms.busi.service.ISxxhBusistockService;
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
import java.util.Optional;

/**
 * @Description: SX库存表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "SX序列号库存表")
@RestController
@RequestMapping("/busi/sxxlhBusiStock")
@Slf4j
public class SXxlhBusiStockController extends BaseController<SxBusistockxlh, ISxxhBusistockService> {

    @Autowired
    private ISxxhBusistockService iSxxhBusistockService;

    /**
     * 分页列表查询
     *
     * @param
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表-分页列表查询")
    @ApiOperation(value = "库存表-分页列表查询", notes = "库存表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(SxBusistockxlh sxBusistockxlh,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        String query02 = sxBusistockxlh.getQuery02();
        String[] split = null;
        if (StringUtils.isNotEmpty(query02)){
            if (query02.contains(",")){
                split = query02.split(",");
                sxBusistockxlh.setQuery02(null);
            }
        }
        QueryWrapper<SxBusistockxlh> queryWrapper = QueryGenerator.initQueryWrapper(sxBusistockxlh, req.getParameterMap());
        Page<SxBusistockxlh> page = new Page<SxBusistockxlh>(pageNo, pageSize);
        if (Optional.ofNullable(split).isPresent()){
            queryWrapper.lambda().in(SxBusistockxlh::getQuery02, Arrays.asList(split));
        }
        IPage<SxBusistockxlh> pageList = iSxxhBusistockService.page(page, queryWrapper);
        return Result.OK(pageList);
    }



    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SxBusistockxlh sxBusistockxlh) {
        String materialCode= sxBusistockxlh.getQuery06();
        sxBusistockxlh.setQuery06("");
        // Step.1 组装查询条件查询数据
        QueryWrapper<SxBusistockxlh> queryWrapper = QueryGenerator.initQueryWrapper(sxBusistockxlh, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotEmpty(materialCode)){
            materialCode = materialCode.replace("*","");
            if (materialCode.contains(",")){
                String[] split = materialCode.split(",");
                queryWrapper.in("material_code",split);
            }else {
                queryWrapper.eq("material_code",materialCode);
            }
        }
        //Step.2 获取导出数据
        List<SxBusistockxlh> queryList = iSxxhBusistockService.list(queryWrapper);
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "序列号库存");
        mv.addObject(NormalExcelConstants.CLASS, SxBusistockxlh.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("序列号库存", "导出人:" + sysUser.getRealname(), "箱码库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, queryList);
        return mv;
    }

}
