package com.base.boot.basecloud.wms.inbound.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.boot.basecloud.wms.inbound.entity.BusiImInfo;
import com.base.boot.basecloud.wms.inbound.entity.BusiPoH;
import com.base.boot.basecloud.wms.inbound.entity.BusiPoI;
import com.base.boot.basecloud.wms.inbound.entity.BusiTaskIm;
import com.base.boot.basecloud.wms.inbound.service.IBusiImInfoService;
import com.base.boot.basecloud.wms.inbound.service.IBusiPoHService;
import com.base.boot.basecloud.wms.inbound.service.IBusiPoIService;
import com.base.boot.basecloud.wms.inbound.service.IBusiTaskImService;
import com.base.boot.basecloud.wms.inbound.vo.BusiPoHPage;
import com.base.modules.wms.importpage.BusiPoImport;
import com.base.modules.wms.util.MyBeanUtils;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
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
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 采购订单
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Api(tags="采购订单")
@RestController
@RequestMapping("/busi/busiPoH")
@Slf4j
public class BusiPoHController {
	@Autowired
	private IBusiPoHService busiPoHService;
	@Autowired
	private IBusiPoIService busiPoIService;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;
	 @Autowired
	 private IBaseGoodsService goodsService;
	 @Autowired
	 private IBusiImInfoService imInfoService;
	 @Autowired
	 private IBusiTaskImService busiTaskImService;
	/**
	 * 分页列表查询
	 *
	 * @param busiPoH
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "采购订单-分页列表查询")
	@ApiOperation(value="采购订单-分页列表查询", notes="采购订单-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiPoH busiPoH,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiPoH> queryWrapper = QueryGenerator.initQueryWrapper(busiPoH, req.getParameterMap());
		Page<BusiPoH> page = new Page<BusiPoH>(pageNo, pageSize);
		IPage<BusiPoH> pageList = busiPoHService.page(page, queryWrapper);
		return Result.OK(pageList);
	}


	 /**
	  * 分页列表查询
	  *
	  * @return
	  */
	 @AutoLog(value = "采购订单-分页列表查询")
	 @ApiOperation(value="采购订单-分页列表查询", notes="采购订单-分页列表查询")
	 @GetMapping(value = "/getStatusTotal")
	 public Result<?> getStatusTotal() {
		 Map<String,String> map = busiPoHService.getStatusTotal();
		 if (map == null) {
			 map = new HashMap<>();
			 map.put(TASK_STATUS_YWC,"0");
			 map.put(TASK_STATUS_WWC,"0");
			 map.put(TASK_STATUS_YQX,"0");
		 }
		 return Result.OK(map);
	 }

