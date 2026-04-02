package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.VHlGoodsGroup;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.base.service.impl.BaseSupplyServiceImpl;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.entity.BusiTaskYikuHis;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.impl.BusiOmServiceImpl;
import com.base.modules.wms.util.WmsCheckUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

 /**
 * @Description: 历史任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="历史任务-入库")
@RestController
@RequestMapping("/busi/busiTaskImHis")
@Slf4j
public class BusiTaskImHisController extends BaseController<BusiTaskImHis, IBusiTaskImHisService> {
	@Autowired
	private IBusiTaskImHisService busiTaskImHisService;
	 @Autowired
	 private ISysDictService sysDictService;

	 @Autowired
	 private BusiOmServiceImpl busiOmService;

	 @Autowired
	 private BaseSupplyServiceImpl baseSupplyService;

	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsCheckUtil wmsCheckUtil;

	 @Autowired
	 private IBaseGoodsService baseGoodsService;
	/**
	 * 分页列表查询
	 *
	 * @param busiTaskImHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "历史任务-入库-分页列表查询")
	@ApiOperation(value="历史任务-入库-分页列表查询", notes="历史任务-入库-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent="wms/repo/ReportTotalList")
	public Result<?> queryPageList(BusiTaskImHis busiTaskImHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		LoginUser login =(LoginUser) SecurityUtils.getSubject().getPrincipal();
		BusiTaskYikuHis busiTaskYikuHis1 = new BusiTaskYikuHis();
		BeanUtils.copyProperties(busiTaskImHis,busiTaskYikuHis1);
		busiTaskImHis.setDealStatus("");
		QueryWrapper<BusiTaskImHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskImHis, req.getParameterMap());
		Page<BusiTaskImHis> page = new Page<BusiTaskImHis>(pageNo, pageSize);
		if ("1".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.ne("deal_status", "");
			queryWrapper.isNotNull("deal_status");
 		}else if("0".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.and(q -> {
				q.eq("deal_status", "").or().isNull("deal_status");
			});
			List<DictModel> taskTypeByruleNO = sysDictService.getDictItems("taskTypeByruleNO");
			List<String> tasktype =  new ArrayList<>();
			for (DictModel dictModel : taskTypeByruleNO) {
				tasktype.add(dictModel.getText());
			}
			queryWrapper.in("task_type", tasktype);
		}
		//数据隔离 一对多  多供应商-多仓库
		if (StringUtil.isNotEmpty(login.getWarehouseCodes())){
			queryWrapper.in("warehouse_code",login.getWarehouseCodes().split(","));
		}
		if (StringUtil.isNotEmpty(login.getSupplierCodes()) &&!wmsCheckUtil.getProdLw() ){
			queryWrapper.in("supplier_code", login.getSupplierCodes().split(","));
		}
//		IPage<BusiTaskImHis> pageList = busiTaskImHisService.page(page, queryWrapper);
		IPage<BusiTaskImHis> pageList = busiTaskImHisService.pageNolock(page, queryWrapper);
		List<BusiTaskImHis> records = pageList.getRecords();
		for (BusiTaskImHis item : records) {
			LambdaQueryWrapper<BusiOm> busiOmLambdaQueryWrapper = new LambdaQueryWrapper<>();

			if (StringUtil.isNotEmpty(item.getLinkNo()) && item.getLinkType().equals("HQZY")){
				BusiOm one = busiOmService.getOne(busiOmLambdaQueryWrapper.eq(BusiOm::getOmNo, item.getLinkNo()));
				if(!Objects.isNull(one)){
					LambdaQueryWrapper<BaseSupply> baseSupplyLambdaQueryWrapper = new LambdaQueryWrapper<>();
					if(StringUtil.isNotEmpty(one.getNeedDept())){
						BaseSupply one1 = baseSupplyService.getOne(baseSupplyLambdaQueryWrapper.eq(BaseSupply::getSupplyNo, one.getNeedDept()));
						item.setHuozhu(one1.getSupplyZhName());
					}
				}
			}
		}

		return Result.OK(pageList);
	}
	/**
	 * 分页列表查询
	 *
	 * @param busiTaskImHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "历史任务-入库-分页列表查询")
	@ApiOperation(value="历史任务-入库-分页列表查询", notes="历史任务-入库-分页列表查询")
	@GetMapping(value = "/list1")
	public Result<?> queryPageList1(BusiTaskImHis busiTaskImHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		String attr2 = busiTaskImHis.getAttr2();
		String attr3 = busiTaskImHis.getAttr3();
		busiTaskImHis.setAttr2(null);
		busiTaskImHis.setAttr3(null);
		QueryWrapper<BusiTaskImHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskImHis, req.getParameterMap());
		if (StringUtils.isNotBlank(attr2)) {
			queryWrapper.gt("create_time",attr2+" 23:59:59");
		}
		if (StringUtils.isNotBlank(attr3)) {
			queryWrapper.le("create_time",attr3+" 23:59:59");
		}
		Page<BusiTaskImHis> page = new Page<BusiTaskImHis>(pageNo, pageSize);
		page = busiTaskImHisService.page(page, queryWrapper);
		return Result.OK(page);
	}


	 /**
	  * 分页列表查询
	  *
	  * @param busiTaskImHis
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "历史任务-入库-分页列表查询")
	 @ApiOperation(value="历史任务-入库-分页列表查询", notes="历史任务-入库-分页列表查询")
	 @GetMapping(value = "/getListJoinIm")
	 public Result<?> getListJoinIm(BusiTaskImHis busiTaskImHis,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 Page<BusiTaskImHis> page = new Page<BusiTaskImHis>(pageNo, pageSize);
		 IPage<BusiTaskImHis> pageList = busiTaskImHisService.getListJoinIm(page,busiTaskImHis);
		 return Result.OK(pageList);
	 }


	 /**
	  * 分页列表查询
	  *
	  * @param busiTaskImHis
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "历史任务-入库-分页列表查询")
	 @ApiOperation(value="历史任务-入库-分页列表查询", notes="历史任务-入库-分页列表查询")
	 @GetMapping(value = "/getListJoinOm")
	 public Result<?> getListJoinOm(BusiTaskImHis busiTaskImHis,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 Page<BusiTaskImHis> page = new Page<BusiTaskImHis>(pageNo, pageSize);
		 IPage<BusiTaskImHis> pageList = busiTaskImHisService.getListJoinOm(page,busiTaskImHis);
		 return Result.OK(pageList);
	 }
	 /**
	  * 分页列表查询
	  *
	  * @param busiTaskImHis
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "历史任务-入库-分页列表查询")
	 @ApiOperation(value="历史任务-入库-分页列表查询", notes="历史任务-入库-分页列表查询")
	 @GetMapping(value = "/listPage")
	 public Result<?> listPage(BusiTaskImHis busiTaskImHis,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 QueryWrapper<BusiTaskImHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskImHis, req.getParameterMap());
		 if (wmsCheckUtil.getProdHL()){
			 queryWrapper.lambda().isNotNull(BusiTaskImHis::getTarStorage);
			 queryWrapper.lambda().gt(BusiTaskImHis::getTaskNum,0);
			 queryWrapper.lambda().gt(BusiTaskImHis::getCompleteNum,0);
		 }else {
		 	queryWrapper.ne("SOURCE_TYPE","zw");
		 }
//		 queryWrapper.notIn("fx_flag","2","4","9","blpthck");
		 Page<BusiTaskImHis> page = new Page<BusiTaskImHis>(pageNo, pageSize);
		 IPage<BusiTaskImHis> pageList = busiTaskImHisService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }


	 /**
	  * 分页列表查询
	  *
	  * @param busiTaskImHis
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "历史任务-入库-分页列表查询")
	 @ApiOperation(value="历史任务-入库-分页列表查询", notes="历史任务-入库-分页列表查询")
	 @GetMapping(value = "/listPage1")
	 public Result<?> listPage1(BusiTaskImHis busiTaskImHis,
							   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
							   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
							   HttpServletRequest req) {
		 QueryWrapper<BusiTaskImHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskImHis, req.getParameterMap());
		 if (wmsCheckUtil.getProdHL()){
			 queryWrapper.lambda().isNotNull(BusiTaskImHis::getTarStorage);
			 queryWrapper.lambda().gt(BusiTaskImHis::getTaskNum,0);
			 queryWrapper.lambda().gt(BusiTaskImHis::getCompleteNum,0);
		 }else {
			 queryWrapper.ne("SOURCE_TYPE","zw");
		 }
//		 queryWrapper.notIn("fx_flag","2","4","9","blpthck");
		 Page<BusiTaskImHis> page = new Page<BusiTaskImHis>(pageNo, pageSize);
		 IPage<BusiTaskImHis> pageList = busiTaskImHisService.page(page, queryWrapper);
		 if (wmsCheckUtil.getProdHL()){
			 for (BusiTaskImHis record : pageList.getRecords()) {
				 BaseGoods goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, record.getMaterialCode()).one();
				 if (goods.getMaterialCode().equals("KTP001")) {
					 continue;
				 }
				 //条数(STOCK_NUM)*条支比例(T_SIZE)/件支比例(J_SIZE)=件数
				 //条数
				 BigDecimal stockNum = record.getCompleteNum();
				 //条支比例
				 BigDecimal tSize = new BigDecimal(goods.getTSize());
				 //件支比例
				 BigDecimal jSize = new BigDecimal(goods.getJSize());
				 //万支支比例
				 BigDecimal wSize = new BigDecimal(goods.getWSize());
				 //件数
				 BigDecimal divide = stockNum.multiply(tSize).divide(jSize, 3, RoundingMode.DOWN);
				 record.setJStockNum(divide);

				 //条数*条支比例/万支支比例=万支数
				 BigDecimal wStockNum = stockNum.multiply(tSize).divide(wSize, 3, RoundingMode.DOWN);
				 record.setWStockNum(wStockNum);
			 }
		 }
		 return Result.OK(pageList);
	 }

	/**
	 *   添加
	 *
	 * @param busiTaskImHis
	 * @return
	 */
	@AutoLog(value = "历史任务-入库-添加")
	@ApiOperation(value="历史任务-入库-添加", notes="历史任务-入库-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskImHis busiTaskImHis) {
		busiTaskImHisService.save(busiTaskImHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskImHis
	 * @return
	 */
	@AutoLog(value = "历史任务-入库-编辑")
	@ApiOperation(value="历史任务-入库-编辑", notes="历史任务-入库-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskImHis busiTaskImHis) {
		busiTaskImHisService.updateById(busiTaskImHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-入库-通过id删除")
	@ApiOperation(value="历史任务-入库-通过id删除", notes="历史任务-入库-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskImHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "历史任务-入库-批量删除")
	@ApiOperation(value="历史任务-入库-批量删除", notes="历史任务-入库-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskImHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-入库-通过id查询")
	@ApiOperation(value="历史任务-入库-通过id查询", notes="历史任务-入库-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskImHis busiTaskImHis = busiTaskImHisService.getById(id);
		if(busiTaskImHis==null) {
			return Result.error("C119(01):历史任务-入库-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskImHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskImHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskImHis busiTaskImHis) {

		BusiTaskYikuHis busiTaskYikuHis1 = new BusiTaskYikuHis();
		BeanUtils.copyProperties(busiTaskImHis,busiTaskYikuHis1);
		busiTaskImHis.setDealStatus("");
		String  taskType = "all";
		if(StringUtil.isNotEmpty(busiTaskImHis.getTaskType())){
			taskType = "all"+busiTaskImHis.getTaskType();
		}
		// Step.1 组装查询条件查询数据
		QueryWrapper<BusiTaskImHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskImHis, request.getParameterMap());
		if ("1".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.ne("deal_status", "");
			queryWrapper.isNotNull("deal_status");
		}else if("0".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.and(q -> {
				q.eq("deal_status", "").or().isNull("deal_status");
			});
			List<DictModel> taskTypeByruleNO = sysDictService.getDictItems("taskTypeByruleNO");
			List<String> tasktype =  new ArrayList<>();
			for (DictModel dictModel : taskTypeByruleNO) {
				tasktype.add(dictModel.getText());
			}
			queryWrapper.in("task_type", tasktype);
		}

		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		//Step.2 获取导出数据
		List<BusiTaskImHis> queryList = busiTaskImHisService.listNolock(queryWrapper);
		// 过滤选中数据
		String selections = request.getParameter("selections");
		List<BusiTaskImHis> busiTaskImHisList = new ArrayList<BusiTaskImHis>();
		if (oConvertUtils.isEmpty(selections)) {
			busiTaskImHisList = queryList;
		} else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			busiTaskImHisList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}
		// Step.4 AutoPoi 导出Excel
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		ExportParams exportParams =new ExportParams("历史任务", "导出人:" + sysUser.getRealname(), "历史任务-"+taskType);
		exportParams.setType(ExcelType.XSSF);
		mv.addObject(NormalExcelConstants.FILE_NAME, "历史任务");
		mv.addObject(NormalExcelConstants.CLASS, BusiTaskImHis.class);
		mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		mv.addObject(NormalExcelConstants.DATA_LIST, busiTaskImHisList);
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
        return super.importExcel(request, response, BusiTaskImHis.class);
    }

}
