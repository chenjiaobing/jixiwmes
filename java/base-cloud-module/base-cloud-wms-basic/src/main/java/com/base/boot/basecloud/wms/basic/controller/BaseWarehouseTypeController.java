package com.base.boot.basecloud.wms.basic.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import com.base.boot.basecloud.wms.basic.entity.BaseWarehouseType;
import com.base.boot.basecloud.wms.basic.service.IBaseWarehouseTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import io.swagger.annotations.Api;

/**
 * @Description: 仓库类型配置
 * @Author: base-boot
 * @Date:   2024-01-01
 * @Version: V1.0
 */
@Api(tags="仓库类型配置")
@RestController
@RequestMapping("/base/baseWarehouseType")
@Slf4j
public class BaseWarehouseTypeController {
	@Autowired
	private IBaseWarehouseTypeService baseWarehouseTypeService;

	/**
	 * 分页列表查询
	 *
	 * @param baseWarehouseType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseWarehouseType baseWarehouseType, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
		QueryWrapper<BaseWarehouseType> queryWrapper = QueryGenerator.initQueryWrapper(baseWarehouseType, req.getParameterMap());
		Page<BaseWarehouseType> page = new Page<BaseWarehouseType>(pageNo, pageSize);
		IPage<BaseWarehouseType> pageList = baseWarehouseTypeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 * 添加
	 *
	 * @param baseWarehouseType
	 * @return
	 */
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseWarehouseType baseWarehouseType) {
		baseWarehouseTypeService.save(baseWarehouseType);
		return Result.OK("添加成功！");
	}

	/**
	 * 编辑
	 *
	 * @param baseWarehouseType
	 * @return
	 */
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseWarehouseType baseWarehouseType) {
		baseWarehouseTypeService.updateById(baseWarehouseType);
		return Result.OK("编辑成功！");
	}

	/**
	 * 通过id删除
	 *
	 * @param id
	 * @return
	 */
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id", required=true) String id) {
		baseWarehouseTypeService.removeById(id);
		return Result.OK("删除成功！");
	}

	/**
	 * 批量删除
	 *
	 * @param ids
	 * @return
	 */
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids", required=true) String ids) {
		this.baseWarehouseTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id", required=true) String id) {
		BaseWarehouseType baseWarehouseType = baseWarehouseTypeService.getById(id);
		if(baseWarehouseType == null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(baseWarehouseType);
	}

	/**
	 * 导出excel
	 *
	 * @param request
	 * @param baseWarehouseType
	 */
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(HttpServletRequest request, BaseWarehouseType baseWarehouseType) {
		// Step.1 组装查询条件
		QueryWrapper<BaseWarehouseType> queryWrapper = QueryGenerator.initQueryWrapper(baseWarehouseType, request.getParameterMap());
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		// Step.2 AutoPoi 导出Excel
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		List<BaseWarehouseType> pageList = baseWarehouseTypeService.list(queryWrapper);
		// 导出文件名称
		mv.addObject(NormalExcelConstants.FILE_NAME, "仓库类型配置列表");
		mv.addObject(NormalExcelConstants.CLASS, BaseWarehouseType.class);
		mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("仓库类型配置列表数据", "导出人:"+sysUser.getRealname(), "仓库类型配置"));
		mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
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
		ImportParams params = new ImportParams();
		params.setTitleRows(2);
		params.setHeadRows(1);
		params.setNeedSave(true);
		try {
			List<BaseWarehouseType> listBaseWarehouseTypes = ExcelImportUtil.importExcel(request.getInputStream(), BaseWarehouseType.class, params);
			baseWarehouseTypeService.saveBatch(listBaseWarehouseTypes);
			return Result.OK("文件导入成功！数据行数：" + listBaseWarehouseTypes.size());
		} catch (Exception e) {
			log.error(e.getMessage(),e);
			return Result.error("文件导入失败！");
		}
	}

}
