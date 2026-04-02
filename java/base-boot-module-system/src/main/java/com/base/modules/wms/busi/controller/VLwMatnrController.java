package com.base.modules.wms.busi.controller;

import java.util.List;
import javax.servlet.http.HttpServletRequest;

import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.wms.busi.entity.VLwMatnr;
import com.base.modules.wms.busi.service.IVLwMatnrService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 物料库存
 * @Author: base-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Api(tags="物料库存")
@RestController
@RequestMapping("/busi/vLwMatnr")
@Slf4j
public class VLwMatnrController extends BaseController<VLwMatnr, IVLwMatnrService> {
	@Autowired
	private IVLwMatnrService vLwMatnrService;

	/**
	 * 分页列表查询
	 *
	 * @param vLwMatnr
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "物料库存-分页列表查询")
	@ApiOperation(value="物料库存-分页列表查询", notes="物料库存-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(VLwMatnr vLwMatnr,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		String materialCode= vLwMatnr.getMaterialCode();
		vLwMatnr.setMaterialCode("");
		QueryWrapper<VLwMatnr> queryWrapper = QueryGenerator.initQueryWrapper(vLwMatnr, req.getParameterMap());
		Page<VLwMatnr> page = new Page<VLwMatnr>(pageNo, pageSize);
		if (StringUtils.isNotEmpty(materialCode)){
			materialCode = materialCode.replace("*","");
			if (materialCode.contains(",")){
				String[] split = materialCode.split(",");
				queryWrapper.in("material_code",split);
			}else {
				queryWrapper.eq("material_code",materialCode);
			}
		}
		IPage<VLwMatnr> pageList = vLwMatnrService.page(page, queryWrapper);
		return Result.OK(pageList);
	}



    /**
    * 导出excel
    *
    * @param request
    * @param vLwMatnr
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, VLwMatnr vLwMatnr) {
		// Step.1 组装查询条件查询数据
		String materialCode= vLwMatnr.getMaterialCode();
		vLwMatnr.setMaterialCode("");
		QueryWrapper<VLwMatnr> queryWrapper = QueryGenerator.initQueryWrapper(vLwMatnr, request.getParameterMap());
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
 		List<VLwMatnr> queryList = vLwMatnrService.list(queryWrapper);



		// Step.4 AutoPoi 导出Excel
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		mv.addObject(NormalExcelConstants.FILE_NAME, "物料库存");
		mv.addObject(NormalExcelConstants.CLASS, VLwMatnr.class);
		mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("物料库存", "导出人:" + sysUser.getRealname(), "物料库存"));
		mv.addObject(NormalExcelConstants.DATA_LIST, queryList);
		return mv;    }



}
