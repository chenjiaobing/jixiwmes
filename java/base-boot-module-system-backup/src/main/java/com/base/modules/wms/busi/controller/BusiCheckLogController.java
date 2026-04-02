package com.base.modules.wms.busi.controller;
import java.math.BigDecimal;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseCheckitem;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseCheckitemService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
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
import com.base.modules.wms.busi.entity.BusiCheckInfo;
import com.base.modules.wms.busi.entity.BusiCheckLog;
import com.base.modules.wms.busi.vo.BusiCheckLogPage;
import com.base.modules.wms.busi.service.IBusiCheckLogService;
import com.base.modules.wms.busi.service.IBusiCheckInfoService;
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
 * @Description: 检验记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="检验记录表")
@RestController
@RequestMapping("/busi/busiCheckLog")
@Slf4j
public class BusiCheckLogController {
	@Autowired
	private IBusiCheckLogService busiCheckLogService;
	@Autowired
	private IBusiCheckInfoService busiCheckInfoService;
	@Autowired
	private IBaseCheckitemService baseCheckitemService;
	 @Autowired
	 private IBaseGoodsService baseGoodsService;
	 @Autowired
	 private IBusiTaskImService taskImService;

	/**
	 * 分页列表查询
	 *
	 * @param busiCheckLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "检验记录表-分页列表查询")
	@ApiOperation(value="检验记录表-分页列表查询", notes="检验记录表-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent="wms/busi/BusiCheckLogList")
	public Result<?> queryPageList(BusiCheckLog busiCheckLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiCheckLog> queryWrapper = QueryGenerator.initQueryWrapper(busiCheckLog, req.getParameterMap());
		Page<BusiCheckLog> page = new Page<BusiCheckLog>(pageNo, pageSize);
		IPage<BusiCheckLog> pageList = busiCheckLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiCheckLogPage
	 * @return
	 */
	@AutoLog(value = "检验记录表-添加")
	@ApiOperation(value="检验记录表-添加", notes="检验记录表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiCheckLogPage busiCheckLogPage) {
		BusiCheckLog busiCheckLog = new BusiCheckLog();
		BeanUtils.copyProperties(busiCheckLogPage, busiCheckLog);
		busiCheckLogService.saveMain(busiCheckLog, busiCheckLogPage.getBusiCheckInfoList());
		return Result.OK(busiCheckLog);
	}


