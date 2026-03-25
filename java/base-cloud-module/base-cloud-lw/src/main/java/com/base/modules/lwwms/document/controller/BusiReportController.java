package com.base.modules.lwwms.document.controller;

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
import com.base.modules.lwwms.document.entity.BusiReport;
import com.base.modules.lwwms.document.service.IBusiReportService;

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
 * @Description: busi_report
 * @Author: base-boot
 * @Date:   2023-12-25
 * @Version: V1.0
 */
@Api(tags="busi_report")
@RestController
@RequestMapping("/document/busiReport")
@Slf4j
public class BusiReportController extends BaseController<BusiReport, IBusiReportService> {
	@Autowired
	private IBusiReportService busiReportService;

	/**
	 * 分页列表查询
	 *
	 * @param busiReport
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "busi_report-分页列表查询")
	@ApiOperation(value="busi_report-分页列表查询", notes="busi_report-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiReport busiReport,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiReport> queryWrapper = QueryGenerator.initQueryWrapper(busiReport, req.getParameterMap());
		Page<BusiReport> page = new Page<BusiReport>(pageNo, pageSize);
		IPage<BusiReport> pageList = busiReportService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiReport
	 * @return
	 */
	@AutoLog(value = "busi_report-添加")
	@ApiOperation(value="busi_report-添加", notes="busi_report-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiReport busiReport) {
		busiReportService.save(busiReport);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiReport
	 * @return
	 */
	@AutoLog(value = "busi_report-编辑")
	@ApiOperation(value="busi_report-编辑", notes="busi_report-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiReport busiReport) {
		busiReportService.updateById(busiReport);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_report-通过id删除")
	@ApiOperation(value="busi_report-通过id删除", notes="busi_report-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiReportService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "busi_report-批量删除")
	@ApiOperation(value="busi_report-批量删除", notes="busi_report-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiReportService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_report-通过id查询")
	@ApiOperation(value="busi_report-通过id查询", notes="busi_report-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiReport busiReport = busiReportService.getById(id);
		if(busiReport==null) {
			return Result.error("C209(01):busi_report-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiReport);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiReport
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiReport busiReport) {
        return super.exportXls(request, busiReport, BusiReport.class, "busi_report");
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
        return super.importExcel(request, response, BusiReport.class);
    }

}
