package com.base.modules.wms.busi.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.common.util.oConvertUtils;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseUserConf;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsCheckUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.wms.busi.service.IBusiStockFreezeService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 冻结库存
 * @Author: base-boot
 * @Date:   2022-04-06
 * @Version: V1.0
 */
@Api(tags="冻结库存")
@RestController
@RequestMapping("/busi/busiStockFreeze")
@Slf4j
public class BusiStockFreezeController extends BaseController<BusiStockFreeze, IBusiStockFreezeService> {
	@Autowired
	private IBusiStockFreezeService busiStockFreezeService;
	 @Autowired
	 private WmsBuisUtil wmsBuisUtil;
	 @Autowired
	 private WmsCheckUtil wmsCheckUtil;

	 @Autowired
	 private IBusiScanLogWvService busiScanLogWvService;

	 @Autowired
	 private ILwPushItemService lwPushItemService;

	 @Autowired
	 private IBusiStockWvService busiStockWvService;


	 @Autowired
	 private GenerateCodeUtil generateCodeUtil;
	/**
	 * 分页列表查询
	 *
	 * @param busiStockFreeze
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "冻结库存-分页列表查询")
	@ApiOperation(value="冻结库存-分页列表查询", notes="冻结库存-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiStockFreeze busiStockFreeze,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {

		QueryWrapper<BusiStockFreeze> queryWrapper = QueryGenerator.initQueryWrapper(busiStockFreeze, req.getParameterMap());
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		//数据隔离 一对多  多供应商-多仓库
		if (StringUtil.isNotEmpty(login.getWarehouseCodes())){
			queryWrapper.in("warehouse_code",login.getWarehouseCodes().split(","));
		}
		if (StringUtil.isNotEmpty(login.getSupplierCodes()) &&!wmsCheckUtil.getProdLw() ){
			queryWrapper.in("supplier_code", login.getSupplierCodes().split(","));
		}
		Page<BusiStockFreeze> page = new Page<BusiStockFreeze>(pageNo, pageSize);
		IPage<BusiStockFreeze> pageList = busiStockFreezeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 库存冻结
	  *
	  * @return
	  */
	 @AutoLog(value = "库存冻结-统计")
	 @ApiOperation(value="库存冻结-统计", notes="库存冻结-统计")
	 @GetMapping(value = "/getStatusTotal")
	 public Result<?> getStatusTotal() {
		 Map<String,String> map = busiStockFreezeService.getStatusTotal();
		 if (map == null) {
			 map = new HashMap<>();
			 map.put("ydj","0");
			 map.put("wdj","0");
		 }
		 return Result.OK(map);
	 }

	/**
	 *   添加
	 *
	 * @param busiStockFreeze
	 * @return
	 */
	@AutoLog(value = "冻结库存-添加")
	@ApiOperation(value="冻结库存-添加", notes="冻结库存-添加")
	@PostMapping(value = "/addStockFreeze")
	public Result<?> addStockFreeze(@RequestBody BusiStockFreeze busiStockFreeze) {
		busiStockFreezeService.addStockFreeze(busiStockFreeze);
		return Result.OK("添加成功！");
	}

	 /**
	  *   通过ID解冻库存
	  *
	  * @param busiStockFreeze id为 逗号分割的多个
	  * @return
	  */
	 @AutoLog(value = "冻结库存-解冻库存")
	 @ApiOperation(value="冻结库存-解冻库存", notes="冻结库存-解冻库存")
	 @PostMapping(value = "/stockThaw")
	 public Result<?> stockThaw(@RequestBody BusiStockFreeze busiStockFreeze) {
		 busiStockFreezeService.stockThaw(busiStockFreeze);
		 return Result.OK("添加成功！");
	 }