	 /**
	  *   添加
	  *
	  * @param busiCheckLogPage
	  * @return
	  */
	 @AutoLog(value = "检验记录表-添加或查询")
	 @ApiOperation(value="检验记录表-添加或查询", notes="检验记录表-添加或查询")
	 @PostMapping(value = "/addOrGet")
	 public Result<?> addOrGet(@RequestBody BusiCheckLogPage busiCheckLogPage) {
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 LambdaQueryWrapper<BusiCheckLog> qwCheckLog = new LambdaQueryWrapper<>();
		 qwCheckLog.eq(BusiCheckLog::getLinkNo,busiCheckLogPage.getLinkNo());
		 qwCheckLog.eq(BusiCheckLog::getLinkLineItemNo,busiCheckLogPage.getLinkLineItemNo());
		 BusiCheckLog checkLog = busiCheckLogService.getOne(qwCheckLog, false);

		 if (checkLog == null) {
			 LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
			 qwTaskIm.eq(BusiTaskIm::getLinkNo,busiCheckLogPage.getLinkNo());
			 qwTaskIm.eq(BusiTaskIm::getLineItemNo,busiCheckLogPage.getLinkLineItemNo());
			 BusiTaskIm taskIm = taskImService.getOne(qwTaskIm);

			 LambdaQueryWrapper<BusiTaskIm> qwTaskIm1 = new LambdaQueryWrapper<>();
			 qwTaskIm1.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
			 qwTaskIm1.eq(BusiTaskIm::getMaterialCode,taskIm.getMaterialCode());
			 qwTaskIm1.eq(BusiTaskIm::getSupplierCode,taskIm.getSupplierCode());
			 qwTaskIm1.eq(BusiTaskIm::getStackNo,taskIm.getStackNo());
			 qwTaskIm1.eq(BusiTaskIm::getTaskType,taskIm.getTaskType());
			 List<BusiTaskIm> list = taskImService.list(qwTaskIm1);
			 int sum = list.stream().mapToInt(item -> item.getTaskNum().intValue()).sum();
			 int sum1 = list.stream().mapToInt(item -> Integer.parseInt(item.getAttr2())).sum();

			 BusiCheckLog busiCheckLog = new BusiCheckLog();
			 BeanUtils.copyProperties(busiCheckLogPage, busiCheckLog);
			 busiCheckLog.setMaterialCode(taskIm.getMaterialCode());
			 busiCheckLog.setMaterialName(taskIm.getMaterialName());
			 busiCheckLog.setCheckNum(new BigDecimal(sum1));
			 busiCheckLog.setNgNum(new BigDecimal("0"));
			 busiCheckLog.setAllNum(new BigDecimal(sum));
			 busiCheckLog.setImNum(taskIm.getTaskNum());
			 busiCheckLog.setBackNum(new BigDecimal("0"));
			 busiCheckLog.setConfirmUser(login.getWorkNo());
			 busiCheckLog.setConfirmTime(new Date());
			 busiCheckLog.setProduceBatchNo(taskIm.getProduceBatchNo());
			 busiCheckLog.setImBatchNo(taskIm.getImBatchNo());
			 busiCheckLog.setPriority(taskIm.getPriority());
			 busiCheckLog.setLinkNo(taskIm.getLinkNo());
			 busiCheckLog.setLinkType(taskIm.getLinkType());
			 busiCheckLog.setLinkLineItemNo(taskIm.getLineItemNo());
			 busiCheckLog.setSupplierCode(taskIm.getSupplierCode());
			 busiCheckLog.setSupplierName(taskIm.getSupplierName());

			 busiCheckLogService.saveMain(busiCheckLog, busiCheckLogPage.getBusiCheckInfoList());
			 return Result.OK(busiCheckLog);
		 }else{
			 return Result.OK(checkLog);
		 }
	 }

	 /**
	  *   添加
	  *
	  * @param busiCheckInfo
	  * @return
	  */
	 @AutoLog(value = "检验记录表-添加")
	 @ApiOperation(value="检验记录表-添加", notes="检验记录表-添加")
	 @PostMapping(value = "/addCheckInfo")
	 public Result<?> addCheckInfo(@RequestBody BusiCheckInfo busiCheckInfo) {
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 busiCheckInfo.setCheckUser(login.getWorkNo());
		 busiCheckInfo.setChexkTime(new Date());

		 busiCheckInfo.setLineItemNo(getLineItemNo(busiCheckInfo.getCheckNo()));

		 LambdaQueryWrapper<BusiCheckLog> qwCheckLog = new LambdaQueryWrapper<>();
		 qwCheckLog.eq(BusiCheckLog::getCheckNo,busiCheckInfo.getCheckNo());
		 qwCheckLog.eq(BusiCheckLog::getLinkNo,busiCheckInfo.getLinkNo());
		 BusiCheckLog checkLog = busiCheckLogService.getOne(qwCheckLog);
		 checkLog.setNgNum(checkLog.getNgNum() != null ? checkLog.getNgNum().add(busiCheckInfo.getNgNum()) : busiCheckInfo.getNgNum());

		 LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
		 qwTaskIm.eq(BusiTaskIm::getLinkNo,checkLog.getLinkNo());
		 qwTaskIm.eq(BusiTaskIm::getLineItemNo,checkLog.getLinkLineItemNo());
		 BusiTaskIm taskIm = taskImService.getOne(qwTaskIm);

		 BigDecimal taskNum = taskIm.getTaskNum();

		 if (taskNum.compareTo(checkLog.getNgNum()) < 0){
			 return Result.error("C090(01):检验数量不能大于:%s",taskNum.intValue());
		 }

		 busiCheckLogService.updateById(checkLog);
		 busiCheckInfoService.save(busiCheckInfo);

		 return Result.OK(busiCheckInfo);
	 }

