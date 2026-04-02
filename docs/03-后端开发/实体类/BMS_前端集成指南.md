# BMS 计费管理模块前端集成指南

**项目**: jixiwmes - BMS 计费管理模块  
**日期**: 2026-03-29  
**模式**: 前后端分离 + 微服务架构  

---

## 📋 **目录**

1. [后端接口概览](#1-后端接口概览)
2. [API 文件清单](#2-api 文件清单)
3. [页面文件清单](#3-页面文件清单)
4. [路由配置](#4-路由配置)
5. [数据库菜单配置](#5-数据库菜单配置)
6. [Vue2 与 Vue3 代码差异](#6-vue2 与 vue3 代码差异)

---

## 1. 后端接口概览

### 1.1 成本分摊管理 (BmsAllocation)

**Controller**: `BmsAllocationController.java`  
**基础路径**: `/bms/api/allocation`

| 接口 | 方法 | URL | 说明 |
|------|------|-----|------|
| 执行费用分摊 | POST | `/execute` | 根据规则执行成本分摊 |
| 查询分摊明细 | GET | `/list` | 分页查询分摊记录 |

#### 1.1.1 执行费用分摊

**请求示例**:
```bash
POST /bms/api/allocation/execute?ruleId=1234567890&allocDate=2026-03-29&totalAmount=300000.00
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| ruleId | Long | 是 | 分摊规则 ID |
| allocDate | Date | 是 | 分摊日期 (yyyy-MM-dd) |
| totalAmount | BigDecimal | 是 | 待分摊总额 |

**返回数据结构**:
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {
    "totalCount": 3,
    "totalAmount": 300000.00,
    "allocations": [...]
  }
}
```

---

### 1.2 预算管理 (BmsBudget)

**Controller**: `BmsBudgetController.java`  
**基础路径**: `/bms/api/budget`

| 接口 | 方法 | URL | 说明 |
|------|------|-----|------|
| 编制预算 | POST | `/create` | 新增预算 |
| 预算调整 | PUT | `/adjust` | 调整预算金额 |
| 预算执行查询 | GET | `/query` | 查询预算及执行率 |
| 检查预算 | GET | `/check` | 检查预算是否充足 |

---

### 1.3 对账管理 (BmsReconciliation)

**Controller**: `BmsReconciliationController.java`  
**基础路径**: `/bms/api/reconcile`

| 接口 | 方法 | URL | 说明 |
|------|------|-----|------|
| 执行自动对账 | POST | `/auto` | 执行 WMS-BMS 对账 |
| 处理对账差异 | POST | `/handle` | 处理差异记录 |
| 查询对账记录 | GET | `/list` | 查询对账结果 |

---

### 1.4 毛利分析 (BmsProfitAnalysis)

**Controller**: `BmsProfitController.java`  
**基础路径**: `/bms/api/profit`

| 接口 | 方法 | URL | 说明 |
|------|------|-----|------|
| 计算毛利 | POST | `/calculate` | 计算销售订单毛利 |
| 毛利报告 | GET | `/report` | 查询期间毛利分析 |
| 客户汇总 | GET | `/summarize/customer` | 客户毛利汇总 |
| 产品汇总 | GET | `/summarize/product` | 产品毛利汇总 |

---

## 2. API 文件清单

### rbWeb (Vue2) 和 rbWeb-vue3 (Vue3) 共用

| 文件名 | 路径 | 功能 | 行数 |
|--------|------|------|------|
| **bmsAllocation.js** | `src/api/wms/bms/bmsAllocation.js` | 成本分摊 API | ~60 |
| **bmsBudget.js** | `src/api/wms/bms/bmsBudget.js` | 预算管理 API | ~80 |
| **bmsReconciliation.js** | `src/api/wms/bms/bmsReconciliation.js` | 对账管理 API | ~60 |
| **bmsProfit.js** | `src/api/wms/bms/bmsProfit.js` | 毛利分析 API | ~80 |

---

## 3. 页面文件清单

### rbWeb (Vue2 + Ant Design Vue 1.x)

| 文件名 | 路径 | 功能 | 行数 |
|--------|------|------|------|
| **allocationList.vue** | `src/views/wms/bms/allocationList.vue` | 成本分摊列表 | ~350 |
| **budgetList.vue** | `src/views/wms/bms/budgetList.vue` | 预算管理列表 | ~400 |
| **reconciliationList.vue** | `src/views/wms/bms/reconciliationList.vue` | 对账管理列表 | ~380 |
| **profitAnalysis.vue** | `src/views/wms/bms/profitAnalysis.vue` | 毛利分析报表 | ~420 |

### rbWeb-vue3 (Vue3 + Element Plus)

| 文件名 | 路径 | 功能 | 行数 |
|--------|------|------|------|
| **allocationList.vue** | `src/views/wms/bms/allocationList.vue` | 成本分摊列表 | ~320 |
| **budgetList.vue** | `src/views/wms/bms/budgetList.vue` | 预算管理列表 | ~370 |
| **reconciliationList.vue** | `src/views/wms/bms/reconciliationList.vue` | 对账管理列表 | ~350 |
| **profitAnalysis.vue** | `src/views/wms/bms/profitAnalysis.vue` | 毛利分析报表 | ~390 |

---

## 4. 路由配置

### rbWeb (Vue2) - src/router/index.js

```javascript
{
  path: '/wms/bms',
  name: 'BMS',
  component: RouteView,
  redirect: '/wms/bms/allocation',
  meta: { title: 'BMS 计费管理', icon: 'money-collect', permission: ['bms'] },
  children: [
    {
      path: '/wms/bms/allocation',
      name: 'BmsAllocation',
      component: () => import('@/views/wms/bms/allocationList'),
      meta: { title: '成本分摊', icon: 'exchange', permission: ['bms:allocation:list'] }
    },
    {
      path: '/wms/bms/budget',
      name: 'BmsBudget',
      component: () => import('@/views/wms/bms/budgetList'),
      meta: { title: '预算控制', icon: 'control', permission: ['bms:budget:list'] }
    },
    {
      path: '/wms/bms/reconciliation',
      name: 'BmsReconciliation',
      component: () => import('@/views/wms/bms/reconciliationList'),
      meta: { title: '对账管理', icon: 'check-circle', permission: ['bms:reconciliation:list'] }
    },
    {
      path: '/wms/bms/profit',
      name: 'BmsProfit',
      component: () => import('@/views/wms/bms/profitAnalysis'),
      meta: { title: '毛利分析', icon: 'line-chart', permission: ['bms:profit:list'] }
    }
  ]
}
```

### rbWeb-vue3 (Vue3) - src/router/index.js

```javascript
{
  path: '/wms/bms',
  name: 'BMS',
  component: RouteView,
  redirect: '/wms/bms/allocation',
  meta: { title: 'BMS 计费管理', icon: 'MoneyCollectOutlined', permission: ['bms'] },
  children: [
    {
      path: '/wms/bms/allocation',
      name: 'BmsAllocation',
      component: () => import('@/views/wms/bms/allocationList.vue'),
      meta: { title: '成本分摊', icon: 'ExchangeOutlined', permission: ['bms:allocation:list'] }
    },
    // ... 其他路由类似
  ]
}
```

---

## 5. 数据库菜单配置

详见：[bms_menu_config.sql](./bms_menu_config.sql)

---

## 6. Vue2 与 Vue3 代码差异

### 6.1 API 调用方式

**Vue2**:
```javascript
import request from '@/api/manage'

export function executeAllocation(data) {
  return request({
    url: '/bms/api/allocation/execute',
    method: 'post',
    params: data
  })
}
```

**Vue3**:
```typescript
import request from '@/utils/request'

export function executeAllocation(data: any) {
  return request({
    url: '/bms/api/allocation/execute',
    method: 'post',
    params: data
  })
}
```

### 6.2 组件语法

**Vue2 Options API**:
```vue
<script>
export default {
  name: 'BmsAllocationList',
  data() {
    return {
      loading: false,
      list: []
    }
  },
  methods: {
    loadData() {
      this.loading = true
      list(this.queryParams).then(res => {
        this.list = res.data.records
      }).finally(() => {
        this.loading = false
      })
    }
  },
  mounted() {
    this.loadData()
  }
}
</script>
```

**Vue3 Composition API**:
```vue
<script setup>
import { ref, onMounted } from 'vue'

const loading = ref(false)
const list = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await listApi(queryParams.value)
    list.value = res.data.records
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
```

### 6.3 UI 组件映射

| Element Plus (Vue3) | Ant Design Vue (Vue2) |
|---------------------|----------------------|
| `<el-form>` | `<a-form>` |
| `<el-input>` | `<a-input>` |
| `<el-select>` | `<a-select>` |
| `<el-button>` | `<a-button>` |
| `<el-table>` | `<a-table>` |
| `<el-dialog>` | `<j-modal>` |
| `<el-pagination>` | `<a-pagination>` |

---

## 7. 实施步骤

### Step 1: 创建 API 文件
```bash
# rbWeb
mkdir -p rbWeb/src/api/wms/bms

# rbWeb-vue3
mkdir -p rbWeb-vue3/src/api/wms/bms
```

### Step 2: 创建页面文件
```bash
# rbWeb
mkdir -p rbWeb/src/views/wms/bms

# rbWeb-vue3
mkdir -p rbWeb-vue3/src/views/wms/bms
```

### Step 3: 执行数据库脚本
```bash
sqlcmd -S localhost -d jixiwms -i bms_menu_config.sql
```

### Step 4: 验证集成
1. 启动后端服务
2. 启动前端开发服务器
3. 访问 BMS 菜单测试功能

---

**文档版本**: V1.0  
**编制日期**: 2026-03-29  
**适用范围**: rbWeb (Vue2) + rbWeb-vue3 (Vue3)
