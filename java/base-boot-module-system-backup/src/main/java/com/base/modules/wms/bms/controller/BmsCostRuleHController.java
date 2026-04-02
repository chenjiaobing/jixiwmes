package com.base.modules.wms.bms.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.bms.entity.BmsCostRuleH;
import com.base.modules.wms.bms.entity.BmsCostRuleI;
import com.base.modules.wms.bms.service.IBmsCostRuleHService;
import com.base.modules.wms.bms.service.IBmsCostRuleIService;
import com.base.modules.wms.bms.vo.BmsCostRuleHPage;
import com.base.modules.wms.bms.vo.BmsCostRuleHPageExcel;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.util.DateUtil;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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

/**
 * @Description: 计费规则主
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="计费规则主")
@RestController
@RequestMapping("/bms/bmsCostRuleH")
@Slf4j
public class BmsCostRuleHController {
	@Autowired
	private IBmsCostRuleHService bmsCostRuleHService;
	@Autowired
	private IBmsCostRuleIService bmsCostRuleIService;

	@Autowired
	private IBaseSupplyService baseSupplyService;

	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;





	/**
	 * 分页列表查询
	 *
	 * @param bmsCostRuleH
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "计费规则主-分页列表查询")
	@ApiOperation(value="计费规则主-分页列表查询", notes="计费规则主-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BmsCostRuleH bmsCostRuleH,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BmsCostRuleH> queryWrapper = QueryGenerator.initQueryWrapper(bmsCostRuleH, req.getParameterMap());
		Page<BmsCostRuleH> page = new Page<BmsCostRuleH>(pageNo, pageSize);
		IPage<BmsCostRuleH> pageList = bmsCostRuleHService.page(page, queryWrapper);
		return Result.OK(pageList);
	}



	/**
	 *  编辑
	 *
	 * @param bmsCostRuleHPage
	 * @return
	 */
	@AutoLog(value = "计费规则主-编辑")
	@ApiOperation(value="计费规则主-编辑", notes="计费规则主-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BmsCostRuleHPage bmsCostRuleHPage) {
		BmsCostRuleH bmsCostRuleH = new BmsCostRuleH();
		BeanUtils.copyProperties(bmsCostRuleHPage, bmsCostRuleH);
		BmsCostRuleH bmsCostRuleHEntity = bmsCostRuleHService.getById(bmsCostRuleH.getId());
		if(bmsCostRuleHEntity==null) {
			return Result.error("C079(01):[id:%s]计费规则主-编辑,未找到对应数据",bmsCostRuleH.getId());
		}

		changeEndDate(bmsCostRuleH.getCostNo(),bmsCostRuleH.getCostObjNo(),bmsCostRuleH.getCostValidBegin());
		bmsCostRuleH.setId(null);
		String bcNo2 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JFGZ");
		String ht = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JF");
		bmsCostRuleH.setOrderId(bcNo2);
		bmsCostRuleH.setContNo(ht);
		bmsCostRuleHService.saveMain(bmsCostRuleH, bmsCostRuleHPage.getBmsCostRuleIList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "计费规则主-通过id删除")
	@ApiOperation(value="计费规则主-通过id删除", notes="计费规则主-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		bmsCostRuleHService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	  *  批量删除
	  *
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "计费规则主-批量删除")
	 @ApiOperation(value="计费规则主-批量删除", notes="计费规则主-批量删除")
	 @DeleteMapping(value = "/deleteBatch")
	 public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		 this.bmsCostRuleHService.delBatchMain(Arrays.asList(ids.split(",")));
		 return Result.OK("批量删除成功！");
	 }

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "计费规则主-通过id查询")
	@ApiOperation(value="计费规则主-通过id查询", notes="计费规则主-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BmsCostRuleH bmsCostRuleH = bmsCostRuleHService.getById(id);
		if(bmsCostRuleH==null) {
			return Result.error("C079(02):[id:%s]计费规则主-通过id查询,未找到对应数据",id);
		}
		return Result.OK(bmsCostRuleH);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "计费规则子-通过主表ID查询")
	@ApiOperation(value="计费规则子-通过主表ID查询", notes="计费规则子-通过主表ID查询")
	@GetMapping(value = "/queryBmsCostRuleIByMainId")
	public Result<?> queryBmsCostRuleIListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BmsCostRuleI> bmsCostRuleIList = bmsCostRuleIService.selectByMainId(id);
		IPage <BmsCostRuleI> page = new Page<>();
		page.setRecords(bmsCostRuleIList);
		page.setTotal(bmsCostRuleIList.size());
		return Result.OK(page);
	}


	 /**
	  * 导出excel
	  *
	  * @param request
	  * @param bmsCostRuleH
	  */
	 @RequestMapping(value = "/exportXls2")
	 public ModelAndView exportXls2(HttpServletRequest request, BmsCostRuleH bmsCostRuleH) {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BmsCostRuleH> queryWrapper = QueryGenerator.initQueryWrapper(bmsCostRuleH, request.getParameterMap());
		 queryWrapper.lambda().eq(BmsCostRuleH::getCostValidEnd,DateUtils.getEndDate());

		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<BmsCostRuleH> queryList = bmsCostRuleHService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BmsCostRuleH> bmsCostRuleHList = new ArrayList<BmsCostRuleH>();
		 if(oConvertUtils.isEmpty(selections)) {
			 bmsCostRuleHList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 bmsCostRuleHList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<BmsCostRuleHPageExcel> pageList = new ArrayList<BmsCostRuleHPageExcel>();
		 for (BmsCostRuleH main : bmsCostRuleHList) {
			 BmsCostRuleHPageExcel vo = new BmsCostRuleHPageExcel();

			 List<BmsCostRuleI> bmsCostRuleIList = bmsCostRuleIService.selectByMainId(main.getContNo());
			 for (BmsCostRuleI bmsCostRuleI : bmsCostRuleIList) {
				 try{
					 com.base.common.system.util.BeanUtils.copyBeanNotNull2Bean(bmsCostRuleI, vo);
					 com.base.common.system.util.BeanUtils.copyBeanNotNull2Bean(main, vo);
				 }catch (Exception e){
					e.printStackTrace();
				 }
				 pageList.add(vo);
			 }

		 }

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "计费规则");
		 mv.addObject(NormalExcelConstants.CLASS, BmsCostRuleHPageExcel.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("计费规则", "导出人:"+sysUser.getRealname(), "计费规则"));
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
    @RequestMapping(value = "/importExcel2", method = RequestMethod.POST)
    public Result<?> importExcel2(HttpServletRequest request, HttpServletResponse response) {
      MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
      Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
      for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
          MultipartFile file = entity.getValue();// 获取上传文件对象
          ImportParams params = new ImportParams();
          params.setTitleRows(2);
          params.setHeadRows(1);
          params.setNeedSave(true);
          try {
              List<BmsCostRuleHPageExcel> list = ExcelImportUtil.importExcel(file.getInputStream(), BmsCostRuleHPageExcel.class, params);
              for (BmsCostRuleHPageExcel page : list) {
              	if(StringUtil.isEmpty(page.getContNo())){
					Result.error("C079(03):文件导入失败:合同编号不能为空" );
				}
              }
			  String bcNo2 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JFGZ");
			  Map<String, List<BmsCostRuleHPageExcel>> groupRule = list.stream().collect(Collectors.groupingBy(BmsCostRuleHPageExcel::getContNo, Collectors.toList()));
			  for (Map.Entry<String, List<BmsCostRuleHPageExcel>> entitytemp : groupRule.entrySet()) {
				  String key = entitytemp.getKey();
				  List<BmsCostRuleHPageExcel> value = entitytemp.getValue();
				  BmsCostRuleH bmsCostRuleH = new BmsCostRuleH();
				  BeanUtils.copyProperties(value.get(0), bmsCostRuleH);
				  bmsCostRuleH.setOrderId(bcNo2);
				  List<BmsCostRuleI> bmsCostRuleIList = new ArrayList<>();
				  for (BmsCostRuleHPageExcel bmsCostRuleHPageExcel : value) {
					  BmsCostRuleI bmsCostRuleI = new BmsCostRuleI();
					  BeanUtils.copyProperties(bmsCostRuleHPageExcel, bmsCostRuleI);
					  bmsCostRuleIList.add(bmsCostRuleI);
				  }
				  //定界旧数据
				  changeEndDate(bmsCostRuleH.getCostNo(),bmsCostRuleH.getCostObjNo(),bmsCostRuleH.getCostValidBegin());
				  bmsCostRuleHService.saveMain(bmsCostRuleH, bmsCostRuleIList);
			  }

			  return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C079(04):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.error("C079(05):文件导入失败！");
    }



	 /**
	  * 计费复制
	  * @param
	  * @return
	  */
	 @AutoLog(value = "计费复制")
	 @ApiOperation(value="计费复制", notes="计费复制")
	 @PostMapping(value = "/jfcopy")
	 public Result<?> jfcopy(@RequestBody ApiEntity apiEntity) {
	 	  //源客户id
		 String query01 = apiEntity.getQuery01();
		 //计费规则id
		 String query02 = apiEntity.getQuery02();
		 //目标id客户
		 String query03 = apiEntity.getQuery03();
		 //计费规则id数组
		 String[] split = query02.split(",");
		 //目标客户id数组
		 String[] split2 = query03.split(",");
		 List<BmsCostRuleH> bmsCostRuleHLsit = new ArrayList<>();
		 List<BmsCostRuleI> bmsCostRuleILsit = new ArrayList<>();
		 for (String s : split2) {
			 LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
			 qw.eq(BaseSupply::getId,s);
			 BaseSupply baseSupply = baseSupplyService.getOne(qw);
			 String bcNo2 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JFGZ");

			 for (String s1 : split) {
				 LambdaQueryWrapper<BmsCostRuleH> qw2 = new LambdaQueryWrapper<>();
				 qw2.eq(BmsCostRuleH::getId,s1);
				 //主表
				 qw2.eq(BmsCostRuleH::getCostValidEnd,DateUtils.getEndDate());
				 BmsCostRuleH bmsCostRuleH = bmsCostRuleHService.getOne(qw2);
				 //子表
				 LambdaQueryWrapper<BmsCostRuleI> qw3 = new LambdaQueryWrapper<>();
				 qw3.eq(BmsCostRuleI::getContNo,bmsCostRuleH.getContNo());
				 List<BmsCostRuleI> list = bmsCostRuleIService.list(qw3);
				 String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JF");
				 bmsCostRuleH.setContNo(code);
				 bmsCostRuleH.setOrderId(bcNo2);
				 bmsCostRuleH.setId(null);
				 bmsCostRuleH.setCreateTime(null);
				 bmsCostRuleH.setCreateBy(null);
				 bmsCostRuleH.setUpdateBy(null);
				 bmsCostRuleH.setUpdateTime(null);
				 bmsCostRuleH.setCostObjNo(baseSupply.getSupplyNo());
				 bmsCostRuleH.setCostObjName(baseSupply.getSupplyZhName());
				 bmsCostRuleH.setCostObjName(baseSupply.getSupplyZhName());
				 bmsCostRuleH.setCostObjType(apiEntity.getQuery04());
				 for (BmsCostRuleI bmsCostRuleI : list) {
					 bmsCostRuleI.setId(null);
					 bmsCostRuleI.setCreateTime(null);
					 bmsCostRuleI.setCreateBy(null);
					 bmsCostRuleI.setUpdateBy(null);
					 bmsCostRuleI.setUpdateTime(null);
					 bmsCostRuleI.setContNo(bmsCostRuleH.getContNo());
				 }
				 bmsCostRuleHLsit.add(bmsCostRuleH);
				 bmsCostRuleILsit.addAll(list);
//				 bmsCostRuleHService.saveMain(bmsCostRuleH,list);
			 }
		 }
		 bmsCostRuleHService.saveBatch(bmsCostRuleHLsit);
		 bmsCostRuleIService.saveBatch(bmsCostRuleILsit);
		 return Result.OK();
	 }




	 /**
	  *   bdt添加
	  *
	  * @param bmsCostRuleHPage
	  * @return
	  *
	  */
	 @AutoLog(value = "计费规则主-添加")
	 @ApiOperation(value="计费规则主-添加", notes="计费规则主-添加")
	 @PostMapping(value = "/add2")
	 public Result<?> add2(@RequestBody BmsCostRuleHPage bmsCostRuleHPage) {
		 String[] split = bmsCostRuleHPage.getCostObjNo().split(",");
		 String bcNo2 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JFGZ");
		 QueryWrapper<BmsCostRuleH> qw=new QueryWrapper<>();
		 for (String s : split) {
			 QueryWrapper<BmsCostRuleH> queryWrapper1 = new QueryWrapper<>();
			 queryWrapper1.lambda().eq(BmsCostRuleH::getCostNo,bmsCostRuleHPage.getCostNo());
			 queryWrapper1.lambda().eq(BmsCostRuleH::getCostObjNo,s);
			  List<BmsCostRuleH> list = bmsCostRuleHService.list(queryWrapper1);
			   if (CollectionUtil.isNotEmpty(list)){
			   	String str = "";
				 for (BmsCostRuleH costRuleH : list) {
					 SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

					 long time = costRuleH.getCostValidEnd().getTime();
					 long time1 = bmsCostRuleHPage.getCostValidBegin().getTime();
					 if(time > time1){
						 str = costRuleH.getCostObjName();
						 break;
					 }
				 }
				 if(str != ""){
					 return Result.error("C079(06):操作失败！%s 有效时间存在交叉，请确认",str);
				 }
			   }
			 BmsCostRuleH bmsCostRuleH = new BmsCostRuleH();
			 String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JF");
			 BeanUtils.copyProperties(bmsCostRuleHPage, bmsCostRuleH);
			 bmsCostRuleH.setContNo(code);
			 bmsCostRuleH.setOrderId(bcNo2);
			 bmsCostRuleH.setCostObjNo(s);
			 QueryWrapper<BaseSupply> queryWrapper = new QueryWrapper<BaseSupply>();
			 queryWrapper.lambda().eq(BaseSupply::getSupplyNo, s);
			 BaseSupply one = baseSupplyService.getOne(queryWrapper, false);
			 bmsCostRuleH.setCostObjName(one.getSupplyZhName());
			 bmsCostRuleH.setContName(one.getSupplyZhName()+"-"+bmsCostRuleH.getCostName() );
			 bmsCostRuleH.setCostValidEnd( DateUtils.getEndDate());
			 bmsCostRuleH.setCostRuleNo(bmsCostRuleH.getCostNo());
			 bmsCostRuleH.setCostRuleName(bmsCostRuleH.getCostName());
			 bmsCostRuleH.setWarehouseCode(bmsCostRuleH.getWarehouseCode());
			 bmsCostRuleHService.saveMain(bmsCostRuleH, bmsCostRuleHPage.getBmsCostRuleIList());
		 }
		 return Result.OK("添加成功！");
	 }


	 /**
	  * bdt分页列表查询
	  *
	  * @param bmsCostRuleH
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "计费规则主-分页列表查询")
	 @ApiOperation(value="计费规则主-分页列表查询", notes="计费规则主-分页列表查询")
	 @GetMapping(value = "/list2")
	 public Result<?> queryPageList2(BmsCostRuleH bmsCostRuleH,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 QueryWrapper<BmsCostRuleH> queryWrapper = QueryGenerator.initQueryWrapper(bmsCostRuleH, req.getParameterMap());
		 queryWrapper.lambda().groupBy	(BmsCostRuleH::getCostNo);
		 queryWrapper.lambda().eq(BmsCostRuleH::getCostValidEnd,DateUtils.getEndDate());
		 Page<BmsCostRuleH> page = new Page<BmsCostRuleH>(pageNo, pageSize);
		 IPage<BmsCostRuleH> pageList = bmsCostRuleHService.page(page, queryWrapper);
		 for (BmsCostRuleH record : pageList.getRecords()) {
             QueryWrapper<BmsCostRuleH> queryWrapper2 = new QueryWrapper<BmsCostRuleH>();
             queryWrapper2.lambda().eq(BmsCostRuleH::getCostNo,record.getCostNo());
			 queryWrapper2.lambda().eq(BmsCostRuleH::getCostValidEnd,DateUtils.getEndDate());
             List<BmsCostRuleH> list = bmsCostRuleHService.list(queryWrapper2);
			 String str = "";
			 String str2 = "";
			 for (BmsCostRuleH costRuleH : list) {
			 	 if(str ==""){
				 	str = costRuleH.getCostObjName();
				 }else {
				 	str = str + ',' + costRuleH.getCostObjName();
				 }
				 if(str2 ==""){
					 str2 = costRuleH.getCostObjNo();
				 }else {
					 str2 = str2 + ',' + costRuleH.getCostObjNo();
				 }
			 }
			 record.setCostObjName(str);
			 record.setCostObjNo(str2);
		 }
		 return Result.OK(pageList);
	 }



	 /**
	  *  bdt编辑
	  *
	  * @param bmsCostRuleHPage
	  * @return
	  */
	 @AutoLog(value = "计费规则主-编辑")
	 @ApiOperation(value="计费规则主-编辑", notes="计费规则主-编辑")
	 @PutMapping(value = "/edit2")
	 public Result<?> edit2(@RequestBody BmsCostRuleHPage bmsCostRuleHPage) {
		 BmsCostRuleH bmsCostRuleH = new BmsCostRuleH();
		 BeanUtils.copyProperties(bmsCostRuleHPage, bmsCostRuleH);
		 String[] split = bmsCostRuleHPage.getCostObjNo().split(",");
		 String bcNo2 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JFGZ");
		 for (String s : split) {
		 	//定界旧数据
			 changeEndDate(bmsCostRuleHPage.getCostNo(),s,bmsCostRuleHPage.getCostValidBegin());
			 String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BMS_COST_RULEH,"JF");
			 BmsCostRuleH bmsCostRuleH2 = new BmsCostRuleH();
			 BeanUtils.copyProperties(bmsCostRuleHPage, bmsCostRuleH2);
			 bmsCostRuleH2.setContNo(code);
			 bmsCostRuleH2.setOrderId(bcNo2);
			 bmsCostRuleH2.setCostObjNo(s);
			 QueryWrapper<BaseSupply> queryWrapper = new QueryWrapper<BaseSupply>();
			 queryWrapper.lambda().eq(BaseSupply::getSupplyNo, s);
			 BaseSupply one = baseSupplyService.getOne(queryWrapper, false);
			 if(one==null){
				 return Result.error("C079(08):%s不存在!",one.getSupplyNo()+one.getSupplyZhName());
			 }
			 bmsCostRuleH2.setCostObjName(one.getSupplyZhName());
			 bmsCostRuleH.setContName(one.getSupplyZhName()+"-"+bmsCostRuleH.getCostName() );

			 bmsCostRuleH2.setCostValidEnd( DateUtils.getEndDate());
			 bmsCostRuleH2.setCostRuleNo(bmsCostRuleH2.getCostNo());
			 bmsCostRuleH2.setCostRuleName(bmsCostRuleH2.getCostName());
			 bmsCostRuleH2.setWarehouseCode(bmsCostRuleH2.getWarehouseCode());
			 bmsCostRuleHService.saveMain(bmsCostRuleH2, bmsCostRuleHPage.getBmsCostRuleIList());
		 }
		 return Result.OK("编辑成功!");
	 }

	 /**
	  *  批量删除
	  *
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "计费规则主-批量删除")
	 @ApiOperation(value="计费规则主-批量删除", notes="计费规则主-批量删除")
	 @DeleteMapping(value = "/deleteBatch2")
	 public Result<?> deleteBatch2(@RequestParam(name="ids",required=true) String ids) {
		 String[] split = ids.split(",");
		 for (String s : split) {
		 	if(s != "" || s != null){
				this.bmsCostRuleHService.delBatchMain(Arrays.asList(ids.split(",")));
				QueryWrapper<BmsCostRuleH> queryWrapper2 = new QueryWrapper<BmsCostRuleH>();
				queryWrapper2.lambda().eq(BmsCostRuleH::getOrderId,s);
				List<BmsCostRuleH> list1 = bmsCostRuleHService.list(queryWrapper2);
				if(CollectionUtil.isEmpty(list1)) {
					return Result.error("C079(07):[ids:%s]计费规则主-批量删除,未找到对应数据",ids);
				}
				String ids2 = "";
				for (BmsCostRuleH costRuleH : list1) {
					if(ids2 == ""){
						ids2 = costRuleH.getId();
					}else {
						ids2 = ids2 + ',' + costRuleH.getId();
					}
				}
				this.bmsCostRuleHService.delBatchMain(Arrays.asList(ids2.split(",")));
			}
		 }
		 return Result.OK("批量删除成功！");
	 }


	 public   void changeEndDate(String costno,String CostObjNo,Date nextbeginDate){
		 QueryWrapper<BmsCostRuleH> queryWrapper2 = new QueryWrapper<BmsCostRuleH>();
		 queryWrapper2.lambda().eq(BmsCostRuleH::getCostNo,costno);
		 queryWrapper2.lambda().eq(BmsCostRuleH::getCostValidEnd,DateUtils.getEndDate());
		 queryWrapper2.lambda().eq(BmsCostRuleH::getCostObjNo,CostObjNo);
		 List<BmsCostRuleH> list = bmsCostRuleHService.list(queryWrapper2);
 		 for (BmsCostRuleH costRuleH : list) {
			 costRuleH.setCostValidEnd(DateUtil.addSeconds(nextbeginDate,-1) );
			 bmsCostRuleHService.updateById(costRuleH);
		 }
	 }

}
