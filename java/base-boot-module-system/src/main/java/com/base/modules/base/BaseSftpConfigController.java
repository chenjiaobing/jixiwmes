package com.base.modules.base;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.base.entity.BaseSftpConfig;
import com.base.modules.base.service.IBaseSftpConfigService;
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
 * @Description: sftp配置
 * @Author: jeecg-boot
 * @Date:   2024-05-14
 * @Version: V1.0
 */
@Api(tags="sftp配置")
@RestController
@RequestMapping("/base/baseSftpConfig")
@Slf4j
public class BaseSftpConfigController extends BaseController<BaseSftpConfig, IBaseSftpConfigService> {
	@Autowired
	private IBaseSftpConfigService baseSftpConfigService;

	/**
	 * 分页列表查询
	 *
	 * @param baseSftpConfig
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "sftp配置-分页列表查询")
	@ApiOperation(value="sftp配置-分页列表查询", notes="sftp配置-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseSftpConfig baseSftpConfig,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseSftpConfig> queryWrapper = QueryGenerator.initQueryWrapper(baseSftpConfig, req.getParameterMap());
		Page<BaseSftpConfig> page = new Page<BaseSftpConfig>(pageNo, pageSize);
		IPage<BaseSftpConfig> pageList = baseSftpConfigService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseSftpConfig
	 * @return
	 */
	@AutoLog(value = "sftp配置-添加")
	@ApiOperation(value="sftp配置-添加", notes="sftp配置-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseSftpConfig baseSftpConfig) {
		baseSftpConfigService.save(baseSftpConfig);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseSftpConfig
	 * @return
	 */
	@AutoLog(value = "sftp配置-编辑")
	@ApiOperation(value="sftp配置-编辑", notes="sftp配置-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseSftpConfig baseSftpConfig) {
		baseSftpConfigService.updateById(baseSftpConfig);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sftp配置-通过id删除")
	@ApiOperation(value="sftp配置-通过id删除", notes="sftp配置-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseSftpConfigService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "sftp配置-批量删除")
	@ApiOperation(value="sftp配置-批量删除", notes="sftp配置-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseSftpConfigService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sftp配置-通过id查询")
	@ApiOperation(value="sftp配置-通过id查询", notes="sftp配置-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseSftpConfig baseSftpConfig = baseSftpConfigService.getById(id);
		if(baseSftpConfig==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(baseSftpConfig);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseSftpConfig
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseSftpConfig baseSftpConfig) {
        return super.exportXls(request, baseSftpConfig, BaseSftpConfig.class, "sftp配置");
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
        return super.importExcel(request, response, BaseSftpConfig.class);
    }

}
