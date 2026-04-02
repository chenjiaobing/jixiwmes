package com.base.modules.jeeoms.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.*;
import com.base.modules.jeeoms.fedexEntity.PlaceAnOrder;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.mapper.OmsBusiImMapper;
import com.base.modules.jeeoms.mapper.OmsOrderDealDetailMapper;
import com.base.modules.jeeoms.mapper.OmsOrderDealMapper;
import com.base.modules.jeeoms.service.*;
import com.base.modules.jeeoms.upsEntity.Fedexpickup;
import com.base.modules.jeeoms.upsEntity.OmsUpsRequest;
import com.base.modules.jeeoms.upsEntity.UpsAddressValidation;
import com.base.modules.jeeoms.util.CreateOrderNum;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiOmInfoVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiOmPageVo;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @Description: 拆单合单
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
@Service
public class OmsOrderDealServiceImpl extends ServiceImpl<OmsOrderDealMapper, OmsOrderDeal> implements IOmsOrderDealService {

	@Autowired
	private OmsOrderDealMapper omsOrderDealMapper;
	@Autowired
	private OmsOrderDealDetailMapper omsOrderDealDetailMapper;
	@Autowired
	private IOmsOrderDealService omsOrderDealService;
	@Autowired
	private IOmsOrderDealDetailService omsOrderDealDetailService;

	@Autowired
	private WmsFeign wmsFeign;

	@Autowired
	private IOmsExpressplatformAccountService omsExpressplatformAccountService;

	@Autowired
	private UpsAddressValidation upsAddressValidation;

	@Autowired
	private OmsUpsRequest omsUpsRequest;
	@Autowired
	private Fedexpickup fedexpickup;

