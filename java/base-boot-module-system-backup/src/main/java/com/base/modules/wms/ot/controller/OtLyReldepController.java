package com.base.modules.wms.ot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtLyReldep;
import com.base.modules.wms.ot.service.IOtLyReldepService;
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
 * @Description: 责任单位
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="责任单位")
@RestController
@RequestMapping("/ot/otLyReldep")
@Slf4j
public class OtLyReldepController extends BaseController<OtLyReldep, IOtLyReldepService> {
	@Autowired
	private IOtLyReldepService otLyReldepService;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;

	/**
	 * 分页列表查询
	 *
	 * @param otLyReldep
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "责任单位-分页列表查询")
	@ApiOperation(value="责任单位-分页列表查询", notes="责任单位-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtLyReldep otLyReldep,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtLyReldep> queryWrapper = QueryGenerator.initQueryWrapper(otLyReldep, req.getParameterMap());
		Page<OtLyReldep> page = new Page<OtLyReldep>(pageNo, pageSize);
		IPage<OtLyReldep> pageList = otLyReldepService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otLyReldep
	 * @return
	 */
	@AutoLog(value = "责任单位-添加")
	@ApiOperation(value="责任单位-添加", notes="责任单位-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtLyReldep otLyReldep) {
		String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_OT_LY_RELDEP,"1");
		otLyReldep.setRelDepNo(no);
		otLyReldepService.save(otLyReldep);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otLyReldep
	 * @return
	 */
	@AutoLog(value = "责任单位-编辑")
	@ApiOperation(value="责任单位-编辑", notes="责任单位-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtLyReldep otLyReldep) {
		otLyReldepService.updateById(otLyReldep);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "责任单位-通过id删除")
	@ApiOperation(value="责任单位-通过id删除", notes="责任单位-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otLyReldepService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "责任单位-批量删除")
	@ApiOperation(value="责任单位-批量删除", notes="责任单位-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otLyReldepService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "责任单位-通过id查询")
	@ApiOperation(value="责任单位-通过id查询", notes="责任单位-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtLyReldep otLyReldep = otLyReldepService.getById(id);
		if(otLyReldep==null) {
			return Result.error("C187(01):责任单位-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otLyReldep);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otLyReldep
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtLyReldep otLyReldep) {
        return super.exportXls(request, otLyReldep, OtLyReldep.class, "责任单位");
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
        return super.importExcel(request, response, OtLyReldep.class);
    }

}
