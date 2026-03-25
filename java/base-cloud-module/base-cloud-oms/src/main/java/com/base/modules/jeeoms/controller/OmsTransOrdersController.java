package com.base.modules.jeeoms.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.entity.OmsTransOrders;
import com.base.modules.jeeoms.entity.OmsTransOrdersDetail;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsTransOrdersDetailService;
import com.base.modules.jeeoms.service.IOmsTransOrdersService;
import com.base.modules.jeeoms.upsEntity.vo.OmsTransOrdersPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

 /**
 * @Description: oms_trans_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Api(tags="转运订单")
@RestController
@RequestMapping("/jeeoms/omsTransOrders")
@Slf4j
public class OmsTransOrdersController {
	@Autowired
	private IOmsTransOrdersService omsTransOrdersService;
	@Autowired
	private IOmsTransOrdersDetailService omsTransOrdersDetailService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsTransOrders
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "oms_trans_orders-分页列表查询")
	@ApiOperation(value="oms_trans_orders-分页列表查询", notes="oms_trans_orders-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsTransOrders omsTransOrders,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsTransOrders> queryWrapper = QueryGenerator.initQueryWrapper(omsTransOrders, req.getParameterMap());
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
		Page<OmsTransOrders> page = new Page<OmsTransOrders>(pageNo, pageSize);
		IPage<OmsTransOrders> pageList = omsTransOrdersService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsTransOrdersPage
	 * @return
	 */
	@AutoLog(value = "oms_trans_orders-添加")
	@ApiOperation(value="oms_trans_orders-添加", notes="oms_trans_orders-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsTransOrdersPage omsTransOrdersPage) {
		OmsTransOrders omsTransOrders = new OmsTransOrders();
		BeanUtils.copyProperties(omsTransOrdersPage, omsTransOrders);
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
			omsTransOrders.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsTransOrdersService.saveMain(omsTransOrders, omsTransOrdersPage.getOmsTransOrdersDetailList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsTransOrdersPage
	 * @return
	 */
	@AutoLog(value = "oms_trans_orders-编辑")
	@ApiOperation(value="oms_trans_orders-编辑", notes="oms_trans_orders-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsTransOrdersPage omsTransOrdersPage) {
		OmsTransOrders omsTransOrders = new OmsTransOrders();
		BeanUtils.copyProperties(omsTransOrdersPage, omsTransOrders);
		OmsTransOrders omsTransOrdersEntity = omsTransOrdersService.getById(omsTransOrders.getId());
		if(omsTransOrdersEntity==null) {
			return Result.error("未找到对应数据");
		}
		omsTransOrdersService.updateMain(omsTransOrders, omsTransOrdersPage.getOmsTransOrdersDetailList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_trans_orders-通过id删除")
	@ApiOperation(value="oms_trans_orders-通过id删除", notes="oms_trans_orders-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsTransOrdersService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "oms_trans_orders-批量删除")
	@ApiOperation(value="oms_trans_orders-批量删除", notes="oms_trans_orders-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsTransOrdersService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_trans_orders-通过id查询")
	@ApiOperation(value="oms_trans_orders-通过id查询", notes="oms_trans_orders-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsTransOrders omsTransOrders = omsTransOrdersService.getById(id);
		if(omsTransOrders==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(omsTransOrders);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_trans_orders_detail通过主表ID查询")
	@ApiOperation(value="oms_trans_orders_detail主表ID查询", notes="oms_trans_orders_detail-通主表ID查询")
	@GetMapping(value = "/queryOmsTransOrdersDetailByMainId")
	public Result<?> queryOmsTransOrdersDetailListByMainId(@RequestParam(name="id",required=true) String id) {
		List<OmsTransOrdersDetail> omsTransOrdersDetailList = omsTransOrdersDetailService.selectByMainId(id);
		return Result.OK(omsTransOrdersDetailList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsTransOrders
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsTransOrders omsTransOrders) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<OmsTransOrders> queryWrapper = QueryGenerator.initQueryWrapper(omsTransOrders, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<OmsTransOrders> queryList = omsTransOrdersService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<OmsTransOrders> omsTransOrdersList = new ArrayList<OmsTransOrders>();
      if(oConvertUtils.isEmpty(selections)) {
          omsTransOrdersList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          omsTransOrdersList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<OmsTransOrdersPage> pageList = new ArrayList<OmsTransOrdersPage>();
      for (OmsTransOrders main : omsTransOrdersList) {
          OmsTransOrdersPage vo = new OmsTransOrdersPage();
          BeanUtils.copyProperties(main, vo);
          List<OmsTransOrdersDetail> omsTransOrdersDetailList = omsTransOrdersDetailService.selectByMainId(main.getOmsOrderCode());
          vo.setOmsTransOrdersDetailList(omsTransOrdersDetailList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "oms_trans_orders列表");
      mv.addObject(NormalExcelConstants.CLASS, OmsTransOrdersPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("转运订单", "导出人:"+sysUser.getRealname(), "转运订单"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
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
      MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
      Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
      for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
          MultipartFile file = entity.getValue();// 获取上传文件对象
          ImportParams params = new ImportParams();
          params.setTitleRows(2);
          params.setHeadRows(1);
          params.setNeedSave(true);
          try {
              List<OmsTransOrdersPage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsTransOrdersPage.class, params);
              for (OmsTransOrdersPage page : list) {
                  OmsTransOrders po = new OmsTransOrders();
                  BeanUtils.copyProperties(page, po);
                  omsTransOrdersService.saveMain(po, page.getOmsTransOrdersDetailList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("文件导入失败:"+e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("文件导入失败！");
    }

}
