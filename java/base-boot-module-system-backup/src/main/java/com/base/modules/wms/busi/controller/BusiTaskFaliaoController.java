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
import com.base.modules.wms.busi.entity.BusiTaskFaliao;
import com.base.modules.wms.busi.service.IBusiTaskFaliaoService;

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
 * @Description: 任务-发料
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="任务-发料")
@RestController
@RequestMapping("/busi/busiTaskFaliao")
@Slf4j
public class BusiTaskFaliaoController extends BaseController<BusiTaskFaliao, IBusiTaskFaliaoService> {
	@Autowired
	private IBusiTaskFaliaoService busiTaskFaliaoService;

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
		 LambdaQueryWrapper<BusiTaskFaliao> qwIm = new LambdaQueryWrapper<>();
		 qwIm.in(BusiTaskFaliao::getId,Arrays.asList(taskIds.split(",")));
		 List<BusiTaskFaliao> taskIms = busiTaskFaliaoService.list(qwIm);
		 for (BusiTaskFaliao taskIm : taskIms) {
			 taskIm.setOperUser(userNo);
			 busiTaskFaliaoService.updateById(taskIm);
		 }
		 return Result.OK();
	 }

	 /**
	 * 分页列表查询
	 *
	 * @param busiTaskFaliao
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务-发料-分页列表查询")
	@ApiOperation(value="任务-发料-分页列表查询", notes="任务-发料-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskFaliao busiTaskFaliao,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskFaliao> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskFaliao, req.getParameterMap());
		Page<BusiTaskFaliao> page = new Page<BusiTaskFaliao>(pageNo, pageSize);
		IPage<BusiTaskFaliao> pageList = busiTaskFaliaoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskFaliao
	 * @return
	 */
	@AutoLog(value = "任务-发料-添加")
	@ApiOperation(value="任务-发料-添加", notes="任务-发料-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskFaliao busiTaskFaliao) {
		busiTaskFaliaoService.save(busiTaskFaliao);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskFaliao
	 * @return
	 */
	@AutoLog(value = "任务-发料-编辑")
	@ApiOperation(value="任务-发料-编辑", notes="任务-发料-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskFaliao busiTaskFaliao) {
		busiTaskFaliaoService.updateById(busiTaskFaliao);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-发料-通过id删除")
	@ApiOperation(value="任务-发料-通过id删除", notes="任务-发料-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskFaliaoService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务-发料-批量删除")
	@ApiOperation(value="任务-发料-批量删除", notes="任务-发料-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskFaliaoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-发料-通过id查询")
	@ApiOperation(value="任务-发料-通过id查询", notes="任务-发料-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskFaliao busiTaskFaliao = busiTaskFaliaoService.getById(id);
		if(busiTaskFaliao==null) {
			return Result.error("C112(01):任务-发料-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskFaliao);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskFaliao
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskFaliao busiTaskFaliao) {
        return super.exportXls(request, busiTaskFaliao, BusiTaskFaliao.class, "任务-发料");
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
        return super.importExcel(request, response, BusiTaskFaliao.class);
    }

}
