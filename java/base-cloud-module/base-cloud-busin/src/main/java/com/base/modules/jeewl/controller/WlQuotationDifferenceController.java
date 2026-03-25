package com.base.modules.jeewl.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.WlQuotationDifference;
import com.base.modules.jeewl.service.IWlQuotationDifferenceService;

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
 * @Description: 详情表差异
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Api(tags="详情表差异")
@RestController
@RequestMapping("/jeewl/wlQuotationDifference")
@Slf4j
public class WlQuotationDifferenceController extends BaseController<WlQuotationDifference, IWlQuotationDifferenceService> {
	@Autowired
	private IWlQuotationDifferenceService wlQuotationDifferenceService;

	/**
	 * 分页列表查询
	 *
	 * @param wlQuotationDifference
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "详情表差异-分页列表查询")
	@ApiOperation(value="详情表差异-分页列表查询", notes="详情表差异-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(WlQuotationDifference wlQuotationDifference,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WlQuotationDifference> queryWrapper = QueryGenerator.initQueryWrapper(wlQuotationDifference, req.getParameterMap());
		Page<WlQuotationDifference> page = new Page<WlQuotationDifference>(pageNo, pageSize);
		IPage<WlQuotationDifference> pageList = wlQuotationDifferenceService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param wlQuotationDifference
	 * @return
	 */
	@AutoLog(value = "详情表差异-添加")
	@ApiOperation(value="详情表差异-添加", notes="详情表差异-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody WlQuotationDifference wlQuotationDifference) {
		wlQuotationDifferenceService.save(wlQuotationDifference);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param wlQuotationDifference
	 * @return
	 */
	@AutoLog(value = "详情表差异-编辑")
	@ApiOperation(value="详情表差异-编辑", notes="详情表差异-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody WlQuotationDifference wlQuotationDifference) {
		wlQuotationDifferenceService.updateById(wlQuotationDifference);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "详情表差异-通过id删除")
	@ApiOperation(value="详情表差异-通过id删除", notes="详情表差异-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		wlQuotationDifferenceService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "详情表差异-批量删除")
	@ApiOperation(value="详情表差异-批量删除", notes="详情表差异-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.wlQuotationDifferenceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "详情表差异-通过id查询")
	@ApiOperation(value="详情表差异-通过id查询", notes="详情表差异-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		WlQuotationDifference wlQuotationDifference = wlQuotationDifferenceService.getById(id);
		if(wlQuotationDifference==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(wlQuotationDifference);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param wlQuotationDifference
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, WlQuotationDifference wlQuotationDifference) {
        return super.exportXls(request, wlQuotationDifference, WlQuotationDifference.class, "详情表差异");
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
        return super.importExcel(request, response, WlQuotationDifference.class);
    }

}
