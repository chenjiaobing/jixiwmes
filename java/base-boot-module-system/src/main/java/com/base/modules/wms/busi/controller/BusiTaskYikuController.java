package com.base.modules.wms.busi.controller;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseContainer;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.entity.BaseUser;
import com.base.modules.wms.base.service.IBaseContainerService;
import com.base.modules.wms.base.service.IBaseUserService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStrategyWh;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import com.base.modules.wms.busi.entity.BusiTaskYiku;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 移库任务
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Api(tags="移库任务")
@RestController
@RequestMapping("/busi/busiTaskYiku")
@Slf4j
public class BusiTaskYikuController extends BaseController<BusiTaskYiku, IBusiTaskYikuService> {
	@Autowired
	private IBusiTaskYikuService busiTaskYikuService;
	 @Autowired
	 private IBusiStockService stockService;
	 @Autowired
	 private IBaseUserService userService;
	 @Autowired
	 private IBusiAttchService busiAttchService;
	 @Autowired
	 private RedisUtil redisUtil;
	 @Autowired
	 private IBusiStockFreezeService stockFreezeService;
	@Autowired
	private IBusiTaskImService taskImService;
	@Autowired
	private WmsGoodsUtil wmsGoodsUtil;
	@Autowired
	private IBaseContainerService containerService;
	@Autowired
	private RedissonClient redissonClient;
	@Autowired
	private WmsRedisUtil wmsRedisUtil;
	@Autowired
	private IBusiStockWvService stockWvService;


