package com.base.modules.wms.ot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtLyOper;
import com.base.modules.wms.ot.service.IOtLyOperService;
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
 * @Description: 处理建议
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="处理建议")
@RestController
@RequestMapping("/ot/otLyOper")
@Slf4j
public class OtLyOperController extends BaseController<OtLyOper, IOtLyOperService> {
	@Autowired
	private IOtLyOperService otLyOperService;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;

	/**
	 * 分页列表查询
	 *
	 * @param otLyOper
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "处理建议-分页列表查询")
	@ApiOperation(value="处理建议-分页列表查询", notes="处理建议-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtLyOper otLyOper,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtLyOper> queryWrapper = QueryGenerator.initQueryWrapper(otLyOper, req.getParameterMap());
		Page<OtLyOper> page = new Page<OtLyOper>(pageNo, pageSize);
		IPage<OtLyOper> pageList = otLyOperService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otLyOper
	 * @return
	 */
	@AutoLog(value = "处理建议-添加")
	@ApiOperation(value="处理建议-添加", notes="处理建议-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtLyOper otLyOper) {
		String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_OT_LY_OPER,"1");
		otLyOper.setOperNo(no);
		otLyOperService.save(otLyOper);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otLyOper
	 * @return
	 */
	@AutoLog(value = "处理建议-编辑")
	@ApiOperation(value="处理建议-编辑", notes="处理建议-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtLyOper otLyOper) {
		otLyOperService.updateById(otLyOper);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "处理建议-通过id删除")
	@ApiOperation(value="处理建议-通过id删除", notes="处理建议-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otLyOperService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "处理建议-批量删除")
	@ApiOperation(value="处理建议-批量删除", notes="处理建议-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otLyOperService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "处理建议-通过id查询")
	@ApiOperation(value="处理建议-通过id查询", notes="处理建议-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtLyOper otLyOper = otLyOperService.getById(id);
		if(otLyOper==null) {
			return Result.error("C186(01):处理建议-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otLyOper);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otLyOper
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtLyOper otLyOper) {
        return super.exportXls(request, otLyOper, OtLyOper.class, "处理建议");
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
        return super.importExcel(request, response, OtLyOper.class);
    }

}
