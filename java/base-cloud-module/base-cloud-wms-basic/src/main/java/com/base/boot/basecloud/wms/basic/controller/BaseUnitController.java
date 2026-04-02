package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.basic.entity.BaseUnit;
import com.base.boot.basecloud.wms.basic.service.IBaseUnitService;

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
 * @Description: 单位管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="单位管理")
@RestController
@RequestMapping("/base/baseUnit")
@Slf4j
public class BaseUnitController extends BaseController<BaseUnit, IBaseUnitService> {
	@Autowired
	private IBaseUnitService baseUnitService;

	/**
	 * 分页列表查询
	 *
	 * @param baseUnit
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "单位管理-分页列表查询")
	@ApiOperation(value="单位管理-分页列表查询", notes="单位管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseUnit baseUnit,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseUnit> queryWrapper = QueryGenerator.initQueryWrapper(baseUnit, req.getParameterMap());
		Page<BaseUnit> page = new Page<BaseUnit>(pageNo, pageSize);
		IPage<BaseUnit> pageList = baseUnitService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseUnit
	 * @return
	 */
	@AutoLog(value = "单位管理-添加")
	@ApiOperation(value="单位管理-添加", notes="单位管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseUnit baseUnit) {
		baseUnitService.save(baseUnit);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseUnit
	 * @return
	 */
	@AutoLog(value = "单位管理-编辑")
	@ApiOperation(value="单位管理-编辑", notes="单位管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseUnit baseUnit) {
		baseUnitService.updateById(baseUnit);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单位管理-通过id删除")
	@ApiOperation(value="单位管理-通过id删除", notes="单位管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseUnitService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "单位管理-批量删除")
	@ApiOperation(value="单位管理-批量删除", notes="单位管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseUnitService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单位管理-通过id查询")
	@ApiOperation(value="单位管理-通过id查询", notes="单位管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseUnit baseUnit = baseUnitService.getById(id);
		if(baseUnit==null) {
			return Result.error("C071(01):[id:%s]单位管理-通过id查询,未找到对应数据");
		}
		return Result.OK(baseUnit);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseUnit
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseUnit baseUnit) {
        return super.exportXls(request, baseUnit, BaseUnit.class, "单位管理");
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
        return super.importExcel(request, response, BaseUnit.class);
    }

}
