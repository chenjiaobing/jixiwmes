package com.base.modules.wms.sps.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.sps.entity.SpsMessage;
import com.base.modules.wms.sps.service.ISpsMessageService;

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
 * @Description: sps通知表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Api(tags="sps通知表")
@RestController
@RequestMapping("/sps/spsMessage")
@Slf4j
public class SpsMessageController extends BaseController<SpsMessage, ISpsMessageService> {
	@Autowired
	private ISpsMessageService spsMessageService;

	/**
	 * 分页列表查询
	 *
	 * @param spsMessage
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "sps通知表-分页列表查询")
	@ApiOperation(value="sps通知表-分页列表查询", notes="sps通知表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(SpsMessage spsMessage,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SpsMessage> queryWrapper = QueryGenerator.initQueryWrapper(spsMessage, req.getParameterMap());
		Page<SpsMessage> page = new Page<SpsMessage>(pageNo, pageSize);
		IPage<SpsMessage> pageList = spsMessageService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param spsMessage
	 * @return
	 */
	@AutoLog(value = "sps通知表-添加")
	@ApiOperation(value="sps通知表-添加", notes="sps通知表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody SpsMessage spsMessage) {
		spsMessageService.save(spsMessage);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param spsMessage
	 * @return
	 */
	@AutoLog(value = "sps通知表-编辑")
	@ApiOperation(value="sps通知表-编辑", notes="sps通知表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody SpsMessage spsMessage) {
		spsMessageService.updateById(spsMessage);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sps通知表-通过id删除")
	@ApiOperation(value="sps通知表-通过id删除", notes="sps通知表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		spsMessageService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "sps通知表-批量删除")
	@ApiOperation(value="sps通知表-批量删除", notes="sps通知表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.spsMessageService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sps通知表-通过id查询")
	@ApiOperation(value="sps通知表-通过id查询", notes="sps通知表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		SpsMessage spsMessage = spsMessageService.getById(id);
		if(spsMessage==null) {
			return Result.error("C206(01):sps通知表,[id:%s]未找到对应数据",id);
		}
		return Result.OK(spsMessage);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param spsMessage
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SpsMessage spsMessage) {
        return super.exportXls(request, spsMessage, SpsMessage.class, "sps通知表");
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
        return super.importExcel(request, response, SpsMessage.class);
    }

}
