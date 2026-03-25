package com.base.modules.wms.comconf.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.comconf.entity.ComconfCal;
import com.base.modules.wms.comconf.service.IComconfCalService;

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
 * @Description: 工厂日历
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Api(tags="工厂日历")
@RestController
@RequestMapping("/comconf/comconfCal")
@Slf4j
public class ComconfCalController extends BaseController<ComconfCal, IComconfCalService> {
	@Autowired
	private IComconfCalService comconfCalService;

	/**
	 * 分页列表查询
	 *
	 * @param comconfCal
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "工厂日历-分页列表查询")
	@ApiOperation(value="工厂日历-分页列表查询", notes="工厂日历-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ComconfCal comconfCal,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ComconfCal> queryWrapper = QueryGenerator.initQueryWrapper(comconfCal, req.getParameterMap());
		Page<ComconfCal> page = new Page<ComconfCal>(pageNo, pageSize);
		IPage<ComconfCal> pageList = comconfCalService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param comconfCal
	 * @return
	 */
	@AutoLog(value = "工厂日历-添加")
	@ApiOperation(value="工厂日历-添加", notes="工厂日历-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ComconfCal comconfCal) {
		comconfCalService.save(comconfCal);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param comconfCal
	 * @return
	 */
	@AutoLog(value = "工厂日历-编辑")
	@ApiOperation(value="工厂日历-编辑", notes="工厂日历-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ComconfCal comconfCal) {
		comconfCalService.updateById(comconfCal);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工厂日历-通过id删除")
	@ApiOperation(value="工厂日历-通过id删除", notes="工厂日历-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		comconfCalService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工厂日历-批量删除")
	@ApiOperation(value="工厂日历-批量删除", notes="工厂日历-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.comconfCalService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工厂日历-通过id查询")
	@ApiOperation(value="工厂日历-通过id查询", notes="工厂日历-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ComconfCal comconfCal = comconfCalService.getById(id);
		if(comconfCal==null) {
			return Result.error("C145(01):[id:%s]未找到对应数据",id);
		}
		return Result.OK(comconfCal);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param comconfCal
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ComconfCal comconfCal) {
        return super.exportXls(request, comconfCal, ComconfCal.class, "工厂日历");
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
        return super.importExcel(request, response, ComconfCal.class);
    }

}
