package com.base.boot.basecloud.wms.basic.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.WmsProduct;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.Hl.service.impl.WmsProductServiceImpl;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.service.ISysDictItemService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.service.ISysDictService;
import com.base.boot.basecloud.wms.basic.entity.*;
import com.base.boot.basecloud.wms.basic.mapper.*;
import com.base.boot.basecloud.wms.basic.service.IBaseBinService;
import com.base.boot.basecloud.wms.basic.service.IBaseContainerTypeService;
import com.base.boot.basecloud.wms.basic.service.IBaseGoodsService;
import com.base.boot.basecloud.wms.busi.entity.SXOnlineFive;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.wms.util.WmsCheckUtil;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.wms.util.WmsGoodsUtil;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;
import java.util.Objects;

/**
 * @Description: 物料资料(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseGoodsServiceImpl extends ServiceImpl<BaseGoodsMapper, BaseGoods> implements IBaseGoodsService {

	@Autowired
	private BaseGoodsMapper baseGoodsMapper;
	@Autowired
	private BaseGoodsStorMapper baseGoodsStorMapper;
	@Autowired
	private BaseGoodsSupplyMapper baseGoodsSupplyMapper;
	@Autowired
	private BaseGoodsChangeUnitMapper baseGoodsChangeUnitMapper;
	@Autowired
	private BaseGoodsTransportStorMapper baseGoodsTransportStorMapper;
// @Deprecated - 缺失的依赖，待实现 Feign Client
//  	@Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	private WmsGoodsUtil wmsGoodsUtil;
	@Autowired
	private IBaseContainerTypeService iBaseContainerTypeService;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	@Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	private WmsCheckUtil wmsCheckUtil;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	@Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	private WmsProductServiceImpl wmsProductService;

	@Override
	public List<SXOnlineFive> queryOnlineFiveList(SXOnlineFive busiStock) {
		return baseGoodsMapper.queryOnlineFiveList(busiStock);
	}

	@Override
	@Transactional
	public void saveMain(BaseGoods baseGoods, List<BaseGoodsStor> baseGoodsStorList,List<BaseGoodsSupply> baseGoodsSupplyList,List<BaseGoodsChangeUnit> baseGoodsChangeUnitList,List<BaseGoodsTransportStor> baseGoodsTransportStorList) {
		baseGoodsMapper.insert(baseGoods);
		if (wmsCheckUtil.getProdHL() && StringUtil.isEmpty(baseGoods.getAttr2())){
			LambdaUpdateWrapper<WmsProduct> productLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
			productLambdaUpdateWrapper.eq(WmsProduct::getProductid,baseGoods.getId());
			//件条形码
			productLambdaUpdateWrapper.set(WmsProduct::getPiecebarcode,baseGoods.getJBar());
			//条条形码
			productLambdaUpdateWrapper.set(WmsProduct::getBarbarcode,baseGoods.getBarCode());
			//托盘码垛数量
			productLambdaUpdateWrapper.set(WmsProduct::getStackqty,baseGoods.getTrayProp());
			//码垛代码
			productLambdaUpdateWrapper.set(WmsProduct::getStackmode,baseGoods.getAttr1());
			//件烟高度
			productLambdaUpdateWrapper.set(WmsProduct::getPheigth,baseGoods.getKhheighs());
			//件烟长度
			productLambdaUpdateWrapper.set(WmsProduct::getPlength,baseGoods.getKhlongs());
			//件烟宽度
			productLambdaUpdateWrapper.set(WmsProduct::getPwidth,baseGoods.getKhwidths());
			//小车压烟速度
			productLambdaUpdateWrapper.set(WmsProduct::getPressspeed,baseGoods.getPressspeed());
			//小车推烟速度
			productLambdaUpdateWrapper.set(WmsProduct::getPushspeed,baseGoods.getPushspeed());
			//小车行走速度
			productLambdaUpdateWrapper.set(WmsProduct::getRunspeed,baseGoods.getRunspeed());
			//条烟高度
			productLambdaUpdateWrapper.set(WmsProduct::getTheight,baseGoods.getHeighs());
			//条烟长度
			productLambdaUpdateWrapper.set(WmsProduct::getTlength,baseGoods.getLongs());
			//条烟宽度
			productLambdaUpdateWrapper.set(WmsProduct::getTwidth,baseGoods.getWidths());
			//件烟列数
			productLambdaUpdateWrapper.set(WmsProduct::getColumns,baseGoods.getColumns());
			//列条数
			productLambdaUpdateWrapper.set(WmsProduct::getNumofcolumns,baseGoods.getNumofcolumns());
			wmsProductService.update(productLambdaUpdateWrapper);
		}
		if(baseGoodsStorList!=null && baseGoodsStorList.size()>0) {
			for(BaseGoodsStor entity:baseGoodsStorList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				baseGoodsStorMapper.insert(entity);
			}
		}
		if(baseGoodsSupplyList!=null && baseGoodsSupplyList.size()>0) {
			for(BaseGoodsSupply entity:baseGoodsSupplyList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				if (wmsCheckUtil.getProdHL()){
					entity.setWarehouseCode("A0000001");
				}
				baseGoodsSupplyMapper.insert(entity);
			}
		}
		if(baseGoodsChangeUnitList!=null && baseGoodsChangeUnitList.size()>0) {
			for(BaseGoodsChangeUnit entity:baseGoodsChangeUnitList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				baseGoodsChangeUnitMapper.insert(entity);
			}
		}
		if(baseGoodsTransportStorList!=null && baseGoodsTransportStorList.size()>0) {
			for(BaseGoodsTransportStor entity:baseGoodsTransportStorList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				baseGoodsTransportStorMapper.insert(entity);
			}
		}else {
			//未添加物料运输存储自动生成
			wmsGoodsUtil.allInstall(baseGoods,baseGoodsSupplyList);
		}
	}







	@Override
	@Transactional
	public void updateMain(BaseGoods baseGoods,List<BaseGoodsStor> baseGoodsStorList,List<BaseGoodsSupply> baseGoodsSupplyList,List<BaseGoodsChangeUnit> baseGoodsChangeUnitList,List<BaseGoodsTransportStor> baseGoodsTransportStorList) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseGoodsStorMapper.deleteByMainIdOracle(baseGoods.getId());
			baseGoodsSupplyMapper.deleteByMainIdOracle(baseGoods.getId());
			baseGoodsChangeUnitMapper.deleteByMainIdOracle(baseGoods.getId());
			baseGoodsTransportStorMapper.deleteByMainIdOracle(baseGoods.getId());
		}else {
			//1.先删除子表数据
			baseGoodsStorMapper.deleteByMainId(baseGoods.getId());
			baseGoodsSupplyMapper.deleteByMainId(baseGoods.getId());
			baseGoodsChangeUnitMapper.deleteByMainId(baseGoods.getId());
			baseGoodsTransportStorMapper.deleteByMainId(baseGoods.getId());
		}
		baseGoodsMapper.updateById(baseGoods);
//		if (wmsCheckUtil.getProdHL()){
//			WmsProduct wmsProduct = new WmsProduct();
//			wmsProduct.setProductid(baseGoods.getId());
//			wmsProduct.setPwidth("10");
//			wmsProductService.saveOrUpdate(wmsProduct);
//		}

		//2.子表数据重新插入
		if(baseGoodsStorList!=null && baseGoodsStorList.size()>0) {
			for(BaseGoodsStor entity:baseGoodsStorList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				baseGoodsStorMapper.insert(entity);
			}
		}
		if(baseGoodsSupplyList!=null && baseGoodsSupplyList.size()>0) {
			for(BaseGoodsSupply entity:baseGoodsSupplyList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				baseGoodsSupplyMapper.insert(entity);
			}
		}
		if(baseGoodsChangeUnitList!=null && baseGoodsChangeUnitList.size()>0) {
			for(BaseGoodsChangeUnit entity:baseGoodsChangeUnitList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				baseGoodsChangeUnitMapper.insert(entity);
			}
		}
		if(baseGoodsTransportStorList!=null && baseGoodsTransportStorList.size()>0) {
			for(BaseGoodsTransportStor entity:baseGoodsTransportStorList) {
				//外键设置
				entity.setMaterialCode(baseGoods.getMaterialCode());
				entity.setMaterialName(baseGoods.getMaterialName());
				baseGoodsTransportStorMapper.insert(entity);
			}
		}
	}
	@Override
	@Transactional
	public void updateGoodsDel (String materialCode,String stat){
		baseGoodsMapper.updateGoodsDel(materialCode,stat);

	}

	@Override
	@Transactional
	public void delMain(String id) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseGoodsStorMapper.deleteByMainIdOracle(id);
			baseGoodsSupplyMapper.deleteByMainIdOracle(id);
			baseGoodsChangeUnitMapper.deleteByMainIdOracle(id);
			baseGoodsTransportStorMapper.deleteByMainIdOracle(id);
		}else {
			baseGoodsStorMapper.deleteByMainId(id);
			baseGoodsSupplyMapper.deleteByMainId(id);
			baseGoodsChangeUnitMapper.deleteByMainId(id);
			baseGoodsTransportStorMapper.deleteByMainId(id);
		}
		baseGoodsMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
				baseGoodsStorMapper.deleteByMainIdOracle(id.toString());
				baseGoodsSupplyMapper.deleteByMainIdOracle(id.toString());
				baseGoodsChangeUnitMapper.deleteByMainIdOracle(id.toString());
				baseGoodsTransportStorMapper.deleteByMainIdOracle(id.toString());
			}else {
				baseGoodsStorMapper.deleteByMainId(id.toString());
				baseGoodsSupplyMapper.deleteByMainId(id.toString());
				baseGoodsChangeUnitMapper.deleteByMainId(id.toString());
				baseGoodsTransportStorMapper.deleteByMainId(id.toString());
			}
			baseGoodsMapper.deleteById(id);
		}
	}

	@Override
	public BaseGoods getByGoodsNo(String materialCode) {
		LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
		qwGoods.eq(BaseGoods::getMaterialCode,materialCode);
		return this.getOne(qwGoods,false);
	}

	@Override
	public BaseContainerType getContainerType(String containerType) {
		LambdaQueryWrapper<BaseContainerType> qw = new LambdaQueryWrapper();

		BaseContainerType baseContainerType = new BaseContainerType();
		if ("".equals(containerType)) {
			qw.eq(BaseContainerType::getContainerType,containerType);
			baseContainerType = iBaseContainerTypeService.getOne(qw,false);

		}
		return baseContainerType;
	}

}
