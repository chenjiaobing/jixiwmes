package com.base.modules.base;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.base.entity.BaseMailConfig;
import com.base.modules.base.service.IBaseMailConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 邮箱配置表
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Api(tags="邮箱配置表")
@RestController
@RequestMapping("/base/baseMailConfig")
@Slf4j
public class BaseMailConfigController extends BaseController<BaseMailConfig, IBaseMailConfigService> {
	@Autowired
	private IBaseMailConfigService baseMailConfigService;

	/**
	 * 分页列表查询
	 *
	 * @param baseMailConfig
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "邮箱配置表-分页列表查询")
	@ApiOperation(value="邮箱配置表-分页列表查询", notes="邮箱配置表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseMailConfig baseMailConfig,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseMailConfig> queryWrapper = QueryGenerator.initQueryWrapper(baseMailConfig, req.getParameterMap());
		Page<BaseMailConfig> page = new Page<BaseMailConfig>(pageNo, pageSize);
		IPage<BaseMailConfig> pageList = baseMailConfigService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseMailConfig
	 * @return
	 */
	@AutoLog(value = "邮箱配置表-添加")
	@ApiOperation(value="邮箱配置表-添加", notes="邮箱配置表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseMailConfig baseMailConfig) {
		baseMailConfigService.save(baseMailConfig);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseMailConfig
	 * @return
	 */
	@AutoLog(value = "邮箱配置表-编辑")
	@ApiOperation(value="邮箱配置表-编辑", notes="邮箱配置表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseMailConfig baseMailConfig) {
		baseMailConfigService.updateById(baseMailConfig);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮箱配置表-通过id删除")
	@ApiOperation(value="邮箱配置表-通过id删除", notes="邮箱配置表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseMailConfigService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "邮箱配置表-批量删除")
	@ApiOperation(value="邮箱配置表-批量删除", notes="邮箱配置表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseMailConfigService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "邮箱配置表-通过id查询")
	@ApiOperation(value="邮箱配置表-通过id查询", notes="邮箱配置表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseMailConfig baseMailConfig = baseMailConfigService.getById(id);
		if(baseMailConfig==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(baseMailConfig);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseMailConfig
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseMailConfig baseMailConfig) {
        return super.exportXls(request, baseMailConfig, BaseMailConfig.class, "邮箱配置表");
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
        return super.importExcel(request, response, BaseMailConfig.class);
    }

}
