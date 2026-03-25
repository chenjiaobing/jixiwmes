package com.base.modules.wms.ot.controller;
import java.util.Date;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.aliyun.oss.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.ot.entity.OtInspRecord;
import com.base.modules.wms.ot.entity.OtInspRecordSon;
import com.base.modules.wms.ot.service.IOtInspRecordService;
import com.base.modules.wms.ot.service.IOtInspRecordSonService;
import com.base.modules.wms.util.GenerateCodeUtil;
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
import com.base.modules.wms.ot.entity.OtInspRuleSon;
import com.base.modules.wms.ot.entity.OtInspRule;
import com.base.modules.wms.ot.vo.OtInspRulePage;
import com.base.modules.wms.ot.service.IOtInspRuleService;
import com.base.modules.wms.ot.service.IOtInspRuleSonService;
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
 * @Description: 设备点检规则
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Api(tags="设备点检规则")
@RestController
@RequestMapping("/ot/otInspRule")
@Slf4j
public class OtInspRuleController {
	@Autowired
	private IOtInspRuleService otInspRuleService;
	@Autowired
	private IOtInspRuleSonService otInspRuleSonService;
	 @Autowired
	 private IOtInspRecordService otInspRecordService;
	 @Autowired
	 private IOtInspRecordSonService otInspRecordSonService;
	 @Autowired
	 private GenerateCodeUtil generateCodeUtil;
	/**
	 * 分页列表查询
	 *
	 * @param otInspRule
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "设备点检规则-分页列表查询")
	@ApiOperation(value="设备点检规则-分页列表查询", notes="设备点检规则-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OtInspRule otInspRule,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OtInspRule> queryWrapper = QueryGenerator.initQueryWrapper(otInspRule, req.getParameterMap());
		Page<OtInspRule> page = new Page<OtInspRule>(pageNo, pageSize);
		IPage<OtInspRule> pageList = otInspRuleService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param otInspRulePage
	 * @return
	 */
	@AutoLog(value = "设备点检规则-添加")
	@ApiOperation(value="设备点检规则-添加", notes="设备点检规则-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OtInspRulePage otInspRulePage) {
		OtInspRule otInspRule = new OtInspRule();
		BeanUtils.copyProperties(otInspRulePage, otInspRule);
		otInspRuleService.saveMain(otInspRule, otInspRulePage.getOtInspRuleSonList());
		return Result.OK("添加成功！");
	}


	 /**
	  *   添加
	  *
	  * @return
	  */
//	 @AutoLog(value = "生成设备点检记录")
	 @ApiOperation(value="生成设备点检记录", notes="生成设备点检记录")
	 @GetMapping(value = "/geninsprecord")
	 public Result<?> geninsprecord(
			 @RequestParam(value = "macInspRule",required = false) String macInspRule,
			 @RequestParam(value = "id",required = false) String id) {
		 if(!StringUtils.isNullOrEmpty(id)){
			 geninsprecordbyid(id);
		 }else{
			 LambdaQueryWrapper<OtInspRule> queryWrapper = new LambdaQueryWrapper<>();
			 if(!StringUtils.isNullOrEmpty(macInspRule)){
				 queryWrapper.eq(OtInspRule::getMacInspRule,macInspRule);
			 }
			 List<OtInspRule> list = otInspRuleService.list(queryWrapper);
			 for (OtInspRule otInspRule : list) {
				 geninsprecordbyid(otInspRule.getId());
			 }
		 }
		 return Result.OK("添加成功！");
	 }

