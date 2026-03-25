package com.base.modules.wms.config.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.config.entity.ConfChkUnit;
import com.base.modules.wms.config.service.IConfChkUnitService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.util.GenerateCodeUtil;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 配置表-盘点-定义盘点缺省值
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Api(tags="配置表-盘点-定义盘点缺省值")
@RestController
@RequestMapping("/wmsConfig/confChkUnit")
@Slf4j
public class ConfChkUnitController extends BaseController<ConfChkUnit, IConfChkUnitService> {
	@Autowired
	private IConfChkUnitService confChkUnitService;
	 @Autowired
	 private GenerateCodeUtil generateCodeUtil;
	/**
	 * 分页列表查询
	 *
	 * @param confChkUnit
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "配置表-盘点-定义盘点缺省值-分页列表查询")
	@ApiOperation(value="配置表-盘点-定义盘点缺省值-分页列表查询", notes="配置表-盘点-定义盘点缺省值-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ConfChkUnit confChkUnit,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ConfChkUnit> queryWrapper = QueryGenerator.initQueryWrapper(confChkUnit, req.getParameterMap());
		Page<ConfChkUnit> page = new Page<ConfChkUnit>(pageNo, pageSize);
		IPage<ConfChkUnit> pageList = confChkUnitService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param confChkUnit
	 * @return
	 */
	@AutoLog(value = "配置表-盘点-定义盘点缺省值-添加")
	@ApiOperation(value="配置表-盘点-定义盘点缺省值-添加", notes="配置表-盘点-定义盘点缺省值-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ConfChkUnit confChkUnit) {
		confChkUnitService.save(confChkUnit);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param confChkUnit
	 * @return
	 */
	@AutoLog(value = "配置表-盘点-定义盘点缺省值-编辑")
	@ApiOperation(value="配置表-盘点-定义盘点缺省值-编辑", notes="配置表-盘点-定义盘点缺省值-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ConfChkUnit confChkUnit) {
		confChkUnitService.updateById(confChkUnit);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-盘点-定义盘点缺省值-通过id删除")
	@ApiOperation(value="配置表-盘点-定义盘点缺省值-通过id删除", notes="配置表-盘点-定义盘点缺省值-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		confChkUnitService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "配置表-盘点-定义盘点缺省值-批量删除")
	@ApiOperation(value="配置表-盘点-定义盘点缺省值-批量删除", notes="配置表-盘点-定义盘点缺省值-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.confChkUnitService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-盘点-定义盘点缺省值-通过id查询")
	@ApiOperation(value="配置表-盘点-定义盘点缺省值-通过id查询", notes="配置表-盘点-定义盘点缺省值-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ConfChkUnit confChkUnit = confChkUnitService.getById(id);
		if(confChkUnit==null) {
			return Result.error("C153(01):[id:%s]未找到对应数据",id);
		}
		return Result.OK(confChkUnit);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param confChkUnit
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ConfChkUnit confChkUnit) {
        return super.exportXls(request, confChkUnit, ConfChkUnit.class, "配置表-盘点-定义盘点缺省值");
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
        return super.importExcel(request, response, ConfChkUnit.class);
    }

}
