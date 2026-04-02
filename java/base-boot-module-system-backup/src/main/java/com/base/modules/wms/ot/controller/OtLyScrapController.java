package com.base.modules.wms.ot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtLyScrap;
import com.base.modules.wms.ot.service.IOtLyScrapService;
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
 * @Description: ot_ly_scrap
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Api(tags="ot_ly_scrap")
@RestController
@RequestMapping("/ot/otLyScrap")
@Slf4j
public class OtLyScrapController extends BaseController<OtLyScrap, IOtLyScrapService> {
	@Autowired
	private IOtLyScrapService otLyScrapService;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;

	/**
	 * 分页列表查询
	 *
	 * @param otLyScrap
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "ot_ly_scrap-分页列表查询")
	@ApiOperation(value="ot_ly_scrap-分页列表查询", notes="ot_ly_scrap-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtLyScrap otLyScrap,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtLyScrap> queryWrapper = QueryGenerator.initQueryWrapper(otLyScrap, req.getParameterMap());
		Page<OtLyScrap> page = new Page<OtLyScrap>(pageNo, pageSize);
		IPage<OtLyScrap> pageList = otLyScrapService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otLyScrap
	 * @return
	 */
	@AutoLog(value = "ot_ly_scrap-添加")
	@ApiOperation(value="ot_ly_scrap-添加", notes="ot_ly_scrap-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtLyScrap otLyScrap) {
		otLyScrap.setScrapNo(generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_OT_LY_SCRAP,"1"));
		otLyScrapService.save(otLyScrap);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param otLyScrap
	 * @return
	 */
	@AutoLog(value = "ot_ly_scrap-编辑")
	@ApiOperation(value="ot_ly_scrap-编辑", notes="ot_ly_scrap-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtLyScrap otLyScrap) {
		otLyScrapService.updateById(otLyScrap);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "ot_ly_scrap-通过id删除")
	@ApiOperation(value="ot_ly_scrap-通过id删除", notes="ot_ly_scrap-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otLyScrapService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "ot_ly_scrap-批量删除")
	@ApiOperation(value="ot_ly_scrap-批量删除", notes="ot_ly_scrap-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otLyScrapService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "ot_ly_scrap-通过id查询")
	@ApiOperation(value="ot_ly_scrap-通过id查询", notes="ot_ly_scrap-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtLyScrap otLyScrap = otLyScrapService.getById(id);
		if(otLyScrap==null) {
			return Result.error("C188(01):[id:%s]未找到对应数据",id);
		}
		return Result.OK(otLyScrap);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otLyScrap
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtLyScrap otLyScrap) {
        return super.exportXls(request, otLyScrap, OtLyScrap.class, "ot_ly_scrap");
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
        return super.importExcel(request, response, OtLyScrap.class);
    }

}
