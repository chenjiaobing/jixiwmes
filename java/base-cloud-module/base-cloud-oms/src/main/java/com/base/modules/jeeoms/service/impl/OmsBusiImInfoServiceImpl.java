package com.base.modules.jeeoms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.jeeoms.entity.OmsBusiImInfo;
import com.base.modules.jeeoms.mapper.OmsBusiImInfoMapper;
import com.base.modules.jeeoms.service.IOmsBusiImInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: oms_busi_im_info
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
@Service
public class OmsBusiImInfoServiceImpl extends ServiceImpl<OmsBusiImInfoMapper, OmsBusiImInfo> implements IOmsBusiImInfoService {

	@Autowired
	private OmsBusiImInfoMapper omsBusiImInfoMapper;

	@Override
	public List<OmsBusiImInfo> selectByMainId(String mainId) {
		return omsBusiImInfoMapper.selectByMainId(mainId);
	}

}
