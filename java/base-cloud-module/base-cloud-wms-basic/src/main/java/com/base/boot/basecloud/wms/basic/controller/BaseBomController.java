package com.base.boot.basecloud.wms.basic.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.basic.entity.BaseBom;
import com.base.boot.basecloud.wms.basic.entity.BaseBomChildren;
import com.base.boot.basecloud.wms.basic.service.IBaseBomChildrenService;
import com.base.boot.basecloud.wms.basic.service.IBaseBomService;
import com.base.boot.basecloud.wms.basic.util.MyBeanUtils;
import com.base.boot.basecloud.wms.basic.vo.BaseBomPage;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.BASE_DEFAULT_CODE_TYPE_10;

/**
 * @Description: BOM母件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="BOM母件管理")
@RestController
@RequestMapping("/base/baseBom")
@Slf4j
public class BaseBomController extends BaseController<BaseBom, IBaseBomService> {
	@Autowired
	private IBaseBomService baseBomService;
	@Autowired
	private IBaseBomChildrenService baseBomChildrenService;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;
	/**
	 * 分页列表查询
	 *
	 * @param baseBom
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "BOM母件管理-分页列表查询")
	@ApiOperation(value="BOM母件管理-分页列表查询", notes="BOM母件管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseBom baseBom,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseBom> queryWrapper = QueryGenerator.initQueryWrapper(baseBom, req.getParameterMap());
		Page<BaseBom> page = new Page<BaseBom>(pageNo, pageSize);
		IPage<BaseBom> pageList = baseBomService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseBomPage
	 * @return
	 */
	@AutoLog(value = "BOM母件管理-添加")
	@ApiOperation(value="BOM母件管理-添加", notes="BOM母件管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseBomPage baseBomPage) {
		BaseBom baseBom = new BaseBom();
		BeanUtils.copyProperties(baseBomPage, baseBom);
		if(StringUtil.isEmpty(baseBom.getSeq())){
			String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BASE_BOM,BASE_DEFAULT_CODE_TYPE_10);
			baseBom.setSeq(code);
		}
		baseBomService.saveMain(baseBom, baseBomPage.getBaseBomChildrenList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseBomPage
	 * @return
	 */
	@AutoLog(value = "BOM母件管理-编辑")
	@ApiOperation(value="BOM母件管理-编辑", notes="BOM母件管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseBomPage baseBomPage) {
		BaseBom baseBom = new BaseBom();
		BeanUtils.copyProperties(baseBomPage, baseBom);
		BaseBom baseBomEntity = baseBomService.getById(baseBom.getId());
		if(baseBomEntity==null) {
			return Result.error("C056(01):BOM母件管理-编辑,未找到对应数据");
		}
		baseBomService.updateById(baseBom);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "BOM母件管理-通过id删除")
	@ApiOperation(value="BOM母件管理-通过id删除", notes="BOM母件管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseBomService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "BOM母件管理-批量删除")
	@ApiOperation(value="BOM母件管理-批量删除", notes="BOM母件管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseBomService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "BOM母件管理-通过id查询")
	@ApiOperation(value="BOM母件管理-通过id查询", notes="BOM母件管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseBom baseBom = baseBomService.getById(id);
		if(baseBom==null) {
			return Result.error("C056(02):BOM母件管理-通过id查询,未找到对应数据");
		}
		return Result.OK(baseBom);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "BOM子件管理-通过主表ID查询")
	@ApiOperation(value="BOM子件管理-通过主表ID查询", notes="BOM子件管理-通过主表ID查询")
	@GetMapping(value = "/queryBaseBomChildrenByMainId")
	public Result<?> queryBaseBomChildrenListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseBomChildren> baseBomChildrenList = baseBomChildrenService.selectByMainId(id);
		IPage <BaseBomChildren> page = new Page<>();
		page.setRecords(baseBomChildrenList);
		page.setTotal(baseBomChildrenList.size());
		return Result.OK(page);
	}

	 /**
	  * 导出
	  * @return
	  */
	 @RequestMapping(value = "/exportXls")
	 public ModelAndView exportXls(HttpServletRequest request, BaseBom baseBom) {

		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BaseBom> queryWrapper = QueryGenerator.initQueryWrapper(baseBom, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<BaseBom> queryList = baseBomService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BaseBom> baseBomList = new ArrayList<BaseBom>();
		 if(oConvertUtils.isEmpty(selections)) {
			 baseBomList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 baseBomList = queryList.stream().filter(item -> selectionList.contains(item.getSeq())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<BaseBom> pageList = baseBomList;

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "BOM子件管理列表");
		 mv.addObject(NormalExcelConstants.CLASS, BaseBom.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("BOM子件管理数据", "导出人:"+sysUser.getRealname(), "BOM子件管理"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
		 return mv;
	 }

	 /**
	  * 导入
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
				 List<BaseBom> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseBom.class, params);
				 List<BaseBom> saveList = new ArrayList<>();
				 for (BaseBom bom : list) {
					 LambdaQueryWrapper<BaseBom> eq = new LambdaQueryWrapper<>();
					 eq.eq(BaseBom::getSeq,bom.getSeq());
					 eq.eq(BaseBom::getMotherNo1,bom.getMotherNo1());
					 BaseBom one = baseBomService.getOne(eq,false);
					 if (one!=null){
						 MyBeanUtils.copyBeanNotNull2Bean(bom, one);
						 baseBomService.updateById(one);
					 }else{
						 BaseBom po = new BaseBom();
						 BeanUtils.copyProperties(bom, po);
						 if (StringUtils.isBlank(po.getSeq())) {
							 String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BASE_BOM,BASE_DEFAULT_CODE_TYPE_10);
							 po.setSeq(code);
						 }
						 saveList.add(po);
					 }
				 }
				 baseBomService.saveBatch(saveList);
				 return Result.OK("文件导入成功！数据行数:" + saveList.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C056(03):文件导入失败:%s",e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.OK("C056(04):文件导入失败！");
	 }
	 /**
	  * 导出excel
	  *
	  * @param request
	  */
	 @RequestMapping(value = "/exportXls1")
	 public ModelAndView exportXls1(HttpServletRequest request, BaseBomChildren baseBomChildren) {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BaseBomChildren> queryWrapper = QueryGenerator.initQueryWrapper(baseBomChildren, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<BaseBomChildren> queryList = baseBomChildrenService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BaseBomChildren> baseBomList = new ArrayList<BaseBomChildren>();
		 if(oConvertUtils.isEmpty(selections)) {
			 baseBomList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 baseBomList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<BaseBomChildren> pageList = baseBomList;
//		 for (BaseBom main : baseBomList) {
//			 BaseBomPage vo = new BaseBomPage();
//			 BeanUtils.copyProperties(main, vo);
//			 List<BaseBomChildren> baseBomChildrenList = baseBomChildrenService.selectByMainId(main.getMotherNo1());
//			 vo.setBaseBomChildrenList(baseBomChildrenList);
//			 pageList.add(vo);
//		 }

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "BOM子件管理列表");
		 mv.addObject(NormalExcelConstants.CLASS, BaseBomChildren.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("BOM子件管理数据", "导出人:"+sysUser.getRealname(), "BOM子件管理"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
		 return mv;
	 }

//    /**
//    * 通过excel导入数据
//    *
//    * @param request
//    * @param response
//    * @return
//    */
//    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
//    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
//      MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
//      Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
//      for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
//          MultipartFile file = entity.getValue();// 获取上传文件对象
//          ImportParams params = new ImportParams();
//          params.setTitleRows(2);
//          params.setHeadRows(1);
//          params.setNeedSave(true);
//          try {
//              List<BaseBom> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseBom.class, params);
//			  for (BaseBom baseBom : list) {
//				  LambdaQueryWrapper<BaseBom> eq = new LambdaQueryWrapper<>();
//				  eq.eq(BaseBom::getSeq,baseBom.getSeq());
//				  BaseBom one = baseBomService.getOne(eq,false);
//				  if (one!=null){
//					  MyBeanUtils.copyBeanNotNull2Bean(baseBom, one);
//					  baseBomService.updateById(one);
//				  }else{
//					  BaseBom po = new BaseBom();
//					  BeanUtils.copyProperties(baseBom, po);
//					  baseBomService.save(po);
//				  }
//			  }
//              return Result.OK("文件导入成功！数据行数:" + list.size());
//          } catch (Exception e) {
//              log.error(e.getMessage(),e);
//              return Result.error("文件导入失败:"+e.getMessage());
//          } finally {
//              try {
//                  file.getInputStream().close();
//              } catch (IOException e) {
//                  e.printStackTrace();
//              }
//          }
//      }
//      return Result.OK("文件导入失败！");
//    }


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
				 List<BaseBomChildren> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseBomChildren.class, params);
				 List<BaseBomChildren> saveList = new ArrayList<>();
				 for (BaseBomChildren baseBomChildren : list) {
					 LambdaQueryWrapper<BaseBomChildren> eq = new LambdaQueryWrapper<>();
					 eq.eq(BaseBomChildren::getSeq,baseBomChildren.getSeq());
					 eq.eq(BaseBomChildren::getSonNo1,baseBomChildren.getSonNo1());
					 BaseBomChildren one = baseBomChildrenService.getOne(eq,false);
					 if (one!=null){
						 MyBeanUtils.copyBeanNotNull2Bean(baseBomChildren, one);
						 baseBomChildrenService.updateById(one);
					 }else{
						 BaseBomChildren po = new BaseBomChildren();
						 BeanUtils.copyProperties(baseBomChildren, po);
						 saveList.add(po);
					 }
				 }
				 baseBomChildrenService.saveBatch(saveList);
				 return Result.OK("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C056(05):文件导入失败:%s",e.getMessage());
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


	 /*--------------------------------子表处理-bom子表-begin----------------------------------------------*/
	 /**
	  * 通过主表ID查询
	  * @return
	  */
	 @AutoLog(value = "bom子表-通过主表ID查询")
	 @ApiOperation(value="bom子表-通过主表ID查询", notes="bom子表-通过主表ID查询")
	 @GetMapping(value = "/listBaseBomChildrenByMainId")
	 public Result<?> listBaseBomChildrenByMainId(BaseBomChildren baseBomChildren,
												  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
												  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
												  HttpServletRequest req) {
		 QueryWrapper<BaseBomChildren> queryWrapper = QueryGenerator.initQueryWrapper(baseBomChildren, req.getParameterMap());
		 Page<BaseBomChildren> page = new Page<BaseBomChildren>(pageNo, pageSize);
		 IPage<BaseBomChildren> pageList = baseBomChildrenService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }

	 /**
	  * 添加
	  * @param baseBomChildren
	  * @return
	  */
	 @AutoLog(value = "bom子表-添加")
	 @ApiOperation(value="bom子表-添加", notes="bom子表-添加")
	 @PostMapping(value = "/addBaseBomChildren")
	 public Result<?> addBaseBomChildren(@RequestBody BaseBomChildren baseBomChildren) {
//		 BaseBom bom = baseBomService.getBySeq(baseBomChildren.getSeq());
//		 baseBomChildren.setMotherNo1(bom.getMotherNo1());
		 baseBomChildrenService.save(baseBomChildren);
		 return Result.OK("添加成功！");
	 }

	 /**
	  * 编辑
	  * @param baseBomChildren
	  * @return
	  */
	 @AutoLog(value = "bom子表-编辑")
	 @ApiOperation(value="bom子表-编辑", notes="bom子表-编辑")
	 @PutMapping(value = "/editBaseBomChildren")
	 public Result<?> editBaseBomChildren(@RequestBody BaseBomChildren baseBomChildren) {
		 baseBomChildrenService.updateById(baseBomChildren);
		 return Result.OK("编辑成功!");
	 }

	 /**
	  * 通过id删除
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "bom子表-通过id删除")
	 @ApiOperation(value="bom子表-通过id删除", notes="bom子表-通过id删除")
	 @DeleteMapping(value = "/deleteBaseBomChildren")
	 public Result<?> deleteBaseBomChildren(@RequestParam(name="id",required=true) String id) {
		 baseBomChildrenService.removeById(id);
		 return Result.OK("删除成功!");
	 }

	 /**
	  * 批量删除
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "bom子表-批量删除")
	 @ApiOperation(value="bom子表-批量删除", notes="bom子表-批量删除")
	 @DeleteMapping(value = "/deleteBatchBaseBomChildren")
	 public Result<?> deleteBatchBaseBomChildren(@RequestParam(name="ids",required=true) String ids) {
		 this.baseBomChildrenService.removeByIds(Arrays.asList(ids.split(",")));
		 return Result.OK("批量删除成功!");
	 }

	 /**
	  * 导出
	  * @return
	  */
	 @RequestMapping(value = "/exportBaseBomChildren")
	 public ModelAndView exportBaseBomChildren(HttpServletRequest request, BaseBomChildren baseBomChildren) {
		 // Step.1 组装查询条件
		 QueryWrapper<BaseBomChildren> queryWrapper = QueryGenerator.initQueryWrapper(baseBomChildren, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 // Step.2 获取导出数据
		 List<BaseBomChildren> pageList = baseBomChildrenService.list(queryWrapper);
		 List<BaseBomChildren> exportList = null;

		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 if (oConvertUtils.isNotEmpty(selections)) {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 exportList = pageList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 } else {
			 exportList = pageList;
		 }

		 // Step.3 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "bom子表"); //此处设置的filename无效 ,前端会重更新设置一下
		 mv.addObject(NormalExcelConstants.CLASS, BaseBomChildren.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("bom子表报表", "导出人:" + sysUser.getRealname(), "bom子表"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
		 return mv;
	 }

	 /**
	  * 导入
	  * @return
	  */
	 @RequestMapping(value = "/importBaseBomChildren/{mainId}")
	 public Result<?> importBaseBomChildren(HttpServletRequest request, HttpServletResponse response, @PathVariable("mainId") String mainId) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<BaseBomChildren> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseBomChildren.class, params);
				 for (BaseBomChildren temp : list) {
					 temp.setSeq(mainId);
				 }
				 long start = System.currentTimeMillis();
				 baseBomChildrenService.saveBatch(list);
				 log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				 return Result.OK("文件导入成功！数据行数：" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(), e);
				 return Result.error("C056(06):文件导入失败:%s" , e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.error("C056(07):文件导入失败！");
	 }

	 /*--------------------------------子表处理-bom子表-end----------------------------------------------*/


 }
