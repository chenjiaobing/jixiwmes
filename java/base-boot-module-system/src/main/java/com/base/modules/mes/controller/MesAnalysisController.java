package com.base.modules.mes.controller;


import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.common.system.base.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 生产分析报表 Controller
 * 
 * @author MES
 */
@Api(tags = "生产分析报表")
@RestController
@Slf4j
@RequestMapping("/mes/analysis")
public class MesAnalysisController extends BaseController {

    /**
     * 查询工单统计报表
     */
    @ApiOperation("查询工单统计报表")
    @GetMapping("/workorder/statistics")
    public AjaxResult getWorkorderStatistics(MesAnalysisQuery query) {
        // TODO: 实现工单统计数据查询
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalWorkorders", 156);
        statistics.put("completionRate", 87.5);
        statistics.put("qualifiedRate", 98.2);
        statistics.put("equipmentUtilization", 92.3);
        statistics.put("monthGrowth", 12.5);
        statistics.put("qualifiedGrowth", 2.1);
        return AjaxResult.success(statistics);
    }

    /**
     * 查询生产进度报表
     */
    @ApiOperation("查询生产进度报表")
    @GetMapping("/production/progress")
    public AjaxResult getProductionProgress(MesAnalysisQuery query) {
        // TODO: 实现生产进度查询
        List<Map<String, Object>> progressList = new ArrayList<>();
        
        Map<String, Object> item1 = new HashMap<>();
        item1.put("workorderCode", "WO20260328001");
        item1.put("productName", "产品 A");
        item1.put("plannedQuantity", 1000);
        item1.put("completedQuantity", 850);
        item1.put("status", "INPRODUCTION");
        item1.put("plannedStartDate", "2026-03-20");
        item1.put("plannedEndDate", "2026-03-30");
        item1.put("actualEndDate", null);
        progressList.add(item1);
        
        Map<String, Object> item2 = new HashMap<>();
        item2.put("workorderCode", "WO20260328002");
        item2.put("productName", "产品 B");
        item2.put("plannedQuantity", 500);
        item2.put("completedQuantity", 500);
        item2.put("status", "COMPLETED");
        item2.put("plannedStartDate", "2026-03-15");
        item2.put("plannedEndDate", "2026-03-25");
        item2.put("actualEndDate", "2026-03-24");
        progressList.add(item2);
        
        return AjaxResult.success(progressList);
    }

    /**
     * 查询 BOM 结构分析报表
     */
    @ApiOperation("查询 BOM 结构分析报表")
    @GetMapping("/bom/structure")
    public TableDataInfo getBomStructureAnalysis(@RequestParam(required = false) Long itemId) {
        super.startPage();
        List<Map<String, Object>> resultList = new ArrayList<>();
        
        // TODO: 实际应从数据库查询
        // 模拟数据
        if (itemId != null) {
            // 查询指定产品的 BOM 结构
            Map<String, Object> bom1 = createBomStructureItem(itemId, "产品 A", 3, 5, new BigDecimal("85.5"));
            resultList.add(bom1);
        } else {
            // 查询所有产品的 BOM 结构
            for (int i = 1; i <= 10; i++) {
                Map<String, Object> bom = createBomStructureItem((long)i, "产品" + i, 
                    new Random().nextInt(5) + 1, new Random().nextInt(20) + 5, 
                    new BigDecimal(Math.random() * 1000).setScale(2, RoundingMode.HALF_UP));
                resultList.add(bom);
            }
        }
        
        return getDataTable(resultList);
    }

    private TableDataInfo getDataTable(List<Map<String, Object>> resultList) {
        TableDataInfo dataTable = new TableDataInfo();
        dataTable.setCode(0);
        dataTable.setMsg("查询成功");
        dataTable.setTotal(resultList.size());
        dataTable.setRows(resultList);
        return dataTable;
    }

    /**
     * 创建 BOM 结构分析项
     */
    private Map<String, Object> createBomStructureItem(Long itemId, String itemName, 
                                                       int depth, int childCount, BigDecimal cost) {
        Map<String, Object> item = new HashMap<>();
        item.put("itemId", itemId);
        item.put("itemName", itemName);
        item.put("bomDepth", depth); // BOM 层级深度
        item.put("childCount", childCount); // 子件数量
        item.put("totalCost", cost); // 总成本
        item.put("materialCost", cost.multiply(new BigDecimal("0.6"))); // 物料成本
        item.put("laborCost", cost.multiply(new BigDecimal("0.2"))); // 人工成本
        item.put("manufacturingCost", cost.multiply(new BigDecimal("0.2"))); // 制造费用
        return item;
    }

    /**
     * 查询物料使用情况统计
     */
    @ApiOperation("查询物料使用情况统计")
    @GetMapping("/material/usage")
    public TableDataInfo getMaterialUsageStatistics(@RequestParam Long itemId) {
        super.startPage();
        List<Map<String, Object>> resultList = new ArrayList<>();
        
        // TODO: 实际应从数据库查询该物料在哪些 BOM 中被使用
        // 模拟数据
        for (int i = 1; i <= 5; i++) {
            Map<String, Object> usage = new HashMap<>();
            usage.put("bomId", i);
            usage.put("parentItemCode", "ITEM-" + String.format("%03d", i));
            usage.put("parentItemName", "父项物料" + i);
            usage.put("quantity", new BigDecimal(Math.random() * 10).setScale(2, RoundingMode.HALF_UP));
            usage.put("usageCount", new Random().nextInt(10) + 1); // 使用次数
            resultList.add(usage);
        }
        
        return getDataTable(resultList);
    }

