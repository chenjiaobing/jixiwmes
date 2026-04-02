package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.basic.entity.BaseGoodsSupply;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 物料供应商信息(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseGoodsSupplyMapper extends BaseMapper<BaseGoodsSupply> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<BaseGoodsSupply> selectByMainId(@Param("mainId") String mainId);
}
