package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiTaskGuiweiHis;
import com.base.modules.wms.busi.service.IBusiTaskGuiweiHisService;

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
 * @Description: 历史任务-归位
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="历史任务-归位")
@RestController
@RequestMapping("/busi/busiTaskGuiweiHis")
@Slf4j
public class BusiTaskGuiweiHisController extends BaseController<BusiTaskGuiweiHis, IBusiTaskGuiweiHisService> {
	@Autowired
	private IBusiTaskGuiweiHisService busiTaskGuiweiHisService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskGuiweiHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "历史任务-归位-分页列表查询")
	@ApiOperation(value="历史任务-归位-分页列表查询", notes="历史任务-归位-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskGuiweiHis busiTaskGuiweiHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskGuiweiHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskGuiweiHis, req.getParameterMap());
		Page<BusiTaskGuiweiHis> page = new Page<BusiTaskGuiweiHis>(pageNo, pageSize);
		IPage<BusiTaskGuiweiHis> pageList = busiTaskGuiweiHisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskGuiweiHis
	 * @return
	 */
	@AutoLog(value = "历史任务-归位-添加")
	@ApiOperation(value="历史任务-归位-添加", notes="历史任务-归位-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskGuiweiHis busiTaskGuiweiHis) {
		busiTaskGuiweiHisService.save(busiTaskGuiweiHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskGuiweiHis
	 * @return
	 */
	@AutoLog(value = "历史任务-归位-编辑")
	@ApiOperation(value="历史任务-归位-编辑", notes="历史任务-归位-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskGuiweiHis busiTaskGuiweiHis) {
		busiTaskGuiweiHisService.updateById(busiTaskGuiweiHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-归位-通过id删除")
	@ApiOperation(value="历史任务-归位-通过id删除", notes="历史任务-归位-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskGuiweiHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "历史任务-归位-批量删除")
	@ApiOperation(value="历史任务-归位-批量删除", notes="历史任务-归位-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskGuiweiHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-归位-通过id查询")
	@ApiOperation(value="历史任务-归位-通过id查询", notes="历史任务-归位-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskGuiweiHis busiTaskGuiweiHis = busiTaskGuiweiHisService.getById(id);
		if(busiTaskGuiweiHis==null) {
			return Result.error("C117(01):历史任务-归位-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskGuiweiHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskGuiweiHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskGuiweiHis busiTaskGuiweiHis) {
        return super.exportXls(request, busiTaskGuiweiHis, BusiTaskGuiweiHis.class, "历史任务-归位");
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
        return super.importExcel(request, response, BusiTaskGuiweiHis.class);
    }

}