	 /**
	  * 任务批量分配
	  *
	  * @param taskIds
	  * @param userId
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "任务-入库-任务批量分配")
	 @ApiOperation(value="任务-入库-任务批量分配", notes="任务-入库-任务批量分配")
	 @GetMapping(value = "/pickTask")
	 public Result<?> pickTask(@RequestParam(name="taskIds") String taskIds,
							   @RequestParam(name="userId") String userId,
							   HttpServletRequest req) {
		 BaseUser user = userService.getById(userId);
		 String userNo = user.getUserNo();
		 LambdaQueryWrapper<BusiTaskYiku> qwIm = new LambdaQueryWrapper<>();
		 qwIm.in(BusiTaskYiku::getId,Arrays.asList(taskIds.split(",")));
		 List<BusiTaskYiku> taskIms = busiTaskYikuService.list(qwIm);
		 for (BusiTaskYiku taskIm : taskIms) {
			 taskIm.setOperUser(userNo);
			 busiTaskYikuService.updateById(taskIm);
		 }
		 return Result.OK();
	 }


	 /**
	 * 分页列表查询
	 *
	 * @param busiTaskYiku
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "移库任务-分页列表查询")
	@ApiOperation(value="移库任务-分页列表查询", notes="移库任务-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskYiku busiTaskYiku,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskYiku> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskYiku, req.getParameterMap());
		Page<BusiTaskYiku> page = new Page<BusiTaskYiku>(pageNo, pageSize);
		IPage<BusiTaskYiku> pageList = busiTaskYikuService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 分页列表查询
	  *
	  * @param busiTaskYiku
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "移库任务-获取未完成")
	 @ApiOperation(value="移库任务-获取未完成", notes="移库任务-获取未完成")
	 @GetMapping(value = "/getWwcList")
	 public Result<?> getWwcList(BusiTaskYiku busiTaskYiku,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 LambdaQueryWrapper<BusiTaskYiku> qwYiku = new LambdaQueryWrapper<>();
		 qwYiku.eq(BusiTaskYiku::getTaskType,CommonConstant.TASK_TYPE_STYIKU);
		 if (StringUtils.isNotBlank(busiTaskYiku.getTaskNo())) {
			 qwYiku.eq(BusiTaskYiku::getTaskNo,busiTaskYiku.getTaskNo());
		 }
		 qwYiku.le(BusiTaskYiku::getCompleteNum,0);
		 qwYiku.and(q -> {
			 q.ne(BusiTaskYiku::getTaskStatus, CommonConstant.TASK_STATUS_YWC)
					 .or()
					 .isNull(BusiTaskYiku::getTaskStatus);
		 });
		 List<BusiTaskYiku> list = busiTaskYikuService.list( qwYiku);
		 return Result.OK(list);
	 }

	 /**
	  * 分页列表查询
	  *
	  * @param busiTaskYiku
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "移库任务-获取未完成")
	 @ApiOperation(value="移库任务-获取未完成", notes="移库任务-获取未完成")
	 @GetMapping(value = "/getWwcList1")
	 public Result<?> getWwcList1(BusiTaskYiku busiTaskYiku,
								 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								 HttpServletRequest req) {
		 QueryWrapper<BusiTaskYiku> qwYiku = QueryGenerator.initQueryWrapper(busiTaskYiku, req.getParameterMap());
		 qwYiku.gt("complete_num",0);
		 qwYiku.and(q -> {
			 q.ne("task_status", CommonConstant.TASK_STATUS_YWC)
					 .or()
					 .isNull("task_status");
		 });
		 qwYiku.orderByAsc("update_time");
		 List<BusiTaskYiku> list = busiTaskYikuService.list( qwYiku);
		 return Result.OK(list);
	 }

	 /**
	  * 分页列表查询
	  *
	  * @param busiTaskYiku
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "移库任务-获取未完成")
	 @ApiOperation(value="移库任务-获取未完成", notes="移库任务-获取未完成")
	 @GetMapping(value = "/getWwcList2")
	 public Result<?> getWwcList2(BusiTaskYiku busiTaskYiku,
								 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								 HttpServletRequest req) {
		 String stackNo = busiTaskYiku.getStackNo();
		 busiTaskYiku.setStackNo(null);
		 QueryWrapper<BusiTaskYiku> qwYiku = QueryGenerator.initQueryWrapper(busiTaskYiku, req.getParameterMap());
		 qwYiku.and(q -> {
			 q.ne("task_status", CommonConstant.TASK_STATUS_YWC)
					 .or()
					 .isNull("task_status");
		 });
		 qwYiku.and(q -> {
			 q.like("material_code", stackNo)
					 .or()
					 .like("stack_no", stackNo)
					 .or()
					 .like("source_storage", stackNo);
		 });
		 if(!StringUtil.isEmpty(busiTaskYiku.getMaterialCode())||!StringUtil.isEmpty(busiTaskYiku.getSourceStorage())){
			 qwYiku.and(q -> {
				 q.eq("goods_No",busiTaskYiku.getMaterialCode())
						 .or()
						 .isNull("goods_No");
			 });
			 qwYiku.and(q -> {
				 q.eq("source_Storage",busiTaskYiku.getSourceStorage())
						 .or()
						 .isNull("source_Storage");
			 });
		 }
		 List<BusiTaskYiku> list = busiTaskYikuService.list(qwYiku);
		 return Result.OK(list);
	 }

	/**
	 *   添加
	 *
	 * @param busiTaskYiku
	 * @return
	 */
	@AutoLog(value = "移库任务-添加")
	@ApiOperation(value="移库任务-添加", notes="移库任务-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskYiku busiTaskYiku) {
		busiTaskYikuService.save(busiTaskYiku);
		return Result.OK("添加成功！");
	}



