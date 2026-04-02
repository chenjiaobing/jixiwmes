package com.base.modules.wms.bms.mapper;

import com.base.modules.wms.bms.entity.BmsAllocation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 成本分摊 Mapper
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Mapper
public interface BmsAllocationMapper extends BaseMapper<BmsAllocation> {

    /**
     * 查询指定期间的成本对象列表
     * @param dimension 维度类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 成本对象编号列表
     */
    @Select("<script>" +
            "SELECT DISTINCT cost_obj_no " +
            "FROM bms_allocation " +
            "WHERE alloc_dimension = #{dimension} " +
            "AND alloc_date BETWEEN #{startDate} AND #{endDate} " +
            "</script>")
    List<String> selectCostObjectsByDimension(
            @Param("dimension") String dimension,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    /**
     * 查询某成本对象的分配基数汇总
     * @param costObjNo 成本对象编号
     * @param allocBase 分配基数类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分配基数总量
     */
    @Select("<script>" +
            "SELECT SUM(alloc_base_qty) AS total_base " +
            "FROM bms_allocation " +
            "WHERE cost_obj_no = #{costObjNo} " +
            "AND alloc_base = #{allocBase} " +
            "AND alloc_date BETWEEN #{startDate} AND #{endDate} " +
            "</script>")
    BigDecimal selectAllocationBaseSum(
            @Param("costObjNo") String costObjNo,
            @Param("allocBase") String allocBase,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    /**
     * 统计某规则的分配总额
     * @param ruleId 规则 ID
     * @param allocDate 分摊日期
     * @return 分配总额
     */
    @Select("SELECT SUM(allocated_amount) AS total_amount " +
            "FROM bms_allocation " +
            "WHERE rule_id = #{ruleId} " +
            "AND alloc_date = #{allocDate}")
    BigDecimal selectTotalAllocatedAmount(
            @Param("ruleId") Long ruleId,
            @Param("allocDate") Date allocDate);
}
