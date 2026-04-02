package com.base.modules.sys.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import com.base.modules.sys.entity.MailConfig;
import com.base.modules.sys.service.IMailConfigService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 邮件基础配置
 * @Author: jeecg-boot
 * @Date:   2024-03-28
 * @Version: V1.0
 */
@Api(tags="邮件基础配置")
@RestController
@RequestMapping("/sys/mailConfig")
@Slf4j
public class MailConfigController extends BaseController<MailConfig, IMailConfigService> {
	@Autowired
	private IMailConfigService mailConfigService;

	/**
	 * 分页列表查询
	 *
	 * @param mailConfig
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "邮件基础配置-分页列表查询")
	@ApiOperation(value="邮件基础配置-分页列表查询", notes="邮件基础配置-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(MailConfig mailConfig,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<MailConfig> queryWrapper = QueryGenerator.initQueryWrapper(mailConfig, req.getParameterMap());
		Page<MailConfig> page = new Page<MailConfig>(pageNo, pageSize);
		IPage<MailConfig> pageList = mailConfigService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param mailConfig
	 * @return
	 */
	@AutoLog(value = "邮件基础配置-添加")
	@ApiOperation(value="邮件基础配置-添加", notes="邮件基础配置-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody MailConfig mailConfig) {
		mailConfigService.save(mailConfig);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param mailConfig
	 * @return
	 */
	@AutoLog(value = "邮件基础配置-编辑")
	@ApiOperation(value="邮件基础配置-编辑", notes="邮件基础配置-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody MailConfig mailConfig) {
		mailConfigService.updateById(mailConfig);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮件基础配置-通过id删除")
	@ApiOperation(value="邮件基础配置-通过id删除", notes="邮件基础配置-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		mailConfigService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "邮件基础配置-批量删除")
	@ApiOperation(value="邮件基础配置-批量删除", notes="邮件基础配置-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.mailConfigService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮件基础配置-通过id查询")
	@ApiOperation(value="邮件基础配置-通过id查询", notes="邮件基础配置-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		MailConfig mailConfig = mailConfigService.getById(id);
		if(mailConfig==null) {
			return Result.error("C026(1):未找到对应数据");
		}
		return Result.OK(mailConfig);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param mailConfig
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, MailConfig mailConfig) {
        return super.exportXls(request, mailConfig, MailConfig.class, "邮件基础配置");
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
        return super.importExcel(request, response, MailConfig.class);
    }

}
