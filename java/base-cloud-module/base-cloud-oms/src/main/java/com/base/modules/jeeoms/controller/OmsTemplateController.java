package com.base.modules.jeeoms.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeeoms.entity.OmsTemplate;
import com.base.modules.jeeoms.service.IOmsTemplateService;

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
 * @Description: oms_template
 * @Author: base-boot
 * @Date:   2023-02-10
 * @Version: V1.0
 */
@Api(tags="oms_template")
@RestController
@RequestMapping("/jeeoms/omsTemplate")
@Slf4j
public class OmsTemplateController extends BaseController<OmsTemplate, IOmsTemplateService> {
	@Autowired
	private IOmsTemplateService omsTemplateService;

	/**
	 * 分页列表查询
	 *
	 * @param omsTemplate
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "oms_template-分页列表查询")
	@ApiOperation(value="oms_template-分页列表查询", notes="oms_template-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsTemplate omsTemplate,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsTemplate> queryWrapper = QueryGenerator.initQueryWrapper(omsTemplate, req.getParameterMap());
		Page<OmsTemplate> page = new Page<OmsTemplate>(pageNo, pageSize);
		IPage<OmsTemplate> pageList = omsTemplateService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsTemplate
	 * @return
	 */
	@AutoLog(value = "oms_template-添加")
	@ApiOperation(value="oms_template-添加", notes="oms_template-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsTemplate omsTemplate) {
		omsTemplateService.save(omsTemplate);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsTemplate
	 * @return
	 */
	@AutoLog(value = "oms_template-编辑")
	@ApiOperation(value="oms_template-编辑", notes="oms_template-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsTemplate omsTemplate) {
		omsTemplateService.updateById(omsTemplate);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_template-通过id删除")
	@ApiOperation(value="oms_template-通过id删除", notes="oms_template-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsTemplateService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "oms_template-批量删除")
	@ApiOperation(value="oms_template-批量删除", notes="oms_template-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsTemplateService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_template-通过id查询")
	@ApiOperation(value="oms_template-通过id查询", notes="oms_template-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsTemplate omsTemplate = omsTemplateService.getById(id);
		if(omsTemplate==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(omsTemplate);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsTemplate
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsTemplate omsTemplate) {
        return super.exportXls(request, omsTemplate, OmsTemplate.class, "oms_template");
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
        return super.importExcel(request, response, OmsTemplate.class);
    }

}
