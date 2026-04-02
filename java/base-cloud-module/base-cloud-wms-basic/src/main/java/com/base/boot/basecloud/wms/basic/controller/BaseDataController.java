package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.basic.util.SapDbUtil;
import com.base.boot.basecloud.wms.basic.entity.BaseData;
import com.base.boot.basecloud.wms.basic.service.IBaseDataService;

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
 * @Description: 采集数据中间表
 * @Author: base-boot
 * @Date:   2022-08-04
 * @Version: V1.0
 */
@Api(tags="采集数据中间表")
@RestController
@RequestMapping("/base/baseData")
@Slf4j
public class BaseDataController extends BaseController<BaseData, IBaseDataService> {
	@Autowired
	private IBaseDataService baseDataService;



	 /**
	  * 获取日计划
	  *
	  * @param query01 1取当天
	  * @return
	  */
	 @AutoLog(value = "采集数据中间表-获取日计划")
	 @ApiOperation(value="采集数据中间表-获取日计划", notes="采集数据中间表-获取日计划")
	 @GetMapping(value = "/getMesPlanData")
	 public Result<?> getMesPlanData(@RequestParam(name="query01") String query01) {
		 baseDataService.deleteByType("PLAN");
		 List<BaseData> mesPlan = SapDbUtil.getMesPlan(query01,null);
		 baseDataService.saveBatch(mesPlan);
		 return Result.OK("");
	 }

	 /**
	  * 通过id查询
	  *
	  * @param query01 1取当天
	  * @return
	  */
	 @AutoLog(value = "采集数据中间表-获取bom")
	 @ApiOperation(value="采集数据中间表-获取bom", notes="采集数据中间表-获取bom")
	 @GetMapping(value = "/getBomData")
	 public Result<?> getBomData(@RequestParam(name="query01") String query01) {
		 baseDataService.deleteByType("BOM");
		 List<BaseData> bom = SapDbUtil.getBom(query01);
		 baseDataService.saveBatch(bom);
		 return Result.OK("");
	 }


	/**
	 * 分页列表查询
	 *
	 * @param baseData
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "采集数据中间表-分页列表查询")
	@ApiOperation(value="采集数据中间表-分页列表查询", notes="采集数据中间表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseData baseData,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseData> queryWrapper = QueryGenerator.initQueryWrapper(baseData, req.getParameterMap());
		Page<BaseData> page = new Page<BaseData>(pageNo, pageSize);
		IPage<BaseData> pageList = baseDataService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseData
	 * @return
	 */
	@AutoLog(value = "采集数据中间表-添加")
	@ApiOperation(value="采集数据中间表-添加", notes="采集数据中间表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseData baseData) {
		baseDataService.save(baseData);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseData
	 * @return
	 */
	@AutoLog(value = "采集数据中间表-编辑")
	@ApiOperation(value="采集数据中间表-编辑", notes="采集数据中间表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseData baseData) {
		baseDataService.updateById(baseData);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采集数据中间表-通过id删除")
	@ApiOperation(value="采集数据中间表-通过id删除", notes="采集数据中间表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseDataService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "采集数据中间表-批量删除")
	@ApiOperation(value="采集数据中间表-批量删除", notes="采集数据中间表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseDataService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采集数据中间表-通过id查询")
	@ApiOperation(value="采集数据中间表-通过id查询", notes="采集数据中间表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseData baseData = baseDataService.getById(id);
		if(baseData==null) {
			return Result.error("C061(01):采集数据中间表-通过id查询,未找到对应数据");
		}
		return Result.OK(baseData);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseData
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseData baseData) {
        return super.exportXls(request, baseData, BaseData.class, "采集数据中间表");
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
        return super.importExcel(request, response, BaseData.class);
    }

}
