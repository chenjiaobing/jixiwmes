package com.base.modules.wms.aps.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.base.modules.wms.aps.entity.BusiQitaoMain;
import com.base.modules.wms.aps.mapper.BusiQitaoItem1Mapper;
import com.base.modules.wms.aps.mapper.BusiQitaoItem2Mapper;
import com.base.modules.wms.aps.mapper.BusiQitaoMainMapper;
import com.base.modules.wms.aps.service.IBusiQitaoMainService;
import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.service.IBaseBomChildrenService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import static com.base.common.constant.CommonConstant.TASK_QTSTATUS_WJJ;

/**
 * @Description: 齐套
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
@Service
public class BusiQitaoMainServiceImpl extends ServiceImpl<BusiQitaoMainMapper, BusiQitaoMain> implements IBusiQitaoMainService {

	@Autowired
	private BusiQitaoMainMapper busiQitaoMainMapper;
	@Autowired
	private BusiQitaoItem1Mapper busiQitaoItem1Mapper;
	@Autowired
	private BusiQitaoItem2Mapper busiQitaoItem2Mapper;
	@Autowired
	private WmsGenerateCodeUtil generateCodeUtil;
	@Autowired
	private IBaseBomChildrenService bomChildrenService;
	@Override
	@Transactional
	public void saveMain(BusiQitaoMain busiQitaoMain, List<BusiQitaoItem1> busiQitaoItem1List,List<BusiQitaoItem2> busiQitaoItem2List) {
		String s = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_QITAO, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
		busiQitaoMain.setQtmNo(s);
		busiQitaoMain.setStatus(TASK_QTSTATUS_WJJ);
		busiQitaoMainMapper.insert(busiQitaoMain);
		if(busiQitaoItem1List!=null && busiQitaoItem1List.size()>0) {
			int i = 10;
			for(BusiQitaoItem1 entity:busiQitaoItem1List) {
				//外键设置
				entity.setXuqiuId(busiQitaoMain.getQtmNo()+i);
				i=i+10;
				entity.setQtmNo(busiQitaoMain.getQtmNo());
				entity.setQtStatus(TASK_QTSTATUS_WJJ);
				busiQitaoItem1Mapper.insert(entity);
			}
		}else{
			String operResult = busiQitaoMain.getPlannum(); // 数量

			List<BaseBomChildren> bomChildrens = bomChildrenService.selectByMainIdOrGoodsNo(busiQitaoMain.getSeq(),busiQitaoMain.getMaterialCode());
			// 根据当前工位查询需要扣除库存的物料
			int i = 10;
			for (BaseBomChildren bomChildren : bomChildrens) {
				String sonNo1 = bomChildren.getSonNo1();
				String supplyNo = bomChildren.getZjSupplyNo();
				// 一个总成需要的数量
				BigDecimal big4 = new BigDecimal(bomChildren.getBomNum());
				// 子件数量
				BigDecimal big3 = new BigDecimal(operResult).multiply(big4);
				BusiQitaoItem1 busiQitaoItem1 = new BusiQitaoItem1();
				busiQitaoItem1.setCreateTime(new Date());
				busiQitaoItem1.setMaterialCode(sonNo1);
				busiQitaoItem1.setMaterialName(bomChildren.getGoodsZhName());
				busiQitaoItem1.setSupplierCode(supplyNo);
				busiQitaoItem1.setSupplierName(bomChildren.getZjSupply());
				busiQitaoItem1.setUnitNum(bomChildren.getBomNum());
				busiQitaoItem1.setTotalNum(big3.toString());
				busiQitaoItem1.setUnit(bomChildren.getUnit());
				busiQitaoItem1.setXuqiuId(busiQitaoMain.getQtmNo()+i);
				i=i+10;
				//外键设置
				busiQitaoItem1.setQtmNo(busiQitaoMain.getQtmNo());
				busiQitaoItem1.setQtStatus(TASK_QTSTATUS_WJJ);
				busiQitaoItem1Mapper.insert(busiQitaoItem1);
				busiQitaoItem1List.add(busiQitaoItem1);

			}
		}
		if(busiQitaoItem2List!=null && busiQitaoItem2List.size()>0) {
			for(BusiQitaoItem2 entity:busiQitaoItem2List) {
				//外键设置
				entity.setQtmNo(busiQitaoMain.getQtmNo());
				entity.setQtStatus(TASK_QTSTATUS_WJJ);
				busiQitaoItem2Mapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BusiQitaoMain busiQitaoMain,List<BusiQitaoItem1> busiQitaoItem1List,List<BusiQitaoItem2> busiQitaoItem2List) {
		busiQitaoMainMapper.updateById(busiQitaoMain);

		//1.先删除子表数据
		busiQitaoItem1Mapper.deleteByMainId(busiQitaoMain.getQtmNo());
		busiQitaoItem2Mapper.deleteByMainId(busiQitaoMain.getQtmNo());

		//2.子表数据重新插入
		if(busiQitaoItem1List!=null && busiQitaoItem1List.size()>0) {
			for(BusiQitaoItem1 entity:busiQitaoItem1List) {
				//外键设置
				entity.setQtmNo(busiQitaoMain.getQtmNo());
				busiQitaoItem1Mapper.insert(entity);
			}
		}
		if(busiQitaoItem2List!=null && busiQitaoItem2List.size()>0) {
			for(BusiQitaoItem2 entity:busiQitaoItem2List) {
				//外键设置
				entity.setQtmNo(busiQitaoMain.getQtmNo());
				busiQitaoItem2Mapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		BusiQitaoMain byId = this.getById(id);
		busiQitaoItem1Mapper.deleteByMainId(byId.getQtmNo());
		busiQitaoItem2Mapper.deleteByMainId(byId.getQtmNo());
		busiQitaoMainMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			BusiQitaoMain byId = this.getById(id.toString());
			busiQitaoItem1Mapper.deleteByMainId(byId.getQtmNo());
			busiQitaoItem2Mapper.deleteByMainId(byId.getQtmNo());
			busiQitaoMainMapper.deleteById(id);
		}
	}

}
