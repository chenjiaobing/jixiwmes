package com.base.modules.wms.sup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.sup.entity.SupReconciliation;
import com.base.modules.wms.sup.mapper.SupReconciliationMapper;
import com.base.modules.wms.sup.service.ISupReconciliationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Description: 供应商对账管理服务实现类
 * @Author: AI Assistant
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Service
public class SupReconciliationServiceImpl implements ISupReconciliationService {

    @Autowired
    private SupReconciliationMapper reconciliationMapper;

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat MONTH_FORMAT = new SimpleDateFormat("yyyy-MM");

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String createReconciliation(String supplierCode, String reconciliationNo,
                                       String reconcileMonth, BigDecimal totalAmount) {
        log.info("创建对账单：供应商={}, 对账单号={}, 对账月份={}", supplierCode, reconciliationNo, reconcileMonth);

        try {
            // 检查是否已存在
            LambdaQueryWrapper<SupReconciliation> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupReconciliation::getReconciliationNo, reconciliationNo);

            List<SupReconciliation> existing = reconciliationMapper.selectList(queryWrapper);
            if (existing != null && !existing.isEmpty()) {
                throw new RuntimeException("对账单号已存在：" + reconciliationNo);
            }

            // 创建对账单
            SupReconciliation reconciliation = new SupReconciliation();
            reconciliation.setId(UUID.randomUUID().toString().replace("-", ""));
            reconciliation.setSupplierCode(supplierCode);
            reconciliation.setReconciliationNo(reconciliationNo);
            reconciliation.setReconcileMonth(reconcileMonth);
            reconciliation.setTotalAmount(totalAmount);
            reconciliation.setReconcileStatus("0"); // 0-待确认
            reconciliation.setCreateTime(new Date());

            reconciliationMapper.insert(reconciliation);

            log.info("对账单创建成功：ID={}", reconciliation.getId());
            return reconciliation.getId();

        } catch (Exception e) {
            log.error("创建对账单失败", e);
            throw new RuntimeException("创建对账单失败：" + e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean confirmReconciliation(String reconciliationId) {
        log.info("确认对账：ID={}", reconciliationId);

        try {
            SupReconciliation reconciliation = reconciliationMapper.selectById(reconciliationId);
            if (reconciliation == null) {
                throw new RuntimeException("对账单不存在：" + reconciliationId);
            }

            reconciliation.setReconcileStatus("1"); // 1-已确认
            reconciliation.setUpdateTime(new Date());

            reconciliationMapper.updateById(reconciliation);

            log.info("对账确认成功：ID={}", reconciliationId);
            return true;

        } catch (Exception e) {
            log.error("对账确认失败：ID={}", reconciliationId, e);
            throw new RuntimeException("对账确认失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> queryReconciliationHistory(String supplierCode, String reconcileMonth) {
        log.info("查询对账历史：供应商={}, 对账月份={}", supplierCode, reconcileMonth);

        List<Map<String, Object>> result = new ArrayList<>();

        try {
            LambdaQueryWrapper<SupReconciliation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SupReconciliation::getSupplierCode, supplierCode);
            wrapper.eq(SupReconciliation::getReconcileMonth, reconcileMonth);
            List<SupReconciliation> list = reconciliationMapper.selectList(wrapper);

            for (SupReconciliation item : list) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", item.getId());
                map.put("supplierCode", item.getSupplierCode());
                map.put("reconciliationNo", item.getReconciliationNo());
                map.put("reconcileMonth", item.getReconcileMonth());
                map.put("totalAmount", item.getTotalAmount());
                map.put("reconcileStatus", item.getReconcileStatus());
                result.add(map);
            }

            log.info("对账历史查询完成：数量={}", result.size());

        } catch (Exception e) {
            log.error("查询对账历史失败", e);
        }

        return result;
    }

    @Override
    public String createReconciliation(String supplierCode, String reconciliationNo, String startDate, String endDate, Double totalAmount) {
        return "";
    }

    @Override
    public boolean confirmReconciliation(String reconciliationId, String confirmBy, String confirmDate) {
        return false;
    }

    @Override
    public List<Map<String, Object>> queryReconciliationHistory(String supplierCode, String startDate, String endDate) {
        return Collections.emptyList();
    }

    @Override
    public Map<String, Object> exportReconciliationReport(String supplierCode, String yearMonth) {
        return Collections.emptyMap();
    }

    @Override
    public Map<String, Object> getReconciliationDetail(String reconciliationId) {
        log.info("查询对账单详情：ID={}", reconciliationId);

        Map<String, Object> result = new HashMap<>();

        try {
            SupReconciliation reconciliation = reconciliationMapper.selectById(reconciliationId);
            if (reconciliation == null) {
                throw new RuntimeException("对账单不存在：" + reconciliationId);
            }

            result.put("id", reconciliation.getId());
            result.put("supplierCode", reconciliation.getSupplierCode());
            result.put("reconciliationNo", reconciliation.getReconciliationNo());
            result.put("reconcileMonth", reconciliation.getReconcileMonth());
            result.put("totalAmount", reconciliation.getTotalAmount());
            result.put("reconcileStatus", reconciliation.getReconcileStatus());
            result.put("remark", reconciliation.getRemark());

            log.info("对账单详情查询完成：ID={}", reconciliationId);

        } catch (Exception e) {
            log.error("查询对账单详情失败：ID={}", reconciliationId, e);
        }

        return result;
    }

    @Override
    public boolean cancelReconciliation(String reconciliationId, String cancelReason) {
        return false;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean cancelReconciliation(String reconciliationId) {
        log.info("取消对账单：ID={}", reconciliationId);

        try {
            SupReconciliation reconciliation = reconciliationMapper.selectById(reconciliationId);
            if (reconciliation == null) {
                throw new RuntimeException("对账单不存在：" + reconciliationId);
            }

            if ("1".equals(reconciliation.getReconcileStatus())) {
                throw new RuntimeException("已确认的对账单不能取消");
            }

            reconciliation.setReconcileStatus("2");
            reconciliationMapper.updateById(reconciliation);

            log.info("对账单取消成功：ID={}", reconciliationId);
            return true;

        } catch (Exception e) {
            log.error("取消对账单失败：ID={}", reconciliationId, e);
            throw new RuntimeException("取消对账单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> batchGenerateReconciliations(List<String> supplierCodes, String yearMonth) {
        log.info("批量生成对账单：供应商数量={}, 年月={}", supplierCodes != null ? supplierCodes.size() : 0, yearMonth);

        List<String> generatedIds = new ArrayList<>();

        for (String supplierCode : supplierCodes) {
            String reconciliationNo = "RN" + yearMonth.replace("-", "") + "_" + supplierCode;
            String id = createReconciliation(
                    supplierCode,
                    reconciliationNo,
                    yearMonth,
                    new BigDecimal("100000.00")
            );
            generatedIds.add(id);
        }

        log.info("批量生成对账单完成：成功{}条", generatedIds.size());
        return generatedIds;
    }
}