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
import com.base.modules.jeeoms.entity.OmsOrderdownloadConfig;
import com.base.modules.jeeoms.entity.OmsOrderdownloadConfigDetail;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsOrderdownloadConfigDetailService;
import com.base.modules.jeeoms.service.IOmsOrderdownloadConfigService;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderdownloadConfigPage;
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
 * @Description: oms_orderdownload_config
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
@Api(tags="订单下载历史")
@RestController
@RequestMapping("/jeeoms/omsOrderdownloadConfig")
@Slf4j
public class OmsOrderdownloadConfigController {
	@Autowired
	private IOmsOrderdownloadConfigService omsOrderdownloadConfigService;
	@Autowired
	private IOmsOrderdownloadConfigDetailService omsOrderdownloadConfigDetailService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsOrderdownloadConfig
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "oms_orderdownload_config-分页列表查询")
	@ApiOperation(value="oms_orderdownload_config-分页列表查询", notes="oms_orderdownload_config-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsOrderdownloadConfig omsOrderdownloadConfig,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsOrderdownloadConfig> queryWrapper = QueryGenerator.initQueryWrapper(omsOrderdownloadConfig, req.getParameterMap());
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
		Page<OmsOrderdownloadConfig> page = new Page<OmsOrderdownloadConfig>(pageNo, pageSize);
		IPage<OmsOrderdownloadConfig> pageList = omsOrderdownloadConfigService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsOrderdownloadConfigPage
	 * @return
	 */
	@AutoLog(value = "oms_orderdownload_config-添加")
	@ApiOperation(value="oms_orderdownload_config-添加", notes="oms_orderdownload_config-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsOrderdownloadConfigPage omsOrderdownloadConfigPage) {
		OmsOrderdownloadConfig omsOrderdownloadConfig = new OmsOrderdownloadConfig();
		BeanUtils.copyProperties(omsOrderdownloadConfigPage, omsOrderdownloadConfig);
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
			omsOrderdownloadConfig.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsOrderdownloadConfigService.saveMain(omsOrderdownloadConfig, omsOrderdownloadConfigPage.getOmsOrderdownloadConfigDetailList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsOrderdownloadConfigPage
	 * @return
	 */
	@AutoLog(value = "oms_orderdownload_config-编辑")
	@ApiOperation(value="oms_orderdownload_config-编辑", notes="oms_orderdownload_config-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsOrderdownloadConfigPage omsOrderdownloadConfigPage) {
		OmsOrderdownloadConfig omsOrderdownloadConfig = new OmsOrderdownloadConfig();
		BeanUtils.copyProperties(omsOrderdownloadConfigPage, omsOrderdownloadConfig);
		OmsOrderdownloadConfig omsOrderdownloadConfigEntity = omsOrderdownloadConfigService.getById(omsOrderdownloadConfig.getId());
		if(omsOrderdownloadConfigEntity==null) {
			return Result.error("未找到对应数据");
		}
		omsOrderdownloadConfigService.updateMain(omsOrderdownloadConfig, omsOrderdownloadConfigPage.getOmsOrderdownloadConfigDetailList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_orderdownload_config-通过id删除")
	@ApiOperation(value="oms_orderdownload_config-通过id删除", notes="oms_orderdownload_config-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsOrderdownloadConfigService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "oms_orderdownload_config-批量删除")
	@ApiOperation(value="oms_orderdownload_config-批量删除", notes="oms_orderdownload_config-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsOrderdownloadConfigService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_orderdownload_config-通过id查询")
	@ApiOperation(value="oms_orderdownload_config-通过id查询", notes="oms_orderdownload_config-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsOrderdownloadConfig omsOrderdownloadConfig = omsOrderdownloadConfigService.getById(id);
		if(omsOrderdownloadConfig==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(omsOrderdownloadConfig);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_orderdownload_config_detail通过主表ID查询")
	@ApiOperation(value="oms_orderdownload_config_detail主表ID查询", notes="oms_orderdownload_config_detail-通主表ID查询")
	@GetMapping(value = "/queryOmsOrderdownloadConfigDetailByMainId")
	public Result<?> queryOmsOrderdownloadConfigDetailListByMainId(@RequestParam(name="id",required=true) String id) {
		List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList = omsOrderdownloadConfigDetailService.selectByMainId(id);
		return Result.OK(omsOrderdownloadConfigDetailList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsOrderdownloadConfig
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsOrderdownloadConfig omsOrderdownloadConfig) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<OmsOrderdownloadConfig> queryWrapper = QueryGenerator.initQueryWrapper(omsOrderdownloadConfig, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<OmsOrderdownloadConfig> queryList = omsOrderdownloadConfigService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<OmsOrderdownloadConfig> omsOrderdownloadConfigList = new ArrayList<OmsOrderdownloadConfig>();
      if(oConvertUtils.isEmpty(selections)) {
          omsOrderdownloadConfigList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          omsOrderdownloadConfigList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<OmsOrderdownloadConfigPage> pageList = new ArrayList<OmsOrderdownloadConfigPage>();
      for (OmsOrderdownloadConfig main : omsOrderdownloadConfigList) {
          OmsOrderdownloadConfigPage vo = new OmsOrderdownloadConfigPage();
          BeanUtils.copyProperties(main, vo);
          List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList = omsOrderdownloadConfigDetailService.selectByMainId(main.getId());
          vo.setOmsOrderdownloadConfigDetailList(omsOrderdownloadConfigDetailList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "oms_orderdownload_config列表");
      mv.addObject(NormalExcelConstants.CLASS, OmsOrderdownloadConfigPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("订单下载历史", "导出人:"+sysUser.getRealname(), "订单下载历史"));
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
              List<OmsOrderdownloadConfigPage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsOrderdownloadConfigPage.class, params);
              for (OmsOrderdownloadConfigPage page : list) {
                  OmsOrderdownloadConfig po = new OmsOrderdownloadConfig();
                  BeanUtils.copyProperties(page, po);
                  omsOrderdownloadConfigService.saveMain(po, page.getOmsOrderdownloadConfigDetailList());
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
