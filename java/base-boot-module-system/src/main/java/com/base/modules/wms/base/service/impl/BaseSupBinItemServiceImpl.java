package com.base.modules.wms.base.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.modules.wms.base.entity.BaseSupBinItem;
import com.base.modules.wms.base.mapper.BaseSupBinItemMapper;
import com.base.modules.wms.base.service.IBaseSupBinItemService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 供应商固定仓位
 * @Author: base-boot
 * @Date:   2022-04-21
 * @Version: V1.0
 */
@Service
public class BaseSupBinItemServiceImpl extends ServiceImpl<BaseSupBinItemMapper, BaseSupBinItem> implements IBaseSupBinItemService {

	@Autowired
	private BaseSupBinItemMapper baseSupBinItemMapper;

	@Override
	public List<BaseSupBinItem> selectByMainId(String mainId) {
		return baseSupBinItemMapper.selectByMainId(mainId);
	}

	@Override
	public List<BaseSupBinItem> selectBinBySuplyCode(String warehouseCode,String supplierCode,String storeType) {
		return baseSupBinItemMapper.selectBinBySuplyCode(warehouseCode,supplierCode,storeType);
	}

	@Override
	public List<BaseSupBinItem> selectBinBySuplyCode2(String warehouseCode, String supplierCode, String storeType) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			return baseSupBinItemMapper.selectBinBySuplyCode2Oracle(warehouseCode,supplierCode,storeType);
		}else {
			return baseSupBinItemMapper.selectBinBySuplyCode2(warehouseCode,supplierCode,storeType);
		}
	}
}
