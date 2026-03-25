package com.base.modules.Hl.controller;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.base.modules.Hl.entity.PdsSortorderdtl;
import com.base.modules.Hl.entity.PdsSortorder;
import com.base.modules.Hl.vo.PdsSortorderPage;
import com.base.modules.Hl.service.IPdsSortorderService;
import com.base.modules.Hl.service.IPdsSortorderdtlService;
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
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: pds_sortorder
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
@Api(tags="pds_sortorder")
@RestController
@RequestMapping("/Hl/pdsSortorder")
@Slf4j
public class PdsSortorderController {
	@Autowired
	private IPdsSortorderService pdsSortorderService;
	@Autowired
	private IPdsSortorderdtlService pdsSortorderdtlService;

	/**
	 * 分页列表查询
	 *
	 * @param pdsSortorder
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "pds_sortorder-分页列表查询")
	@ApiOperation(value="pds_sortorder-分页列表查询", notes="pds_sortorder-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(PdsSortorder pdsSortorder,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<PdsSortorder> queryWrapper = QueryGenerator.initQueryWrapper(pdsSortorder, req.getParameterMap());
		Page<PdsSortorder> page = new Page<PdsSortorder>(pageNo, pageSize);
		IPage<PdsSortorder> pageList = pdsSortorderService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param pdsSortorderPage
	 * @return
	 */
	@AutoLog(value = "pds_sortorder-添加")
	@ApiOperation(value="pds_sortorder-添加", notes="pds_sortorder-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody PdsSortorderPage pdsSortorderPage) {
		PdsSortorder pdsSortorder = new PdsSortorder();
		BeanUtils.copyProperties(pdsSortorderPage, pdsSortorder);
		pdsSortorderService.saveMain(pdsSortorder, pdsSortorderPage.getPdsSortorderdtlList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param pdsSortorderPage
	 * @return
	 */
	@AutoLog(value = "pds_sortorder-编辑")
	@ApiOperation(value="pds_sortorder-编辑", notes="pds_sortorder-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody PdsSortorderPage pdsSortorderPage) {
		PdsSortorder pdsSortorder = new PdsSortorder();
		BeanUtils.copyProperties(pdsSortorderPage, pdsSortorder);
		PdsSortorder pdsSortorderEntity = pdsSortorderService.getById(pdsSortorder.getId());
		if(pdsSortorderEntity==null) {
			return Result.error("C012(01):未找到对应数据");
		}
		pdsSortorderService.updateMain(pdsSortorder, pdsSortorderPage.getPdsSortorderdtlList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "pds_sortorder-通过id删除")
	@ApiOperation(value="pds_sortorder-通过id删除", notes="pds_sortorder-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		pdsSortorderService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "pds_sortorder-批量删除")
	@ApiOperation(value="pds_sortorder-批量删除", notes="pds_sortorder-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.pdsSortorderService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	 @AutoLog(value = "pds_sortorder-Table-批量删除")
	 @ApiOperation(value="pds_sortorder-Table-批量删除", notes="pds_sortorder-Table-批量删除")
	 @PostMapping(value = "/deleteTableBatch")
	 public Result<?> deleteTableBatch() {
		 LambdaQueryWrapper<PdsSortorder> sortorderLambdaQueryWrapper = new LambdaQueryWrapper<>();
		 LambdaQueryWrapper<PdsSortorderdtl> sortorderdtlLambdaQueryWrapper = new LambdaQueryWrapper<>();
		 List<PdsSortorder> sortorderList = pdsSortorderService.list();
		 if (CollectionUtil.isNotEmpty(sortorderList)){
			 boolean b1 = pdsSortorderService.remove(sortorderLambdaQueryWrapper);
			 boolean b2 = pdsSortorderdtlService.remove(sortorderdtlLambdaQueryWrapper);
			 if (b1 && b2){
		 		return Result.OK("批量删除成功！主表："+b1 + ",从表："+b2);
			 }else {
				 return Result.error("C012(02):删除失败！");
			 }
		 }else {
			 return Result.error("无数据！");
		 }
	 }

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "pds_sortorder-通过id查询")
	@ApiOperation(value="pds_sortorder-通过id查询", notes="pds_sortorder-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		PdsSortorder pdsSortorder = pdsSortorderService.getById(id);
		if(pdsSortorder==null) {
			return Result.error("C012(03):未找到对应数据");
		}
		return Result.OK(pdsSortorder);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "pds_sortorderdtl通过主表ID查询")
	@ApiOperation(value="pds_sortorderdtl主表ID查询", notes="pds_sortorderdtl-通主表ID查询")
	@GetMapping(value = "/queryPdsSortorderdtlByMainId")
	public Result<?> queryPdsSortorderdtlListByMainId(@RequestParam(name="id",required=true) String id) {
		List<PdsSortorderdtl> pdsSortorderdtlList = pdsSortorderdtlService.selectByMainId(id);
		return Result.OK(pdsSortorderdtlList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param pdsSortorder
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PdsSortorder pdsSortorder) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<PdsSortorder> queryWrapper = QueryGenerator.initQueryWrapper(pdsSortorder, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<PdsSortorder> queryList = pdsSortorderService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<PdsSortorder> pdsSortorderList = new ArrayList<PdsSortorder>();
      if(oConvertUtils.isEmpty(selections)) {
          pdsSortorderList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          pdsSortorderList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<PdsSortorderPage> pageList = new ArrayList<PdsSortorderPage>();
      for (PdsSortorder main : pdsSortorderList) {
          PdsSortorderPage vo = new PdsSortorderPage();
          BeanUtils.copyProperties(main, vo);
          List<PdsSortorderdtl> pdsSortorderdtlList = pdsSortorderdtlService.selectByMainId(main.getId());
          vo.setPdsSortorderdtlList(pdsSortorderdtlList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "pds_sortorder列表");
      mv.addObject(NormalExcelConstants.CLASS, PdsSortorderPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("pds_sortorder数据", "导出人:"+sysUser.getRealname(), "pds_sortorder"));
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
              List<PdsSortorderPage> list = ExcelImportUtil.importExcel(file.getInputStream(), PdsSortorderPage.class, params);
              for (PdsSortorderPage page : list) {
                  PdsSortorder po = new PdsSortorder();
                  BeanUtils.copyProperties(page, po);
                  pdsSortorderService.saveMain(po, page.getPdsSortorderdtlList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
			  String[] str = {e.getMessage()};
			  return Result.error("C012(04):文件导入失败:%s",str);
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
