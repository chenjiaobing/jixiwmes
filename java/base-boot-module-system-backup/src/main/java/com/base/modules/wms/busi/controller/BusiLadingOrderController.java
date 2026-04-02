package com.base.modules.wms.busi.controller;



import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiLadingOrder;
import com.base.modules.wms.busi.service.IBusiLadingOrderService;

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
 * @Description: busi_lading_order
 * @Author: base-boot
 * @Date:   2022-10-31
 * @Version: V1.0
 */
@Api(tags="提货表")
@RestController
@RequestMapping("/busi/busiLadingOrder")
@Slf4j
public class BusiLadingOrderController extends BaseController<BusiLadingOrder, IBusiLadingOrderService> {
	@Autowired
	private IBusiLadingOrderService busiLadingOrderService;

	/**
	 * 分页列表查询
	 *
	 * @param busiLadingOrder
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "busi_lading_order-分页列表查询")
	@ApiOperation(value="busi_lading_order-分页列表查询", notes="busi_lading_order-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent="wms/busi/BusiLadingOrderList")
	public Result<?> queryPageList(BusiLadingOrder busiLadingOrder,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiLadingOrder> queryWrapper = QueryGenerator.initQueryWrapper(busiLadingOrder, req.getParameterMap());
		Page<BusiLadingOrder> page = new Page<BusiLadingOrder>(pageNo, pageSize);
		IPage<BusiLadingOrder> pageList = busiLadingOrderService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiLadingOrder
	 * @return
	 */
	@AutoLog(value = "busi_lading_order-添加")
	@ApiOperation(value="busi_lading_order-添加", notes="busi_lading_order-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiLadingOrder busiLadingOrder) {
		busiLadingOrderService.save(busiLadingOrder);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiLadingOrder
	 * @return
	 */
	@AutoLog(value = "busi_lading_order-编辑")
	@ApiOperation(value="busi_lading_order-编辑", notes="busi_lading_order-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiLadingOrder busiLadingOrder) {
		busiLadingOrderService.updateById(busiLadingOrder);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_lading_order-通过id删除")
	@ApiOperation(value="busi_lading_order-通过id删除", notes="busi_lading_order-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiLadingOrderService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "busi_lading_order-批量删除")
	@ApiOperation(value="busi_lading_order-批量删除", notes="busi_lading_order-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiLadingOrderService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_lading_order-通过id查询")
	@ApiOperation(value="busi_lading_order-通过id查询", notes="busi_lading_order-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiLadingOrder busiLadingOrder = busiLadingOrderService.getById(id);
		if(busiLadingOrder==null) {
			return Result.error("C095(01):busi_lading_order-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiLadingOrder);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiLadingOrder
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiLadingOrder busiLadingOrder) {
        return super.exportXls(request, busiLadingOrder, BusiLadingOrder.class, "busi_lading_order");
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
        return super.importExcel(request, response, BusiLadingOrder.class);
    }

}