	 /**
	  *   添加
	  *
	  * @param busiStock
	  * @return
	  */
	 @AutoLog(value = "移库任务-添加")
	 @ApiOperation(value="移库任务-添加", notes="移库任务-添加")
	 @PostMapping(value = "/addYikuTask")
	 public Result<?> addYikuTask(@RequestBody BusiStock busiStock) {
		 boolean stockFlag = stockFreezeService.checkStockFreeze(busiStock.getStackNo());
		 if (stockFlag) {
			 return Result.error("C133(01):移库任务-添加,冻结库存不允许操作！");
		 }
		 String stackNo = busiStock.getStackNo();
		 LambdaQueryWrapper<BusiTaskYiku> qwTaskYiku = new LambdaQueryWrapper<>();
		 qwTaskYiku.eq(BusiTaskYiku::getStackNo,stackNo);
		 qwTaskYiku.eq(BusiTaskYiku::getTaskStatus,TASK_STATUS_WWC);
		 int count = busiTaskYikuService.count(qwTaskYiku);
		 if (count > 0){
			 return Result.error("C133(02):移库任务-添加,[stackNo:%s]此托盘有未完成的移库任务！",stackNo);
		 }
		 busiTaskYikuService.generateTaskYikuByStock(busiStock);
		 return Result.OK("添加成功！");
	 }
	/**
	 *  编辑
	 *
	 * @param busiTaskYiku
	 * @return
	 */
	@AutoLog(value = "移库任务-编辑")
	@ApiOperation(value="移库任务-编辑", notes="移库任务-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskYiku busiTaskYiku) {
		busiTaskYikuService.updateById(busiTaskYiku);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "移库任务-通过id删除")
	@ApiOperation(value="移库任务-通过id删除", notes="移库任务-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskYikuService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "移库任务-批量删除")
	@ApiOperation(value="移库任务-批量删除", notes="移库任务-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskYikuService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "移库任务-通过id查询")
	@ApiOperation(value="移库任务-通过id查询", notes="移库任务-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskYiku busiTaskYiku = busiTaskYikuService.getById(id);
		if(busiTaskYiku==null) {
			return Result.error("C133(03):移库任务-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskYiku);
	}


	/**
	 * 移库任务推荐盛具
	 *
	 * @return
	 */
	@AutoLog(value = "移库任务-通过id查询")
	@ApiOperation(value="移库任务-通过id查询", notes="移库任务-通过id查询")
	@GetMapping(value = "/getTjSj")
	public Result<?> getTjSj(@RequestParam(name="warehouseCode",required=true) String warehouseCode,
							 @RequestParam(name="materialCode",required=true) String materialCode,
							 @RequestParam(name="stackNo",required=true) String stackNo,
							 @RequestParam(name="storageType",required=true) String storageType,
							 @RequestParam(name="supplierCode",required=true) String supplierCode
	) {
		String storeTypeNo = "200"; // 月台区
		if (CommonConstant.STOCK_STATUS_BLP.equals(storageType)){
			storeTypeNo = "90"; // 不良品区
		}else if (CommonConstant.STOCK_STATUS_ZY.equals(storageType)){
			storeTypeNo = "700"; // 集配区
		}
		LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
		qwTaskIm.eq(BusiTaskIm::getStackNo,stackNo);
		qwTaskIm.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC);
		List<BusiTaskIm> list = taskImService.list(qwTaskIm);
		if (list != null && !list.isEmpty()){
			BusiTaskIm taskIm = list.get(0);
			storeTypeNo = taskIm.getSourceType();
		}
		BaseGoodsTransportStor goodsTrans =  wmsGoodsUtil.getGoodsTrans(warehouseCode, materialCode, supplierCode, storeTypeNo);
		if (goodsTrans != null){
			String transportName1 = goodsTrans.getTransportName1();
			if (StringUtils.isNotBlank(transportName1)){
				LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
				qwCon.eq(BaseContainer::getContainerType,transportName1);
				qwCon.isNotNull(BaseContainer::getStorageArea);
				List<BaseContainer> byConTypes = containerService.list(qwCon);
				if (byConTypes != null && !byConTypes.isEmpty()) {
					BaseContainer baseContainer = byConTypes.get(0);
					String storageArea = baseContainer.getStorageArea();
					Map<String,String> map = new HashMap<>();
					map.put("traName",transportName1);
					map.put("atra",storageArea);
					return Result.OK(map);
				}
			}
		}

		return Result.error("");
	}


	/**
	 * 移库任务推荐库位
	 *
	 * @return
	 */
	@AutoLog(value = "移库任务-通过id查询")
	@ApiOperation(value="移库任务-通过id查询", notes="移库任务-通过id查询")
	@GetMapping(value = "/getTjkw")
	public Result<?> getTjkw(@RequestParam(name="warehouseCode",required=true) String warehouseCode,
							 @RequestParam(name="stackNo",required=true) String stackNo,
							 @RequestParam(name="tarStackNo",required=true) String tarStackNo,
							 @RequestParam(name="materialCode",required=true) String materialCode,
							 @RequestParam(name="storageType",required=false) String storageType,
							 @RequestParam(name="operUser",required=true) String operUser,
							 @RequestParam(name="supplierCode",required=true) String supplierCode) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		Result<?> ok = Result.OK();
		BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
		if (goods != null){
			String storType1 = "";
			if (StringUtils.isBlank(storageType)){
				storageType = STOCK_STATUS_LP;
			}
			if (CommonConstant.STOCK_STATUS_BLP.equals(storageType)){
				storType1 = "90"; // 不良品区
			}else if (CommonConstant.STOCK_STATUS_ZY.equals(storageType)){
				storType1 = "700";
			}else{
				ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("conf_strategy_wh",warehouseCode,TASK_TYPE_PEISONG,goods.getGoodsType(),storageType,"0",TASK_TYPE_NARU,null,null,null,null);
				if (strategyWh == null) {
					strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("conf_strategy_wh",warehouseCode,TASK_TYPE_SHANGJIA,goods.getGoodsType(),storageType,"0",TASK_TYPE_NARU,null,null,null,null);
				}
				if (strategyWh == null) {
					strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("conf_strategy_wh",warehouseCode,TASK_TYPE_NARU,goods.getGoodsType(),storageType,"0",TASK_TYPE_NARU,null,null,null,null);
				}
				if (strategyWh != null) {
					storType1 = strategyWh.getStorType1();
				}
			}
			if (!CommonConstant.STOCK_STATUS_BLP.equals(storageType)){
				LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
				qwTaskIm.eq(BusiTaskIm::getStackNo,stackNo);
				qwTaskIm.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC);
				List<BusiTaskIm> list = taskImService.list(qwTaskIm);
				if (list != null && !list.isEmpty()){
					BusiTaskIm taskIm = list.get(0);
					storType1 = taskIm.getSourceType();
				}
			}
			if (StringUtils.isNotBlank(storType1)) {
				String binNo1 = wmsGoodsUtil.getFixedBinNoSup(warehouseCode, storType1,materialCode,supplierCode,null,null,null,null,null);
				ok = Result.OK(binNo1);
			}else{
				ok = Result.error("");
			}
			LambdaQueryWrapper<BusiStockWv> qwStore1 = new LambdaQueryWrapper<>();
			qwStore1.ne(BusiStockWv::getStorageCode, operUser);
			qwStore1.eq(BusiStockWv::getStackNo, tarStackNo);
			qwStore1.gt(BusiStockWv::getStockNum, 0);
			List<BusiStockWv> list1 = stockWvService.list(qwStore1);
			if (list1 != null && !list1.isEmpty()){
				BusiStockWv stockWv = list1.get(0);
				ok = Result.OK(stockWv.getStorageCode());
			}
		}
		return ok;
	}
	 /**
	  *   整托移库
	  *
	  * @param busiTaskYiku
	  * @return
	  */
	 @AutoLog(value = "移库任务-整托移库")
	 @ApiOperation(value="移库任务-整托移库", notes="移库任务-整托移库")
	 @GetMapping(value = "/addZTyiku")
	 public Result<?> addZTyiku(BusiTaskYiku busiTaskYiku) {
		 String stackNo = busiTaskYiku.getStackNo();
		 boolean stockFlag = stockFreezeService.checkStockFreeze(stackNo);
		 if (stockFlag) {
			 return Result.error("C133(04):移库任务-整托移库,[stackNo:%s]冻结库存不允许操作！",stackNo);
		 }
		 String binNo = busiTaskYiku.getTarStorage();
		 if (StringUtils.isBlank(stackNo)){
			 return Result.error("C133(05):移库任务-整托移库,[stackNo:%s]托盘不能为空！",stackNo);
		 }

		 LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
		 qwTaskfl.eq(BusiTaskIm::getStackNo, stackNo);
		 qwTaskfl.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC);
		 qwTaskfl.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIANYAN);
		 int count = taskImService.count(qwTaskfl);
		 if (count > 0) {
			 return Result.error("C133(06):移库任务-整托移库,[stackNo:%s]请先完成检验任务！",stackNo);
		 }

