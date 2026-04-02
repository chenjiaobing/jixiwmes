package com.base.modules.wms.sps.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.service.ISpsAgvAddrService;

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
 * @Description: AGV小车位置站点路线表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Api(tags="AGV小车位置站点路线表")
@RestController
@RequestMapping("/sps/spsAgvAddr")
@Slf4j
public class SpsAgvAddrController extends BaseController<SpsAgvAddr, ISpsAgvAddrService> {
	@Autowired
	private ISpsAgvAddrService spsAgvAddrService;

	/**
	 * 分页列表查询
	 *
	 * @param spsAgvAddr
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "AGV小车位置站点路线表-分页列表查询")
	@ApiOperation(value="AGV小车位置站点路线表-分页列表查询", notes="AGV小车位置站点路线表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(SpsAgvAddr spsAgvAddr,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SpsAgvAddr> queryWrapper = QueryGenerator.initQueryWrapper(spsAgvAddr, req.getParameterMap());
		Page<SpsAgvAddr> page = new Page<SpsAgvAddr>(pageNo, pageSize);
		IPage<SpsAgvAddr> pageList = spsAgvAddrService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param spsAgvAddr
	 * @return
	 */
	@AutoLog(value = "AGV小车位置站点路线表-添加")
	@ApiOperation(value="AGV小车位置站点路线表-添加", notes="AGV小车位置站点路线表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody SpsAgvAddr spsAgvAddr) {
		spsAgvAddrService.save(spsAgvAddr);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param spsAgvAddr
	 * @return
	 */
	@AutoLog(value = "AGV小车位置站点路线表-编辑")
	@ApiOperation(value="AGV小车位置站点路线表-编辑", notes="AGV小车位置站点路线表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody SpsAgvAddr spsAgvAddr) {
		spsAgvAddrService.updateById(spsAgvAddr);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "AGV小车位置站点路线表-通过id删除")
	@ApiOperation(value="AGV小车位置站点路线表-通过id删除", notes="AGV小车位置站点路线表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		spsAgvAddrService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "AGV小车位置站点路线表-批量删除")
	@ApiOperation(value="AGV小车位置站点路线表-批量删除", notes="AGV小车位置站点路线表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.spsAgvAddrService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "AGV小车位置站点路线表-通过id查询")
	@ApiOperation(value="AGV小车位置站点路线表-通过id查询", notes="AGV小车位置站点路线表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		SpsAgvAddr spsAgvAddr = spsAgvAddrService.getById(id);
		if(spsAgvAddr==null) {
			return Result.error("C203(01):AGV小车位置站点路线表,[id:%s]未找到对应数据",id);
		}
		return Result.OK(spsAgvAddr);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param spsAgvAddr
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SpsAgvAddr spsAgvAddr) {
        return super.exportXls(request, spsAgvAddr, SpsAgvAddr.class, "AGV小车位置站点路线表");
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
        return super.importExcel(request, response, SpsAgvAddr.class);
    }

}