	 /**
	  *   通过ID解冻库存
	  *
	  * @param busiStockFreeze id为 逗号分割的多个
	  * @return
	  */
	 @AutoLog(value = "冻结库存-PDA冻结库存")
	 @ApiOperation(value="冻结库存-PDA冻结库存", notes="冻结库存-PDA冻结库存")
	 @PostMapping(value = "/stockDJlw")
	 public Result<?> stockDJlw(@RequestBody BusiStockFreeze busiStockFreeze) {
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 String[] ids = busiStockFreeze.getId().split(",");
		 for (String id : ids) {
			 BusiStockFreeze freeze = busiStockFreezeService.getById(id);
			 // 冻结
			 if ("0".equals(freeze.getFreezeStatus())||"1".equals(freeze.getFreezeStatus())  ){
				 // 已解除冻结和已冻结的不在操作
				 continue;
			 }
			 freeze.setFreezeStatus("0");
			 try{
				 wmsBuisUtil.changeStockFreezeStatus(freeze.getStackNo(),freeze.getFreezeStatus());
			 }catch (Exception e){
				 e.printStackTrace();
			 }
			 freeze.setActStatus(CommonConstant.ACT_STATUS_SPTG);
			 freeze.setFreezeTime(new Date());
			 if(StringUtil.isNotEmpty(freeze.getFreezeUser())){
				 freeze.setFreezeUser("质权人："+freeze.getFreezeUser()+",冻结人："+login.getWorkNo()+",出质人："+freeze.getSupplierName());
			 }else{
				 freeze.setFreezeUser("冻结人："+login.getWorkNo());
			 }
			 busiStockFreezeService.updateById(freeze);
		 }
		 return Result.OK("冻结成功！");
	 }

	 /**
	  *   添加
	  *
	  * @param busiStockFreeze
	  * @return
	  */
	 @AutoLog(value = "冻结库存-添加")
	 @ApiOperation(value="冻结库存-添加", notes="冻结库存-添加")
	 @PostMapping(value = "/addStockFreezelw")
	 public Result<?> addStockFreezelw(@RequestBody BusiStockFreeze busiStockFreeze) {
		 busiStockFreezeService.addStockFreezelw(busiStockFreeze);
		 return Result.OK("添加成功！");
	 }
	 /**
	  *   通过ID解冻库存
	  *
	  * @param busiStockFreeze id为 逗号分割的多个
	  * @return
	  */
	 @AutoLog(value = "冻结库存-解冻库存")
	 @ApiOperation(value="冻结库存-解冻库存", notes="冻结库存-解冻库存")
	 @PostMapping(value = "/stockThawlw")
	 public Result<?> stockThawlw(@RequestBody BusiStockFreeze busiStockFreeze) {
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 String[] ids = busiStockFreeze.getId().split(",");
		 for (String id : ids) {
			 BusiStockFreeze freeze = busiStockFreezeService.getById(id);
			 // 解除冻结
			 if ("1".equals(freeze.getFreezeStatus())  ){
				 // 已解除冻结的不在操作
				 continue;
			 }
			 freeze.setFreezeStatus("1");
			 try{
				 wmsBuisUtil.changeStockFreezeStatus(freeze.getStackNo(),freeze.getFreezeStatus());
			 }catch (Exception e){
				 e.printStackTrace();
			 }
			 freeze.setAttr2("0");
			 freeze.setJdDesc(busiStockFreeze.getJdDesc());
			 freeze.setJdRemark(busiStockFreeze.getJdRemark());
			 freeze.setJdTime(new Date());
			 freeze.setJdUser(login.getWorkNo());
			 freeze.setActStatus(CommonConstant.ACT_STATUS_SPTG);
			 busiStockFreezeService.updateById(freeze);
 		 }
		 return Result.OK("解冻成功！");
	 }
	 /**
	  *   添加
	  *
	  * @param busiStockFreeze
	  * @return
	  */
	 @AutoLog(value = "冻结库存-添加")
	 @ApiOperation(value="冻结库存-添加", notes="冻结库存-添加")
	 @PostMapping(value = "/add")
	 public Result<?> add(@RequestBody BusiStockFreeze busiStockFreeze) {
		 busiStockFreezeService.save(busiStockFreeze);
		 return Result.OK("添加成功！");
	 }
	/**
	 *  编辑
	 *
	 * @param busiStockFreeze
	 * @return
	 */
	@AutoLog(value = "冻结库存-编辑")
	@ApiOperation(value="冻结库存-编辑", notes="冻结库存-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiStockFreeze busiStockFreeze) {
		busiStockFreezeService.updateById(busiStockFreeze);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "冻结库存-通过id删除")
	@ApiOperation(value="冻结库存-通过id删除", notes="冻结库存-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiStockFreezeService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "冻结库存-批量删除")
	@ApiOperation(value="冻结库存-批量删除", notes="冻结库存-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiStockFreezeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "冻结库存-通过id查询")
	@ApiOperation(value="冻结库存-通过id查询", notes="冻结库存-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiStockFreeze busiStockFreeze = busiStockFreezeService.getById(id);
		if(busiStockFreeze==null) {
			return Result.error("C108(01):冻结库存-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiStockFreeze);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiStockFreeze
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiStockFreeze busiStockFreeze) {
        return super.exportXls(request, busiStockFreeze, BusiStockFreeze.class, "冻结库存");
    }



	 /**
	  * 导出序列号冻结模板excel
	  *
	  * @param request
	  * @param busiscanlogimport
	  */
	 @RequestMapping(value = "/xlhexportXls")
	 public ModelAndView xlhexportXls(HttpServletRequest request, BusiScanLogimport busiscanlogimport) {
		 // Step.1 组装查询条件
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 // Step.2 获取导出数据
		 List<BusiScanLogimport> exportList = new ArrayList<>();
		 // Step.3 AutoPoi 导出Excel
		 String title = "序列号冻结模板";
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, title); //此处设置的filename无效 ,前端会重更新设置一下
		 mv.addObject(NormalExcelConstants.CLASS, BusiScanLogimport.class);
		 //update-begin--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置--------------------
		 ExportParams exportParams=new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);
		 //update-end--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置----------------------
		 mv.addObject(NormalExcelConstants.PARAMS,exportParams);
		 mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
		 return mv;
	 }

	 /**
	  * 导出机种叉板冻结模板excel
	  *
	  * @param request
	  */
	 @RequestMapping(value = "/jzcbPortXls")
	 public ModelAndView jzcbPortXls(HttpServletRequest request) {
		 // Step.1 组装查询条件
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 // Step.2 获取导出数据
		 List<BusiScanLogTwoImport> exportList = new ArrayList<>();
		 // Step.3 AutoPoi 导出Excel
		 String title = "机种叉板冻结模板";
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, title); //此处设置的filename无效 ,前端会重更新设置一下
		 mv.addObject(NormalExcelConstants.CLASS, BusiScanLogTwoImport.class);
		 //update-begin--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置--------------------
		 ExportParams exportParams=new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);
		 //update-end--Author:liusq  Date:20210126 for：图片导出报错，ImageBasePath未设置----------------------
		 mv.addObject(NormalExcelConstants.PARAMS,exportParams);
		 mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
		 return mv;
	 }

