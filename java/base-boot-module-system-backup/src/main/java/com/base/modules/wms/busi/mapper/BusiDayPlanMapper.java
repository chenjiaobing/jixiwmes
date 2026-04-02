package com.base.modules.wms.busi.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.busi.entity.BusiDayPlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 日计划
 * @Author: base-boot
 * @Date:   2022-04-26
 * @Version: V1.0
 */
public interface BusiDayPlanMapper extends BaseMapper<BusiDayPlan> {

    Map<String, String> getStatusTotal(
            @Param("auth") String auth);
    Map<String, String> getStatusTotal2(
            @Param("auth") String auth);
    List<BusiDayPlan> getSfzList();
}
