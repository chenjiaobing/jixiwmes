package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.basic.entity.BaseSupBinItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 供应商固定仓位
 * @Author: base-boot
 * @Date:   2022-04-21
 * @Version: V1.0
 */
public interface BaseSupBinItemMapper extends BaseMapper<BaseSupBinItem> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BaseSupBinItem> selectByMainId(@Param("mainId") String mainId);

    List<BaseSupBinItem> selectBinBySuplyCode(@Param("warehouseCode") String warehouseCode, @Param("supplierCode") String supplierCode, @Param("storeType") String storeType);

	List<BaseSupBinItem> selectBinBySuplyCode2(@Param("warehouseCode") String warehouseCode, @Param("supplierCode") String supplierCode, @Param("storeType") String storeType);
	List<BaseSupBinItem> selectBinBySuplyCode2Oracle(@Param("warehouseCode") String warehouseCode, @Param("supplierCode") String supplierCode, @Param("storeType") String storeType);


}