	 private void geninsprecordbyid(String id){
		 OtInspRule otInspRule = otInspRuleService.getById(id);
		 OtInspRecord otInspRecord = new OtInspRecord();
		 otInspRecord.setCreateTime(new Date());

		 otInspRecord.setMacNo(otInspRule.getMacNo());
		 otInspRecord.setMacName(otInspRule.getMacName());
		 String taskNo = generateCodeUtil.generateCode("otinsp_task", CommonConstant.BASE_DEFAULT_CODE_TYPE_10);

		 otInspRecord.setCheckNo(taskNo);
		 otInspRecord.setCheckTime(new Date());
		 otInspRecord.setCheckStatus("未点检");
		 otInspRecord.setCheckPeo(otInspRule.getCheckPeo());
		 otInspRecord.setRemark("系统生成");
		 otInspRecord.setIsDel(0);
		 List<OtInspRuleSon> otInspRuleSonList = otInspRuleSonService.selectByMainId(otInspRule.getId());
		 List<OtInspRecordSon> otInspRecordSonList = new ArrayList<>();
		 for (OtInspRuleSon otInspRuleSon : otInspRuleSonList) {
			 OtInspRecordSon otInspRecordSon = new OtInspRecordSon();
			 otInspRecordSon.setCheckItemNo(otInspRuleSon.getRoutItemNo());
			 otInspRecordSon.setCheckItem(otInspRuleSon.getRoutItem());
			 otInspRecordSon.setIsNormal("");
			 otInspRecordSon.setCheckId("");
			 otInspRecordSon.setDescrip("");
			 otInspRecordSon.setIsDel(0);
			 otInspRecordSonList.add(otInspRecordSon);
		 }
		 otInspRecordService.saveMain(otInspRecord, otInspRecordSonList);
	 }
	/**
	 *  编辑
	 *
	 * @param otInspRulePage
	 * @return
	 */
	@AutoLog(value = "设备点检规则-编辑")
	@ApiOperation(value="设备点检规则-编辑", notes="设备点检规则-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OtInspRulePage otInspRulePage) {
		OtInspRule otInspRule = new OtInspRule();
		BeanUtils.copyProperties(otInspRulePage, otInspRule);
		OtInspRule otInspRuleEntity = otInspRuleService.getById(otInspRule.getId());
		if(otInspRuleEntity==null) {
			return Result.error("C184(01):设备点检规则-编辑,[id:%s]未找到对应数据",otInspRule.getId());
		}
		otInspRuleService.updateMain(otInspRule, otInspRulePage.getOtInspRuleSonList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备点检规则-通过id删除")
	@ApiOperation(value="设备点检规则-通过id删除", notes="设备点检规则-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		otInspRuleService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "设备点检规则-批量删除")
	@ApiOperation(value="设备点检规则-批量删除", notes="设备点检规则-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.otInspRuleService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备点检规则-通过id查询")
	@ApiOperation(value="设备点检规则-通过id查询", notes="设备点检规则-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OtInspRule otInspRule = otInspRuleService.getById(id);
		if(otInspRule==null) {
			return Result.error("C184(02):设备点检规则-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(otInspRule);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "点检项目通过主表ID查询")
	@ApiOperation(value="点检项目主表ID查询", notes="点检项目-通主表ID查询")
	@GetMapping(value = "/queryOtInspRuleSonByMainId")
	public Result<?> queryOtInspRuleSonListByMainId(@RequestParam(name="id",required=true) String id) {
		List<OtInspRuleSon> otInspRuleSonList = otInspRuleSonService.selectByMainId(id);
		return Result.OK(otInspRuleSonList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param otInspRule
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OtInspRule otInspRule) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<OtInspRule> queryWrapper = QueryGenerator.initQueryWrapper(otInspRule, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<OtInspRule> queryList = otInspRuleService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<OtInspRule> otInspRuleList = new ArrayList<OtInspRule>();
      if(oConvertUtils.isEmpty(selections)) {
          otInspRuleList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          otInspRuleList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<OtInspRulePage> pageList = new ArrayList<OtInspRulePage>();
      for (OtInspRule main : otInspRuleList) {
          OtInspRulePage vo = new OtInspRulePage();
          BeanUtils.copyProperties(main, vo);
          List<OtInspRuleSon> otInspRuleSonList = otInspRuleSonService.selectByMainId(main.getId());
          vo.setOtInspRuleSonList(otInspRuleSonList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "设备点检规则列表");
      mv.addObject(NormalExcelConstants.CLASS, OtInspRulePage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("设备点检规则数据", "导出人:"+sysUser.getRealname(), "设备点检规则"));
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
              List<OtInspRulePage> list = ExcelImportUtil.importExcel(file.getInputStream(), OtInspRulePage.class, params);
              for (OtInspRulePage page : list) {
                  OtInspRule po = new OtInspRule();
                  BeanUtils.copyProperties(page, po);
                  otInspRuleService.saveMain(po, page.getOtInspRuleSonList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C184(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C184(04):文件导入失败！");
    }

}
