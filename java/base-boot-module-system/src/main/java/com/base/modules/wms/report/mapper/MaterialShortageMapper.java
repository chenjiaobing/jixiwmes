package com.base.modules.wms.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.report.entity.MaterialShortage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 缺料统计表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Mapper
public interface MaterialShortageMapper extends BaseMapper<MaterialShortage> {

    /**
     * 查询缺料统计列表
     * @param params 查询参数
     * @return 缺料统计列表
     */
    List<MaterialShortage> selectMaterialShortageList(@Param("params") Map<String, Object> params);

    /**
     * 统计缺料情况
     * @param params 统计参数
     * @return 统计数据
     */
    List<Map<String, Object>> statisticsMaterialShortage(@Param("params") Map<String, Object> params);

    /**
     * 查询仓库缺料汇总
     * @param statsDate 统计日期
     * @param warehouseCode 仓库编码
     * @return 仓库缺料汇总
     */
    List<Map<String, Object>> selectWarehouseShortageSummary(@Param("statsDate") String statsDate,
                                                              @Param("warehouseCode") String warehouseCode);

    /**
     * 分析缺料趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 缺料趋势数据
     */
    List<Map<String, Object>> analyzeShortageTrend(@Param("startDate") String startDate,
                                                    @Param("endDate") String endDate);

    /**
     * 统计缺料等级分布
     * @param statsDate 统计日期
     * @return 缺料等级分布
     */
    List<Map<String, Object>> analyzeShortageLevelDistribution(@Param("statsDate") String statsDate);
}
