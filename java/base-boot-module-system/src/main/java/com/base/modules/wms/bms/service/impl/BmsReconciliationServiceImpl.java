package com.base.modules.wms.bms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.bms.entity.BmsReconciliation;
import com.base.modules.wms.bms.mapper.BmsReconciliationMapper;
import com.base.modules.wms.bms.service.IBmsReconciliationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description: 对账管理 Service 实现
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Service
@Slf4j
public class BmsReconciliationServiceImpl extends ServiceImpl<BmsReconciliationMapper, BmsReconciliation> implements IBmsReconciliationService {

    @Autowired
    private DataSource dataSource;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int executeAutoReconciliation(Date reconDate, String reconType) {
        log.info("开始执行自动对账：date={}, type={}", reconDate, reconType);
        
        List<BmsReconciliation> reconRecords = new ArrayList<>();
        
        try {
            // 根据对账类型执行不同的对账逻辑
            if ("INBOUND".equals(reconType)) {
                reconRecords = reconcileInbound(reconDate);
            } else if ("OUTBOUND".equals(reconType)) {
                reconRecords = reconcileOutbound(reconDate);
            } else if ("COST".equals(reconType)) {
                reconRecords = reconcileCost(reconDate);
            }
            
            // 批量保存对账记录
            if (!reconRecords.isEmpty()) {
                this.saveBatch(reconRecords);
                log.info("自动对账完成，共生成{}条记录", reconRecords.size());
            }
            
            return reconRecords.size();
            
        } catch (Exception e) {
            log.error("自动对账失败", e);
            throw new RuntimeException("对账失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleVariance(Long reconId, String handleResult, String handler) {
        log.info("处理对账差异：reconId={}, handler={}", reconId, handler);
        
        BmsReconciliation recon = this.getById(reconId);
        if (recon == null) {
            throw new RuntimeException("对账记录不存在");
        }
        
        recon.setHandleResult(handleResult);
        recon.setHandler(handler);
        recon.setHandleTime(new Date());
        recon.setReconStatus("HANDLED");
        
        return this.updateById(recon);
    }

    @Override
    public List<BmsReconciliation> listByDate(Date reconDate) {
        LambdaQueryWrapper<BmsReconciliation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsReconciliation::getReconDate, reconDate)
                    .orderByDesc(BmsReconciliation::getCreateTime);
        return this.list(queryWrapper);
    }
    
    /**
     * 入库对账（WMS vs BMS）
     */
    private List<BmsReconciliation> reconcileInbound(Date reconDate) throws SQLException {
        List<BmsReconciliation> results = new ArrayList<>();
        
        String sql = "SELECT " +
                "bi.im_no, " +
                "SUM(bii.stock_num) AS wms_qty, " +
                "SUM(bii.stock_num * ISNULL(bii.buy_price, 0)) AS wms_amount, " +
                "ISNULL(SUM(bc.qty), 0) AS bms_qty, " +
                "ISNULL(SUM(bc.amount), 0) AS bms_amount " +
                "FROM busi_im bi " +
                "INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no " +
                "LEFT JOIN bms_cost bc ON bi.im_no = bc.source_no AND bc.source_type = 'INBOUND' " +
                "WHERE CAST(bi.create_time AS DATE) = ? " +
                "AND bi.status = 'YWC' " +
                "GROUP BY bi.im_no " +
                "HAVING ABS(SUM(bii.stock_num) - ISNULL(SUM(bc.qty), 0)) > 0.01 " +
                "OR ABS(SUM(bii.stock_num * ISNULL(bii.buy_price, 0)) - ISNULL(SUM(bc.amount), 0)) > 0.01";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, new java.sql.Date(reconDate.getTime()));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    BmsReconciliation recon = new BmsReconciliation();
                    recon.setReconNo(generateReconNo("INBOUND"));
                    recon.setReconDate(reconDate);
                    recon.setReconType("INBOUND");
                    recon.setSourceSystem("WMS");
                    recon.setTargetSystem("BMS");
                    recon.setDocumentNo(rs.getString("im_no"));
                    recon.setWmsQty(rs.getBigDecimal("wms_qty"));
                    recon.setWmsAmount(rs.getBigDecimal("wms_amount"));
                    recon.setBmsQty(rs.getBigDecimal("bms_qty"));
                    recon.setBmsAmount(rs.getBigDecimal("bms_amount"));
                    
                    BigDecimal qtyVariance = rs.getBigDecimal("wms_qty").subtract(rs.getBigDecimal("bms_qty"));
                    BigDecimal amountVariance = rs.getBigDecimal("wms_amount").subtract(rs.getBigDecimal("bms_amount"));
                    recon.setQtyVariance(qtyVariance);
                    recon.setAmountVariance(amountVariance);
                    
                    // 判断状态
                    if (qtyVariance.abs().compareTo(new java.math.BigDecimal("0.01")) <= 0 &&
                        amountVariance.abs().compareTo(new java.math.BigDecimal("0.01")) <= 0) {
                        recon.setReconStatus("MATCHED");
                    } else {
                        recon.setReconStatus("DIFFERENCE");
                    }
                    
                    recon.setCreateTime(new Date());
                    results.add(recon);
                }
            }
        }
        
        return results;
    }
    
    /**
     * 出库对账
     */
    private List<BmsReconciliation> reconcileOutbound(Date reconDate) throws SQLException {
        // TODO: 实现出库对账逻辑（类似入库对账）
        return new ArrayList<>();
    }
    
    /**
     * 成本对账
     */
    private List<BmsReconciliation> reconcileCost(Date reconDate) throws SQLException {
        // TODO: 实现成本对账逻辑
        return new ArrayList<>();
    }
    
    /**
     * 生成对账编号
     */
    private String generateReconNo(String type) {
        return "RECON_" + type + "_" + System.currentTimeMillis();
    }
}
