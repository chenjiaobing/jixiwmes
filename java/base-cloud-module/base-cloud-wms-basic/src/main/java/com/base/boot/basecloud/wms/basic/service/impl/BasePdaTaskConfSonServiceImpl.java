package com.base.boot.basecloud.wms.basic.service.impl;

import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConfSon;
import com.base.boot.basecloud.wms.basic.mapper.BasePdaTaskConfSonMapper;
import com.base.boot.basecloud.wms.basic.service.IBasePdaTaskConfSonService;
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
