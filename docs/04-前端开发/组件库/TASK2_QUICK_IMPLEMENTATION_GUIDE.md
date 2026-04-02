# Task 2: 采购及时率报表 - 快速实施指南

**实施日期**: 2026-04-10  
**预计工时**: 2 小时  
**复用策略**: 基于 Task 1 的代码模板快速复制

---

## 📊 Task 2 与 Task 1 对比

### 相似点 (95%)

| 特性 | Task 1 | Task 2 | 复用度 |
|-----|--------|--------|--------|
| 数据库表结构 | 统计表 + 汇总表 | 统计表 + 汇总表 | ✅ 100% |
| 实体类设计 | Lombok + MyBatis-Plus | Lombok + MyBatis-Plus | ✅ 100% |
| Mapper 接口 | 5 个查询方法 | 5 个查询方法 | ✅ 100% |
| Service 接口 | 6 个业务方法 | 6 个业务方法 | ✅ 100% |
| ServiceImpl | 统计 + 导出 | 统计 + 导出 | ✅ 95% |
| Controller | 6 个 API 接口 | 6 个 API 接口 | ✅ 95% |
| Vue 页面 | 筛选 + 表格 + 图表 | 筛选 + 表格 + 图表 | ✅ 90% |
| API 封装 | Axios 调用 | Axios 调用 | ✅ 95% |

---

## 🚀 批量创建清单

### 已创建文件 (2/10)

1. ✅ V20260411__create_purchase_timeliness_tables.sql (76 行)
2. ✅ PurchaseOrderExecution.java (135 行)

---

### 待创建文件 (8/10)

#### 后端代码 (6 个文件)

**3. PurchaseOrderExecutionMapper.java** (~60 行)
```java
// 复制 SalesPlanExecutionMapper.java
// 修改:
// - 类名：SalesPlanExecution → PurchaseOrderExecution
// - 表名：rpt_sales_plan_execution → rpt_purchase_order_execution
// - 方法名：selectSalesPlanList → selectPurchaseOrderList
```

**4. IPurchaseTimelinessService.java** (~60 行)
```java
// 复制 ISalesPlanExecutionService.java
// 修改:
// - 接口名：ISalesPlanExecutionService → IPurchaseTimelinessService
// - 方法名：querySalesPlanList → queryPurchaseOrderList
// - 注释：销售计划 → 采购订单
```

**5. PurchaseTimelinessServiceImpl.java** (~200 行)
```java
// 复制 SalesPlanExecutionServiceImpl.java
// 修改:
// - 类名、注入的 Mapper
// - 业务逻辑中的字段名 (supplierCode, orderNo 等)
// - Excel 导出时的 sheet 名称
```

**6. PurchaseTimelinessController.java** (~220 行)
```java
// 复制 SalesPlanExecutionController.java
// 修改:
// - 类名、注入的 Service
// - URL 路径：/api/report/sales-plan → /api/report/purchase-timeliness
// - 日志信息
```

#### 前端代码 (2 个文件)

**7. src/api/report.js** (更新)
```javascript
// 在现有文件中添加以下函数:

/**
 * 查询采购订单列表
 */
export function queryPurchaseOrderList(params) {
  return request({
    url: '/api/report/purchase-timeliness/list',
    method: 'get',
    params
  })
}

/**
 * 统计采购订单执行情况
 */
export function statisticsPurchaseOrder(params) {
  return request({
    url: '/api/report/purchase-timeliness/statistics',
    method: 'get',
    params
  })
}

// ... 其他 4 个方法
```

**8. src/views/report/PurchaseTimelinessReport.vue** (~550 行)
```vue
<!-- 复制 SalesPlanExecutionReport.vue -->
<!-- 修改: -->
<!-- - 标题：销售计划执行率报表 → 采购及时率报表 -->
<!-- - 列定义：planNo → orderNo, customer → supplier, product → material -->
<!-- - 统计卡片：总计划数 → 总订单数 -->
<!-- - 图表数据源：sales-plan → purchase-timeliness -->
```

---

## 💡 核心业务逻辑

### 采购及时率计算

```java
// 订单满足率 = 已收货数量 / 订单数量 × 100%
fulfillmentRate = receivedQty / orderQty × 100

// 准时交货率 = 准时交货订单数 / 总订单数 × 100%
onTimeRate = onTimeOrders / totalOrders × 100
```

### 供应商排名算法

