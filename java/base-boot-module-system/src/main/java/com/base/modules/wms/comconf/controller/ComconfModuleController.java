package com.base.modules.wms.comconf.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.comconf.entity.ComconfModule;
import com.base.modules.wms.comconf.service.IComconfModuleService;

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
 * @Description: 模块
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Api(tags="模块")
@RestController
@RequestMapping("/comconf/comconfModule")
@Slf4j
public class ComconfModuleController extends BaseController<ComconfModule, IComconfModuleService> {
	@Autowired
	private IComconfModuleService comconfModuleService;

	/**
	 * 分页列表查询
	 *
	 * @param comconfModule
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "模块-分页列表查询")
	@ApiOperation(value="模块-分页列表查询", notes="模块-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ComconfModule comconfModule,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ComconfModule> queryWrapper = QueryGenerator.initQueryWrapper(comconfModule, req.getParameterMap());
		Page<ComconfModule> page = new Page<ComconfModule>(pageNo, pageSize);
		IPage<ComconfModule> pageList = comconfModuleService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param comconfModule
	 * @return
	 */
	@AutoLog(value = "模块-添加")
	@ApiOperation(value="模块-添加", notes="模块-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ComconfModule comconfModule) {
		comconfModuleService.save(comconfModule);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param comconfModule
	 * @return
	 */
	@AutoLog(value = "模块-编辑")
	@ApiOperation(value="模块-编辑", notes="模块-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ComconfModule comconfModule) {
		comconfModuleService.updateById(comconfModule);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "模块-通过id删除")
	@ApiOperation(value="模块-通过id删除", notes="模块-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		comconfModuleService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "模块-批量删除")
	@ApiOperation(value="模块-批量删除", notes="模块-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.comconfModuleService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "模块-通过id查询")
	@ApiOperation(value="模块-通过id查询", notes="模块-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ComconfModule comconfModule = comconfModuleService.getById(id);
		if(comconfModule==null) {
			return Result.error("C148(01):[id%s]未找到对应数据",id);
		}
		return Result.OK(comconfModule);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param comconfModule
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ComconfModule comconfModule) {
        return super.exportXls(request, comconfModule, ComconfModule.class, "模块");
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
        return super.importExcel(request, response, ComconfModule.class);
    }

}
