package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.basic.entity.BaseGoodsStor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 物料仓储数据(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseGoodsStorMapper extends BaseMapper<BaseGoodsStor> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<BaseGoodsStor> selectByMainId(@Param("mainId") String mainId);
}
