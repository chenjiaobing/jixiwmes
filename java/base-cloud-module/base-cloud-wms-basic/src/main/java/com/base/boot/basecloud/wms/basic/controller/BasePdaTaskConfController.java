package com.base.boot.basecloud.wms.basic.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.busi.service.IWmsPdaService;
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
import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConfSon;
import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConf;
import com.base.boot.basecloud.wms.basic.vo.BasePdaTaskConfPage;
import com.base.boot.basecloud.wms.basic.service.IBasePdaTaskConfService;
import com.base.boot.basecloud.wms.basic.service.IBasePdaTaskConfSonService;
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
 * @Description: 任务配置表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Api(tags="任务配置表")
@RestController
@RequestMapping("/base/basePdaTaskConf")
@Slf4j
public class BasePdaTaskConfController {
	@Autowired
	private IBasePdaTaskConfService basePdaTaskConfService;
	@Autowired
	private IBasePdaTaskConfSonService basePdaTaskConfSonService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	@Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	private IWmsPdaService wmsPdaService;

	/**
	 * 分页列表查询
	 *
	 * @param basePdaTaskConf
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务配置表-分页列表查询")
	@ApiOperation(value="任务配置表-分页列表查询", notes="任务配置表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BasePdaTaskConf basePdaTaskConf,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BasePdaTaskConf> queryWrapper = QueryGenerator.initQueryWrapper(basePdaTaskConf, req.getParameterMap());
		Page<BasePdaTaskConf> page = new Page<BasePdaTaskConf>(pageNo, pageSize);
		IPage<BasePdaTaskConf> pageList = basePdaTaskConfService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param basePdaTaskConfPage
	 * @return
	 */
	@AutoLog(value = "任务配置表-添加")
	@ApiOperation(value="任务配置表-添加", notes="任务配置表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BasePdaTaskConfPage basePdaTaskConfPage) throws Exception {
		BasePdaTaskConf basePdaTaskConf = new BasePdaTaskConf();
		BeanUtils.copyProperties(basePdaTaskConfPage, basePdaTaskConf);
		basePdaTaskConfService.saveMain(basePdaTaskConf, basePdaTaskConfPage.getBasePdaTaskConfSonList());
		// 更新缓存
		wmsPdaService.loadTaskConf();
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param basePdaTaskConfPage
	 * @return
	 */
	@AutoLog(value = "任务配置表-编辑")
	@ApiOperation(value="任务配置表-编辑", notes="任务配置表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BasePdaTaskConfPage basePdaTaskConfPage) throws Exception {
		BasePdaTaskConf basePdaTaskConf = new BasePdaTaskConf();
		BeanUtils.copyProperties(basePdaTaskConfPage, basePdaTaskConf);
		BasePdaTaskConf basePdaTaskConfEntity = basePdaTaskConfService.getById(basePdaTaskConf.getId());
		if(basePdaTaskConfEntity==null) {
			return Result.error("C067(01):[id:%s]任务配置表-编辑,未找到对应数据",basePdaTaskConf.getId());
		}
		basePdaTaskConfService.updateMain(basePdaTaskConf, basePdaTaskConfPage.getBasePdaTaskConfSonList());

		// 更新缓存
		wmsPdaService.loadTaskConf();
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务配置表-通过id删除")
	@ApiOperation(value="任务配置表-通过id删除", notes="任务配置表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		basePdaTaskConfService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务配置表-批量删除")
	@ApiOperation(value="任务配置表-批量删除", notes="任务配置表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.basePdaTaskConfService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务配置表-通过id查询")
	@ApiOperation(value="任务配置表-通过id查询", notes="任务配置表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BasePdaTaskConf basePdaTaskConf = basePdaTaskConfService.getById(id);
		if(basePdaTaskConf==null) {
			return Result.error("C067(02):[id:%s]任务配置表-通过id查询,未找到对应数据",id);
		}
		return Result.OK(basePdaTaskConf);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务配置表子-通过主表ID查询")
	@ApiOperation(value="任务配置表子-通过主表ID查询", notes="任务配置表子-通过主表ID查询")
	@GetMapping(value = "/queryBasePdaTaskConfSonByMainId")
	public Result<?> queryBasePdaTaskConfSonListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BasePdaTaskConfSon> basePdaTaskConfSonList = basePdaTaskConfSonService.selectByMainId(id);
		IPage <BasePdaTaskConfSon> page = new Page<>();
		page.setRecords(basePdaTaskConfSonList);
		page.setTotal(basePdaTaskConfSonList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param basePdaTaskConf
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BasePdaTaskConf basePdaTaskConf) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<BasePdaTaskConf> queryWrapper = QueryGenerator.initQueryWrapper(basePdaTaskConf, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<BasePdaTaskConf> queryList = basePdaTaskConfService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<BasePdaTaskConf> basePdaTaskConfList = new ArrayList<BasePdaTaskConf>();
      if(oConvertUtils.isEmpty(selections)) {
          basePdaTaskConfList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          basePdaTaskConfList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<BasePdaTaskConfPage> pageList = new ArrayList<BasePdaTaskConfPage>();
      for (BasePdaTaskConf main : basePdaTaskConfList) {
          BasePdaTaskConfPage vo = new BasePdaTaskConfPage();
          BeanUtils.copyProperties(main, vo);
          List<BasePdaTaskConfSon> basePdaTaskConfSonList = basePdaTaskConfSonService.selectByMainId(main.getId());
          vo.setBasePdaTaskConfSonList(basePdaTaskConfSonList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "任务配置表列表");
      mv.addObject(NormalExcelConstants.CLASS, BasePdaTaskConfPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("任务配置表数据", "导出人:"+sysUser.getRealname(), "任务配置表"));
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
              List<BasePdaTaskConfPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BasePdaTaskConfPage.class, params);
              for (BasePdaTaskConfPage page : list) {
                  BasePdaTaskConf po = new BasePdaTaskConf();
                  BeanUtils.copyProperties(page, po);
                  basePdaTaskConfService.saveMain(po, page.getBasePdaTaskConfSonList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C067(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("C067(04):文件导入失败！");
    }

}
