package com.base.boot.basecloud.wms.basic.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.basic.entity.BaseAuthMana;
import com.base.boot.basecloud.wms.basic.service.IBaseAuthManaService;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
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
 * @Description: 授权人管理
 * @Author: base-boot
 * @Date:   2022-04-18
 * @Version: V1.0
 */
@Api(tags="授权人管理")
@RestController
@RequestMapping("/base/baseAuthMana")
@Slf4j
public class BaseAuthManaController extends BaseController<BaseAuthMana, IBaseAuthManaService> {
	@Autowired
	private IBaseAuthManaService baseAuthManaService;
	@Autowired
	private WmsGenerateCodeUtil generateCodeUtil;

	/**
	 * 分页列表查询
	 *
	 * @param baseAuthMana
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "授权人管理-分页列表查询")
	@ApiOperation(value="授权人管理-分页列表查询", notes="授权人管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseAuthMana baseAuthMana,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseAuthMana> queryWrapper = QueryGenerator.initQueryWrapper(baseAuthMana, req.getParameterMap());
		Page<BaseAuthMana> page = new Page<BaseAuthMana>(pageNo, pageSize);
		IPage<BaseAuthMana> pageList = baseAuthManaService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseAuthMana
	 * @return
	 */
	@AutoLog(value = "授权人管理-添加")
	@ApiOperation(value="授权人管理-添加", notes="授权人管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseAuthMana baseAuthMana) {
		String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BASE_AUTH_MANA, "10");
		baseAuthMana.setAuthNo(code);
		baseAuthManaService.save(baseAuthMana);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseAuthMana
	 * @return
	 */
	@AutoLog(value = "授权人管理-编辑")
	@ApiOperation(value="授权人管理-编辑", notes="授权人管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseAuthMana baseAuthMana) {
		baseAuthManaService.updateById(baseAuthMana);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "授权人管理-通过id删除")
	@ApiOperation(value="授权人管理-通过id删除", notes="授权人管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseAuthManaService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "授权人管理-批量删除")
	@ApiOperation(value="授权人管理-批量删除", notes="授权人管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseAuthManaService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "授权人管理-通过id查询")
	@ApiOperation(value="授权人管理-通过id查询", notes="授权人管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseAuthMana baseAuthMana = baseAuthManaService.getById(id);
		if(baseAuthMana==null) {
			return Result.error("C054(01):授权人管理-通过id查询,未找到对应数据");
		}
		return Result.OK(baseAuthMana);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseAuthMana
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseAuthMana baseAuthMana) {
        return super.exportXls(request, baseAuthMana, BaseAuthMana.class, "授权人管理");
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
        return super.importExcel(request, response, BaseAuthMana.class);
    }

}
