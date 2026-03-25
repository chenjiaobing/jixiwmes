package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiTaskJiagongHis;
import com.base.modules.wms.busi.service.IBusiTaskJiagongHisService;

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
 * @Description: 历史任务-加工
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="历史任务-加工")
@RestController
@RequestMapping("/busi/busiTaskJiagongHis")
@Slf4j
public class BusiTaskJiagongHisController extends BaseController<BusiTaskJiagongHis, IBusiTaskJiagongHisService> {
	@Autowired
	private IBusiTaskJiagongHisService busiTaskJiagongHisService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskJiagongHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "历史任务-加工-分页列表查询")
	@ApiOperation(value="历史任务-加工-分页列表查询", notes="历史任务-加工-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskJiagongHis busiTaskJiagongHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskJiagongHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskJiagongHis, req.getParameterMap());
		Page<BusiTaskJiagongHis> page = new Page<BusiTaskJiagongHis>(pageNo, pageSize);
		IPage<BusiTaskJiagongHis> pageList = busiTaskJiagongHisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskJiagongHis
	 * @return
	 */
	@AutoLog(value = "历史任务-加工-添加")
	@ApiOperation(value="历史任务-加工-添加", notes="历史任务-加工-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskJiagongHis busiTaskJiagongHis) {
		busiTaskJiagongHisService.save(busiTaskJiagongHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskJiagongHis
	 * @return
	 */
	@AutoLog(value = "历史任务-加工-编辑")
	@ApiOperation(value="历史任务-加工-编辑", notes="历史任务-加工-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskJiagongHis busiTaskJiagongHis) {
		busiTaskJiagongHisService.updateById(busiTaskJiagongHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-加工-通过id删除")
	@ApiOperation(value="历史任务-加工-通过id删除", notes="历史任务-加工-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskJiagongHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "历史任务-加工-批量删除")
	@ApiOperation(value="历史任务-加工-批量删除", notes="历史任务-加工-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskJiagongHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-加工-通过id查询")
	@ApiOperation(value="历史任务-加工-通过id查询", notes="历史任务-加工-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskJiagongHis busiTaskJiagongHis = busiTaskJiagongHisService.getById(id);
		if(busiTaskJiagongHis==null) {
			return Result.error("C121(01):历史任务-加工-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskJiagongHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskJiagongHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskJiagongHis busiTaskJiagongHis) {
        return super.exportXls(request, busiTaskJiagongHis, BusiTaskJiagongHis.class, "历史任务-加工");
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
        return super.importExcel(request, response, BusiTaskJiagongHis.class);
    }

}
