package com.base.modules.wms.pz.mapper;

import java.util.List;
import com.base.modules.wms.pz.entity.PzFlowTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 流程配置子
 * @Author: base-boot
 * @Date:   2022-03-30
 * @Version: V1.0
 */
public interface PzFlowTaskMapper extends BaseMapper<PzFlowTask> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<PzFlowTask> selectByMainId(@Param("mainId") String mainId);
}
