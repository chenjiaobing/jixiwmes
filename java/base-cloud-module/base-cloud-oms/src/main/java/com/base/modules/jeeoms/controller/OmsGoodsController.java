package com.base.modules.jeeoms.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.entity.OmsGoods;
import com.base.modules.jeeoms.entity.OmsGoodsConfig;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsGoodsConfigService;
import com.base.modules.jeeoms.service.IOmsGoodsService;
import com.base.modules.jeeoms.upsEntity.vo.OmsGoodsPage;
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
 * @Description: oms_goods
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
@Api(tags="oms_goods")
@RestController
@RequestMapping("/jeeoms/omsGoods")
@Slf4j
public class OmsGoodsController {
	@Autowired
	private IOmsGoodsService omsGoodsService;
	@Autowired
	private IOmsGoodsConfigService omsGoodsConfigService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsGoods
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "oms_goods-分页列表查询")
	@ApiOperation(value="oms_goods-分页列表查询", notes="oms_goods-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsGoods omsGoods,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsGoods> queryWrapper = QueryGenerator.initQueryWrapper(omsGoods, req.getParameterMap());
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
		Page<OmsGoods> page = new Page<OmsGoods>(pageNo, pageSize);
		IPage<OmsGoods> pageList = omsGoodsService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsGoodsPage
	 * @return
	 */
	@AutoLog(value = "oms_goods-添加")
	@ApiOperation(value="oms_goods-添加", notes="oms_goods-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsGoodsPage omsGoodsPage) {
		OmsGoods omsGoods = new OmsGoods();
		BeanUtils.copyProperties(omsGoodsPage, omsGoods);
		omsGoods.setDmBox(omsGoodsPage.getOmsTierBox());//每层箱数
		omsGoods.setDmNum(omsGoodsPage.getOmsStacking());//堆码层数
		omsGoods.setEachdBox(omsGoodsPage.getOmsBoxCount());//每箱数量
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
			omsGoods.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		if(omsGoods.getOmsLongs() == null){
			omsGoods.setOmsLongs("0");
		}
		if(omsGoods.getOmsWidths() == null){
			omsGoods.setOmsWidths("0");
		}
		if(omsGoods.getOmsHeighs() == null){
			omsGoods.setOmsHeighs("0");
		}
		if(omsGoods.getOmsRoughWeight()==null){
			omsGoods.setOmsRoughWeight("0");
		}
		QueryWrapper<OmsGoods> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(OmsGoods::getOmsGoodsCode,omsGoodsPage.getOmsGoodsCode());
		List<OmsGoods> list = omsGoodsService.list(queryWrapper);
		if (CollectionUtils.isEmpty(list)){
			omsGoodsService.saveMain(omsGoods, omsGoodsPage.getOmsGoodsConfigList());
		}else{
			return  Result.error("C220(01):操作失败！物料编码已存在，请确认");
		}
		//同步到wms
		Result<?> results = omsGoodsService.SyncItems(omsGoods);
		return  Result.OK(results.getMessage());
	}

	/**
	 *  编辑
	 *
	 * @param omsGoodsPage
	 * @return
	 */
	@AutoLog(value = "oms_goods-编辑")
	@ApiOperation(value="oms_goods-编辑", notes="oms_goods-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsGoodsPage omsGoodsPage) {
		OmsGoods omsGoods = new OmsGoods();
		BeanUtils.copyProperties(omsGoodsPage, omsGoods);
		OmsGoods omsGoodsEntity = omsGoodsService.getById(omsGoods.getId());
		if(omsGoodsEntity==null) {
			return Result.error("C220(02):oms_goods-编辑,[id:%s]未找到对应数据",omsGoods.getId());
		}
		LambdaQueryWrapper<OmsGoods> qw=new LambdaQueryWrapper<>();
		qw.eq(OmsGoods::getOmsGoodsCode,omsGoodsPage.getOmsGoodsCode());
		qw.ne(OmsGoods::getId,omsGoods.getId());
		List<OmsGoods> omsGoodsOther=omsGoodsService.list(qw);
		if (CollectionUtils.isNotEmpty(omsGoodsOther)){
			return  Result.error("C220(03):操作失败,物料编码已重复！%s",omsGoodsOther.get(0).getOmsGoodsName());
		}else{
			omsGoodsService.updateMain(omsGoods, omsGoodsPage.getOmsGoodsConfigList());
			return Result.OK("编辑成功!");
		}
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_goods-通过id删除")
	@ApiOperation(value="oms_goods-通过id删除", notes="oms_goods-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsGoodsService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "oms_goods-批量删除")
	@ApiOperation(value="oms_goods-批量删除", notes="oms_goods-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsGoodsService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_goods-通过id查询")
	@ApiOperation(value="oms_goods-通过id查询", notes="oms_goods-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsGoods omsGoods = omsGoodsService.getById(id);
		if(omsGoods==null) {
			return Result.error("C220(04):oms_goods-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(omsGoods);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_goods_config通过主表ID查询")
	@ApiOperation(value="oms_goods_config主表ID查询", notes="oms_goods_config-通主表ID查询")
	@GetMapping(value = "/queryOmsGoodsConfigByMainId")
	public Result<?> queryOmsGoodsConfigListByMainId(@RequestParam(name="id",required=true) String id) {
		OmsGoods omsGoods = omsGoodsService.getById(id);
		List<OmsGoodsConfig> omsGoodsConfigList = omsGoodsConfigService.selectByMainId(omsGoods.getOmsGoodsCode());
		return Result.OK(omsGoodsConfigList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsGoods
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsGoods omsGoods) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<OmsGoods> queryWrapper = QueryGenerator.initQueryWrapper(omsGoods, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<OmsGoods> queryList = omsGoodsService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<OmsGoods> omsGoodsList = new ArrayList<OmsGoods>();
      if(oConvertUtils.isEmpty(selections)) {
          omsGoodsList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          omsGoodsList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<OmsGoodsPage> pageList = new ArrayList<OmsGoodsPage>();
      for (OmsGoods main : omsGoodsList) {
          OmsGoodsPage vo = new OmsGoodsPage();
          BeanUtils.copyProperties(main, vo);
          List<OmsGoodsConfig> omsGoodsConfigList = omsGoodsConfigService.selectByMainId(main.getOmsGoodsCode());
          vo.setOmsGoodsConfigList(omsGoodsConfigList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "oms_goods列表");
      mv.addObject(NormalExcelConstants.CLASS, OmsGoodsPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("oms_goods数据", "导出人:"+sysUser.getRealname(), "oms_goods"));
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
			  List<OmsGoodsPage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsGoodsPage.class, params);
              for (OmsGoodsPage omsGoodsPage : list) {
				  OmsGoods omsGoods = new OmsGoods();
				  BeanUtils.copyProperties(omsGoodsPage, omsGoods);
				  BeanUtils.copyProperties(omsGoodsPage, omsGoods);
				  omsGoods.setDmBox(omsGoodsPage.getOmsTierBox());//每层箱数
				  omsGoods.setDmNum(omsGoodsPage.getOmsStacking());//堆码层数
				  omsGoods.setEachdBox(omsGoodsPage.getOmsBoxCount());//每箱数量
				  if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
					  omsGoods.setOmsSuplyCode(dataisolation.getSupplyNo());
				  }
				  omsGoodsService.saveMain(omsGoods, omsGoodsPage.getOmsGoodsConfigList());
				  //同步到wms
				  Result<?> results = omsGoodsService.SyncItems(omsGoods);
             }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C220(05):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C220(06):文件导入失败！");
    }

}
