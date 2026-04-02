package com.base.modules.wms.config.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.config.entity.ConfStorArea;
import com.base.modules.wms.config.service.IConfStorAreaService;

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
 * @Description: 配置表-组织定义-存储区
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Api(tags="配置表-组织定义-存储区")
@RestController
@RequestMapping("/wmsConfig/confStorArea")
@Slf4j
public class ConfStorAreaController extends BaseController<ConfStorArea, IConfStorAreaService> {
	@Autowired
	private IConfStorAreaService confStorAreaService;

	/**
	 * 分页列表查询
	 *
	 * @param confStorArea
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-存储区-分页列表查询")
	@ApiOperation(value="配置表-组织定义-存储区-分页列表查询", notes="配置表-组织定义-存储区-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ConfStorArea confStorArea,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ConfStorArea> queryWrapper = QueryGenerator.initQueryWrapper(confStorArea, req.getParameterMap());
		Page<ConfStorArea> page = new Page<ConfStorArea>(pageNo, pageSize);
		IPage<ConfStorArea> pageList = confStorAreaService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param confStorArea
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-存储区-添加")
	@ApiOperation(value="配置表-组织定义-存储区-添加", notes="配置表-组织定义-存储区-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ConfStorArea confStorArea) {
		confStorAreaService.save(confStorArea);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param confStorArea
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-存储区-编辑")
	@ApiOperation(value="配置表-组织定义-存储区-编辑", notes="配置表-组织定义-存储区-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ConfStorArea confStorArea) {
		confStorAreaService.updateById(confStorArea);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-存储区-通过id删除")
	@ApiOperation(value="配置表-组织定义-存储区-通过id删除", notes="配置表-组织定义-存储区-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		confStorAreaService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-存储区-批量删除")
	@ApiOperation(value="配置表-组织定义-存储区-批量删除", notes="配置表-组织定义-存储区-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.confStorAreaService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-存储区-通过id查询")
	@ApiOperation(value="配置表-组织定义-存储区-通过id查询", notes="配置表-组织定义-存储区-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ConfStorArea confStorArea = confStorAreaService.getById(id);
		if(confStorArea==null) {
			return Result.error("C160(01):[id:%s]未找到对应数据",id);
		}
		return Result.OK(confStorArea);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param confStorArea
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ConfStorArea confStorArea) {
        return super.exportXls(request, confStorArea, ConfStorArea.class, "配置表-组织定义-存储区");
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
        return super.importExcel(request, response, ConfStorArea.class);
    }

}
