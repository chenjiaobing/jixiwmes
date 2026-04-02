package com.base.modules.wms.print.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.print.entity.PrintLog;
import com.base.modules.wms.print.service.IPrintLogService;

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
 * @Description: 打印日志
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="打印日志")
@RestController
@RequestMapping("/print/printLog")
@Slf4j
public class PrintLogController extends BaseController<PrintLog, IPrintLogService> {
	@Autowired
	private IPrintLogService printLogService;

	/**
	 * 分页列表查询
	 *
	 * @param printLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "打印日志-分页列表查询")
	@ApiOperation(value="打印日志-分页列表查询", notes="打印日志-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(PrintLog printLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<PrintLog> queryWrapper = QueryGenerator.initQueryWrapper(printLog, req.getParameterMap());
		Page<PrintLog> page = new Page<PrintLog>(pageNo, pageSize);
		IPage<PrintLog> pageList = printLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param printLog
	 * @return
	 */
	@AutoLog(value = "打印日志-添加")
	@ApiOperation(value="打印日志-添加", notes="打印日志-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody PrintLog printLog) {
		printLogService.save(printLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param printLog
	 * @return
	 */
	@AutoLog(value = "打印日志-编辑")
	@ApiOperation(value="打印日志-编辑", notes="打印日志-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody PrintLog printLog) {
		printLogService.updateById(printLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "打印日志-通过id删除")
	@ApiOperation(value="打印日志-通过id删除", notes="打印日志-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		printLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "打印日志-批量删除")
	@ApiOperation(value="打印日志-批量删除", notes="打印日志-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.printLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "打印日志-通过id查询")
	@ApiOperation(value="打印日志-通过id查询", notes="打印日志-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		PrintLog printLog = printLogService.getById(id);
		if(printLog==null) {
			return Result.error("C197(01):打印日志-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(printLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param printLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PrintLog printLog) {
        return super.exportXls(request, printLog, PrintLog.class, "打印日志");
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
        return super.importExcel(request, response, PrintLog.class);
    }

}
