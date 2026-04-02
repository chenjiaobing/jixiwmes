package com.base.modules.wms.pz.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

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
import com.base.modules.wms.pz.entity.PzFlowTask;
import com.base.modules.wms.pz.entity.PzFlow;
import com.base.modules.wms.pz.vo.PzFlowPage;
import com.base.modules.wms.pz.service.IPzFlowService;
import com.base.modules.wms.pz.service.IPzFlowTaskService;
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
 * @Description: 流程配置主
 * @Author: base-boot
 * @Date:   2022-03-30
 * @Version: V1.0
 */
@Api(tags="流程配置主")
@RestController
@RequestMapping("/pz/pzFlow")
@Slf4j
public class PzFlowController {
	@Autowired
	private IPzFlowService pzFlowService;
	@Autowired
	private IPzFlowTaskService pzFlowTaskService;

	/**
	 * 分页列表查询
	 *
	 * @param pzFlow
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "流程配置主-分页列表查询")
	@ApiOperation(value="流程配置主-分页列表查询", notes="流程配置主-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(PzFlow pzFlow,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<PzFlow> queryWrapper = QueryGenerator.initQueryWrapper(pzFlow, req.getParameterMap());
		Page<PzFlow> page = new Page<PzFlow>(pageNo, pageSize);
		IPage<PzFlow> pageList = pzFlowService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param pzFlowPage
	 * @return
	 */
	@AutoLog(value = "流程配置主-添加")
	@ApiOperation(value="流程配置主-添加", notes="流程配置主-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody PzFlowPage pzFlowPage) {
		PzFlow pzFlow = new PzFlow();
		BeanUtils.copyProperties(pzFlowPage, pzFlow);
		pzFlowService.saveMain(pzFlow, pzFlowPage.getPzFlowTaskList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param pzFlowPage
	 * @return
	 */
	@AutoLog(value = "流程配置主-编辑")
	@ApiOperation(value="流程配置主-编辑", notes="流程配置主-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody PzFlowPage pzFlowPage) {
		PzFlow pzFlow = new PzFlow();
		BeanUtils.copyProperties(pzFlowPage, pzFlow);
		PzFlow pzFlowEntity = pzFlowService.getById(pzFlow.getId());
		if(pzFlowEntity==null) {
			return Result.error("C200(01):流程配置主-编辑,[id:%s]未找到对应数据",pzFlow.getId());
		}
		pzFlowService.updateMain(pzFlow, pzFlowPage.getPzFlowTaskList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "流程配置主-通过id删除")
	@ApiOperation(value="流程配置主-通过id删除", notes="流程配置主-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		pzFlowService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "流程配置主-批量删除")
	@ApiOperation(value="流程配置主-批量删除", notes="流程配置主-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.pzFlowService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "流程配置主-通过id查询")
	@ApiOperation(value="流程配置主-通过id查询", notes="流程配置主-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		PzFlow pzFlow = pzFlowService.getById(id);
		if(pzFlow==null) {
			return Result.error("C200(02):流程配置主-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(pzFlow);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "流程配置子-通过主表ID查询")
	@ApiOperation(value="流程配置子-通过主表ID查询", notes="流程配置子-通过主表ID查询")
	@GetMapping(value = "/queryPzFlowTaskByMainId")
	public Result<?> queryPzFlowTaskListByMainId(@RequestParam(name="id",required=true) String id) {
		List<PzFlowTask> pzFlowTaskList = pzFlowTaskService.selectByMainId(id);
		IPage <PzFlowTask> page = new Page<>();
		page.setRecords(pzFlowTaskList);
		page.setTotal(pzFlowTaskList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param pzFlow
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PzFlow pzFlow) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<PzFlow> queryWrapper = QueryGenerator.initQueryWrapper(pzFlow, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<PzFlow> queryList = pzFlowService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<PzFlow> pzFlowList = new ArrayList<PzFlow>();
      if(oConvertUtils.isEmpty(selections)) {
          pzFlowList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          pzFlowList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<PzFlowPage> pageList = new ArrayList<PzFlowPage>();
      for (PzFlow main : pzFlowList) {
          PzFlowPage vo = new PzFlowPage();
          BeanUtils.copyProperties(main, vo);
          List<PzFlowTask> pzFlowTaskList = pzFlowTaskService.selectByMainId(main.getId());
          vo.setPzFlowTaskList(pzFlowTaskList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "流程配置主列表");
      mv.addObject(NormalExcelConstants.CLASS, PzFlowPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("流程配置主数据", "导出人:"+sysUser.getRealname(), "流程配置主"));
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
              List<PzFlowPage> list = ExcelImportUtil.importExcel(file.getInputStream(), PzFlowPage.class, params);
              for (PzFlowPage page : list) {
                  PzFlow po = new PzFlow();
                  BeanUtils.copyProperties(page, po);
                  pzFlowService.saveMain(po, page.getPzFlowTaskList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
			  return Result.error("C200(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C200(04):文件导入失败！");
    }

}