	 @RequestMapping(value = "/jzcbImportExcel", method = RequestMethod.POST)
	 public Result<?> jzcbImportExcel(HttpServletRequest request, HttpServletResponse response) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 Integer index = 0;
				 List<BusiScanLogTwoImport> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiScanLogTwoImport.class, params);
				 if(CollectionUtils.isEmpty(list)){
					 return Result.error("C108(02):导入的数据为空");
				 }
				 for (BusiScanLogTwoImport work : list) {
					 index++;
					 if (StringUtil.isEmpty(work.getWarehouseCode())) {
						 return Result.error("C108(03):[index:%s]此行仓库为空",index);
					 }
					 if (StringUtil.isEmpty(work.getMaterialCodeStackNo())) {
						 return Result.error("C108(04):[index:%s]此行机种/叉板为空",index);
					 }
					 if (StringUtil.isEmpty(work.getFreezeType())) {
						 return Result.error("C108(05):[index:%s]此行冻结原因为空",index);
					 }
				 }

				 Map<String, List<BusiScanLogTwoImport>> listMap = list.stream()
						 .collect(Collectors.groupingBy(
								 item -> item.getFreezeType()
						 ));
				 int CGvoi = 0;
				 int SBvoi = 0;
				 for (Map.Entry<String, List<BusiScanLogTwoImport>> entry : listMap.entrySet()) {
					 String key = entry.getKey();
					 List<BusiScanLogTwoImport> value = entry.getValue();
					 List<BusiStockWv> StockList = new ArrayList<>();
					 for (BusiScanLogTwoImport work : value) {
						 CGvoi++;
						 // 库存
						 LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
						 qwStockWv.gt(BusiStockWv::getStockNum, 0);
						 qwStockWv.eq(BusiStockWv::getWarehouseCode, work.getWarehouseCode());
						 qwStockWv.ne(BusiStockWv::getStorTypeNo,"900");
						 qwStockWv.eq(BusiStockWv::getMaterialCode, work.getMaterialCodeStackNo());
						 List<BusiStockWv> busiStockWvList = busiStockWvService.list(qwStockWv);
						 busiStockWvList = busiStockWvList.stream().filter(item->item.getStockNum().intValue() > 0).collect(Collectors.toList());
						 StockList.addAll(busiStockWvList);
					 }

					 Map<String, List<BusiStockWv>> listMap2 = StockList.stream()
							 .collect(Collectors.groupingBy(
									 item -> item.getStackNo()
							 ));
					 String code = generateCodeUtil.generateCode(CommonConstant.BUSI_STOCK_FREEZE,"SXDJ");
					 for (Map.Entry<String, List<BusiStockWv>> entry2 : listMap2.entrySet()) {
						 List<BusiStockWv> value2 = entry2.getValue();
						 BusiStockWv busiStockWv = value2.get(0);
						 BusiStock busiStock = new BusiStock();
						 BeanUtils.copyProperties(busiStockWv, busiStock);
						 BusiStockFreeze freeze = new BusiStockFreeze();
						 BeanUtils.copyProperties(busiStock,freeze);
						 freeze.setId(null);
						 freeze.setAttr1(code);
						 freeze.setCreateBy(null);
						 freeze.setCreateTime(null);
						 freeze.setUpdateBy(null);
						 freeze.setUpdateTime(null);
						 freeze.setSysOrgCode(null);
						 freeze.setFreezeStatus("0");
						 freeze.setFreezeType(key);
						 freeze.setFreezeTime(new Date());
						 freeze.setFreezeUser(login.getWorkNo());
						 freeze.setActStatus("审批通过");
						 busiStockFreezeService.save(freeze);
					 }
					 Result<?> result = lwPushItemService.postDataTosxSap(code,"sxdj",null,null,null);

				 }
				 return Result.OK("成功冻结机种/叉板:" + CGvoi + "," + "失败：" + SBvoi);
			 } catch (Exception e) {
				 log.error(e.getMessage(), e);
				 return Result.error("C108(06):文件导入失败:%s" , e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.error("C108(07):文件导入失败！");
	 }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/xlhimportExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				Integer index = 0;
				List<BusiScanLogimport> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiScanLogimport.class, params);
				if(CollectionUtils.isEmpty(list)){
					return Result.error("C108(08):导入的数据为空");
				}
				for (BusiScanLogimport work : list) {
					index++;
					if (StringUtil.isEmpty(work.getAttr3())) {
						return Result.error("C108(09):[index:%s]此行仓库为空",index);
					}
					if (StringUtil.isEmpty(work.getAttr4())) {
						return Result.error("C108(10):[index:%s]此行物料为空",index);
					}
					if (StringUtil.isEmpty(work.getMarkNo())) {
						return Result.error("C108(11):[index:%s]此行序列号为空",index);
					}
					if (StringUtil.isEmpty(work.getRemark())) {
						return Result.error("C108(12):[index:%s]此行原因为空",index);
					}
				}

				Map<String, List<BusiScanLogimport>> listMap = list.stream()
						.collect(Collectors.groupingBy(
								item -> item.getRemark()
						));
				int CGvoi = 0;
				int SBvoi = 0;
				for (Map.Entry<String, List<BusiScanLogimport>> entry : listMap.entrySet()) {
					String key = entry.getKey();
					List<BusiScanLogimport> value = entry.getValue();
					List<BusiStockWv> StockList = new ArrayList<>();
					for (BusiScanLogimport work : value) {
						//根据序列号查找库存
						LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
						BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3,work.getAttr3()); // 仓库
						BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4,work.getAttr4()); // 物料
						BusiScanquerywrapper.eq(BusiScanLogWv::getMarkNo,work.getMarkNo()); // 序列号
						BusiScanLogWv one = busiScanLogWvService.getOne(BusiScanquerywrapper);
						if(one != null){
							CGvoi++;
							// 库存
							LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
							qwStockWv.eq(BusiStockWv::getWarehouseCode, one.getAttr3());
							qwStockWv.eq(BusiStockWv::getStackNo, one.getLinkNo());
							qwStockWv.gt(BusiStockWv::getStockNum, 0);
							BusiStockWv Stockobj = busiStockWvService.getOne(qwStockWv);
							StockList.add(Stockobj);
						}else {
							SBvoi++;
						}
						Result<?> result = lwPushItemService.postDataTosxSap(one.getLinkNo(),null,null,null,null);
					}

					Map<String, List<BusiStockWv>> listMap2 = StockList.stream()
							.collect(Collectors.groupingBy(
									item -> item.getStackNo()
							));
					String code = generateCodeUtil.generateCode(CommonConstant.BUSI_STOCK_FREEZE,"SXDJ");
					for (Map.Entry<String, List<BusiStockWv>> entry2 : listMap2.entrySet()) {
						List<BusiStockWv> value2 = entry2.getValue();
						BusiStockWv busiStockWv = value2.get(0);
						BusiStock busiStock = new BusiStock();
						BeanUtils.copyProperties(busiStockWv, busiStock);
						BusiStockFreeze freeze = new BusiStockFreeze();
						BeanUtils.copyProperties(busiStock,freeze);
						freeze.setId(null);
						freeze.setAttr1(code);
						freeze.setCreateBy(null);
						freeze.setCreateTime(null);
						freeze.setUpdateBy(null);
						freeze.setUpdateTime(null);
						freeze.setSysOrgCode(null);
						freeze.setFreezeStatus("0");
						freeze.setFreezeType(key);
						freeze.setFreezeTime(new Date());
						freeze.setFreezeUser(login.getWorkNo());
						freeze.setActStatus("审批通过");
						busiStockFreezeService.save(freeze);
					}
				}
				return Result.OK("成功冻结序列号:" + CGvoi + "," + "失败：" + SBvoi);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("C108(13):文件导入失败:%s" , e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C108(14):文件导入失败！");
    }

