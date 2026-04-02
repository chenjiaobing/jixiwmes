package com.base.modules.wms.config.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.config.entity.ConfStrategyGrOrderBy;
import com.base.modules.wms.config.service.IConfStrategyGrOrderByService;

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
 * @Description: 配置表-策略-入库排序策略
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Api(tags="配置表-策略-入库排序策略")
@RestController
@RequestMapping("/wmsConfig/confStrategyGrOrderBy")
@Slf4j
public class ConfStrategyGrOrderByController extends BaseController<ConfStrategyGrOrderBy, IConfStrategyGrOrderByService> {
	@Autowired
	private IConfStrategyGrOrderByService confStrategyGrOrderByService;

	/**
	 * 分页列表查询
	 *
	 * @param confStrategyGrOrderBy
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "配置表-策略-入库排序策略-分页列表查询")
	@ApiOperation(value="配置表-策略-入库排序策略-分页列表查询", notes="配置表-策略-入库排序策略-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ConfStrategyGrOrderBy confStrategyGrOrderBy,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ConfStrategyGrOrderBy> queryWrapper = QueryGenerator.initQueryWrapper(confStrategyGrOrderBy, req.getParameterMap());
		Page<ConfStrategyGrOrderBy> page = new Page<ConfStrategyGrOrderBy>(pageNo, pageSize);
		IPage<ConfStrategyGrOrderBy> pageList = confStrategyGrOrderByService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param confStrategyGrOrderBy
	 * @return
	 */
	@AutoLog(value = "配置表-策略-入库排序策略-添加")
	@ApiOperation(value="配置表-策略-入库排序策略-添加", notes="配置表-策略-入库排序策略-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ConfStrategyGrOrderBy confStrategyGrOrderBy) {
		confStrategyGrOrderByService.save(confStrategyGrOrderBy);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param confStrategyGrOrderBy
	 * @return
	 */
	@AutoLog(value = "配置表-策略-入库排序策略-编辑")
	@ApiOperation(value="配置表-策略-入库排序策略-编辑", notes="配置表-策略-入库排序策略-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ConfStrategyGrOrderBy confStrategyGrOrderBy) {
		confStrategyGrOrderByService.updateById(confStrategyGrOrderBy);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-策略-入库排序策略-通过id删除")
	@ApiOperation(value="配置表-策略-入库排序策略-通过id删除", notes="配置表-策略-入库排序策略-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		confStrategyGrOrderByService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "配置表-策略-入库排序策略-批量删除")
	@ApiOperation(value="配置表-策略-入库排序策略-批量删除", notes="配置表-策略-入库排序策略-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.confStrategyGrOrderByService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-策略-入库排序策略-通过id查询")
	@ApiOperation(value="配置表-策略-入库排序策略-通过id查询", notes="配置表-策略-入库排序策略-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ConfStrategyGrOrderBy confStrategyGrOrderBy = confStrategyGrOrderByService.getById(id);
		if(confStrategyGrOrderBy==null) {
			return Result.error("C164(01):配置表-策略-入库排序策略,[id:%s]未找到对应数据",id);
		}
		return Result.OK(confStrategyGrOrderBy);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param confStrategyGrOrderBy
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ConfStrategyGrOrderBy confStrategyGrOrderBy) {
        return super.exportXls(request, confStrategyGrOrderBy, ConfStrategyGrOrderBy.class, "配置表-策略-入库排序策略");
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
        return super.importExcel(request, response, ConfStrategyGrOrderBy.class);
    }

}
