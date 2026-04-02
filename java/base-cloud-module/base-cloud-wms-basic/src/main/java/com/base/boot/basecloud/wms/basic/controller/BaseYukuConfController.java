package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.basic.entity.BaseYukuConf;
import com.base.boot.basecloud.wms.basic.service.IBaseYukuConfService;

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
 * @Description: 越库配置表
 * @Author: base-boot
 * @Date:   2022-04-24
 * @Version: V1.0
 */
@Api(tags="越库配置表")
@RestController
@RequestMapping("/base/baseYukuConf")
@Slf4j
public class BaseYukuConfController extends BaseController<BaseYukuConf, IBaseYukuConfService> {
	@Autowired
	private IBaseYukuConfService baseYukuConfService;

	/**
	 * 分页列表查询
	 *
	 * @param baseYukuConf
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "越库配置表-分页列表查询")
	@ApiOperation(value="越库配置表-分页列表查询", notes="越库配置表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseYukuConf baseYukuConf,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseYukuConf> queryWrapper = QueryGenerator.initQueryWrapper(baseYukuConf, req.getParameterMap());
		Page<BaseYukuConf> page = new Page<BaseYukuConf>(pageNo, pageSize);
		IPage<BaseYukuConf> pageList = baseYukuConfService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseYukuConf
	 * @return
	 */
	@AutoLog(value = "越库配置表-添加")
	@ApiOperation(value="越库配置表-添加", notes="越库配置表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseYukuConf baseYukuConf) {
		baseYukuConfService.save(baseYukuConf);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseYukuConf
	 * @return
	 */
	@AutoLog(value = "越库配置表-编辑")
	@ApiOperation(value="越库配置表-编辑", notes="越库配置表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseYukuConf baseYukuConf) {
		baseYukuConfService.updateById(baseYukuConf);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "越库配置表-通过id删除")
	@ApiOperation(value="越库配置表-通过id删除", notes="越库配置表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseYukuConfService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "越库配置表-批量删除")
	@ApiOperation(value="越库配置表-批量删除", notes="越库配置表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseYukuConfService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "越库配置表-通过id查询")
	@ApiOperation(value="越库配置表-通过id查询", notes="越库配置表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseYukuConf baseYukuConf = baseYukuConfService.getById(id);
		if(baseYukuConf==null) {
			return Result.error("C075(01):[id:%s]越库配置表-通过id查询,未找到对应数据");
		}
		return Result.OK(baseYukuConf);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseYukuConf
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseYukuConf baseYukuConf) {
        return super.exportXls(request, baseYukuConf, BaseYukuConf.class, "越库配置表");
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
        return super.importExcel(request, response, BaseYukuConf.class);
    }

}
