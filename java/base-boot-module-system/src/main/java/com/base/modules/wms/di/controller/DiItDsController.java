package com.base.modules.wms.di.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.di.entity.DiItDs;
import com.base.modules.wms.di.service.IDiItDsService;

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
 * @Description: 数据日志
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="数据源-只是API-暂未启用")
@RestController
@RequestMapping("/di/diItDs")
@Slf4j
public class DiItDsController extends BaseController<DiItDs, IDiItDsService> {
	@Autowired
	private IDiItDsService diItDsService;

	/**
	 * 分页列表查询
	 *
	 * @param diItDs
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "数据日志-分页列表查询")
	@ApiOperation(value="数据日志-分页列表查询", notes="数据日志-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(DiItDs diItDs,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<DiItDs> queryWrapper = QueryGenerator.initQueryWrapper(diItDs, req.getParameterMap());
		Page<DiItDs> page = new Page<DiItDs>(pageNo, pageSize);
		IPage<DiItDs> pageList = diItDsService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param diItDs
	 * @return
	 */
	@AutoLog(value = "数据日志-添加")
	@ApiOperation(value="数据日志-添加", notes="数据日志-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody DiItDs diItDs) {
		diItDsService.save(diItDs);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param diItDs
	 * @return
	 */
	@AutoLog(value = "数据日志-编辑")
	@ApiOperation(value="数据日志-编辑", notes="数据日志-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody DiItDs diItDs) {
		diItDsService.updateById(diItDs);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "数据日志-通过id删除")
	@ApiOperation(value="数据日志-通过id删除", notes="数据日志-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		diItDsService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "数据日志-批量删除")
	@ApiOperation(value="数据日志-批量删除", notes="数据日志-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.diItDsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "数据日志-通过id查询")
	@ApiOperation(value="数据日志-通过id查询", notes="数据日志-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		DiItDs diItDs = diItDsService.getById(id);
		if(diItDs==null) {
			return Result.error("C177(01):数据日志,[id:%s]未找到对应数据",id);
		}
		return Result.OK(diItDs);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param diItDs
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, DiItDs diItDs) {
        return super.exportXls(request, diItDs, DiItDs.class, "数据日志");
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
        return super.importExcel(request, response, DiItDs.class);
    }

}