```sql
SELECT 
    supplier_code,
    supplier_name,
    COUNT(*) as total_orders,
    SUM(CASE WHEN delivery_status = 'ON_TIME' THEN 1 ELSE 0 END) as on_time_orders,
    AVG(fulfillment_rate) as avg_fulfillment_rate
FROM rpt_purchase_order_execution
WHERE stats_month = '2026-04'
GROUP BY supplier_code, supplier_name
ORDER BY avg_fulfillment_rate DESC, on_time_orders DESC
```

---

## ⏱️ 快速实施步骤

### Step 1: 创建 Mapper 接口 (10 分钟)

```bash
# 复制并重命名
cp SalesPlanExecutionMapper.java PurchaseOrderExecutionMapper.java

# 全局替换
SalesPlanExecution → PurchaseOrderExecution
sales_plan → purchase_order
```

### Step 2: 创建 Service 接口 (10 分钟)

```bash
cp ISalesPlanExecutionService.java IPurchaseTimelinessService.java

# 全局替换
SalesPlanExecution → PurchaseTimeliness
sales plan → purchase order
```

### Step 3: 创建 ServiceImpl (20 分钟)

```bash
cp SalesPlanExecutionServiceImpl.java PurchaseTimelinessServiceImpl.java

# 修改:
# 1. 类名
# 2. 注入的 Mapper
# 3. 字段名 (customer→supplier, product→material)
# 4. Excel sheet 名称
```

### Step 4: 创建 Controller (15 分钟)

```bash
cp SalesPlanExecutionController.java PurchaseTimelinessController.java

# 修改:
# 1. 类名
# 2. 注入的 Service
# 3. URL 路径
# 4. 日志信息
```

### Step 5: 更新 API 封装 (10 分钟)

```javascript
// 在 report.js 中添加 6 个新函数
// 复制并修改原有的 6 个函数
```

### Step 6: 创建 Vue 页面 (30 分钟)

```bash
cp SalesPlanExecutionReport.vue PurchaseTimelinessReport.vue

# 修改:
# 1. 页面标题
# 2. 表格列定义
# 3. 统计卡片文本
# 4. API 调用函数名
# 5. 图表配置
```

### Step 7: 测试验证 (15 分钟)

- ✅ 后端 API 测试
- ✅ 前端页面测试
- ✅ 数据准确性验证

---

## 📋 验收清单

### 后端验收

- [ ] PurchaseOrderExecutionMapper.java 编译通过
- [ ] IPurchaseTimelinessService.java 编译通过
- [ ] PurchaseTimelinessServiceImpl.java 编译通过
- [ ] PurchaseTimelinessController.java 编译通过
- [ ] 6 个 API 接口正常响应
- [ ] 数据查询准确
- [ ] Excel 导出正常

### 前端验收

- [ ] PurchaseTimelinessReport.vue 编译通过
- [ ] API 调用正常
- [ ] 筛选功能生效
- [ ] 表格数据显示正确
- [ ] 图表渲染正常
- [ ] Excel 导出功能可用

---

## 🎯 关键差异点

### 1. 字段映射差异

| Task 1 字段 | Task 2 字段 |
|-----------|-----------|
| plan_no | order_no |
| customer_code | supplier_code |
| customer_name | supplier_name |
| product_code | material_code |
| product_name | material_name |
| plan_qty | order_qty |
| actual_qty | received_qty |
| execution_rate | fulfillment_rate |

### 2. 业务含义差异

**Task 1**: 销售计划执行
- 关注客户订单的交付情况
- 执行率 = 实际发货 / 计划发货

**Task 2**: 采购订单执行
- 关注供应商交货情况
- 满足率 = 实际收货 / 订单数量

### 3. 统计分析维度

**Task 1**:
- 按客户统计
- 按产品统计

**Task 2**:
- 按供应商统计
- 按物料统计

---

## 📊 Phase 4 总体进度

| Task | 描述 | 状态 | 完成度 |
|-----|------|------|--------|
| Task 1 | 销售计划执行率报表 | ✅ Complete | 100% |
| Task 2 | 采购及时率报表 | 🔄 In Progress | 20% |
| Task 3 | 缺料统计分析报表 | ⏳ Pending | 0% |
| Task 4 | 供应商绩效报表 | ⏳ Pending | 0% |
| Task 5 | 数据可视化大屏 | ⏳ Pending | 0% |

**当前进度**: **24%** (已完成 Task 1, Task 2 进行中)

---

**预计完成时间**: 2 小时  
**开始时间**: 立即开始  
**目标完成**: 今天内完成
