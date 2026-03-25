package com.base.modules.jeeoms.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.entity.OmsOrderDeliverLog;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsOrderDeliverLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 订单发货记录
 * @Author: base-boot
 * @Date:   2022-06-21
 * @Version: V1.0
 */
@Api(tags="订单发货记录")
@RestController
@RequestMapping("/jeeoms/omsOrderDeliverLog")
@Slf4j
public class OmsOrderDeliverLogController extends BaseController<OmsOrderDeliverLog, IOmsOrderDeliverLogService> {
	@Autowired
	private IOmsOrderDeliverLogService omsOrderDeliverLogService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsOrderDeliverLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "订单发货记录-分页列表查询")
	@ApiOperation(value="订单发货记录-分页列表查询", notes="订单发货记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsOrderDeliverLog omsOrderDeliverLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsOrderDeliverLog> queryWrapper = QueryGenerator.initQueryWrapper(omsOrderDeliverLog, req.getParameterMap());
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
		if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
			queryWrapper.in("oms_suply_code",dataisolation.getSupplyNos());
		}
		Page<OmsOrderDeliverLog> page = new Page<OmsOrderDeliverLog>(pageNo, pageSize);
		IPage<OmsOrderDeliverLog> pageList = omsOrderDeliverLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsOrderDeliverLog
	 * @return
	 */
	@AutoLog(value = "订单发货记录-添加")
	@ApiOperation(value="订单发货记录-添加", notes="订单发货记录-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsOrderDeliverLog omsOrderDeliverLog) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
		if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
			omsOrderDeliverLog.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsOrderDeliverLogService.save(omsOrderDeliverLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsOrderDeliverLog
	 * @return
	 */
	@AutoLog(value = "订单发货记录-编辑")
	@ApiOperation(value="订单发货记录-编辑", notes="订单发货记录-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsOrderDeliverLog omsOrderDeliverLog) {
		omsOrderDeliverLogService.updateById(omsOrderDeliverLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "订单发货记录-通过id删除")
	@ApiOperation(value="订单发货记录-通过id删除", notes="订单发货记录-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsOrderDeliverLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "订单发货记录-批量删除")
	@ApiOperation(value="订单发货记录-批量删除", notes="订单发货记录-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsOrderDeliverLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "订单发货记录-通过id查询")
	@ApiOperation(value="订单发货记录-通过id查询", notes="订单发货记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsOrderDeliverLog omsOrderDeliverLog = omsOrderDeliverLogService.getById(id);
		if(omsOrderDeliverLog==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(omsOrderDeliverLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsOrderDeliverLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsOrderDeliverLog omsOrderDeliverLog) {
        return super.exportXls(request, omsOrderDeliverLog, OmsOrderDeliverLog.class, "订单发货记录");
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
        return super.importExcel(request, response, OmsOrderDeliverLog.class);
    }

}
