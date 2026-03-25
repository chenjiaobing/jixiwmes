package com.base.modules.wms.comconf.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.comconf.entity.ComconfShift;
import com.base.modules.wms.comconf.service.IComconfShiftService;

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
 * @Description: 班次
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Api(tags="班次")
@RestController
@RequestMapping("/comconf/comconfShift")
@Slf4j
public class ComconfShiftController extends BaseController<ComconfShift, IComconfShiftService> {
	@Autowired
	private IComconfShiftService comconfShiftService;

	/**
	 * 分页列表查询
	 *
	 * @param comconfShift
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "班次-分页列表查询")
	@ApiOperation(value="班次-分页列表查询", notes="班次-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ComconfShift comconfShift,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ComconfShift> queryWrapper = QueryGenerator.initQueryWrapper(comconfShift, req.getParameterMap());
		Page<ComconfShift> page = new Page<ComconfShift>(pageNo, pageSize);
		IPage<ComconfShift> pageList = comconfShiftService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param comconfShift
	 * @return
	 */
	@AutoLog(value = "班次-添加")
	@ApiOperation(value="班次-添加", notes="班次-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ComconfShift comconfShift) {
		comconfShiftService.save(comconfShift);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param comconfShift
	 * @return
	 */
	@AutoLog(value = "班次-编辑")
	@ApiOperation(value="班次-编辑", notes="班次-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ComconfShift comconfShift) {
		comconfShiftService.updateById(comconfShift);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "班次-通过id删除")
	@ApiOperation(value="班次-通过id删除", notes="班次-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		comconfShiftService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "班次-批量删除")
	@ApiOperation(value="班次-批量删除", notes="班次-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.comconfShiftService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "班次-通过id查询")
	@ApiOperation(value="班次-通过id查询", notes="班次-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ComconfShift comconfShift = comconfShiftService.getById(id);
		if(comconfShift==null) {
			return Result.error("C149(01):[id%s]未找到对应数据",id);
		}
		return Result.OK(comconfShift);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param comconfShift
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ComconfShift comconfShift) {
        return super.exportXls(request, comconfShift, ComconfShift.class, "班次");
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
        return super.importExcel(request, response, ComconfShift.class);
    }

}
