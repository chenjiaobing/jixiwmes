package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiTaskShengjuHis;
import com.base.modules.wms.busi.service.IBusiTaskShengjuHisService;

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
 * @Description: 历史任务-盛具回空
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="历史任务-盛具回空")
@RestController
@RequestMapping("/busi/busiTaskShengjuHis")
@Slf4j
public class BusiTaskShengjuHisController extends BaseController<BusiTaskShengjuHis, IBusiTaskShengjuHisService> {
	@Autowired
	private IBusiTaskShengjuHisService busiTaskShengjuHisService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskShengjuHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "历史任务-盛具回空-分页列表查询")
	@ApiOperation(value="历史任务-盛具回空-分页列表查询", notes="历史任务-盛具回空-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskShengjuHis busiTaskShengjuHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskShengjuHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskShengjuHis, req.getParameterMap());
		Page<BusiTaskShengjuHis> page = new Page<BusiTaskShengjuHis>(pageNo, pageSize);
		IPage<BusiTaskShengjuHis> pageList = busiTaskShengjuHisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskShengjuHis
	 * @return
	 */
	@AutoLog(value = "历史任务-盛具回空-添加")
	@ApiOperation(value="历史任务-盛具回空-添加", notes="历史任务-盛具回空-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskShengjuHis busiTaskShengjuHis) {
		busiTaskShengjuHisService.save(busiTaskShengjuHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskShengjuHis
	 * @return
	 */
	@AutoLog(value = "历史任务-盛具回空-编辑")
	@ApiOperation(value="历史任务-盛具回空-编辑", notes="历史任务-盛具回空-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskShengjuHis busiTaskShengjuHis) {
		busiTaskShengjuHisService.updateById(busiTaskShengjuHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-盛具回空-通过id删除")
	@ApiOperation(value="历史任务-盛具回空-通过id删除", notes="历史任务-盛具回空-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskShengjuHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "历史任务-盛具回空-批量删除")
	@ApiOperation(value="历史任务-盛具回空-批量删除", notes="历史任务-盛具回空-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskShengjuHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-盛具回空-通过id查询")
	@ApiOperation(value="历史任务-盛具回空-通过id查询", notes="历史任务-盛具回空-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskShengjuHis busiTaskShengjuHis = busiTaskShengjuHisService.getById(id);
		if(busiTaskShengjuHis==null) {
			return Result.error("C132(01):历史任务-盛具回空-通过id查询,[id:%s]未找到对应数据未找到对应数据",id);
		}
		return Result.OK(busiTaskShengjuHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskShengjuHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskShengjuHis busiTaskShengjuHis) {
        return super.exportXls(request, busiTaskShengjuHis, BusiTaskShengjuHis.class, "历史任务-盛具回空");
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
        return super.importExcel(request, response, BusiTaskShengjuHis.class);
    }

}
