package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiGdScanLog;
import com.base.modules.wms.busi.service.IBusiGdScanLogService;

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
 * @Description: mes过点信息扫描表
 * @Author: base-boot
 * @Date:   2022-08-16
 * @Version: V1.0
 */
@Api(tags="mes过点信息扫描表")
@RestController
@RequestMapping("/busi/busiGdScanLog")
@Slf4j
public class BusiGdScanLogController extends BaseController<BusiGdScanLog, IBusiGdScanLogService> {
	@Autowired
	private IBusiGdScanLogService busiGdScanLogService;

	/**
	 * 分页列表查询
	 *
	 * @param busiGdScanLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "mes过点信息扫描表-分页列表查询")
	@ApiOperation(value="mes过点信息扫描表-分页列表查询", notes="mes过点信息扫描表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiGdScanLog busiGdScanLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiGdScanLog> queryWrapper = QueryGenerator.initQueryWrapper(busiGdScanLog, req.getParameterMap());
		Page<BusiGdScanLog> page = new Page<BusiGdScanLog>(pageNo, pageSize);
		IPage<BusiGdScanLog> pageList = busiGdScanLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiGdScanLog
	 * @return
	 */
	@AutoLog(value = "mes过点信息扫描表-添加")
	@ApiOperation(value="mes过点信息扫描表-添加", notes="mes过点信息扫描表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiGdScanLog busiGdScanLog) {
		busiGdScanLogService.save(busiGdScanLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiGdScanLog
	 * @return
	 */
	@AutoLog(value = "mes过点信息扫描表-编辑")
	@ApiOperation(value="mes过点信息扫描表-编辑", notes="mes过点信息扫描表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiGdScanLog busiGdScanLog) {
		busiGdScanLogService.updateById(busiGdScanLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "mes过点信息扫描表-通过id删除")
	@ApiOperation(value="mes过点信息扫描表-通过id删除", notes="mes过点信息扫描表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiGdScanLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "mes过点信息扫描表-批量删除")
	@ApiOperation(value="mes过点信息扫描表-批量删除", notes="mes过点信息扫描表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiGdScanLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "mes过点信息扫描表-通过id查询")
	@ApiOperation(value="mes过点信息扫描表-通过id查询", notes="mes过点信息扫描表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiGdScanLog busiGdScanLog = busiGdScanLogService.getById(id);
		if(busiGdScanLog==null) {
			return Result.error("C092(01):mes过点信息扫描表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiGdScanLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiGdScanLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiGdScanLog busiGdScanLog) {
        return super.exportXls(request, busiGdScanLog, BusiGdScanLog.class, "mes过点信息扫描表");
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
        return super.importExcel(request, response, BusiGdScanLog.class);
    }

}
