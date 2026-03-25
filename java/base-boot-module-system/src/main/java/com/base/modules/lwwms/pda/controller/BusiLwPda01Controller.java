package com.base.modules.lwwms.pda.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.lwwms.pda.service.IBusiLwPda01Service;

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
 * @Description: busi_lw_pda01
 * @Author: base-boot
 * @Date:   2023-06-08
 * @Version: V1.0
 */
@Api(tags="busi_lw_pda01")
@RestController
@RequestMapping("/pda/busiLwPda01")
@Slf4j
public class BusiLwPda01Controller extends BaseController<BusiLwPda01, IBusiLwPda01Service> {
	@Autowired
	private IBusiLwPda01Service busiLwPda01Service;

	/**
	 * 分页列表查询
	 *
	 * @param busiLwPda01
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01-分页列表查询")
	@ApiOperation(value="busi_lw_pda01-分页列表查询", notes="busi_lw_pda01-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiLwPda01 busiLwPda01,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiLwPda01> queryWrapper = QueryGenerator.initQueryWrapper(busiLwPda01, req.getParameterMap());
		Page<BusiLwPda01> page = new Page<BusiLwPda01>(pageNo, pageSize);
		IPage<BusiLwPda01> pageList = busiLwPda01Service.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiLwPda01
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01-添加")
	@ApiOperation(value="busi_lw_pda01-添加", notes="busi_lw_pda01-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiLwPda01 busiLwPda01) {
		busiLwPda01Service.save(busiLwPda01);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiLwPda01
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01-编辑")
	@ApiOperation(value="busi_lw_pda01-编辑", notes="busi_lw_pda01-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiLwPda01 busiLwPda01) {
		busiLwPda01Service.updateById(busiLwPda01);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01-通过id删除")
	@ApiOperation(value="busi_lw_pda01-通过id删除", notes="busi_lw_pda01-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiLwPda01Service.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01-批量删除")
	@ApiOperation(value="busi_lw_pda01-批量删除", notes="busi_lw_pda01-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiLwPda01Service.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_lw_pda01-通过id查询")
	@ApiOperation(value="busi_lw_pda01-通过id查询", notes="busi_lw_pda01-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiLwPda01 busiLwPda01 = busiLwPda01Service.getById(id);
		if(busiLwPda01==null) {
			return Result.error("C018(01):未找到对应数据");
		}
		return Result.OK(busiLwPda01);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiLwPda01
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiLwPda01 busiLwPda01) {
        return super.exportXls(request, busiLwPda01, BusiLwPda01.class, "busi_lw_pda01");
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
        return super.importExcel(request, response, BusiLwPda01.class);
    }

}
