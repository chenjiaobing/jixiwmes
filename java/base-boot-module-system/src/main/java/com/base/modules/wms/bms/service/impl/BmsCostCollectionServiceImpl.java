package com.base.modules.wms.bms.service.impl;

import com.base.modules.wms.bms.entity.BmsCostCollection;
import com.base.modules.wms.bms.mapper.BmsCostCollectionMapper;
import com.base.modules.wms.bms.service.IBmsCostCollectionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

/**
 * @Description: 成本归集 Service 实现
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Service
@Slf4j
public class BmsCostCollectionServiceImpl extends ServiceImpl<BmsCostCollectionMapper, BmsCostCollection> implements IBmsCostCollectionService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BmsCostCollection collectWorkOrderCost(String workOrderNo, Date collectionDate) {
        log.info("开始归集工单成本：workOrderNo={}, date={}", workOrderNo, collectionDate);
        
        // 检查是否已存在归集记录
        BmsCostCollection existing = getExistingCollection(workOrderNo, collectionDate);
        if (existing != null) {
            log.warn("工单成本已归集：{}", workOrderNo);
            return existing;
        }
        
        // 创建成本归集记录
        BmsCostCollection collection = new BmsCostCollection();
        collection.setCollectionNo(generateCollectionNo("WORK_ORDER"));
        collection.setCollectionDate(collectionDate);
        collection.setCostObjType("WORK_ORDER");
        collection.setCostObjNo(workOrderNo);
        collection.setStatus("PENDING");
        
        // TODO: 从 MES 获取工单材料成本
        // TODO: 从 WMS 获取领料成本
        // TODO: 从 BMS 获取人工和制造费用
        collection.setMaterialCost(BigDecimal.ZERO);
        collection.setLaborCost(BigDecimal.ZERO);
        collection.setManufacturingCost(BigDecimal.ZERO);
        collection.setTotalCost(BigDecimal.ZERO);
        collection.setQty(BigDecimal.ZERO);
        
        // 计算单位成本
        calculateUnitCost(collection);
        
        this.save(collection);
        log.info("工单成本归集完成：{}", workOrderNo);
        
        return collection;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BmsCostCollection collectSalesOrderCost(String saleNo, Date collectionDate) {
        log.info("开始归集订单成本：saleNo={}, date={}", saleNo, collectionDate);
        
        // 检查是否已存在归集记录
        BmsCostCollection existing = getExistingCollection(saleNo, collectionDate);
        if (existing != null) {
            log.warn("订单成本已归集：{}", saleNo);
            return existing;
        }
        
        // 创建成本归集记录
        BmsCostCollection collection = new BmsCostCollection();
        collection.setCollectionNo(generateCollectionNo("SALES_ORDER"));
        collection.setCollectionDate(collectionDate);
        collection.setCostObjType("SALES_ORDER");
        collection.setCostObjNo(saleNo);
        collection.setStatus("PENDING");
        
        // TODO: 获取销售成本数据
        collection.setMaterialCost(BigDecimal.ZERO);
        collection.setLaborCost(BigDecimal.ZERO);
        collection.setManufacturingCost(BigDecimal.ZERO);
        collection.setTotalCost(BigDecimal.ZERO);
        collection.setQty(BigDecimal.ZERO);
        
        // 计算单位成本
        calculateUnitCost(collection);
        
        this.save(collection);
        log.info("订单成本归集完成：{}", saleNo);
        
        return collection;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUnitCost(Long collectionId, BigDecimal totalCost, BigDecimal qty) {
        log.info("更新单位成本：collectionId={}, totalCost={}, qty={}", collectionId, totalCost, qty);
        
        BmsCostCollection collection = this.getById(collectionId);
        if (collection == null) {
            throw new RuntimeException("成本归集记录不存在");
        }
        
        collection.setTotalCost(totalCost);
        collection.setQty(qty);
        
        // 计算单位成本
        if (qty != null && qty.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal unitCost = totalCost.divide(qty, 2, RoundingMode.HALF_UP);
            collection.setUnitCost(unitCost);
        }
        
        collection.setStatus("POSTED");
        
        return this.updateById(collection);
    }

    @Override
    public List<BmsCostCollection> listByCostObject(String costObjType, String costObjNo) {
        LambdaQueryWrapper<BmsCostCollection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsCostCollection::getCostObjType, costObjType)
                    .eq(BmsCostCollection::getCostObjNo, costObjNo)
                    .orderByDesc(BmsCostCollection::getCollectionDate);
        return this.list(queryWrapper);
    }
    
    /**
     * 检查是否存在归集记录
     */
    private BmsCostCollection getExistingCollection(String costObjNo, Date collectionDate) {
        LambdaQueryWrapper<BmsCostCollection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsCostCollection::getCostObjNo, costObjNo)
                    .eq(BmsCostCollection::getCollectionDate, collectionDate);
        return this.getOne(queryWrapper);
    }
    
    /**
     * 计算单位成本
     */
    private void calculateUnitCost(BmsCostCollection collection) {
        BigDecimal totalCost = collection.getTotalCost();
        BigDecimal qty = collection.getQty();
        
        if (qty != null && qty.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal unitCost = totalCost.divide(qty, 2, RoundingMode.HALF_UP);
            collection.setUnitCost(unitCost);
        } else {
            collection.setUnitCost(BigDecimal.ZERO);
        }
    }
    
    /**
     * 生成归集编号
     */
    private String generateCollectionNo(String type) {
        return "COLLECT_" + type + "_" + System.currentTimeMillis();
    }
}
