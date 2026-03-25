package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.service.IBusiImInfoService;
import com.base.modules.wms.busi.entity.BusiAttch;
import com.base.modules.wms.busi.service.IBusiAttchService;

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
 * @Description: 附件表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="附件表")
@RestController
@RequestMapping("/busi/busiAttch")
@Slf4j
public class BusiAttchController extends BaseController<BusiAttch, IBusiAttchService> {
	@Autowired
	private IBusiAttchService busiAttchService;
	 @Autowired
	 private IBusiImInfoService busiImInfoService;

	/**
	 * 分页列表查询
	 *
	 * @param busiAttch
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "附件表-分页列表查询")
	@ApiOperation(value="附件表-分页列表查询", notes="附件表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiAttch busiAttch,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiAttch> queryWrapper = QueryGenerator.initQueryWrapper(busiAttch, req.getParameterMap());
		Page<BusiAttch> page = new Page<BusiAttch>(pageNo, pageSize);
		IPage<BusiAttch> pageList = busiAttchService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiAttch
	 * @return
	 */
	@AutoLog(value = "附件表-添加")
	@ApiOperation(value="附件表-添加", notes="附件表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiAttch busiAttch) {
		busiAttchService.save(busiAttch);
		busiImInfoService.updateStates(busiAttch.getLinkNo(),busiAttch.getFileAddr());//OMS状态返回
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiAttch
	 * @return
	 */
	@AutoLog(value = "附件表-编辑")
	@ApiOperation(value="附件表-编辑", notes="附件表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiAttch busiAttch) {
		busiAttchService.updateById(busiAttch);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "附件表-通过id删除")
	@ApiOperation(value="附件表-通过id删除", notes="附件表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiAttchService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "附件表-批量删除")
	@ApiOperation(value="附件表-批量删除", notes="附件表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiAttchService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "附件表-通过id查询")
	@ApiOperation(value="附件表-通过id查询", notes="附件表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiAttch busiAttch = busiAttchService.getById(id);
		if(busiAttch==null) {
			return Result.error("C087(01):附件表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiAttch);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiAttch
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiAttch busiAttch) {
        return super.exportXls(request, busiAttch, BusiAttch.class, "附件表");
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
        return super.importExcel(request, response, BusiAttch.class);
    }

}
