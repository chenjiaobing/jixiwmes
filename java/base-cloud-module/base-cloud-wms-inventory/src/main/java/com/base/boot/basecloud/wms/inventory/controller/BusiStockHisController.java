package com.base.boot.basecloud.wms.inventory.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.inventory.entity.BusiTaskImHis;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import com.base.boot.basecloud.wms.inventory.entity.BusiStockHis;
import com.base.boot.basecloud.wms.inventory.service.IBusiStockHisService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 库存历史表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="库存历史表")
@RestController
@RequestMapping("/busi/busiStockHis")
@Slf4j
public class BusiStockHisController extends BaseController<BusiStockHis, IBusiStockHisService> {
	@Autowired
	private IBusiStockHisService busiStockHisService;

	/**
	 * 分页列表查询
	 *
	 * @param busiStockHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "库存历史表-分页列表查询")
	@ApiOperation(value="库存历史表-分页列表查询", notes="库存历史表-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent="wms/busi/BusiStockHisList")
	public Result<?> queryPageList(BusiStockHis busiStockHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiStockHis> queryWrapper = QueryGenerator.initQueryWrapper(busiStockHis, req.getParameterMap());
		Page<BusiStockHis> page = new Page<BusiStockHis>(pageNo, pageSize);
		IPage<BusiStockHis> pageList = busiStockHisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiStockHis
	 * @return
	 */
	@AutoLog(value = "库存历史表-添加")
	@ApiOperation(value="库存历史表-添加", notes="库存历史表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiStockHis busiStockHis) {
		busiStockHisService.save(busiStockHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiStockHis
	 * @return
	 */
	@AutoLog(value = "库存历史表-编辑")
	@ApiOperation(value="库存历史表-编辑", notes="库存历史表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiStockHis busiStockHis) {
		busiStockHisService.updateById(busiStockHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "库存历史表-通过id删除")
	@ApiOperation(value="库存历史表-通过id删除", notes="库存历史表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiStockHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "库存历史表-批量删除")
	@ApiOperation(value="库存历史表-批量删除", notes="库存历史表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiStockHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "库存历史表-通过id查询")
	@ApiOperation(value="库存历史表-通过id查询", notes="库存历史表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiStockHis busiStockHis = busiStockHisService.getById(id);
		if(busiStockHis==null) {
			return Result.error("C109(01):库存历史表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiStockHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiStockHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiStockHis busiStockHis) {
		// Step.1 组装查询条件查询数据
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		QueryWrapper<BusiStockHis> queryWrapper = QueryGenerator.initQueryWrapper(busiStockHis, request.getParameterMap());
		//Step.2 获取导出数据
		List<BusiStockHis> queryList = busiStockHisService.list(queryWrapper);
		// 过滤选中数据
		String selections = request.getParameter("selections");
		List<BusiStockHis> busiImList = new ArrayList<BusiStockHis>();
		if (oConvertUtils.isEmpty(selections)) {
			busiImList = queryList;
		} else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			busiImList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}
		// Step.4 AutoPoi 导出Excel
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		ExportParams exportParams =new ExportParams("历史库存列表", "导出人:" + sysUser.getRealname(), "历史库存列表");
		exportParams.setType(ExcelType.XSSF);
		mv.addObject(NormalExcelConstants.FILE_NAME, "历史库存列表");
		mv.addObject(NormalExcelConstants.CLASS, BusiStockHis.class);
		mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		mv.addObject(NormalExcelConstants.DATA_LIST, busiImList);
		return mv;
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
        return super.importExcel(request, response, BusiStockHis.class);
    }

	 /**
	  * 库存数量
	  *
	  * @param busiTaskImHis
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @GetMapping(value = "/getStockHisNum")
	 public Result<?> getStockHisNum(BusiTaskImHis busiTaskImHis,
									 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									 HttpServletRequest req) {
		 Page<BusiTaskImHis> page = new Page<BusiTaskImHis>(pageNo, pageSize);
		 IPage<BusiTaskImHis> taskHisNum = busiStockHisService.getStockHisNum(page, busiTaskImHis.getMaterialCode());
		 return Result.OK(taskHisNum);
	 }
}