		 Result<Object> ok = Result.OK();
		 String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + busiTaskYiku.getStackNo();
		 RLock lock = redissonClient.getLock(rediskey1);
		 try {
			 boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
			 if (b){
//				 List<BusiStockWv> list = stockWvService.getByStackNo(busiTaskYiku.getStackNo(), STOCK_STATUS_ZY);
//				 if (list != null && !list.isEmpty()){
//					 ok = Result.error("此托盘有占用库存不允许移动！");
//				 }else{
//				 }
				 log.info("整托移库任务开始:"+stackNo);
				 busiTaskYikuService.addZTyiku(stackNo,binNo);
				 log.info("整托移库任务结束:"+stackNo);
			 }else{
				 ok = Result.error("C133(07):移库任务-整托移库,[stackNo:%s]此托盘正在操作中，请稍后再试！",stackNo);
			 }
		 } catch (Exception e) {
			 throw new RuntimeException(e);
		 }finally {
			 if (lock.isHeldByCurrentThread()){
				 lock.unlock();
			 }
		 }
		 return ok;
	 }

	 /**
	  * 通过id查询
	  *
	  * @return
	  */
	 @AutoLog(value = "PDA移库任务-更新库存")
	 @ApiOperation(value="PDA移库任务-更新库存", notes="PDA移库任务-更新库存")
	 @PostMapping(value = "/updateTaskYiku")
	 public Result<?> updateTaskYiku(@RequestBody BusiTaskYiku busiTaskYiku) {
		 Result<Object> ok = Result.OK();
		 String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + busiTaskYiku.getStackNo();
		 String rediskey2 = CommonConstant.REDIS_WMS_STACKNO + busiTaskYiku.getTarStackNo();
		 RLock lock = redissonClient.getLock(rediskey1);
		 RLock lock2 = redissonClient.getLock(rediskey2);
		 try {
			 boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
			 boolean b2 = lock2.tryLock(0, 60, TimeUnit.SECONDS);
			 if (b && b2){
				 BusiTaskYiku byId = busiTaskYikuService.getById(busiTaskYiku.getId());
				 if (byId.getCompleteNum() == null || byId.getCompleteNum().compareTo(BigDecimal.ZERO) == 0){
					 stockService.yikuUpdateStock1(busiTaskYiku,"");
				 }
			 }else{
				 ok = Result.error("C133(08):PDA移库任务-更新库存,[stackNo:%s]此托盘正在操作中，请稍后再试！",busiTaskYiku.getStackNo());
			 }
		 } catch (Exception e) {
			 throw new RuntimeException(e);
		 }finally {
			 if (lock.isHeldByCurrentThread()){
				 lock.unlock();
			 }
			 if (lock2.isHeldByCurrentThread()){
				 lock2.unlock();
			 }
		 }
		 return ok;
	 }

	 /**
	  * 通过id查询
	  *
	  * @return
	  */
	 @AutoLog(value = "PDA移库任务-完成任务")
	 @ApiOperation(value="PDA移库任务-完成任务", notes="PDA移库任务-完成任务")
	 @PostMapping(value = "/fulfilYiku")
	 public Result<?> fulfilYiku(@RequestBody BusiTaskYiku busiTaskYiku) {
		 Result<Object> ok = Result.OK();
		 String rediskey1 = CommonConstant.REDIS_WMS_STACKNO + busiTaskYiku.getStackNo();
		 String rediskey2 = CommonConstant.REDIS_WMS_STACKNO + busiTaskYiku.getTarStackNo();
		 RLock lock = redissonClient.getLock(rediskey1);
		 RLock lock2 = redissonClient.getLock(rediskey2);
		 try {
			 boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
			 boolean b2 = lock2.tryLock(0, 60, TimeUnit.SECONDS);
			 if (b && b2){
				 BusiTaskYiku byId = busiTaskYikuService.getById(busiTaskYiku.getId());
				 if (!byId.getTaskStatus().equals(TASK_STATUS_YWC)){
					 stockService.fulfilYiku1(busiTaskYiku,"");
				 }
			 }else{
				 ok = Result.error("C133(09):PDA移库任务-完成任务,[stackNo:%s]此托盘正在操作中，请稍后再试！",busiTaskYiku.getStackNo());
			 }
		 } catch (Exception e) {
			 throw new RuntimeException(e);
		 }finally {
			 if (lock.isHeldByCurrentThread()){
				 lock.unlock();
			 }
			 if (lock2.isHeldByCurrentThread()){
				 lock2.unlock();
			 }
		 }
		 return ok;
	 }
    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskYiku
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskYiku busiTaskYiku) {
        return super.exportXls(request, busiTaskYiku, BusiTaskYiku.class, "移库任务");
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
        return super.importExcel(request, response, BusiTaskYiku.class);
    }

}
