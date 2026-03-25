package com.base.modules.wms.cont.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.cont.entity.ContYjRule;
import com.base.modules.wms.cont.service.IContYjRuleService;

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
 * @Description: 预警规则
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="预警规则")
@RestController
@RequestMapping("/cont/contYjRule")
@Slf4j
public class ContYjRuleController extends BaseController<ContYjRule, IContYjRuleService> {
	@Autowired
	private IContYjRuleService contYjRuleService;

	/**
	 * 分页列表查询
	 *
	 * @param contYjRule
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "预警规则-分页列表查询")
	@ApiOperation(value="预警规则-分页列表查询", notes="预警规则-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ContYjRule contYjRule,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ContYjRule> queryWrapper = QueryGenerator.initQueryWrapper(contYjRule, req.getParameterMap());
		Page<ContYjRule> page = new Page<ContYjRule>(pageNo, pageSize);
		IPage<ContYjRule> pageList = contYjRuleService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param contYjRule
	 * @return
	 */
	@AutoLog(value = "预警规则-添加")
	@ApiOperation(value="预警规则-添加", notes="预警规则-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ContYjRule contYjRule) {
		contYjRuleService.save(contYjRule);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param contYjRule
	 * @return
	 */
	@AutoLog(value = "预警规则-编辑")
	@ApiOperation(value="预警规则-编辑", notes="预警规则-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ContYjRule contYjRule) {
		contYjRuleService.updateById(contYjRule);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预警规则-通过id删除")
	@ApiOperation(value="预警规则-通过id删除", notes="预警规则-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		contYjRuleService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "预警规则-批量删除")
	@ApiOperation(value="预警规则-批量删除", notes="预警规则-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.contYjRuleService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预警规则-通过id查询")
	@ApiOperation(value="预警规则-通过id查询", notes="预警规则-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ContYjRule contYjRule = contYjRuleService.getById(id);
		if(contYjRule==null) {
			return Result.error("C176(01):预警规则,[id:%s]未找到对应数据",id);
		}
		return Result.OK(contYjRule);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param contYjRule
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ContYjRule contYjRule) {
        return super.exportXls(request, contYjRule, ContYjRule.class, "预警规则");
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
        return super.importExcel(request, response, ContYjRule.class);
    }

}
