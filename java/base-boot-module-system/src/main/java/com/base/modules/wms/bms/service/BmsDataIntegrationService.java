package com.base.modules.wms.bms.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: WMS/MES/财务数据集成服务
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Service
@Slf4j
public class BmsDataIntegrationService {

    @Autowired
    private DataSource dataSource;

    /**
     * 从 WMS 获取入库成本数据
     */
    public Map<String, Object> getInboundCostFromWMS(String imNo) throws SQLException {
        log.info("从 WMS 获取入库成本：imNo={}", imNo);
        
        String sql = "SELECT " +
                "SUM(stock_num) AS total_qty, " +
                "SUM(stock_num * ISNULL(buy_price, 0)) AS total_amount " +
                "FROM busi_im_info " +
                "WHERE im_no = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, imNo);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<String, Object> result = new HashMap<>();
                if (rs.next()) {
                    result.put("qty", rs.getBigDecimal("total_qty"));
                    result.put("amount", rs.getBigDecimal("total_amount"));
                } else {
                    result.put("qty", BigDecimal.ZERO);
                    result.put("amount", BigDecimal.ZERO);
                }
                return result;
            }
        }
    }

    /**
     * 从 WMS 获取出库成本数据
     */
    public Map<String, Object> getOutboundCostFromWMS(String omNo) throws SQLException {
        log.info("从 WMS 获取出库成本：omNo={}", omNo);
        
        String sql = "SELECT " +
                "SUM(stock_num) AS total_qty, " +
                "SUM(stock_num * ISNULL(price, 0)) AS total_amount " +
                "FROM busi_om_info " +
                "WHERE om_no = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, omNo);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<String, Object> result = new HashMap<>();
                if (rs.next()) {
                    result.put("qty", rs.getBigDecimal("total_qty"));
                    result.put("amount", rs.getBigDecimal("total_amount"));
                } else {
                    result.put("qty", BigDecimal.ZERO);
                    result.put("amount", BigDecimal.ZERO);
                }
                return result;
            }
        }
    }

    /**
     * 从 MES 获取工单材料成本
     */
    public Map<String, Object> getWorkOrderMaterialCostFromMES(String workOrderNo) throws SQLException {
        log.info("从 MES 获取工单材料成本：workOrderNo={}", workOrderNo);
        
        // TODO: 根据实际 MES 数据库结构调整 SQL
        String sql = "SELECT " +
                "SUM(material_qty) AS total_qty, " +
                "SUM(material_cost) AS total_cost " +
                "FROM mes_work_order_material " +
                "WHERE work_order_no = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, workOrderNo);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<String, Object> result = new HashMap<>();
                if (rs.next()) {
                    result.put("qty", rs.getBigDecimal("total_qty"));
                    result.put("cost", rs.getBigDecimal("total_cost"));
                } else {
                    result.put("qty", BigDecimal.ZERO);
                    result.put("cost", BigDecimal.ZERO);
                }
                return result;
            }
        }
    }

    /**
     * 从 MES 获取工单工时数据
     */
    public Map<String, Object> getWorkOrderLaborFromMES(String workOrderNo) throws SQLException {
        log.info("从 MES 获取工单工时：workOrderNo={}", workOrderNo);
        
        // TODO: 根据实际 MES 数据库结构调整 SQL
        String sql = "SELECT " +
                "SUM(labor_hours) AS total_hours, " +
                "SUM(labor_cost) AS total_cost " +
                "FROM mes_work_order_labor " +
                "WHERE work_order_no = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, workOrderNo);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<String, Object> result = new HashMap<>();
                if (rs.next()) {
                    result.put("hours", rs.getBigDecimal("total_hours"));
                    result.put("cost", rs.getBigDecimal("total_cost"));
                } else {
                    result.put("hours", BigDecimal.ZERO);
                    result.put("cost", BigDecimal.ZERO);
                }
                return result;
            }
        }
    }

    /**
     * 从 MES 获取工单机器工时数据
     */
    public Map<String, Object> getWorkOrderMachineHoursFromMES(String workOrderNo) throws SQLException {
        log.info("从 MES 获取工单机器工时：workOrderNo={}", workOrderNo);
        
        // TODO: 根据实际 MES 数据库结构调整 SQL
        String sql = "SELECT " +
                "SUM(machine_hours) AS total_hours " +
                "FROM mes_work_order_machine " +
                "WHERE work_order_no = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, workOrderNo);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<String, Object> result = new HashMap<>();
                if (rs.next()) {
                    result.put("hours", rs.getBigDecimal("total_hours"));
                } else {
                    result.put("hours", BigDecimal.ZERO);
                }
                return result;
            }
        }
    }

    /**
     * 从财务系统获取销售收入
     */
    public Map<String, Object> getSalesRevenueFromFinance(String saleNo) throws SQLException {
        log.info("从财务系统获取销售收入：saleNo={}", saleNo);
        
        // TODO: 根据实际财务系统数据库结构调整 SQL
        String sql = "SELECT " +
                "SUM(amount) AS total_revenue, " +
                "SUM(tax_amount) AS total_tax " +
                "FROM finance_sales_invoice " +
                "WHERE sale_no = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, saleNo);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<String, Object> result = new HashMap<>();
                if (rs.next()) {
                    result.put("revenue", rs.getBigDecimal("total_revenue"));
                    result.put("tax", rs.getBigDecimal("total_tax"));
                } else {
                    result.put("revenue", BigDecimal.ZERO);
                    result.put("tax", BigDecimal.ZERO);
                }
                return result;
            }
        }
    }

    /**
     * 从财务系统获取部门预算执行数据
     */
    public Map<String, Object> getDeptBudgetExecutionFromFinance(String deptCode, Integer year, Integer month) throws SQLException {
        log.info("从财务系统获取部门预算执行：deptCode={}, year={}, month={}", deptCode, year, month);
        
        // TODO: 根据实际财务系统数据库结构调整 SQL
        String sql = "SELECT " +
                "SUM(actual_amount) AS total_actual " +
                "FROM finance_dept_expense " +
                "WHERE dept_code = ? " +
                "AND budget_year = ? " +
                "AND budget_month = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, deptCode);
            pstmt.setInt(2, year);
            pstmt.setInt(3, month);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<String, Object> result = new HashMap<>();
                if (rs.next()) {
                    result.put("actualAmount", rs.getBigDecimal("total_actual"));
                } else {
                    result.put("actualAmount", BigDecimal.ZERO);
                }
                return result;
            }
        }
    }

    /**
     * 获取成本对象列表（根据维度）
     */
    public List<String> getCostObjectsByDimension(String dimension, Date startDate, Date endDate) throws SQLException {
        log.info("获取成本对象列表：dimension={}, startDate={}, endDate={}", dimension, startDate, endDate);
        
        List<String> costObjects = new ArrayList<>();
        
        switch (dimension) {
            case "DEPT":
                // 从部门表获取
                costObjects = getDepartments(startDate, endDate);
                break;
            case "WH":
                // 从仓库表获取
                costObjects = getWarehouses(startDate, endDate);
                break;
            case "SUPPLIER":
                // 从供应商表获取
                costObjects = getSuppliers(startDate, endDate);
                break;
            case "MATERIAL_GROUP":
                // 从物料组获取
                costObjects = getMaterialGroups(startDate, endDate);
                break;
            case "WORK_ORDER":
                // 从工单表获取
                costObjects = getWorkOrders(startDate, endDate);
                break;
            case "SALES_ORDER":
                // 从销售订单表获取
                costObjects = getSalesOrders(startDate, endDate);
                break;
            default:
                log.warn("未知的成本维度：{}", dimension);
        }
        
        return costObjects;
    }

    /**
     * 获取部门列表
     */
    private List<String> getDepartments(Date startDate, Date endDate) throws SQLException {
        List<String> departments = new ArrayList<>();
        String sql = "SELECT DISTINCT dept_code FROM base_department WHERE status = 'Y'";
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                departments.add(rs.getString("dept_code"));
            }
        }
        
        return departments;
    }

    /**
     * 获取仓库列表
     */
    private List<String> getWarehouses(Date startDate, Date endDate) throws SQLException {
        List<String> warehouses = new ArrayList<>();
        String sql = "SELECT DISTINCT wh_code FROM base_warehouse WHERE status = 'Y'";
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                warehouses.add(rs.getString("wh_code"));
            }
        }
        
        return warehouses;
    }

    /**
     * 获取供应商列表
     */
    private List<String> getSuppliers(Date startDate, Date endDate) throws SQLException {
        List<String> suppliers = new ArrayList<>();
        String sql = "SELECT DISTINCT supplier_code FROM base_supplier WHERE status = 'Y'";
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                suppliers.add(rs.getString("supplier_code"));
            }
        }
        
        return suppliers;
    }

    /**
     * 获取物料组列表
     */
    private List<String> getMaterialGroups(Date startDate, Date endDate) throws SQLException {
        List<String> materialGroups = new ArrayList<>();
        String sql = "SELECT DISTINCT material_group FROM base_material WHERE material_group IS NOT NULL";
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String group = rs.getString("material_group");
                if (group != null && !group.isEmpty()) {
                    materialGroups.add(group);
                }
            }
        }
        
        return materialGroups;
    }

    /**
     * 获取工单列表
     */
    private List<String> getWorkOrders(Date startDate, Date endDate) throws SQLException {
        List<String> workOrders = new ArrayList<>();
        String sql = "SELECT DISTINCT work_order_no FROM mes_work_order " +
                "WHERE create_time BETWEEN ? AND ? AND status != 'CANCEL'";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    workOrders.add(rs.getString("work_order_no"));
                }
            }
        }
        
        return workOrders;
    }

    /**
     * 获取销售订单列表
     */
    private List<String> getSalesOrders(Date startDate, Date endDate) throws SQLException {
        List<String> salesOrders = new ArrayList<>();
        String sql = "SELECT DISTINCT sale_no FROM busi_sale " +
                "WHERE create_time BETWEEN ? AND ? AND status != 'CANCEL'";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    salesOrders.add(rs.getString("sale_no"));
                }
            }
        }
        
        return salesOrders;
    }
}
