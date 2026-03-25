package com.base.modules.wms.ot.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtMacTaskOper;
import com.base.modules.wms.ot.service.IOtMacTaskOperService;
import com.base.modules.wms.ot.entity.OtMacTask;
import com.base.modules.wms.ot.service.IOtMacTaskService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.activiti.service.IActBusinessService;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_WWC;
import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_YQX;

/**
 * @Description: 设备任务
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="设备任务")
@RestController
@RequestMapping("/ot/otMacTask")
@Slf4j
public class OtMacTaskController extends BaseController<OtMacTask, IOtMacTaskService> {
	@Autowired
	private IOtMacTaskService otMacTaskService;
	@Autowired
	private IOtMacTaskOperService otMacTaskOperService;

	 @Autowired
	 private IActBusinessService actBusinessService;
	/**
	 * 分页列表查询
	 *
	 * @param otMacTask
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "设备任务-分页列表查询")
	@ApiOperation(value="设备任务-分页列表查询", notes="设备任务-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtMacTask otMacTask,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtMacTask> queryWrapper = QueryGenerator.initQueryWrapper(otMacTask, req.getParameterMap());
		Page<OtMacTask> page = new Page<OtMacTask>(pageNo, pageSize);
		IPage<OtMacTask> pageList = otMacTaskService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otMacTask
	 * @return
	 */
	@AutoLog(value = "设备任务-添加")
	@ApiOperation(value="设备任务-添加", notes="设备任务-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtMacTask otMacTask) {
		otMacTask.setStatus(TASK_DAYPLAN_STATUS_WWC);
		otMacTaskService.save(otMacTask);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otMacTask
	 * @return
	 */
	@AutoLog(value = "设备任务-编辑")
	@ApiOperation(value="设备任务-编辑", notes="设备任务-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtMacTask otMacTask) {
		otMacTaskService.updateById(otMacTask);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备任务-通过id删除")
	@ApiOperation(value="设备任务-通过id删除", notes="设备任务-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
 		OtMacTask otMacTask = otMacTaskService.getById(id);
		if(otMacTask==null) {
			return Result.error("C193(01):设备任务-通过id删除,[id:%s]未找到对应数据",id);
		}
		otMacTask.setStatus(TASK_DAYPLAN_STATUS_YQX);
		otMacTaskService.updateById(otMacTask);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "设备任务-批量删除")
	@ApiOperation(value="设备任务-批量删除", notes="设备任务-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otMacTaskService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备任务-通过id查询")
	@ApiOperation(value="设备任务-通过id查询", notes="设备任务-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtMacTask otMacTask = otMacTaskService.getById(id);
		if(otMacTask==null) {
			return Result.error("C193(02):设备任务-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otMacTask);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otMacTask
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtMacTask otMacTask) {
        return super.exportXls(request, otMacTask, OtMacTask.class, "设备任务");
    }
	 /**
	  * 通过id查询
	  *
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "入库详细表-通过主表ID查询")
	 @ApiOperation(value="入库详细表-通过主表ID查询", notes="入库详细表-通过主表ID查询")
	 @GetMapping(value = "/queryOtMacTaskOperByMainId")
	 public Result<?> queryOtMacTaskOperListByMainId(@RequestParam(name="id",required=true) String id) {
		 List<OtMacTaskOper> otMacTaskOpers = otMacTaskOperService.selectByMainId(id);
		 IPage <OtMacTaskOper> page = new Page<>();
		 page.setRecords(otMacTaskOpers);
		 page.setTotal(otMacTaskOpers.size());
		 return Result.OK(page);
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
        return super.importExcel(request, response, OtMacTask.class);
    }

}
