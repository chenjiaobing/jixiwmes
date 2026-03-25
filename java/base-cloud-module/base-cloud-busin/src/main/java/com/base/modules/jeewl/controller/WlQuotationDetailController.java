package com.base.modules.jeewl.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.WlQuotationDetail;
import com.base.modules.jeewl.service.IWlQuotationDetailService;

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
 * 未使用
 * @Description: 报价单明细
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Api(tags="报价单明细")
@RestController
@RequestMapping("/jeewl/wlQuotationDetail")
@Slf4j
public class WlQuotationDetailController extends BaseController<WlQuotationDetail, IWlQuotationDetailService> {
	@Autowired
	private IWlQuotationDetailService wlQuotationDetailService;

	/**
	 * 分页列表查询
	 *
	 * @param wlQuotationDetail
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "报价单明细-分页列表查询")
	@ApiOperation(value="报价单明细-分页列表查询", notes="报价单明细-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(WlQuotationDetail wlQuotationDetail,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WlQuotationDetail> queryWrapper = QueryGenerator.initQueryWrapper(wlQuotationDetail, req.getParameterMap());
		Page<WlQuotationDetail> page = new Page<WlQuotationDetail>(pageNo, pageSize);
		IPage<WlQuotationDetail> pageList = wlQuotationDetailService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param wlQuotationDetail
	 * @return
	 */
	@AutoLog(value = "报价单明细-添加")
	@ApiOperation(value="报价单明细-添加", notes="报价单明细-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody WlQuotationDetail wlQuotationDetail) {
		wlQuotationDetailService.save(wlQuotationDetail);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param wlQuotationDetail
	 * @return
	 */
	@AutoLog(value = "报价单明细-编辑")
	@ApiOperation(value="报价单明细-编辑", notes="报价单明细-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody WlQuotationDetail wlQuotationDetail) {
		wlQuotationDetailService.updateById(wlQuotationDetail);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "报价单明细-通过id删除")
	@ApiOperation(value="报价单明细-通过id删除", notes="报价单明细-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		wlQuotationDetailService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "报价单明细-批量删除")
	@ApiOperation(value="报价单明细-批量删除", notes="报价单明细-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.wlQuotationDetailService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "报价单明细-通过id查询")
	@ApiOperation(value="报价单明细-通过id查询", notes="报价单明细-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		WlQuotationDetail wlQuotationDetail = wlQuotationDetailService.getById(id);
		if(wlQuotationDetail==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(wlQuotationDetail);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param wlQuotationDetail
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, WlQuotationDetail wlQuotationDetail) {
        return super.exportXls(request, wlQuotationDetail, WlQuotationDetail.class, "报价单明细");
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
        return super.importExcel(request, response, WlQuotationDetail.class);
    }

}
