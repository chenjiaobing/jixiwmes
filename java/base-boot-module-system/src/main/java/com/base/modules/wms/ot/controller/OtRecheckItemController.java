package com.base.modules.wms.ot.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtRecheckItem;
import com.base.modules.wms.ot.service.IOtRecheckItemService;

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
 * @Description: 稽核编码表
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="稽核编码表")
@RestController
@RequestMapping("/ot/otRecheckItem")
@Slf4j
public class OtRecheckItemController extends BaseController<OtRecheckItem, IOtRecheckItemService> {
	@Autowired
	private IOtRecheckItemService otRecheckItemService;

	/**
	 * 分页列表查询
	 *
	 * @param otRecheckItem
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "稽核编码表-分页列表查询")
	@ApiOperation(value="稽核编码表-分页列表查询", notes="稽核编码表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtRecheckItem otRecheckItem,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtRecheckItem> queryWrapper = QueryGenerator.initQueryWrapper(otRecheckItem, req.getParameterMap());
		Page<OtRecheckItem> page = new Page<OtRecheckItem>(pageNo, pageSize);
		IPage<OtRecheckItem> pageList = otRecheckItemService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otRecheckItem
	 * @return
	 */
	@AutoLog(value = "稽核编码表-添加")
	@ApiOperation(value="稽核编码表-添加", notes="稽核编码表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtRecheckItem otRecheckItem) {
		otRecheckItemService.save(otRecheckItem);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otRecheckItem
	 * @return
	 */
	@AutoLog(value = "稽核编码表-编辑")
	@ApiOperation(value="稽核编码表-编辑", notes="稽核编码表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtRecheckItem otRecheckItem) {
		otRecheckItemService.updateById(otRecheckItem);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "稽核编码表-通过id删除")
	@ApiOperation(value="稽核编码表-通过id删除", notes="稽核编码表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otRecheckItemService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "稽核编码表-批量删除")
	@ApiOperation(value="稽核编码表-批量删除", notes="稽核编码表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otRecheckItemService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "稽核编码表-通过id查询")
	@ApiOperation(value="稽核编码表-通过id查询", notes="稽核编码表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtRecheckItem otRecheckItem = otRecheckItemService.getById(id);
		if(otRecheckItem==null) {
			return Result.error("C195(01):稽核编码表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otRecheckItem);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otRecheckItem
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtRecheckItem otRecheckItem) {
        return super.exportXls(request, otRecheckItem, OtRecheckItem.class, "稽核编码表");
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
        return super.importExcel(request, response, OtRecheckItem.class);
    }

}
