package com.base.boot.basecloud.wms.inbound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.inbound.entity.BusiImInfo;
import com.base.boot.basecloud.wms.inbound.mapper.BusiImInfoMapper;
import com.base.boot.basecloud.wms.inbound.service.IBusiImInfoService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 入库详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiImInfoServiceImpl extends ServiceImpl<BusiImInfoMapper, BusiImInfo> implements IBusiImInfoService {

	@Autowired
	private BusiImInfoMapper busiImInfoMapper;

	@Override
	public List<BusiImInfo> selectByMainId(String mainId) {
		return busiImInfoMapper.selectByMainId(mainId);
	}

	@Override
	public List<BusiImInfo> getListJoinIm() {
		return busiImInfoMapper.getListJoinIm();
	}

	@Override
	public BusiImInfo getByImNoLineItemNo(String linkNo, String linkLineItemNo) {
		LambdaQueryWrapper<BusiImInfo> qw1 = new LambdaQueryWrapper<>();
		qw1.eq(BusiImInfo::getImNo,linkNo);
		qw1.eq(BusiImInfo::getLineItemNo,linkLineItemNo);
		return getOne(qw1,false);
	}

	@Override
	public int updateImSta(String imNo, String im_Sta) {
		return busiImInfoMapper.updateImSta(imNo,im_Sta);
	}

	@Override
	public int updateState(String imNos) {
		return busiImInfoMapper.updateState(imNos);
	}

	@Override
	public int saveState(String linkNo,String imNos) {
		return busiImInfoMapper.saveState(linkNo,imNos);
	}

	@Override
	public int updateStates(String imNo,String fileUrl) {
		return busiImInfoMapper.updateStates(imNo,fileUrl);
	}

	@Override
	public int updateStatePda(String query01,String stat) {
		return busiImInfoMapper.updateStatePda(query01,stat);
	}

	@Override
	public void updateStateXiajia(String query10, String stat) {
		busiImInfoMapper.updateStatePdaXiajia(query10,stat);
	}

	@Override
	public Page<BusiImInfo> getImInfoJoinImList(Page<BusiImInfo> page, BusiImInfo imInfo) {
		return busiImInfoMapper.getImInfoJoinImList(page,imInfo);
	}


}
