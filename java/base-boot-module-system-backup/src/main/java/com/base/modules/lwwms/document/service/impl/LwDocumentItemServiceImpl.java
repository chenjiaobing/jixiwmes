package com.base.modules.lwwms.document.service.impl;

import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.document.mapper.LwDocumentItemMapper;
import com.base.modules.lwwms.document.service.ILwDocumentItemService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: lw_document_item
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
@Service
public class LwDocumentItemServiceImpl extends ServiceImpl<LwDocumentItemMapper, LwDocumentItem> implements ILwDocumentItemService {

	@Autowired
	private LwDocumentItemMapper lwDocumentItemMapper;

	@Override
	public List<LwDocumentItem> selectByMainId(String mainId) {
		return lwDocumentItemMapper.selectByMainId(mainId);
	}

	@Override
	public boolean deleteByMainId(String mainId) {
		boolean b = lwDocumentItemMapper.deleteByMainId(mainId);
		return b;
	}
}
