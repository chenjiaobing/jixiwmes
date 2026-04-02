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
import com.base.modules.wms.busi.entity.BusiTaskJihe;
import com.base.modules.wms.busi.service.IBusiTaskJiheService;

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
 * @Description: 任务-稽核
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="任务-稽核")
@RestController
@RequestMapping("/busi/busiTaskJihe")
@Slf4j
public class BusiTaskJiheController extends BaseController<BusiTaskJihe, IBusiTaskJiheService> {
	@Autowired
	private IBusiTaskJiheService busiTaskJiheService;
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
		 LambdaQueryWrapper<BusiTaskJihe> qwIm = new LambdaQueryWrapper<>();
		 qwIm.in(BusiTaskJihe::getId,Arrays.asList(taskIds.split(",")));
		 List<BusiTaskJihe> taskIms = busiTaskJiheService.list(qwIm);
		 for (BusiTaskJihe taskIm : taskIms) {
			 taskIm.setOperUser(userNo);
			 busiTaskJiheService.updateById(taskIm);
		 }
		 return Result.OK();
	 }

	 /**
	 * 分页列表查询
	 *
	 * @param busiTaskJihe
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务-稽核-分页列表查询")
	@ApiOperation(value="任务-稽核-分页列表查询", notes="任务-稽核-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskJihe busiTaskJihe,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskJihe> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskJihe, req.getParameterMap());
		Page<BusiTaskJihe> page = new Page<BusiTaskJihe>(pageNo, pageSize);
		IPage<BusiTaskJihe> pageList = busiTaskJiheService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskJihe
	 * @return
	 */
	@AutoLog(value = "任务-稽核-添加")
	@ApiOperation(value="任务-稽核-添加", notes="任务-稽核-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskJihe busiTaskJihe) {
		busiTaskJiheService.save(busiTaskJihe);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskJihe
	 * @return
	 */
	@AutoLog(value = "任务-稽核-编辑")
	@ApiOperation(value="任务-稽核-编辑", notes="任务-稽核-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskJihe busiTaskJihe) {
		busiTaskJiheService.updateById(busiTaskJihe);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-稽核-通过id删除")
	@ApiOperation(value="任务-稽核-通过id删除", notes="任务-稽核-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskJiheService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务-稽核-批量删除")
	@ApiOperation(value="任务-稽核-批量删除", notes="任务-稽核-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskJiheService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-稽核-通过id查询")
	@ApiOperation(value="任务-稽核-通过id查询", notes="任务-稽核-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskJihe busiTaskJihe = busiTaskJiheService.getById(id);
		if(busiTaskJihe==null) {
			return Result.error("C122(01):任务-稽核-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskJihe);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskJihe
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskJihe busiTaskJihe) {
        return super.exportXls(request, busiTaskJihe, BusiTaskJihe.class, "任务-稽核");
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
        return super.importExcel(request, response, BusiTaskJihe.class);
    }

}
