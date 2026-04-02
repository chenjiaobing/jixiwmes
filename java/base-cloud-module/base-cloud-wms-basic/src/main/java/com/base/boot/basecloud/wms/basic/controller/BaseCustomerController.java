package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.basic.entity.BaseCustomer;
import com.base.boot.basecloud.wms.basic.service.IBaseCustomerService;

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
 * @Description: 客户信息
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="客户信息")
@RestController
@RequestMapping("/base/baseCustomer")
@Slf4j
public class BaseCustomerController extends BaseController<BaseCustomer, IBaseCustomerService> {
	@Autowired
	private IBaseCustomerService baseCustomerService;

	/**
	 * 分页列表查询
	 *
	 * @param baseCustomer
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "客户信息-分页列表查询")
	@ApiOperation(value="客户信息-分页列表查询", notes="客户信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseCustomer baseCustomer,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseCustomer> queryWrapper = QueryGenerator.initQueryWrapper(baseCustomer, req.getParameterMap());
		Page<BaseCustomer> page = new Page<BaseCustomer>(pageNo, pageSize);
		IPage<BaseCustomer> pageList = baseCustomerService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseCustomer
	 * @return
	 */
	@AutoLog(value = "客户信息-添加")
	@ApiOperation(value="客户信息-添加", notes="客户信息-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseCustomer baseCustomer) {
		baseCustomerService.save(baseCustomer);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseCustomer
	 * @return
	 */
	@AutoLog(value = "客户信息-编辑")
	@ApiOperation(value="客户信息-编辑", notes="客户信息-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseCustomer baseCustomer) {
		baseCustomerService.updateById(baseCustomer);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "客户信息-通过id删除")
	@ApiOperation(value="客户信息-通过id删除", notes="客户信息-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseCustomerService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "客户信息-批量删除")
	@ApiOperation(value="客户信息-批量删除", notes="客户信息-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseCustomerService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "客户信息-通过id查询")
	@ApiOperation(value="客户信息-通过id查询", notes="客户信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseCustomer baseCustomer = baseCustomerService.getById(id);
		if(baseCustomer==null) {
			return Result.error("C060(01):客户信息-通过id查询,未找到对应数据");
		}
		return Result.OK(baseCustomer);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseCustomer
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseCustomer baseCustomer) {
        return super.exportXls(request, baseCustomer, BaseCustomer.class, "客户信息");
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
        return super.importExcel(request, response, BaseCustomer.class);
    }

}
