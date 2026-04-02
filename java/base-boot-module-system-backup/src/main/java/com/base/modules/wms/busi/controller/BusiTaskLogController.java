package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiTaskLog;
import com.base.modules.wms.busi.service.IBusiTaskLogService;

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
 * @Description: 任务日志表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="任务日志表")
@RestController
@RequestMapping("/busi/busiTaskLog")
@Slf4j
public class BusiTaskLogController extends BaseController<BusiTaskLog, IBusiTaskLogService> {
	@Autowired
	private IBusiTaskLogService busiTaskLogService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务日志表-分页列表查询")
	@ApiOperation(value="任务日志表-分页列表查询", notes="任务日志表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskLog busiTaskLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskLog> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskLog, req.getParameterMap());
		Page<BusiTaskLog> page = new Page<BusiTaskLog>(pageNo, pageSize);
		IPage<BusiTaskLog> pageList = busiTaskLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskLog
	 * @return
	 */
	@AutoLog(value = "任务日志表-添加")
	@ApiOperation(value="任务日志表-添加", notes="任务日志表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskLog busiTaskLog) {
		busiTaskLogService.save(busiTaskLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskLog
	 * @return
	 */
	@AutoLog(value = "任务日志表-编辑")
	@ApiOperation(value="任务日志表-编辑", notes="任务日志表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskLog busiTaskLog) {
		busiTaskLogService.updateById(busiTaskLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务日志表-通过id删除")
	@ApiOperation(value="任务日志表-通过id删除", notes="任务日志表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务日志表-批量删除")
	@ApiOperation(value="任务日志表-批量删除", notes="任务日志表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务日志表-通过id查询")
	@ApiOperation(value="任务日志表-通过id查询", notes="任务日志表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskLog busiTaskLog = busiTaskLogService.getById(id);
		if(busiTaskLog==null) {
			return Result.error("C126(01):任务日志表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskLog busiTaskLog) {
        return super.exportXls(request, busiTaskLog, BusiTaskLog.class, "任务日志表");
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
        return super.importExcel(request, response, BusiTaskLog.class);
    }

}
