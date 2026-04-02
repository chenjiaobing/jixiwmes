package com.base.modules.wms.di.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.di.entity.DiItRule;
import com.base.modules.wms.di.service.IDiItRuleService;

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
 * @Description: 采集规则
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="采集规则")
@RestController
@RequestMapping("/di/diItRule")
@Slf4j
public class DiItRuleController extends BaseController<DiItRule, IDiItRuleService> {
	@Autowired
	private IDiItRuleService diItRuleService;

	/**
	 * 分页列表查询
	 *
	 * @param diItRule
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "采集规则-分页列表查询")
	@ApiOperation(value="采集规则-分页列表查询", notes="采集规则-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(DiItRule diItRule,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<DiItRule> queryWrapper = QueryGenerator.initQueryWrapper(diItRule, req.getParameterMap());
		Page<DiItRule> page = new Page<DiItRule>(pageNo, pageSize);
		IPage<DiItRule> pageList = diItRuleService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param diItRule
	 * @return
	 */
	@AutoLog(value = "采集规则-添加")
	@ApiOperation(value="采集规则-添加", notes="采集规则-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody DiItRule diItRule) {
		diItRuleService.save(diItRule);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param diItRule
	 * @return
	 */
	@AutoLog(value = "采集规则-编辑")
	@ApiOperation(value="采集规则-编辑", notes="采集规则-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody DiItRule diItRule) {
		diItRuleService.updateById(diItRule);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采集规则-通过id删除")
	@ApiOperation(value="采集规则-通过id删除", notes="采集规则-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		diItRuleService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "采集规则-批量删除")
	@ApiOperation(value="采集规则-批量删除", notes="采集规则-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.diItRuleService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采集规则-通过id查询")
	@ApiOperation(value="采集规则-通过id查询", notes="采集规则-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		DiItRule diItRule = diItRuleService.getById(id);
		if(diItRule==null) {
			return Result.error("C180(01):采集规则,[id:%s]未找到对应数据",id);
		}
		return Result.OK(diItRule);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param diItRule
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, DiItRule diItRule) {
        return super.exportXls(request, diItRule, DiItRule.class, "采集规则");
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
        return super.importExcel(request, response, DiItRule.class);
    }

}