	@Autowired
	private OmsBusiImMapper omsBusiImMapper;
	@Override
	@Transactional
	public void saveMain(OmsOrderDeal omsOrderDeal, List<OmsOrderDealDetail> omsOrderDealDetailList) {
		String today = DateUtils.date2Str(new SimpleDateFormat("yyyy-MM-dd"));
		List<OmsOrderDeal> list = omsOrderDealMapper.listOrderNum(today);
		Integer max = 0;
		if (CollectionUtil.isNotEmpty(list)) {
			List<Integer> list1 = new ArrayList<>();
			for (OmsOrderDeal noticeH : list) {
				String orderCode = noticeH.getOmsOrderCode();
				String s = StringUtils.split(orderCode, "-")[1];
				Integer integer = Convert.toInt(s);
				list1.add(integer);
			}
			max = Collections.max(list1);
		}
		String orderNum = CreateOrderNum.createOrderNum(omsOrderDeal.getOmsOrderType(), max);
		omsOrderDeal.setOmsOrderCode(orderNum);
		omsOrderDealMapper.insert(omsOrderDeal);
		if (omsOrderDealDetailList != null && omsOrderDealDetailList.size() > 0) {
			for (OmsOrderDealDetail entity : omsOrderDealDetailList) {
				entity.setId("");
				//外键设置
				entity.setOmsOrderCode(omsOrderDeal.getOmsOrderCode());
				omsOrderDealDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OmsOrderDeal omsOrderDeal,List<OmsOrderDealDetail> omsOrderDealDetailList) {
		omsOrderDealMapper.updateById(omsOrderDeal);

		//1.先删除子表数据
		omsOrderDealDetailMapper.deleteByMainId(omsOrderDeal.getOmsOrderCode());

		//2.子表数据重新插入
		if(omsOrderDealDetailList!=null && omsOrderDealDetailList.size()>0) {
			for(OmsOrderDealDetail entity:omsOrderDealDetailList) {
				//外键设置
				entity.setOmsOrderCode(omsOrderDeal.getOmsOrderCode());
				omsOrderDealDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		OmsOrderDeal omsOrderDeal = omsOrderDealMapper.selectById(id);
		omsOrderDealDetailMapper.deleteByMainId(omsOrderDeal.getOmsOrderCode());
		omsOrderDealMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			OmsOrderDeal omsOrderDeal = omsOrderDealMapper.selectById(id);
			omsOrderDealDetailMapper.deleteByMainId(omsOrderDeal.getOmsOrderCode());
			omsOrderDealMapper.deleteById(id);
		}
	}

	public Result<?> addBusiOms(String id,
								String omsExpressAccount,
								String omsAreaCode,
								String omsReceiverAddr,
								String omsShipToZipCode,
								String omsShipToStateCode,
								String  homeDelivery,
								List<OmsOrderDeal> omsOrderDealList,
								String  DimensionsLong,
								String  DimensionsWide,
								String  DimensionsHigh,
								String  DimensionUnit,
								String  omsExpressWeight,
								String  weightUnit
	){


		//大于5条数据 开启一个线程池
		int in = (int) Math.floor(omsOrderDealList.size() / 2);
		ExecutorService executor = Executors.newFixedThreadPool(omsOrderDealList.size()<=3?2:in);
		//计数器，初始为需要插入的数据集的条数
		CountDownLatch countDownLatch = new CountDownLatch(omsOrderDealList.size());
		//出现异常返回
		final int[] flag = {0};

		long startTime = System.currentTimeMillis();
		try{
			for(OmsOrderDeal omsOrderDeals: omsOrderDealList) {
				LambdaQueryWrapper<OmsExpressplatformAccount> queryWrapper = new LambdaQueryWrapper();
				queryWrapper.eq(OmsExpressplatformAccount::getOmsExpressAccount,omsExpressAccount);
				OmsExpressplatformAccount one = omsExpressplatformAccountService.getOne(queryWrapper,false);
				//地址验证
				String Addr1 = omsOrderDeals.getOmsReceiverAddr(); // 街道地址
				String Addr2 = omsOrderDeals.getOmsReceiverCity(); // 城市
				String Addr3 = omsOrderDeals.getOmsReceiverProvince(); // 州代码
				String Addr4 = omsOrderDeals.getOmsShipToZipCode(); // 邮箱
				String Addr5 = omsOrderDeals.getOmsReceiverCountry(); // 国家代码
				executor.execute(() -> {
					try{
						if(one.getOmsExpressCode().equals("Fedex")){
							try {
								if(omsShipToZipCode!=null){
									String addressUrl = "http://localhost:8082/util/sap/FedexUtils/address";
									JSONArray key2 = fedexpickup.addressFedex(Addr1, Addr2, Addr3, Addr4, Addr5, addressUrl,one);
									Map<String,Object> map=new HashMap<>();
									for (int i2 = 0; i2 < key2.size(); i2++) {
										JSONObject jsonObject = key2.getJSONObject(i2);
										map.put(jsonObject.get("name").toString(), jsonObject.get("value"));
									}
									if (map.get("StreetAddress")==null){
										throw new RuntimeException("地址错误");
									}
									//Fedex下单接口
									JSONObject transfer = null;
									PlaceAnOrder placeanorder = fedexpickup.FedexOrderFields(
											omsOrderDeals, // 订单信息
											homeDelivery,  // 空运or陆运
											one, 			// 快递账号信息
											DimensionsLong, // 包裹尺寸长
											DimensionsWide, // 包裹尺寸宽
											DimensionsHigh, // 包裹尺寸高
											DimensionUnit,   // 包裹尺寸单位
											omsExpressWeight,   // 包裹尺寸单位
											weightUnit   // 包裹尺寸单位
									);
									if(placeanorder == null){
										throw new RuntimeException("仓库未查到");
									}
									if(homeDelivery.equals("Fedex Express")){
										String pickupUrl = "http://localhost:8082/util/sap/FedexUtilsxd/ProcessShipment";
										transfer = fedexpickup.transfer(pickupUrl, (JSONObject) JSONObject.toJSON(placeanorder));
									}else{
										String pickupUrl = "http://localhost:8082/util/sap/FedexUtilsGround/ProcessShipment";
										transfer = fedexpickup.transfer(pickupUrl,(JSONObject) JSONObject.toJSON(placeanorder));
									}
									fedexpickup.FedexOrderSuccess(transfer, omsOrderDeals, one,homeDelivery);
								}
							}catch (Exception e){
								throw new RuntimeException("地址错误");
							}
						}else if("UPS".equals(one.getOmsExpressCode())){
//							UPS地址验证
							one.setOmsAddrUrl("https://wwwcie.ups.com/api/addressvalidation/v1/3"); // 地址验证接口
							one.setOmsTokenUrl("https://wwwcie.ups.com/security/v1/oauth/token"); // 获取TOKEN接口
							one.setOmsPickupUrl("https://wwwcie.ups.com/api/freight/v1/shipments/" + homeDelivery); // 下单接口
							one.setOmsGrantType("client_credentials"); // 创建类型
							//	one.setOmsAppkey("YkdG2aDmUCbRb3HM9AXLa54wAsQHCvMYH44U2mSASETn4GTS"); // Client ID
							//	one.setOmsAppsecret("pCHPgQ4oXLJhuYODTAB7GAN7iKwmn4fAdGXRQp3f04rqxVoKMZPRFjMbSM3qTp4q"); // Client Secret
							Result<?> result = upsAddressValidation.upsAddrAuth(Addr1, Addr2, Addr3, Addr4, Addr5, one,omsOrderDeals);
							try {
								JSONObject parse = (JSONObject) JSONObject.parse(result.getResult().toString());
								if(parse.get("Candidate")==null || parse.get("Candidate")==""){
									throw new RuntimeException("地址错误");
								}
								//下单数据拼接
								Map map = omsUpsRequest.upsCreatePickup(
										one,
										omsOrderDeals,
										DimensionsLong, // 包裹尺寸长
										DimensionsWide, // 包裹尺寸宽
										DimensionsHigh, // 包裹尺寸高
										DimensionUnit   // 包裹尺寸单位
								);
								Map freightShipResponse = (Map) map.get("FreightShipResponse"); //解析返回的数据
								JSONObject ShipmentResults= (JSONObject) JSONObject.parse(freightShipResponse.get("ShipmentResults").toString());
								omsUpsRequest.UPSOrderSuccess(ShipmentResults, omsOrderDeals, one, homeDelivery);
							}catch (Exception e){
								throw new RuntimeException("地址错误");
							}
						}

//						return add;
					}catch (Exception e){

					}finally {
						//计数器减一
						countDownLatch.countDown();
					}
				});
//				if(aBoolean == false){
//					throw new RuntimeException("下单失败，请排查参数");
//				}
				Result<?> result = this.PushWMS(id, one);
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
		return Result.OK();
	}


	public Result<?> PushWMS(String id,OmsExpressplatformAccount one) {
		// 查询订单信息
		OmsOrderDeal omsOrderDeal = omsOrderDealService.getById(id);
		List<OmsOrderDealDetail> omsOrderDealDetails = omsOrderDealDetailService.selectByMainId(omsOrderDeal.getOmsOrderCode());//子表
		//
		BusiOmPageVo busiOmPageVo = new BusiOmPageVo();
		busiOmPageVo.setPlanTime(new Date());
		busiOmPageVo.setPlanUser(omsOrderDeal.getOmsOrderCode());
		busiOmPageVo.setWarehouseCode(omsOrderDeal.getWarehouseCode());//仓库编号
		busiOmPageVo.setOmsReceiverAddr(omsOrderDeal.getOmsReceiverAddr());//收货人详细地址
		busiOmPageVo.setOmsShipmentsTrackingNumber(omsOrderDeal.getOmsShipmentsTrackingNumber());//发货快递单号
		busiOmPageVo.setRemark(omsOrderDeal.getOmsExpressRemark());//快递备注

		List<BusiOmInfoVo> busiOmInfoVos = new ArrayList<>();
		for (OmsOrderDealDetail omsOrderDealDetail : omsOrderDealDetails) {
			BusiOmInfoVo busiOmInfoVo = new BusiOmInfoVo();

			busiOmInfoVo.setCreateTime(omsOrderDeal.getCreateTime()); // 创建时间
			busiOmInfoVo.setCreateBy(omsOrderDealDetail.getCreateBy());// 创建人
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
				busiOmInfoVo.setSupplierCode(dataisolation.getSupplyNo()); // 供应商编码
				busiOmInfoVo.setSupplierName(dataisolation.getSupplyNo()); // 供应商名称
			}

			// 查询BOM
			String seq = omsBusiImMapper.selectBaseBom(omsOrderDealDetail.getOmsGoodsCode(),omsOrderDeal.getOmsSuplyCode());
			List<BaseBomChildren> baseBomChildren = omsBusiImMapper.selectBomb(seq);
			// 判断此物料是否有BOM
			if (CollectionUtil.isNotEmpty(baseBomChildren)){
				for (BaseBomChildren baseBomChild : baseBomChildren) {
					BusiOmInfoVo busiOmInfoVo2 = new BusiOmInfoVo();
					BeanUtils.copyProperties(busiOmInfoVo, busiOmInfoVo2);

					busiOmInfoVo.setMaterialCode(baseBomChild.getSonNo1()); // 物料编码
					busiOmInfoVo.setMaterialName(baseBomChild.getGoodsZhName()); // 物料名称
					BigDecimal bomNum = NumberUtil.toBigDecimal(baseBomChild.getBomNum());

					BigDecimal bigDecimal = NumberUtil.toBigDecimal(omsOrderDealDetail.getOmsBuyorderNumber());
					BigDecimal multiply = bigDecimal.multiply(bomNum);
					busiOmInfoVo2.setPlanNum(multiply);   // 数量
					busiOmInfoVos.add(busiOmInfoVo2);
				}
			}else {
				busiOmInfoVo.setMaterialCode(omsOrderDealDetail.getOmsGoodsCode()); // 物料编码
				busiOmInfoVo.setMaterialName(""); // 物料名称
				busiOmInfoVo.setPlanNum(NumberUtil.toBigDecimal(omsOrderDealDetail.getOmsBuyorderNumber()));   // 数量
				busiOmInfoVos.add(busiOmInfoVo);
			}
		}
		busiOmPageVo.setBusiOmInfoList(busiOmInfoVos);
		Result<?> add = wmsFeign.addbusiOms(busiOmPageVo);
		if (StringUtil.isNotEmpty(add.getCode()) && add.getCode() == 200){
			omsOrderDeal.setOmsShipmentsTrackingName(one.getOmsExpressCode());
			omsOrderDeal.setOmsShipmentsPerson(omsOrderDeal.getCreateBy());
			omsOrderDeal.setOmsShipmentsStatus("发货中");
			omsOrderDeal.setOmsShipmentsTime(DateUtil.format(new Date(),"yyyy-MM-dd"));
			omsOrderDealService.updateById(omsOrderDeal);
			return Result.OK();
		}else {
			return Result.error("");
		}
	}
}
