package com.base.modules.wms.ot.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtContTaskOper;
import com.base.modules.wms.ot.service.IOtContTaskOperService;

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
 * @Description: 盛具任务-任务处理表
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="盛具任务-任务处理表")
@RestController
@RequestMapping("/ot/otContTaskOper")
@Slf4j
public class OtContTaskOperController extends BaseController<OtContTaskOper, IOtContTaskOperService> {
	@Autowired
	private IOtContTaskOperService otContTaskOperService;

	/**
	 * 分页列表查询
	 *
	 * @param otContTaskOper
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "盛具任务-任务处理表-分页列表查询")
	@ApiOperation(value="盛具任务-任务处理表-分页列表查询", notes="盛具任务-任务处理表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtContTaskOper otContTaskOper,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtContTaskOper> queryWrapper = QueryGenerator.initQueryWrapper(otContTaskOper, req.getParameterMap());
		Page<OtContTaskOper> page = new Page<OtContTaskOper>(pageNo, pageSize);
		IPage<OtContTaskOper> pageList = otContTaskOperService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otContTaskOper
	 * @return
	 */
	@AutoLog(value = "盛具任务-任务处理表-添加")
	@ApiOperation(value="盛具任务-任务处理表-添加", notes="盛具任务-任务处理表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtContTaskOper otContTaskOper) {
		otContTaskOperService.save(otContTaskOper);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otContTaskOper
	 * @return
	 */
	@AutoLog(value = "盛具任务-任务处理表-编辑")
	@ApiOperation(value="盛具任务-任务处理表-编辑", notes="盛具任务-任务处理表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtContTaskOper otContTaskOper) {
		otContTaskOperService.updateById(otContTaskOper);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "盛具任务-任务处理表-通过id删除")
	@ApiOperation(value="盛具任务-任务处理表-通过id删除", notes="盛具任务-任务处理表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otContTaskOperService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "盛具任务-任务处理表-批量删除")
	@ApiOperation(value="盛具任务-任务处理表-批量删除", notes="盛具任务-任务处理表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otContTaskOperService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "盛具任务-任务处理表-通过id查询")
	@ApiOperation(value="盛具任务-任务处理表-通过id查询", notes="盛具任务-任务处理表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtContTaskOper otContTaskOper = otContTaskOperService.getById(id);
		if(otContTaskOper==null) {
			return Result.error("C182(01):盛具任务-任务处理表,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otContTaskOper);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otContTaskOper
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtContTaskOper otContTaskOper) {
        return super.exportXls(request, otContTaskOper, OtContTaskOper.class, "盛具任务-任务处理表");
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
        return super.importExcel(request, response, OtContTaskOper.class);
    }

}
