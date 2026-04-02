package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.VLwDhgz;
import com.base.modules.wms.busi.entity.VLwHzcx;
import com.base.modules.wms.busi.service.IVLwDhgzService;
import com.base.modules.wms.busi.service.IVLwHzcxService;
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
import java.util.List;

@Api(tags="到货跟踪")
@RestController
@RequestMapping("/busi/vLDhgz")
@Slf4j
public class VLwDhgzController  extends BaseController<VLwDhgz, IVLwDhgzService> {

    @Autowired
    private IVLwDhgzService lwDhgzService;

    /**
     * 分页列表查询
     *
     * @param vLwDhgz
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "明细库存-分页列表查询")
    @ApiOperation(value="明细库存-分页列表查询", notes="明细库存-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(VLwDhgz vLwDhgz,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<VLwDhgz> queryWrapper = QueryGenerator.initQueryWrapper(vLwDhgz, req.getParameterMap());
        Page<VLwDhgz> page = new Page<VLwDhgz>(pageNo, pageSize);
        IPage<VLwDhgz> pageList = lwDhgzService.page(page, queryWrapper);
        return Result.OK(pageList);
    }



    /**
     * 导出excel
     *
     * @param request
     * @param vLwDhgz
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, VLwDhgz vLwDhgz) {
        String materialCode= vLwDhgz.getMaterialCode();
        vLwDhgz.setMaterialCode("");
        // Step.1 组装查询条件查询数据
        QueryWrapper<VLwDhgz> queryWrapper = QueryGenerator.initQueryWrapper(vLwDhgz, request.getParameterMap());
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
        List<VLwDhgz> queryList = lwDhgzService.list(queryWrapper);
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "到货跟踪");
        mv.addObject(NormalExcelConstants.CLASS, VLwDhgz.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("到货跟踪", "导出人:" + sysUser.getRealname(), "箱码库存"));
        mv.addObject(NormalExcelConstants.DATA_LIST, queryList);
        return mv;
    }


}
