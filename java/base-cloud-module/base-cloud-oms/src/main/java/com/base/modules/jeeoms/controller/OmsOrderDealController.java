package com.base.modules.jeeoms.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.*;
import com.base.modules.jeeoms.fedexEntity.PlaceAnOrder;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.mapper.OmsBusiImMapper;
import com.base.modules.jeeoms.service.*;
import com.base.modules.jeeoms.service.impl.OmsOrderDealServiceImpl;
import com.base.modules.jeeoms.upsEntity.Fedexpickup;
import com.base.modules.jeeoms.upsEntity.OmsUpsRequest;
import com.base.modules.jeeoms.upsEntity.UpsAddressValidation;
import com.base.modules.jeeoms.util.ProductionOrTestUrl;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage;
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
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * @Description: 拆单合单
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
@Api(tags="拆单合单")
@RestController
@RequestMapping("/jeeoms/omsOrderDeal")
@Slf4j
public class OmsOrderDealController {
	@Autowired
	private IOmsOrderDealService omsOrderDealService;
	@Autowired
	private IOmsOrderDealDetailService omsOrderDealDetailService;
	@Autowired
	private IBaseUserConfService baseUserConfService;
	@Autowired
	private IOmsOrderDeliverLogService omsOrderDeliverLogService;
	@Autowired
	private IOmsGoodsService omsGoodsService;

	@Autowired
	private WmsFeign wmsFeign;

	@Autowired
	private IOmsExpressplatformAccountService omsExpressplatformAccountService;

	@Autowired
	private IOmsExpressfreightRuleService omsExpressfreightRuleService;

	@Autowired
	private UpsAddressValidation upsAddressValidation;

	@Autowired
	private OmsUpsRequest omsUpsRequest;
	@Autowired
	private Fedexpickup fedexpickup;

	@Autowired
	private OmsBusiImMapper omsBusiImMapper;

