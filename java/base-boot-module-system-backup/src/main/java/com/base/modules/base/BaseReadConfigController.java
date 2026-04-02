package com.base.modules.base;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.base.entity.BaseReadConfig;
import com.base.modules.base.service.IBaseReadConfigService;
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
 * @Description: 文件读取配置
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Api(tags="文件读取配置")
@RestController
@RequestMapping("/base/baseReadConfig")
@Slf4j
public class BaseReadConfigController extends BaseController<BaseReadConfig, IBaseReadConfigService> {
	@Autowired
	private IBaseReadConfigService baseReadConfigService;

	/**
	 * 分页列表查询
	 *
	 * @param baseReadConfig
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "文件读取配置-分页列表查询")
	@ApiOperation(value="文件读取配置-分页列表查询", notes="文件读取配置-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseReadConfig baseReadConfig,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseReadConfig> queryWrapper = QueryGenerator.initQueryWrapper(baseReadConfig, req.getParameterMap());
		Page<BaseReadConfig> page = new Page<BaseReadConfig>(pageNo, pageSize);
		IPage<BaseReadConfig> pageList = baseReadConfigService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseReadConfig
	 * @return
	 */
	@AutoLog(value = "文件读取配置-添加")
	@ApiOperation(value="文件读取配置-添加", notes="文件读取配置-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseReadConfig baseReadConfig) {
		baseReadConfigService.save(baseReadConfig);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseReadConfig
	 * @return
	 */
	@AutoLog(value = "文件读取配置-编辑")
	@ApiOperation(value="文件读取配置-编辑", notes="文件读取配置-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseReadConfig baseReadConfig) {
		baseReadConfigService.updateById(baseReadConfig);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "文件读取配置-通过id删除")
	@ApiOperation(value="文件读取配置-通过id删除", notes="文件读取配置-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseReadConfigService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "文件读取配置-批量删除")
	@ApiOperation(value="文件读取配置-批量删除", notes="文件读取配置-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseReadConfigService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "文件读取配置-通过id查询")
	@ApiOperation(value="文件读取配置-通过id查询", notes="文件读取配置-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseReadConfig baseReadConfig = baseReadConfigService.getById(id);
		if(baseReadConfig==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(baseReadConfig);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseReadConfig
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseReadConfig baseReadConfig) {
        return super.exportXls(request, baseReadConfig, BaseReadConfig.class, "文件读取配置");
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
        return super.importExcel(request, response, BaseReadConfig.class);
    }

}
