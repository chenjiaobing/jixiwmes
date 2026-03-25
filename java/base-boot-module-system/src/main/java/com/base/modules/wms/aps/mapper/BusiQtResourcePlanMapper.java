package com.base.modules.wms.aps.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.aps.entity.BusiQtResourcePlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 齐套资源计划表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
public interface BusiQtResourcePlanMapper extends BaseMapper<BusiQtResourcePlan> {

    List<BusiQtResourcePlan> selectByMainId(@Param("mainId") String mainId);
}
