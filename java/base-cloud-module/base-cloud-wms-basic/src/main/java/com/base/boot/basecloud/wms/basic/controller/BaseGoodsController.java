package com.base.boot.basecloud.wms.basic.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.basic.entity.*;
import com.base.boot.basecloud.wms.basic.service.*;
import com.base.boot.basecloud.wms.basic.util.MyBeanUtils;
// TODO: WmsGoodsUtil 已暂时移除，待重构为 Feign Client 版本
// import com.base.boot.basecloud.wms.basic.util.WmsGoodsUtil;
import com.base.boot.basecloud.wms.basic.vo.BaseGoodsPage;
import com.base.boot.basecloud.wms.basic.vo.LwBaseGoods;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.importpage.BaseGoodsImportPage;
import com.base.modules.wms.importpage.BaseGoodsSupplyImportPage;
import com.base.modules.wms.importpage.BaseGoodsTransportStorImportPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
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
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 物料资料(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="物料资料(主)")
@RestController
@RequestMapping("/base/baseGoods")
@Slf4j
public class BaseGoodsController {
	@Autowired
	private IBaseGoodsService baseGoodsService;
	@Autowired
	private IBaseGoodsStorService baseGoodsStorService;
	@Autowired
	private IBaseGoodsSupplyService baseGoodsSupplyService;
	@Autowired
	private IBaseGoodsChangeUnitService baseGoodsChangeUnitService;
	@Autowired
	private IBaseGoodsTransportStorService baseGoodsTransportStorService;
	// TODO: WmsGoodsUtil 需要重构为 Feign Client 版本
	// @Autowired
	// private WmsGoodsUtil wmsGoodsUtil;
	/**
	 * 分页列表查询
	 *
	 * @param baseGoods
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "物料资料(主)-分页列表查询")
	@ApiOperation(value="物料资料(主)-分页列表查询", notes="物料资料(主)-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseGoods baseGoods,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		BaseGoodsPage baseGoodsPage = new BaseGoodsPage();
		BeanUtils.copyProperties(baseGoods,baseGoodsPage);
		baseGoods.setJBar(null);
		QueryWrapper<BaseGoods> queryWrapper = QueryGenerator.initQueryWrapper(baseGoods, req.getParameterMap());
		Page<BaseGoods> page = new Page<BaseGoods>(pageNo, pageSize);
		if (StringUtils.isNotEmpty(baseGoodsPage.getJBar())){
			queryWrapper.lambda().like(BaseGoods::getJBar,baseGoodsPage.getJBar());
		}
		IPage<BaseGoods> pageList = baseGoodsService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseGoodsPage
	 * @return
	 */
	@AutoLog(value = "物料资料(主)-添加")
	@ApiOperation(value="物料资料(主)-添加", notes="物料资料(主)-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseGoodsPage baseGoodsPage) {
		BaseGoods baseGoods = new BaseGoods();
		BeanUtils.copyProperties(baseGoodsPage, baseGoods);
		//客户长
		if (StringUtils.isNotBlank(baseGoodsPage.getKhlongs())) {
			baseGoods.setKhlongs(new BigDecimal(baseGoodsPage.getKhlongs()));
		}
		//客户宽
		if (StringUtils.isNotBlank(baseGoodsPage.getKhwidths())) {
			baseGoods.setKhwidths(new BigDecimal(baseGoodsPage.getKhwidths()));
		}
		//客户高
		if (StringUtils.isNotBlank(baseGoodsPage.getKhheighs())) {
			baseGoods.setKhheighs(new BigDecimal(baseGoodsPage.getKhheighs()));
		}
		try {
			//客户长
			baseGoods.setKhlongs(new BigDecimal(baseGoodsPage.getKhlongs()));
			//客户宽
			baseGoods.setKhwidths(new BigDecimal(baseGoodsPage.getKhwidths()));
			//客户高
			baseGoods.setKhheighs(new BigDecimal(baseGoodsPage.getKhheighs()));
		}catch (Exception e){
			e.printStackTrace();
		}
		baseGoodsService.saveMain(baseGoods, null,baseGoodsPage.getBaseGoodsSupplyList(),null,baseGoodsPage.getBaseGoodsTransportStorList());
		return Result.OK("添加成功！");
	}



