package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiTaskJiheHis;
import com.base.modules.wms.busi.service.IBusiTaskJiheHisService;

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
 * @Description: 历史任务-稽核
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="历史任务-稽核")
@RestController
@RequestMapping("/busi/busiTaskJiheHis")
@Slf4j
public class BusiTaskJiheHisController extends BaseController<BusiTaskJiheHis, IBusiTaskJiheHisService> {
	@Autowired
	private IBusiTaskJiheHisService busiTaskJiheHisService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskJiheHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "历史任务-稽核-分页列表查询")
	@ApiOperation(value="历史任务-稽核-分页列表查询", notes="历史任务-稽核-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskJiheHis busiTaskJiheHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskJiheHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskJiheHis, req.getParameterMap());
		Page<BusiTaskJiheHis> page = new Page<BusiTaskJiheHis>(pageNo, pageSize);
		IPage<BusiTaskJiheHis> pageList = busiTaskJiheHisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskJiheHis
	 * @return
	 */
	@AutoLog(value = "历史任务-稽核-添加")
	@ApiOperation(value="历史任务-稽核-添加", notes="历史任务-稽核-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskJiheHis busiTaskJiheHis) {
		busiTaskJiheHisService.save(busiTaskJiheHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskJiheHis
	 * @return
	 */
	@AutoLog(value = "历史任务-稽核-编辑")
	@ApiOperation(value="历史任务-稽核-编辑", notes="历史任务-稽核-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskJiheHis busiTaskJiheHis) {
		busiTaskJiheHisService.updateById(busiTaskJiheHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-稽核-通过id删除")
	@ApiOperation(value="历史任务-稽核-通过id删除", notes="历史任务-稽核-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskJiheHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "历史任务-稽核-批量删除")
	@ApiOperation(value="历史任务-稽核-批量删除", notes="历史任务-稽核-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskJiheHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-稽核-通过id查询")
	@ApiOperation(value="历史任务-稽核-通过id查询", notes="历史任务-稽核-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskJiheHis busiTaskJiheHis = busiTaskJiheHisService.getById(id);
		if(busiTaskJiheHis==null) {
			return Result.error("C123(01):历史任务-稽核-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskJiheHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskJiheHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskJiheHis busiTaskJiheHis) {
        return super.exportXls(request, busiTaskJiheHis, BusiTaskJiheHis.class, "历史任务-稽核");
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
        return super.importExcel(request, response, BusiTaskJiheHis.class);
    }

}
