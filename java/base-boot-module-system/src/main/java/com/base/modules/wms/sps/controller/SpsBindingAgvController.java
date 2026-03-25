package com.base.modules.wms.sps.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskFanbao;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskFanbaoService;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsBindingAgvService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: AGV小车绑定表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Api(tags="AGV小车绑定表")
@RestController
@RequestMapping("/sps/spsBindingAgv")
@Slf4j
public class SpsBindingAgvController extends BaseController<SpsBindingAgv, ISpsBindingAgvService> {
	@Autowired
	private ISpsBindingAgvService spsBindingAgvService;
	@Autowired
	private IBusiOmService omService;
	@Autowired
	private IBusiTaskFanbaoService taskFanbaoService;
	@Autowired
	private ISpsDeviceService spsDeviceService;

	/**
	 * 分页列表查询
	 *
	 * @param spsBindingAgv
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "AGV小车绑定表-分页列表查询")
	@ApiOperation(value="AGV小车绑定表-分页列表查询", notes="AGV小车绑定表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(SpsBindingAgv spsBindingAgv,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SpsBindingAgv> queryWrapper = QueryGenerator.initQueryWrapper(spsBindingAgv, req.getParameterMap());
		Page<SpsBindingAgv> page = new Page<SpsBindingAgv>(pageNo, pageSize);
		IPage<SpsBindingAgv> pageList = spsBindingAgvService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	/**
	 * 停止任务
	 *
	 * @return
	 */
	@AutoLog(value = "AGV小车绑定表-分页列表查询")
	@ApiOperation(value="AGV小车绑定表-分页列表查询", notes="AGV小车绑定表-分页列表查询")
	@GetMapping(value = "/handelStop")
	public Result<?> handelStop(@RequestParam(name="id") String id) {
		SpsBindingAgv byId = spsBindingAgvService.getById(id);
		String agvCode = byId.getAgvCode();
		List<SpsBindingAgv> bingagvs = spsBindingAgvService.getListByAgvCode(agvCode);
		for (SpsBindingAgv bingagv : bingagvs) {
			bingagv.setStatus(CommonConstant.TASK_STATUS_YWC);
			String omNo = bingagv.getOmNo();
			LambdaQueryWrapper<BusiTaskFanbao> qwFanbao = new LambdaQueryWrapper<>();
			qwFanbao.eq(BusiTaskFanbao::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
			qwFanbao.eq(BusiTaskFanbao::getLinkNo,omNo);
			List<BusiTaskFanbao> fanbaoList = taskFanbaoService.list(qwFanbao);
			for (BusiTaskFanbao taskFanbao : fanbaoList) {
				taskFanbao.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
			}
			taskFanbaoService.updateBatchById(fanbaoList);
			BusiOm om = omService.getByOmNo(omNo);
			if (om != null) {
				om.setStatus(CommonConstant.TASK_DAYPLAN_STATUS_YWC);
				om.setAttr5(CommonConstant.TASK_STATUS_YWC);
				omService.updateById(om);
			}
		}
		spsBindingAgvService.updateBatchById(bingagvs);
		LambdaQueryWrapper<SpsDevice> qwSpsD = new LambdaQueryWrapper<>();
		qwSpsD.eq(SpsDevice::getProdNo,agvCode);
		qwSpsD.eq(SpsDevice::getDeviceType,CommonConstant.SPS_DEVICE_TYPE_MSP);
		qwSpsD.eq(SpsDevice::getStatus,CommonConstant.BUSI_DEFAULT_STATUS_1);
		List<SpsDevice> devices = spsDeviceService.list(qwSpsD);
		for (SpsDevice device : devices) {
			device.setAttr6(CommonConstant.BUSI_DEFAULT_STATUS_0);
			device.setStatus(CommonConstant.BUSI_DEFAULT_STATUS_0);
			device.setProdNo("");
		}
		spsDeviceService.updateBatchById(devices);
		return Result.OK();
	}

	/**
	 *   添加
	 *
	 * @param spsBindingAgv
	 * @return
	 */
	@AutoLog(value = "AGV小车绑定表-添加")
	@ApiOperation(value="AGV小车绑定表-添加", notes="AGV小车绑定表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody SpsBindingAgv spsBindingAgv) {
		spsBindingAgvService.save(spsBindingAgv);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param spsBindingAgv
	 * @return
	 */
	@AutoLog(value = "AGV小车绑定表-编辑")
	@ApiOperation(value="AGV小车绑定表-编辑", notes="AGV小车绑定表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody SpsBindingAgv spsBindingAgv) {
		spsBindingAgvService.updateById(spsBindingAgv);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "AGV小车绑定表-通过id删除")
	@ApiOperation(value="AGV小车绑定表-通过id删除", notes="AGV小车绑定表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		spsBindingAgvService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "AGV小车绑定表-批量删除")
	@ApiOperation(value="AGV小车绑定表-批量删除", notes="AGV小车绑定表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.spsBindingAgvService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "AGV小车绑定表-通过id查询")
	@ApiOperation(value="AGV小车绑定表-通过id查询", notes="AGV小车绑定表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		SpsBindingAgv spsBindingAgv = spsBindingAgvService.getById(id);
		if(spsBindingAgv==null) {
			return Result.error("C204(01):AGV小车绑定表,[id:%s]未找到对应数据",id);
		}
		return Result.OK(spsBindingAgv);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param spsBindingAgv
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SpsBindingAgv spsBindingAgv) {
        return super.exportXls(request, spsBindingAgv, SpsBindingAgv.class, "AGV小车绑定表");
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
        return super.importExcel(request, response, SpsBindingAgv.class);
    }

}
