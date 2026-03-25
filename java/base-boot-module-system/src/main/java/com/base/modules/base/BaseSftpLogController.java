package com.base.modules.base;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.base.entity.BaseSftpLog;
import com.base.modules.base.service.IBaseSftpLogService;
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
 * @Description: sftp下载日志
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Api(tags="sftp下载日志")
@RestController
@RequestMapping("/base/baseSftpLog")
@Slf4j
public class BaseSftpLogController extends BaseController<BaseSftpLog, IBaseSftpLogService> {
	@Autowired
	private IBaseSftpLogService baseSftpLogService;

	/**
	 * 分页列表查询
	 *
	 * @param baseSftpLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "sftp下载日志-分页列表查询")
	@ApiOperation(value="sftp下载日志-分页列表查询", notes="sftp下载日志-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseSftpLog baseSftpLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseSftpLog> queryWrapper = QueryGenerator.initQueryWrapper(baseSftpLog, req.getParameterMap());
		Page<BaseSftpLog> page = new Page<BaseSftpLog>(pageNo, pageSize);
		IPage<BaseSftpLog> pageList = baseSftpLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseSftpLog
	 * @return
	 */
	@AutoLog(value = "sftp下载日志-添加")
	@ApiOperation(value="sftp下载日志-添加", notes="sftp下载日志-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseSftpLog baseSftpLog) {
		baseSftpLogService.save(baseSftpLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseSftpLog
	 * @return
	 */
	@AutoLog(value = "sftp下载日志-编辑")
	@ApiOperation(value="sftp下载日志-编辑", notes="sftp下载日志-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseSftpLog baseSftpLog) {
		baseSftpLogService.updateById(baseSftpLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sftp下载日志-通过id删除")
	@ApiOperation(value="sftp下载日志-通过id删除", notes="sftp下载日志-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseSftpLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "sftp下载日志-批量删除")
	@ApiOperation(value="sftp下载日志-批量删除", notes="sftp下载日志-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseSftpLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sftp下载日志-通过id查询")
	@ApiOperation(value="sftp下载日志-通过id查询", notes="sftp下载日志-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseSftpLog baseSftpLog = baseSftpLogService.getById(id);
		if(baseSftpLog==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(baseSftpLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseSftpLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseSftpLog baseSftpLog) {
        return super.exportXls(request, baseSftpLog, BaseSftpLog.class, "sftp下载日志");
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
        return super.importExcel(request, response, BaseSftpLog.class);
    }

}
