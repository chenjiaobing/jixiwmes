package com.base.boot.basecloud.wms.inbound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantMSG;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDataLogService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.mapper.BaseBinMapper;
import com.base.modules.wms.base.service.*;
import com.base.boot.basecloud.wms.inbound.entity.*;
import com.base.boot.basecloud.wms.inbound.mapper.BusiImInfoMapper;
import com.base.boot.basecloud.wms.inbound.mapper.BusiImMapper;
import com.base.boot.basecloud.wms.inbound.mapper.BusiStockMapper;
import com.base.boot.basecloud.wms.inbound.pdaapi.entity.ApiEntity;
import com.base.boot.basecloud.wms.inbound.service.*;
import com.base.boot.basecloud.wms.inbound.vo.BusiImPage;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfStrategyWh;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.importpage.BusiImImport;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static cn.hutool.core.date.DateTime.now;
import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstantMSG.BUIS_IM_ADD_MSG;

/**
 * @Description: 入库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
@Slf4j
public class BusiImServiceImpl extends ServiceImpl<BusiImMapper, BusiIm> implements IBusiImService {
	ExecutorService executor = Executors.newFixedThreadPool(8);
	@Autowired
	private BusiImMapper busiImMapper;
	@Autowired
	private IBusiImService busiImService;
	@Autowired
	private BusiImInfoMapper busiImInfoMapper;

	@Autowired
	private IBusiImInfoService busiImInfoService;

	@Autowired
	private IBusiResourcePlanService resourcePlanService;
	@Autowired
	private IBusiResourseUseService resourseUseServicese;
	@Autowired
	private BaseBinMapper binMapper;
	@Autowired
	private IBaseBinService binService;
	@Autowired
	private WmsRedisUtil wmsRedisUtil;
	@Autowired
	private BusiStockMapper stockMapper;
	@Autowired
	private IBusiTaskImService taskImService;
	@Autowired
	private IBusiTaskImHisService taskImHisService;
	@Autowired
	private IBusiCarSeqService carSeqService;

	@Autowired
	private WmsGenerateCodeUtil generateCodeUtil;
	@Autowired
	private IBusiImBoxService busiImBoxService;


	@Autowired
	private IBusiPoHService busiPoHService;
	@Autowired
	private IBusiPoIService busiPoIService;
	@Autowired
	private IBusiOmService busiOmService;

	@Autowired
	private IBaseYukuConfService yukuConfService;

	@Autowired
	private  IBusiCarSeqService busiCarSeqService;

	@Autowired
	private  IBusiImInfoService imInfoService;
	@Autowired
	private ISysDataLogService sysDataLogService;

	@Autowired
	private IBaseScheduleInfoService scheduleInfoService;

	@Autowired
	private  BdtPushInterface bdtPushInterface;

	@Autowired
	private ISysDictService sysDictService;
	@Autowired
	private WmsGoodsUtil wmsGoodsUtil;
	@Autowired
	private WmsContainerUtil wmsContainerUtil;
	@Autowired
	private WmsCheckUtil wmsCheckUtil;
	@Autowired
	private IConfStorTypeService confStorTypeService;

	@Autowired
	private IConfWhService confWhService;

	@Autowired
	private IBusiTaskImService busiTaskImService;



	/**
	 * 走个事务
	 * @param busiIm
	 * @param busiImInfoList
	 */
	@Override
	@Transactional
	public void saveMain1(BusiIm busiIm, List<BusiImInfo> busiImInfoList,String isgenbox) {
		String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM,busiIm.getOrderType());
		if(StringUtil.isEmpty(busiIm.getImNo())){
			busiIm.setImNo(code);
		}
		if(StringUtils.isEmpty(busiIm.getCusNo())){
			busiIm.setCusNo(code);
		}
		if(StringUtils.isEmpty(busiIm.getImNo())){
			busiIm.setImNo(code);
		}
		if(StringUtils.isEmpty(busiIm.getOmsOrderid())){
			busiIm.setOmsOrderid(busiIm.getImNo());
		}
		busiImMapper.insert(busiIm);
		if(busiImInfoList!=null && busiImInfoList.size()>0) {
			for(BusiImInfo entity:busiImInfoList) {
				//外键设置
				entity.setImNo(busiIm.getImNo());
				if(StringUtil.isEmpty(entity.getBatchNo())){
					entity.setBatchNo(busiIm.getImNo());
				}
				// 生成行项目号
				if (StringUtils.isBlank(entity.getLineItemNo())){
					entity.setLineItemNo(generateLineItemNo(busiIm.getImNo()));
				}
				// 设置物料详细信息
				BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(busiIm.getWarehouseCode(),entity.getMaterialCode(),busiIm.getSupplierCode());
				if (goodsSupply != null) {
					if (StringUtils.isBlank(entity.getMianjianType())){
						entity.setMianjianType(goodsSupply.getMianjianType());
					}
					entity.setIsSongjian(goodsSupply.getIsSongjian());
					goodsSupply.setAttr5(entity.getAttr5());
					BeanUtils.copyProperties(goodsSupply,entity);
				}
				BaseGoods goods = wmsGoodsUtil.getGoods(entity.getMaterialCode());
				if(goods==null){
					throw new JeecgBootException(String.format("S013(01):%s物料不存在",entity.getMaterialCode()));
				}
				entity.setUnit(goods.getBasicUnit());
				entity.setSupplierCode(busiIm.getSupplierCode());
				entity.setSupplierName(busiIm.getSupplierName());
				entity.setId(null);
				entity.setCreateBy(null);
				entity.setCreateTime(null);
				entity.setUpdateBy(null);
				entity.setUpdateTime(null);
				busiImInfoMapper.insert(entity);
			}
		}
		if(!"N".equals(isgenbox)){
			busiImBoxService.generateBoxBiao(busiImInfoList,busiIm);
		}
	}

	@Override
	public void generateImDsf(BusiIm busiIm, BusiImInfo busiImInfo) {
		List<BusiImInfo> imInfos = new ArrayList<>();
		imInfos.add(busiImInfo);
		generateImDsf(busiIm,imInfos);
	}

	@Override
	public void updateStatus(BusiIm im, BusiImInfo imInfo, String taskStatusYwc) {
		if (TASK_DAYPLAN_STATUS_YWC.equals(taskStatusYwc)) {
			imInfo.setActNum(imInfo.getPlanNum());
			imInfo.setYsNum(imInfo.getYsNum());
			imInfo.setWsNum(BigDecimal.ZERO);
		}else{
			imInfo.setActNum(BigDecimal.ZERO);
			imInfo.setYsNum(BigDecimal.ZERO);
			imInfo.setWsNum(imInfo.getPlanNum());

			// 拒收时有任务删除任务
			LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
			qwTaskIm.eq(BusiTaskIm::getLinkNo,imInfo.getImNo());
			qwTaskIm.eq(BusiTaskIm::getLinkLineItemNo,imInfo.getLineItemNo());
			List<BusiTaskIm> list = taskImService.list(qwTaskIm);
			for (BusiTaskIm taskIm : list) {
				BigDecimal taskNum = taskIm.getTaskNum();
				taskIm.setTaskNum(BigDecimal.ZERO);
				taskIm.setCompleteNum(BigDecimal.ZERO);
				taskIm.setRemark("拒收取消数量:"+taskNum);
				taskIm.setTaskStatus(TASK_STATUS_YWC);
				taskImService.updateById(taskIm);
			}

		}
		imInfo.setStatus(taskStatusYwc);
		imInfoService.updateById(imInfo);

		LambdaQueryWrapper<BusiImInfo> qwIm = new LambdaQueryWrapper<>();
		qwIm.eq(BusiImInfo::getImNo,imInfo.getImNo());
		qwIm.eq(BusiImInfo::getStatus,TASK_DAYPLAN_STATUS_WWC);
		int count = imInfoService.count(qwIm);
		if (count == 0){
			LambdaUpdateWrapper<BusiIm> upIm = new LambdaUpdateWrapper<>();
			upIm.eq(BusiIm::getImNo,imInfo.getImNo());
			if (TASK_DAYPLAN_STATUS_YWC.equals(taskStatusYwc)) {
				upIm.set(BusiIm::getStatus, TASK_DAYPLAN_STATUS_YZJ);
			}else{
				upIm.set(BusiIm::getStatus, TASK_DAYPLAN_STATUS_YJS);
			}
			busiImService.update(upIm);
		}

	}

	@Override
	public void generateImDsf(BusiIm busiIm, List<BusiImInfo> busiImInfoList) {
		if (busiImInfoList == null || busiIm == null) {
			return;
		}
		String warehouseCode = busiIm.getWarehouseCode();

		ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(warehouseCode);
		String isDsf = BUSI_DEFAULT_STATUS_0;
		if (whControl != null) {
			isDsf = whControl.getIsDsf();
		}
		if (BUSI_STATUS_ONE.equals(isDsf)){
			QueryWrapper<BaseBin> qwBin = new QueryWrapper<>();
			qwBin.select(" TOP 1 * ");
			qwBin.eq("warehouse_code",warehouseCode);
			List<BaseBin> list = binService.list(qwBin);
			String binNo = BASE_BIN_DSFA001;
			if (list != null && list.size() > 0){
				BaseBin bin = list.get(0);
				binNo = bin.getBinNo();
			}
			QueryWrapper<ConfStorType> qwStorType = new QueryWrapper<>();
			qwStorType.select(" TOP 1 * ");
			qwStorType.eq("warehouse_code",warehouseCode);
			List<ConfStorType> list1 = confStorTypeService.list(qwStorType);
			String storTypeNo = CONF_STORE_TYPE_500;
			String storTypeName = CONF_STORE_TYPE_DSFC;
			if (list1 != null && list1.size() > 0){
				ConfStorType storType = list1.get(0);
				storTypeNo = storType.getStorTypeNo();
				storTypeName = storType.getStorTypeName();
			}
			// 直接生成对应库存
			for (BusiImInfo imInfo : busiImInfoList) {
				BusiStock stock = new BusiStock();
				stock.setMaterialCode(imInfo.getMaterialCode());
				stock.setMaterialName(imInfo.getMaterialName());
				stock.setIsXuni(0);
				stock.setStorageCode(binNo);
				stock.setStockNum(imInfo.getPlanNum());
				// BIN值
				stock.setUseType(imInfo.getImMaterialType());

					stock.setProduceBatchNo("1");
					stock.setImBatchNo("1");

				stock.setSupplierCode(imInfo.getSupplierCode());
				stock.setSupplierName(imInfo.getSupplierName());
				stock.setStorTypeNo(storTypeNo);
				stock.setStorTypeName(storTypeName);
				stock.setImNo(busiIm.getImNo());
				stock.setWarehouseCode(warehouseCode);
				stock.setImDate(DateUtils.date2Str(now(),DateUtils.date_sdf.get()));
				stock.setUnit(imInfo.getUnit());
				stock.setStorageType(STOCK_STATUS_LP);
				stock.setUseableNum(imInfo.getPlanNum());
				String stockNo = WmsStockUtil.getUniqueNo(stock);
				stock.setUniqueNo(stockNo);
				stockMapper.insert(stock);
			}
		}
	}

	@Override  // 这里去掉事务，调整检查顺序，解决长事务照成连接被沾满问题,临时改这样问题解决后在优化
	public void saveMain(BusiIm busiIm, List<BusiImInfo> busiImInfoList) throws InvocationTargetException, IllegalAccessException {

		ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(busiIm.getWarehouseCode());

		if(busiImInfoList!=null && busiImInfoList.size()>0) {
			for(BusiImInfo entity:busiImInfoList) {
				if (BUSI_IM_TYPE_DSF.equals(busiIm.getShPlace()) && "1".equals(whControl.getIsActDsf())){
					BaseGoodsTransportStor tra = wmsGoodsUtil.getGoodsTrans(busiIm.getWarehouseCode(),
							entity.getMaterialCode(),
							entity.getSupplierCode(),
							BASE_STORETYPE_ZAITU
					)  ;
					BigDecimal repNum = BigDecimal.ZERO; // 补充数量

					if (tra != null) {
						repNum = new BigDecimal(tra.getRepNum() != null ? tra.getRepNum() : "1");
					}

					BigDecimal planNum = entity.getPlanNum();
					BigDecimal tasknum = new BigDecimal("0");
					QueryWrapper<BusiTaskIm> qwYueku = new QueryWrapper<>();
					qwYueku.eq("material_code",entity.getMaterialCode());
					qwYueku.eq("warehouse_code",busiIm.getWarehouseCode());
					qwYueku.eq("suply_code",busiIm.getSupplierCode());
					qwYueku.eq("task_type",CommonConstant.TASK_TYPE_YUEKU);
					qwYueku.eq("task_status",CommonConstant.TASK_STATUS_WWC);
					List<BusiTaskIm> list = taskImService.list(qwYueku);
					for (BusiTaskIm busiTaskIm : list) {
						tasknum = tasknum.add(busiTaskIm.getTaskNum());
					}
					tasknum = tasknum.divide(repNum,BigDecimal.ROUND_UP,RoundingMode.UP).multiply(repNum);
					if (planNum.compareTo(tasknum) > 0) {
						throw new JeecgBootException( String.format(BUIS_IM_ADD_MSG,entity.getMaterialCode(), planNum, tasknum));
					}
				}
				// 设置物料详细信息
				BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(busiIm.getWarehouseCode(),entity.getMaterialCode(),busiIm.getSupplierCode());
				if (goodsSupply == null) {
					throw new JeecgBootException(String.format("S013(02):%s,%s,%s供应商物料信息不存在",busiIm.getWarehouseCode(),busiIm.getSupplierCode(),entity.getMaterialCode()));
				}
			}
		}

		String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM,busiIm.getOrderType());
