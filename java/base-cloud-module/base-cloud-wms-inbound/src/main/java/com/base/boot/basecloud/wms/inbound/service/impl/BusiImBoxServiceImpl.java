package com.base.boot.basecloud.wms.inbound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.common.util.StringUtil;
import com.base.common.util.UUIDGenerator;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.boot.basecloud.wms.inbound.entity.BusiIm;
import com.base.boot.basecloud.wms.inbound.entity.BusiImBox;
import com.base.boot.basecloud.wms.inbound.entity.BusiImInfo;
import com.base.boot.basecloud.wms.inbound.mapper.BusiImBoxMapper;
import com.base.boot.basecloud.wms.inbound.pdaapi.entity.ApiEntity;
import com.base.boot.basecloud.wms.inbound.service.IBusiImBoxService;
import com.base.boot.basecloud.wms.inbound.webapi.entity.BusiStockWv;
import com.base.boot.basecloud.wms.inbound.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 入库箱标
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
@Service
public class BusiImBoxServiceImpl extends ServiceImpl<BusiImBoxMapper, BusiImBox> implements IBusiImBoxService {
	@Autowired
	private WmsGoodsUtil wmsGoodsUtil;
	@Resource
	private BusiImBoxMapper busiImBoxMapper;
	@Autowired
	private ISysDictService dictService;
	@Autowired
	private IBusiStockWvService busiStockWvService;
	@Autowired
	private IConfWhPickService confWhPickService;
	@Autowired
	private WmsGenerateCodeUtil generateCodeUtil;

	@Override
	public BusiImBox selectBySum(ApiEntity busiStock) {
		return busiImBoxMapper.selectBySum(busiStock);
	}
	@Override
	public List<BusiImBox> selectgetStockNum(ApiEntity busiStock) {
		return busiImBoxMapper.selectgetStockNum(busiStock);
	}

	@Override
	public List<BusiImBox> selectByMainId(String mainId) {
		return busiImBoxMapper.selectByMainId(mainId);
	}

	/**
	 * 生成箱标
	 * @param imInfos
	 */
	@Async
	@Override