    /**
     * 查询 BOM 变更频率分析
     */
    @ApiOperation("查询 BOM 变更频率分析")
    @GetMapping("/change/frequency")
    public TableDataInfo getChangeFrequencyAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        super.startPage();
        List<Map<String, Object>> resultList = new ArrayList<>();
        
        // TODO: 实际应从 base_bom_change_log 表查询变更历史
        // 模拟数据
        for (int i = 1; i <= 10; i++) {
            Map<String, Object> change = new HashMap<>();
            change.put("itemId", i);
            change.put("itemCode", "ITEM-" + String.format("%03d", i));
            change.put("itemName", "物料" + i);
            change.put("changeCount", new Random().nextInt(20) + 1); // 变更次数
            change.put("lastChangeTime", "2026-03-" + String.format("%02d", new Random().nextInt(28) + 1));
            change.put("changeType", new String[]{"新增", "修改", "删除"}[new Random().nextInt(3)]);
            resultList.add(change);
        }
        
        // 按变更次数降序排序
        resultList.sort((a, b) -> ((Integer)b.get("changeCount")).compareTo((Integer)a.get("changeCount")));
        
        return getDataTable(resultList);
    }

    /**
     * 查询成本趋势分析
     */
    @ApiOperation("查询成本趋势分析")
    @GetMapping("/cost/trend")
    public AjaxResult getCostTrendAnalysis(@RequestParam Long itemId) {
        // TODO: 实际应从 base_bom_cost 表查询历史成本数据
        // 模拟数据
        List<Map<String, Object>> trendList = new ArrayList<>();
        
        BigDecimal baseCost = new BigDecimal("1000");
        for (int i = 1; i <= 12; i++) {
            Map<String, Object> trend = new HashMap<>();
            trend.put("month", "2026-" + String.format("%02d", i));
            
            // 模拟成本波动
            BigDecimal fluctuation = new BigDecimal(Math.random() * 200 - 100);
            BigDecimal totalCost = baseCost.add(fluctuation).setScale(2, RoundingMode.HALF_UP);
            
            trend.put("materialCost", totalCost.multiply(new BigDecimal("0.6")));
            trend.put("laborCost", totalCost.multiply(new BigDecimal("0.2")));
            trend.put("manufacturingCost", totalCost.multiply(new BigDecimal("0.2")));
            trend.put("totalCost", totalCost);
            
            trendList.add(trend);
        }
        
        return AjaxResult.success(trendList);
    }

    /**
     * 查询工序产能分析
     */
    @ApiOperation("查询工序产能分析")
    @GetMapping("/process/capacity")
    public AjaxResult getProcessCapacityAnalysis(MesAnalysisQuery query) {
        // TODO: 实现工序产能分析查询
        List<Map<String, Object>> capacityList = new ArrayList<>();
        
        Map<String, Object> process1 = new HashMap<>();
        process1.put("processName", "加工工序");
        process1.put("standardTime", 8.0);
        process1.put("actualTime", 7.5);
        process1.put("plannedOutput", 1000);
        process1.put("actualOutput", 1050);
        capacityList.add(process1);
        
        Map<String, Object> process2 = new HashMap<>();
        process2.put("processName", "组装工序");
        process2.put("standardTime", 5.0);
        process2.put("actualTime", 5.2);
        process2.put("plannedOutput", 800);
        process2.put("actualOutput", 780);
        capacityList.add(process2);
        
        return AjaxResult.success(capacityList);
    }

    /**
     * 查询产品质量分析
     */
    @ApiOperation("查询产品质量分析")
    @GetMapping("/quality/statistics")
    public AjaxResult getQualityAnalysis(MesAnalysisQuery query) {
        // TODO: 实现质量分析查询
        Map<String, Object> qualityData = new HashMap<>();
        qualityData.put("totalProduced", 5000);
        qualityData.put("qualifiedCount", 4910);
        qualityData.put("unqualifiedCount", 90);
        qualityData.put("qualifiedRate", 98.2);
        qualityData.put("mainDefectType", "表面划痕");
        return AjaxResult.success(qualityData);
    }

    /**
     * 查询设备利用率
     */
    @ApiOperation("查询设备利用率")
    @GetMapping("/equipment/utilization")
    public AjaxResult getEquipmentUtilization(MesAnalysisQuery query) {
        // TODO: 实现设备利用率查询
        List<Map<String, Object>> equipmentList = new ArrayList<>();
        
        Map<String, Object> equip1 = new HashMap<>();
        equip1.put("equipmentName", "CNC-01");
        equip1.put("utilizationRate", 95.5);
        equip1.put("runningTime", 180);
        equip1.put("idleTime", 8);
        equipmentList.add(equip1);
        
        Map<String, Object> equip2 = new HashMap<>();
        equip2.put("equipmentName", "CNC-02");
        equip2.put("utilizationRate", 88.2);
        equip2.put("runningTime", 165);
        equip2.put("idleTime", 23);
        equipmentList.add(equip2);
        
        return AjaxResult.success(equipmentList);
    }

    /**
     * 导出生产报表
     */
    @ApiOperation("导出生产报表")
    @PostMapping("/export")
    public void exportProductionReport(MesAnalysisQuery query) {
        // TODO: 实现报表导出功能
        log.info("导出生产报表：" + query);
    }

    /**
     * 查询参数对象
     */
    public static class MesAnalysisQuery {
        private String workorderCode;
        private String productName;
        private String startDate;
        private String endDate;
        private String status;

        public String getWorkorderCode() {
            return workorderCode;
        }

        public void setWorkorderCode(String workorderCode) {
            this.workorderCode = workorderCode;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
