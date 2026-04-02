package com.base.modules.wms.ot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtLyNgreason;
import com.base.modules.wms.ot.service.IOtLyNgreasonService;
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
 * @Description: 不良原因
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="不良原因")
@RestController
@RequestMapping("/ot/otLyNgreason")
@Slf4j
public class OtLyNgreasonController extends BaseController<OtLyNgreason, IOtLyNgreasonService> {
	@Autowired
	private IOtLyNgreasonService otLyNgreasonService;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;

	/**
	 * 分页列表查询
	 *
	 * @param otLyNgreason
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "不良原因-分页列表查询")
	@ApiOperation(value="不良原因-分页列表查询", notes="不良原因-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtLyNgreason otLyNgreason,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtLyNgreason> queryWrapper = QueryGenerator.initQueryWrapper(otLyNgreason, req.getParameterMap());
		Page<OtLyNgreason> page = new Page<OtLyNgreason>(pageNo, pageSize);
		IPage<OtLyNgreason> pageList = otLyNgreasonService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otLyNgreason
	 * @return
	 */
	@AutoLog(value = "不良原因-添加")
	@ApiOperation(value="不良原因-添加", notes="不良原因-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtLyNgreason otLyNgreason) {
		String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_OT_LY_NG_REASON,"1");
		otLyNgreason.setNgNo(no);
		otLyNgreasonService.save(otLyNgreason);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otLyNgreason
	 * @return
	 */
	@AutoLog(value = "不良原因-编辑")
	@ApiOperation(value="不良原因-编辑", notes="不良原因-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtLyNgreason otLyNgreason) {
		otLyNgreasonService.updateById(otLyNgreason);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "不良原因-通过id删除")
	@ApiOperation(value="不良原因-通过id删除", notes="不良原因-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otLyNgreasonService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "不良原因-批量删除")
	@ApiOperation(value="不良原因-批量删除", notes="不良原因-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otLyNgreasonService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "不良原因-通过id查询")
	@ApiOperation(value="不良原因-通过id查询", notes="不良原因-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtLyNgreason otLyNgreason = otLyNgreasonService.getById(id);
		if(otLyNgreason==null) {
			return Result.error("C185(01):不良原因-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otLyNgreason);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otLyNgreason
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtLyNgreason otLyNgreason) {
        return super.exportXls(request, otLyNgreason, OtLyNgreason.class, "不良原因");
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
        return super.importExcel(request, response, OtLyNgreason.class);
    }

}
