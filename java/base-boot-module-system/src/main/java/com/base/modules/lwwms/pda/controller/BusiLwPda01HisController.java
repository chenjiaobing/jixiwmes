package com.base.modules.lwwms.pda.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.oConvertUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.lwwms.pda.entity.BusiLwPda01His;
import com.base.modules.lwwms.pda.service.IBusiLwPda01HisService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: busi_lw_pda01_his
 * @Author: base-boot
 * @Date:   2023-06-09
 * @Version: V1.0
 */
@Api(tags="busi_lw_pda01_his")
@RestController
@RequestMapping("/pda/busiLwPda01His")
@Slf4j
public class BusiLwPda01HisController extends BaseController<BusiLwPda01His, IBusiLwPda01HisService> {
	@Autowired
	private IBusiLwPda01HisService busiLwPda01HisService;

	/**
	 * 分页列表查询
	 *
	 * @param busiLwPda01His
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01_his-分页列表查询")
	@ApiOperation(value="busi_lw_pda01_his-分页列表查询", notes="busi_lw_pda01_his-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiLwPda01His busiLwPda01His,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiLwPda01His> queryWrapper = QueryGenerator.initQueryWrapper(busiLwPda01His, req.getParameterMap());
		Page<BusiLwPda01His> page = new Page<BusiLwPda01His>(pageNo, pageSize);
		IPage<BusiLwPda01His> pageList = busiLwPda01HisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiLwPda01His
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01_his-添加")
	@ApiOperation(value="busi_lw_pda01_his-添加", notes="busi_lw_pda01_his-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiLwPda01His busiLwPda01His) {
		busiLwPda01HisService.save(busiLwPda01His);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiLwPda01His
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01_his-编辑")
	@ApiOperation(value="busi_lw_pda01_his-编辑", notes="busi_lw_pda01_his-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiLwPda01His busiLwPda01His) {
		busiLwPda01HisService.updateById(busiLwPda01His);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01_his-通过id删除")
	@ApiOperation(value="busi_lw_pda01_his-通过id删除", notes="busi_lw_pda01_his-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiLwPda01HisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01_his-批量删除")
	@ApiOperation(value="busi_lw_pda01_his-批量删除", notes="busi_lw_pda01_his-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiLwPda01HisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01_his-通过id查询")
	@ApiOperation(value="busi_lw_pda01_his-通过id查询", notes="busi_lw_pda01_his-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiLwPda01His busiLwPda01His = busiLwPda01HisService.getById(id);
		if(busiLwPda01His==null) {
			return Result.error("C019(01):未找到对应数据");
		}
		return Result.OK(busiLwPda01His);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiLwPda01His
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiLwPda01His busiLwPda01His) {
		// Step.1 组装查询条件
		QueryWrapper<BusiLwPda01His> queryWrapper = QueryGenerator.initQueryWrapper(busiLwPda01His, request.getParameterMap());
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		List<BusiLwPda01His> queryList = busiLwPda01HisService.list(queryWrapper);
		String selections=request.getParameter("selections");
		List<BusiLwPda01His> busiTaskPandianHisList = new ArrayList<BusiLwPda01His>();
		if (oConvertUtils.isEmpty(selections)) {
			busiTaskPandianHisList = queryList;
		} else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			busiTaskPandianHisList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}

		ExportParams exportParams = new ExportParams("扫描历史记录", "导出人:" + sysUser.getRealname(), "扫描历史记录");
		exportParams.setType(ExcelType.XSSF);
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		mv.addObject(NormalExcelConstants.FILE_NAME, "扫描历史记录");
		mv.addObject(NormalExcelConstants.CLASS, BusiLwPda01His.class);
		mv.addObject(NormalExcelConstants.DATA_LIST, busiTaskPandianHisList);
		return mv;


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
        return super.importExcel(request, response, BusiLwPda01His.class);
    }

}
