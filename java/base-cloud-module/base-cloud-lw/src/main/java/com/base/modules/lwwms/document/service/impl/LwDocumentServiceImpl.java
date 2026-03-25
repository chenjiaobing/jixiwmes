package com.base.modules.lwwms.document.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.mapper.LwDocumentItemMapper;
import com.base.modules.lwwms.document.mapper.LwDocumentMapper;
import com.base.modules.lwwms.document.service.ILwDocumentService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 单据表
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
@Service
public class LwDocumentServiceImpl extends ServiceImpl<LwDocumentMapper, LwDocument> implements ILwDocumentService {

	@Autowired
	private LwDocumentMapper lwDocumentMapper;
	@Autowired
	private LwDocumentItemMapper lwDocumentItemMapper;

	@Override
	@Transactional
	public void delMain(String id) {
		lwDocumentItemMapper.deleteByMainId(id);
		lwDocumentMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			lwDocumentItemMapper.deleteByMainId(id.toString());
			lwDocumentMapper.deleteById(id);
		}
	}

	@Override
	public LwDocument selectByOrderCode(String orderCode) {
		LwDocument id=null;
		QueryWrapper<LwDocument> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("ORDERCODE",orderCode);
		List<LwDocument> list = this.list(queryWrapper);
		if (!CollectionUtils.isEmpty(list)){
			id=list.get(0) ;
		}
		return id;
	}

}
