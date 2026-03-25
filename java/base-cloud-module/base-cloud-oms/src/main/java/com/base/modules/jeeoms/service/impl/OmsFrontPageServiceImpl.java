package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsFrontPage;
import com.base.modules.jeeoms.entity.OmsFrontPageDetail;
import com.base.modules.jeeoms.mapper.OmsFrontPageDetailMapper;
import com.base.modules.jeeoms.mapper.OmsFrontPageMapper;
import com.base.modules.jeeoms.service.IOmsFrontPageService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: oms_front_page
 * @Author: base-boot
 * @Date:   2022-08-02
 * @Version: V1.0
 */
@Service
public class OmsFrontPageServiceImpl extends ServiceImpl<OmsFrontPageMapper, OmsFrontPage> implements IOmsFrontPageService {

	@Autowired
	private OmsFrontPageMapper omsFrontPageMapper;
	@Autowired
	private OmsFrontPageDetailMapper omsFrontPageDetailMapper;

	@Override
	@Transactional
	public void saveMain(OmsFrontPage omsFrontPage, List<OmsFrontPageDetail> omsFrontPageDetailList) {
		omsFrontPageMapper.insert(omsFrontPage);
		if(omsFrontPageDetailList!=null && omsFrontPageDetailList.size()>0) {
			for(OmsFrontPageDetail entity:omsFrontPageDetailList) {
				//外键设置
				entity.setOmsPid(omsFrontPage.getId());
				omsFrontPageDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OmsFrontPage omsFrontPage,List<OmsFrontPageDetail> omsFrontPageDetailList) {
		omsFrontPageMapper.updateById(omsFrontPage);

		//1.先删除子表数据
		omsFrontPageDetailMapper.deleteByMainId(omsFrontPage.getId());

		//2.子表数据重新插入
		if(omsFrontPageDetailList!=null && omsFrontPageDetailList.size()>0) {
			for(OmsFrontPageDetail entity:omsFrontPageDetailList) {
				//外键设置
				entity.setOmsPid(omsFrontPage.getId());
				omsFrontPageDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		omsFrontPageDetailMapper.deleteByMainId(id);
		omsFrontPageMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			omsFrontPageDetailMapper.deleteByMainId(id.toString());
			omsFrontPageMapper.deleteById(id);
		}
	}

}
