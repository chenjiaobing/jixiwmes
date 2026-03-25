package com.base.modules.jeeoms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.jeeoms.entity.OmsGoodsConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: oms_goods_config
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
public interface OmsGoodsConfigMapper extends BaseMapper<OmsGoodsConfig> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsGoodsConfig> selectByMainId(@Param("mainId") String mainId);
}
