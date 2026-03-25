package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiResourcePlan;
import com.base.modules.wms.busi.service.IBusiResourcePlanService;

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
 * @Description: 资源计划表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="资源计划表")
@RestController
@RequestMapping("/busi/busiResourcePlan")
@Slf4j
public class BusiResourcePlanController extends BaseController<BusiResourcePlan, IBusiResourcePlanService> {
	@Autowired
	private IBusiResourcePlanService busiResourcePlanService;

	/**
	 * 分页列表查询
	 *
	 * @param busiResourcePlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "资源计划表-分页列表查询")
	@ApiOperation(value="资源计划表-分页列表查询", notes="资源计划表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiResourcePlan busiResourcePlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiResourcePlan> queryWrapper = QueryGenerator.initQueryWrapper(busiResourcePlan, req.getParameterMap());
		Page<BusiResourcePlan> page = new Page<BusiResourcePlan>(pageNo, pageSize);
		IPage<BusiResourcePlan> pageList = busiResourcePlanService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiResourcePlan
	 * @return
	 */
	@AutoLog(value = "资源计划表-添加")
	@ApiOperation(value="资源计划表-添加", notes="资源计划表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiResourcePlan busiResourcePlan) {
		busiResourcePlanService.save(busiResourcePlan);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiResourcePlan
	 * @return
	 */
	@AutoLog(value = "资源计划表-编辑")
	@ApiOperation(value="资源计划表-编辑", notes="资源计划表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiResourcePlan busiResourcePlan) {
		busiResourcePlanService.updateById(busiResourcePlan);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "资源计划表-通过id删除")
	@ApiOperation(value="资源计划表-通过id删除", notes="资源计划表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiResourcePlanService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "资源计划表-批量删除")
	@ApiOperation(value="资源计划表-批量删除", notes="资源计划表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiResourcePlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "资源计划表-通过id查询")
	@ApiOperation(value="资源计划表-通过id查询", notes="资源计划表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiResourcePlan busiResourcePlan = busiResourcePlanService.getById(id);
		if(busiResourcePlan==null) {
			return Result.error("C101(01):资源计划表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiResourcePlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiResourcePlan
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiResourcePlan busiResourcePlan) {
        return super.exportXls(request, busiResourcePlan, BusiResourcePlan.class, "资源计划表");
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
        return super.importExcel(request, response, BusiResourcePlan.class);
    }

}
