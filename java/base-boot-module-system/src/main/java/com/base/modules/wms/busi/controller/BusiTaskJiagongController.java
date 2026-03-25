package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.entity.BaseUser;
import com.base.modules.wms.base.service.IBaseUserService;
import com.base.modules.wms.busi.entity.BusiTaskJiagong;
import com.base.modules.wms.busi.service.IBusiTaskJiagongService;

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
 * @Description: 任务-加工
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="任务-加工")
@RestController
@RequestMapping("/busi/busiTaskJiagong")
@Slf4j
public class BusiTaskJiagongController extends BaseController<BusiTaskJiagong, IBusiTaskJiagongService> {
	@Autowired
	private IBusiTaskJiagongService busiTaskJiagongService;
	 @Autowired
	 private IBaseUserService userService;

	 /**
	  * 任务批量分配
	  *
	  * @param taskIds
	  * @param userId
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "任务-入库-任务批量分配")
	 @ApiOperation(value="任务-入库-任务批量分配", notes="任务-入库-任务批量分配")
	 @GetMapping(value = "/pickTask")
	 public Result<?> pickTask(@RequestParam(name="taskIds") String taskIds,
							   @RequestParam(name="userId") String userId,
							   HttpServletRequest req) {
		 BaseUser user = userService.getById(userId);
		 String userNo = user.getUserNo();
		 LambdaQueryWrapper<BusiTaskJiagong> qwIm = new LambdaQueryWrapper<>();
		 qwIm.in(BusiTaskJiagong::getId,Arrays.asList(taskIds.split(",")));
		 List<BusiTaskJiagong> taskIms = busiTaskJiagongService.list(qwIm);
		 for (BusiTaskJiagong taskIm : taskIms) {
			 taskIm.setOperUser(userNo);
			 busiTaskJiagongService.updateById(taskIm);
		 }
		 return Result.OK();
	 }
	/**
	 * 分页列表查询
	 *
	 * @param busiTaskJiagong
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务-加工-分页列表查询")
	@ApiOperation(value="任务-加工-分页列表查询", notes="任务-加工-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskJiagong busiTaskJiagong,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskJiagong> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskJiagong, req.getParameterMap());
		Page<BusiTaskJiagong> page = new Page<BusiTaskJiagong>(pageNo, pageSize);
		IPage<BusiTaskJiagong> pageList = busiTaskJiagongService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskJiagong
	 * @return
	 */
	@AutoLog(value = "任务-加工-添加")
	@ApiOperation(value="任务-加工-添加", notes="任务-加工-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskJiagong busiTaskJiagong) {
		busiTaskJiagongService.save(busiTaskJiagong);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskJiagong
	 * @return
	 */
	@AutoLog(value = "任务-加工-编辑")
	@ApiOperation(value="任务-加工-编辑", notes="任务-加工-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskJiagong busiTaskJiagong) {
		busiTaskJiagongService.updateById(busiTaskJiagong);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-加工-通过id删除")
	@ApiOperation(value="任务-加工-通过id删除", notes="任务-加工-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskJiagongService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务-加工-批量删除")
	@ApiOperation(value="任务-加工-批量删除", notes="任务-加工-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskJiagongService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-加工-通过id查询")
	@ApiOperation(value="任务-加工-通过id查询", notes="任务-加工-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskJiagong busiTaskJiagong = busiTaskJiagongService.getById(id);
		if(busiTaskJiagong==null) {
			return Result.error("C120(01):任务-加工-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskJiagong);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskJiagong
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskJiagong busiTaskJiagong) {
        return super.exportXls(request, busiTaskJiagong, BusiTaskJiagong.class, "任务-加工");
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
        return super.importExcel(request, response, BusiTaskJiagong.class);
    }

}