	/**
	 *   添加
	 *
	 * @param busiPoHPage
	 * @return
	 */
	@AutoLog(value = "采购订单-添加")
	@ApiOperation(value="采购订单-添加", notes="采购订单-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiPoHPage busiPoHPage) {
		BusiPoH busiPoH = new BusiPoH();
		BeanUtils.copyProperties(busiPoHPage, busiPoH);
		String pono = generateCodeUtil.generateCode("busi_po", CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
		busiPoH.setPoNo(pono);
		busiPoH.setStatus(TASK_DAYPLAN_STATUS_WWC);
		busiPoHService.saveMain(busiPoH, busiPoHPage.getBusiPoIList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiPoHPage
	 * @return
	 */
	@AutoLog(value = "采购订单-编辑")
	@ApiOperation(value="采购订单-编辑", notes="采购订单-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiPoHPage busiPoHPage) {
		BusiPoH busiPoH = new BusiPoH();
		BeanUtils.copyProperties(busiPoHPage, busiPoH);
		BusiPoH busiPoHEntity = busiPoHService.getById(busiPoH.getId());
		if(busiPoHEntity==null) {
			return Result.error("C100(01):采购订单-编辑,[id:%s]未找到对应数据",busiPoH.getId());
		}
		busiPoHService.updateMain(busiPoH, busiPoHPage.getBusiPoIList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采购订单-通过id删除")
	@ApiOperation(value="采购订单-通过id删除", notes="采购订单-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
	
		BusiPoH busiPoH = busiPoHService.getById(id);
		if(busiPoH==null) {
			return Result.error("C100(02):采购订单 - 通过 id 删除，[id:%s]未找到对应数据",id);
		}
		String poNo = busiPoH.getPoNo();
		LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
		qwImInfo.eq(BusiImInfo::getAttr5,poNo);
		qwImInfo.ne(BusiImInfo::getStatus,TASK_DAYPLAN_STATUS_YQX);
		int count = imInfoService.count(qwImInfo);
		if (count > 0) {
			return Result.error("C100(03):采购订单 - 通过 id 删除，[poNo:%s]请先取消入库预约!",poNo);
		}
			
		// 新增：检查是否有关联的未完成的入库任务
		// 先查询所有关联的入库预约单号
		LambdaQueryWrapper<BusiImInfo> qwImInfo2 = new LambdaQueryWrapper<>();
		qwImInfo2.select(BusiImInfo::getImNo);
		qwImInfo2.eq(BusiImInfo::getAttr5, poNo);
		List<BusiImInfo> imInfoList = imInfoService.list(qwImInfo2);
				
		if (!imInfoList.isEmpty()) {
			List<String> imNos = imInfoList.stream()
				.map(BusiImInfo::getImNo)
				.collect(Collectors.toList());
					
			// 检查这些入库预约是否有未完成任务
			LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
			qwTask.in(BusiTaskIm::getLinkNo, imNos);
			qwTask.ne(BusiTaskIm::getTaskStatus, TASK_DAYPLAN_STATUS_YWC);
			int taskCount = busiTaskImService.count(qwTask);
					
			if (taskCount > 0) {
				return Result.error("C100(04):采购订单 - 通过 id 删除，[poNo:%s]存在未完成的入库任务，请先处理相关任务!",poNo);
			}
		}
	
		busiPoH.setStatus(TASK_DAYPLAN_STATUS_YQX);
		busiPoHService.updateById(busiPoH);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "采购订单-批量删除")
	@ApiOperation(value="采购订单-批量删除", notes="采购订单-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiPoHService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采购订单-通过id查询")
	@ApiOperation(value="采购订单-通过id查询", notes="采购订单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiPoH busiPoH = busiPoHService.getById(id);
		if(busiPoH==null) {
			return Result.error("C100(04):采购订单-通过id查询,[id%s]未找到对应数据",id);
		}
		return Result.OK(busiPoH);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采购订单详情-通过主表ID查询")
	@ApiOperation(value="采购订单详情-通过主表ID查询", notes="采购订单详情-通过主表ID查询")
	@GetMapping(value = "/queryBusiPoIByMainId")
	public Result<?> queryBusiPoIListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BusiPoI> busiPoIList = busiPoIService.selectByMainId(id);
		IPage <BusiPoI> page = new Page<>();
		page.setRecords(busiPoIList);
		page.setTotal(busiPoIList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiPoH
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiPoH busiPoH) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<BusiPoH> queryWrapper = QueryGenerator.initQueryWrapper(busiPoH, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<BusiPoH> queryList = busiPoHService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<BusiPoH> busiPoHList = new ArrayList<BusiPoH>();
      if(oConvertUtils.isEmpty(selections)) {
          busiPoHList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          busiPoHList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<BusiPoH> pageList = busiPoHList;
//      for (BusiPoH main : busiPoHList) {
//          BusiPoHPage vo = new BusiPoHPage();
//          BeanUtils.copyProperties(main, vo);
//          List<BusiPoI> busiPoIList = busiPoIService.selectByMainId(main.getPoNo());
//          vo.setBusiPoIList(busiPoIList);
//          pageList.add(vo);
//      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "采购订单列表");
      mv.addObject(NormalExcelConstants.CLASS, BusiPoH.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("采购订单数据", "导出人:"+sysUser.getRealname(), "采购订单"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
    }


	 /**
	  * 导出excel
	  *
	  * @param request
	  * @param busiPoI
	  */
	 @RequestMapping(value = "/exportXls1")
	 public ModelAndView exportXls1(HttpServletRequest request, BusiPoI busiPoI) {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BusiPoI> queryWrapper = QueryGenerator.initQueryWrapper(busiPoI, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<BusiPoI> queryList = busiPoIService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BusiPoI> busiPoIList = new ArrayList<BusiPoI>();
		 if(oConvertUtils.isEmpty(selections)) {
			 busiPoIList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 busiPoIList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<BusiPoI> pageList = busiPoIList;
//		 for (BusiPoH main : busiPoHList) {
//			 BusiPoHPage vo = new BusiPoHPage();
//			 BeanUtils.copyProperties(main, vo);
//			 List<BusiPoI> busiPoIList = busiPoIService.selectByMainId(main.getPoNo());
//			 vo.setBusiPoIList(busiPoIList);
//			 pageList.add(vo);
//		 }

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "采购订单列表");
		 mv.addObject(NormalExcelConstants.CLASS, BusiPoI.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("采购订单数据", "导出人:"+sysUser.getRealname(), "采购订单"));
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
              List<BusiPoH> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiPoH.class, params);
			  for (BusiPoH busiPoH : list) {
				  LambdaQueryWrapper<BusiPoH> eq = new LambdaQueryWrapper<>();
				  eq.eq(BusiPoH::getPoNo,busiPoH.getPoNo());
				  BusiPoH one = busiPoHService.getOne(eq,false);
				  if (one!=null){
					  MyBeanUtils.copyBeanNotNull2Bean(busiPoH, one);
					  busiPoHService.updateById(one);
				  }else{
					  BusiPoH po = new BusiPoH();
					  BeanUtils.copyProperties(busiPoH, po);
					  busiPoHService.save(po);
				  }
			  }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C100(05):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C100(06):文件导入失败！");
    }


	 /**
	  * 通过excel导入数据
	  *
	  * @param request
	  * @param response
	  * @return
	  */
	 @RequestMapping(value = "/importExcel1", method = RequestMethod.POST)
	 public Result<?> importExcel1(HttpServletRequest request, HttpServletResponse response) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<BusiPoI> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiPoI.class, params);
				 busiPoIService.saveBatch(list);
				 return Result.OK("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C100(07):文件导入失败:%s",e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.error("C100(08):文件导入失败！");
	 }


	 /**
	  * 通过excel导入数据
	  *
	  * @param request
	  * @param response
	  * @return
	  */
	 @RequestMapping(value = "/importExcel2", method = RequestMethod.POST)
	 public Result<?> importExcel2(HttpServletRequest request, HttpServletResponse response) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
//			 params.setTitleRows(2);
//			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<BusiPoImport> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiPoImport.class, params);

				 Map<String, List<BusiPoImport>> map = list.stream().collect(Collectors.groupingBy(BusiPoImport::getPoNo, Collectors.toList()));

				 List<BusiPoH> poHS = new ArrayList<>();
				 List<BusiPoI> poIS = new ArrayList<>();

				 for (Map.Entry<String, List<BusiPoImport>> entry : map.entrySet()) {
					 List<BusiPoImport> value = entry.getValue();
					 BusiPoImport busiPoImport1 = value.get(0);
					 BusiPoH poH = new BusiPoH();
					 String trim1 = busiPoImport1.getSupplyNo().trim();
					 busiPoImport1.setSupplyNo(trim1);
					 BeanUtils.copyProperties(busiPoImport1,poH);

					 if (StringUtils.isBlank(busiPoImport1.getPlanDate()) || StringUtils.isBlank(busiPoImport1.getPlanTime())){
						 return Result.error("C100(09):到货日期或到货时间不能为空！");
					 }
					 BusiPoH byPoNo = busiPoHService.getByPoNo(busiPoImport1.getPoNo());
					 if (byPoNo != null) {
						 return Result.error("C100(10):[poNo:%s]采购订单已存在",byPoNo.getPoNo());
					 }
					 String planDate = busiPoImport1.getPlanDate();
					 String dhsj = busiPoImport1.getPlanTime();
					 SimpleDateFormat format = DateUtils.yymmddhhmmss1.get();
					 if (planDate.contains("-") && dhsj.contains(":")){
						 format = DateUtils.datetimeFormat.get();
					 }else if (planDate.contains("-") && !dhsj.contains(":")){
						 format = DateUtils.datetimeFormat1.get();
					 }else if (!planDate.contains("-") && dhsj.contains(":")){
						 format = DateUtils.datetimeFormat2.get();
					 }
					 String str = busiPoImport1.getPlanDate() + " " + busiPoImport1.getPlanTime();

					 Date planTime = DateUtils.str2Date(str,format);
					 poH.setPlanTime(planTime);
					 poH.setPoCgy(busiPoImport1.getCreateBy());
					 poH.setStatus(TASK_DAYPLAN_STATUS_WWC);
					 poHS.add(poH);
					 for (BusiPoImport busiPoImport : value) {

						 BusiPoI poI = new BusiPoI();
						 if (StringUtils.isBlank(busiPoImport.getPlanDate()) || StringUtils.isBlank(busiPoImport.getPlanTime())){
							 return Result.error("C100(11):[PlanDate:%s]到货日期不能为空" , busiPoImport.getPlanDate());
						 }

						 BaseGoods materialCode = goodsService.getByGoodsNo(busiPoImport.getMaterialCode());
						 if (materialCode == null) {
							 return Result.error("C100(12):[materialCode:%s]物料信息不存在",busiPoImport.getMaterialCode());
						 }

						 BeanUtils.copyProperties(busiPoImport,poI);
						 String trim = busiPoImport.getMaterialCode().trim();
						 poI.setMaterialCode(trim);
						 poI.setPoNum(busiPoImport.getPoNum());
						 poI.setIsReturn("0");
						 poI.setStatus("未清");

						 poIS.add(poI);
					 }

				 }

				 busiPoHService.saveBatch(poHS);
				 busiPoIService.saveBatch(poIS);
				 return Result.OK("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C100(13):文件导入失败:%s",e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.error("C100(14):文件导入失败！");
	 }


	 /**
	  * 导出excel模板
	  *
	  * @param request
	  * @param busiPoI
	  */
	 @RequestMapping(value = "/exportXls2")
	 public ModelAndView exportXls2(HttpServletRequest request, BusiPoI busiPoI) {
		 // Step.1 组装查询条件查询数据
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 // Step.3 组装pageList
		 List<BusiPoImport> pageList = new ArrayList<BusiPoImport>();
//		 for (BusiPoH main : busiPoHList) {
//			 BusiPoHPage vo = new BusiPoHPage();
//			 BeanUtils.copyProperties(main, vo);
//			 List<BusiPoI> busiPoIList = busiPoIService.selectByMainId(main.getPoNo());
//			 vo.setBusiPoIList(busiPoIList);
//			 pageList.add(vo);
//		 }

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "采购订单列表");
		 mv.addObject(NormalExcelConstants.CLASS, BusiPoImport.class);
		 ExportParams exportParams = new ExportParams();
		 mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		 mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
		 return mv;
	 }
}
