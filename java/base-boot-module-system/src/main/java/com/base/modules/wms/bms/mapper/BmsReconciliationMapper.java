package com.base.modules.wms.bms.mapper;

import com.base.modules.wms.bms.entity.BmsReconciliation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 对账管理 Mapper
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Mapper
public interface BmsReconciliationMapper extends BaseMapper<BmsReconciliation> {

    /**
     * 查询未处理差异记录
     * @param reconType 对账类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 差异记录列表
     */
    @Select("<script>" +
            "SELECT * FROM bms_reconciliation " +
            "WHERE recon_status = 'DIFFERENCE' " +
            "<if test='reconType != null and reconType != '''>" +
            "AND recon_type = #{reconType} " +
            "</if>" +
            "<if test='startDate != null'>" +
            "AND recon_date >= #{startDate} " +
            "</if>" +
            "<if test='endDate != null'>" +
            "AND recon_date &lt;= #{endDate} " +
            "</if>" +
            "ORDER BY recon_date DESC" +
            "</script>")
    List<BmsReconciliation> selectUnhandleDifferences(
            @Param("reconType") String reconType,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    /**
     * 统计对账差异金额
     * @param reconType 对账类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 差异金额汇总
     */
    @Select("<script>" +
            "SELECT SUM(ABS(amount_variance)) AS total_variance " +
            "FROM bms_reconciliation " +
            "WHERE recon_status = 'DIFFERENCE' " +
            "<if test='reconType != null and reconType != '''>" +
            "AND recon_type = #{reconType} " +
            "</if>" +
            "<if test='startDate != null'>" +
            "AND recon_date >= #{startDate} " +
            "</if>" +
            "<if test='endDate != null'>" +
            "AND recon_date &lt;= #{endDate} " +
            "</if>" +
            "</script>")
    BigDecimal selectTotalVarianceAmount(
            @Param("reconType") String reconType,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    /**
     * 查询对账匹配率
     * @param reconType 对账类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 匹配率
     */
    @Select("<script>" +
            "SELECT " +
            "CAST(SUM(CASE WHEN recon_status = 'MATCHED' THEN 1 ELSE 0 END) AS FLOAT) * 100 / COUNT(*) AS match_rate " +
            "FROM bms_reconciliation " +
            "WHERE recon_type = #{reconType} " +
            "AND recon_date BETWEEN #{startDate} AND #{endDate}" +
            "</script>")
    BigDecimal selectMatchRate(
            @Param("reconType") String reconType,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}
