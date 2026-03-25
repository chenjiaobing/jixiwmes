package com.base.modules.wms.cont.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.cont.entity.ContMain;
import com.base.modules.wms.cont.service.IContMainService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.activiti.service.IActBusinessService;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 合同管理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="合同管理")
@RestController
@RequestMapping("/cont/contMain")
@Slf4j
public class ContMainController extends BaseController<ContMain, IContMainService> {
	@Autowired
	private IContMainService contMainService;
	@Autowired
	private IActBusinessService actBusinessService;

	/**
	 * 分页列表查询
	 *
	 * @param contMain
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同管理-分页列表查询")
	@ApiOperation(value="合同管理-分页列表查询", notes="合同管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ContMain contMain,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ContMain> queryWrapper = QueryGenerator.initQueryWrapper(contMain, req.getParameterMap());
		Page<ContMain> page = new Page<ContMain>(pageNo, pageSize);
		IPage<ContMain> pageList = contMainService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param contMain
	 * @return
	 */
	@AutoLog(value = "合同管理-添加")
	@ApiOperation(value="合同管理-添加", notes="合同管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ContMain contMain) {
		contMainService.save(contMain);
		actBusinessService.startAct(CommonConstant.ACT_LC_KEY_HTGL,CommonConstant.TABLE_NAME_CONT_MAIN,contMain.getId(),0,null);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param contMain
	 * @return
	 */
	@AutoLog(value = "合同管理-编辑")
	@ApiOperation(value="合同管理-编辑", notes="合同管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ContMain contMain) {
		contMainService.updateById(contMain);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同管理-通过id删除")
	@ApiOperation(value="合同管理-通过id删除", notes="合同管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		contMainService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同管理-批量删除")
	@ApiOperation(value="合同管理-批量删除", notes="合同管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.contMainService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同管理-通过id查询")
	@ApiOperation(value="合同管理-通过id查询", notes="合同管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ContMain contMain = contMainService.getById(id);
		if(contMain==null) {
			return Result.error("C173(01):合同管理,[id:%s]未找到对应数据",id);
		}
		return Result.OK(contMain);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param contMain
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ContMain contMain) {
        return super.exportXls(request, contMain, ContMain.class, "合同管理");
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
        return super.importExcel(request, response, ContMain.class);
    }

}
