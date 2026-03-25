package com.base.modules.wms.busi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.busi.entity.BusiProcessInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 加工用料详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiProcessInfoMapper extends BaseMapper<BusiProcessInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<BusiProcessInfo> selectByMainId(@Param("mainId") String mainId);
}