	@Autowired
	private OmsOrderDealServiceImpl omsOrderDealServiceImpl;
	/**
	 * 分页列表查询
	 *
	 * @param omsOrderDeal
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "拆单合单-分页列表查询")
	@ApiOperation(value="拆单合单-分页列表查询", notes="拆单合单-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsOrderDeal omsOrderDeal,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsOrderDeal> queryWrapper = QueryGenerator.initQueryWrapper(omsOrderDeal, req.getParameterMap());
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
		if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
			queryWrapper.in("oms_suply_code",dataisolation.getSupplyNos());
		}
		Page<OmsOrderDeal> page = new Page<OmsOrderDeal>(pageNo, pageSize);
		IPage<OmsOrderDeal> pageList = omsOrderDealService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsOrderDealPage
	 * @return
	 */
	@AutoLog(value = "拆单合单-添加")
	@ApiOperation(value="拆单合单-添加", notes="拆单合单-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsOrderDealPage omsOrderDealPage) {
		OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
		BeanUtils.copyProperties(omsOrderDealPage, omsOrderDeal);
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
		if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
			omsOrderDeal.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsOrderDealService.saveMain(omsOrderDeal, omsOrderDealPage.getOmsOrderDealDetailList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsOrderDealPage
	 * @return
	 */
	@AutoLog(value = "拆单合单-编辑")
	@ApiOperation(value="拆单合单-编辑", notes="拆单合单-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsOrderDealPage omsOrderDealPage) {
		OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
		BeanUtils.copyProperties(omsOrderDealPage, omsOrderDeal);
		OmsOrderDeal omsOrderDealEntity = omsOrderDealService.getById(omsOrderDeal.getId());
		if(omsOrderDealEntity==null) {
			return Result.error("C223(01):拆单合单-编辑,[id:%s]未找到对应数据",omsOrderDeal.getId());
		}
		omsOrderDealService.updateMain(omsOrderDeal, omsOrderDealPage.getOmsOrderDealDetailList());
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "拆单合单-通过id删除")
	@ApiOperation(value="拆单合单-通过id删除", notes="拆单合单-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsOrderDealService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "拆单合单-批量删除")
	@ApiOperation(value="拆单合单-批量删除", notes="拆单合单-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsOrderDealService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "拆单合单-通过id查询")
	@ApiOperation(value="拆单合单-通过id查询", notes="拆单合单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsOrderDeal omsOrderDeal = omsOrderDealService.getById(id);
		if(omsOrderDeal==null) {
			return Result.error("C223(02):拆单合单-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(omsOrderDeal);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "拆单合单主表通过主表ID查询")
	@ApiOperation(value="拆单合单主表主表ID查询", notes="拆单合单主表-通主表ID查询")
	@GetMapping(value = "/queryOmsOrderDealDetailByMainId")
	public Result<?> queryOmsOrderDealDetailListByMainId(@RequestParam(name="id",required=true) String id) {
		OmsOrderDeal omsOrderDeal = omsOrderDealService.getById(id);
		Assert.notNull(omsOrderDeal,"查无此数据");
		List<OmsOrderDealDetail> omsOrderDealDetailList = omsOrderDealDetailService.selectByMainId(omsOrderDeal.getOmsOrderCode());
		return Result.OK(omsOrderDealDetailList);
	}

	/**
	 * 导出excel
	 *
	 * @param request
	 * @param omsOrderDeal
	 */
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(HttpServletRequest request, OmsOrderDeal omsOrderDeal) {
		// Step.1 组装查询条件查询数据
		QueryWrapper<OmsOrderDeal> queryWrapper = QueryGenerator.initQueryWrapper(omsOrderDeal, request.getParameterMap());
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		//Step.2 获取导出数据
		List<OmsOrderDeal> queryList = omsOrderDealService.list(queryWrapper);
		// 过滤选中数据
		String selections = request.getParameter("selections");
		List<OmsOrderDeal> omsOrderDealList = new ArrayList<OmsOrderDeal>();
		if(oConvertUtils.isEmpty(selections)) {
			omsOrderDealList = queryList;
		}else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			omsOrderDealList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}

		// Step.3 组装pageList
		List<OmsOrderDealPage> pageList = new ArrayList<OmsOrderDealPage>();
		for (OmsOrderDeal main : omsOrderDealList) {
			OmsOrderDealPage vo = new OmsOrderDealPage();
			BeanUtils.copyProperties(main, vo);
			List<OmsOrderDealDetail> omsOrderDealDetailList = omsOrderDealDetailService.selectByMainId(main.getOmsOrderCode());
			vo.setOmsOrderDealDetailList(omsOrderDealDetailList);
			pageList.add(vo);
		}

		// Step.4 AutoPoi 导出Excel
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		mv.addObject(NormalExcelConstants.FILE_NAME, "拆单合单列表");
		mv.addObject(NormalExcelConstants.CLASS, OmsOrderDealPage.class);
		mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("拆单合单数据", "导出人:"+sysUser.getRealname(), "拆单合单"));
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
				List<OmsOrderDealPage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsOrderDealPage.class, params);
				for (OmsOrderDealPage page : list) {
					OmsOrderDeal po = new OmsOrderDeal();
					BeanUtils.copyProperties(page, po);
					omsOrderDealService.saveMain(po, page.getOmsOrderDealDetailList());
				}
				return Result.OK("文件导入成功！数据行数:" + list.size());
			} catch (Exception e) {
				log.error(e.getMessage(),e);
				return Result.error("C223(03):文件导入失败:%s",e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C223(04):文件导入失败！");
	}

	/**
	 *
	 * @param omsExpressAccount 快递平台账号
	 * @param omsExpressWeight 重量
	 * @param omsDealOrder 订单号
	 * @param homeDelivery 快递类型
	 * @param DimensionsLong 长
	 * @param DimensionsWide 宽
	 * @param DimensionsHigh 高
	 * @param DimensionUnit 长度单位
	 * @param weightUnit 重量单位
	 * @return
	 */
	@GetMapping(value = "/expressCalculation")
	public Result<?> expressCalculation(@RequestParam(name="omsExpressAccount",required=true) String omsExpressAccount,
										@RequestParam(name="omsExpressWeight",required=true) String omsExpressWeight,
										@RequestParam(name="omsDealOrder",required=true) String omsDealOrder,
										@RequestParam(name="homeDelivery",required=true) String  homeDelivery,
										@RequestParam(name="DimensionsLong",required=false) String  DimensionsLong,
										@RequestParam(name="DimensionsWide",required=false) String  DimensionsWide,
										@RequestParam(name="DimensionsHigh",required=false) String  DimensionsHigh,
										@RequestParam(name="DimensionUnit",required=true) String  DimensionUnit,
										@RequestParam(name="weightUnit",required=true) String  weightUnit
	) {
		//快递平台账号表
		List<OmsExpressplatformAccount> accounts = omsExpressplatformAccountService.lambdaQuery()
				.eq(OmsExpressplatformAccount::getOmsExpressAccount, omsExpressAccount).list();
		if(CollectionUtils.isEmpty(accounts)){
			return Result.error("C223(05):查无此账号");
		}
		// 查询订单信息
		List<OmsOrderDeal> omsOrderDealList = omsOrderDealService.lambdaQuery()
				.eq(OmsOrderDeal::getOmsOrderCode, omsDealOrder).list();
		if(CollectionUtils.isEmpty(omsOrderDealList)){
			return Result.error("C223(06):[omsDealOrder[omsDealOrder:%s]查无订单",omsDealOrder);
		}
		OmsOrderDeal omsOrderDeal = omsOrderDealList.get(0);
		OmsOrderDealPage omsOrderDealPage = new OmsOrderDealPage();
		BeanUtils.copyProperties(omsOrderDeal,omsOrderDealPage);
		// 查询订单子表
		List<OmsOrderDealDetail> omsOrderDealDetailList = omsOrderDealDetailService.selectByMainId(omsOrderDeal.getOmsOrderCode());
		omsOrderDealPage.setOmsOrderDealDetailList(omsOrderDealDetailList);
		OmsExpressplatformAccount one = accounts.get(0);
		String bigAmount = "0";
		if("UPS".equals(one.getOmsExpressCode())){ // UPS 获取预估价格
			// TOKEN接口
			String tokenUrl = ProductionOrTestUrl.ProductionOrTest("UPS", "UPS_TOKEN_URL");
			one.setOmsTokenUrl(tokenUrl);
			one.setOmsGrantType("client_credentials"); // 创建类型
			// 获取预估价格接口
			String upsLandedCostUrl = ProductionOrTestUrl.ProductionOrTest("UPS", "UPS_LANDED_COST");

			String transactionSrc = "testing";
			Result<?> result = upsAddressValidation.upsLandedCost(one, omsOrderDealPage, upsLandedCostUrl,transactionSrc);
			try {
				JSONObject parse = (JSONObject) JSONObject.parse(result.getResult().toString());
				System.out.println("报价：" + parse);
			}catch (Exception e){
				return Result.error("C223(07):获取报价失败");
			}
		}else if("Fedex".equals(one.getOmsExpressCode())){ // Fedex 获取预估价格
			try {
				PlaceAnOrder placeanorder = fedexpickup.FedexOrderFields(
						omsOrderDeal, // 订单信息
						homeDelivery,  // 空运or陆运
						one, 			// 快递账号信息
						DimensionsLong, // 包裹尺寸长
						DimensionsWide, // 包裹尺寸宽
						DimensionsHigh, // 包裹尺寸高
						DimensionUnit,   // 包裹尺寸单位
						omsExpressWeight, // 重量
						weightUnit // 重量单位
				);
				if(placeanorder == null){
					return Result.error("C223(08):仓库未查到");
				}
				String pickupUrl = ProductionOrTestUrl.ProductionOrTest("Fedex", "FEDEX_UTIL_RATE_SERVICE");
				JSONObject transfer = fedexpickup.RateWebService(pickupUrl,(JSONObject) JSONObject.toJSON(placeanorder));
				try{
					JSONArray ServiceOut = (JSONArray) transfer.get("ServiceOut");
					JSONObject o =(JSONObject) ServiceOut.get(0);
					JSONArray ratedShipmentDetails =(JSONArray) o.get("ratedShipmentDetails");
					JSONObject ratedShipmentDetailsList =(JSONObject) ratedShipmentDetails.get(0);
					JSONObject shipmentRateDetail =(JSONObject) ratedShipmentDetailsList.get("shipmentRateDetail");
					JSONObject totalNetCharge =(JSONObject)  shipmentRateDetail.get("totalNetCharge");
					BigDecimal amount =totalNetCharge.getBigDecimal("amount");
					String s = amount.toString();
					String currency =(String)  totalNetCharge.get("currency");
					bigAmount = s + " " + currency;
				}catch (Exception e){

				}

				System.out.println(transfer);
			}catch (Exception e){
				return Result.error("C223(09):预估报价获取失败");
			}
		}
		return Result.OK(bigAmount);
	}

	/**
	 * 本单重量
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "本单重量")
	@ApiOperation(value="本单重量", notes="本单重量")
	@GetMapping(value = "/weightofthisorder")
	public Result<?> weightofthisorder(@RequestParam(name="id",required=true) String id) {
		OmsOrderDeal orderDeal = omsOrderDealService.getById(id);
		List<OmsOrderDealDetail> omsOrderDealDetails = omsOrderDealDetailService.selectByMainId(orderDeal.getOmsOrderCode());
		Assert.notEmpty(omsOrderDealDetails,"查无此列表");
		BigDecimal muls = new BigDecimal(0);
		for (OmsOrderDealDetail dealDetail : omsOrderDealDetails) {
			String omsGoodsCode = dealDetail.getOmsGoodsCode();
			String omsBuyorderNumber = dealDetail.getOmsBuyorderNumber();
			List<OmsGoods> goodsList = omsGoodsService.lambdaQuery().eq(OmsGoods::getOmsGoodsCode, omsGoodsCode).list();
			Assert.notEmpty(goodsList,"查无此物料");
			OmsGoods omsGoods = goodsList.get(0);
			//毛重
			BigDecimal mul = new BigDecimal(0);
			String omsRoughWeight = omsGoods.getOmsRoughWeight();
			if (StringUtil.isNotEmpty(omsBuyorderNumber) && StringUtil.isNotEmpty(omsRoughWeight)){
				mul = NumberUtil.mul(omsBuyorderNumber, omsRoughWeight);
			}
			muls = NumberUtil.add(muls,mul);
		}
		return Result.OK(muls.toString());
	}


	/**
	 *
	 * @param id
	 * @param omsExpressAccount
	 * @param homeDelivery
	 * @param DimensionsLong
	 * @param DimensionsWide
	 * @param DimensionsHigh
	 * @param DimensionUnit
	 * @param omsExpressWeight
	 * @param weightUnit
	 * @return
	 */
	@GetMapping(value = "/addBusiOm")
	public Result<?> addBusiOm(@RequestParam(name="id",required=true) String id,
							   @RequestParam(name="omsExpressAccount",required=true) String omsExpressAccount,
							   @RequestParam(name="homeDelivery",required=false) String  homeDelivery,
							   @RequestParam(name="DimensionsLong",required=false) String  DimensionsLong,
							   @RequestParam(name="DimensionsWide",required=false) String  DimensionsWide,
							   @RequestParam(name="DimensionsHigh",required=false) String  DimensionsHigh,
							   @RequestParam(name="DimensionUnit",required=false) String  DimensionUnit,
							   @RequestParam(name="omsExpressWeight",required=false) String  omsExpressWeight,
							   @RequestParam(name="weightUnit",required=false) String  weightUnit
	) {
		// 查询快递账号信息
		LambdaQueryWrapper<OmsExpressplatformAccount> queryWrapper = new LambdaQueryWrapper();
		queryWrapper.eq(OmsExpressplatformAccount::getOmsExpressAccount,omsExpressAccount);
		OmsExpressplatformAccount one = omsExpressplatformAccountService.getOne(queryWrapper);
		// 查询订单信息
		OmsOrderDeal omsOrderDeal = omsOrderDealService.getById(id);

		Boolean aBoolean = false;
		if(one.getOmsExpressCode().equals("Fedex")){
				 if(omsOrderDeal.getOmsShipToZipCode() != null){
				 	// 地址验证
					 try {
						 String addressUrl = ProductionOrTestUrl.ProductionOrTest("Fedex", "FEDEX_UTIL_ADDRESS_VALIDATION");
						 JSONArray key2 = fedexpickup.addressFedex(omsOrderDeal.getOmsReceiverAddr(), omsOrderDeal.getOmsReceiverCity(), omsOrderDeal.getOmsReceiverProvince(), omsOrderDeal.getOmsShipToZipCode(), omsOrderDeal.getOmsReceiverCountry(), addressUrl, one);
						 Map<String,Object> map=new HashMap<>();
						 for (int i = 0; i < key2.size(); i++) {
							 JSONObject jsonObject = key2.getJSONObject(i);
							 map.put(jsonObject.get("name").toString(), jsonObject.get("value"));
						 }
						 if (map.get("StreetAddress") == null){
							 return Result.error("C223(10):地址验证错误");
						 }
					 }catch (Exception e) {
						 return Result.error("C223(11):地址接口发生错误");
					 }
					 //Fedex下单接口
					 try {
						 PlaceAnOrder placeanorder = fedexpickup.FedexOrderFields(omsOrderDeal, homeDelivery, one, DimensionsLong, DimensionsWide, DimensionsHigh, DimensionUnit, omsExpressWeight, weightUnit);
						 if(placeanorder == null){
							 return Result.error("C223(12):仓库未查到");
						 }
						 JSONObject transfer = null;
						 String pickupUrl = "";
						 if(homeDelivery.equals("Fedex Express")){
							 pickupUrl = ProductionOrTestUrl.ProductionOrTest("Fedex", "FEDEX_UTIL_AIR_LIFT");
						 }else{
							 pickupUrl = ProductionOrTestUrl.ProductionOrTest("Fedex", "FEDEX_UTIL_LAND_CARRIAGE");
						 }
						 // 调用下单
						 transfer = fedexpickup.transfer(pickupUrl,(JSONObject) JSONObject.toJSON(placeanorder));
						 if(transfer == null){
							 return Result.error("C223(13):下单失败");
						 }
						 aBoolean = fedexpickup.FedexOrderSuccess(transfer, omsOrderDeal, one,homeDelivery);
					 }catch (Exception e){
						 return Result.error("C223(14):下单失败");
					 }
				 }
		 }else if(one.getOmsExpressCode().equals("UPS")){
			// 地址验证接口
			String addressValidation = ProductionOrTestUrl.ProductionOrTest("UPS", "UPS_ADDRESS_VALIDATION");
			one.setOmsAddrUrl(addressValidation);
			// TOKEN接口
			String tokenUrl = ProductionOrTestUrl.ProductionOrTest("UPS", "UPS_TOKEN_URL");
			one.setOmsTokenUrl(tokenUrl);
			// 下单接口
			String freightShipments = ProductionOrTestUrl.ProductionOrTest("UPS", "UPS_FREIGHT_SHIPMENTS");
			one.setOmsPickupUrl(freightShipments + homeDelivery);
			one.setOmsGrantType("client_credentials"); // 创建类型

			 Result<?> result = upsAddressValidation.upsAddrAuth(
			 		 omsOrderDeal.getOmsReceiverAddr(),
					 omsOrderDeal.getOmsReceiverCity(),
					 omsOrderDeal.getOmsReceiverProvince(),
					 omsOrderDeal.getOmsShipToZipCode(),
					 omsOrderDeal.getOmsReceiverCountry(),
					 one,
					 omsOrderDeal
			 );
			 try {
				 JSONObject parse = (JSONObject) JSONObject.parse(result.getResult().toString());
				 if(parse.get("Candidate")==null || parse.get("Candidate")==""){
					 return Result.error("C223(15):地址错误");
				 }
				 //下单数据拼接
				 Map map = omsUpsRequest.upsCreatePickup(
				 		 one,
						 omsOrderDeal,
						 DimensionsLong, // 包裹尺寸长
						 DimensionsWide, // 包裹尺寸宽
						 DimensionsHigh, // 包裹尺寸高
						 DimensionUnit   // 包裹尺寸单位
				 );
				 Map freightShipResponse = (Map) map.get("FreightShipResponse"); //解析返回的数据
				 JSONObject ShipmentResults= (JSONObject) JSONObject.parse(freightShipResponse.get("ShipmentResults").toString());
				 aBoolean = omsUpsRequest.UPSOrderSuccess(ShipmentResults, omsOrderDeal, one, homeDelivery);
			 }catch (Exception e){
				 return Result.error("C223(16):地址错误");
			 }
		 }
		// aBoolean = false;
		if(aBoolean == false){
			return Result.error("C223(17):快递下单失败，请排查参数");
		}
		// 推送数据到wms
		Result<?> result1 = omsOrderDealService.PushWMS(id, one);
		if(result1.getCode() == 200){
			return Result.OK();
		}else {
			return Result.error("");
		}
	}


	/**
	 * TODO 生成订单发货记录(接口待对接)
	 * @param omsOrderCode    单号
	 * @param omsShipmentsStatus  状态
	 * @return
	 */
	@GetMapping(value = "/editomsOrderDeliverLog")
	public Result<?> editomsOrderDeliverLog(@RequestParam(name="omsOrderCode",required=true) String omsOrderCode,
											@RequestParam(name="omsShipmentsStatus",required=true) String omsShipmentsStatus) {
		List<OmsOrderDeal> omsOrderDeals = omsOrderDealService.lambdaQuery().eq(OmsOrderDeal::getOmsOrderCode, omsOrderCode).list();
		if (CollectionUtil.isEmpty(omsOrderDeals)){
			return Result.error("C223(18):生成订单发货记录,[omsOrderCode:%s]查无此单",omsOrderCode);
		}
		OmsOrderDeal omsOrderDeal = omsOrderDeals.get(0);
		OmsOrderDeliverLog deliverLog = new OmsOrderDeliverLog();
		//订单编号
		deliverLog.setOmsOrderCode(omsOrderDeal.getOmsOrderCode());
		//发货类型
		deliverLog.setOmsDeliverType("出库");
		//发货时间
		deliverLog.setOmsDeliverTime(omsOrderDeal.getOmsShipmentsTime());
		//发货人
		deliverLog.setOmsDeliverBy(omsOrderDeal.getOmsShipmentsPerson());
		//发货快递单号
		deliverLog.setOmsShipmentsTrackingNumber(omsOrderDeal.getOmsShipmentsTrackingNumber());
		//发货快递商
		deliverLog.setOmsShipmentsTrackingName(omsOrderDeal.getOmsShipmentsTrackingName());
		omsOrderDeliverLogService.save(deliverLog);
		//同步完成
		omsOrderDeal.setOmsShipmentsStatus(omsShipmentsStatus);
		omsOrderDealService.updateById(omsOrderDeal);
		return Result.OK(omsOrderDealService.updateById(omsOrderDeal));
	}

	/**
	 * TODO 快递更换修改
	 * @param
	 * @param
	 * @return
	 */
	@RequestMapping(value = "/editomsOrderDeliver", method = RequestMethod.POST)
	public Result<?> editomsOrderDeliverLog(@RequestBody OmsOrderDeal omsOrderDeal){
		omsOrderDealService.updateById(omsOrderDeal);
		return Result.OK("更改成功");
	}

	/**
	 * 同步wms形成出库信息 oms
	 * @return
	 */
	@GetMapping(value = "/addBusiOmlist")
	public Result<?> addBusiOm(@RequestParam(name="ids",required=true) String id,
							   @RequestParam(name="ids",required=true) String ids,
							   @RequestParam(name="omsExpressAccount",required=true) String omsExpressAccount,
							   @RequestParam(name="omsAreaCode",required=true) String omsAreaCode,
							   @RequestParam(name="omsReceiverAddr",required=false) String omsReceiverAddr,
							   @RequestParam(name="omsShipToZipCode",required=false) String omsShipToZipCode,
							   @RequestParam(name="omsShipToStateCode",required=false) String omsShipToStateCode,
							   @RequestParam(name="homeDelivery",required=false) String  homeDelivery,
							   @RequestParam(name="DimensionsLong",required=false) String  DimensionsLong,
							   @RequestParam(name="DimensionsWide",required=false) String  DimensionsWide,
							   @RequestParam(name="DimensionsHigh",required=false) String  DimensionsHigh,
							   @RequestParam(name="DimensionUnit",required=false) String  DimensionUnit,
							   @RequestParam(name="omsExpressWeight",required=false) String  omsExpressWeight,
							   @RequestParam(name="weightUnit",required=false) String  weightUnit

	) {
		String[] split = ids.split(",");
		LambdaQueryWrapper<OmsOrderDeal> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.in(OmsOrderDeal::getId,split);
		List<OmsOrderDeal> list = omsOrderDealService.list(queryWrapper);
		Result<?>  result = omsOrderDealServiceImpl.addBusiOms(id,
				omsExpressAccount,
				omsAreaCode,
				omsReceiverAddr,
				omsShipToZipCode,
				omsShipToStateCode,
				homeDelivery,
				list,
				DimensionsLong,
				DimensionsWide,
				DimensionsHigh,
				DimensionUnit,
				omsExpressWeight,
				weightUnit
		);

		return result;
	}







	@RequestMapping(value = "/test", method = RequestMethod.POST)
	public  int test() {
		ExecutorService executor = Executors.newFixedThreadPool(2);
		//计数器，初始为需要插入的数据集的条数
		CountDownLatch countDownLatch = new CountDownLatch(2);
		int i=0;
		//出现异常返回
		final int[] flag = {0};

		long startTime = System.currentTimeMillis();
		try{
			for(;i<2;i++) {
				int index = i;
				executor.execute(() -> {
					try{
						int i1 = omsBusiImMapper.insetTest();
					}catch (Exception e){
						//写入日志
						log.error("第"+index+"条出错  "+e.getMessage());
						//修改异常标志
						flag[0] = 1;
						throw new RuntimeException("第"+index+"条出错  ");
					}finally {
						//计数器减一
						countDownLatch.countDown();
					}
				});
			}
			//如果计数器不为0，就等待，这个如果计数不正确，主线程就会先执行，相当于数据还没有插完，就返回成功给前端.
			countDownLatch.await();
			long endTime = System.currentTimeMillis();
			System.out.println("程序运行时间：" + (double) (endTime - startTime) / 1000 + "s");
		}catch (Exception e){

		}finally {
			//关闭线程池
			executor.shutdown();
		}

		//判断是否异常
		if(flag[0] == 1)
			return 1;
		else
			return 0;
	}
	@RequestMapping(value = "/test2", method = RequestMethod.POST)
	public  Result<?> test2() {
		long startTime = System.currentTimeMillis();
		for(int i=0;i<10000;i++) {
			int i1 = omsBusiImMapper.insetTest();
		}
		long endTime = System.currentTimeMillis();
		System.out.println("程序运行时间：" + (double) (endTime - startTime) / 1000 + "s");
		return null;
	}
}
