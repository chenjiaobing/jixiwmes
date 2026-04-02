package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseCheckitem;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.service.IBaseCheckitemService;
import com.base.modules.wms.busi.entity.BusiCheckInfo;
import com.base.modules.wms.busi.entity.BusiCheckLog;
import com.base.modules.wms.busi.entity.BusiImInfo;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.mapper.BusiCheckInfoMapper;
import com.base.modules.wms.busi.mapper.BusiCheckLogMapper;
import com.base.modules.wms.busi.service.IBusiCheckLogService;
import com.base.modules.wms.busi.service.IBusiImInfoService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * @Description: 检验记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiCheckLogServiceImpl extends ServiceImpl<BusiCheckLogMapper, BusiCheckLog> implements IBusiCheckLogService {

	@Autowired
	private BusiCheckLogMapper busiCheckLogMapper;
	@Autowired
	private BusiCheckInfoMapper busiCheckInfoMapper;
	@Autowired
	private IBusiImInfoService imInfoService;

	@Autowired
	private IBaseCheckitemService checkitemService;
	@Autowired
	private WmsGenerateCodeUtil generateCodeUtil;
	@Autowired
	private WmsGoodsUtil wmsGoodsUtil;

	/**
	 * 生成检验记录和检验项目
	 * @param taskJianyan
	 */
	@Override

	public void generateCheckLog(BusiTaskIm taskJianyan) {
		BusiCheckLog checkLog = new BusiCheckLog();
		checkLog.setCheckNo(UUID.randomUUID().toString().replaceAll("-","")); // 检验单号	check_no

		// 获取纳入子表
		String linkLineItemNo = taskJianyan.getLinkLineItemNo();
		LambdaQueryWrapper<BusiImInfo> qw = new LambdaQueryWrapper<>();
		qw.eq(BusiImInfo::getImNo,taskJianyan.getLinkNo());
		qw.eq(BusiImInfo::getLineItemNo,linkLineItemNo);
		BusiImInfo imInfo = imInfoService.getOne(qw);
		String goodsNo = imInfo.getMaterialCode();

		// 获取纳入主表
		String suplyCode = imInfo.getSupplierCode();

		// 检验类型需要通过基础物料供应商子表获取
		BaseGoodsSupply goodsSupply = wmsGoodsUtil.getGoodsSup(taskJianyan.getWarehouseCode(),goodsNo,suplyCode);
		String mianjianType = goodsSupply.getMianjianType();


		checkLog.setMaterialCode(goodsNo);  // 物料件号	goods_no
		checkLog.setMaterialName(imInfo.getMaterialName());  // 物料名称	goods_name
//		checkLog.setCheckResult(); // 检验结果	check_result
		checkLog.setCheckType(mianjianType);  // 检验类型	check_type
//		checkLog.setCheckNum();  // 检验数量	check_num
//		checkLog.setNgNum();   // 不良数量	ng_num
		checkLog.setAllNum(taskJianyan.getTaskNum()); // 总数量	all_num
		checkLog.setImNum(taskJianyan.getTaskNum()); // 收货数量	im_num
//		checkLog.setBackNum();   // 退货数量	back_num
//		checkLog.setConfirmUser();  // 确认人	confirm_user
//		checkLog.setConfirmUser(); // 确认时间	confirm_time
		checkLog.setStatus("未检验");    // 状态	status
		checkLog.setProduceBatchNo(taskJianyan.getProduceBatchNo());  // 生产批次	produce_batch_no
		checkLog.setImBatchNo(taskJianyan.getImBatchNo());  // 生产日期	im_batch_no
		checkLog.setPriority(taskJianyan.getPriority()); // 优先级	priority
		checkLog.setLinkNo(taskJianyan.getLinkNo());  // 关联单号	link_no
		checkLog.setLinkType(taskJianyan.getLinkType()); // 关联类型	link_type
		checkLog.setLinkLineItemNo(taskJianyan.getLineItemNo()); // 关联行项目号

		busiCheckLogMapper.insert(checkLog);

		// 通过物料件号，物料分类查询检验配置
		BaseGoods goods = wmsGoodsUtil.getGoods(goodsNo);
		String MaterialType = goods.getMaterialType();

		LambdaQueryWrapper<BaseCheckitem> qw4 = new LambdaQueryWrapper<>();
		qw4.eq(BaseCheckitem::getMaterialCode,goodsNo).or().eq(BaseCheckitem::getGtypeName,MaterialType);
		List<BaseCheckitem> checkitems = checkitemService.list(qw4);

		if (checkitems == null || checkitems.size() == 0){
			throw new JeecgBootException("S011(01):未配置检验项目！");
		}

		for (BaseCheckitem checkitem : checkitems) {
			BusiCheckInfo checkInfo = new BusiCheckInfo();
			checkInfo.setCheckNo(checkLog.getCheckNo()); // 检验单号	check_no
			checkInfo.setCheckItem(checkitem.getCheckName()); // 检验项目	check_item
//			checkInfo.setCheckResult(); // 检验结果	check_result
//			checkInfo.setNgDesc(); // 不良描述	ng_desc
//			checkInfo.setNgNum(); // 不良数量	ng_num
//			checkInfo.setCheckUser(); // 检验人	check_user
//			checkInfo.setCheckItem(); // 检验时间	chexk_time
//			checkInfo.setFileId(); // 附件id	file_id
			checkLog.setLinkNo(taskJianyan.getLinkNo());  // 关联单号	link_no
			checkLog.setLinkType(taskJianyan.getLinkType()); // 关联类型	link_type
			checkLog.setLinkLineItemNo(taskJianyan.getLineItemNo()); // 关联行项目号
			busiCheckInfoMapper.insert(checkInfo);
		}


	}

	@Override
	@Transactional
	public void saveMain(BusiCheckLog busiCheckLog, List<BusiCheckInfo> busiCheckInfoList) {
		busiCheckLog.setCheckNo(generateCodeUtil.generateCode("busi_check_log",CommonConstant.TASK_TYPE_JIANYAN));
		busiCheckLogMapper.insert(busiCheckLog);
		if(busiCheckInfoList!=null && busiCheckInfoList.size()>0) {
			for(BusiCheckInfo entity:busiCheckInfoList) {
				//外键设置
				entity.setCheckNo(busiCheckLog.getCheckNo());
				busiCheckInfoMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BusiCheckLog busiCheckLog,List<BusiCheckInfo> busiCheckInfoList) {
		busiCheckLogMapper.updateById(busiCheckLog);

		//1.先删除子表数据
		busiCheckInfoMapper.deleteByMainId(busiCheckLog.getId());

		//2.子表数据重新插入
		if(busiCheckInfoList!=null && busiCheckInfoList.size()>0) {
			for(BusiCheckInfo entity:busiCheckInfoList) {
				//外键设置
				entity.setCheckNo(busiCheckLog.getCheckNo());
				busiCheckInfoMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		busiCheckInfoMapper.deleteByMainId(id);
		busiCheckLogMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			busiCheckInfoMapper.deleteByMainId(id.toString());
			busiCheckLogMapper.deleteById(id);
		}
	}
}
