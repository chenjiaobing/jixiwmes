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
  
  // 库存周转率分析
  stockTurnover: {
    list: '/analysis/turnover/list',
    execute: '/analysis/turnover/execute',
    getByMaterial: '/analysis/turnover/material/',
    getStatistics: '/analysis/turnover/statistics',
    getRanking: '/analysis/turnover/ranking',
    export: '/analysis/turnover/export'
  },
  
  // 库存预警分析
  stockWarning: {
    list: '/analysis/warning/list',
    execute: '/analysis/warning/execute',
    getByMaterial: '/analysis/warning/material/',
    getStatistics: '/analysis/warning/statistics',
    export: '/analysis/warning/export'
  }
};

export default wmsAnalysisApi;
