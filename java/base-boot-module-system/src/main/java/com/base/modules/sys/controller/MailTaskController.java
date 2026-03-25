package com.base.modules.sys.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import com.base.modules.sys.entity.MailTask;
import com.base.modules.sys.service.IMailTaskService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 邮箱任务表
 * @Author: jeecg-boot
 * @Date:   2024-03-28
 * @Version: V1.0
 */
@Api(tags="邮箱任务表")
@RestController
@RequestMapping("/sys/mailTask")
@Slf4j
public class MailTaskController extends BaseController<MailTask, IMailTaskService> {
	@Autowired
	private IMailTaskService mailTaskService;

	/**
	 * 分页列表查询
	 *
	 * @param mailTask
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "邮箱任务表-分页列表查询")
	@ApiOperation(value="邮箱任务表-分页列表查询", notes="邮箱任务表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(MailTask mailTask,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<MailTask> queryWrapper = QueryGenerator.initQueryWrapper(mailTask, req.getParameterMap());
		Page<MailTask> page = new Page<MailTask>(pageNo, pageSize);
		IPage<MailTask> pageList = mailTaskService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param mailTask
	 * @return
	 */
	@AutoLog(value = "邮箱任务表-添加")
	@ApiOperation(value="邮箱任务表-添加", notes="邮箱任务表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody MailTask mailTask) {
		mailTaskService.save(mailTask);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param mailTask
	 * @return
	 */
	@AutoLog(value = "邮箱任务表-编辑")
	@ApiOperation(value="邮箱任务表-编辑", notes="邮箱任务表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody MailTask mailTask) {
		mailTaskService.updateById(mailTask);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮箱任务表-通过id删除")
	@ApiOperation(value="邮箱任务表-通过id删除", notes="邮箱任务表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		mailTaskService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "邮箱任务表-批量删除")
	@ApiOperation(value="邮箱任务表-批量删除", notes="邮箱任务表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.mailTaskService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮箱任务表-通过id查询")
	@ApiOperation(value="邮箱任务表-通过id查询", notes="邮箱任务表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		MailTask mailTask = mailTaskService.getById(id);
		if(mailTask==null) {
			return Result.error("C027(01):未找到对应数据");
		}
		return Result.OK(mailTask);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param mailTask
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, MailTask mailTask) {
        return super.exportXls(request, mailTask, MailTask.class, "邮箱任务表");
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
        return super.importExcel(request, response, MailTask.class);
    }

}
