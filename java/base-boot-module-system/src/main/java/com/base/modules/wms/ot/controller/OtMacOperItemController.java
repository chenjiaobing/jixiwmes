package com.base.modules.wms.ot.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtMacOperItem;
import com.base.modules.wms.ot.service.IOtMacOperItemService;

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
 * @Description: 任务处理项目表
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="任务处理项目表")
@RestController
@RequestMapping("/ot/otMacOperItem")
@Slf4j
public class OtMacOperItemController extends BaseController<OtMacOperItem, IOtMacOperItemService> {
	@Autowired
	private IOtMacOperItemService otMacOperItemService;

	/**
	 * 分页列表查询
	 *
	 * @param otMacOperItem
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务处理项目表-分页列表查询")
	@ApiOperation(value="任务处理项目表-分页列表查询", notes="任务处理项目表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtMacOperItem otMacOperItem,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtMacOperItem> queryWrapper = QueryGenerator.initQueryWrapper(otMacOperItem, req.getParameterMap());
		Page<OtMacOperItem> page = new Page<OtMacOperItem>(pageNo, pageSize);
		IPage<OtMacOperItem> pageList = otMacOperItemService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otMacOperItem
	 * @return
	 */
	@AutoLog(value = "任务处理项目表-添加")
	@ApiOperation(value="任务处理项目表-添加", notes="任务处理项目表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtMacOperItem otMacOperItem) {
		otMacOperItemService.save(otMacOperItem);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otMacOperItem
	 * @return
	 */
	@AutoLog(value = "任务处理项目表-编辑")
	@ApiOperation(value="任务处理项目表-编辑", notes="任务处理项目表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtMacOperItem otMacOperItem) {
		otMacOperItemService.updateById(otMacOperItem);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务处理项目表-通过id删除")
	@ApiOperation(value="任务处理项目表-通过id删除", notes="任务处理项目表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otMacOperItemService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务处理项目表-批量删除")
	@ApiOperation(value="任务处理项目表-批量删除", notes="任务处理项目表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otMacOperItemService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务处理项目表-通过id查询")
	@ApiOperation(value="任务处理项目表-通过id查询", notes="任务处理项目表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtMacOperItem otMacOperItem = otMacOperItemService.getById(id);
		if(otMacOperItem==null) {
			return Result.error("C192(01):任务处理项目表,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otMacOperItem);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otMacOperItem
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtMacOperItem otMacOperItem) {
        return super.exportXls(request, otMacOperItem, OtMacOperItem.class, "任务处理项目表");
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
        return super.importExcel(request, response, OtMacOperItem.class);
    }

}