//    @PostMapping("/DJSP")
    @GetMapping("/DJSP")
    public Result<?> DJSP(BusiStockFreeze busiStockFreeze) {
        System.out.println("busiStockFreeze = " + JSON.toJSONString(busiStockFreeze));
        BusiStockFreeze byId = busiStockFreezeService.getById(busiStockFreeze.getId());
        LambdaUpdateWrapper<BusiStockFreeze> busiStockFreezeLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        busiStockFreezeLambdaUpdateWrapper.eq(BusiStockFreeze::getId,byId.getId())
                .set(BusiStockFreeze::getActStatus,"审批通过").set(BusiStockFreeze::getUpdateTime,LocalDateTime.now());
        boolean update = busiStockFreezeService.update(busiStockFreezeLambdaUpdateWrapper);
        if (update){
            return Result.OK("审批通过");
        }else {
            return Result.error("C108(15):失败");
        }
    }

    @GetMapping("/JDSP")
    public Result<?> JDSP(BusiStockFreeze busiStockFreeze) {
        System.out.println("busiStockFreeze = " + JSON.toJSONString(busiStockFreeze));
        BusiStockFreeze byId = busiStockFreezeService.getById(busiStockFreeze.getId());
        LambdaUpdateWrapper<BusiStockFreeze> busiStockFreezeLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        busiStockFreezeLambdaUpdateWrapper.eq(BusiStockFreeze::getId,byId.getId())
                .set(BusiStockFreeze::getActStatus,"审批通过").set(BusiStockFreeze::getUpdateTime,LocalDateTime.now());
        boolean update = busiStockFreezeService.update(busiStockFreezeLambdaUpdateWrapper);
        if (update){
            return Result.OK("审批通过");
        }else {
            return Result.error("C108(16):失败");
        }
    }

	 @GetMapping("/checkImBatchNoStatus")
	 public Result<?> checkImBatchNoStatus(BusiStockFreeze busiStockFreeze) {
		 System.out.println("busiStockFreeze = " + JSON.toJSONString(busiStockFreeze));
		 LambdaQueryWrapper<BusiStockFreeze> queryWrapper = new LambdaQueryWrapper<>();
		 queryWrapper.eq(BusiStockFreeze::getFreezeStatus,0);
		 queryWrapper.eq(BusiStockFreeze::getImBatchNo,busiStockFreeze.getImBatchNo());
		 List<BusiStockFreeze> list = busiStockFreezeService.list(queryWrapper);
		 return Result.OK(list);
	 }


	 @GetMapping("/checkImBatchNoStatusTwo")
	 public Result<?> checkImBatchNoStatusTwo(@RequestParam(name = "stackNo") String stackNo) {
		 log.info("busiStockFreeze = " + JSON.toJSONString(stackNo));
		 boolean b = false;
		 int count = 0;
		 if (StringUtil.isNotEmpty(stackNo)){
			 LambdaQueryWrapper<BusiStockFreeze> qwFreeze = new LambdaQueryWrapper<>();
			 qwFreeze.eq(BusiStockFreeze::getFreezeStatus,"0");
			 qwFreeze.eq(BusiStockFreeze::getActStatus, CommonConstant.ACT_STATUS_SPTG);
			 qwFreeze.in(BusiStockFreeze::getStackNo, Arrays.asList(stackNo.split(",")));
			 count = busiStockFreezeService.count(qwFreeze);
			 if (count > 0){
				 b = true;
			 }
		 }
		 return Result.OK(b);
	 }

}


