package com.base.modules.base;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.base.entity.BaseMailLog;
import com.base.modules.base.service.IBaseMailLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 邮箱日志
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Api(tags="邮箱日志")
@RestController
@RequestMapping("/base/baseMailLog")
@Slf4j
public class BaseMailLogController extends BaseController<BaseMailLog, IBaseMailLogService> {
	@Autowired
	private IBaseMailLogService baseMailLogService;

	/**
	 * 分页列表查询
	 *
	 * @param baseMailLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "邮箱日志-分页列表查询")
	@ApiOperation(value="邮箱日志-分页列表查询", notes="邮箱日志-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseMailLog baseMailLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseMailLog> queryWrapper = QueryGenerator.initQueryWrapper(baseMailLog, req.getParameterMap());
		Page<BaseMailLog> page = new Page<BaseMailLog>(pageNo, pageSize);
		IPage<BaseMailLog> pageList = baseMailLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseMailLog
	 * @return
	 */
	@AutoLog(value = "邮箱日志-添加")
	@ApiOperation(value="邮箱日志-添加", notes="邮箱日志-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseMailLog baseMailLog) {
		baseMailLogService.save(baseMailLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseMailLog
	 * @return
	 */
	@AutoLog(value = "邮箱日志-编辑")
	@ApiOperation(value="邮箱日志-编辑", notes="邮箱日志-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseMailLog baseMailLog) {
		baseMailLogService.updateById(baseMailLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮箱日志-通过id删除")
	@ApiOperation(value="邮箱日志-通过id删除", notes="邮箱日志-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseMailLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "邮箱日志-批量删除")
	@ApiOperation(value="邮箱日志-批量删除", notes="邮箱日志-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseMailLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮箱日志-通过id查询")
	@ApiOperation(value="邮箱日志-通过id查询", notes="邮箱日志-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseMailLog baseMailLog = baseMailLogService.getById(id);
		if(baseMailLog==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(baseMailLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseMailLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseMailLog baseMailLog) {
        return super.exportXls(request, baseMailLog, BaseMailLog.class, "邮箱日志");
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
        return super.importExcel(request, response, BaseMailLog.class);
    }

}
