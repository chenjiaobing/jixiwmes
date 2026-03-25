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
import com.base.modules.jeeoms.entity.OmsAfterSale;
import com.base.modules.jeeoms.entity.OmsAfterSaleDetail;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsAfterSaleDetailService;
import com.base.modules.jeeoms.service.IOmsAfterSaleService;
import com.base.modules.jeeoms.upsEntity.vo.OmsAfterSalePage;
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
 * @Description: 售后
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
@Api(tags="售后")
@RestController
@RequestMapping("/jeeoms/omsAfterSale")
@Slf4j
public class OmsAfterSaleController {
	@Autowired
	private IOmsAfterSaleService omsAfterSaleService;
	@Autowired
	private IOmsAfterSaleDetailService omsAfterSaleDetailService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;

	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsAfterSale
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "售后-分页列表查询")
	@ApiOperation(value="售后-分页列表查询", notes="售后-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsAfterSale omsAfterSale,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsAfterSale> queryWrapper = QueryGenerator.initQueryWrapper(omsAfterSale, req.getParameterMap());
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
		Page<OmsAfterSale> page = new Page<OmsAfterSale>(pageNo, pageSize);
		IPage<OmsAfterSale> pageList = omsAfterSaleService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsAfterSalePage
	 * @return
	 */
	@AutoLog(value = "售后-添加")
	@ApiOperation(value="售后-添加", notes="售后-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsAfterSalePage omsAfterSalePage) {
		OmsAfterSale omsAfterSale = new OmsAfterSale();
		BeanUtils.copyProperties(omsAfterSalePage, omsAfterSale);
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
			omsAfterSale.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsAfterSaleService.saveMain(omsAfterSale, omsAfterSalePage.getOmsAfterSaleDetailList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsAfterSalePage
	 * @return
	 */
	@AutoLog(value = "售后-编辑")
	@ApiOperation(value="售后-编辑", notes="售后-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsAfterSalePage omsAfterSalePage) {
		OmsAfterSale omsAfterSale = new OmsAfterSale();
		BeanUtils.copyProperties(omsAfterSalePage, omsAfterSale);
		OmsAfterSale omsAfterSaleEntity = omsAfterSaleService.getById(omsAfterSale.getId());
		if(omsAfterSaleEntity==null) {
			return Result.error("C212(01):售后-编辑,[id:%s]未找到对应数据",omsAfterSale.getId());
		}
		omsAfterSaleService.updateMain(omsAfterSale, omsAfterSalePage.getOmsAfterSaleDetailList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "售后-通过id删除")
	@ApiOperation(value="售后-通过id删除", notes="售后-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsAfterSaleService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "售后-批量删除")
	@ApiOperation(value="售后-批量删除", notes="售后-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsAfterSaleService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "售后-通过id查询")
	@ApiOperation(value="售后-通过id查询", notes="售后-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsAfterSale omsAfterSale = omsAfterSaleService.getById(id);
		if(omsAfterSale==null) {
			return Result.error("C212(02):售后-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(omsAfterSale);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "售后子表通过主表ID查询")
	@ApiOperation(value="售后子表主表ID查询", notes="售后子表-通主表ID查询")
	@GetMapping(value = "/queryOmsAfterSaleDetailByMainId")
	public Result<?> queryOmsAfterSaleDetailListByMainId(@RequestParam(name="id",required=true) String id) {
		List<OmsAfterSaleDetail> omsAfterSaleDetailList = omsAfterSaleDetailService.selectByMainId(id);
		return Result.OK(omsAfterSaleDetailList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsAfterSale
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsAfterSale omsAfterSale) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<OmsAfterSale> queryWrapper = QueryGenerator.initQueryWrapper(omsAfterSale, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<OmsAfterSale> queryList = omsAfterSaleService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<OmsAfterSale> omsAfterSaleList = new ArrayList<OmsAfterSale>();
      if(oConvertUtils.isEmpty(selections)) {
          omsAfterSaleList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          omsAfterSaleList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<OmsAfterSalePage> pageList = new ArrayList<OmsAfterSalePage>();
      for (OmsAfterSale main : omsAfterSaleList) {
          OmsAfterSalePage vo = new OmsAfterSalePage();
          BeanUtils.copyProperties(main, vo);
          List<OmsAfterSaleDetail> omsAfterSaleDetailList = omsAfterSaleDetailService.selectByMainId(main.getId());
          vo.setOmsAfterSaleDetailList(omsAfterSaleDetailList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "售后列表");
      mv.addObject(NormalExcelConstants.CLASS, OmsAfterSalePage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("售后数据", "导出人:"+sysUser.getRealname(), "售后"));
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
              List<OmsAfterSalePage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsAfterSalePage.class, params);
              for (OmsAfterSalePage page : list) {
                  OmsAfterSale po = new OmsAfterSale();
                  BeanUtils.copyProperties(page, po);
                  omsAfterSaleService.saveMain(po, page.getOmsAfterSaleDetailList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C212(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C212(04):文件导入失败！");
    }

}