	 public String getLineItemNo(String checkNo){
		 LambdaQueryWrapper<BusiCheckInfo> qwCheckInfo = new LambdaQueryWrapper<>();
		 qwCheckInfo.eq(BusiCheckInfo::getCheckNo,checkNo);
		 qwCheckInfo.last("ORDER BY cast(line_item_no as  DECIMAL (10, 0)) DESC");
		 BusiCheckInfo checkInfo = busiCheckInfoService.getOne(qwCheckInfo,false);
		 int i = 10;
		 if (checkInfo != null){
			 String lineItemNo = checkInfo.getLineItemNo();
			 i += StringUtils.isNotBlank(lineItemNo)?Integer.parseInt(lineItemNo):10;
		 }
		 return i+"";
	 }
	/**
	 *  编辑
	 *
	 * @param busiCheckLogPage
	 * @return
	 */
	@AutoLog(value = "检验记录表-编辑")
	@ApiOperation(value="检验记录表-编辑", notes="检验记录表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiCheckLogPage busiCheckLogPage) {
		BusiCheckLog busiCheckLog = new BusiCheckLog();
		BeanUtils.copyProperties(busiCheckLogPage, busiCheckLog);
		BusiCheckLog busiCheckLogEntity = busiCheckLogService.getById(busiCheckLog.getId());
		if(busiCheckLogEntity==null) {
			return Result.error("C090(02):检验记录表-编辑,[id:%s]未找到对应数据",busiCheckLog.getId());
		}
		busiCheckLogService.updateMain(busiCheckLog, busiCheckLogPage.getBusiCheckInfoList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "检验记录表-通过id删除")
	@ApiOperation(value="检验记录表-通过id删除", notes="检验记录表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiCheckLogService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "检验记录表-批量删除")
	@ApiOperation(value="检验记录表-批量删除", notes="检验记录表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiCheckLogService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	 /**
	  *  批量删除
	  *
	  * @return
	  */
	 @AutoLog(value = "检验记录表-批量删除")
	 @ApiOperation(value="检验记录表-批量删除", notes="检验记录表-批量删除")
	 @GetMapping(value = "/getCheckItem")
	 public Result<?> getCheckItem(@RequestParam(name="listType", required = true) String listType,
								   @RequestParam(name="query02", required = false) String query02, // 收货单号
								   @RequestParam(name="query03", required = false) String query03, // 物料单号
								   @RequestParam(name="query04", required = false) String query04,
								   @RequestParam(name="query05", required = false) String query05) {
		 String flag = CommonConstant.TASK_TYPE_JIANYAN+"_ngItemList";
		 if(flag.equals(listType)){
			 LambdaQueryWrapper<BaseGoods> qw1 = new LambdaQueryWrapper<>();
			 qw1.eq(BaseGoods::getMaterialCode,query03);
			 BaseGoods goods = baseGoodsService.getOne(qw1, false);
			 String MaterialType = goods.getMaterialType();
			 LambdaQueryWrapper<BaseCheckitem> qw = new LambdaQueryWrapper<>();
			 qw.eq(BaseCheckitem::getMaterialCode,query03)
					 .or().eq(BaseCheckitem::getGtypeName,MaterialType)
					 .or().eq(BaseCheckitem::getIsAll,1);
			 List<BaseCheckitem> checkitems = baseCheckitemService.list(qw);
			 ArrayList<Object> list = new ArrayList<>();
			 for (BaseCheckitem checkitem : checkitems) {
				 HashMap<String, Object> map = new HashMap<>();
				 String checkCode = checkitem.getCheckCode();
				 map.put("query01",checkitem.getCheckName());
				 map.put("query02",checkitem.getCheckType());
				 map.put("query03",checkitem.getCheckCode());
				 map.put("query06",checkitem.getCheckName());

				 QueryWrapper<BusiCheckInfo> qw2 = new QueryWrapper<>();
				 qw2.select("sum(ng_num) ng_num");
				 qw2.eq("link_no",query02);
				 qw2.eq("check_item",checkCode);
				 qw2.eq("link_line_item_no",query04);
				 BusiCheckInfo checkInfo = busiCheckInfoService.getOne(qw2, false);
				 if (checkInfo != null){
					 int num = checkInfo.getNgNum() != null ? checkInfo.getNgNum().intValue() : 0;
					 map.put("query04",num + "");
					 map.put("query05",(num > 0 ? 2 : 0) + "");
				 }else{
					 map.put("query04",0 + "");
					 map.put("query05",0 + "");
				 }
				 list.add(map);
			 }
			 return Result.OK(list);
		 }
		 return Result.OK("批量删除成功！");
	 }

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "检验记录表-通过id查询")
	@ApiOperation(value="检验记录表-通过id查询", notes="检验记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiCheckLog busiCheckLog = busiCheckLogService.getById(id);
		if(busiCheckLog==null) {
			return Result.error("C090(03):检验记录表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiCheckLog);

	}


	 /**
	  * 通过id查询
	  *
	  * @return
	  */
	 @AutoLog(value = "检验记录表-通过id查询")
	 @ApiOperation(value="检验记录表-通过id查询", notes="检验记录表-通过id查询")
	 @GetMapping(value = "/queryByLinkNo")
	 public Result<?> queryById(@RequestParam(name="linkNo",required=true) String linkNo,
								@RequestParam(name="linkLineItemNo",required=true) String linkLineItemNo) {
		 LambdaQueryWrapper<BusiCheckLog> qwCheck = new LambdaQueryWrapper<>();
		 qwCheck.eq(BusiCheckLog::getLinkNo,linkNo);
		 qwCheck.eq(BusiCheckLog::getLinkLineItemNo,linkLineItemNo);
		 BusiCheckLog busiCheckLog = busiCheckLogService.getOne(qwCheck,false);
		 if(busiCheckLog==null) {
			 return Result.error("C090(04):检验记录表-通过id查询,[linkNo:%s,linkLineItemNo:%s]未找到对应数据",linkNo,linkLineItemNo);
		 }
		 return Result.OK(busiCheckLog);

	 }
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "检验明细-通过主表ID查询")
	@ApiOperation(value="检验明细-通过主表ID查询", notes="检验明细-通过主表ID查询")
	@GetMapping(value = "/queryBusiCheckInfoByMainId")
	public Result<?> queryBusiCheckInfoListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BusiCheckInfo> busiCheckInfoList = busiCheckInfoService.selectByMainId(id);
		IPage <BusiCheckInfo> page = new Page<>();
		page.setRecords(busiCheckInfoList);
		page.setTotal(busiCheckInfoList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiCheckLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiCheckLog busiCheckLog) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<BusiCheckLog> queryWrapper = QueryGenerator.initQueryWrapper(busiCheckLog, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<BusiCheckLog> queryList = busiCheckLogService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<BusiCheckLog> busiCheckLogList = new ArrayList<BusiCheckLog>();
      if(oConvertUtils.isEmpty(selections)) {
          busiCheckLogList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          busiCheckLogList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<BusiCheckLogPage> pageList = new ArrayList<BusiCheckLogPage>();
      for (BusiCheckLog main : busiCheckLogList) {
          BusiCheckLogPage vo = new BusiCheckLogPage();
          BeanUtils.copyProperties(main, vo);
          List<BusiCheckInfo> busiCheckInfoList = busiCheckInfoService.selectByMainId(main.getId());
          vo.setBusiCheckInfoList(busiCheckInfoList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "检验记录表列表");
      mv.addObject(NormalExcelConstants.CLASS, BusiCheckLogPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("检验记录表数据", "导出人:"+sysUser.getRealname(), "检验记录表"));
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
              List<BusiCheckLogPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiCheckLogPage.class, params);
              for (BusiCheckLogPage page : list) {
                  BusiCheckLog po = new BusiCheckLog();
                  BeanUtils.copyProperties(page, po);
                  busiCheckLogService.saveMain(po, page.getBusiCheckInfoList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C090(05):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("C090(06):文件导入失败！");
    }

}
