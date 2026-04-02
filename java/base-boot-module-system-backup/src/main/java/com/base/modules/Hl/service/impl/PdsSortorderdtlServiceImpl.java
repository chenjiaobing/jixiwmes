package com.base.modules.Hl.service.impl;

import com.base.modules.Hl.entity.PdsSortorderdtl;
import com.base.modules.Hl.mapper.PdsSortorderdtlMapper;
import com.base.modules.Hl.service.IPdsSortorderdtlService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: pds_sortorderdtl
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
@Service
public class PdsSortorderdtlServiceImpl extends ServiceImpl<PdsSortorderdtlMapper, PdsSortorderdtl> implements IPdsSortorderdtlService {

	@Autowired
	private PdsSortorderdtlMapper pdsSortorderdtlMapper;

	@Override
	public List<PdsSortorderdtl> selectByMainId(String mainId) {
		return pdsSortorderdtlMapper.selectByMainId(mainId);
	}
}