	public void   generateBoxBiao(List<BusiImInfo> imInfos, BusiIm im) {
		generateBoxBiao1(imInfos,im,"");
	}
	@Override
	public List<BusiImBox>  generateBoxBiao1(List<BusiImInfo> imInfos, BusiIm im,String assboxcode) {
		String boxtype = dictService.getTextByCode("BusiImBoxConfig", "boxtype");

		List<BusiImBox> boxs = new ArrayList<>();
		if (CollectionUtils.isEmpty(imInfos)){
			return boxs;
		}
		for (BusiImInfo imInfo : imInfos) {
			String lineItemNo = imInfo.getLineItemNo();
			// 计划数量
			BigDecimal planNum = imInfo.getPlanNum();
			int dmBoxNum = 1;// 堆码每层箱数
			int dmNum = 1;// 堆码层数
			BigDecimal boxNum = new BigDecimal(20);// 每箱数量
			// 获取供应商物料数据中的箱数，堆码层数，每层箱数
			BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(im.getWarehouseCode(), imInfo.getMaterialCode(), imInfo.getSupplierCode());
			if (goodsSupply != null) {
				// 堆码每层箱数
				dmBoxNum = Integer.parseInt(StringUtil.isNotEmpty(goodsSupply.getDmBoxNum()) ? goodsSupply.getDmBoxNum() : "1");
				// 堆码层数
				dmNum = Integer.parseInt(StringUtil.isNotEmpty(goodsSupply.getDmNum()) ? goodsSupply.getDmNum() : "1");
				// 每箱数量
//				boxNum = Integer.parseInt(StringUtil.isNotEmpty(goodsSupply.getEachDBoxNum())? goodsSupply.getEachDBoxNum() : "20");
			}
			boxNum = imInfo.getBoxNumUnit();
			int stackNum = dmBoxNum * dmNum;
			// 取装箱余数
			BigDecimal ys = planNum.remainder(boxNum);
			// 总数减去余数，将余数放到最后一箱
			planNum = planNum.subtract(ys);
			// 总数除以每箱数量得出总箱数开始循环
			int totalBox = planNum.divide(boxNum,BigDecimal.ROUND_UP, RoundingMode.DOWN).intValue();
			// 取组托余数
			int ysBox = totalBox % stackNum;
			// 总箱数减去组托余数除以每托箱数得出完整托数
			int fulfilTs = (totalBox - ysBox) / stackNum;
			// 算出最后一拖数量
			BigDecimal lastNum = new BigDecimal(ysBox).multiply(boxNum).add(ys);

			String dateTime = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX,"10");
			String dateTime1 = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX,"1020");
			for (int i = 0; i < totalBox; i++){
				// 开始生成箱标实体
				BusiImBox box = new BusiImBox();
				// 开始生成箱号  生成规则 0000~9999
				String boxNo = getStrNum(dateTime,i,assboxcode);
				if("1020".equals(boxtype)){
					boxNo = imInfo.getMaterialCode()+"-"+boxNum+"-"+imInfo.getBatchNo()+boxtype+"-"+dateTime1+String.format("%03d", i);
				}
				box.setBoxNo(boxNo);
				box.setBoxNum(boxNum);
				// 开始生成托盘号  生成规则 0000~9999
				box.setStackNo(getStrNum(CommonConstant.PREFIX_STACK_AA+dateTime,(i/stackNum),assboxcode));
				if (fulfilTs > (i / stackNum)) {
					box.setStackNum(new BigDecimal(stackNum).multiply(boxNum));
				} else {
					box.setStackNum(lastNum);
				}
				box.setMaterialCode(imInfo.getMaterialCode());
				box.setMaterialName(imInfo.getMaterialName());
				box.setUnit(imInfo.getUnit());
				box.setSupplierCode(imInfo.getSupplierCode());
				box.setSupplierName(imInfo.getSupplierName());
				box.setLinkNo(im.getImNo());
				box.setLinkType(im.getOrderType());
				box.setLineLinkItemNo(lineItemNo);
				box.setImInfoId(im.getId());
				box.setProcharg(imInfo.getProductionTime());
				box.setCharg(imInfo.getBatchNo());
				box.setBinv(imInfo.getBinv());
				//bdt
				box.setInfoId(imInfo.getId());
				if (CommonConstant.BUSI_DEFAULT_STATUS_1.equals(im.getIsGenerate())) {
					box.setAttr2(CommonConstant.TASK_STATUS_YWC);
				} else {
					box.setAttr2(CommonConstant.TASK_STATUS_WWC);
				}
				box.setAssboxno(assboxcode);
				box.setAttr3(imInfo.getImMaterialType());
				box.setDrbs(UUIDGenerator.generate());
				boxs.add(box);
			}
			// 余数大于0 生成最后一箱标
			if (ys.compareTo(BigDecimal.ZERO) > 0) {
				// 开始生成箱标实体
				BusiImBox box = new BusiImBox();
				// 开始生成箱号  生成规则 0000~9999
				String boxNo  = getStrNum(dateTime,totalBox,assboxcode);
				if("1020".equals(boxtype)){
					boxNo = imInfo.getMaterialCode()+"-"+boxNum+"-"+imInfo.getBatchNo()+boxtype+"-"+dateTime1+String.format("%03d", totalBox);
				}
				box.setBoxNo(boxNo);
				box.setBoxNum(ys);
				// 开始生成托盘号  生成规则 0000~9999
				box.setStackNo(getStrNum(CommonConstant.PREFIX_STACK_AA+dateTime,(totalBox/stackNum),assboxcode));
				box.setMaterialCode(imInfo.getMaterialCode());
				box.setMaterialName(imInfo.getMaterialName());
				box.setUnit(imInfo.getUnit());
				box.setSupplierCode(imInfo.getSupplierCode());
				box.setSupplierName(imInfo.getSupplierName());
				box.setStackNum(lastNum);
				box.setLinkNo(im.getImNo());
				box.setLinkType(im.getOrderType());
				box.setLineLinkItemNo(lineItemNo);
				box.setImInfoId(im.getId());
				box.setProcharg(imInfo.getProductionTime());
				box.setCharg(imInfo.getBatchNo());
				box.setBinv(imInfo.getBinv());
				//bdt
				box.setInfoId(imInfo.getId());
				if (CommonConstant.BUSI_DEFAULT_STATUS_1.equals(im.getIsGenerate())) {
					box.setAttr2(CommonConstant.TASK_STATUS_YWC);
				} else {
					box.setAttr2(CommonConstant.TASK_STATUS_WWC);
				}
				box.setAssboxno(assboxcode);
				box.setAttr3(imInfo.getImMaterialType());
				box.setDrbs(UUIDGenerator.generate());
				boxs.add(box);
//				this.save(box);
			}
		}
		this.saveBatch(boxs);
		return boxs;
	}

	@Override
	public BusiImBox queryByBoxNo(String boxNo) {
		QueryWrapper<BusiImBox> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("box_no",boxNo);
		queryWrapper.orderByDesc("create_time" );
		List<BusiImBox> list = this.list(queryWrapper);
		if (CollectionUtils.isEmpty(list)){
			return null;
		}else {
			return list.get(0);
		}
	}

	@Override
	public List<BusiImBox> queryListByBoxNo(String boxNo) {
		QueryWrapper<BusiImBox> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("box_no",boxNo);
		queryWrapper.orderByDesc("create_time" );
		List<BusiImBox> list = this.list(queryWrapper);

		if (CollectionUtils.isEmpty(list)){
			return null;
		}else {
			//只取最新的箱码
			List<BusiImBox> relist =  new ArrayList<>();
			BusiImBox busiImBox = list.get(0);
			// 增加限制，只返回有库存的箱码
			LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
			qwStockWv.eq(BusiStockWv::getStackNo,boxNo);
			qwStockWv.gt(BusiStockWv::getStockNum,0);
			qwStockWv.ne(BusiStockWv::getStorageCode,"");
			qwStockWv.isNotNull(BusiStockWv::getStorageCode);
			List<BusiStockWv> list1 = busiStockWvService.list(qwStockWv);
			if (CollectionUtils.isEmpty(list1)) {
				relist = null;
			}else{
				busiImBox.setBoxNum(list1.get(0).getStockNum());
				busiImBox.setPdNum(list1.get(0).getStockNum());
				busiImBox.setCharg(list1.get(0).getImBatchNo());
				busiImBox.setProcharg(list1.get(0).getProduceBatchNo());
				busiImBox.setSupplierCode(list1.get(0).getSupplierCode());
				busiImBox.setSupplierName(list1.get(0).getSupplierName());
				busiImBox.setAttr3(list1.get(0).getUseType());
				busiImBox.setBinNo(list1.get(0).getStorageCode());
				busiImBox.setBinv(list1.get(0).getBinv());
    			String warehouseCode = list1.get(0).getWarehouseCode();
				try {
					LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
					confWhPickLambdaQueryWrapper.eq(ConfWhPick::getWarehouseCode, warehouseCode);
 					ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
					busiImBox.setFactory(one.getFactory());
					busiImBox.setLgort(one.getAddrNo());
 				} catch (Exception e) {
				}
				relist.add(busiImBox);
			}
			return relist;
		}
	}

	@Override
	public List<BusiImBox> listByLinkNoAndLinkLineItemNo(String linkNo, String lineItemNo) {
		LambdaQueryWrapper<BusiImBox> qwBox = new LambdaQueryWrapper<>();
		qwBox.eq(BusiImBox::getLinkNo,linkNo);
		qwBox.eq(BusiImBox::getLineLinkItemNo,lineItemNo);
		return busiImBoxMapper.selectList(qwBox);
	}

	@Override
	public List<BusiImBox> generateBoxBiao2(List<BusiStockWv> list, String boxNum, String newGoodsNo, String assboxcode) {
		BigDecimal sum = list.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO,BigDecimal::add);
		BusiStockWv stockWv = list.get(0);
		BusiIm im = new BusiIm();
		im.setIsGenerate(CommonConstant.BUSI_DEFAULT_STATUS_1);
		im.setWarehouseCode(stockWv.getWarehouseCode());
		List<BusiImInfo> imInfos = new ArrayList<>();
		BusiImInfo imInfo = new BusiImInfo();
		if (StringUtil.isNotEmpty(newGoodsNo)) {
			imInfo.setMaterialCode(newGoodsNo);
			imInfo.setMaterialName(stockWv.getMaterialName());
		} else {
			imInfo.setMaterialCode(stockWv.getMaterialCode());
			imInfo.setMaterialName(stockWv.getMaterialName());
		}
		imInfo.setUnit(stockWv.getUnit());
		imInfo.setPlanNum(sum);
		imInfo.setBatchNo(stockWv.getImBatchNo());
		imInfo.setBoxNum(new BigDecimal(boxNum));
		imInfo.setBoxNumUnit(new BigDecimal(boxNum));
		imInfo.setImMaterialType(stockWv.getUseType());
		imInfo.setSupplierCode(stockWv.getSupplierCode());
		imInfo.setSupplierName(stockWv.getSupplierName());
		imInfo.setProductionTime(stockWv.getProduceBatchNo());
		imInfo.setBinv(stockWv.getBinv());
		imInfos.add(imInfo);
		return generateBoxBiao1(imInfos, im, assboxcode);
	}


	/**
	 * 生成箱号，托盘号
	 */
	private String getStrNum(String pre,int num,String key) {
		return WmsUtil.getStrNum(pre,num,key);
	}

}
