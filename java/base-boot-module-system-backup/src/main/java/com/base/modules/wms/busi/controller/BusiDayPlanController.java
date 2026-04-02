package com.base.modules.wms.busi.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.wms.busi.entity.BusiDayPlan;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.service.IBusiDayPlanService;
import com.base.modules.wms.busi.service.IBusiPlanService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskYikuService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.service.IConfWaveService;
import com.base.modules.wms.importpage.BusiDayPlanImportPage;
import com.base.modules.wms.util.DateUtil;
import com.base.modules.wms.util.MyBeanUtils;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsGenerateTaskUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 日计划
 * @Author: base-boot
 * @Date:   2022-04-26
 * @Version: V1.0
 */
@Api(tags="日计划")
@RestController
@RequestMapping("/busi/busiDayPlan")
@Slf4j
public class BusiDayPlanController extends BaseController<BusiDayPlan, IBusiDayPlanService> {
	@Autowired
	private IBusiDayPlanService busiDayPlanService;
	 @Autowired
	 private IBusiPlanService busiPlanService;
	 @Autowired
	 private WmsGenerateTaskUtil wmsGenerateTaskUtil;
	 @Autowired
	 private WmsGenerateCodeUtil generateCodeUtil;
	 @Autowired
	 private IConfWaveService confWaveService;
	 @Autowired
	 private IBusiStockWvService stockWvService;

	 @Autowired
	 private IBusiTaskYikuService busiTaskYikuService;

	 @Autowired
	 private IBusiStockService busiStockService;

	 @Autowired
	 private RedisUtil redisUtil;

	/**
	 * 分页列表查询
	 *
	 * @param busiDayPlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "日计划-分页列表查询")
	@ApiOperation(value="日计划-分页列表查询", notes="日计划-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent="wms/busi/BusiDayPlanList")
	public Result<?> queryPageList(BusiDayPlan busiDayPlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		String status = busiDayPlan.getStatus();
		if(TASK_DAYPLAN_STATUS_BFQX.equals(status)){
			busiDayPlan.setStatus(null);
		}
		QueryWrapper<BusiDayPlan> queryWrapper = QueryGenerator.initQueryWrapper(busiDayPlan, req.getParameterMap());

		if (TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
			queryWrapper.apply(" clear_Num*-1 > 0 AND num > 0 ");
		}
		Page<BusiDayPlan> page = new Page<BusiDayPlan>(pageNo, pageSize);
		IPage<BusiDayPlan> pageList = busiDayPlanService.page(page, queryWrapper);
		return Result.OK(pageList);
	}


	/**
	 * 分页列表查询
	 *
	 * @param busiDayPlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "日计划-分页列表查询")
	@ApiOperation(value="日计划-分页列表查询", notes="日计划-分页列表查询")
	@GetMapping(value = "/list1")
	@PermissionData(pageComponent="wms/busi/BusiDayPlanList")
	public Result<?> list1(BusiDayPlan busiDayPlan,
						   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
//						   @RequestParam(name="barCode")   barCode,
						   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
						   @RequestParam(name="jsonObject") String jsonObject,
						   HttpServletRequest req) {
		net.sf.json.JSONObject jsonObject2 = net.sf.json.JSONObject.fromObject(jsonObject);
		String status = busiDayPlan.getStatus();
		String sql = "";
		JSONObject jsonObject1 = new JSONObject();
		for (Object key : jsonObject2.keySet()) {
			if (jsonObject2.get(key) != null) {
				jsonObject1.put((String) key, jsonObject2.get(key));
			}
		}
		for (String key : jsonObject1.keySet()) {
			if(StringUtil.isEmpty(sql)){
				sql +="json_bdt LIKE"+"'%"+jsonObject1.getString(key)+"%'";
			}else {
				sql += " AND "+"json_bdt LIKE"+"'%"+jsonObject1.getString(key)+"%'";
			}
		}
		if(TASK_DAYPLAN_STATUS_BFQX.equals(status)){
			busiDayPlan.setStatus(null);
		}
		QueryWrapper<BusiDayPlan> queryWrapper = QueryGenerator.initQueryWrapper(busiDayPlan, req.getParameterMap());

		if (TASK_DAYPLAN_STATUS_BFQX.equals(status)) {
			queryWrapper.apply(" clear_Num*-1 > 0 AND clear_Num*-1 < num ");
		}
		if(StringUtil.isNotEmpty(sql)){
			queryWrapper.apply("("+ sql + ")");
		}

		queryWrapper.groupBy("oms_orderid");
		Page<BusiDayPlan> page = new Page<BusiDayPlan>(pageNo, pageSize);
		IPage<BusiDayPlan> pageList = busiDayPlanService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 日计划
	  *
	  * @return
	  */
	 @AutoLog(value = "日计划-统计")
	 @ApiOperation(value="日计划-统计", notes="日计划-统计")
	 @GetMapping(value = "/getStatusTotal")
	 @PermissionData(pageComponent="wms/busi/BusiDayPlanList")
	 public Result<?> getStatusTotal() {
		 String auth = QueryGenerator.installAuthJdbc();
		 System.out.println("auth***"+auth);
		 Map<String,String> map = busiDayPlanService.getStatusTotal(auth);
		 if (map == null) {
			 map = new HashMap<>();
			 map.put("wsc","0");
			 map.put(TASK_STATUS_WWC,"0");
			 map.put(TASK_STATUS_YWC,"0");
			 map.put(TASK_STATUS_BFQX,"0");
			 map.put(TASK_STATUS_YQX,"0");
		 }
		 return Result.OK(map);
	 }

