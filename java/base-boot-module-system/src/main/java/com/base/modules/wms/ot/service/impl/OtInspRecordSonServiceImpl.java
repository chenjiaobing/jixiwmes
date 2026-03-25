package com.base.modules.wms.ot.service.impl;

import com.base.modules.wms.ot.entity.OtInspRecordSon;
import com.base.modules.wms.ot.mapper.OtInspRecordSonMapper;
import com.base.modules.wms.ot.service.IOtInspRecordSonService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 点检项目
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Service
public class OtInspRecordSonServiceImpl extends ServiceImpl<OtInspRecordSonMapper, OtInspRecordSon> implements IOtInspRecordSonService {

	@Autowired
	private OtInspRecordSonMapper otInspRecordSonMapper;

	@Override
	public List<OtInspRecordSon> selectByMainId(String mainId) {
		return otInspRecordSonMapper.selectByMainId(mainId);
	}
}
