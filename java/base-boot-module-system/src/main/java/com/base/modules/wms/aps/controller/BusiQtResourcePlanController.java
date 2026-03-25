package com.base.modules.wms.aps.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.aps.entity.BusiQtResourcePlan;
import com.base.modules.wms.aps.service.IBusiQtResourcePlanService;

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
 * @Description: 齐套资源计划表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
@Api(tags="齐套资源计划表")
@RestController
@RequestMapping("/aps/busiQtResourcePlan")
@Slf4j
public class BusiQtResourcePlanController extends BaseController<BusiQtResourcePlan, IBusiQtResourcePlanService> {
	@Autowired
	private IBusiQtResourcePlanService busiQtResourcePlanService;

	/**
	 * 分页列表查询
	 *
	 * @param busiQtResourcePlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "齐套资源计划表-分页列表查询")
	@ApiOperation(value="齐套资源计划表-分页列表查询", notes="齐套资源计划表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiQtResourcePlan busiQtResourcePlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiQtResourcePlan> queryWrapper = QueryGenerator.initQueryWrapper(busiQtResourcePlan, req.getParameterMap());
		Page<BusiQtResourcePlan> page = new Page<BusiQtResourcePlan>(pageNo, pageSize);
		IPage<BusiQtResourcePlan> pageList = busiQtResourcePlanService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiQtResourcePlan
	 * @return
	 */
	@AutoLog(value = "齐套资源计划表-添加")
	@ApiOperation(value="齐套资源计划表-添加", notes="齐套资源计划表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiQtResourcePlan busiQtResourcePlan) {
		busiQtResourcePlanService.save(busiQtResourcePlan);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiQtResourcePlan
	 * @return
	 */
	@AutoLog(value = "齐套资源计划表-编辑")
	@ApiOperation(value="齐套资源计划表-编辑", notes="齐套资源计划表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiQtResourcePlan busiQtResourcePlan) {
		busiQtResourcePlanService.updateById(busiQtResourcePlan);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "齐套资源计划表-通过id删除")
	@ApiOperation(value="齐套资源计划表-通过id删除", notes="齐套资源计划表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiQtResourcePlanService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "齐套资源计划表-批量删除")
	@ApiOperation(value="齐套资源计划表-批量删除", notes="齐套资源计划表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiQtResourcePlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "齐套资源计划表-通过id查询")
	@ApiOperation(value="齐套资源计划表-通过id查询", notes="齐套资源计划表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiQtResourcePlan busiQtResourcePlan = busiQtResourcePlanService.getById(id);
		if(busiQtResourcePlan==null) {
			return Result.error("C053(01):齐套资源计划表-通过id查询,未找到对应数据");
		}
		return Result.OK(busiQtResourcePlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiQtResourcePlan
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiQtResourcePlan busiQtResourcePlan) {
        return super.exportXls(request, busiQtResourcePlan, BusiQtResourcePlan.class, "齐套资源计划表");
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
        return super.importExcel(request, response, BusiQtResourcePlan.class);
    }

}
