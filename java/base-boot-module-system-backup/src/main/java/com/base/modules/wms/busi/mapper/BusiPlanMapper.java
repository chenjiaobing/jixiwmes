package com.base.modules.wms.busi.mapper;

import java.util.Map;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.vo.SpsPlanReport;
import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.busi.entity.BusiPlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 计划管理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface BusiPlanMapper extends BaseMapper<BusiPlan> {

    Map<String, String> getJhpccl(@Param("type") String type);

    Map<String, String> getDdzs(@Param("type") String type);

    Map<String, String> getStatusTotal();

    IPage<SpsPlanReport> listspsPlan(Page<SpsPlanReport> page, @Param("mesNo") String mesNo, @Param("vsn") String vsn, @Param("xqsj") String xqsj);
}
