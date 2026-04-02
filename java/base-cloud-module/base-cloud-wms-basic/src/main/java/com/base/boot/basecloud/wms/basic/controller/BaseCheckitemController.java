package com.base.boot.basecloud.wms.basic.controller;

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
import com.base.boot.basecloud.wms.basic.entity.BaseCheckDesc;
import com.base.boot.basecloud.wms.basic.entity.BaseCheckitem;
import com.base.boot.basecloud.wms.basic.vo.BaseCheckitemPage;
import com.base.boot.basecloud.wms.basic.service.IBaseCheckitemService;
import com.base.boot.basecloud.wms.basic.service.IBaseCheckDescService;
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
 * @Description: 检验配置
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
@Api(tags="检验配置")
@RestController
@RequestMapping("/base/baseCheckitem")
@Slf4j
public class BaseCheckitemController {
	@Autowired
	private IBaseCheckitemService baseCheckitemService;
	@Autowired
	private IBaseCheckDescService baseCheckDescService;

	/**
	 * 分页列表查询
	 *
	 * @param baseCheckitem
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "检验配置-分页列表查询")
	@ApiOperation(value="检验配置-分页列表查询", notes="检验配置-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseCheckitem baseCheckitem,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseCheckitem> queryWrapper = QueryGenerator.initQueryWrapper(baseCheckitem, req.getParameterMap());
		Page<BaseCheckitem> page = new Page<BaseCheckitem>(pageNo, pageSize);
		IPage<BaseCheckitem> pageList = baseCheckitemService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseCheckitemPage
	 * @return
	 */
	@AutoLog(value = "检验配置-添加")
	@ApiOperation(value="检验配置-添加", notes="检验配置-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseCheckitemPage baseCheckitemPage) {
		BaseCheckitem baseCheckitem = new BaseCheckitem();
		BeanUtils.copyProperties(baseCheckitemPage, baseCheckitem);
		baseCheckitemService.saveMain(baseCheckitem, baseCheckitemPage.getBaseCheckDescList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseCheckitemPage
	 * @return
	 */
	@AutoLog(value = "检验配置-编辑")
	@ApiOperation(value="检验配置-编辑", notes="检验配置-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseCheckitemPage baseCheckitemPage) {
		BaseCheckitem baseCheckitem = new BaseCheckitem();
		BeanUtils.copyProperties(baseCheckitemPage, baseCheckitem);
		BaseCheckitem baseCheckitemEntity = baseCheckitemService.getById(baseCheckitem.getId());
		if(baseCheckitemEntity==null) {
			return Result.error("C058(01):检验配置-编辑,未找到对应数据");
		}
		baseCheckitemService.updateMain(baseCheckitem, baseCheckitemPage.getBaseCheckDescList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "检验配置-通过id删除")
	@ApiOperation(value="检验配置-通过id删除", notes="检验配置-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseCheckitemService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "检验配置-批量删除")
	@ApiOperation(value="检验配置-批量删除", notes="检验配置-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseCheckitemService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "检验配置-通过id查询")
	@ApiOperation(value="检验配置-通过id查询", notes="检验配置-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseCheckitem baseCheckitem = baseCheckitemService.getById(id);
		if(baseCheckitem==null) {
			return Result.error("C058(02):检验配置-通过id查询,未找到对应数据");
		}
		return Result.OK(baseCheckitem);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "不良说明-通过主表ID查询")
	@ApiOperation(value="不良说明-通过主表ID查询", notes="不良说明-通过主表ID查询")
	@GetMapping(value = "/queryBaseCheckDescByMainId")
	public Result<?> queryBaseCheckDescListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseCheckDesc> baseCheckDescList = baseCheckDescService.selectByMainId(id);
		IPage <BaseCheckDesc> page = new Page<>();
		page.setRecords(baseCheckDescList);
		page.setTotal(baseCheckDescList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseCheckitem
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseCheckitem baseCheckitem) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<BaseCheckitem> queryWrapper = QueryGenerator.initQueryWrapper(baseCheckitem, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<BaseCheckitem> queryList = baseCheckitemService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<BaseCheckitem> baseCheckitemList = new ArrayList<BaseCheckitem>();
      if(oConvertUtils.isEmpty(selections)) {
          baseCheckitemList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          baseCheckitemList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<BaseCheckitemPage> pageList = new ArrayList<BaseCheckitemPage>();
      for (BaseCheckitem main : baseCheckitemList) {
          BaseCheckitemPage vo = new BaseCheckitemPage();
          BeanUtils.copyProperties(main, vo);
          List<BaseCheckDesc> baseCheckDescList = baseCheckDescService.selectByMainId(main.getCheckCode());
          vo.setBaseCheckDescList(baseCheckDescList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "检验配置列表");
      mv.addObject(NormalExcelConstants.CLASS, BaseCheckitemPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("检验配置数据", "导出人:"+sysUser.getRealname(), "检验配置"));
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
              List<BaseCheckitemPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseCheckitemPage.class, params);
              for (BaseCheckitemPage page : list) {
                  BaseCheckitem po = new BaseCheckitem();
                  BeanUtils.copyProperties(page, po);
                  baseCheckitemService.saveMain(po, page.getBaseCheckDescList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C058(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("C058(04):文件导入失败！");
    }

}
