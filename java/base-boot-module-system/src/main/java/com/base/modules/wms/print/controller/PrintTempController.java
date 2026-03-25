package com.base.modules.wms.print.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.mapper.WmsPdaMapper;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import com.base.modules.wms.busi.service.IWmsPdaService;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.entity.PrintTempDetail;
import com.base.modules.wms.print.service.IPrintTempDetailService;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.print.vo.PrintTempPage;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

 /**
 * @Description: print_temp
 * @Author: base-boot
 * @Date:   2022-07-12
 * @Version: V1.0
 */
@Api(tags="print_temp")
@RestController
@RequestMapping("/print/printTemp")
@Slf4j
public class PrintTempController {

	@Autowired
	private IPrintTempService printTempService;
	@Autowired
	private IPrintTempDetailService printTempDetailService;

	 @Autowired
	 private IWmsPdaService wmsPdaService;

	 @Autowired
	 private WmsPdaMapper wmsPdaMapper;


	/**
	 * 分页列表查询
	 *
	 * @param printTemp
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "print_temp-分页列表查询")
	@ApiOperation(value="print_temp-分页列表查询", notes="print_temp-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(PrintTemp printTemp,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<PrintTemp> queryWrapper = QueryGenerator.initQueryWrapper(printTemp, req.getParameterMap());
		Page<PrintTemp> page = new Page<PrintTemp>(pageNo, pageSize);
		IPage<PrintTemp> pageList = printTempService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param printTempPage
	 * @return
	 */
	@AutoLog(value = "print_temp-添加")
	@ApiOperation(value="print_temp-添加", notes="print_temp-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody PrintTempPage printTempPage) {
		if (printTempService.lambdaQuery().eq(PrintTemp::getTempNo,printTempPage.getTempNo()).count() > 0) {
			throw new JeecgBootException("编码重复");
		}
		PrintTemp printTemp = new PrintTemp();
		BeanUtils.copyProperties(printTempPage, printTemp);
		printTempService.saveMain(printTemp, printTempPage.getPrintTempDetailList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param printTempPage
	 * @return
	 */
	@AutoLog(value = "print_temp-编辑")
	@ApiOperation(value="print_temp-编辑", notes="print_temp-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody PrintTempPage printTempPage) {
		PrintTemp printTemp = new PrintTemp();
		BeanUtils.copyProperties(printTempPage, printTemp);
		PrintTemp printTempEntity = printTempService.getById(printTemp.getId());
		if(printTempEntity==null) {
			return Result.error("C199(01):[id:%s]未找到对应数据",printTemp.getId());
		}
		printTempService.updateMain(printTemp, printTempPage.getPrintTempDetailList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "print_temp-通过id删除")
	@ApiOperation(value="print_temp-通过id删除", notes="print_temp-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		printTempService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "print_temp-批量删除")
	@ApiOperation(value="print_temp-批量删除", notes="print_temp-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.printTempService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "print_temp-通过id查询")
	@ApiOperation(value="print_temp-通过id查询", notes="print_temp-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		PrintTemp printTemp = printTempService.getById(id);
		if(printTemp==null) {
			return Result.error("C199(02):[id:%s]未找到对应数据",id);
		}
		return Result.OK(printTemp);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "打印子表通过主表ID查询")
	@ApiOperation(value="打印子表主表ID查询", notes="打印子表-通主表ID查询")
	@GetMapping(value = "/queryPrintTempDetailByMainId")
	public Result<?> queryPrintTempDetailListByMainId(@RequestParam(name="id",required=true) String id) {
		List<PrintTempDetail> printTempDetailList = printTempDetailService.selectByMainId(id);
		return Result.OK(printTempDetailList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param printTemp
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PrintTemp printTemp) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<PrintTemp> queryWrapper = QueryGenerator.initQueryWrapper(printTemp, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<PrintTemp> queryList = printTempService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<PrintTemp> printTempList = new ArrayList<PrintTemp>();
      if(oConvertUtils.isEmpty(selections)) {
          printTempList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          printTempList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<PrintTempPage> pageList = new ArrayList<PrintTempPage>();
      for (PrintTemp main : printTempList) {
          PrintTempPage vo = new PrintTempPage();
          BeanUtils.copyProperties(main, vo);
          List<PrintTempDetail> printTempDetailList = printTempDetailService.selectByMainId(main.getId());
          vo.setPrintTempDetailList(printTempDetailList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "print_temp列表");
      mv.addObject(NormalExcelConstants.CLASS, PrintTempPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("print_temp数据", "导出人:"+sysUser.getRealname(), "print_temp"));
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
              List<PrintTempPage> list = ExcelImportUtil.importExcel(file.getInputStream(), PrintTempPage.class, params);
              for (PrintTempPage page : list) {
                  PrintTemp po = new PrintTemp();
                  BeanUtils.copyProperties(page, po);
                  printTempService.saveMain(po, page.getPrintTempDetailList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C199(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C199(04):文件导入失败！");
    }


	 @AutoLog(value = "打印返回数据")
	 @ApiOperation(value="打印返回数据", notes="打印返回数据")
	 @GetMapping(value = "/getList")
	 public Result<?> getlist(
							@RequestParam(name="tempNo", required = false) String tempNo,
							  HttpServletRequest req) {
		 List<ApiResultEntity> getlist = printTempService.getlist(tempNo);
		 return Result.OK(getlist);
	 }



	 @AutoLog(value = "返回处理的命令行数据前端打印")
	 @ApiOperation(value="返回处理的命令行数据前端打印", notes="返回处理的命令行数据前端打印")
	 @GetMapping(value = "/getDynamicPrintout")
	 public Result<?> getDynamicPrintout(
			                         @RequestParam(name="tempNo", required = false) String tempNo
			                        ) {
		 PrintTemp printTemp = printTempService.lambdaQuery().eq(PrintTemp::getTempNo, tempNo).one();
		 List<Map<String, Object>> list = printTempService.getlist2(tempNo,null);
		 String tempData = printTemp.getTempData();
		 List<String> listKey = new ArrayList<>();
		 String replace="";
		 for (int i = 0; i < list.size(); i++) {
			 Map<String, Object> map = list.get(i);
			 for (Map.Entry<String, Object> entry : map.entrySet()) {
				  replace = tempData.replace("[" + entry.getKey() +"]", entry.getValue().toString());
			 }
			 listKey.add(replace);
		 }
		 System.out.println(listKey);
		 return Result.OK(listKey);
	 }

	 @AutoLog(value = "返回处理的命令行数据前端打印")
	 @ApiOperation(value="返回处理的命令行数据前端打印", notes="返回处理的命令行数据前端打印")
	 @GetMapping(value = "/getDynamicPrintout2")
	 public Result<?> getDynamicPrintout2(
			 @RequestParam(name="tempNo", required = false) String tempNo,
			 @RequestParam(name="query01", required = false) String query01
	 ) {
		 PrintTemp printTemp = printTempService.lambdaQuery().eq(PrintTemp::getTempNo, tempNo).one();
		 List<Map<String, Object>> list = printTempService.getlist2(tempNo,query01);
		 String tempData = printTemp.getTempData();
		 List<String> listKey = new ArrayList<>();
		 String replace="";
		 for (int i = 0; i < list.size(); i++) {
			 Map<String, Object> map = list.get(i);
			 for (Map.Entry<String, Object> entry : map.entrySet()) {
				 replace = tempData.replace("[" + entry.getKey() +"]", entry.getValue().toString());
			 }
			 listKey.add(replace);
		 }
		 System.out.println(listKey);
		 return Result.OK(listKey);
	 }


	 @AutoLog(value = "后端打印")
	 @ApiOperation(value="返回处理的命令行数据前端打印", notes="返回处理的命令行数据前端打印")
	 @GetMapping(value = "/getPrinter")
	 public Result<?> getPrinter( @RequestParam(name="tempNo", required = false) String ids
	                             ) {

		 String[] split = ids.split(",");



		 return Result.ok(split);
	 }







}
