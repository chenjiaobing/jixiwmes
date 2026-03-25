package com.base.modules.jeewl.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.WlProduction;
import com.base.modules.jeewl.service.IWlProductionService;
import com.base.modules.jeewl.entity.WlQuotatefeeDetail;
import com.base.modules.jeewl.service.IWlQuotatefeeDetailService;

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
 * @Description: 报价费用详情
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Api(tags="报价费用详情")
@RestController
@RequestMapping("/jeewl/wlQuotatefeeDetail")
@Slf4j
public class WlQuotatefeeDetailController extends BaseController<WlQuotatefeeDetail, IWlQuotatefeeDetailService> {

	@Autowired
	private IWlQuotatefeeDetailService wlQuotatefeeDetailService;
	 @Autowired
	 private IWlProductionService wlProductionService;
	/**
	 * 分页列表查询
	 *
	 * @param wlQuotatefeeDetail
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "报价费用详情-分页列表查询")
	@ApiOperation(value="报价费用详情-分页列表查询", notes="报价费用详情-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(WlQuotatefeeDetail wlQuotatefeeDetail,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WlQuotatefeeDetail> queryWrapper = QueryGenerator.initQueryWrapper(wlQuotatefeeDetail, req.getParameterMap());
		Page<WlQuotatefeeDetail> page = new Page<WlQuotatefeeDetail>(pageNo, pageSize);
		IPage<WlQuotatefeeDetail> pageList = wlQuotatefeeDetailService.page(page, queryWrapper);
		List<WlQuotatefeeDetail> records = pageList.getRecords();
		for (WlQuotatefeeDetail record : records) {
			WlProduction production = wlProductionService.lambdaQuery().eq(WlProduction::getEngineCode, record.getEmergencyCode()).one();
			record.setEmergencyName(production.getEngineName());
		}
		return Result.OK(pageList);
	}


	 /**
	  * 分页列表查询
	  *
	  * @param wlQuotatefeeDetail
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "报价费用详情-分页列表查询")
	 @ApiOperation(value="报价费用详情-分页列表查询", notes="报价费用详情-分页列表查询")
	 @GetMapping(value = "/listapp")
	 public Result<?> queryPageListapp(WlQuotatefeeDetail wlQuotatefeeDetail,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 QueryWrapper<WlQuotatefeeDetail> queryWrapper = QueryGenerator.initQueryWrapper(wlQuotatefeeDetail, req.getParameterMap());
		 Page<WlQuotatefeeDetail> page = new Page<WlQuotatefeeDetail>(pageNo, pageSize);
		 IPage<WlQuotatefeeDetail> pageList = wlQuotatefeeDetailService.page(page, queryWrapper);
		 List<WlQuotatefeeDetail> records = pageList.getRecords();
		 for (WlQuotatefeeDetail record : records) {
			 WlProduction production = wlProductionService.lambdaQuery().eq(WlProduction::getEngineCode, record.getEmergencyCode()).one();
			 record.setEmergencyName(production.getEngineName());
		 }
		 return Result.OK(pageList);
	 }

	/**
	 *   添加
	 *
	 * @param wlQuotatefeeDetail
	 * @return
	 */
	@AutoLog(value = "报价费用详情-添加")
	@ApiOperation(value="报价费用详情-添加", notes="报价费用详情-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody WlQuotatefeeDetail wlQuotatefeeDetail) {
		wlQuotatefeeDetailService.save(wlQuotatefeeDetail);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param wlQuotatefeeDetail
	 * @return
	 */
	@AutoLog(value = "报价费用详情-编辑")
	@ApiOperation(value="报价费用详情-编辑", notes="报价费用详情-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody WlQuotatefeeDetail wlQuotatefeeDetail) {
		wlQuotatefeeDetailService.updateById(wlQuotatefeeDetail);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "报价费用详情-通过id删除")
	@ApiOperation(value="报价费用详情-通过id删除", notes="报价费用详情-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		wlQuotatefeeDetailService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "报价费用详情-批量删除")
	@ApiOperation(value="报价费用详情-批量删除", notes="报价费用详情-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.wlQuotatefeeDetailService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "报价费用详情-通过id查询")
	@ApiOperation(value="报价费用详情-通过id查询", notes="报价费用详情-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		WlQuotatefeeDetail wlQuotatefeeDetail = wlQuotatefeeDetailService.getById(id);
		if(wlQuotatefeeDetail==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(wlQuotatefeeDetail);
	}

	 /**
	  * 通过主表id查询
	  *
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "报价费用详情-通过主表id查询")
	 @ApiOperation(value="报价费用详情-通过主表id查询", notes="报价费用详情-通过主表id查询")
	 @GetMapping(value = "/queryByParentId")
	 public Result<?> queryByParentId(@RequestParam(name="id",required=true) String id) {
		 List<WlQuotatefeeDetail> details = wlQuotatefeeDetailService.list(new LambdaQueryWrapper<WlQuotatefeeDetail>().eq(WlQuotatefeeDetail::getParentId, id));
		 if(CollectionUtil.isEmpty(details)) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(details);
	 }

    /**
    * 导出excel
    *
    * @param request
    * @param wlQuotatefeeDetail
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, WlQuotatefeeDetail wlQuotatefeeDetail) {
        return super.exportXls(request, wlQuotatefeeDetail, WlQuotatefeeDetail.class, "报价费用详情");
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
        return super.importExcel(request, response, WlQuotatefeeDetail.class);
    }

}
