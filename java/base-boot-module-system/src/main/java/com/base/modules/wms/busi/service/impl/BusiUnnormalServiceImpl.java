package com.base.modules.wms.busi.service.impl;
import java.math.BigDecimal;
import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiShouhuoConfirm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.base.modules.wms.busi.entity.BusiUnnaomalDeal;
import com.base.modules.wms.busi.mapper.BusiUnnaomalDealMapper;
import com.base.modules.wms.busi.mapper.BusiUnnormalMapper;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.IBusiUnnormalService;
import com.base.modules.wms.util.DateUtil;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;

/**
 * @Description: 异常登记表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiUnnormalServiceImpl extends ServiceImpl<BusiUnnormalMapper, BusiUnnormal> implements IBusiUnnormalService {

	@Autowired
	private BusiUnnormalMapper busiUnnormalMapper;
	@Autowired
	private BusiUnnaomalDealMapper busiUnnaomalDealMapper;
	@Autowired
	private IBusiTaskImService taskImService;
	@Autowired
	private GenerateCodeUtil generateCodeUtil;
	@Autowired
	private IActBusinessService actBusinessService;
	@Autowired
	private IBaseBinService binService;
	@Autowired
	private WmsGoodsUtil wmsGoodsUtil;
	@Autowired
	private ISysDictService sysDictService;

	@Override
	@Transactional
	public void saveMain(BusiUnnormal busiUnnormal, List<BusiUnnaomalDeal> busiUnnaomalDealList) {
		busiUnnormalMapper.insert(busiUnnormal);
		if(busiUnnaomalDealList!=null && busiUnnaomalDealList.size()>0) {
			for(BusiUnnaomalDeal entity:busiUnnaomalDealList) {
				//外键设置
				entity.setUnnarmalNo(busiUnnormal.getUnnarmalNo());
				busiUnnaomalDealMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BusiUnnormal busiUnnormal,List<BusiUnnaomalDeal> busiUnnaomalDealList) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		//1.先删除子表数据
		busiUnnaomalDealMapper.deleteByMainId(busiUnnormal.getId());

		//2.子表数据重新插入
		if(busiUnnaomalDealList!=null && busiUnnaomalDealList.size()>0) {

			boolean flag = false;

			busiUnnormal.setStatus(CommonConstant.UNNORMAL_STATUS_YCL);
			busiUnnormal.setApproTime(new Date());
			busiUnnormal.setApproUser(login.getWorkNo());
			long l = DateUtil.diffMinute(busiUnnormal.getCreateTime(), busiUnnormal.getApproTime());
			busiUnnormal.setSctHour(new BigDecimal(l));
			busiUnnormalMapper.updateById(busiUnnormal);
			for(BusiUnnaomalDeal entity:busiUnnaomalDealList) {
				//外键设置
				entity.setUnnarmalNo(busiUnnormal.getUnnarmalNo());
				entity.setDealUser(login.getWorkNo());
				entity.setDealTime(new Date());
				Calendar cal = Calendar.getInstance();
				cal.setTime(busiUnnormal.getCreateTime());
				entity.setDealHour(DateUtils.dateDiff('m',cal,Calendar.getInstance()));

				if (entity.getIsUpper() != null && entity.getIsUpper() == 1) {
					flag = true;
				}

				busiUnnaomalDealMapper.insert(entity);
			}
			if (flag) {
				actBusinessService.startAct(CommonConstant.ACT_LC_KEY_YCRW, CommonConstant.TABLE_NAME_BUSI_UNNORMAL,busiUnnormal.getId(),0,null);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		busiUnnaomalDealMapper.deleteByMainId(id);
		busiUnnormalMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			busiUnnaomalDealMapper.deleteByMainId(id.toString());
			busiUnnormalMapper.deleteById(id);
		}
	}

	/**
	 * 根据任务生成覆盖异常
	 */
	@Override

	public void generateUnnormal(BusiTaskIm taskIm) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		BusiUnnormal busiUnnormal = new BusiUnnormal();
		String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, taskIm.getTaskType());
		busiUnnormal.setUnnarmalNo(no);
		busiUnnormal.setUnnarmalType(taskIm.getTaskType());
		busiUnnormal.setUnnarmalDesc(CommonConstant.UNNARMAL_TYPE_CWFG);
		busiUnnormal.setReportUser(login.getWorkNo());
		busiUnnormal.setReprtTime(new Date());
		busiUnnormal.setStatus("未处理");
		busiUnnormal.setPriority("0");
		busiUnnormal.setLinkNo(taskIm.getLinkNo());
		busiUnnormal.setLinkType(taskIm.getLinkType());
		busiUnnormal.setLinkLineItemNo(taskIm.getLineItemNo());
		busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
		busiUnnormal.setMaterialName(taskIm.getMaterialName());
		busiUnnormal.setSupplierCode(taskIm.getSupplierCode());
		busiUnnormal.setSupplierName(taskIm.getSupplierName());
		busiUnnormal.setStorTypeNo(taskIm.getTarType());
		busiUnnormal.setTarStorage(taskIm.getTarStorage());

		busiUnnormalMapper.insert(busiUnnormal);
	}
	/**
	 * 根据任务生成覆盖异常
	 */
	@Override

	public void generateUnnormalslyc(BusiTaskIm taskIm,String unnarmalDesc,String unnarmalType) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		BusiUnnormal busiUnnormal = new BusiUnnormal();
		String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, unnarmalType);
		busiUnnormal.setUnnarmalNo(no);
		busiUnnormal.setUnnarmalType(unnarmalType);
		busiUnnormal.setUnnarmalDesc(unnarmalDesc);
		busiUnnormal.setReportUser(login.getWorkNo());
		busiUnnormal.setReprtTime(new Date());
		busiUnnormal.setStatus("未处理");
		busiUnnormal.setPriority("0");
		busiUnnormal.setLinkNo(taskIm.getLinkNo());
		busiUnnormal.setLinkType(taskIm.getLinkType());
		busiUnnormal.setLinkLineItemNo(taskIm.getLineItemNo());
		busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
		busiUnnormal.setMaterialName(taskIm.getMaterialName());
		busiUnnormal.setSupplierCode(taskIm.getSupplierCode());
		busiUnnormal.setSupplierName(taskIm.getSupplierName());
		busiUnnormal.setStorTypeNo(taskIm.getTarType());
		busiUnnormal.setTarStorage(taskIm.getTarStorage());
		busiUnnormal.setTaskNum(taskIm.getTaskNum());
		busiUnnormal.setUnnormalNum(taskIm.getCompleteNum());
		busiUnnormal.setProdDate(taskIm.getImBatchNo());
		BaseGoods goods = wmsGoodsUtil.getGoods(taskIm.getMaterialCode());
		if (goods != null) {
			busiUnnormal.setValidityDate(goods.getActDay());
		}

		busiUnnormal.setRemark(String.format("任务数量%s,完成数量%s",taskIm.getTaskNum(),taskIm.getConfirmNum() != null ? taskIm.getConfirmNum() : taskIm.getCompleteNum()));
		busiUnnormalMapper.insert(busiUnnormal);

		String unnName = CommonConstant.UNNORMAL_LOGIC_ACT+unnarmalType+unnarmalDesc;

		String unnNameCheck = sysDictService.queryDictTextByKey(CommonConstant.DICT_UNNORMAL_TYPE, unnName);

		if(CommonConstant.UNNORMAL_LOGIC_ACT.equals(unnNameCheck)){
			taskIm.setTaskStatus(CommonConstant.TASK_STATUS_DCL);
			actBusinessService.startAct(CommonConstant.ACT_LC_KEY_YCRW, CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormal.getId(), 0, null);
			taskImService.updateById(taskIm);
		}

	}

	@Override
	public void generateUnnormalslyc(BusiShouhuoConfirm taskIm, String unnarmalDesc, String unnarmalType) {

		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		BusiUnnormal busiUnnormal = new BusiUnnormal();
		String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_UNNORMAL, unnarmalType);
		busiUnnormal.setUnnarmalNo(no);
		busiUnnormal.setUnnarmalType(unnarmalType);
		busiUnnormal.setUnnarmalDesc(unnarmalDesc);
		busiUnnormal.setReportUser(login.getWorkNo());
		busiUnnormal.setReprtTime(new Date());
		busiUnnormal.setStatus("未处理");
		busiUnnormal.setPriority("0");
		busiUnnormal.setLinkNo(taskIm.getLinkNo());
		busiUnnormal.setLinkNo("出库单");
		busiUnnormal.setAttr1(taskIm.getLinkLineItemNo());
		busiUnnormal.setTaskNum(taskIm.getTaskNum());
		busiUnnormal.setUnnormalNum(taskIm.getShNum());
		busiUnnormal.setMaterialCode(taskIm.getMaterialCode());
		busiUnnormal.setMaterialName(taskIm.getMaterialName());
		busiUnnormal.setSupplierCode(taskIm.getSupplyNo());
		busiUnnormal.setSupplierName(taskIm.getSupplierName());
		BaseBin bin = binService.getByBinNoOrRfid(taskIm.getTarStorage());
		if (bin != null) {
			busiUnnormal.setStorTypeNo(bin.getGoodsStorTypeNo());
		}
		busiUnnormal.setTarStorage(taskIm.getTarStorage());
		busiUnnormalMapper.insert(busiUnnormal);
		String unnName = CommonConstant.UNNORMAL_LOGIC_ACT+busiUnnormal.getUnnarmalType()+busiUnnormal.getUnnarmalDesc();
		String taskTypeCheck = sysDictService.queryDictTextByKey(CommonConstant.DICT_UNNORMAL_TYPE, unnName);
		if(CommonConstant.UNNORMAL_LOGIC_ACT.equals(taskTypeCheck)){
			actBusinessService.startAct(CommonConstant.ACT_LC_KEY_YCRW, CommonConstant.TABLE_NAME_BUSI_UNNORMAL, busiUnnormal.getId(), 0, null);
		}
	}

	@Override
	public List<Map<String, String>> getByyc() {
		return busiUnnormalMapper.getByyc();
	}

	@Override
	public Map<String, String> getStatusTotal() {
		return busiUnnormalMapper.getStatusTotal();
	}

	@Override
	public BusiUnnormal getByLinkItemNo(String linkNo, String lineItemNo) {
		LambdaQueryWrapper<BusiUnnormal> qwUnn = new LambdaQueryWrapper<>();
		qwUnn.eq(BusiUnnormal::getLinkNo,linkNo);
		qwUnn.eq(BusiUnnormal::getLinkLineItemNo,lineItemNo);
		return getOne(qwUnn,false);
	}
}
