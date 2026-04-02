package com.base.boot.basecloud.wms.basic.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.basic.util.MyBeanUtils;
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
import com.base.boot.basecloud.wms.basic.entity.BaseSupBinItem;
import com.base.boot.basecloud.wms.basic.entity.BaseSupBin;
import com.base.boot.basecloud.wms.basic.vo.BaseSupBinPage;
import com.base.boot.basecloud.wms.basic.service.IBaseSupBinService;
import com.base.boot.basecloud.wms.basic.service.IBaseSupBinItemService;
import org.springframework.beans.BeanUtils;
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
 * @Description: 供应商签约仓位表
 * @Author: base-boot
 * @Date:   2022-04-21
 * @Version: V1.0
 */
@Api(tags="供应商签约仓位表")
@RestController
@RequestMapping("/base/baseSupBin")
@Slf4j
public class BaseSupBinController {
	@Autowired
	private IBaseSupBinService baseSupBinService;
	@Autowired
	private IBaseSupBinItemService baseSupBinItemService;

	/**
	 * 分页列表查询
	 *
	 * @param baseSupBin
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "供应商签约仓位表-分页列表查询")
	@ApiOperation(value="供应商签约仓位表-分页列表查询", notes="供应商签约仓位表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseSupBin baseSupBin,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseSupBin> queryWrapper = QueryGenerator.initQueryWrapper(baseSupBin, req.getParameterMap());
		Page<BaseSupBin> page = new Page<BaseSupBin>(pageNo, pageSize);
		IPage<BaseSupBin> pageList = baseSupBinService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseSupBinPage
	 * @return
	 */
	@AutoLog(value = "供应商签约仓位表-添加")
	@ApiOperation(value="供应商签约仓位表-添加", notes="供应商签约仓位表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseSupBinPage baseSupBinPage) {
		BaseSupBin baseSupBin = new BaseSupBin();
		BeanUtils.copyProperties(baseSupBinPage, baseSupBin);
		baseSupBinService.saveMain(baseSupBin, baseSupBinPage.getBaseSupBinItemList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseSupBinPage
	 * @return
	 */
	@AutoLog(value = "供应商签约仓位表-编辑")
	@ApiOperation(value="供应商签约仓位表-编辑", notes="供应商签约仓位表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseSupBinPage baseSupBinPage) {
		BaseSupBin baseSupBin = new BaseSupBin();
		BeanUtils.copyProperties(baseSupBinPage, baseSupBin);
		BaseSupBin baseSupBinEntity = baseSupBinService.getById(baseSupBin.getId());
		if(baseSupBinEntity==null) {
			return Result.error("C069(01):[id:%s]供应商签约仓位表-编辑,未找到对应数据",baseSupBin.getId());
		}
		baseSupBinService.updateMain(baseSupBin, baseSupBinPage.getBaseSupBinItemList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "供应商签约仓位表-通过id删除")
	@ApiOperation(value="供应商签约仓位表-通过id删除", notes="供应商签约仓位表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseSupBinService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "供应商签约仓位表-批量删除")
	@ApiOperation(value="供应商签约仓位表-批量删除", notes="供应商签约仓位表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseSupBinService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "供应商签约仓位表-通过id查询")
	@ApiOperation(value="供应商签约仓位表-通过id查询", notes="供应商签约仓位表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseSupBin baseSupBin = baseSupBinService.getById(id);
		if(baseSupBin==null) {
			return Result.error("C069(02):[id:%s]供应商签约仓位表-通过id查询,未找到对应数据",id);
		}
		return Result.OK(baseSupBin);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "供应商固定仓位-通过主表ID查询")
	@ApiOperation(value="供应商固定仓位-通过主表ID查询", notes="供应商固定仓位-通过主表ID查询")
	@GetMapping(value = "/queryBaseSupBinItemByMainId")
	public Result<?> queryBaseSupBinItemListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseSupBinItem> baseSupBinItemList = baseSupBinItemService.selectByMainId(id);
		IPage <BaseSupBinItem> page = new Page<>();
		page.setRecords(baseSupBinItemList);
		page.setTotal(baseSupBinItemList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseSupBin
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseSupBin baseSupBin) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<BaseSupBin> queryWrapper = QueryGenerator.initQueryWrapper(baseSupBin, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<BaseSupBin> queryList = baseSupBinService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<BaseSupBin> baseSupBinList = new ArrayList<BaseSupBin>();
      if(oConvertUtils.isEmpty(selections)) {
          baseSupBinList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          baseSupBinList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<BaseSupBin> pageList = baseSupBinList;
//      for (BaseSupBin main : baseSupBinList) {
//          BaseSupBinPage vo = new BaseSupBinPage();
//          BeanUtils.copyProperties(main, vo);
//          List<BaseSupBinItem> baseSupBinItemList = baseSupBinItemService.selectByMainId(main.getSupplyNo());
//          vo.setBaseSupBinItemList(new ArrayList<>());
//          pageList.add(vo);
//      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "供应商签约仓位表列表");
      mv.addObject(NormalExcelConstants.CLASS, BaseSupBin.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("供应商签约仓位表数据", "导出人:"+sysUser.getRealname(), "供应商签约仓位表"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
    }

	 /**
	  * 导出excel
	  *
	  * @param request
	  * @param baseSupBinItem
	  */
	 @RequestMapping(value = "/exportXls1")
	 public ModelAndView exportXls1(HttpServletRequest request, BaseSupBinItem baseSupBinItem) {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BaseSupBinItem> queryWrapper = QueryGenerator.initQueryWrapper(baseSupBinItem, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<BaseSupBinItem> queryList = baseSupBinItemService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BaseSupBinItem> baseSupBinList = new ArrayList<BaseSupBinItem>();
		 if(oConvertUtils.isEmpty(selections)) {
			 baseSupBinList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 baseSupBinList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<BaseSupBinItem> pageList = baseSupBinList;
//      for (BaseSupBin main : baseSupBinList) {
//          BaseSupBinPage vo = new BaseSupBinPage();
//          BeanUtils.copyProperties(main, vo);
//          List<BaseSupBinItem> baseSupBinItemList = baseSupBinItemService.selectByMainId(main.getSupplyNo());
//          vo.setBaseSupBinItemList(new ArrayList<>());
//          pageList.add(vo);
//      }

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "供应商签约仓位详细表");
		 mv.addObject(NormalExcelConstants.CLASS, BaseSupBinItem.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("供应商签约仓位详细表", "导出人:"+sysUser.getRealname(), "供应商签约仓位详细表"));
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
              List<BaseSupBinItem> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseSupBinItem.class, params);
			  List<BaseSupBinItem> list1 = new ArrayList<>();
			  for (BaseSupBinItem baseSupBin : list) {
				  LambdaQueryWrapper<BaseSupBinItem> eq = new LambdaQueryWrapper<>();
				  eq.eq(BaseSupBinItem::getBinNo,baseSupBin.getBinNo());
				  eq.eq(BaseSupBinItem::getSupplyNo,baseSupBin.getSupplyNo());
				  BaseSupBinItem one = baseSupBinItemService.getOne(eq,false);
				  if (one!=null){
					  MyBeanUtils.copyBeanNotNull2Bean(baseSupBin, one);
					  baseSupBinItemService.updateById(one);
				  }else{
					  BaseSupBinItem po = new BaseSupBinItem();
					  BeanUtils.copyProperties(baseSupBin, po);
					  list1.add(po);
				  }
			  }
			  baseSupBinItemService.saveBatch(list1);
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C069(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("C069(04):文件导入失败！");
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
				 List<BaseSupBin> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseSupBin.class, params);
				 for (BaseSupBin baseSupBin : list) {
					 LambdaQueryWrapper<BaseSupBin> eq = new LambdaQueryWrapper<>();
					 eq.eq(BaseSupBin::getSupplyNo,baseSupBin.getSupplyNo());
					 BaseSupBin one = baseSupBinService.getOne(eq,false);
					 if (one!=null){
						 MyBeanUtils.copyBeanNotNull2Bean(baseSupBin, one);
						 baseSupBinService.updateById(one);
					 }else{
						 BaseSupBin po = new BaseSupBin();
						 BeanUtils.copyProperties(baseSupBin, po);
						 baseSupBinService.save(po);
					 }
				 }
				 return Result.OK("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C069(05):文件导入失败:%s",e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.OK("C069(06):文件导入失败！");
	 }


 }
