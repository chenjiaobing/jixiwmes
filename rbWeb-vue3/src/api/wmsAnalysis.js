// WMS高级分析功能API配置
const wmsAnalysisApi = {
  // 需求预测分析
  demandForecast: {
    list: '/analysis/demandForecast/list',
    execute: '/analysis/demandForecast/execute',
    getByMaterial: '/analysis/demandForecast/material/',
    getTrend: '/analysis/demandForecast/trend',
    export: '/analysis/demandForecast/export'
  },
  
  // 库存健康度评分
  stockHealth: {
    list: '/analysis/stockHealth/list',
    execute: '/analysis/stockHealth/execute',
    getByMaterial: '/analysis/stockHealth/material/',
    getStatistics: '/analysis/stockHealth/statistics',
    export: '/analysis/stockHealth/export'
  },
  
  // 订单履行效率分析
  orderFulfillment: {
    list: '/analysis/orderFulfillment/list',
    execute: '/analysis/orderFulfillment/execute',
    getByOrder: '/analysis/orderFulfillment/order/',
    getBottlenecks: '/analysis/orderFulfillment/bottlenecks',
    export: '/analysis/orderFulfillment/export'
  },
  
  // 供应商绩效分析
  supplierPerformance: {
    list: '/analysis/supplierPerformance/list',
    execute: '/analysis/supplierPerformance/execute',
    getBySupplier: '/analysis/supplierPerformance/supplier/',
    getRanking: '/analysis/supplierPerformance/ranking',
    export: '/analysis/supplierPerformance/export'
  },
  
  // 批次追溯分析
  batchTrace: {
    list: '/analysis/batchTrace/list',
    forwardTrace: '/analysis/batchTrace/forward/',
    reverseTrace: '/analysis/batchTrace/reverse/',
    getTraceTree: '/analysis/batchTrace/tree/',
    export: '/analysis/batchTrace/export'
  },
  
  // 运输路线优化
  transportRoute: {
    list: '/analysis/transportRoute/list',
    optimize: '/analysis/transportRoute/optimize',
    getByOrder: '/analysis/transportRoute/order/',
    export: '/analysis/transportRoute/export'
  },
  
  // 人力资源利用率分析
  humanResource: {
    list: '/analysis/humanResource/list',
    execute: '/analysis/humanResource/execute',
    getByEmployee: '/analysis/humanResource/employee/',
    getRanking: '/analysis/humanResource/ranking',
    export: '/analysis/humanResource/export'
  },
  
  // 设备利用率分析
  deviceUtilization: {
    list: '/analysis/deviceUtilization/list',
    execute: '/analysis/deviceUtilization/execute',
    getByDevice: '/analysis/deviceUtilization/device/',
    getStatistics: '/analysis/deviceUtilization/statistics',
    export: '/analysis/deviceUtilization/export'
  },
  
  // 包装优化分析
  packageOptimization: {
    list: '/analysis/packageOptimization/list',
    optimize: '/analysis/packageOptimization/optimize',
    getByMaterial: '/analysis/packageOptimization/material/',
    compareSchemes: '/analysis/packageOptimization/compare',
    export: '/analysis/packageOptimization/export'
  },
  
  // 库存周转率分析
  stockTurnover: {
    list: '/analysis/turnover/list',
    execute: '/analysis/turnover/execute',
    getByMaterial: '/analysis/turnover/material/',
    getStatistics: '/analysis/turnover/statistics',
    getRanking: '/analysis/turnover/ranking',
    export: '/analysis/turnover/export'
  },
  
  // 库存ABC分析
  stockAbc: {
    list: '/analysis/abc/list',
    execute: '/analysis/abc/execute',
    getByMaterial: '/analysis/abc/material/',
    getStatistics: '/analysis/abc/statistics',
    export: '/analysis/abc/export'
  },
  
  // 库存补货建议
  stockReplenishment: {
    list: '/analysis/replenishment/list',
    generate: '/analysis/replenishment/generate',
    getByMaterial: '/analysis/replenishment/material/',
    getStatistics: '/analysis/replenishment/statistics',
    export: '/analysis/replenishment/export'
  },
  
  // 库存预警分析
  stockWarning: {
    list: '/analysis/warning/list',
    execute: '/analysis/warning/execute',
    getByMaterial: '/analysis/warning/material/',
    getStatistics: '/analysis/warning/statistics',
    export: '/analysis/warning/export'
  },
  
  // 库位优化建议
  locationOptimization: {
    list: '/analysis/location/list',
    generate: '/analysis/location/generate',
    getByMaterial: '/analysis/location/material/',
    updateStatus: '/analysis/location/updateStatus',
    export: '/analysis/location/export'
  },
  
  // 拣货路径优化
  pickingPath: {
    list: '/analysis/pickingPath/list',
    optimize: '/analysis/pickingPath/optimize',
    getByOrder: '/analysis/pickingPath/order/',
    export: '/analysis/pickingPath/export'
  },
  
  // 库存盘点差异分析
  stockCountDifference: {
    list: '/analysis/stockCountDifference/list',
    execute: '/analysis/stockCountDifference/execute/',
    getByCountOrder: '/analysis/stockCountDifference/byCountOrderNo/',
    updateHandleStatus: '/analysis/stockCountDifference/updateHandleStatus',
    batchUpdateHandleStatus: '/analysis/stockCountDifference/batchUpdateHandleStatus',
    getStatistics: '/analysis/stockCountDifference/statistics',
    export: '/analysis/stockCountDifference/export',
    info: '/analysis/stockCountDifference/info/'
  },
  
  // 仓储综合分析报表API
  comprehensiveReport: {
    // 库存状态实时监控报表
    inventoryStatus: '/wms/analysis/inventoryStatus',
    // 库存历史趋势分析报表
    inventoryHistoryTrend: '/wms/analysis/inventoryHistoryTrend',
    // 库存周转率分析报表
    inventoryTurnover: '/wms/analysis/inventoryTurnover',
    // 入库时效分析报表
    inboundEfficiency: '/wms/analysis/inboundEfficiency',
    // 入库环节工作效率分析报表
    inboundWorkflowEfficiency: '/wms/analysis/inboundWorkflowEfficiency',
    // 供应商交货准时率分析报表
    supplierDeliveryPunctuality: '/wms/analysis/supplierDeliveryPunctuality',
    // 库存分布分析报表
    inventoryDistribution: '/wms/analysis/inventoryDistribution',
    // 物料分类库存分析报表
    materialCategoryInventory: '/wms/analysis/materialCategoryInventory',
    // 库存预警报表
    inventoryWarning: '/wms/analysis/inventoryWarning',
    // 仓储作业效率综合分析报表
    warehouseOperationEfficiency: '/wms/analysis/warehouseOperationEfficiency',
    // 库存准确性分析报表
    inventoryAccuracy: '/wms/analysis/inventoryAccuracy',
    // 多维度交叉分析报表
    multiDimensionCrossAnalysis: '/wms/analysis/multiDimensionCrossAnalysis',
    // 库位利用率分析报表
    locationUtilization: '/wms/analysis/locationUtilization',
    // 物料生命周期分析报表
    materialLifecycle: '/wms/analysis/materialLifecycle',
    // 供应商供货稳定性分析报表
    supplierSupplyStability: '/wms/analysis/supplierSupplyStability',
    // 仓储资源利用率分析报表
    warehouseResourceUtilization: '/wms/analysis/warehouseResourceUtilization',
    // 异常库存分析报表
    abnormalInventory: '/wms/analysis/abnormalInventory',
    // 实时库存监控看板
    realTimeInventoryMonitor: '/wms/analysis/realTimeInventoryMonitor',
    // 入库验收效率分析报表
    inboundInspectionEfficiency: '/wms/analysis/inboundInspectionEfficiency',
    // 库存ABC分类分析报表
    inventoryAbcClassification: '/wms/analysis/inventoryAbcClassification',
    // 库存周转率ABC分析报表
    inventoryTurnoverAbc: '/wms/analysis/inventoryTurnoverAbc',
    // 仓库安全库存分析报表
    warehouseSafetyStock: '/wms/analysis/warehouseSafetyStock',
    // 库存盘点差异分析报表
    inventoryCheckDifference: '/wms/analysis/inventoryCheckDifference',
    // 器具利用率分析报表
    containerUtilization: '/wms/analysis/containerUtilization',
    // 仓库作业时间维度分析报表
    warehouseOperationTimeDimension: '/wms/analysis/warehouseOperationTimeDimension',
    // 库存与订单关联分析报表
    inventoryOrder关联分析: '/wms/analysis/inventoryOrder关联分析',
    // 根据报表类型获取报表数据
    getReportByType: '/wms/analysis/getReportByType'
  }
};

export default wmsAnalysisApi;
