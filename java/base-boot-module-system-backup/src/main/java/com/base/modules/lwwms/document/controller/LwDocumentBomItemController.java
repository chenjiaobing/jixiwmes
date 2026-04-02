package com.base.modules.lwwms.document.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.lwwms.document.entity.LwDocumentBomItem;
import com.base.modules.lwwms.document.service.ILwDocumentBomItemService;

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
 * @Description: 单据bom子表
 * @Author: base-boot
 * @Date:   2023-05-24
 * @Version: V1.0
 */
@Api(tags="单据bom子表")
@RestController
@RequestMapping("/document1/lwDocumentBomItem")
@Slf4j
public class LwDocumentBomItemController extends BaseController<LwDocumentBomItem, ILwDocumentBomItemService> {
	@Autowired
	private ILwDocumentBomItemService lwDocumentBomItemService;

	/**
	 * 分页列表查询
	 *
	 * @param lwDocumentBomItem
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "单据bom子表-分页列表查询")
	@ApiOperation(value="单据bom子表-分页列表查询", notes="单据bom子表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(LwDocumentBomItem lwDocumentBomItem,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<LwDocumentBomItem> queryWrapper = QueryGenerator.initQueryWrapper(lwDocumentBomItem, req.getParameterMap());
		Page<LwDocumentBomItem> page = new Page<LwDocumentBomItem>(pageNo, pageSize);
		IPage<LwDocumentBomItem> pageList = lwDocumentBomItemService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param lwDocumentBomItem
	 * @return
	 */
	@AutoLog(value = "单据bom子表-添加")
	@ApiOperation(value="单据bom子表-添加", notes="单据bom子表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody LwDocumentBomItem lwDocumentBomItem) {
		lwDocumentBomItemService.save(lwDocumentBomItem);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param lwDocumentBomItem
	 * @return
	 */
	@AutoLog(value = "单据bom子表-编辑")
	@ApiOperation(value="单据bom子表-编辑", notes="单据bom子表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody LwDocumentBomItem lwDocumentBomItem) {
		lwDocumentBomItemService.updateById(lwDocumentBomItem);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单据bom子表-通过id删除")
	@ApiOperation(value="单据bom子表-通过id删除", notes="单据bom子表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		lwDocumentBomItemService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "单据bom子表-批量删除")
	@ApiOperation(value="单据bom子表-批量删除", notes="单据bom子表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.lwDocumentBomItemService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单据bom子表-通过id查询")
	@ApiOperation(value="单据bom子表-通过id查询", notes="单据bom子表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		LwDocumentBomItem lwDocumentBomItem = lwDocumentBomItemService.getById(id);
		if(lwDocumentBomItem==null) {
			return Result.error("C017(01):未找到对应数据");
		}
		return Result.OK(lwDocumentBomItem);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param lwDocumentBomItem
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LwDocumentBomItem lwDocumentBomItem) {
        return super.exportXls(request, lwDocumentBomItem, LwDocumentBomItem.class, "单据bom子表");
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
        return super.importExcel(request, response, LwDocumentBomItem.class);
    }

}
