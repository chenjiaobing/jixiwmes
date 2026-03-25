package com.base.modules.jeeoms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.jeeoms.entity.OmsFrontPage;
import com.base.modules.jeeoms.entity.OmsFrontPageDetail;
import com.base.modules.jeeoms.mapper.OmsConfigMapper;
import com.base.modules.jeeoms.mapper.OmsFrontPageDetailMapper;
import com.base.modules.jeeoms.service.IOmsFrontPageDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: oms_front_page_detail
 * @Author: base-boot
 * @Date:   2022-08-02
 * @Version: V1.0
 */
@Service
public class OmsFrontPageDetailServiceImpl extends ServiceImpl<OmsFrontPageDetailMapper, OmsFrontPageDetail> implements IOmsFrontPageDetailService {

	@Autowired
	private OmsFrontPageDetailMapper omsFrontPageDetailMapper;

	@Autowired
	private OmsConfigMapper omsConfigMapper;

	@Override
	public List<OmsFrontPageDetail> selectByMainId(String mainId) {
		return omsFrontPageDetailMapper.selectByMainId(mainId);
	}

	@Override
	public List<OmsFrontPage> queryListType01(String omsSql) {
		List<OmsFrontPage> omsFrontPage = omsConfigMapper.queryListType01(omsSql);
		return omsFrontPage;
	}

	@Override
	public List<OmsFrontPageDetail> queryListType02(String omsSql) {
		List<OmsFrontPageDetail> apiResultEntities = omsConfigMapper.queryListType02(omsSql);
		return apiResultEntities;
	}
}
