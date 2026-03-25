package com.base.modules.wms.busi.mapper;

import java.util.List;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 加工用料详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiWorkInfoMapper extends BaseMapper<BusiWorkInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<BusiWorkInfo> selectByMainId(@Param("mainId") String mainId);
}
