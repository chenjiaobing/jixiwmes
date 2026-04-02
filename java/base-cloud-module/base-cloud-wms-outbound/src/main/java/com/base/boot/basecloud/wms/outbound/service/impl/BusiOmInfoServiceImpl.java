package com.base.boot.basecloud.wms.outbound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.boot.basecloud.wms.outbound.entity.BusiOmInfo;
import com.base.boot.basecloud.wms.outbound.mapper.BusiOmInfoMapper;
import com.base.boot.basecloud.wms.outbound.service.IBusiOmInfoService;
import com.base.boot.basecloud.wms.outbound.vo.ShujuReportVo;
import org.springframework.stereotype.Service;
import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 出库详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiOmInfoServiceImpl extends ServiceImpl<BusiOmInfoMapper, BusiOmInfo> implements IBusiOmInfoService {

	@Autowired
	private BusiOmInfoMapper busiOmInfoMapper;

	@Override
	public List<BusiOmInfo> getBusiOmInfoBcNo(List<String> ids) {
		return busiOmInfoMapper.getBusiOmInfoBcNo(ids);
	}

	@Override
	public List<BusiOmInfo> selectByMainId(String mainId) {
		return busiOmInfoMapper.selectByMainId(mainId);
	}

	@Override
	public Page<BusiOmInfo> getBusiOmInfoPage(Page<BusiOmInfo> page, BusiOmInfo busiOm) {
		return busiOmInfoMapper.getBusiOmInfoPage(page,busiOm);
	}

	@Override
	public Integer getPlanNumAll(ShujuReportVo record) {
		return busiOmInfoMapper.getPlanNumAll(record);
	}

	@Override
	public Integer getExpressNoGroupBy(String omNo) {
		return busiOmInfoMapper.getExpressNoGroupBy(omNo);
	}

	@Override
	public Page<BusiOmInfo> getOmInfoJoinOmList(Page<BusiOmInfo> page, BusiOmInfo omInfo) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			omInfo.setSqlType("Oracle");
		}
		return busiOmInfoMapper.getOmInfoJoinOmList(page,omInfo);
	}

	@Override
	public BusiOmInfo getByLineItemNo(String omNo, String lineItemNo) {
		LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
		qwOmInfo.eq(BusiOmInfo::getOmNo,omNo);
		qwOmInfo.eq(BusiOmInfo::getLineItemNo,lineItemNo);
		return getOne(qwOmInfo,false);
	}


}
