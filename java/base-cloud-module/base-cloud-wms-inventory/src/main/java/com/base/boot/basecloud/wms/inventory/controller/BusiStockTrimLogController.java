package com.base.boot.basecloud.wms.inventory.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.inventory.entity.BusiStockTrimLog;
import com.base.boot.basecloud.wms.inventory.service.IBusiStockTrimLogService;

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
 * @Description: 调账记录
 * @Author: base-boot
 * @Date:   2022-05-28
 * @Version: V1.0
 */
@Api(tags="调账记录")
@RestController
@RequestMapping("/busi/busiStockTrimLog")
@Slf4j
public class BusiStockTrimLogController extends BaseController<BusiStockTrimLog, IBusiStockTrimLogService> {
	@Autowired
	private IBusiStockTrimLogService busiStockTrimLogService;

	/**
	 * 分页列表查询
	 *
	 * @param busiStockTrimLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "调账记录-分页列表查询")
	@ApiOperation(value="调账记录-分页列表查询", notes="调账记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiStockTrimLog busiStockTrimLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiStockTrimLog> queryWrapper = QueryGenerator.initQueryWrapper(busiStockTrimLog, req.getParameterMap());
		Page<BusiStockTrimLog> page = new Page<BusiStockTrimLog>(pageNo, pageSize);
		IPage<BusiStockTrimLog> pageList = busiStockTrimLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiStockTrimLog
	 * @return
	 */
	@AutoLog(value = "调账记录-添加")
	@ApiOperation(value="调账记录-添加", notes="调账记录-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiStockTrimLog busiStockTrimLog) {
		busiStockTrimLogService.save(busiStockTrimLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiStockTrimLog
	 * @return
	 */
	@AutoLog(value = "调账记录-编辑")
	@ApiOperation(value="调账记录-编辑", notes="调账记录-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiStockTrimLog busiStockTrimLog) {
		busiStockTrimLogService.updateById(busiStockTrimLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "调账记录-通过id删除")
	@ApiOperation(value="调账记录-通过id删除", notes="调账记录-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiStockTrimLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "调账记录-批量删除")
	@ApiOperation(value="调账记录-批量删除", notes="调账记录-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiStockTrimLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "调账记录-通过id查询")
	@ApiOperation(value="调账记录-通过id查询", notes="调账记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiStockTrimLog busiStockTrimLog = busiStockTrimLogService.getById(id);
		if(busiStockTrimLog==null) {
			return Result.error("C111(01):调账记录-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiStockTrimLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiStockTrimLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiStockTrimLog busiStockTrimLog) {
        return super.exportXls(request, busiStockTrimLog, BusiStockTrimLog.class, "调账记录");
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
        return super.importExcel(request, response, BusiStockTrimLog.class);
    }

}
