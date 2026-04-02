package com.base.modules.wms.ot.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtRecheckTask;
import com.base.modules.wms.ot.service.IOtRecheckTaskService;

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

import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_YQX;

/**
 * @Description: 稽核任务
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="稽核任务")
@RestController
@RequestMapping("/ot/otRecheckTask")
@Slf4j
public class OtRecheckTaskController extends BaseController<OtRecheckTask, IOtRecheckTaskService> {
	@Autowired
	private IOtRecheckTaskService otRecheckTaskService;

	/**
	 * 分页列表查询
	 *
	 * @param otRecheckTask
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "稽核任务-分页列表查询")
	@ApiOperation(value="稽核任务-分页列表查询", notes="稽核任务-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtRecheckTask otRecheckTask,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtRecheckTask> queryWrapper = QueryGenerator.initQueryWrapper(otRecheckTask, req.getParameterMap());
		Page<OtRecheckTask> page = new Page<OtRecheckTask>(pageNo, pageSize);
		IPage<OtRecheckTask> pageList = otRecheckTaskService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otRecheckTask
	 * @return
	 */
	@AutoLog(value = "稽核任务-添加")
	@ApiOperation(value="稽核任务-添加", notes="稽核任务-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtRecheckTask otRecheckTask) {
		otRecheckTaskService.save(otRecheckTask);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otRecheckTask
	 * @return
	 */
	@AutoLog(value = "稽核任务-编辑")
	@ApiOperation(value="稽核任务-编辑", notes="稽核任务-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtRecheckTask otRecheckTask) {
		otRecheckTaskService.updateById(otRecheckTask);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "稽核任务-通过id删除")
	@ApiOperation(value="稽核任务-通过id删除", notes="稽核任务-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		OtRecheckTask otRecheckTask = otRecheckTaskService.getById(id);
		if(otRecheckTask==null) {
			return Result.error("C196(01):稽核任务-通过id删除,[id:%s]未找到对应数据",id);
		}
		otRecheckTask.setStatus(TASK_DAYPLAN_STATUS_YQX);
		otRecheckTaskService.updateById(otRecheckTask);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "稽核任务-批量删除")
	@ApiOperation(value="稽核任务-批量删除", notes="稽核任务-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otRecheckTaskService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "稽核任务-通过id查询")
	@ApiOperation(value="稽核任务-通过id查询", notes="稽核任务-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtRecheckTask otRecheckTask = otRecheckTaskService.getById(id);
		if(otRecheckTask==null) {
			return Result.error("C196(02):稽核任务-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otRecheckTask);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otRecheckTask
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtRecheckTask otRecheckTask) {
        return super.exportXls(request, otRecheckTask, OtRecheckTask.class, "稽核任务");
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
        return super.importExcel(request, response, OtRecheckTask.class);
    }

}
