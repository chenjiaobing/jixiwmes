package com.base.modules.lwwms.data.mapper.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;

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
 * @Description: 客户物料数据
 * @Author: base-boot
 * @Date:   2023-05-29
 * @Version: V1.0
 */
@Api(tags="客户物料数据")
@RestController
@RequestMapping("/data/lwCusWlData")
@Slf4j
public class LwCusWlDataController extends BaseController<LwCusWlData, ILwCusWlDataService> {
	@Autowired
	private ILwCusWlDataService lwCusWlDataService;

	/**
	 * 分页列表查询
	 *
	 * @param lwCusWlData
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "客户物料数据-分页列表查询")
	@ApiOperation(value="客户物料数据-分页列表查询", notes="客户物料数据-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(LwCusWlData lwCusWlData,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<LwCusWlData> queryWrapper = QueryGenerator.initQueryWrapper(lwCusWlData, req.getParameterMap());
		Page<LwCusWlData> page = new Page<LwCusWlData>(pageNo, pageSize);
		IPage<LwCusWlData> pageList = lwCusWlDataService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param lwCusWlData
	 * @return
	 */
	@AutoLog(value = "客户物料数据-添加")
	@ApiOperation(value="客户物料数据-添加", notes="客户物料数据-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody LwCusWlData lwCusWlData) {
		lwCusWlDataService.save(lwCusWlData);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param lwCusWlData
	 * @return
	 */
	@AutoLog(value = "客户物料数据-编辑")
	@ApiOperation(value="客户物料数据-编辑", notes="客户物料数据-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody LwCusWlData lwCusWlData) {
		lwCusWlDataService.updateById(lwCusWlData);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "客户物料数据-通过id删除")
	@ApiOperation(value="客户物料数据-通过id删除", notes="客户物料数据-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		lwCusWlDataService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "客户物料数据-批量删除")
	@ApiOperation(value="客户物料数据-批量删除", notes="客户物料数据-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.lwCusWlDataService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "客户物料数据-通过id查询")
	@ApiOperation(value="客户物料数据-通过id查询", notes="客户物料数据-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		LwCusWlData lwCusWlData = lwCusWlDataService.getById(id);
		if(lwCusWlData==null) {
			return Result.error("C230(01):客户物料数据-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(lwCusWlData);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param lwCusWlData
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LwCusWlData lwCusWlData) {
        return super.exportXls(request, lwCusWlData, LwCusWlData.class, "客户物料数据");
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
        return super.importExcel(request, response, LwCusWlData.class);
    }

}