	/**
	 * 日计划
	 *
	 * @return
	 */
	@AutoLog(value = "日计划-统计")
	@ApiOperation(value="日计划-统计", notes="日计划-统计")
	@GetMapping(value = "/getStatusTotal2")
	public Result<?> getStatusTotal2() {
		String auth = QueryGenerator.installAuthJdbc();
		System.out.println("auth***"+auth);
		Map<String,String> map = busiDayPlanService.getStatusTotal2(auth);
		if (map == null) {
			map = new HashMap<>();
			map.put("wsc","0");
			map.put(TASK_STATUS_WWC,"0");
			map.put(TASK_STATUS_YWC,"0");
			map.put(TASK_STATUS_BFQX,"0");
			map.put(TASK_STATUS_YQX,"0");
		}
		return Result.OK(map);
	}

	/**
	 *   添加
	 *
	 * @param busiDayPlan
	 * @return
	 */
	@AutoLog(value = "日计划-添加")
	@ApiOperation(value="日计划-添加", notes="日计划-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiDayPlan busiDayPlan) {
		String planType = busiDayPlan.getPlanType();

		Date arriDate = busiDayPlan.getArriDate();
		String tqzbDate = busiDayPlan.getTqzbDate();
		if (arriDate == null || StringUtils.isBlank(tqzbDate)){
			throw new JeecgBootException("提前准备时间不能为空");
		}
		/*if(StringUtils.isNotEmpty(busiDayPlan.getExpressNo()) && StringUtils.isEmpty(busiDayPlan.getPlanId())){
			busiDayPlan.setPlanId(busiDayPlan.getExpressNo());
		}
		if(StringUtils.isNotEmpty(busiDayPlan.getPlanId()) && StringUtils.isEmpty(busiDayPlan.getExpressNo())){
			busiDayPlan.setExpressNo(busiDayPlan.getPlanId());
		}*/

		Date faliaoDate = DateUtil.addHours(arriDate, new BigDecimal(tqzbDate).negate().intValue());
		busiDayPlan.setFaliaoDate(faliaoDate);

		busiDayPlan.setPlanType(BUSI_DEFAULT_STATUS_1);
		busiDayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
		busiDayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
		busiDayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_0);
		busiDayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_0);
		busiDayPlan.setIsRefuse(BUSI_DEFAULT_STATUS_0);
		if(StringUtils.isNotEmpty(busiDayPlan.getPlanId())){
			busiDayPlan.setOmsOrderid(busiDayPlan.getPlanId());
		}
		// 临时计划单独生成发料
		if (BUSI_DEFAULT_STATUS_2.equals(planType)){
			busiDayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
			Map<String,List<BusiDayPlan>> map = new HashMap<>();
			List<BusiDayPlan> list = new ArrayList<>();
			list.add(busiDayPlan);
			map.put("",list);
			wmsGenerateTaskUtil.generateOm(map,"ck");
			busiDayPlan.setStatus(TASK_DAYPLAN_STATUS_WWC);
			busiDayPlanService.save(busiDayPlan);
			return Result.OK("临时计划生成发料！");
		}
		busiDayPlan.setPlanId(generateCodeUtil.generateCode(TABLE_NAME_BUSI_DAY_PLAN,CODE_TYPE_PLANID));
		busiDayPlanService.save(busiDayPlan);
		return Result.OK("添加成功！");
	}


	 /**
	  *   添加
	  *
	  * @return
	  */
	 @AutoLog(value = "日计划-添加")
	 @ApiOperation(value="日计划-添加", notes="日计划-添加")
	 @GetMapping(value = "/generateTask")
	 public Result<?> generateTask(@RequestParam("id") String id) {
		 BusiDayPlan busiDayPlan = busiDayPlanService.getById(id);
		 // 临时计划单独生成发料
		 if (BUSI_DEFAULT_STATUS_2.equals(busiDayPlan.getPlanType())){
			 if (BUSI_DEFAULT_STATUS_0.equals(busiDayPlan.getIsGenerate())){
				 busiDayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
				 Map<String,List<BusiDayPlan>> map = new HashMap<>();
				 List<BusiDayPlan> list = new ArrayList<>();
				 list.add(busiDayPlan);
				 map.put("",list);
				 wmsGenerateTaskUtil.generateOm(map,"ck");
			 }else{
				 return Result.error("C091(01):日计划-添加,计划已生成！");
			 }
		 }else{
			 return Result.error("C091(02):日计划-添加,正常计划不可生成！");
		 }
		 return Result.OK("添加成功！");
	 }
	 /**
	  *   合并生成出库发料
	  *
	  * @param busiDayPlan
	  * @return
	  */
	 @AutoLog(value = "日计划-合并生成出库发料")
	 @ApiOperation(value="日计划-合并生成出库发料", notes="日计划-合并生成出库发料")
	 @GetMapping(value = "/generateOm")
	 public Result<?> generateOm(HttpServletRequest request, BusiDayPlan busiDayPlan,@RequestParam(name = "bcid",required = false) String bcid) {
		 busiDayPlanService.generateOmByDayPlan(request, busiDayPlan,bcid);
		 return Result.OK();
	 }
	/**
	 *   合并生成出库发料
	 *
	 * @param busiDayPlan
	 * @return
	 */
	@AutoLog(value = "日计划-合并生成出库发料")
	@ApiOperation(value="日计划-合并生成出库发料", notes="日计划-合并生成出库发料")
	@PostMapping(value = "/generateOm1")
	public Result<?> generateOm1(@RequestBody BusiDayPlan busiDayPlan,
								  HttpServletRequest request) {
		if (StringUtils.isBlank(busiDayPlan.getId())){
			return Result.error("C091(03):日计划-合并生成出库发料,请先选中！");
		}
		busiDayPlanService.generateOmByDayPlan(request, busiDayPlan,null);
		return Result.OK();
	}

	/**
	 *   合并生成出库发料
	 *
	 * @param busiDayPlan
	 * @return
	 */
	@AutoLog(value = "日计划-合并生成出库发料")
	@ApiOperation(value="日计划-合并生成出库发料", notes="日计划-合并生成出库发料")
	@GetMapping(value = "/generateOm2")
	public Result<?> generateOm2(HttpServletRequest request, BusiDayPlan busiDayPlan,@RequestParam(name = "bcid",required = false) String bcid) {
		busiDayPlanService.generateOmByDayPlan2(request, busiDayPlan,bcid);
		return Result.OK();
	}

	 /**
	  *   合并生成出库发料
	  *
	  * @return
	  */
	 @AutoLog(value = "日计划-合并生成出库发料")
	 @ApiOperation(value="日计划-合并生成出库发料", notes="日计划-合并生成出库发料")
	 @GetMapping(value = "/generateOmByPc")
	 public Result<?> generateOmByPc(HttpServletRequest request,
									 @RequestParam(name = "id") String id,
									 @RequestParam(name = "imBatchNo") String imBatchNo) {
		 BusiDayPlan dayPlan = busiDayPlanService.getById(id);
		 if (dayPlan == null){
			 return Result.error("C091(04):日计划-合并生成出库发料,[id:%s]未找到对应数据",id);
		 }

		 if (BUSI_DEFAULT_STATUS_1.equals(dayPlan.getIsGenerate())   ){
			 return Result.error("C091(05):日计划-合并生成出库发料,[id:%s]当前日计划已生成",id);
		 }
		 dayPlan.setNoo(imBatchNo);
		 busiDayPlanService.updateById(dayPlan);
		 return Result.OK("指定批次成功，请手工点击合并生成出库单");
	 }
	 /**
	  * 取消计划方法
	  * @param id 计划id
	  * @param cancelNum 取消数量
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "计划管理-取消计划")
	 @ApiOperation(value="计划管理-取消计划", notes="计划管理-取消计划")
	 @GetMapping(value = "/cancelPlan")
	 public Result<?> cancelPlan(@RequestParam(name="id") String id,
								 @RequestParam(name="cancelNum") Integer cancelNum,
								 HttpServletRequest req) {
		 BusiDayPlan dayPlan = busiDayPlanService.getById(id);
//		 if ("1".equals(dayPlan.getIsEndPlan())){
//			 return Result.error("当前计划已终止");
//		 }
		 Integer num = dayPlan.getNum();
		 if (num + cancelNum >= 0){
			 if (BUSI_DEFAULT_STATUS_1.equals(dayPlan.getIsGenerate())) {
				 busiDayPlanService.cancelPlan(id, cancelNum);
			 }else{
				 dayPlan.setClearNum(cancelNum);
				 if (num + cancelNum == 0){
					 dayPlan.setNum(num + cancelNum);
					 dayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_1);
					 dayPlan.setStatus(TASK_DAYPLAN_STATUS_YQX);
				 }else{
					 dayPlan.setNum(num + cancelNum);
				 }
				 busiDayPlanService.updateById(dayPlan);
			 }
		 }else{
			 return Result.error("C091(06):计划管理-取消计划,取消数量不能大于计划数量");
		 }
		 return Result.OK();
	 }
	 /**
	  * 取消计划方法
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "计划管理-取消计划")
	 @ApiOperation(value="计划管理-取消计划", notes="计划管理-取消计划")
	 @PostMapping(value = "/cancelPlans")
	 public Result<?> cancelPlans(@RequestBody BusiDayPlan busiDayPlan,
								 HttpServletRequest req) {
		 String ids = busiDayPlan.getId();
		 if (StringUtils.isBlank(ids)){
			 return Result.error("C091(07):计划管理-取消计划,请选择数据");
		 }
		 String key = "WMS:QXRJH";
		 if (redisUtil.hasKey(key)){
			 return Result.error("C091(08):计划管理-取消计划,任务取消中请等待");
		 }else{
			 redisUtil.set(key,"1",60*60*2);
		 }

		 try {
			 String[] split = ids.split(",");
			 for (String id : split) {
				 BusiDayPlan dayPlan = busiDayPlanService.getById(id);
				 Integer num = dayPlan.getNum();
				 BigDecimal num1 = new BigDecimal(dayPlan.getNum());
				 Integer cancelNum = num1.negate().intValue();
				 if (num + cancelNum >= 0){
					 if (BUSI_DEFAULT_STATUS_1.equals(dayPlan.getIsGenerate())) {
						 busiDayPlanService.cancelPlan(id, cancelNum);
					 }else{
						 dayPlan.setClearNum(cancelNum);
						 if (num + cancelNum == 0){
							 dayPlan.setNum(num + cancelNum);
							 dayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_1);
							 dayPlan.setStatus(TASK_DAYPLAN_STATUS_YQX);
						 }else{
							 dayPlan.setNum(num + cancelNum);
						 }
						 busiDayPlanService.updateById(dayPlan);
					 }
				 }
			 }
		 } catch (Exception e) {
			 throw new RuntimeException(e);
		 }finally {
			 redisUtil.del(key);
		 }
		 return Result.OK();
	 }


	/**
	 * bdt取消计划方法
	 * @param omsOrderid oms订单号
	 * @param req
	 * @return
	 */
	@AutoLog(value = "bdt计划管理-取消计划")
	@ApiOperation(value="bdt计划管理-取消计划", notes="bdt计划管理-取消计划")
	@GetMapping(value = "/bdtcancelPlan")
	public Result<?> bdtcancelPlan(
								@RequestParam(name="omsOrderid") Integer omsOrderid,
								HttpServletRequest req) {
		LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
		qw.eq(BusiDayPlan::getOmsOrderid,omsOrderid);
		BusiDayPlan dayPlan = busiDayPlanService.getOne(qw);
		//计划数量
		Integer cancelNum = dayPlan.getNum();

//		 if ("1".equals(dayPlan.getIsEndPlan())){
//			 return Result.error("当前计划已终止");
//		 }
		Integer num = dayPlan.getNum();
		if (num + cancelNum >= 0){
			if (BUSI_DEFAULT_STATUS_1.equals(dayPlan.getIsGenerate())) {
				busiDayPlanService.cancelPlan(dayPlan.getId(), cancelNum);
			}else{
				dayPlan.setClearNum(cancelNum);
				if (num + cancelNum == 0){
					dayPlan.setNum(num + cancelNum);
					dayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_1);
					dayPlan.setStatus(TASK_DAYPLAN_STATUS_YQX);
				}else{
					dayPlan.setNum(num + cancelNum);
				}
				busiDayPlanService.updateById(dayPlan);
			}
		}else{
			return Result.error("C091(09):bdt计划管理-取消计划,取消数量不能大于计划数量");
		}

		BusiDayPlan dayPlan2 = busiDayPlanService.getOne(qw);
		BusiStock busiStock = busiStockService.getViewPage2(dayPlan2.getBcNo());
		//取消完成后调用生成移库任务
		busiTaskYikuService.generateTaskYikuByStock(busiStock);
		return Result.OK();
	}










	/**
	 *  编辑
	 *
	 * @param busiDayPlan
	 * @return
	 */
	@AutoLog(value = "日计划-编辑")
	@ApiOperation(value="日计划-编辑", notes="日计划-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiDayPlan busiDayPlan) {
		busiDayPlanService.updateById(busiDayPlan);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "日计划-通过id删除")
	@ApiOperation(value="日计划-通过id删除", notes="日计划-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiDayPlanService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "日计划-批量删除")
	@ApiOperation(value="日计划-批量删除", notes="日计划-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiDayPlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "日计划-通过id查询")
	@ApiOperation(value="日计划-通过id查询", notes="日计划-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiDayPlan busiDayPlan = busiDayPlanService.getById(id);
		if(busiDayPlan==null) {
			return Result.error("C091(10):日计划-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiDayPlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiDayPlan
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiDayPlan busiDayPlan) {
        return super.exportXls(request, busiDayPlan, BusiDayPlan.class, "日计划");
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
//        return super.importExcel(request, response, BusiDayPlan.class);
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<BusiDayPlanImportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiDayPlanImportPage.class, params);
				List<BusiDayPlan> list1 = new ArrayList<>();
				for (BusiDayPlanImportPage page : list) {
					if (StringUtils.isBlank(page.getPlanId()) || page.getNum() == null){
						continue;
					}
					BusiDayPlan dayPlan = new BusiDayPlan();
					BeanUtils.copyProperties(page,dayPlan);
					if (StringUtils.isNotBlank(page.getPartCode())){
						String trim = page.getPartCode().trim();
						String trim1 = page.getSupCusCode().trim();
						String trim2 = null;
						if (StringUtils.isNotBlank(page.getXkGoodsNo())) {
							trim2 = page.getXkGoodsNo().trim();
						}
						dayPlan.setPartCode(trim);
						dayPlan.setSupCusCode(trim1);
						dayPlan.setXkGoodsNo(trim2);
					}
					Date datee = null;
					Date needTime = null;
					Date arriDate = null;
					String dhTime = null;
					if (StringUtils.isNotBlank(page.getDatee())){
						if (page.getDatee().contains("-")){
							datee = DateUtils.str2Date(page.getDatee(), new SimpleDateFormat("yyyy-MM-dd"));
						}else{
							datee = DateUtils.str2Date(page.getDatee(), new SimpleDateFormat("yyyyMMdd"));
						}
					}
					if (StringUtils.isNotBlank(page.getNeedTime())){
						if (page.getNeedTime().contains("-")){
							datee = DateUtils.str2Date(page.getNeedTime(), new SimpleDateFormat("yyyy-MM-dd"));
						}else{
							datee = DateUtils.str2Date(page.getNeedTime(), new SimpleDateFormat("yyyyMMdd"));
						}
					}
					if (StringUtils.isNotBlank(page.getDatee())){
						if (page.getDatee().contains("-")){
							needTime = DateUtils.str2Date(page.getDatee(), new SimpleDateFormat("yyyy-MM-dd"));
						}else{
							needTime = DateUtils.str2Date(page.getDatee(), new SimpleDateFormat("yyyyMMdd"));
						}
					}
					if (StringUtils.isNotBlank(page.getArriDate()) && StringUtils.isNotBlank(page.getDhTime())){
						dhTime =  page.getArriDate()+" "+page.getDhTime() ;
						if (page.getArriDate().contains("-")){
							arriDate = DateUtils.str2Date(dhTime, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
						}else{
							arriDate = DateUtils.str2Date(dhTime, new SimpleDateFormat("yyyyMMdd HHmmss"));
						}
						if (arriDate == null) {
							arriDate = DateUtils.str2Date(dhTime, new SimpleDateFormat("yyyy-MM-dd HHmmss"));
						}
					}
					if (datee == null || needTime == null || arriDate == null){
						throw new JeecgBootException("时间日期字段不能为空！");
					}

					if (StringUtils.isBlank(page.getTqzbDate())){
						throw new JeecgBootException("提前准备时间不能为空！");
					}

					Date faliaoDate = DateUtil.addHours(arriDate, new BigDecimal(page.getTqzbDate()).negate().intValue());

					dayPlan.setDatee(datee);
					dayPlan.setNeedTime(arriDate);
					dayPlan.setArriDate(arriDate);
					dayPlan.setProDate(arriDate);
					dayPlan.setFaliaoDate(faliaoDate);
					if (dayPlan.getNum() == 0) {
						dayPlan.setStatus(TASK_DAYPLAN_STATUS_YWC);
						dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_1);
					}else{
						dayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
						dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
					}
					dayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_0);
					dayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_0);
					dayPlan.setIsRefuse(BUSI_DEFAULT_STATUS_0);
					dayPlan.setIsPrint(BUSI_DEFAULT_STATUS_0);
					dayPlan.setIsShenhe(BUSI_DEFAULT_STATUS_0);

					LambdaQueryWrapper<BusiDayPlan> eq = new LambdaQueryWrapper<>();
					eq.eq(BusiDayPlan::getPlanId, dayPlan.getPlanId());
					BusiDayPlan one = busiDayPlanService.getOne(eq,false);
					if (one != null) {
						MyBeanUtils.copyBeanNotNull2Bean(dayPlan, one);
						busiDayPlanService.updateById(one);
					} else {
						BusiDayPlan po = new BusiDayPlan();
						BeanUtils.copyProperties(dayPlan, po);
						if (dayPlan.getNum() > 0) {
							list1.add(po);
						}
					}
				}
				busiDayPlanService.saveBatch(list1);
				return Result.OK("文件导入成功！数据行数:" + list1.size(),null);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("C091(11):文件导入失败:%s" , e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}

			}
		}
		return Result.error("C091(12):文件导入失败");


	}

}
