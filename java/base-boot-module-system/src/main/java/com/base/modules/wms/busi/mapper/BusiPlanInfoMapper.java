package com.base.modules.wms.busi.mapper;

import java.util.List;
import com.base.modules.wms.busi.entity.BusiPlanInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 计划详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiPlanInfoMapper extends BaseMapper<BusiPlanInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiPlanInfo> selectByMainId(@Param("mainId") String mainId);
}
