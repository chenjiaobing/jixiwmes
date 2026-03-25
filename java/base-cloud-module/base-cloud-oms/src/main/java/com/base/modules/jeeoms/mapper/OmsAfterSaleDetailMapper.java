package com.base.modules.jeeoms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.jeeoms.entity.OmsAfterSaleDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 售后子表
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
public interface OmsAfterSaleDetailMapper extends BaseMapper<OmsAfterSaleDetail> {

	public boolean deleteByMainId(@Param("mainId") String mainId);

	public List<OmsAfterSaleDetail> selectByMainId(@Param("mainId") String mainId);
}
