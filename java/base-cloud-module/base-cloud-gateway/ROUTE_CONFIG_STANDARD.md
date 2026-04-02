# Gateway 路由配置标准格式

**版本**: v2.0  
**最后更新**: 2026-04-01

---

## 📋 配置格式对比

### 旧格式 (不推荐) ❌

```json
{
  "id": "base-system",
  "routerId": "base-system",
  "name": "base-system",
  "uri": "lb://base-system",
  "predicates": "[{\"name\":\"Path\",\"args\":[\"/sys/**,/eoa/**,/v1/**\"]}]",
  "filters": "[]",
  "status": 1
}
```

**问题**:
- ❌ `predicates` 是字符串而不是对象数组
- ❌ `args` 是数组而不是对象
- ❌ 缺少 `order` 字段控制优先级
- ❌ 路径全部写在一个字符串中，不易维护

---

### 新格式 (标准推荐) ✅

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
        "_genkey_2": "/v1/**"
      }
    }
  ],
  "filters": [],
  "uri": "lb://base-system",
  "status": 1,
  "stripPrefix": 0,
  "retryable": 0,
  "persist": 0
}
```

**优势**:
- ✅ `predicates` 是对象数组，结构清晰
- ✅ `args` 使用 `_genkey_N` 键值对，每个路径独立
- ✅ `order` 字段明确控制路由优先级
- ✅ 易于添加、删除、修改路径

---

## 📊 完整的路由配置示例

```json
[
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
          "_genkey_7": "/act/**",
          "_genkey_8": "/plug-in/**",
          "_genkey_9": "/generic/**",
          "_genkey_10": "/v1/**",
          "_genkey_11": "/actBusiness/**",
          "_genkey_12": "/activiti/**",
          "_genkey_13": "/activiti_process/**",
          "_genkey_14": "/actProcessIns/**",
          "_genkey_15": "/actTask/**",
          "_genkey_16": "/wmsConfig/**",
          "_genkey_17": "/base/**",
          "_genkey_18": "/busi/**",
          "_genkey_19": "/v2/**",
          "_genkey_20": "/pz/**",
          "_genkey_21": "/ot/**",
          "_genkey_22": "/print/**",
          "_genkey_23": "/di/**",
          "_genkey_24": "/cont/**",
          "_genkey_25": "/bms/**",
          "_genkey_26": "/aps/**",
          "_genkey_27": "/comconf/**",
          "_genkey_28": "/wmsapp/**",
          "_genkey_29": "/wmsapi/**",
          "_genkey_30": "/sps/**",
          "_genkey_31": "/api/**",
          "_genkey_32": "/data/**",
          "_genkey_33": "/push/**",
          "_genkey_34": "/pda/**",
          "_genkey_35": "/Gm/**",
          "_genkey_36": "/mes/**",
          "_genkey_37": "/pro/**",
          "_genkey_38": "/qm/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb://base-system",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-demo",
    "order": 1,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/mock/**",
          "_genkey_1": "/test/**",
          "_genkey_2": "/bigscreen/template1/**",
          "_genkey_3": "/bigscreen/template2/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb://base-demo",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-system-websocket",
    "order": 2,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/websocket/**",
          "_genkey_1": "/eoaSocket/**",
          "_genkey_2": "/newsWebsocket/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb:ws://base-system",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-demo-websocket",
    "order": 3,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/vxeSocket/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb:ws://base-demo",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-bi",
    "order": 4,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/bigscreen/**",
          "_genkey_1": "/basebi/**",
          "_genkey_2": "/bi-visual/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb://base-bi",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-lw",
    "order": 5,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/wms/**",
          "_genkey_1": "/document/**",
          "_genkey_2": "/push/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb://base-lw",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-cfca",
    "order": 6,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/wms/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb://base-cfca",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  }
]
```

---

## 🔍 字段详解

### 必填字段

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| **id** | String | 路由唯一标识 | `"base-system"` |
| **order** | Integer | 路由优先级 (数字越小优先级越高) | `0` |
| **predicates** | Array | 断言数组 | `[{"name":"Path",...}]` |
| **uri** | String | 目标服务地址 | `"lb://base-system"` |

---

### predicates 断言对象

#### Path 断言结构

```json
{
  "name": "Path",
  "args": {
    "_genkey_0": "/path1/**",
    "_genkey_1": "/path2/**",
    "_genkey_2": "/path3/**"
  }
}
```

**关键点**:
- ✅ `name`: 固定为 `"Path"`
- ✅ `args`: 使用 `_genkey_N` 作为键
- ✅ 每个路径单独一个键值对
- ✅ `_genkey_N` 中的 N 从 0 开始递增

---

### 可选字段

| 字段 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| **filters** | Array | `[]` | 过滤器数组 |
| **status** | Integer | `1` | 状态 (1=启用，0=禁用) |
| **stripPrefix** | Integer | `0` | 路径截取层数 |
| **retryable** | Integer | `0` | 是否可重试 (1=是，0=否) |
| **persist** | Integer | `0` | 是否持久化 (1=是，0=否) |

---

## 🎯 路由优先级说明

### order 字段的作用

Gateway 按照 `order` 字段的值**从小到大**匹配路由:

```json
[
  {
    "id": "route-1",
    "order": 0,    // ⭐ 最高优先级，最先匹配
    "predicates": [...]
  },
  {
    "id": "route-2",
    "order": 1,    // 第二优先级
    "predicates": [...]
  },
  {
    "id": "route-3",
    "order": 2,    // 第三优先级
    "predicates": [...]
  }
]
```

### 匹配流程

```\n用户请求：/sys/user/list\n   ↓\n按 order 顺序检查路由:\n   ↓\norder=0: base-system → /sys/** ✅ 匹配!\n   ↓\n转发到：lb://base-system\n```\n\n---

## 📝 配置建议

### 1. 路由分类和排序

按照以下顺序组织路由:

```json
[
  // System 核心模块 (order: 0-9)
  { \"id\": \"base-system\", \"order\": 0, ... },
  
  // Demo 测试模块 (order: 10-19)
  { \"id\": \"base-demo\", \"order\": 10, ... },
  
  // WebSocket 模块 (order: 20-29)
  { \"id\": \"base-system-websocket\", \"order\": 20, ... },
  
  // BI 可视化模块 (order: 30-39)
  { \"id\": \"base-bi\", \"order\": 30, ... },
  
  // WMS 物流模块 (order: 40-49)
  { \"id\": \"base-lw\", \"order\": 40, ... },
  
  // 其他扩展模块 (order: 50+)
  { \"id\": \"base-cfca\", \"order\": 50, ... }
]
```

---

### 2. 路径分组建议

将相关的路径放在同一个路由中:

```json\n{\n  \"id\": \"base-system\",\n  \"predicates\": [{\n    \"name\": \"Path\",\n    \"args\": {\n      // 系统管理相关\n      \"_genkey_0\": \"/sys/**\",\n      \"_genkey_1\": \"/eoa/**\",\n      \"_genkey_2\": \"/joa/**\",\n      \n      // 报表相关\n      \"_genkey_3\": \"/jmreport/**\",\n      \"_genkey_4\": \"/bigscreen/**\",\n      \n      // 表单相关\n      \"_genkey_5\": \"/desform/**\",\n      \"_genkey_6\": \"/online/**\",\n      \n      // 工作流相关\n      \"_genkey_7\": \"/act/**\",\n      \"_genkey_8\": \"/actBusiness/**\",\n      \"_genkey_9\": \"/activiti/**\"\n    }\n  }]\n}\n```\n\n---

### 3. WebSocket 路由独立配置

WebSocket 需要单独的 URI 协议:

```json
{
  \"id\": \"base-system-websocket\",
  \"uri\": \"lb:ws://base-system\",  // ✅ 注意是 lb:ws://
  \"predicates\": [{
    \"name\": \"Path\",
    \"args\": {
      \"_genkey_0\": \"/websocket/**\",
      \"_genkey_1\": \"/eoaSocket/**\",
      \"_genkey_2\": \"/newsWebsocket/**\"
    }
  }]
}
```

**对比**:
- HTTP 路由：`lb://base-system`
- WebSocket 路由：`lb:ws://base-system`

---

## 🔧 常用配置示例

### 示例 1: 添加新的微服务路由\n\n假设要添加一个 WMS 入库服务:\n\n```json\n{\n  \"id\": \"wms-inbound\",\n  \"order\": 100,\n  \"predicates\": [{\n    \"name\": \"Path\",\n    \"args\": {\n      \"_genkey_0\": \"/inbound/**\",\n      \"_genkey_1\": \"/receiving/**\",\n      \"_genkey_2\": \"/putaway/**\"\n    }\n  }],\n  \"filters\": [],\n  \"uri\": \"lb://wms-inbound\",\n  \"status\": 1\n}\n```\n\n---\n\n### 示例 2: 配置 StripPrefix 过滤器\n\n如果要去掉路径前缀:\n\n```json\n{\n  \"id\": \"wms-api\",\n  \"order\": 101,\n  \"predicates\": [{\n    \"name\": \"Path\",\n    \"args\": {\n      \"_genkey_0\": \"/wms/api/**\"\n    }\n  }],\n  \"filters\": [{\n    \"name\": \"StripPrefix\",\n    \"args\": {\n      \"parts\": \"2\"  // 去掉前 2 级路径 (/wms/api)\n    }\n  }],\n  \"uri\": \"lb://wms-service\",\n  \"stripPrefix\": 2\n}\n```\n\n---\n\n### 示例 3: 配置重试机制\n\n对于需要重试的服务:\n\n```json\n{\n  \"id\": \"wms-important\",\n  \"order\": 102,\n  \"predicates\": [{\n    \"name\": \"Path\",\n    \"args\": {\n      \"_genkey_0\": \"/wms/critical/**\"\n    }\n  }],\n  \"filters\": [{\n    \"name\": \"Retry\",\n    \"args\": {\n      \"retries\": 3,\n      \"statuses\": [\"BAD_GATEWAY\"],\n      \"methods\": [\"GET\", \"POST\"]\n    }\n  }],\n  \"uri\": \"lb://wms-critical\",\n  \"retryable\": 1\n}\n```\n\n---\n\n## ⚠️ 注意事项\n\n### 1. _genkey_N 的编号规则\n\n- ✅ 必须从 `_genkey_0` 开始\n- ✅ 必须连续递增 (0,1,2,3...)\n- ❌ 不能跳过某个数字\n- ❌ 不能有重复的编号\n\n**正确示例**:\n```json\n\"args\": {\n  \"_genkey_0\": \"/path1/**\",\n  \"_genkey_1\": \"/path2/**\",\n  \"_genkey_2\": \"/path3/**\"\n}\n```\n\n**错误示例**:\n```json\n\"args\": {\n  \"_genkey_0\": \"/path1/**\",\n  \"_genkey_2\": \"/path2/**\",  // ❌ 跳过了 1\n  \"_genkey_3\": \"/path3/**\"   // ❌ 不连续\n}\n```\n\n---\n\n### 2. 路径通配符使用\n\n| 通配符 | 说明 | 示例 |\n|--------|------|------|\n| `*` | 匹配单个路径段 | `/user/*` 匹配 `/user/123` |\n| `**` | 匹配多级路径 | `/user/**` 匹配 `/user/123/profile/edit` |\n\n**推荐**: 使用 `**` 更灵活\n\n---\n\n### 3. URI 格式\n\n| 服务类型 | URI 格式 | 示例 |\n|----------|---------|------|\n| HTTP 服务 | `lb://服务名` | `lb://base-system` |\n| WebSocket | `lb:ws://服务名` | `lb:ws://base-system` |\n| 外部服务 | `http://域名:端口` | `http://localhost:8080` |\n\n---\n\n### 4. 路由 ID 唯一性\n\n- ✅ 每个路由的 `id` 必须唯一\n- ❌ 不能有重复的 `id`\n- ⚠️ 重复会导致路由覆盖\n\n---\n\n## 🧪 验证工具\n\n### JSON 格式校验\n\n使用在线工具验证 JSON 格式:\n- [JSON Validator](https://jsonlint.com/)\n- [JSON Formatter](https://jsonformatter.org/)\n\n### 本地验证\n\n```bash\n# 使用 Python 验证 JSON 格式\npython -c \"import json; json.load(open('base-gateway-router.json'))\"\n\n# 如果没有报错，说明 JSON 格式正确\n```\n\n---\n\n## 📚 相关文档\n\n- [Nacos 配置使用指南](NACOS_CONFIG_GUIDE.md)\n- [Gateway 配置总结](GATEWAY_CONFIG_SUMMARY.md)\n- [Spring Cloud Gateway 官方文档](https://spring.io/projects/spring-cloud-gateway)\n\n---\n\n**文档版本**: v2.0  \n**最后更新**: 2026-04-01  \n**维护者**: 架构组
