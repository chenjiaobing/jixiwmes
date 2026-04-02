package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.basic.entity.BaseWorkTime;
import com.base.boot.basecloud.wms.basic.service.IBaseWorkTimeService;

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
 * @Description: base_work_time
 * @Author: base-boot
 * @Date:   2022-03-16
 * @Version: V1.0
 */
@Api(tags="base_work_time")
@RestController
@RequestMapping("/base/baseWorkTime")
@Slf4j
public class BaseWorkTimeController extends BaseController<BaseWorkTime, IBaseWorkTimeService> {
	@Autowired
	private IBaseWorkTimeService baseWorkTimeService;

	/**
	 * 分页列表查询
	 *
	 * @param baseWorkTime
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "base_work_time-分页列表查询")
	@ApiOperation(value="base_work_time-分页列表查询", notes="base_work_time-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseWorkTime baseWorkTime,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseWorkTime> queryWrapper = QueryGenerator.initQueryWrapper(baseWorkTime, req.getParameterMap());
		Page<BaseWorkTime> page = new Page<BaseWorkTime>(pageNo, pageSize);
		IPage<BaseWorkTime> pageList = baseWorkTimeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseWorkTime
	 * @return
	 */
	@AutoLog(value = "base_work_time-添加")
	@ApiOperation(value="base_work_time-添加", notes="base_work_time-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseWorkTime baseWorkTime) {
		baseWorkTimeService.save(baseWorkTime);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseWorkTime
	 * @return
	 */
	@AutoLog(value = "base_work_time-编辑")
	@ApiOperation(value="base_work_time-编辑", notes="base_work_time-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseWorkTime baseWorkTime) {
		baseWorkTimeService.updateById(baseWorkTime);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_work_time-通过id删除")
	@ApiOperation(value="base_work_time-通过id删除", notes="base_work_time-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseWorkTimeService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "base_work_time-批量删除")
	@ApiOperation(value="base_work_time-批量删除", notes="base_work_time-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseWorkTimeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_work_time-通过id查询")
	@ApiOperation(value="base_work_time-通过id查询", notes="base_work_time-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseWorkTime baseWorkTime = baseWorkTimeService.getById(id);
		if(baseWorkTime==null) {
			return Result.error("C074(01):base_work_time-通过id查询[id%s]未找到对应数据",id);
		}
		return Result.OK(baseWorkTime);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseWorkTime
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseWorkTime baseWorkTime) {
        return super.exportXls(request, baseWorkTime, BaseWorkTime.class, "base_work_time");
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
        return super.importExcel(request, response, BaseWorkTime.class);
    }

}
