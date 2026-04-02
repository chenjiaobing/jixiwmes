package com.base.boot.basecloud.wms.basic.controller;
import java.math.BigDecimal;
import java.util.Date;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.system.base.controller.BaseController;
import com.base.common.util.StringUtil;
import com.base.boot.basecloud.wms.busi.entity.BusiRfidIni;
// @Deprecated - 缺失的依赖，待修复
// import com.base.boot.basecloud.wms.busi.service.IBusiRfidIniService;
import com.base.boot.basecloud.wms.basic.util.MyBeanUtils;
import org.apache.commons.lang.StringUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import com.base.boot.basecloud.wms.basic.entity.BaseContainerType;
import com.base.boot.basecloud.wms.basic.entity.BaseContainer;
import com.base.boot.basecloud.wms.basic.service.IBaseContainerService;
import com.base.boot.basecloud.wms.basic.service.IBaseContainerTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 盛具管理(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="盛具管理(主)")
@RestController
@RequestMapping("/base/baseContainer")
@Slf4j
public class BaseContainerController extends BaseController<BaseContainer, IBaseContainerService> {
	@Autowired
	private IBaseContainerService baseContainerService;
	@Autowired
	private IBaseContainerTypeService baseContainerTypeService;
	@Autowired
// @Deprecated - 缺失的依赖，待修复
// 	private IBusiRfidIniService rfidIniService;


	 /*---------------------------------主表处理-begin-------------------------------------*/

	 /**
	  * 分页列表查询
	  * @param baseContainer
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "盛具主表-分页列表查询")
	 @ApiOperation(value="盛具主表-分页列表查询", notes="盛具主表-分页列表查询")
	 @GetMapping(value = "/list")
	 public Result<?> queryPageList(BaseContainer baseContainer,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 QueryWrapper<BaseContainer> queryWrapper = QueryGenerator.initQueryWrapper(baseContainer, req.getParameterMap());
		 Page<BaseContainer> page = new Page<BaseContainer>(pageNo, pageSize);
		 IPage<BaseContainer> pageList = baseContainerService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }

	 /**
	  *   添加
	  * @param baseContainer
	  * @return
	  */
	 @AutoLog(value = "盛具主表-添加")
	 @ApiOperation(value="盛具主表-添加", notes="盛具主表-添加")
	 @PostMapping(value = "/add")
	 public Result<?> add(@RequestBody BaseContainer baseContainer) {
		 String containerType = baseContainer.getContainerType();
		 LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
		 qwCon.eq(BaseContainer::getContainerType,containerType);
		 int count = baseContainerService.count(qwCon);
		 if (count > 0) {
			 return Result.error("C059(01):盛具主表-添加,盛具名称不能重复！");
		 }
		 baseContainerService.save(baseContainer);
		 return Result.OK("添加成功！");
	 }

	 /**
	  *  编辑
	  * @param baseContainer
	  * @return
	  */
	 @AutoLog(value = "盛具主表-编辑")
	 @ApiOperation(value="盛具主表-编辑", notes="盛具主表-编辑")
	 @PutMapping(value = "/edit")
	 public Result<?> edit(@RequestBody BaseContainer baseContainer) {
		 baseContainerService.updateById(baseContainer);
		 return Result.OK("编辑成功!");
	 }