//		busiIm.setImNo(code);

		if(StringUtils.isEmpty(busiIm.getCusNo())){
			busiIm.setCusNo(code);
		}
		if(StringUtils.isEmpty(busiIm.getImNo())){
			busiIm.setImNo(code);
		}
		if(StringUtils.isEmpty(busiIm.getOmsOrderid())){
			busiIm.setOmsOrderid(busiIm.getImNo());
		}
		busiImMapper.insert(busiIm);

		if(busiImInfoList!=null && busiImInfoList.size()>0) {
			for(BusiImInfo entity:busiImInfoList) {
				//外键设置
				entity.setImNo(busiIm.getImNo());
// 				if(StringUtil.isEmpty(entity.getBatchNo())){
//					entity.setBatchNo(busiIm.getImNo());
//				}
				// 生成行项目号
				if (StringUtils.isBlank(entity.getLineItemNo())){
					entity.setLineItemNo(generateLineItemNo(busiIm.getImNo()));
				}
				// 设置物料详细信息
				BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(busiIm.getWarehouseCode(),entity.getMaterialCode(),busiIm.getSupplierCode());
				if (goodsSupply != null) {
					if (StringUtils.isBlank(entity.getMianjianType())){
						entity.setMianjianType(goodsSupply.getMianjianType());
					}
					entity.setIsSongjian(goodsSupply.getIsSongjian());

					if (entity.getSongjianBl() == null){
						entity.setSongjianBl(goodsSupply.getSongjianBl());
					}
					if (entity.getSongjianNum() == null){
						entity.setSongjianNum(goodsSupply.getSongjianNum());
					}
					if (entity.getSongjianNum() == null){
						entity.setMianjianType(goodsSupply.getMianjianType());
					}
					if (StringUtils.isBlank(entity.getSpecs())){
						entity.setSpecs(goodsSupply.getEachDBoxNum());
					}
					if (entity.getBoxNumUnit() == null){
						entity.setBoxNumUnit(new BigDecimal(StringUtils.isNotBlank(goodsSupply.getEachDBoxNum()) ? goodsSupply.getEachDBoxNum() : "0"));
					}
				}
 				BaseGoods goods = wmsGoodsUtil.getGoods(entity.getMaterialCode());
				if (goods != null) {
					entity.setUnit(goods.getBasicUnit());
				}
				entity.setSupplierCode(busiIm.getSupplierCode());
				entity.setSupplierName(busiIm.getSupplierName());
				entity.setId(null);
				entity.setCreateBy(null);
				entity.setCreateTime(null);
				entity.setUpdateBy(null);
				entity.setUpdateTime(null);
				busiImInfoMapper.insert(entity);
			}
			busiImBoxService.generateBoxBiao(busiImInfoList,busiIm);
			generateTaskHis(busiIm.getImNo());
		}
		if (StringUtils.isNotBlank(busiIm.getShPlace())){
			busiOmService.dsfOm(busiIm,busiImInfoList);
		}
		// 生成车辆排队表
		carSeqService.generateCarSeq(busiIm);
	}
	public String generateLineItemNo(String imNo){
		Page<BusiImInfo> page = new Page<>(1, 1);
		QueryWrapper<BusiImInfo> qw = new QueryWrapper<>();
		qw.eq("im_no",imNo);
		qw.last("ORDER BY cast(line_item_no as  DECIMAL (10, 0)) DESC");
		List<BusiImInfo> imInfos = busiImInfoMapper.selectPage(page,qw).getRecords();
		Integer lineItemNo = 10;
		if (imInfos != null && imInfos.size() > 0){
			lineItemNo += Integer.parseInt(imInfos.get(0).getLineItemNo()) ;
		}
		return lineItemNo + "";
	}

	@Override
	public void genall(String imNo){
		LambdaQueryWrapper<BusiIm> upIm = new LambdaQueryWrapper<>();
		upIm.eq(BusiIm::getImNo,imNo);
		BusiIm im = busiImService.getOne(upIm, false);

		try {
			generateResourcePlan(imNo);
			im.setIsGenerate(BUSI_DEFAULT_STATUS_1);
			im.setState("已到仓");
			boolean b = busiImService.updateById(im);
		} catch (Exception e) {
			log.info("error111",e);
			throw new JeecgBootException(e);
		}
	}









	public void generateResourcePlan(String imNo) throws InvocationTargetException, IllegalAccessException {

		// 生成盛具计划数据开始
		/**
		 * 通过仓库编号，操作，物料分类获取 存储类型
		 *
		 * 通过物料件号，存储类型，获取物料运输设备信息
		 *
		 */
		LambdaQueryWrapper<BusiIm> qw9 = new LambdaQueryWrapper<>();
		qw9.eq(BusiIm::getImNo,imNo);
		BusiIm busiIm = busiImService.getOne(qw9);
		generateTask(imNo);
	}



	public void generateTask(String imNo) throws InvocationTargetException, IllegalAccessException {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		log.info("开始生成在线收货任务");
		List<BusiImInfo> imInfos = busiImInfoMapper.selectByMainId(imNo);

		BusiIm im = busiImService.getByImNo(imNo);
		String warehouseCode = im.getWarehouseCode();
		if (wmsCheckUtil.getProdHL()){
			if (StringUtils.isNotEmpty(warehouseCode)){
				ConfWh confWh = confWhService.lambdaQuery().eq(ConfWh::getWhName, warehouseCode).one();
				warehouseCode = confWh != null ? confWh.getWarehouseCode() : "A0000001";
			}else {
				warehouseCode = "A0000001";
			}
		}

		for (BusiImInfo imInfo : imInfos) {
			String materialCode = imInfo.getMaterialCode();
			BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
			if (goods == null){
				throw new JeecgBootException(String.format("S013(03):%不存在",goods.getMaterialCode()));
			}
			String MaterialType = goods.getMaterialType();

			LambdaQueryWrapper<BusiTaskImHis> qwTaskImHis = new LambdaQueryWrapper<>();
			qwTaskImHis.eq(BusiTaskImHis::getLinkNo,imInfo.getImNo());
			qwTaskImHis.eq(BusiTaskImHis::getLinkLineItemNo,imInfo.getLineItemNo());
			BusiTaskImHis taskHis = taskImHisService.getOne(qwTaskImHis, false);

			String stockType = STOCK_STATUS_ZT;
			String taskType = taskHis.getTaskType(); // 下一个存储类型的任务

			String bc = WmsUtil.getBc(im.getRcTime());
			taskHis.setWorkClass(bc);
			taskHis.setWorkClassDate(im.getRcTime());
			BusiTaskIm taskIm = new BusiTaskIm();
			BeanUtils.copyProperties(taskHis,taskIm);

			// 获取当前任务存储类型
			String storeType = getWhStrategy(warehouseCode, taskType, MaterialType,stockType,taskIm.getPriority(),im.getOrderType());
			if (StringUtils.isBlank(storeType)){
				throw new JeecgBootException(String.format("S013(04):%s:%s:%s:%s:%s:%s:未找到目标存储类型",warehouseCode,taskType,MaterialType,stockType,taskIm.getPriority(),im.getOrderType()));
			}
			ConfStorType confStockTye1 = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, storeType, null, null, null, null, null, null, null, null);
			if (confStockTye1 == null){
				throw new JeecgBootException(String.format("S013(07):%s:未找到目标存储类型",storeType));
			}
			String taskType1 = confStockTye1.getImTaskType();
			// 生成库存
			String stockNo = taskHis.getAttr3();

			taskIm.setAttr5(taskHis.getId());
			taskIm.setAttr4(stockNo);
			// 开始生成在线收货任务qw
			BusiTaskIm newTaskIm = taskImService.generateTaskIm(taskIm, taskType1, stockType);

			// 生成仓位资源使用
			resourseUseServicese.generateResourceBin(newTaskIm);

			resourcePlanService.generateStackPlan(newTaskIm);

			resourcePlanService.generateWorkPlan(newTaskIm);

			resourcePlanService.generateBinPlan(newTaskIm);

		}
		// 收货任务完成时限（分）
		QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
		qwTaskIm.select("sum(limit_hour) limit_hour");
		qwTaskIm.eq("link_no",imNo);
		BusiTaskIm taskIm = taskImService.getOne(qwTaskIm, false);
		Integer limitHour = taskIm.getLimitHour().intValue();

		LambdaUpdateWrapper<BusiCarSeq> upCar = new LambdaUpdateWrapper<>();
		upCar.eq(BusiCarSeq::getLinkNo,imNo);
		try{
			Date date = new Date(im.getExpectTime().getTime() + ((long) limitHour * 60 * 1000));
			upCar.set(BusiCarSeq::getPlanLeaveTime,date);
		}catch (Exception e){
			e.printStackTrace();
		}

		carSeqService.update(upCar);     // 预约结束时间	plan_leave_time
		log.info("生成在线收货任务结束");

	}








	// 下订单先生成历史任务

	@Override
	public void generateTaskHis(String imNo) throws InvocationTargetException, IllegalAccessException {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		log.info("开始生成历史任务");
		QueryWrapper<BusiIm> qw = new QueryWrapper<>();
		qw.eq("im_no",imNo);
		BusiIm busiIm = busiImService.getOne(qw, false);
		String warehouseCode = busiIm.getWarehouseCode();
		List<BusiImInfo> imInfos = busiImInfoMapper.selectByMainId(imNo);
		for (BusiImInfo imInfo : imInfos) {
			BusiTaskImHis taskHis = new BusiTaskImHis();
			String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,CommonConstant.TASK_TYPE_NARU);
			taskHis.setTaskNo(code);
			taskHis.setTaskType(CommonConstant.TASK_TYPE_NARU);  // 操作类型
			taskHis.setSourceType(CommonConstant.STOCK_STATUS_ZW);  // 操作类型
			taskHis.setSourceStorage(busiIm.getImNo());  // 仓位
			taskHis.setTarType(BUSI_STORE_TYPE_100);
			taskHis.setTarStorage(busiIm.getImNo());
			taskHis.setTaskNum(imInfo.getPlanNum());
			taskHis.setMaterialCode(imInfo.getMaterialCode());
			taskHis.setMaterialName(imInfo.getMaterialName());
			taskHis.setWarehouseCode(busiIm.getWarehouseCode());
			taskHis.setSupplierCode(imInfo.getSupplierCode());
			taskHis.setSupplierName(busiIm.getSupplierName());
			taskHis.setImMaterialType(imInfo.getImMaterialType());
			String unit = imInfo.getUnit();
			taskHis.setTaskUnit(unit);
			if(login!=null){
				taskHis.setReqUser(login.getWorkNo());
			}
			taskHis.setReqTime(new Date());
			taskHis.setWorkClass(null);
			taskHis.setProduceBatchNo(imInfo.getBatchNo());
			taskHis.setImBatchNo(imInfo.getProductionTime());
			taskHis.setPriority(busiIm.getPriority());
			taskHis.setLinkNo(busiIm.getImNo());
			taskHis.setLinkType(busiIm.getOrderType());
			taskHis.setLinkLineItemNo(imInfo.getLineItemNo());
			taskHis.setWarehouseCode(warehouseCode);
			taskHis.setImMaterialType(imInfo.getImMaterialType());
			taskHis.setFxFlag(imInfo.getFxFlag());
			taskHis.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
			taskHis.setLineItemNo(generateTaskLineItemNo(imNo,busiIm.getOrderType()));
			if(StringUtils.isNotEmpty(busiIm.getOmsOrderid())){
				taskHis.setOmsOrderid(busiIm.getOmsOrderid());
			}
			taskHis.setBinv(imInfo.getBinv());
			// 生成库存
			String stockNo = generateStock(taskHis,imInfo,STOCK_STATUS_ZT);
			taskHis.setAttr3(stockNo);
			taskImHisService.save(taskHis);
		}
		log.info("生成历史任务结束");

	}

	public String generateStock(BusiTaskImHis taskImHis,BusiImInfo imInfo,String stockType){
//		String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
		BusiStock stock = new BusiStock();
		stock.setMaterialCode(taskImHis.getMaterialCode());
		stock.setProduceBatchNo(taskImHis.getProduceBatchNo());
		stock.setUseableNum(BigDecimal.ZERO);
		stock.setMaterialName(taskImHis.getMaterialName());
		stock.setStorageCode(taskImHis.getSourceStorage());
		stock.setStockNum(taskImHis.getTaskNum());
		stock.setStorageType(stockType);

		ConfStorType confStockTye1 = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskImHis.getWarehouseCode(), taskImHis.getTarType(), null, null, null, null, null, null, null, null);
		if (confStockTye1 != null) {
			stock.setStorTypeName(confStockTye1.getStorTypeName());
		}

		stock.setSupplierCode(taskImHis.getSupplierCode());
		stock.setSupplierName(taskImHis.getSupplierName());
		stock.setProduceBatchNo(taskImHis.getProduceBatchNo());
		stock.setStorTypeNo(taskImHis.getTarType());
		stock.setUnit(taskImHis.getTaskUnit());
		stock.setImNo(taskImHis.getLinkNo());
		stock.setUseType(taskImHis.getImMaterialType());
		stock.setFxFlag(taskImHis.getFxFlag());
		stock.setWarehouseCode(taskImHis.getWarehouseCode());
		stock.setBinv(taskImHis.getBinv());
		String stockNo = WmsStockUtil.getUniqueNo(stock);
		stock.setUniqueNo(stockNo);
		stockMapper.insert(stock);
		return stockNo;
	}

	@Override
	public String generateTaskLineItemNo(String omNo, String linkType){
		QueryWrapper<BusiTaskIm> qw = new QueryWrapper<>();
		int lineItemNo = 10;
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			BusiTaskIm byLineItemNo = busiTaskImService.getByLineItemNo(omNo);
			if (Objects.nonNull(byLineItemNo)){
				lineItemNo += Integer.parseInt(byLineItemNo.getLineItemNo()) ;
			}
		}else {
			qw.select("TOP 1 *");
			qw.eq("link_no",omNo);
			qw.last("ORDER BY cast(line_item_no as  DECIMAL (10, 0)) DESC");
			List<BusiTaskIm> taskIms = taskImService.list(qw);
			if (taskIms != null && taskIms.size() > 0){
				lineItemNo += Integer.parseInt(taskIms.get(0).getLineItemNo()) ;
			}
		}
		return lineItemNo + "";
	}


	@Override
	public BusiIm getByImNo(String linkNo) {
		LambdaQueryWrapper<BusiIm> qwIm = new LambdaQueryWrapper<>();
		qwIm.eq(BusiIm::getImNo,linkNo);
		return this.getOne(qwIm,false);
	}






	@Override
	public String getOperUser(Date expectTime,String bc,String operType,String imNo,String materialCode,String priority,BigDecimal bzgs,String warehouseCode,String binNo,String supplierCode){

		// 查询配置的需要增加的时间
		String addTime = sysDictService.queryDictTextByKey(DICT_CODE_TASK_ADD_TIME, operType);
		if (StringUtils.isBlank(addTime)){
			addTime = "0";
		}
		if (expectTime == null) {
			expectTime = new Date();
		}
		expectTime = DateUtil.addHours(expectTime, Integer.parseInt(addTime));

		bc = WmsUtil.getBc(expectTime);
		Date gzr = WmsUtil.getGzrByTime(expectTime,bc);
        String goodsgroup = "";
        if(StringUtil.isNotEmpty(materialCode)){
			BaseGoods goods = wmsGoodsUtil.getGoods( materialCode);
			if(goods!=null){
				goodsgroup = goods.getGoodsGroup();
			}
		}
		List<Object> useUserConfs = wmsRedisUtil.queryRedisList("get_oper_user",bc,operType, imNo,goodsgroup,priority,gzr,warehouseCode,binNo,supplierCode);

		if (bzgs == null) {
			bzgs = BigDecimal.ONE;
		}
		String userNo = USER_DATA_AUTH_ADMIN;
		// 更新员工 空闲时间
		if (useUserConfs.get(0) instanceof BaseScheduleInfo) {
			BaseScheduleInfo userPb = (BaseScheduleInfo) useUserConfs.get(0);
			if (StringUtils.isNotBlank(userPb.getId())){
				int freeTime = userPb.getFreeTime() != null ? userPb.getFreeTime() : 0;
				int occupyTime = userPb.getOccupyTime() != null ? userPb.getOccupyTime() : 0;
				freeTime = new BigDecimal(freeTime).subtract(bzgs).setScale(0,RoundingMode.UP).intValue();
				occupyTime = new BigDecimal(occupyTime).add(bzgs).setScale(0,RoundingMode.DOWN).intValue();
				userPb.setFreeTime(freeTime);
				userPb.setOccupyTime(occupyTime);

				scheduleInfoService.updateById(userPb);
				userNo = userPb.getUserNo();
			}
		}
		return userNo;
	}

	@Override
	public String getWhStrategy(String warehouseCode,String operType,String MaterialType,String stockType,String priority,String orderType){
		ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("conf_strategy_wh",warehouseCode,operType,MaterialType,stockType,priority,orderType,null,null,null,null);
		// TODO 策略逻辑后续完成
		return strategyWh != null ? strategyWh.getStorType1() : "";
	}
	@Override
	public ConfStrategyWh getWhStrategy1(String warehouseCode,String operType,String MaterialType,String stockType,String priority,String orderType){
		ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("conf_strategy_wh",warehouseCode,operType,MaterialType,stockType,priority,orderType,null,null,null,null);
		// TODO 策略逻辑后续完成
		return strategyWh;
	}

	/**
	 *
	 * @param warehouseCode 仓库编号
	 * @param storType 存储类型
	 * @return
	 */
	@Override
	public String getBinNo(String warehouseCode,String storType){
		/**
		 * 在通过仓库编码，存储类型，关联查询仓位表和库存表获取到所有空仓位信息，
		 * // TODO 后续进行判断仓位是否装满，现在先只查询空仓位
		 *
		 * 根据仓库编号存储类型找到对应的入库排序策略
		 * 根据入库排序策略对空仓位进行排序
		 */

		List<BaseBin> bins = null;


		if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
				CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
		){
			bins = binMapper.selectBlankBinList(warehouseCode,storType,null);

		}else if(CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
			bins = binMapper.selectBlankBinListmysql(warehouseCode,storType);

		}

		String binNo = "";
		if (!CollectionUtils.isEmpty(bins)) {
			String[] strings = bins.stream().map(BaseBin::getBinNo).toArray(String[]::new);

			TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(warehouseCode, storType);
			TreeMap<Integer, String> binTreeMap = ListUtils.binOrderBy(strings, orderMap);

			for (Map.Entry<Integer, String> entry : binTreeMap.entrySet()) {
				binNo = entry.getValue();
				break;
			}
		}

		return binNo;
	}

	/**
	 *
	 * @param warehouseCode 仓库编号
	 * @param storType 存储类型
	 * @return
	 */
	@Override
	public String getOmBinNo(String warehouseCode,String storType){
		/**
		 * 在通过仓库编码，存储类型，关联查询仓位表和库存表获取到所有空仓位信息，
		 * // TODO 后续进行判断仓位是否装满，现在先只查询空仓位
		 *
		 * 根据仓库编号存储类型找到对应的入库排序策略
		 * 根据入库排序策略对空仓位进行排序
		 */

 		List<BaseBin> bins = null;


		if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
				CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
		){
			bins = binMapper.selectBlankBinList(warehouseCode,storType,null);

		}else if(CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
			bins = binMapper.selectBlankBinListmysql(warehouseCode,storType);

		}

		String binNo = "";
		if (!CollectionUtils.isEmpty(bins)) {
			String[] strings = bins.stream().map(BaseBin::getBinNo).toArray(String[]::new);

			TreeMap<Integer, Integer> orderMap = WmsUtil.getOmBinStrategy(warehouseCode, storType);
			TreeMap<Integer, String> binTreeMap = ListUtils.binOrderBy(strings, orderMap);

			for (Map.Entry<Integer, String> entry : binTreeMap.entrySet()) {
				binNo = entry.getValue();
				break;
			}
		}

		return binNo;
	}



	@Override
	public void fulfillIm(String tableId) {
		BusiIm im = this.getById(tableId);


		LambdaQueryWrapper<BusiCarSeq> qwCar = new LambdaQueryWrapper<>();
		qwCar.eq(BusiCarSeq::getLinkNo,im.getImNo());
		BusiCarSeq car = carSeqService.getOne(qwCar, false);
		car.setActLeaveTime(new Date());
		car.setOrderStatus("已离厂");
		carSeqService.updateById(car);

		LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
		qwTaskIm.eq(BusiTaskIm::getLinkNo,im.getImNo());
		qwTaskIm.eq(BusiTaskIm::getTaskStatus,"yrc");
		List<BusiTaskIm> list = taskImService.list(qwTaskIm);
		for (BusiTaskIm taskIm : list) {
			taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
			taskImService.updateById(taskIm);
		}

		List<BusiImInfo> imInfos = busiImInfoMapper.selectByMainId(im.getImNo());

		// 判断一下当前收货单的任务是否全部完成 更新一下车辆排队表的实际结束时间
		for (BusiImInfo imInfo : imInfos) {

			if ("gen".equals(im.getAttr1())){
				String lineItemNo = imInfo.getLineItemNo();
				BusiPoI poI = busiPoIService.getById(lineItemNo);
				poI.setStatus(TASK_DAYPLAN_STATUS_YWC);
				busiPoIService.updateById(poI);

				String poNo = poI.getPoNo();
				LambdaQueryWrapper<BusiPoI> qwPoI = new LambdaQueryWrapper<>();
				qwPoI.eq(BusiPoI::getPoNo,poNo);
				qwPoI.eq(BusiPoI::getStatus,TASK_DAYPLAN_STATUS_WWC);
				int count2 = busiPoIService.count(qwPoI);
				if (count2 == 0){
					LambdaUpdateWrapper<BusiPoH> upPoH = new LambdaUpdateWrapper<>();
					upPoH.eq(BusiPoH::getPoNo,poNo);
					upPoH.set(BusiPoH::getStatus,TASK_DAYPLAN_STATUS_YWC);
					busiPoHService.update(upPoH);
				}

			}

			LambdaUpdateWrapper<BusiIm> qwIm = new LambdaUpdateWrapper<>();
			qwIm.eq(BusiIm::getImNo,im.getImNo());
			qwIm.set(BusiIm::getStatus,TASK_DAYPLAN_STATUS_YWC);
			this.update(qwIm);

		}
	}

	@Override
	public void generateImByPo(List<ApiEntity> list01) throws InvocationTargetException, IllegalAccessException {

		HashMap<String,Map<String,String>> hashMap = new HashMap<>();
		for (ApiEntity apiEntity : list01) {
			String poitemid = apiEntity.getId();//采购订单行项目号
			BusiPoI byId = busiPoIService.getById(poitemid);
			BigDecimal yqNum = byId.getYqNum() != null ? byId.getYqNum() : BigDecimal.ZERO;
			BigDecimal wqNum = byId.getPoNum().subtract(yqNum);
			int planNum = Integer.parseInt(apiEntity.getQuery01());
			if (planNum > wqNum.intValue()) {
				throw new JeecgBootException(String.format(CommonConstantMSG.BUSI_PO_IM,byId.getMaterialCode(),planNum,wqNum));
			}

			String poNo = byId.getPoNo();
			LambdaQueryWrapper<BusiPoH> queryWrapper = new LambdaQueryWrapper<>();
			queryWrapper.eq(BusiPoH::getPoNo,poNo);
			BusiPoH one = busiPoHService.getOne(queryWrapper,false);
			Map<String,String> map = new HashMap<>();
			map.put("supplierName",one.getSupplierName());
			map.put("warehouseCode",one.getWarehouseCode());
			map.put("planTime",DateUtils.date2Str(one.getPlanTime(),DateUtils.datetimeFormat.get()));
			hashMap.put(one.getSupplyNo(),map);
		}
        // TODO 待优化  循环太多次
		for (Map.Entry<String, Map<String,String>> stringStringEntry : hashMap.entrySet()) {
			String supplyNo = stringStringEntry.getKey();
			Map<String,String> map = stringStringEntry.getValue();
			String supplierName = map.get("supplierName");
			String warehouseCode = map.get("warehouseCode");
			String planTime = map.get("planTime");

			BusiImPage busiImPage = new BusiImPage();
			List<BusiImInfo> busiImInfoList = new ArrayList<>();
			String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM,"naru");
			busiImPage.setImNo(code);
			busiImPage.setOrderType("naru");
			busiImPage.setSupplierCode(supplyNo);
			busiImPage.setSupplierName(supplierName);
			busiImPage.setCusNo("");
			busiImPage.setPlatformCode("");
			busiImPage.setIsYuyue(0);
			busiImPage.setExpectTime(DateUtils.str2Date(planTime,DateUtils.datetimeFormat.get()));
			busiImPage.setActTime(null);
			busiImPage.setDriver("");
			busiImPage.setDriverTel("");
			busiImPage.setCarNo("");
			busiImPage.setRemark("");
			busiImPage.setIsEmptyContainer(0);
			busiImPage.setPriority("0");
			busiImPage.setNeedTime(new Date());
			busiImPage.setStatus(CAR_SEQ_STATUS_ZT);
			busiImPage.setShPlace(BUSI_IM_SHPLACE_GYS);
			busiImPage.setLinkNo("");
			busiImPage.setLinkType("");
			busiImPage.setWarehouseCode(warehouseCode);
			BusiPoI byId = new BusiPoI();
			for (ApiEntity apiEntity : list01) {
				String poitemid = apiEntity.getId();//采购订单行项目号
				String query01 = apiEntity.getQuery01();//采购订单行项目号
				String batchNo = apiEntity.getQuery02();//采购订单行项目号
				String imMaterialType = apiEntity.getQuery03();//采购订单行项目号
				byId = busiPoIService.getById(poitemid);
				byId.setBatchNo(batchNo);
				BigDecimal yqNum = byId.getYqNum();
				BigDecimal big = new BigDecimal(query01);

				String poNo = byId.getPoNo();
				busiImPage.setCusNo(poNo);

				LambdaQueryWrapper<BusiPoH> queryWrapper = new LambdaQueryWrapper<>();
				queryWrapper.eq(BusiPoH::getPoNo,poNo);
				BusiPoH one = busiPoHService.getOne(queryWrapper,false);
				if(supplyNo.equals(one.getSupplyNo())){
					byId.setYqNum(yqNum != null ? yqNum.add(big) : big);
					BusiImInfo busiImInfo = new BusiImInfo();
					busiImInfo.setMaterialCode(byId.getMaterialCode());
					busiImInfo.setMaterialName(byId.getMaterialName());
					busiImInfo.setUnit(byId.getUnit());
					busiImInfo.setPlanNum(new BigDecimal(query01));
					busiImInfo.setActNum(new BigDecimal("0"));
					busiImInfo.setRemark(byId.getRemark());
					busiImInfo.setBatchNo(byId.getBatchNo());
					busiImInfo.setLineItemNo(byId.getId());
					busiImInfo.setMianjianType("");
					busiImInfo.setFxFlag("naru");
					busiImInfo.setIsSongjian(0);
					busiImInfo.setImNo(code);
					busiImInfo.setSongjianNum(new BigDecimal("0"));
					busiImInfo.setSongjianBl(new BigDecimal("0"));
					busiImInfo.setSpecs("");
					busiImInfo.setBoxNum(new BigDecimal("0"));
					busiImInfo.setAttr5(byId.getPoNo());
					busiImInfo.setBatchNo(batchNo);
					// TODO: 2022/4/25
					busiImInfo.setBoxNo("");
					busiImInfo.setStatus(byId.getStatus());
					if(StringUtils.isNotBlank(byId.getIsReturn())){
						busiImInfo.setIsReturn(Integer.parseInt(byId.getIsReturn()));
					}
					busiImInfo.setSupplierCode(supplyNo);
					busiImInfo.setSupplierName(supplierName);
					busiImInfo.setImMaterialType(imMaterialType);
					busiImInfoList.add(busiImInfo);
					byId.setLinkNo(code);
					busiPoIService.updateById(byId);
				}
			}

			List<BusiImInfo> infoList = new ArrayList<>();

			// 此处合并生成
			Map<String, List<BusiImInfo>> listMap = busiImInfoList.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode() + item.getBatchNo()));
			for (Map.Entry<String, List<BusiImInfo>> entry : listMap.entrySet()) {

				BusiImInfo imInfo = entry.getValue().get(0);
				BigDecimal sum = entry.getValue().stream().map(item -> item.getPlanNum()).reduce(BigDecimal.ZERO,BigDecimal::add);
				imInfo.setPlanNum(sum);
				infoList.add(imInfo);
			}

			busiImPage.setBusiImInfoList(infoList);
			BusiIm busiIm = new BusiIm();
			BeanUtils.copyProperties(busiImPage, busiIm);
			busiIm.setAttr1("gen");//根据采购订单生成的
			this.saveMain(busiIm, busiImPage.getBusiImInfoList());
		}
	}



	@Override
	public void generateImByPoDr(List<BusiImImport> list01) throws InvocationTargetException, IllegalAccessException {

		HashMap<String,String> hashMap = new HashMap<>();

		Map<String, List<BusiImImport>> collect = list01.stream().collect(Collectors.groupingBy(BusiImImport::getSupplyNo, Collectors.toList()));
		for (Map.Entry<String, List<BusiImImport>> entry : collect.entrySet()) {
			List<BusiImImport> list = entry.getValue();
			BusiImImport imImport = list.get(0);
			String supplyNo = imImport.getSupplyNo();
			String supplierName = imImport.getSupplierName();
			BusiImPage busiImPage = new BusiImPage();
			List<BusiImInfo> busiImInfoList = new ArrayList<>();
			String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM,"naru");
			busiImPage.setImNo(code);
			busiImPage.setOrderType("naru");
			busiImPage.setSupplierCode(supplyNo);
			busiImPage.setSupplierName(supplierName);
			busiImPage.setCusNo("");
			busiImPage.setPlatformCode("");
			busiImPage.setIsYuyue(0);

			String planTime = imImport.getPlanTime();
			String planDate = imImport.getPlanDate();

			Date arriDate = new Date();
			if (StringUtils.isNotBlank(planTime) && StringUtils.isNotBlank(planDate)){
				arriDate = DateUtils.str2Date(planTime+" "+planDate, new SimpleDateFormat("yyyyMMdd HHmmss"));
			}

			busiImPage.setExpectTime(arriDate);
			busiImPage.setActTime(null);
			busiImPage.setDriver("");
			busiImPage.setDriverTel("");
			busiImPage.setCarNo("");
			busiImPage.setRemark("");
			busiImPage.setIsEmptyContainer(0);
			busiImPage.setPriority("0");
			busiImPage.setNeedTime(null);
			busiImPage.setStatus(CAR_SEQ_STATUS_ZT);
			busiImPage.setShPlace(imImport.getShPlace());
			busiImPage.setLinkNo("");
			busiImPage.setLinkType("");
			busiImPage.setWarehouseCode(imImport.getWarehouseCode());
			int i = 10;
			for (BusiImImport imImport1 : list) {
				BigDecimal big = imImport1.getPoNum();//采购订单行项目号
				String batchNo = imImport1.getBatchNo();//采购订单行项目号
				String imMaterialType = imImport1.getImMaterialType();//采购订单行项目号

				if(supplyNo.equals(imImport1.getSupplyNo())){
					BusiImInfo busiImInfo = new BusiImInfo();
					busiImInfo.setMaterialCode(imImport1.getMaterialCode());
					busiImInfo.setMaterialName(imImport1.getMaterialName());
					busiImInfo.setUnit(imImport1.getUnit());
					busiImInfo.setPlanNum(big);
					busiImInfo.setActNum(new BigDecimal("0"));
					busiImInfo.setRemark(imImport1.getRemark());
					busiImInfo.setBatchNo(imImport1.getBatchNo());
					busiImInfo.setLineItemNo(i+"");
					i += 10;
					busiImInfo.setMianjianType("");
					busiImInfo.setIsSongjian(0);
					busiImInfo.setImNo(code);
					busiImInfo.setSongjianNum(new BigDecimal("0"));
					busiImInfo.setSongjianBl(new BigDecimal("0"));
					busiImInfo.setSpecs("");
					busiImInfo.setBoxNum(new BigDecimal("0"));
					busiImInfo.setBatchNo(batchNo);
					// TODO: 2022/4/25
					busiImInfo.setBoxNo("");
					busiImInfo.setStatus(TASK_DAYPLAN_STATUS_WWC);
					busiImInfo.setIsReturn(0);
					busiImInfo.setAttr5(imImport1.getPoNo());
					busiImInfo.setSupplierCode(supplyNo);
					busiImInfo.setSupplierName(supplierName);
					busiImInfo.setImMaterialType(imMaterialType);
					busiImInfoList.add(busiImInfo);
				}
			}

			List<BusiImInfo> infoList = new ArrayList<>();

			// 此处合并生成
			Map<String, List<BusiImInfo>> listMap = busiImInfoList.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode() + item.getBatchNo()));
			for (Map.Entry<String, List<BusiImInfo>> entry1 : listMap.entrySet()) {

				BusiImInfo imInfo = entry1.getValue().get(0);
				BigDecimal sum = entry1.getValue().stream().map(item -> item.getPlanNum()).reduce(BigDecimal.ZERO,BigDecimal::add);
				imInfo.setPlanNum(sum);
				infoList.add(imInfo);
			}

			busiImPage.setBusiImInfoList(infoList);
			BusiIm busiIm = new BusiIm();
			BeanUtils.copyProperties(busiImPage, busiIm);
			busiIm.setAttr1("gen");
			this.saveMain(busiIm, busiImPage.getBusiImInfoList());
		}
	}

	@Override
	public List<Map<String, String>> getGyscssh() {
		return busiImMapper.getGyscssh();
	}

	@Override
	public Map<String, String> getStatusTotal(List<String> list,String shPlace,String auth,String orderType) {
		return busiImMapper.getStatusTotal(list, shPlace,auth,orderType);
	}

	@Override
	public void check(String ids) {
		String[] id = ids.split(",");
		//车辆状态
		String status = "排队中";
		//关联单号
		String imNo = "";
		//车牌号
		String carNo = "";
		//司机
		String driver = "";
		//司机电话
		String driverTel = "";
		//月台
		String binNo = "Y01-02-R";

		//循环入库子表id数组
		for (String s : id) {
			BusiImInfo busiImInfo = busiImInfoMapper.selectById(s);
			imNo = busiImInfo.getImNo();
			busiImInfo.setImSta("Y");
			busiImInfoMapper.updateById(busiImInfo);
		}
		QueryWrapper<BusiImInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("im_sta","I");
		queryWrapper.eq("im_no",imNo);
		List<BusiImInfo> busiImInfos = busiImInfoMapper.selectList(queryWrapper);
		if(CollectionUtils.isEmpty(busiImInfos)){
			status = "已入厂";
			QueryWrapper<BusiImInfo> qw = new QueryWrapper<>();
			queryWrapper.eq("im_no",imNo);
			List<BusiImInfo> BusiImInfolist = busiImInfoMapper.selectList(qw);
			for (BusiImInfo busiImInfo : BusiImInfolist) {
				busiImInfo.setImSta("M");
				busiImInfoMapper.updateById(busiImInfo);
			}

		}




		BusiCarSeq busiCarSeq = busiCarSeqService.lambdaQuery().eq(BusiCarSeq::getLinkNo,imNo).one();

		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		if(busiCarSeq==null) {
			throw  new JeecgBootException("S013(08):未找到对应数据");
		}
		busiCarSeq.setOrderStatus(status);

//		 排队中	排队中	编辑删除
//		 已入厂	已入厂	编辑删除
//		 在途	在途	编辑删除
//		 卸货中	卸货中	编辑删除
//		 已离厂	已离厂	编辑删除
		// 更新入库表
		String linkNo = busiCarSeq.getLinkNo();
		BusiIm im = busiImService.getByImNo(linkNo);
		if(BUSI_CAR_STATUS_PDZ.equals(status)){
			busiCarSeq.setCheckUser(login.getWorkNo());
			busiCarSeq.setCheckTime(now());
			busiCarSeq.setCarNo(carNo);
			busiCarSeq.setDriver(driver);
			busiCarSeq.setDriverTel(driverTel);
			im.setActTime(new Date());
			im.setCarNo(carNo);
			im.setDriver(driver);
			im.setDriverTel(driverTel);
			busiImService.updateById(im);

			LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
			qwImInfo.eq(BusiImInfo::getImNo,im.getImNo());
			List<BusiImInfo> imInfos = imInfoService.list(qwImInfo);

			if (CommonConstant.STOCK_STATUS_LP.equals(im.getAttr2()) || StringUtils.isBlank(im.getAttr2())) {
				for (BusiImInfo imInfo : imInfos) {
					// 车辆入场更新越库任务优先级
					// 根据当前任务的目标存储类型查找越库任务
					LambdaQueryWrapper<BusiTaskIm> qwYk = new LambdaQueryWrapper<>();
					qwYk.eq(BusiTaskIm::getIsYueku, 1);
					qwYk.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_YUEKU);
					qwYk.eq(BusiTaskIm::getMaterialCode, imInfo.getMaterialCode());
					qwYk.eq(BusiTaskIm::getSupplierCode, imInfo.getSupplierCode());
					qwYk.apply("TASK_NUM > COMPLETE_NUM");
					qwYk.last("ORDER BY cast(priority as  DECIMAL (10, 0)) DESC");
					List<BusiTaskIm> taskYuekus = taskImService.list(qwYk);
					for (BusiTaskIm yueku : taskYuekus) {
						Date planTime = yueku.getOperTime();
						int diffHour = DateUtil.diffHour(now(), planTime);

						QueryWrapper<BaseYukuConf> qwYueku = new QueryWrapper<>();
						qwYueku.ge("Max_Time", diffHour);
						qwYueku.le("Min_Time", diffHour);

						BaseYukuConf yukuConf = null;
						try{
							Page<BaseYukuConf> page1 = new Page<BaseYukuConf>(1, 1);
							yukuConf =  yukuConfService.page(page1,qwYueku).getRecords().get(0);
						}catch (Exception e){
							e.printStackTrace();
						}
						if (yukuConf == null) {
							throw  new JeecgBootException("S013(09):未找到越库任务配置");
						}

						yueku.setPriority(yukuConf.getPriority());
						busiCarSeq.setPriority(yukuConf.getPriority());
						taskImService.updateById(yueku);
					}
				}
			}
		}
		if(BUSI_CAR_STATUS_YRC.equals(status)){
			im.setRcTime(new Date());
			busiImService.updateById(im);

			// 车辆入厂同时生成收货任务
			if (!BUSI_DEFAULT_STATUS_1.equals(im.getIsGenerate()) && !TASK_DAYPLAN_STATUS_YQX.equals(im.getStatus())){
				busiImService.genall(im.getImNo());
			}

			try {
				// 收货前生成理货任务
//				yikuService.generateTaskYikuByImNo(linkNo);
			} catch (Exception e) {
				e.printStackTrace();
			}
			// 入厂后更新任务状态
			LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
			qwTask.eq(BusiTaskIm::getLinkNo,linkNo);
			qwTask.eq(BusiTaskIm::getTaskType,CommonConstant.TASK_TYPE_NARU);
			List<BusiTaskIm> taskIms = taskImService.list(qwTask);

			if (taskIms == null || taskIms.size() == 0) {
				throw  new JeecgBootException("S013(10):未找到收货任务");
			}

			BaseBin bin = binService.getByBinNoOrRfid(binNo);
			if (bin == null) {
				throw new JeecgBootException("S013(11):月台不存在!");
			}

			// 车辆入场更新越库任务优先级
			for (BusiTaskIm taskIm : taskIms) {
				if (CommonConstant.STOCK_STATUS_LP.equals(im.getAttr2()) || StringUtils.isBlank(im.getAttr2())) {

					// 根据当前任务的目标存储类型查找越库任务
					LambdaQueryWrapper<BusiTaskIm> qwYk = new LambdaQueryWrapper<>();
					qwYk.eq(BusiTaskIm::getIsYueku,1);
					qwYk.eq(BusiTaskIm::getTaskType,CommonConstant.TASK_TYPE_YUEKU);
					qwYk.eq(BusiTaskIm::getMaterialCode,taskIm.getMaterialCode());
					qwYk.eq(BusiTaskIm::getSupplierCode,taskIm.getSupplierCode());
					qwYk.apply("TASK_NUM > COMPLETE_NUM");
					qwYk.last("ORDER BY cast(priority as  DECIMAL (10, 0)) DESC");
					List<BusiTaskIm> taskYuekus = taskImService.list(qwYk);
					for (BusiTaskIm yueku : taskYuekus) {

						Date planTime = yueku.getOperTime();
						int diffHour = DateUtil.diffHour(now(), planTime);

						LambdaQueryWrapper<BaseYukuConf> qwYueku = new LambdaQueryWrapper<>();
						qwYueku.ge(BaseYukuConf::getMaxTime,diffHour);
						qwYueku.le(BaseYukuConf::getMinTime,diffHour);
						BaseYukuConf yukuConf = yukuConfService.getOne(qwYueku, false);
						String priority = "30";
						if (yukuConf != null) {
							priority = yukuConf.getPriority();
						}
						yueku.setPriority(priority);
						taskImService.updateById(yueku);
					}
				}
				taskIm.setImDate(DateUtils.getDate("yyyy-MM-dd"));
				taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YRC);

				// 更新收货任务的目标储位和源储位
				taskIm.setTarType(bin.getGoodsStorTypeNo());
				taskIm.setTarStorage(bin.getBinNo());
				taskImService.updateById(taskIm);

			}

			busiCarSeq.setPlatformCode(bin.getGoodsStorTypeNo());
			busiCarSeq.setPlatform(bin.getBinNo());
			UpdateWrapper<BusiIm> upIm = new UpdateWrapper<>();
			upIm.eq("im_no",linkNo);
			upIm.set("platform_code",bin.getGoodsStorTypeNo());
			upIm.set("status",status);
			busiImService.update(upIm);
		}
		if(BUSI_CAR_STATUS_YLC.equals(status)){
			busiCarSeq.setActLeaveTime(now());
		}
		busiCarSeqService.updateById(busiCarSeq);
	}

	@Override
	public BigDecimal getWorkTimeSj(String stackNo, String warehouseCode, String taskType) {

		BaseContainerType stack = wmsContainerUtil.getByStackNo(stackNo);

		BigDecimal divide = BigDecimal.ONE;
		if (stack != null) {
			BaseWorkTime workTime = wmsRedisUtil.queryWorkTime(stack.getContainerNo(), stack.getContainerType(), taskType);

			// 每工时能做的基础数量
			BigDecimal hour = workTime.getStandardHour();

			// 根据计划数量计算工时数量
			divide = BigDecimal.ONE.divide(hour,BigDecimal.ROUND_CEILING, RoundingMode.DOWN);

			ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(warehouseCode);

			divide = new BigDecimal(WmsUtil.computeWorkHours(whControl.getTimeUnit(), divide));
		}
		return divide;
	}

	@Override
	public List<String> getUserName(String warehouseCode) {
		return busiImMapper.getUserName(warehouseCode);
	}

	@Override
	public List<BusiImInfo> getImInfoList(Integer pageSize,String shPlace,String isSync,String isSync1) {
		return busiImMapper.getImInfoList(pageSize,shPlace,isSync,isSync1);
	}




	/**
	 * 通过计划数量，物料件号，仓库编号 获取工时 分
 	 */
	@Override
	public BigDecimal getWorkTime(BigDecimal planNum,String materialCode,String warehouseCode,String operType){

		BaseGoods goods = wmsGoodsUtil.getGoods(materialCode) ;
		String MaterialType = null;
		if (goods != null) {
			MaterialType = goods.getMaterialType();
		}

		BaseWorkTime workTime = wmsRedisUtil.queryWorkTime(materialCode, MaterialType, operType);
		// 每工时能做的基础数量
		BigDecimal hour = workTime.getStandardHour();

		// 根据计划数量计算工时数量
		BigDecimal divide = planNum.divide(hour,BigDecimal.ROUND_CEILING, RoundingMode.DOWN);

		ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(warehouseCode);

		divide = new BigDecimal(WmsUtil.computeWorkHours(whControl.getTimeUnit(), divide));
		return divide;
	}

	@Override
	@Transactional
	public void updateMain(BusiIm busiIm,List<BusiImInfo> busiImInfoList) {
		busiImMapper.updateById(busiIm);
		sysDataLogService.addDataLog(busiIm);

		try {
			LambdaUpdateWrapper<BusiCarSeq> upCar = new LambdaUpdateWrapper<>();
			upCar.eq(BusiCarSeq::getLinkNo,busiIm.getImNo());
			upCar.set(BusiCarSeq::getCarNo,busiIm.getCarNo());
			upCar.set(BusiCarSeq::getDriver,busiIm.getDriver());
			upCar.set(BusiCarSeq::getDriverTel,busiIm.getDriverTel());
			upCar.set(BusiCarSeq::getPlatformCode,busiIm.getPlatformCode());
			carSeqService.update(upCar);
		}catch (Exception e){}
//		sysDataLogService.addDataLog(upCar);

		//1.先删除子表数据
//		busiImInfoMapper.deleteByMainId(busiIm.getId());

		//2.子表数据重新插入
		if(busiImInfoList!=null && busiImInfoList.size()>0) {
			for(BusiImInfo entity:busiImInfoList) {
				//外键设置
				entity.setImNo(busiIm.getImNo());
				if (wmsCheckUtil.getProdHL()){
					busiImInfoService.saveOrUpdate(entity);
				}else {
					busiImInfoMapper.updateById(entity);
				}
				sysDataLogService.addDataLog(entity);

			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		busiImInfoMapper.deleteByMainId(id);
		busiImMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			busiImInfoMapper.deleteByMainId(id.toString());
			busiImMapper.deleteById(id);
		}
	}

	/**
	 * 删除通过入库订单生成的相关信息
	 * @param imNo
	 */
	public void deleteGenerateInfo(String imNo){
		carSeqService.deleteByImNo(imNo);

		taskImHisService.deleteByImNo(imNo);

		taskImService.deleteByImNo(imNo);

		resourcePlanService.deleteByImNo(imNo);
	}

	@Override
	@Transactional
	public void closeIm(BusiIm busiIm) {
		log.info("开始执行入库预约取消操作，入库单号：{}", busiIm.getImNo());
		
		// 更新入库预约状态为已取消
		LambdaUpdateWrapper<BusiIm> wrapper = new LambdaUpdateWrapper<>();
		wrapper.eq(BusiIm::getImNo, busiIm.getImNo());
		wrapper.set(BusiIm::getStatus, TASK_DAYPLAN_STATUS_YQX);
		boolean update = this.update(wrapper);
		
		if (update) {
			// 获取入库预约详情
			LambdaQueryWrapper<BusiImInfo> imInfoWrapper = new LambdaQueryWrapper<>();
			imInfoWrapper.eq(BusiImInfo::getImNo, busiIm.getImNo());
			List<BusiImInfo> imInfoList = busiImInfoService.list(imInfoWrapper);
			
			// 处理每个入库详情对应的采购订单
			for (BusiImInfo imInfo : imInfoList) {
				// 获取关联的采购订单行项目
				String lineItemNo = imInfo.getLineItemNo();
				if (StringUtils.isNotBlank(lineItemNo)) {
					BusiPoI poI = busiPoIService.getById(lineItemNo);
					if (poI != null) {
						// 还原采购订单的已清数量
						BigDecimal planNum = imInfo.getPlanNum();
						BigDecimal currentYqNum = poI.getYqNum() != null ? poI.getYqNum() : BigDecimal.ZERO;
						BigDecimal newYqNum = currentYqNum.subtract(planNum);
						if (newYqNum.compareTo(BigDecimal.ZERO) < 0) {
							newYqNum = BigDecimal.ZERO;
						}
						poI.setYqNum(newYqNum);
						busiPoIService.updateById(poI);
						
						log.info("采购订单行项目 {} 已清数量已还原，减少数量：{}", lineItemNo, planNum);
						
						// 检查采购订单是否所有行项目都已取消
						String poNo = poI.getPoNo();
						LambdaQueryWrapper<BusiPoI> poIWrapper = new LambdaQueryWrapper<>();
						poIWrapper.eq(BusiPoI::getPoNo, poNo);
						poIWrapper.ne(BusiPoI::getStatus, TASK_DAYPLAN_STATUS_YQX);
						int count = busiPoIService.count(poIWrapper);
						if (count == 0) {
							// 所有行项目都已取消，更新采购订单状态
							LambdaUpdateWrapper<BusiPoH> poHWrapper = new LambdaUpdateWrapper<>();
							poHWrapper.eq(BusiPoH::getPoNo, poNo);
							poHWrapper.set(BusiPoH::getStatus, TASK_DAYPLAN_STATUS_YQX);
							busiPoHService.update(poHWrapper);
							log.info("采购订单 {} 所有行项目已取消，更新状态为已取消", poNo);
						}
					}
				}
			}
			
			// 删除相关生成的信息
			deleteGenerateInfo(busiIm.getImNo());
			log.info("入库预约取消操作完成，入库单号：{}", busiIm.getImNo());
		} else {
			log.error("入库预约取消失败，入库单号：{}", busiIm.getImNo());
			throw new JeecgBootException("C093(50):入库主表-关闭,[id:%s]关闭订单失败!", busiIm.getId());
		}
	}

}
