package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.basic.entity.BaseCar;
import com.base.boot.basecloud.wms.basic.service.IBaseCarService;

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
 * @Description: 车辆管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="车辆管理")
@RestController
@RequestMapping("/base/baseCar")
@Slf4j
public class BaseCarController extends BaseController<BaseCar, IBaseCarService> {
	@Autowired
	private IBaseCarService baseCarService;

	/**
	 * 分页列表查询
	 *
	 * @param baseCar
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "车辆管理-分页列表查询")
	@ApiOperation(value="车辆管理-分页列表查询", notes="车辆管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseCar baseCar,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseCar> queryWrapper = QueryGenerator.initQueryWrapper(baseCar, req.getParameterMap());
		Page<BaseCar> page = new Page<BaseCar>(pageNo, pageSize);
		IPage<BaseCar> pageList = baseCarService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseCar
	 * @return
	 */
	@AutoLog(value = "车辆管理-添加")
	@ApiOperation(value="车辆管理-添加", notes="车辆管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseCar baseCar) {
		baseCarService.save(baseCar);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseCar
	 * @return
	 */
	@AutoLog(value = "车辆管理-编辑")
	@ApiOperation(value="车辆管理-编辑", notes="车辆管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseCar baseCar) {
		baseCarService.updateById(baseCar);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "车辆管理-通过id删除")
	@ApiOperation(value="车辆管理-通过id删除", notes="车辆管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseCarService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "车辆管理-批量删除")
	@ApiOperation(value="车辆管理-批量删除", notes="车辆管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseCarService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "车辆管理-通过id查询")
	@ApiOperation(value="车辆管理-通过id查询", notes="车辆管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseCar baseCar = baseCarService.getById(id);
		if(baseCar==null) {
			return Result.error("C057(01):车辆管理-通过id查询,未找到对应数据");
		}
		return Result.OK(baseCar);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseCar
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseCar baseCar) {
        return super.exportXls(request, baseCar, BaseCar.class, "车辆管理");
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
        return super.importExcel(request, response, BaseCar.class);
    }

}
