package com.base.modules.wms.print.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.print.entity.PrintTempDetail;
import com.base.modules.wms.print.mapper.PrintTempDetailMapper;
import com.base.modules.wms.print.service.IPrintTempDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 打印子表
 * @Author: base-boot
 * @Date:   2022-07-12
 * @Version: V1.0
 */
@Service
public class PrintTempDetailServiceImpl extends ServiceImpl<PrintTempDetailMapper, PrintTempDetail> implements IPrintTempDetailService {

	@Autowired
	private PrintTempDetailMapper printTempDetailMapper;

	@Override
	public List<PrintTempDetail> selectByMainId(String mainId) {
		return printTempDetailMapper.selectByMainId(mainId);
	}
}