	 /**
	  * 通过id删除
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "盛具主表-通过id删除")
	 @ApiOperation(value="盛具主表-通过id删除", notes="盛具主表-通过id删除")
	 @DeleteMapping(value = "/delete")
	 public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		 baseContainerService.delMain(id);
		 return Result.OK("删除成功!");
	 }

	 /**
	  * 批量删除
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "盛具主表-批量删除")
	 @ApiOperation(value="盛具主表-批量删除", notes="盛具主表-批量删除")
	 @DeleteMapping(value = "/deleteBatch")
	 public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		 this.baseContainerService.delBatchMain(Arrays.asList(ids.split(",")));
		 return Result.OK("批量删除成功!");
	 }

	 /**
	  * 导出
	  * @return
	  */
	 @RequestMapping(value = "/exportXls")
	 public ModelAndView exportXls(HttpServletRequest request, BaseContainer baseContainer) {
		 // Step.1 组装查询条件
		 QueryWrapper<BaseContainer> queryWrapper = QueryGenerator.initQueryWrapper(baseContainer, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 // Step.2 获取导出数据
		 List<BaseContainer> pageList = baseContainerService.list(queryWrapper);
		 List<BaseContainer> exportList = null;

		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 if (oConvertUtils.isNotEmpty(selections)) {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 exportList = pageList.stream().filter(item -> selectionList.contains(item.getContainerType())).collect(Collectors.toList());
		 } else {
			 exportList = pageList;
		 }

		 // Step.3 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "盛具主表"); //此处设置的filename无效 ,前端会重更新设置一下
		 mv.addObject(NormalExcelConstants.CLASS, BaseContainer.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("盛具主表", "导出人:" + sysUser.getRealname(), "盛具子表"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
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
				 List<BaseContainer> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseContainer.class, params);
				 List<BaseContainer> list1 = new ArrayList<>();
				 List<BaseContainerType> containerTypeList = new ArrayList<>();
				 List<BusiRfidIni> rfidInis = new ArrayList<>();
				 for (BaseContainer temp : list) {
					 BaseContainer one = baseContainerService.getByConType(temp.getContainerType(),temp.getOwnerNo());
					 if (one != null) {
						 MyBeanUtils.copyBeanNotNull2Bean(temp,one);
						 baseContainerService.updateById(one);
					 }else{
						 list1.add(temp);
					 }
					 String containerSta = temp.getContainerSta();
					 String containerNumber = temp.getContainerNumber();

					 LambdaQueryWrapper<BaseContainerType> qwConType = new LambdaQueryWrapper<>();
					 qwConType.likeRight(BaseContainerType::getRfid,temp.getAttr1());
					 int count = baseContainerTypeService.count(qwConType);
					 count ++;
					 if ("1".equals(containerSta) && StringUtils.isNotBlank(containerNumber)){
						 int num = Integer.parseInt(containerNumber);
						 for (int i = 0; i < num; i++){
							 String uuid = StringUtil.getRfid4(temp.getAttr1(),count);

							 while (true) {
								 BaseContainerType con = baseContainerTypeService.getByStackNo(uuid);
								 if (con == null) {
									 break;
								 }
								 count++;
								 uuid = StringUtil.getRfid4(temp.getAttr1(),count);
							 }

							 BaseContainerType containerType = new BaseContainerType();
							 containerType.setContainerNo(uuid);
							 containerType.setRemark("系统生成");
							 containerType.setRfid(uuid);
							 containerType.setIsActive("1");
							 containerType.setIsUse("0");
							 containerType.setStartDate(new Date());
							 containerType.setPrice(new BigDecimal("0"));
							 containerType.setContainerType(temp.getContainerType());
							 containerTypeList.add(containerType);
							 count++;
							 if ("1".equals(temp.getAttr2())){
								 BusiRfidIni ini = new BusiRfidIni();
								 ini.setRfidType(temp.getContainerType());
								 ini.setRfidQuery(uuid);
								 ini.setRfidEpc(uuid);
								 ini.setRfidStatus("");
								 ini.setRemark("系统生成");
								 rfidInis.add(ini);
							 }
						 }
					 }

				 }
				 long start = System.currentTimeMillis();
				 baseContainerService.saveBatch(list1);
				 baseContainerTypeService.saveBatch(containerTypeList);
				 rfidIniService.saveBatch(rfidInis);
				 log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				 return Result.OK("文件导入成功！数据行数：" + list1.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(), e);
				 return Result.error("C059(02):文件导入失败:%s" , e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.error("C059(03):文件导入失败！");
	 }
	 /*---------------------------------主表处理-end-------------------------------------*/


	 /*--------------------------------子表处理-盛具子表-begin----------------------------------------------*/
	 /**
	  * 通过主表ID查询
	  * @return
	  */
	 @AutoLog(value = "盛具子表-通过主表ID查询")
	 @ApiOperation(value="盛具子表-通过主表ID查询", notes="盛具子表-通过主表ID查询")
	 @GetMapping(value = "/listBaseContainerTypeByMainId")
	 public Result<?> listBaseContainerTypeByMainId(BaseContainerType baseContainerType,
													@RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
													@RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
													HttpServletRequest req) {
		 QueryWrapper<BaseContainerType> queryWrapper = QueryGenerator.initQueryWrapper(baseContainerType, req.getParameterMap());
		 Page<BaseContainerType> page = new Page<BaseContainerType>(pageNo, pageSize);
		 IPage<BaseContainerType> pageList = baseContainerTypeService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }

	 /**
	  * 添加
	  * @param baseContainerType
	  * @return
	  */
	 @AutoLog(value = "盛具子表-添加")
	 @ApiOperation(value="盛具子表-添加", notes="盛具子表-添加")
	 @PostMapping(value = "/addBaseContainerType")
	 public Result<?> addBaseContainerType(@RequestBody BaseContainerType baseContainerType) {
		 baseContainerTypeService.save(baseContainerType);
		 return Result.OK("添加成功！");
	 }

	 /**
	  * 编辑
	  * @param baseContainerType
	  * @return
	  */
	 @AutoLog(value = "盛具子表-编辑")
	 @ApiOperation(value="盛具子表-编辑", notes="盛具子表-编辑")
	 @PutMapping(value = "/editBaseContainerType")
	 public Result<?> editBaseContainerType(@RequestBody BaseContainerType baseContainerType) {
		 baseContainerTypeService.updateById(baseContainerType);
		 return Result.OK("编辑成功!");
	 }

	 /**
	  * 通过id删除
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "盛具子表-通过id删除")
	 @ApiOperation(value="盛具子表-通过id删除", notes="盛具子表-通过id删除")
	 @DeleteMapping(value = "/deleteBaseContainerType")
	 public Result<?> deleteBaseContainerType(@RequestParam(name="id",required=true) String id) {
		 baseContainerTypeService.removeById(id);
		 return Result.OK("删除成功!");
	 }

	 /**
	  * 批量删除
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "盛具子表-批量删除")
	 @ApiOperation(value="盛具子表-批量删除", notes="盛具子表-批量删除")
	 @DeleteMapping(value = "/deleteBatchBaseContainerType")
	 public Result<?> deleteBatchBaseContainerType(@RequestParam(name="ids",required=true) String ids) {
		 this.baseContainerTypeService.removeByIds(Arrays.asList(ids.split(",")));
		 return Result.OK("批量删除成功!");
	 }

	 /**
	  * 导出
	  * @return
	  */
	 @RequestMapping(value = "/exportBaseContainerType")
	 public ModelAndView exportBaseContainerType(HttpServletRequest request, BaseContainerType baseContainerType) {
		 // Step.1 组装查询条件
		 QueryWrapper<BaseContainerType> queryWrapper = QueryGenerator.initQueryWrapper(baseContainerType, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 // Step.2 获取导出数据
		 List<BaseContainerType> pageList = baseContainerTypeService.list(queryWrapper);
		 List<BaseContainerType> exportList = null;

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
		 mv.addObject(NormalExcelConstants.FILE_NAME, "盛具子表"); //此处设置的filename无效 ,前端会重更新设置一下
		 mv.addObject(NormalExcelConstants.CLASS, BaseContainerType.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("盛具子表报表", "导出人:" + sysUser.getRealname(), "盛具子表"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
		 return mv;
	 }

	 /**
	  * 导入
	  * @return
	  */
	 @RequestMapping(value = "/importBaseContainerType/{mainId}")
	 public Result<?> importBaseContainerType(HttpServletRequest request, HttpServletResponse response, @PathVariable("mainId") String mainId) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<BaseContainerType> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseContainerType.class, params);
				 List<BaseContainerType> list1 = new ArrayList<>();
				 for (BaseContainerType temp : list) {
					 if (StringUtils.isBlank(temp.getContainerType())) {
						 temp.setContainerType(mainId);
					 }
					 BaseContainerType one = baseContainerTypeService.getByStackNo(temp.getContainerNo());
					 if (one != null) {
						 MyBeanUtils.copyBeanNotNull2Bean(temp,one);
						 baseContainerTypeService.updateById(one);
					 }else{
						 list1.add(temp);
					 }

				 }
				 long start = System.currentTimeMillis();
				 baseContainerTypeService.saveBatch(list1);
				 log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				 return Result.OK("文件导入成功！数据行数：" + list1.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(), e);
				 return Result.error("C059(04):文件导入失败:%s" + e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.error("C059(05):文件导入失败！");
	 }

	 /*--------------------------------子表处理-盛具子表-end----------------------------------------------*/


 }

