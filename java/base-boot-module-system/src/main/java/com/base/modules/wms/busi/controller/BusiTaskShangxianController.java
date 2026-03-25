package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiTaskShangxian;
import com.base.modules.wms.busi.service.IBusiTaskShangxianService;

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
 * @Description: 任务-上线
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="任务-上线")
@RestController
@RequestMapping("/busi/busiTaskShangxian")
@Slf4j
public class BusiTaskShangxianController extends BaseController<BusiTaskShangxian, IBusiTaskShangxianService> {
	@Autowired
	private IBusiTaskShangxianService busiTaskShangxianService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskShangxian
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务-上线-分页列表查询")
	@ApiOperation(value="任务-上线-分页列表查询", notes="任务-上线-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskShangxian busiTaskShangxian,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskShangxian> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskShangxian, req.getParameterMap());
		Page<BusiTaskShangxian> page = new Page<BusiTaskShangxian>(pageNo, pageSize);
		IPage<BusiTaskShangxian> pageList = busiTaskShangxianService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskShangxian
	 * @return
	 */
	@AutoLog(value = "任务-上线-添加")
	@ApiOperation(value="任务-上线-添加", notes="任务-上线-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskShangxian busiTaskShangxian) {
		busiTaskShangxianService.save(busiTaskShangxian);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskShangxian
	 * @return
	 */
	@AutoLog(value = "任务-上线-编辑")
	@ApiOperation(value="任务-上线-编辑", notes="任务-上线-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskShangxian busiTaskShangxian) {
		busiTaskShangxianService.updateById(busiTaskShangxian);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-上线-通过id删除")
	@ApiOperation(value="任务-上线-通过id删除", notes="任务-上线-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskShangxianService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务-上线-批量删除")
	@ApiOperation(value="任务-上线-批量删除", notes="任务-上线-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskShangxianService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-上线-通过id查询")
	@ApiOperation(value="任务-上线-通过id查询", notes="任务-上线-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskShangxian busiTaskShangxian = busiTaskShangxianService.getById(id);
		if(busiTaskShangxian==null) {
			return Result.error("C129(01):任务-上线-通过id查询,[id:%s]未找到对应数据未找到对应数据",id);
		}
		return Result.OK(busiTaskShangxian);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskShangxian
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskShangxian busiTaskShangxian) {
        return super.exportXls(request, busiTaskShangxian, BusiTaskShangxian.class, "任务-上线");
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
        return super.importExcel(request, response, BusiTaskShangxian.class);
    }

}
