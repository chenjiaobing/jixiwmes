package com.base.modules.wms.sup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.sup.entity.SupPerformanceStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 供应商绩效统计 Mapper
 * @Author: base-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Mapper
public interface SupPerformanceStatsMapper extends BaseMapper<SupPerformanceStats> {

    /**
     * 根据供应商编码和月份查询
     */
    SupPerformanceStats selectBySupplierAndMonth(@Param("supplierCode") String supplierCode, 
                                                  @Param("month") String month);
}
