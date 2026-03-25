package com.base.modules.wms.ot.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtContTask;
import com.base.modules.wms.ot.service.IOtContTaskService;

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
 * @Description: 盛具任务
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="盛具任务")
@RestController
@RequestMapping("/ot/otContTask")
@Slf4j
public class OtContTaskController extends BaseController<OtContTask, IOtContTaskService> {
	@Autowired
	private IOtContTaskService otContTaskService;

	/**
	 * 分页列表查询
	 *
	 * @param otContTask
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "盛具任务-分页列表查询")
	@ApiOperation(value="盛具任务-分页列表查询", notes="盛具任务-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtContTask otContTask,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtContTask> queryWrapper = QueryGenerator.initQueryWrapper(otContTask, req.getParameterMap());
		Page<OtContTask> page = new Page<OtContTask>(pageNo, pageSize);
		IPage<OtContTask> pageList = otContTaskService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otContTask
	 * @return
	 */
	@AutoLog(value = "盛具任务-添加")
	@ApiOperation(value="盛具任务-添加", notes="盛具任务-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtContTask otContTask) {
		otContTaskService.save(otContTask);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otContTask
	 * @return
	 */
	@AutoLog(value = "盛具任务-编辑")
	@ApiOperation(value="盛具任务-编辑", notes="盛具任务-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtContTask otContTask) {
		otContTaskService.updateById(otContTask);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "盛具任务-通过id删除")
	@ApiOperation(value="盛具任务-通过id删除", notes="盛具任务-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otContTaskService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "盛具任务-批量删除")
	@ApiOperation(value="盛具任务-批量删除", notes="盛具任务-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otContTaskService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "盛具任务-通过id查询")
	@ApiOperation(value="盛具任务-通过id查询", notes="盛具任务-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtContTask otContTask = otContTaskService.getById(id);
		if(otContTask==null) {
			return Result.error("C181(01):盛具任务,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otContTask);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otContTask
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtContTask otContTask) {
        return super.exportXls(request, otContTask, OtContTask.class, "盛具任务");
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
        return super.importExcel(request, response, OtContTask.class);
    }

}
