package com.base.modules.wms.base.service.impl;

import com.base.modules.wms.base.entity.BasePdaTaskConfSon;
import com.base.modules.wms.base.mapper.BasePdaTaskConfSonMapper;
import com.base.modules.wms.base.service.IBasePdaTaskConfSonService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 任务配置表子
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Service
public class BasePdaTaskConfSonServiceImpl extends ServiceImpl<BasePdaTaskConfSonMapper, BasePdaTaskConfSon> implements IBasePdaTaskConfSonService {

	@Autowired
	private BasePdaTaskConfSonMapper basePdaTaskConfSonMapper;

	@Override
	public List<BasePdaTaskConfSon> selectByMainId(String mainId) {
		return basePdaTaskConfSonMapper.selectByMainId(mainId);
	}
}
