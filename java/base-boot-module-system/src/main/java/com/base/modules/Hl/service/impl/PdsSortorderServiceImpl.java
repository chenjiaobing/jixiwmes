package com.base.modules.Hl.service.impl;

import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.modules.Hl.entity.PdsSortorder;
import com.base.modules.Hl.entity.PdsSortorderdtl;
import com.base.modules.Hl.mapper.PdsSortorderdtlMapper;
import com.base.modules.Hl.mapper.PdsSortorderMapper;
import com.base.modules.Hl.service.IPdsSortorderService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: pds_sortorder
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
@Service
public class PdsSortorderServiceImpl extends ServiceImpl<PdsSortorderMapper, PdsSortorder> implements IPdsSortorderService {

	@Autowired
	private PdsSortorderMapper pdsSortorderMapper;
	@Autowired
	private PdsSortorderdtlMapper pdsSortorderdtlMapper;

	@Override
	@Transactional
	public void saveMain(PdsSortorder pdsSortorder, List<PdsSortorderdtl> pdsSortorderdtlList) {
		pdsSortorderMapper.insert(pdsSortorder);
		if(pdsSortorderdtlList!=null && pdsSortorderdtlList.size()>0) {
			for(PdsSortorderdtl entity:pdsSortorderdtlList) {
				//外键设置
				entity.setOrdercode(pdsSortorder.getOrdercode());
				pdsSortorderdtlMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(PdsSortorder pdsSortorder,List<PdsSortorderdtl> pdsSortorderdtlList) {
		pdsSortorderMapper.updateById(pdsSortorder);

		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			pdsSortorderdtlMapper.deleteByMainIdOracle(pdsSortorder.getId());
		}else {
			//1.先删除子表数据
			pdsSortorderdtlMapper.deleteByMainId(pdsSortorder.getId());
		}

		//2.子表数据重新插入
		if(pdsSortorderdtlList!=null && pdsSortorderdtlList.size()>0) {
			for(PdsSortorderdtl entity:pdsSortorderdtlList) {
				//外键设置
				entity.setOrdercode(pdsSortorder.getOrdercode());
				pdsSortorderdtlMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			pdsSortorderdtlMapper.deleteByMainIdOracle(id);
		}else {
			pdsSortorderdtlMapper.deleteByMainId(id);
		}
		pdsSortorderMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
				pdsSortorderdtlMapper.deleteByMainIdOracle(id.toString());
			}else {
				pdsSortorderdtlMapper.deleteByMainId(id.toString());
			}
			pdsSortorderMapper.deleteById(id);
		}
	}

}
