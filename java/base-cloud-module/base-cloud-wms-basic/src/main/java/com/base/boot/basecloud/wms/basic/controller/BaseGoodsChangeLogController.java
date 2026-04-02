package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.basic.entity.BaseGoodsChangeLog;
import com.base.boot.basecloud.wms.basic.service.IBaseGoodsChangeLogService;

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
 * @Description: 设变记录
 * @Author: base-boot
 * @Date:   2023-01-03
 * @Version: V1.0
 */
@Api(tags="设变记录")
@RestController
@RequestMapping("/base/baseGoodsChangeLog")
@Slf4j
public class BaseGoodsChangeLogController extends BaseController<BaseGoodsChangeLog, IBaseGoodsChangeLogService> {
	@Autowired
	private IBaseGoodsChangeLogService baseGoodsChangeLogService;

	/**
	 * 分页列表查询
	 *
	 * @param baseGoodsChangeLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "设变记录-分页列表查询")
	@ApiOperation(value="设变记录-分页列表查询", notes="设变记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseGoodsChangeLog baseGoodsChangeLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseGoodsChangeLog> queryWrapper = QueryGenerator.initQueryWrapper(baseGoodsChangeLog, req.getParameterMap());
		Page<BaseGoodsChangeLog> page = new Page<BaseGoodsChangeLog>(pageNo, pageSize);
		IPage<BaseGoodsChangeLog> pageList = baseGoodsChangeLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseGoodsChangeLog
	 * @return
	 */
	@AutoLog(value = "设变记录-添加")
	@ApiOperation(value="设变记录-添加", notes="设变记录-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseGoodsChangeLog baseGoodsChangeLog) {
		baseGoodsChangeLogService.save(baseGoodsChangeLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseGoodsChangeLog
	 * @return
	 */
	@AutoLog(value = "设变记录-编辑")
	@ApiOperation(value="设变记录-编辑", notes="设变记录-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseGoodsChangeLog baseGoodsChangeLog) {
		baseGoodsChangeLogService.updateById(baseGoodsChangeLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设变记录-通过id删除")
	@ApiOperation(value="设变记录-通过id删除", notes="设变记录-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseGoodsChangeLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "设变记录-批量删除")
	@ApiOperation(value="设变记录-批量删除", notes="设变记录-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseGoodsChangeLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设变记录-通过id查询")
	@ApiOperation(value="设变记录-通过id查询", notes="设变记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseGoodsChangeLog baseGoodsChangeLog = baseGoodsChangeLogService.getById(id);
		if(baseGoodsChangeLog==null) {
			return Result.error("C063(01):设变记录-通过id查询,未找到对应数据");
		}
		return Result.OK(baseGoodsChangeLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseGoodsChangeLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseGoodsChangeLog baseGoodsChangeLog) {
        return super.exportXls(request, baseGoodsChangeLog, BaseGoodsChangeLog.class, "设变记录");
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
        return super.importExcel(request, response, BaseGoodsChangeLog.class);
    }

}
