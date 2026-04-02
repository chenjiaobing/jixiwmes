package com.base.modules.wms.busi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.busi.entity.BusiWorkLogInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 加工日志详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiWorkLogInfoMapper extends BaseMapper<BusiWorkLogInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiWorkLogInfo> selectByMainId(@Param("mainId") String mainId);
}
