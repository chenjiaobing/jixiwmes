package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.StringUtil;
import com.base.boot.basecloud.wms.basic.entity.BaseBom;
import com.base.boot.basecloud.wms.basic.entity.BaseBomChildren;
import com.base.boot.basecloud.wms.basic.mapper.BaseBomChildrenMapper;
import com.base.boot.basecloud.wms.basic.mapper.BaseBomMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseBomChildrenService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

/**
 * @Description: BOM子件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseBomChildrenServiceImpl extends ServiceImpl<BaseBomChildrenMapper, BaseBomChildren> implements IBaseBomChildrenService {

	@Autowired
	private BaseBomChildrenMapper baseBomChildrenMapper;
	@Autowired
	private BaseBomMapper baseBomMapper;
	@Override
	public List<BaseBomChildren> selectByMainId(String mainId) {
		return baseBomChildrenMapper.selectByMainId(mainId);
	}

	@Override
	public List<BaseBomChildren> getChildrenBySeqBinNo(String seq, String binNo) {
		return baseBomChildrenMapper.getChildrenBySeqBinNo(seq,binNo);
	}

	@Override
	public int checkNeedGoods(String needDate, String materialCode, String binNo) {
		return baseBomChildrenMapper.checkNeedGoods(needDate,materialCode,binNo);
	}

	@Override
	public List<BaseBomChildren> listGroup(String mesNo, String binNo) {
		return baseBomChildrenMapper.listGroup(mesNo,binNo);
	}

	@Override
	public List<BaseBomChildren> selectByMainIdOrGoodsNo(String seq,String materialCode) {
		if(StringUtil.isNotEmpty(seq)){
			return baseBomChildrenMapper.selectByMainId(seq);
		}else{
//			1,根据物料号获取SEQ
			LambdaQueryWrapper<BaseBom> qwBom1 = new LambdaQueryWrapper<>();
			qwBom1.eq(BaseBom::getMotherNo1,materialCode);
			List<BaseBom> baseBoms = baseBomMapper.selectList(qwBom1);
			 if(!CollectionUtils.isEmpty(baseBoms)){
				 String seqtemp = baseBoms.get(0).getSeq();
				 return baseBomChildrenMapper.selectByMainId(seqtemp);
			 }else {
			 	return null;
			 }
		}

	}


}
