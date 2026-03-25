package com.base.modules.wms.cont.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.cont.entity.ContType;
import com.base.modules.wms.cont.service.IContTypeService;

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
 * @Description: 合同类型
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="合同类型")
@RestController
@RequestMapping("/cont/contType")
@Slf4j
public class ContTypeController extends BaseController<ContType, IContTypeService> {
	@Autowired
	private IContTypeService contTypeService;

	/**
	 * 分页列表查询
	 *
	 * @param contType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同类型-分页列表查询")
	@ApiOperation(value="合同类型-分页列表查询", notes="合同类型-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ContType contType,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ContType> queryWrapper = QueryGenerator.initQueryWrapper(contType, req.getParameterMap());
		Page<ContType> page = new Page<ContType>(pageNo, pageSize);
		IPage<ContType> pageList = contTypeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param contType
	 * @return
	 */
	@AutoLog(value = "合同类型-添加")
	@ApiOperation(value="合同类型-添加", notes="合同类型-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ContType contType) {
		contTypeService.save(contType);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param contType
	 * @return
	 */
	@AutoLog(value = "合同类型-编辑")
	@ApiOperation(value="合同类型-编辑", notes="合同类型-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ContType contType) {
		contTypeService.updateById(contType);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同类型-通过id删除")
	@ApiOperation(value="合同类型-通过id删除", notes="合同类型-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		contTypeService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同类型-批量删除")
	@ApiOperation(value="合同类型-批量删除", notes="合同类型-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.contTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同类型-通过id查询")
	@ApiOperation(value="合同类型-通过id查询", notes="合同类型-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ContType contType = contTypeService.getById(id);
		if(contType==null) {
			return Result.error("C175(01):合同类型,[id:%s]未找到对应数据",id);
		}
		return Result.OK(contType);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param contType
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ContType contType) {
        return super.exportXls(request, contType, ContType.class, "合同类型");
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
        return super.importExcel(request, response, ContType.class);
    }

}