	 /**
	  *   添加
	  *
	  * @param lwBaseGoods
	  * @return
	  */
	 @AutoLog(value = "物料资料(主)-添加开放接口")
	 @ApiOperation(value="物料资料(主)-添加开放接口", notes="物料资料(主)-添加开放接口")
	 @PostMapping(value = "/addGoods")
	 public Result<?> addGoods(@RequestBody LwBaseGoods lwBaseGoods) {
		 List<BaseGoods> list = lwBaseGoods.getList();
		 for (BaseGoods good:list){
			 String materialCode = good.getMaterialCode();
			 QueryWrapper<BaseGoods> queryWrapper = new QueryWrapper<>();
			 queryWrapper.eq("material_code",materialCode);
			 List<BaseGoods> list1 = baseGoodsService.list(queryWrapper);
			 if (!CollectionUtils.isEmpty(list1)){
				 String id = list1.get(0).getId();
				 good.setId(id);
			 }
		 }
		 if (!CollectionUtils.isEmpty(list)){
			 baseGoodsService.saveOrUpdateBatch(list);
		 }
		 return Result.OK("添加成功！");
	 }


	/**
	 *  编辑
	 *
	 * @param baseGoodsPage
	 * @return
	 */
	@AutoLog(value = "物料资料(主)-编辑")
	@ApiOperation(value="物料资料(主)-编辑", notes="物料资料(主)-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseGoodsPage baseGoodsPage) {
		BaseGoods baseGoods = new BaseGoods();

		BeanUtils.copyProperties(baseGoodsPage, baseGoods);
		//客户长
		if (StringUtils.isNotBlank(baseGoodsPage.getKhlongs())) {
			baseGoods.setKhlongs(new BigDecimal(baseGoodsPage.getKhlongs()));
		}
		//客户宽
		if (StringUtils.isNotBlank(baseGoodsPage.getKhwidths())) {
			baseGoods.setKhwidths(new BigDecimal(baseGoodsPage.getKhwidths()));
		}
		//客户高
		if (StringUtils.isNotBlank(baseGoodsPage.getKhheighs())) {
			baseGoods.setKhheighs(new BigDecimal(baseGoodsPage.getKhheighs()));
		}
		BaseGoods baseGoodsEntity = baseGoodsService.getById(baseGoods.getId());
		if(baseGoodsEntity==null) {
			return Result.error("C064(01):物料资料(主)-编辑,未找到对应数据");
		}
		BaseContainerType containerType = baseGoodsService.getContainerType(baseGoods.getAttr1());
		baseGoodsService.updateMain(baseGoods, null,baseGoodsPage.getBaseGoodsSupplyList(),null,baseGoodsPage.getBaseGoodsTransportStorList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料资料(主)-通过id删除")
	@ApiOperation(value="物料资料(主)-通过id删除", notes="物料资料(主)-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseGoodsService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "物料资料(主)-批量删除")
	@ApiOperation(value="物料资料(主)-批量删除", notes="物料资料(主)-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseGoodsService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}
	 /**
	  * 通过id查询
	  *
	  * @param GoodsNo
	  * @return
	  */
	@AutoLog(value = "物料资料 (主)-通过 GoodsNo 查询")
	@ApiOperation(value="物料资料 (主)-通过 GoodsNo 查询", notes="物料资料 (主)-通过 GoodsNo 查询")
	@GetMapping(value = "/queryByGoodsNo")
	public Result<?> queryByGoodsNo(@RequestParam(name="GoodsNo",required=true) String GoodsNo) {
		// TODO: 待实现 Feign Client 调用
		// BaseGoods baseGoods =  wmsGoodsUtil.getGoods(GoodsNo);
		BaseGoods baseGoods = baseGoodsService.getByGoodsNo(GoodsNo);
		if(baseGoods==null) {
			 return Result.error("C064(02):物料资料(主)-通过GoodsNo查询,未找到对应数据");
		 }
		 return Result.OK(baseGoods);

	 }
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料资料(主)-通过id查询")
	@ApiOperation(value="物料资料(主)-通过id查询", notes="物料资料(主)-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseGoods baseGoods = baseGoodsService.getById(id);
		if(baseGoods==null) {
			return Result.error("C064(03):物料资料(主)-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(baseGoods);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料仓储数据(子)-通过主表ID查询")
	@ApiOperation(value="物料仓储数据(子)-通过主表ID查询", notes="物料仓储数据(子)-通过主表ID查询")
	@GetMapping(value = "/queryBaseGoodsStorByMainId")
	public Result<?> queryBaseGoodsStorListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseGoodsStor> baseGoodsStorList = baseGoodsStorService.selectByMainId(id);
		IPage <BaseGoodsStor> page = new Page<>();
		page.setRecords(baseGoodsStorList);
		page.setTotal(baseGoodsStorList.size());
		return Result.OK(page);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料供应商信息(子)-通过主表ID查询")
	@ApiOperation(value="物料供应商信息(子)-通过主表ID查询", notes="物料供应商信息(子)-通过主表ID查询")
	@GetMapping(value = "/queryBaseGoodsSupplyByMainId")
	public Result<?> queryBaseGoodsSupplyListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseGoodsSupply> baseGoodsSupplyList = baseGoodsSupplyService.selectByMainId(id);
		IPage <BaseGoodsSupply> page = new Page<>();
		page.setRecords(baseGoodsSupplyList);
		page.setTotal(baseGoodsSupplyList.size());
		return Result.OK(page);
	}


	 /**
	  * 通过id查询
	  *
	  * @return
	  */
	 @AutoLog(value = "物料供应商信息(子)-分页列表查询")
	 @ApiOperation(value="物料供应商信息(子)-分页列表查询", notes="物料供应商信息(子)-分页列表查询")
	 @GetMapping(value = "/baseGoodsSupplyList")
	 public Result<?> baseGoodsSupplyList(BaseGoodsSupply baseGoods,
										  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
										  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
										  HttpServletRequest req) {
		 QueryWrapper<BaseGoodsSupply> queryWrapper = QueryGenerator.initQueryWrapper(baseGoods, req.getParameterMap());
		 Page<BaseGoodsSupply> page = new Page<>(pageNo, pageSize);
		 IPage<BaseGoodsSupply> pageList = baseGoodsSupplyService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }


	 /**
	  * 通过id查询
	  *
	  * @return
	  */
	 @AutoLog(value = "物料供应商信息")
	 @ApiOperation(value="物料供应商信息", notes="物料供应商信息")
	 @GetMapping(value = "/baseGoodsSupplyStcok")
	 public Result<?> baseGoodsSupplyStcok(BaseGoodsSupply baseGoods,
										  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
										  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
										  HttpServletRequest req) {
		 QueryWrapper<BaseGoodsSupply> queryWrapper = QueryGenerator.initQueryWrapper(baseGoods, req.getParameterMap());
		 Page<BaseGoodsSupply> page = new Page<>(pageNo, pageSize);
		 IPage<BaseGoodsSupply> pageList = baseGoodsSupplyService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料转换单位(子)-通过主表ID查询")
	@ApiOperation(value="物料转换单位(子)-通过主表ID查询", notes="物料转换单位(子)-通过主表ID查询")
	@GetMapping(value = "/queryBaseGoodsChangeUnitByMainId")
	public Result<?> queryBaseGoodsChangeUnitListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseGoodsChangeUnit> baseGoodsChangeUnitList = baseGoodsChangeUnitService.selectByMainId(id);
		IPage <BaseGoodsChangeUnit> page = new Page<>();
		page.setRecords(baseGoodsChangeUnitList);
		page.setTotal(baseGoodsChangeUnitList.size());
		return Result.OK(page);
	}
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料运输仓位信息(子)-通过主表ID查询")
	@ApiOperation(value="物料运输仓位信息(子)-通过主表ID查询", notes="物料运输仓位信息(子)-通过主表ID查询")
	@GetMapping(value = "/queryBaseGoodsTransportStorByMainId")
	public Result<?> queryBaseGoodsTransportStorListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseGoodsTransportStor> baseGoodsTransportStorList = baseGoodsTransportStorService.selectByMainId(id);
		IPage <BaseGoodsTransportStor> page = new Page<>();
		page.setRecords(baseGoodsTransportStorList);
		page.setTotal(baseGoodsTransportStorList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseGoods
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseGoods baseGoods) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<BaseGoods> queryWrapper = QueryGenerator.initQueryWrapper(baseGoods, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<BaseGoods> queryList = baseGoodsService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<BaseGoods> baseGoodsList = new ArrayList<BaseGoods>();
      if(oConvertUtils.isEmpty(selections)) {
          baseGoodsList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          baseGoodsList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<BaseGoods> pageList = baseGoodsList;
      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "物料资料(主)列表");
      mv.addObject(NormalExcelConstants.CLASS, BaseGoods.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("物料资料(主)数据", "导出人:"+sysUser.getRealname(), "物料资料(主)"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
    }
	 /**
	  * 导出excel
	  *
	  * @param request
	  * @param baseGoods
	  */
	 @RequestMapping(value = "/exportXlssup")
	 public ModelAndView exportXlssup(HttpServletRequest request, BaseGoods baseGoods) throws Exception {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BaseGoods> queryWrapper = QueryGenerator.initQueryWrapper(baseGoods, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 //Step.2 获取导出数据
		 List<BaseGoods> queryList = baseGoodsService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BaseGoods> baseGoodsList = new ArrayList<BaseGoods>();
		 if(oConvertUtils.isEmpty(selections)) {
			 baseGoodsList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 baseGoodsList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }
		 // Step.3 组装pageList
		 List<BaseGoods> pageList = baseGoodsList;
		 List<BaseGoodsSupplyImportPage> baseGoodssupList = new ArrayList<BaseGoodsSupplyImportPage>();
		 for (BaseGoods goods : pageList) {
			 List<BaseGoodsSupply> baseGoodsSupplyList = baseGoodsSupplyService.selectByMainId(goods.getMaterialCode());
			 for (BaseGoodsSupply baseGoodsSupply : baseGoodsSupplyList) {
				 BaseGoodsSupplyImportPage baseGoodsSupplyImportPage = new BaseGoodsSupplyImportPage();
				 MyBeanUtils.copyBeanNotNull2Bean(baseGoodsSupply,baseGoodsSupplyImportPage);
				 baseGoodssupList.add(baseGoodsSupplyImportPage);
			 }
		 }
		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "物料供应商信息列表");
		 mv.addObject(NormalExcelConstants.CLASS, BaseGoodsSupplyImportPage.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("物料供应商信息列表", "导出人:"+sysUser.getRealname(), "物料供应商信息列表"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, baseGoodssupList);
		 return mv;
	 }

	 /**
	  * 导出excel
	  *
	  * @param request
	  * @param baseGoodsTransportStor
	  */
	 @RequestMapping(value = "/exportXls1")
	 public ModelAndView exportXls(HttpServletRequest request, BaseGoodsTransportStor baseGoodsTransportStor) {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BaseGoodsTransportStor> queryWrapper = QueryGenerator.initQueryWrapper(baseGoodsTransportStor, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<BaseGoodsTransportStor> queryList = baseGoodsTransportStorService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BaseGoodsTransportStor> baseGoodsList = new ArrayList<BaseGoodsTransportStor>();
		 if(oConvertUtils.isEmpty(selections)) {
			 baseGoodsList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 baseGoodsList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<BaseGoodsTransportStor> pageList = baseGoodsList;
		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "物料运输列表");
		 mv.addObject(NormalExcelConstants.CLASS, BaseGoodsTransportStor.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("物料运输数据", "导出人:"+sysUser.getRealname(), "物料运输数据"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
		 return mv;
	 }


	 /**
	  * 导出excel
	  *
	  * @param request
	  * @param baseGoods
	  */
	 @RequestMapping(value = "/exportXls2")
	 public ModelAndView exportXls2(HttpServletRequest request, BaseGoods baseGoods) {
		 // Step.1 组装查询条件查询数据
		 QueryWrapper<BaseGoods> queryWrapper = QueryGenerator.initQueryWrapper(baseGoods, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 //Step.2 获取导出数据
		 List<BaseGoods> queryList = baseGoodsService.list(queryWrapper);
		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 List<BaseGoods> baseGoodsList = new ArrayList<BaseGoods>();
		 if(oConvertUtils.isEmpty(selections)) {
			 baseGoodsList = queryList;
		 }else {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 baseGoodsList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 }

		 // Step.3 组装pageList
		 List<BaseGoodsPage> pageList = new ArrayList<>();
      for (BaseGoods main : baseGoodsList) {
          BaseGoodsPage vo = new BaseGoodsPage();
          BeanUtils.copyProperties(main, vo);
//          List<BaseGoodsStor> baseGoodsStorList = baseGoodsStorService.selectByMainId(main.getId());
//          vo.setBaseGoodsStorList(baseGoodsStorList);
          List<BaseGoodsSupply> baseGoodsSupplyList = baseGoodsSupplyService.selectByMainId(main.getMaterialCode());
          vo.setBaseGoodsSupplyList(baseGoodsSupplyList);
//          List<BaseGoodsChangeUnit> baseGoodsChangeUnitList = baseGoodsChangeUnitService.selectByMainId(main.getId());
//          vo.setBaseGoodsChangeUnitList(baseGoodsChangeUnitList);
          List<BaseGoodsTransportStor> baseGoodsTransportStorList = baseGoodsTransportStorService.selectByMainId(main.getMaterialCode());
          vo.setBaseGoodsTransportStorList(baseGoodsTransportStorList);
          pageList.add(vo);
      }

		 // Step.4 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "物料资料(主)列表");
		 mv.addObject(NormalExcelConstants.CLASS, BaseGoodsPage.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("物料资料(主)数据", "导出人:"+sysUser.getRealname(), "物料资料(主)"));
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
              List<BaseGoodsPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseGoodsPage.class, params);
              for (BaseGoodsPage page : list) {
                  BaseGoods po = new BaseGoods();
                  BeanUtils.copyProperties(page, po);
                  baseGoodsService.saveMain(po, null,page.getBaseGoodsSupplyList(),null,page.getBaseGoodsTransportStorList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C064(04):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("C064(05):文件导入失败！");
    }

	 /**
	  * 通过excel导入数据
	  *
	  * @param request
	  * @param response
	  * @return
	  */
	 @RequestMapping(value = "/importExcelMain", method = RequestMethod.POST)
	 public Result<?> importExcelMain(HttpServletRequest request, HttpServletResponse response) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<BaseGoodsImportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseGoodsImportPage.class, params);
                 List<BaseGoods> newGoodsList = new ArrayList<>();
				 Map<String,String> map = new HashMap<>();
                 for (BaseGoodsImportPage page : list) {
					 String key = page.getMaterialCode();
					 if (map.containsKey(key)){
						 continue;
					 }
					 map.put(key,key);
		 			 BaseGoods one = baseGoodsService.getByGoodsNo(page.getMaterialCode());
					 if(one!=null){
						 MyBeanUtils.copyBeanNotNull2Bean(page, one);
						 baseGoodsService.updateById(one);
					 }else{
						 BaseGoods po = new BaseGoods();
						 BeanUtils.copyProperties(page, po);
                         newGoodsList.add(po);
					 }
				 }

                 baseGoodsService.saveBatch(newGoodsList);
				 return Result.OK("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C064(06):文件导入失败:%s",e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.OK("C064(07):文件导入失败！");
	 }
	 /**
	  * 通过excel导入数据
	  *
	  * @param request
	  * @param response
	  * @return
	  */
	 @RequestMapping(value = "/importExcelSup", method = RequestMethod.POST)
	 public Result<?> importExcelSup(HttpServletRequest request, HttpServletResponse response) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<BaseGoodsSupplyImportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseGoodsSupplyImportPage.class, params);
				 List<BaseGoodsSupply> list1 = new ArrayList<>();
				 Map<String,String> map = new HashMap<>();
				 for (BaseGoodsSupplyImportPage page : list) {
					 String key = page.getWarehouseCode()+page.getMaterialCode()+page.getSupplyNo();
					 if (map.containsKey(key)){
						 continue;
					 }
					 map.put(key,key);
					 BaseGoodsSupply one = baseGoodsSupplyService.getOne(new LambdaQueryWrapper<BaseGoodsSupply>()
						.eq(BaseGoodsSupply::getWarehouseCode, page.getWarehouseCode())
						.eq(BaseGoodsSupply::getMaterialCode, page.getMaterialCode())
						.eq(BaseGoodsSupply::getSupplyNo, page.getSupplyNo()));
					 if (one!=null){
	 					 MyBeanUtils.copyBeanNotNull2Bean(page, one);
						 baseGoodsSupplyService.updateById(one);
					 }else{
						 BaseGoodsSupply po = new BaseGoodsSupply();
						 BeanUtils.copyProperties(page, po);
						 list1.add(po);
					 }
				 }
				 baseGoodsSupplyService.saveBatch(list1);
				 return Result.OK("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C064(08):文件导入失败:%s",e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.OK("C064(09):文件导入失败！");
	 }

	 /**
	  * 通过excel导入数据
	  *
	  * @param request
	  * @param response
	  * @return
	  */
	 @RequestMapping(value = "/importExcelTrans", method = RequestMethod.POST)
	 public Result<?> importExcelTrans(HttpServletRequest request, HttpServletResponse response) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<BaseGoodsTransportStorImportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseGoodsTransportStorImportPage.class, params);
				 List<BaseGoodsTransportStor> list1 = new ArrayList<>();
				 Map<String,String> map = new HashMap<>();
				 for (BaseGoodsTransportStorImportPage page : list) {
					 String key = page.getWarehouseCode()+page.getMaterialCode()+page.getSupplyNo()+ page.getStorTypeNo();
					 if (map.containsKey(key)){
						 continue;
					 }
					 map.put(key,key);
					 BaseGoodsTransportStor one  =   baseGoodsTransportStorService.getOne(new LambdaQueryWrapper<BaseGoodsTransportStor>()
							.eq(BaseGoodsTransportStor::getWarehouseCode, page.getWarehouseCode())
							.eq(BaseGoodsTransportStor::getMaterialCode, page.getMaterialCode())
							.eq(BaseGoodsTransportStor::getSupplyNo, page.getSupplyNo())
							.eq(BaseGoodsTransportStor::getStorTypeNo, page.getStorTypeNo())) ;
					 if (one!=null){
						 MyBeanUtils.copyBeanNotNull2Bean(page, one);
						 baseGoodsTransportStorService.updateById(one);
					 }else{
						 BaseGoodsTransportStor po = new BaseGoodsTransportStor();
						 BeanUtils.copyProperties(page, po);
						 list1.add(po);
					 }
				 }
				 baseGoodsTransportStorService.saveBatch(list1);
				 return Result.OK("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("C064(10):文件导入失败:%s",e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.OK("C064(11):文件导入失败！");
	 }


}
