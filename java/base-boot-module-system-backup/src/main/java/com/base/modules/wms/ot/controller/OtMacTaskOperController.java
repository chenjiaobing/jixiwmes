package com.base.modules.wms.ot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.ot.entity.OtMacTask;
import com.base.modules.wms.ot.entity.OtMacTaskOper;
import com.base.modules.wms.ot.service.IOtMacTaskOperService;
import com.base.modules.wms.ot.service.IOtMacTaskService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: 设备任务处理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="设备任务处理")
@RestController
@RequestMapping("/ot/otMacTaskOper")
@Slf4j
public class OtMacTaskOperController extends BaseController<OtMacTaskOper, IOtMacTaskOperService> {
	@Autowired
	private IOtMacTaskOperService otMacTaskOperService;
	 @Autowired
	 private IOtMacTaskService otMacTaskService;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;
	 @Autowired
	 private IActBusinessService actBusinessService;
	/**
	 * 分页列表查询
	 *
	 * @param otMacTaskOper
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "设备任务处理-分页列表查询")
	@ApiOperation(value="设备任务处理-分页列表查询", notes="设备任务处理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtMacTaskOper otMacTaskOper,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtMacTaskOper> queryWrapper = QueryGenerator.initQueryWrapper(otMacTaskOper, req.getParameterMap());
		Page<OtMacTaskOper> page = new Page<OtMacTaskOper>(pageNo, pageSize);
		IPage<OtMacTaskOper> pageList = otMacTaskOperService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otMacTaskOper
	 * @return
	 */
	@AutoLog(value = "设备任务处理-添加")
	@ApiOperation(value="设备任务处理-添加", notes="设备任务处理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtMacTaskOper otMacTaskOper) {
		otMacTaskOperService.save(otMacTaskOper);
		return Result.OK("添加成功！");
	}
	 /**
	  *   添加
	  *
	  * @param otMacTaskOper
	  * @return
	  */
	 @AutoLog(value = "设备任务处理-完成维修")
	 @ApiOperation(value="设备任务处理-完成维修", notes="设备任务处理-完成维修")
	 @PostMapping(value = "/complete")
	 public Result<?> complete(@RequestBody OtMacTaskOper otMacTaskOper) {

		 LambdaQueryWrapper<OtMacTask> queryWrapper = new LambdaQueryWrapper<>();
		 queryWrapper.eq(OtMacTask::getTaskNo,otMacTaskOper.getTaskNo());//传入参数   设备任务表
		 queryWrapper.eq(OtMacTask::getTaskType,otMacTaskOper.getTaskType());//传入参数    设备任务表
//		 queryWrapper.eq(OtMacTask::getItemTaskNo,otMacTaskOper.getItemTaskNo());//传入参数 设备任务表
//		 queryWrapper.eq(OtMacTask::getItemTaskType,otMacTaskOper.getItemTaskType());//传入参数 设备任务表
		 List<OtMacTask> list = otMacTaskService.list(queryWrapper);
		 for (OtMacTask otMacTask : list) {
			 otMacTaskOper.setId("");
			 String taskNo = generateCodeUtil.generateCode("otoper_task",CommonConstant.BASE_DEFAULT_CODE_TYPE_10);

			 otMacTaskOper.setOperTaskNo(taskNo);
			 otMacTaskOper.setOperITaskNo("10");
			 otMacTaskOper.setItemTypeNo(otMacTask.getRpAreaNo());
			 otMacTaskOper.setItemTypeName(otMacTask.getRpAreaName());
//			 otMacTaskOper.setItemTypeCost(new BigDecimal("0"));    //传入参数  PDA录入
//			 otMacTaskOper.setRemark("");//传入参数   PDA录入
			 otMacTask.setStatus("已完成");
			 otMacTask.setMacNo(otMacTaskOper.getAttr2());//设备编号
			 otMacTask.setMacName(otMacTaskOper.getAttr3());//设备名称
			 otMacTaskService.updateById(otMacTask);
			 otMacTaskOperService.save(otMacTaskOper);

			 String[] macNgNo = otMacTask.getMacNgNo().split(",");
			 int length = macNgNo.length;

			 LambdaQueryWrapper<OtMacTaskOper> qwOt = new LambdaQueryWrapper<>();
			 qwOt.eq(OtMacTaskOper::getTaskNo,otMacTaskOper.getTaskNo());
			 int count = otMacTaskOperService.count(qwOt);
			 if (length < count) {
				 actBusinessService.startAct(CommonConstant.ACT_LC_KEY_SBWX, CommonConstant.TABLE_NAME_OT_MAC_TASK,otMacTask.getId(),0,null);
			 }
		 }
		 return Result.OK("添加成功！");
	 }
	/**
	 *  编辑
	 *
	 * @param otMacTaskOper
	 * @return
	 */
	@AutoLog(value = "设备任务处理-编辑")
	@ApiOperation(value="设备任务处理-编辑", notes="设备任务处理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtMacTaskOper otMacTaskOper) {
		otMacTaskOperService.updateById(otMacTaskOper);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备任务处理-通过id删除")
	@ApiOperation(value="设备任务处理-通过id删除", notes="设备任务处理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otMacTaskOperService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "设备任务处理-批量删除")
	@ApiOperation(value="设备任务处理-批量删除", notes="设备任务处理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otMacTaskOperService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备任务处理-通过id查询")
	@ApiOperation(value="设备任务处理-通过id查询", notes="设备任务处理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtMacTaskOper otMacTaskOper = otMacTaskOperService.getById(id);
		if(otMacTaskOper==null) {
			return Result.error("C194(01):设备任务处理-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otMacTaskOper);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otMacTaskOper
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtMacTaskOper otMacTaskOper) {
        return super.exportXls(request, otMacTaskOper, OtMacTaskOper.class, "设备任务处理");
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
        return super.importExcel(request, response, OtMacTaskOper.class);
    }

}
