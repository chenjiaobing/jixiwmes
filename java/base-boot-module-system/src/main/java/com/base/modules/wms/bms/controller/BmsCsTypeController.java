package com.base.modules.wms.bms.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.bms.entity.BmsCsType;
import com.base.modules.wms.bms.service.IBmsCsTypeService;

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
 * @Description: 费用来源类型
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="费用来源类型")
@RestController
@RequestMapping("/bms/bmsCsType")
@Slf4j
public class BmsCsTypeController extends BaseController<BmsCsType, IBmsCsTypeService> {
	@Autowired
	private IBmsCsTypeService bmsCsTypeService;

	/**
	 * 分页列表查询
	 *
	 * @param bmsCsType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "费用来源类型-分页列表查询")
	@ApiOperation(value="费用来源类型-分页列表查询", notes="费用来源类型-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BmsCsType bmsCsType,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BmsCsType> queryWrapper = QueryGenerator.initQueryWrapper(bmsCsType, req.getParameterMap());
		Page<BmsCsType> page = new Page<BmsCsType>(pageNo, pageSize);
		IPage<BmsCsType> pageList = bmsCsTypeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param bmsCsType
	 * @return
	 */
	@AutoLog(value = "费用来源类型-添加")
	@ApiOperation(value="费用来源类型-添加", notes="费用来源类型-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BmsCsType bmsCsType) {
		bmsCsTypeService.save(bmsCsType);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param bmsCsType
	 * @return
	 */
	@AutoLog(value = "费用来源类型-编辑")
	@ApiOperation(value="费用来源类型-编辑", notes="费用来源类型-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BmsCsType bmsCsType) {
		bmsCsTypeService.updateById(bmsCsType);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "费用来源类型-通过id删除")
	@ApiOperation(value="费用来源类型-通过id删除", notes="费用来源类型-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		bmsCsTypeService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "费用来源类型-批量删除")
	@ApiOperation(value="费用来源类型-批量删除", notes="费用来源类型-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.bmsCsTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "费用来源类型-通过id查询")
	@ApiOperation(value="费用来源类型-通过id查询", notes="费用来源类型-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BmsCsType bmsCsType = bmsCsTypeService.getById(id);
		if(bmsCsType==null) {
			return Result.error("C082(01):[id:%s]费用来源类型-通过id查询,未找到对应数据",id);
		}
		return Result.OK(bmsCsType);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param bmsCsType
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BmsCsType bmsCsType) {
        return super.exportXls(request, bmsCsType, BmsCsType.class, "费用来源类型");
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
        return super.importExcel(request, response, BmsCsType.class);
    }

}
