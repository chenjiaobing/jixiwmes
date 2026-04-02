package com.base.modules.jeeoms.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.util.DateUtils;
import com.base.modules.jeeoms.entity.BaseBomChildren;
import com.base.modules.jeeoms.entity.OmsBusiIm;
import com.base.modules.jeeoms.entity.OmsBusiImInfo;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.mapper.OmsBusiImInfoMapper;
import com.base.modules.jeeoms.mapper.OmsBusiImMapper;
import com.base.modules.jeeoms.service.IOmsBusiImService;
import com.base.modules.jeeoms.util.CreateOrderNum;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseSupplyVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiImInfoVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiImPageVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * @Description: oms_busi_im
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
@Service
public class OmsBusiImServiceImpl extends ServiceImpl<OmsBusiImMapper, OmsBusiIm> implements IOmsBusiImService {

	@Autowired
	private OmsBusiImMapper omsBusiImMapper;
	@Autowired
	private OmsBusiImInfoMapper omsBusiImInfoMapper;

	@Autowired
	private WmsFeign wmsFeign;

	@Override
	@Transactional
	public void saveMain(OmsBusiIm omsBusiIm, List<OmsBusiImInfo> omsBusiImInfoList) {
		String today = DateUtils.date2Str(new SimpleDateFormat("yyyy-MM-dd"));
		List<OmsBusiIm> list = omsBusiImMapper.listOrderNum(today);
		Integer max = 0;
		if (CollectionUtil.isNotEmpty(list)) {
			List<Integer> list1 = new ArrayList<>();
			for (OmsBusiIm omsBusiIm1 : list) {
				String orderCode = omsBusiIm1.getImNo();
				String s = StringUtils.split(orderCode, "-")[1];
				Integer integer = Convert.toInt(s);
				list1.add(integer);
			}
			max = Collections.max(list1);
		}
		String orderNum = CreateOrderNum.createOrderNum(omsBusiIm.getOmsOrderType(), max);
		omsBusiIm.setImNo(orderNum);
		// TODO: OMS 2022/8/18 启用编码配置类参考WMS

		omsBusiImMapper.insert(omsBusiIm);
		if(omsBusiImInfoList!=null && omsBusiImInfoList.size()>0) {
			for(OmsBusiImInfo entity:omsBusiImInfoList) {
				//外键设置
				entity.setImNo(omsBusiIm.getImNo());
				omsBusiImInfoMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OmsBusiIm omsBusiIm,List<OmsBusiImInfo> omsBusiImInfoList) {
		omsBusiImMapper.updateById(omsBusiIm);

		//1.先删除子表数据
		omsBusiImInfoMapper.deleteByMainId(omsBusiIm.getImNo());

		//2.子表数据重新插入
		if(omsBusiImInfoList!=null && omsBusiImInfoList.size()>0) {
			for(OmsBusiImInfo entity:omsBusiImInfoList) {
				//外键设置
				entity.setImNo(omsBusiIm.getImNo());
				omsBusiImInfoMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		OmsBusiIm omsBusiIm = omsBusiImMapper.selectById(id);
		omsBusiImInfoMapper.deleteByMainId(omsBusiIm.getImNo());
		omsBusiImMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			OmsBusiIm omsBusiIm = omsBusiImMapper.selectById(id);
			omsBusiImInfoMapper.deleteByMainId(omsBusiIm.getImNo());
			omsBusiImMapper.deleteById(id);
		}
	}

	@Override
	public Result<?> createInReservation(OmsBusiIm omsBusiIm, List<OmsBusiImInfo> omsBusiImInfo) {

		BusiImPageVo busiImPageVo = new BusiImPageVo();
		/**预计到货时间*/
		busiImPageVo.setExpectTime(omsBusiIm.getExpectTime());
		/**优先级*/
		busiImPageVo.setPriority("0");
		/**仓库编号*/
		busiImPageVo.setWarehouseCode(omsBusiIm.getWarehouseCode());
		/**订单类型*/
		busiImPageVo.setOrderType(omsBusiIm.getOrderType());
		/**货物来源*/
		busiImPageVo.setShPlace(omsBusiIm.getShPlace());
		/**供应商编码*/
		busiImPageVo.setSupplierCode(omsBusiIm.getOmsSuplyCode());
		/**理货维度*/
		busiImPageVo.setTallyType(omsBusiIm.getTallyType());
		/**司机*/
		busiImPageVo.setDriver(omsBusiIm.getDriver());
		/**司机电话*/
		busiImPageVo.setDriverTel(omsBusiIm.getDriverTel());
		/**车号*/
		busiImPageVo.setCarNo(omsBusiIm.getCarNo());
		//获取供应商
		Result<?> result = wmsFeign.listbaseSupply(omsBusiIm.getOmsSuplyCode());
		if (result.getCode()==200){
			BaseSupplyVo baseSupplyVo = JSON.parseObject(result.getResult().toString(), BaseSupplyVo.class);
			if (baseSupplyVo!=null){
				/**供应商编码*/
				busiImPageVo.setSupplierCode(baseSupplyVo.getSupplyNo());
				/**供应商名称*/
				busiImPageVo.setSupplierName(baseSupplyVo.getSupplyZhName());
			}
		}
		List<BusiImInfoVo> busiImInfoVos = new ArrayList<>();
		for (OmsBusiImInfo omsBusiImInfo1 : omsBusiImInfo) {
//			String seq=omsBusiImMapper.selectBaseBom(omsBusiImInfo1.getMaterialCode(),"system2022");
			List<BaseBomChildren> baseBomChildren = omsBusiImMapper.selectBomb(omsBusiImInfo1.getMaterialCode());
			if(CollectionUtil.isNotEmpty(baseBomChildren)){
				for (BaseBomChildren baseBomChild : baseBomChildren) {
					BusiImInfoVo busiImInfoVo = new BusiImInfoVo();
					String materialCode = omsBusiImMapper.selectGoodsNo(omsBusiImInfo1.getMaterialCode());
					/**物料件号*/
					busiImInfoVo.setMaterialCode(baseBomChild.getSonNo1());
					/**物料名称*/
					busiImInfoVo.setMaterialName(baseBomChild.getGoodsZhName());
					/**计划数量*/
					BigDecimal bigDecimal = new BigDecimal(baseBomChild.getBomNum());
					BigDecimal multiply = bigDecimal.multiply(omsBusiImInfo1.getPlanNum());
					busiImInfoVo.setPlanNum(NumberUtil.toBigDecimal(multiply));
					/**物料单位*/
					busiImInfoVo.setUnit(omsBusiImInfo1.getUnit());
					/**是否免检*/
					busiImInfoVo.setMianjianType(omsBusiImInfo1.getMianjianType());
					/**是否退货*/
					busiImInfoVo.setIsReturn(omsBusiImInfo1.getIsReturn());
					busiImInfoVo.setBatchNo(omsBusiImInfo1.getBatchNo());
					/**箱数*/
					busiImInfoVo.setBoxNum(omsBusiImInfo1.getBoxNum());
					/**来料类型*/
					busiImInfoVo.setImGoodsType(omsBusiImInfo1.getImGoodsType());
					/**收货计划单号*/
					busiImInfoVo.setImNo(omsBusiImInfo1.getImNo());
					/**箱数量*/
					busiImInfoVo.setBoxCount(omsBusiImInfo1.getBoxCount());
					/**托数*/
					busiImInfoVo.setStockCount(omsBusiImInfo1.getStockCount());
					/**每托数量*/
					busiImInfoVo.setStockNum(omsBusiImInfo1.getStockNum());
					/**生产日期*/
					busiImInfoVo.setProductionTime(omsBusiImInfo1.getProductionTime());
					busiImInfoVos.add(busiImInfoVo);
				}
			}else {
				BusiImInfoVo busiImInfoVo = new BusiImInfoVo();
				/**物料件号*/
				busiImInfoVo.setMaterialCode(omsBusiImInfo1.getMaterialCode());
				/**物料名称*/
				busiImInfoVo.setMaterialName(omsBusiImInfo1.getMaterialName());
				/**计划数量*/
				busiImInfoVo.setPlanNum(NumberUtil.toBigDecimal(omsBusiImInfo1.getPlanNum()));
				/**物料单位*/
				busiImInfoVo.setUnit(omsBusiImInfo1.getUnit());
				/**是否免检*/
				busiImInfoVo.setMianjianType(omsBusiImInfo1.getMianjianType());
				/**是否退货*/
				busiImInfoVo.setIsReturn(omsBusiImInfo1.getIsReturn());
				busiImInfoVo.setBatchNo(omsBusiImInfo1.getBatchNo());
				/**箱数*/
				busiImInfoVo.setBoxNum(omsBusiImInfo1.getBoxNum());
				/**来料类型*/
				busiImInfoVo.setImGoodsType(omsBusiImInfo1.getImGoodsType());
				/**收货计划单号*/
				busiImInfoVo.setImNo(omsBusiImInfo1.getImNo());
				/**箱数量*/
				busiImInfoVo.setBoxCount(omsBusiImInfo1.getBoxCount());
				/**托数*/
				busiImInfoVo.setStockCount(omsBusiImInfo1.getStockCount());
				/**每托数量*/
				busiImInfoVo.setStockNum(omsBusiImInfo1.getStockNum());
				/**生产日期*/
				busiImInfoVo.setProductionTime(omsBusiImInfo1.getProductionTime());
				busiImInfoVos.add(busiImInfoVo);
			}
		}
		busiImPageVo.setBusiImInfoList(busiImInfoVos);
		return wmsFeign.addbusiIm(busiImPageVo);
	}
}
