package com.base.modules.jeewl.controller;

import java.util.Arrays;
import java.util.Date;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.date.DateUtil;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.apache.commons.lang3.StringUtils;
import com.base.modules.jeewl.entity.WlProduction;
import com.base.modules.jeewl.service.IWlProductionService;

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
 * @Description: 产品表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Api(tags="产品表")
@RestController
@RequestMapping("/jeewl/wlProduction")
@Slf4j
public class WlProductionController extends BaseController<WlProduction, IWlProductionService> {
	@Autowired
	private IWlProductionService wlProductionService;

	/**
	 * 分页列表查询
	 *
	 * @param wlProduction
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "产品表-分页列表查询")
	@ApiOperation(value="产品表-分页列表查询", notes="产品表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(WlProduction wlProduction,
								   @RequestParam(name = "date", required = false) String date,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WlProduction> queryWrapper = QueryGenerator.initQueryWrapper(wlProduction, req.getParameterMap());
		Page<WlProduction> page = new Page<WlProduction>(pageNo, pageSize);
		if (StringUtils.isNotEmpty(date) && !",".equals(date)) {
			String beginDates = date.split(",")[0];
			String endDates = date.split(",")[1];
			Date beginDate = DateUtil.parse(beginDates, "yyyy-MM-dd");
			Date endDate = DateUtil.parse(endDates, "yyyy-MM-dd");
			queryWrapper.lt("create_time", endDate);
			queryWrapper.gt("create_time", beginDate);
		}
		queryWrapper.orderByDesc("create_time");
		IPage<WlProduction> pageList = wlProductionService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param wlProduction
	 * @return
	 */
	@AutoLog(value = "产品表-添加")
	@ApiOperation(value="产品表-添加", notes="产品表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody WlProduction wlProduction) {
		wlProductionService.save(wlProduction);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param wlProduction
	 * @return
	 */
	@AutoLog(value = "产品表-编辑")
	@ApiOperation(value="产品表-编辑", notes="产品表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody WlProduction wlProduction) {
		wlProductionService.updateById(wlProduction);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "产品表-通过id删除")
	@ApiOperation(value="产品表-通过id删除", notes="产品表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		wlProductionService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "产品表-批量删除")
	@ApiOperation(value="产品表-批量删除", notes="产品表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.wlProductionService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "产品表-通过id查询")
	@ApiOperation(value="产品表-通过id查询", notes="产品表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		WlProduction wlProduction = wlProductionService.getById(id);
		if(wlProduction==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(wlProduction);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param wlProduction
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, WlProduction wlProduction) {
        return super.exportXls(request, wlProduction, WlProduction.class, "产品表");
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
        return super.importExcel(request, response, WlProduction.class);
    }

}
