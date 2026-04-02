package com.base.modules.jeeoms.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeeoms.constant.OmsCommonConstant;
import com.base.modules.jeeoms.entity.*;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.*;
import com.base.modules.jeeoms.upsEntity.vo.OmsBusiImPage;
import com.base.modules.jeeoms.upsEntity.vo.OmsBusiImimportPage;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseSupplyVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

 /**
 * @Description: oms_busi_im
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
@Api(tags="oms_busi_im")
@RestController
@RequestMapping("/jeeoms/omsBusiIm")
@Slf4j
public class OmsBusiImController {
	@Autowired
	private IOmsBusiImService omsBusiImService;
	@Autowired
	private IOmsBusiImInfoService omsBusiImInfoService;
	 @Autowired
	 private IOmsSaleOrdersService omsSaleOrdersService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsFeign wmsFeign;
	 @Autowired
	 private IOmsGoodsService omsGoodsService;
	/**
	 * 分页列表查询
	 *
	 * @param omsBusiIm
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "oms_busi_im-分页列表查询")
	@ApiOperation(value="oms_busi_im-分页列表查询", notes="oms_busi_im-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsBusiIm omsBusiIm,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsBusiIm> queryWrapper = QueryGenerator.initQueryWrapper(omsBusiIm, req.getParameterMap());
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
		Page<OmsBusiIm> page = new Page<OmsBusiIm>(pageNo, pageSize);
		IPage<OmsBusiIm> pageList = omsBusiImService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsBusiImPage
	 * @return
	 */
	@AutoLog(value = "oms_busi_im-添加")
	@ApiOperation(value="oms_busi_im-添加", notes="oms_busi_im-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsBusiImPage omsBusiImPage) {
		OmsBusiIm omsBusiIm = new OmsBusiIm();
		BeanUtils.copyProperties(omsBusiImPage, omsBusiIm);
        List<OmsBusiImInfo> omsBusiImInfoList = omsBusiImPage.getOmsBusiImInfoList();
        for (OmsBusiImInfo omsBusiImInfo : omsBusiImInfoList) {
            omsBusiImInfo.setProductionTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        }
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
			omsBusiIm.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsBusiIm.setOmsShipmentsStatus(OmsCommonConstant.BusiIMDEFAULTSTAUS);
		omsBusiImService.saveMain(omsBusiIm, omsBusiImPage.getOmsBusiImInfoList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsBusiImPage
	 * @return
	 */
	@AutoLog(value = "oms_busi_im-编辑")
	@ApiOperation(value="oms_busi_im-编辑", notes="oms_busi_im-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsBusiImPage omsBusiImPage) {
		OmsBusiIm omsBusiIm = new OmsBusiIm();
		BeanUtils.copyProperties(omsBusiImPage, omsBusiIm);
		omsBusiImService.updateMain(omsBusiIm, omsBusiImPage.getOmsBusiImInfoList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_busi_im-通过id删除")
	@ApiOperation(value="oms_busi_im-通过id删除", notes="oms_busi_im-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsBusiImService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "oms_busi_im-批量删除")
	@ApiOperation(value="oms_busi_im-批量删除", notes="oms_busi_im-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsBusiImService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_busi_im-通过id查询")
	@ApiOperation(value="oms_busi_im-通过id查询", notes="oms_busi_im-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsBusiIm omsBusiIm = omsBusiImService.getById(id);
		if(omsBusiIm==null) {
			return Result.error("C213(01):oms_busi_im-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(omsBusiIm);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_busi_im_info通过主表ID查询")
	@ApiOperation(value="oms_busi_im_info主表ID查询", notes="oms_busi_im_info-通主表ID查询")
	@GetMapping(value = "/queryOmsBusiImInfoByMainId")
	public Result<?> queryOmsBusiImInfoListByMainId(@RequestParam(name="id",required=true) String id) {
		List<OmsBusiImInfo> omsBusiImInfoList = omsBusiImInfoService.selectByMainId(id);
		return Result.OK(omsBusiImInfoList);
	}

	 /**
	  * 生成wms入库预约
	  *
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "生成wms入库预约")
	 @ApiOperation(value="生成wms入库预约", notes="生成wms入库预约")
	 @GetMapping(value = "/createRk")
	 public Result<?> createRk(@RequestParam(name="id",required=true) String id) {
		 List<OmsBusiIm> omsBusiIms = omsBusiImService.lambdaQuery().eq(OmsBusiIm::getImNo, id).list();
		 Assert.notEmpty(omsBusiIms,"查无此单");
		 OmsBusiIm omsBusiIm = omsBusiIms.get(0);
		 List<OmsBusiImInfo> omsBusiImInfos = omsBusiImInfoService.selectByMainId(id);
		 Result<?> inReservation = omsBusiImService.createInReservation(omsBusiIm, omsBusiImInfos);
		 if (inReservation.getCode()==200){
			 omsBusiIm.setOmsShipmentsStatus("已推送");
			 omsBusiImService.updateById(omsBusiIm);
			 return Result.OK(inReservation.getMessage());
		 }
		 return Result.error(inReservation.getMessage());
	 }


    /**
    * 导出excel
    *
    * @param request
    * @param omsBusiIm
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsBusiIm omsBusiIm) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<OmsBusiIm> queryWrapper = QueryGenerator.initQueryWrapper(omsBusiIm, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<OmsBusiIm> queryList = omsBusiImService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<OmsBusiIm> omsBusiImList = new ArrayList<OmsBusiIm>();
      if(oConvertUtils.isEmpty(selections)) {
          omsBusiImList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          omsBusiImList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<OmsBusiImPage> pageList = new ArrayList<OmsBusiImPage>();
      for (OmsBusiIm main : omsBusiImList) {
          OmsBusiImPage vo = new OmsBusiImPage();
          BeanUtils.copyProperties(main, vo);
          List<OmsBusiImInfo> omsBusiImInfoList = omsBusiImInfoService.selectByMainId(main.getImNo());
          vo.setOmsBusiImInfoList(omsBusiImInfoList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "oms_busi_im列表");
      mv.addObject(NormalExcelConstants.CLASS, OmsBusiImPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("oms_busi_im数据", "导出人:"+sysUser.getRealname(), "oms_busi_im"));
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
	  LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
          try {
			  Integer index = 0;
			  Map<String, String> repeatMap = new HashMap<>();
              List<OmsBusiImimportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsBusiImimportPage.class, params);
			  for (OmsBusiImimportPage item : list) {
				  System.out.println(item);
			  }
//			  System.out.println(JSON.toJSONString(list));
//              for (OmsBusiImPage page : list) {
//                  OmsBusiIm po = new OmsBusiIm();
//                  BeanUtils.copyProperties(page, po);
//                  omsBusiImService.saveMain(po, page.getOmsBusiImInfoList());
//              }
//			    根据EXCEL整导入的两个VO
//              0，判断数据合法性（0，检查必字段输是否为空，1，数据在系统是否存在，仓库，供应商，订单类型，物料，供应商；2，三方订单号是否已经导入）
//			    1，去重，根据订单号               用类似的方法  dayPlans = pageList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
//              2，循环去重的list，组装为OmsBusiImPage
//				3，omsBusiImService.saveMain
// TODO: 2023/2/6 刘亚东
			  List<String> FieldJudgment = new ArrayList<>();
			  Collections.addAll(FieldJudgment, "warehouseCode", "omsThirdpartyorderCode", "orderType",
					  "shPlace","materialCode","materialName","batchNo","expectTime",
					  "planNum");

			  list = list.stream().filter(item -> item.getOmsThirdpartyorderCode()!=null).collect(Collectors.toList());

			  List<OmsBusiImimportPage> list2 = list.stream()
					  .collect(Collectors.collectingAndThen(
							  Collectors.toCollection(() -> new TreeSet<>(
									  Comparator.comparing(o -> o.getOmsThirdpartyorderCode()))), ArrayList::new));
			  System.out.println(JSON.toJSONString(list2));
			  for (OmsBusiImimportPage page : list2) {
				  //查询供应商
				  Result<?> result = wmsFeign.listbaseSupply(loginUser.getSupplierCodes());
				  BaseSupplyVo baseSupplyVo = new BaseSupplyVo();
				  if (result.getCode()==200){
					  baseSupplyVo = JSON.parseObject(result.getResult().toString(), BaseSupplyVo.class);
				  }
				  if(baseSupplyVo == null){
					  throw  new JeecgBootException("供应商不存在");
				  }
				  OmsBusiIm  omsBusiIm = new OmsBusiIm();
				  //子表集合
				  List<OmsBusiImInfo> listDetail = new ArrayList<>();
				  BeanUtils.copyProperties(page, omsBusiIm);
				  omsBusiIm.setOmsSuplyCode(baseSupplyVo.getSupplyNo());
				  omsBusiIm.setOmsOrderType("06");
				  for (OmsBusiImimportPage page2 : list) {
						List<String> list1 = omsSaleOrdersService.checkObjFieldIsNull(page2, FieldJudgment);
						if(CollectionUtil.isEmpty(list1)){
							if(page.getOmsThirdpartyorderCode().equals(page2.getOmsThirdpartyorderCode())){
								ConfWhs confWhs = new ConfWhs();
								//查询仓库
								Result<?> result2 = wmsFeign.listConfWh(page2.getWarehouseCode());
								if (result.getCode()==200){
									confWhs = JSON.parseObject(result.getResult().toString(), ConfWhs.class);
								}
								if(confWhs == null){
									throw  new JeecgBootException("仓库不存在");
								}
								//查询物料
								LambdaQueryWrapper<OmsGoods> qw = new LambdaQueryWrapper<>();
								qw.eq(OmsGoods::getOmsGoodsCode,page2.getMaterialCode());
								qw.eq(OmsGoods::getOmsSuplyCode,baseSupplyVo.getSupplyNo());
								OmsGoods omsGoods = omsGoodsService.getOne(qw,false);
								if(omsGoods == null){
									throw  new JeecgBootException("物料不存在");
								}
								OmsBusiImInfo omsBusiImInfo = new OmsBusiImInfo();
								BeanUtils.copyProperties(page2, omsBusiImInfo);
								omsBusiImInfo.setMaterialName(omsGoods.getOmsGoodsName());
								omsBusiImInfo.setUnit(omsGoods.getOmsGoodsUnit());
								listDetail.add(omsBusiImInfo);
							}

						}else {
							throw new JeecgBootException("字段不能为空"+list1.toString());
						}
				  }
				  omsBusiIm.setOmsShipmentsStatus("待推送");
				  omsBusiImService.saveMain(omsBusiIm,listDetail);
			  }

			  return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C213(02):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C213(03):文件导入失败！");
    }



	 /**
	  * excel模板下载
	  *
	  * @param request
	  * @param response
	  * @return
	  */
	 @RequestMapping(value = "/downloadExcel", method = RequestMethod.GET)
	 public ModelAndView downloadExcel(HttpServletRequest request, HttpServletResponse response) {
		 // Step.4 AutoPoi 导出Excel
		 List<OmsBusiImimportPage> pageList = new ArrayList<OmsBusiImimportPage>();
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "入库预约列表");
		 mv.addObject(NormalExcelConstants.CLASS, OmsBusiImimportPage.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("入库预约数据","入库预约数据"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
		 return mv;
	 }
	 /**
	  * wms入库完成调用接口修改订单状态
	  * @param omsOrderCode    单号
	  * @param omsShipmentsStatus  状态
	  * @return
	  */
	 @GetMapping(value = "/editomsBusiIm")
	 public Result<?> editomsBusiIm(@RequestParam(name="omsOrderCode",required=true) String omsOrderCode,
									@RequestParam(name="omsShipmentsStatus",required=true) String omsShipmentsStatus) {
		 List<OmsBusiIm> omsBusiIms = omsBusiImService.lambdaQuery().eq(OmsBusiIm::getImNo, omsOrderCode).list();
		 if (CollectionUtil.isEmpty(omsBusiIms)){
			 return Result.error("C213(04):[imNo:%s]查无此单",omsOrderCode);
		 }
		 OmsBusiIm omsBusiIm = omsBusiIms.get(0);
		 omsBusiIm.setOmsShipmentsStatus(omsShipmentsStatus);
		 return Result.OK(omsBusiImService.updateById(omsBusiIm));
	 }

}
