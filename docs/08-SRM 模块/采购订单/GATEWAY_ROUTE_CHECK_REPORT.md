# Gateway 路由配置 - MES 模块重构后完整版

**日期**: 2026-03-29  
**状态**: ✅ **需要更新**

---

## 🔍 问题分析

### 当前配置缺失

MES 模块已从 `system.mes` 独立为 `mes` 模块，但 Gateway 路由配置中**未包含 MES 相关路径**。

**影响范围**:
- ❌ `/mes/**` - MES 基础数据接口无法访问
- ❌ `/pro/**` - 生产管理接口无法访问
- ❌ `/qm/**` - 质量管理接口无法访问
- ❌ `/cal/**` - 排班日历接口无法访问
- ❌ `/aps/**` - APS 排程接口可能受影响

---

## ✅ 解决方案

### 方案 1：扩展 base-system 路由（推荐）⭐

在 `base-system` 路由中添加 MES 路径前缀：

```json
{
  "id": "base-system",
  "order": 0,
  "predicates": [
    {
      "name": "Path",
      "args": {
        "_genkey_0": "/sys/**",
        "_genkey_1": "/eoa/**",
        "_genkey_2": "/joa/**",
        "_genkey_3": "/jmreport/**",
        "_genkey_4": "/bigscreen/**",
        "_genkey_5": "/desform/**",
        "_genkey_6": "/online/**",
        "_genkey_8": "/act/**",
        "_genkey_9": "/plug-in/**",
        "_genkey_10": "/generic/**",
        "_genkey_11": "/v1/**",
        "_genkey_12": "/actBusiness/**",
        "_genkey_13": "/activiti/**",
        "_genkey_14": "/activiti_process/**",
        "_genkey_15": "/actProcessIns/**",
        "_genkey_16": "/actTask/**",
        "_genkey_17": "/wmsConfig/**",
        "_genkey_18": "/base/**",
        "_genkey_19": "/busi/**",
        "_genkey_20": "/v2/**",
        "_genkey_21": "/pz/**",
        "_genkey_22": "/ot/**",
        "_genkey_23": "/print/**",
        "_genkey_24": "/di/**",
        "_genkey_25": "/cont/**",
        "_genkey_26": "/bms/**",
        "_genkey_27": "/aps/**",
        "_genkey_28": "/comconf/**",
        "_genkey_29": "/di/**",
        "_genkey_30": "/wmsapp/**",
        "_genkey_31": "/wmsapi/**",
        "_genkey_32": "/sps/**",
        "_genkey_33": "/api/**",
        "_genkey_34": "/data/**",
        "_genkey_35": "/push/**",
        "_genkey_36": "/pda/**",
        "_genkey_37": "/Gm/**",
        // ========== MES 模块路径（新增） ==========
        "_genkey_38": "/mes/**",      // MES 基础数据
        "_genkey_39": "/pro/**",      // 生产管理
        "_genkey_40": "/qm/**",       // 质量管理
        "_genkey_41": "/cal/**"       // 排班日历
      }
    }
  ],
  "filters": [],
  "uri": "lb://base-system"
}
```

---

## 📋 MES 模块 Controller 路径清单

根据重构后的代码，MES 模块包含以下 REST 接口：

### 1. MES 基础数据 (`/mes/md/`)
- `/mes/md/bom/**` - BOM 管理
- `/mes/md/item/**` - 物料管理
- `/mes/md/workcenter/**` - 工作中心
- `/mes/md/routing/**` - 工艺路线

### 2. 生产管理 (`/pro/`)
- `/pro/task/**` - 生产任务
- `/pro/workorder/**` - 工单管理
- `/pro/order/**` - 生产订单

### 3. 质量管理 (`/qm/`)
- `/qm/inspect/**` - 质量检验
- `/qm/defect/**` - 缺陷管理

### 4. 排班管理 (`/cal/`)
- `/cal/plan/**` - 排班计划
- `/cal/team/**` - 班组管理
- `/cal/shift/**` - 班次管理
- `/cal/calendar/**` - 日历管理

### 5. APS 排程 (`/aps/`)
- `/aps/schedule/**` - 排程结果
- `/aps/optimize/**` - 优化计算

---

## 🎯 更新步骤

### 方式 1：通过 Nacos 配置中心更新（推荐）

1. 登录 Nacos 控制台
2. 找到配置 ID: `base-gateway-routes` (或类似名称)
3. 编辑配置，在 `base-system` 路由的 predicates 中添加 MES 路径
4. 保存并发布

### 方式 2：直接修改数据库

如果路由配置存储在数据库中：

```sql
-- 查询当前配置
SELECT * FROM gateway_route WHERE router_id = 'base-system';

-- 更新 predicates（示例）
UPDATE gateway_route 
SET predicates = '[{"name":"Path","args":{"_genkey_0":"/sys/**", ... , "_genkey_38":"/mes/**", "_genkey_39":"/pro/**", "_genkey_40":"/qm/**", "_genkey_41":"/cal/**"}}]'
WHERE router_id = 'base-system';
```

### 方式 3：修改 application.yml（如果使用该方式）

编辑文件：`java\base-cloud-module\base-cloud-gateway\src\main\resources\application.yml`

在 `spring.cloud.gateway.routes` 部分添加 MES 路径。

---

## ✅ 验证测试

更新配置后，需要进行以下验证：

### 1. 路由规则验证
```bash
# 查看 Gateway 日志，确认路由加载成功
kubectl logs -f <gateway-pod-name> | grep "RouteDefinition"
```

### 2. API 访问测试
```bash
# 测试 MES 接口
curl http://localhost:9999/mes/md/bom/list

# 测试生产接口
curl http://localhost:9999/pro/task/list

# 测试质量接口
curl http://localhost:9999/qm/inspect/list

# 测试排班接口
curl http://localhost:9999/cal/plan/list
```

### 3. Swagger 文档验证
访问：`http://localhost:9999/doc.html`
- 检查 MES 相关接口是否显示
- 尝试执行测试请求

---

## 📊 配置对比

| 配置项 | 重构前 | 重构后 | 状态 |
|--------|--------|--------|------|
| MES 路径 | 包含在 system 中 | 需显式添加 | ⚠️ 待更新 |
| 路由数量 | 7 个 | 7 个（或 8 个） | - |
| 服务名 | base-system | base-system | ✅ 不变 |
| URI 目标 | lb://base-system | lb://base-system | ✅ 不变 |

---

## 🎯 推荐操作

### 立即执行
1. ✅ 在 Nacos 中添加 MES 路由路径
2. ✅ 重启 Gateway 服务（如果需要）
3. ✅ 测试 MES 相关 API

### 后续优化
1. 考虑是否为 MES 创建独立路由（便于未来拆分）
2. 添加限流、熔断等高级配置
3. 完善监控告警

---

## 📚 相关文档

- [Gateway 路由配置文档](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/)
- [Nacos 配置管理](https://nacos.io/zh-cn/docs/quick-start.html)
- [MES_REFACTOR_FINAL_BUILD_SUCCESS.md](file://d:\项目代码\jixiwmes\java\MES_REFACTOR_FINAL_BUILD_SUCCESS.md) - MES 重构完成报告

---

*报告版本：v1.0-GATEWAY-CHECK*  
*创建日期：2026-03-29*  
*状态：**需要更新配置***

**⚠️ 重要提示：请立即更新 Gateway 路由配置以支持 MES 模块！**
