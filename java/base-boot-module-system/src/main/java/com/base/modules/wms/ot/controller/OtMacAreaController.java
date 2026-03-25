package com.base.modules.wms.ot.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtMacArea;
import com.base.modules.wms.ot.service.IOtMacAreaService;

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
 * @Description: 维修区表
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="维修区表")
@RestController
@RequestMapping("/ot/otMacArea")
@Slf4j
public class OtMacAreaController extends BaseController<OtMacArea, IOtMacAreaService> {
	@Autowired
	private IOtMacAreaService otMacAreaService;

	/**
	 * 分页列表查询
	 *
	 * @param otMacArea
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "维修区表-分页列表查询")
	@ApiOperation(value="维修区表-分页列表查询", notes="维修区表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtMacArea otMacArea,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtMacArea> queryWrapper = QueryGenerator.initQueryWrapper(otMacArea, req.getParameterMap());
		Page<OtMacArea> page = new Page<OtMacArea>(pageNo, pageSize);
		IPage<OtMacArea> pageList = otMacAreaService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otMacArea
	 * @return
	 */
	@AutoLog(value = "维修区表-添加")
	@ApiOperation(value="维修区表-添加", notes="维修区表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtMacArea otMacArea) {
		otMacAreaService.save(otMacArea);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otMacArea
	 * @return
	 */
	@AutoLog(value = "维修区表-编辑")
	@ApiOperation(value="维修区表-编辑", notes="维修区表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtMacArea otMacArea) {
		otMacAreaService.updateById(otMacArea);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "维修区表-通过id删除")
	@ApiOperation(value="维修区表-通过id删除", notes="维修区表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otMacAreaService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "维修区表-批量删除")
	@ApiOperation(value="维修区表-批量删除", notes="维修区表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otMacAreaService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "维修区表-通过id查询")
	@ApiOperation(value="维修区表-通过id查询", notes="维修区表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtMacArea otMacArea = otMacAreaService.getById(id);
		if(otMacArea==null) {
			return Result.error("C190(01):维修区表,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otMacArea);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otMacArea
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtMacArea otMacArea) {
        return super.exportXls(request, otMacArea, OtMacArea.class, "维修区表");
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
        return super.importExcel(request, response, OtMacArea.class);
    }

}
