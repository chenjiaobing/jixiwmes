# BMS 计费管理模块 API 接口文档

**版本**: V1.0  
**日期**: 2026-03-29  
**说明**: 本文档描述 BMS 计费管理模块新增的 RESTful API 接口  

---

## 一、接口概览

### 1.1 新增接口清单（12 个）

| 接口编号 | 接口名称 | 请求方法 | 路径 | 说明 |
|---------|---------|---------|------|------|
| API-BMS-001 | 创建分摊规则 | POST | `/bms/api/allocation/rule` | 创建成本分摊规则 |
| API-BMS-002 | 查询分摊明细 | GET | `/bms/api/allocation/list` | 分页查询分摊明细 |
| API-BMS-003 | 执行费用分摊 | POST | `/bms/api/allocation/execute` | 手动触发分摊 |
| API-BMS-004 | 编制预算 | POST | `/bms/api/budget/create` | 创建部门预算 |
| API-BMS-005 | 预算调整 | PUT | `/bms/api/budget/adjust` | 调整预算金额 |
| API-BMS-006 | 预算执行查询 | GET | `/bms/api/budget/query` | 查询预算执行情况 |
| API-BMS-007 | 成本归集查询 | GET | `/bms/api/collection/query` | 按工单/订单查询 |
| API-BMS-008 | 毛利分析报告 | GET | `/bms/api/profit/report` | 销售订单毛利分析 |
| API-BMS-009 | 对账差异处理 | POST | `/bms/api/reconcile/handle` | 处理对账差异 |
| API-BMS-010 | 执行自动对账 | POST | `/bms/api/reconcile/auto` | 触发自动对账 |
| API-BMS-011 | 暂估转结算 | POST | `/bms/api/settlement/convert` | 暂估转正式结算 |
| API-BMS-012 | 差异调整申请 | POST | `/bms/api/variance/adjust` | 创建差异调整单 |

### 1.2 基础 URL

```
开发环境：http://localhost:8080/bms/api
生产环境：http://api.yourcompany.com/bms/api
```

### 1.3 认证方式

所有接口需要在 Header 中携带 Token：
```
X-Access-Token: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## 二、接口详细说明

### 2.1 成本分摊接口

#### API-BMS-001: 创建分摊规则

**接口路径**: `POST /bms/api/allocation/rule`

**请求参数**:
```json
{
  "ruleNo": "ALLOC_RULE_003",
  "ruleName": "人工成本按产量分摊",
  "allocDimension": "DEPT",
  "allocBase": "QTY",
  "costTypeNo": "LABOR_COST",
  "enableFlag": "Y",
  "remark": "生产部门人工成本按实际产量分摊"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "操作成功",
  "code": 200,
  "data": {
    "ruleId": 1234567890,
    "ruleNo": "ALLOC_RULE_003",
    "createTime": "2026-03-29 10:30:00"
  }
}
```

---

#### API-BMS-002: 查询分摊明细

**接口路径**: `GET /bms/api/allocation/list`

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| ruleId | Long | 否 | 规则 ID |
| allocDate | String | 否 | 分摊日期 (yyyy-MM-dd) |
| costObjNo | String | 否 | 成本对象编号 |
| current | Integer | 否 | 当前页码，默认 1 |
| size | Integer | 否 | 每页数量，默认 10 |

**请求示例**:
```
GET /bms/api/allocation/list?allocDate=2026-03-29&current=1&size=10
```

**响应示例**:
```json
{
  "success": true,
  "message": "查询成功",
  "code": 200,
  "data": {
    "records": [
      {
        "allocId": 9876543210,
        "ruleId": 1234567890,
        "allocDate": "2026-03-29",
        "costObjType": "DEPT",
        "costObjNo": "DEPT001",
        "costObjName": "生产一部",
        "allocBaseQty": 100.0000,
        "allocRatio": 0.3333,
        "originalAmount": 300000.00,
        "allocatedAmount": 100000.00,
        "status": "PENDING"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1
  }
}
```

---

#### API-BMS-003: 执行费用分摊

**接口路径**: `POST /bms/api/allocation/execute`

**请求参数**:
```json
{
  "ruleId": 1234567890,
  "allocDate": "2026-03-29",
  "totalAmount": 300000.00
}
```

**业务逻辑**:
1. 验证分摊规则是否存在且启用
2. 根据维度获取成本对象列表
3. 计算每个对象的分配基数和比例
4. 计算分配金额
5. 批量保存分摊记录

**响应示例**:
```json
{
  "success": true,
  "message": "分摊成功，共生成 3 条记录",
  "code": 200,
  "data": {
    "totalCount": 3,
    "totalAmount": 300000.00,
    "allocations": [
      {
        "allocId": 9876543210,
        "costObjNo": "DEPT001",
        "allocatedAmount": 100000.00
      }
    ]
  }
}
```

---

### 2.2 预算管理接口

#### API-BMS-004: 编制预算

**接口路径**: `POST /bms/api/budget/create`

**请求参数**:
```json
{
  "budgetType": "DEPT",
  "budgetYear": 2026,
  "budgetMonth": 3,
  "deptCode": "DEPT001",
  "costTypeNo": "MANUFACTURING_COST",
  "budgetAmount": 500000.00,
  "warningThreshold": 80.00,
  "controlFlag": "Y",
  "remark": "生产一部 2026 年 3 月制造费用预算"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "预算创建成功",
  "code": 200,
  "data": {
    "budgetId": 1122334455,
    "budgetNo": "BUDGET_202603_DEPT001",
    "budgetAmount": 500000.00
  }
}
```

---

#### API-BMS-005: 预算调整

**接口路径**: `PUT /bms/api/budget/adjust`

**请求参数**:
```json
{
  "budgetId": 1122334455,
  "adjustAmount": 600000.00,
  "adjustReason": "因订单增加，追加制造费用预算",
  "approver": "张三"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "预算调整成功",
  "code": 200,
  "data": {
    "budgetId": 1122334455,
    "oldAmount": 500000.00,
    "newAmount": 600000.00,
    "adjustTime": "2026-03-29 14:30:00"
  }
}
```

---

#### API-BMS-006: 预算执行查询

**接口路径**: `GET /bms/api/budget/query`

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| deptCode | String | 是 | 部门编码 |
| year | Integer | 是 | 年份 |
| month | Integer | 是 | 月份 |

**请求示例**:
```
GET /bms/api/budget/query?deptCode=DEPT001&year=2026&month=3
```

**响应示例**:
```json
{
  "success": true,
  "message": "查询成功",
  "code": 200,
  "data": {
    "budgetId": 1122334455,
    "budgetNo": "BUDGET_202603_DEPT001",
    "budgetAmount": 500000.00,
    "actualAmount": 380000.00,
    "varianceAmount": 120000.00,
    "varianceRate": 24.00,
    "executionRate": 76.00,
    "warningStatus": false,
    "remainingAmount": 120000.00
  }
}
```

**预警逻辑**:
- `executionRate >= 80%` → 黄色预警
- `executionRate >= 100%` → 红色预警，禁止超支

---

### 2.3 对账管理接口

#### API-BMS-009: 对账差异处理

**接口路径**: `POST /bms/api/reconcile/handle`

**请求参数**:
```json
{
  "reconId": 5544332211,
  "handleResult": "经核实，差异原因为 WMS 入库单重复记账，已冲销重复单据",
  "handler": "李四"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "差异处理成功",
  "code": 200,
  "data": {
    "reconId": 5544332211,
    "reconStatus": "HANDLED",
    "handleTime": "2026-03-29 16:00:00"
  }
}
```

---

#### API-BMS-010: 执行自动对账

**接口路径**: `POST /bms/api/reconcile/auto`

**请求参数**:
```json
{
  "reconDate": "2026-03-29",
  "reconType": "INBOUND"
}
```

**对账逻辑**:
```sql
-- WMS vs BMS 入库对账
SELECT 
    bi.im_no,
    SUM(bii.stock_num) AS wms_qty,
    SUM(bii.stock_num * bii.buy_price) AS wms_amount,
    SUM(bc.qty) AS bms_qty,
    SUM(bc.amount) AS bms_amount,
    (SUM(bii.stock_num) - SUM(bc.qty)) AS qty_variance,
    (SUM(bii.stock_num * bii.buy_price) - SUM(bc.amount)) AS amount_variance
FROM busi_im bi
INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
LEFT JOIN bms_cost bc ON bi.im_no = bc.source_no AND bc.source_type = 'INBOUND'
WHERE CAST(bi.create_time AS DATE) = @reconDate
  AND bi.status = 'YWC'
GROUP BY bi.im_no
HAVING ABS(SUM(bii.stock_num) - SUM(bc.qty)) > 0.01
    OR ABS(SUM(bii.stock_num * bii.buy_price) - SUM(bc.amount)) > 0.01
```

**响应示例**:
```json
{
  "success": true,
  "message": "自动对账完成",
  "code": 200,
  "data": {
    "reconDate": "2026-03-29",
    "reconType": "INBOUND",
    "totalCount": 15,
    "matchedCount": 12,
    "differenceCount": 3,
    "totalVarianceAmount": 1250.50
  }
}
```

---

### 2.4 成本归集与毛利分析接口

#### API-BMS-007: 成本归集查询

**接口路径**: `GET /bms/api/collection/query`

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| costObjType | String | 否 | 成本对象类型 |
| costObjNo | String | 否 | 成本对象编号 |
| startDate | String | 否 | 开始日期 |
| endDate | String | 否 | 结束日期 |

**响应示例**:
```json
{
  "success": true,
  "message": "查询成功",
  "code": 200,
  "data": [
    {
      "collectionId": 7788990011,
      "collectionNo": "COLLECT_20260329_001",
      "costObjType": "WORK_ORDER",
      "costObjNo": "MO202603001",
      "materialCost": 50000.00,
      "laborCost": 20000.00,
      "manufacturingCost": 15000.00,
      "totalCost": 85000.00,
      "qty": 1000.00,
      "unitCost": 85.00
    }
  ]
}
```

---

#### API-BMS-008: 毛利分析报告

**接口路径**: `GET /bms/api/profit/report`

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| saleNo | String | 否 | 销售订单号 |
| customerCode | String | 否 | 客户代码 |
| goodsNo | String | 否 | 物料编号 |
| startDate | String | 否 | 开始日期 |
| endDate | String | 否 | 结束日期 |

**响应示例**:
```json
{
  "success": true,
  "message": "查询成功",
  "code": 200,
  "data": [
    {
      "profitId": 3344556677,
      "saleNo": "SO202603001",
      "customerCode": "CUST001",
      "customerName": "某某公司",
      "goodsNo": "PROD001",
      "goodsName": "产品 A",
      "salesQty": 500.00,
      "salesPrice": 200.00,
      "salesRevenue": 100000.00,
      "cogsQty": 500.00,
      "cogsPrice": 150.00,
      "cogsAmount": 75000.00,
      "grossProfit": 25000.00,
      "grossProfitRate": 25.00
    }
  ]
}
```

**汇总统计接口**:
```
GET /bms/api/profit/summarize?customerCode=CUST001&profitMonth=2026-03
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "customerCode": "CUST001",
    "customerName": "某某公司",
    "profitMonth": "2026-03",
    "totalSalesRevenue": 500000.00,
    "totalCogsAmount": 375000.00,
    "totalGrossProfit": 125000.00,
    "averageGrossProfitRate": 25.00,
    "orderCount": 10
  }
}
```

---

## 三、错误码说明

| 错误码 | 说明 | 解决方案 |
|-------|------|---------|
| 200 | 成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式和必填项 |
| 401 | 未授权 | 检查 Token 是否有效 |
| 403 | 无权限 | 联系管理员分配权限 |
| 404 | 资源不存在 | 检查 ID 是否正确 |
| 500 | 服务器内部错误 | 查看日志排查原因 |

**业务错误码**:

| 错误码 | 说明 | 解决方案 |
|-------|------|---------|
| BMS_1001 | 分摊规则不存在 | 检查 ruleId 是否正确 |
| BMS_1002 | 分摊规则未启用 | 先启用规则再执行 |
| BMS_1003 | 预算不存在 | 检查预算 ID 是否正确 |
| BMS_1004 | 预算已超支 | 需要追加预算或减少支出 |
| BMS_1005 | 对账记录不存在 | 检查 reconId 是否正确 |
| BMS_1006 | 成本对象无效 | 检查成本对象类型和编号 |

---

## 四、Swagger 注解示例

### 4.1 Controller 注解

```java
@RestController
@RequestMapping("/bms/api/allocation")
@Api(tags = "成本分摊管理")
public class BmsAllocationController {
    
    @Autowired
    private IBmsAllocationService allocationService;
    
    @PostMapping("/rule")
    @ApiOperation("创建分摊规则")
    public Result<BmsAllocRule> createAllocRule(
            @ApiParam("分摊规则") @RequestBody BmsAllocRule rule) {
        // ...
    }
    
    @GetMapping("/list")
    @ApiOperation("查询分摊明细")
    public Result<IPage<BmsAllocation>> list(
            @ApiParam("规则 ID") @RequestParam(required = false) Long ruleId,
            @ApiParam("分摊日期") @RequestParam(required = false) String allocDate,
            @ApiParam(value = "当前页", defaultValue = "1") @RequestParam(defaultValue = "1") Integer current,
            @ApiParam(value = "每页数量", defaultValue = "10") @RequestParam(defaultValue = "10") Integer size) {
        // ...
    }
}
```

### 4.2 Entity 注解

```java
@Data
@TableName("bms_alloc_rule")
@ApiModel(value = "分摊规则对象", description = "成本分摊规则")
public class BmsAllocRule implements Serializable {
    
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private Long ruleId;
    
    @Excel(name = "规则编号", width = 15)
    @ApiModelProperty(value = "规则编号")
    private String ruleNo;
    
    @Excel(name = "规则名称", width = 15)
    @ApiModelProperty(value = "规则名称")
    private String ruleName;
}
```

---

## 五、接口调用示例

### 5.1 JavaScript (Axios)

```javascript
// 执行费用分摊
async function executeAllocation(ruleId, totalAmount) {
  const response = await axios.post('/bms/api/allocation/execute', {
    ruleId: ruleId,
    allocDate: '2026-03-29',
    totalAmount: totalAmount
  }, {
    headers: {
      'X-Access-Token': getToken()
    }
  });
  
  if (response.data.code === 200) {
    console.log('分摊成功:', response.data.data);
    return response.data.data;
  } else {
    throw new Error(response.data.message);
  }
}

// 查询预算执行情况
async function queryBudget(deptCode, year, month) {
  const response = await axios.get('/bms/api/budget/query', {
    params: {
      deptCode: deptCode,
      year: year,
      month: month
    },
    headers: {
      'X-Access-Token': getToken()
    }
  });
  
  return response.data.data;
}
```

### 5.2 Java (RestTemplate)

```java
// 创建分摊规则
public BmsAllocRule createAllocRule(BmsAllocRule rule) {
  HttpHeaders headers = new HttpHeaders();
  headers.setContentType(MediaType.APPLICATION_JSON);
  headers.set("X-Access-Token", token);
  
  HttpEntity<BmsAllocRule> request = new HttpEntity<>(rule, headers);
  ResponseEntity<Result> response = restTemplate.postForEntity(
    "/bms/api/allocation/rule", 
    request, 
    Result.class
  );
  
  if (response.getBody().getCode() == 200) {
    return objectMapper.convertValue(
      response.getBody().getData(), 
      BmsAllocRule.class
    );
  }
  throw new RuntimeException("创建失败");
}
```

---

## 六、附录

### 6.1 枚举值说明

**分摊维度 (alloc_dimension)**:
- `DEPT`: 部门
- `WH`: 仓库
- `SUPPLIER`: 供应商
- `MATERIAL_GROUP`: 物料组
- `ORDER`: 工单/订单

**分摊基数 (alloc_base)**:
- `LABOR_HOURS`: 人工工时
- `MACHINE_HOURS`: 机器工时
- `QTY`: 数量
- `AMOUNT`: 金额

**对账状态 (recon_status)**:
- `PENDING`: 待处理
- `MATCHED`: 已匹配
- `DIFFERENCE`: 有差异
- `HANDLED`: 已处理

### 6.2 日期格式

所有日期参数统一使用格式：`yyyy-MM-dd`
- 示例：`2026-03-29`

### 6.3 金额精度

所有金额字段使用 `BigDecimal`，精度要求：
- 单价：4 位小数
- 金额：2 位小数
- 比例：4 位小数

---

**文档结束**

**编制**: AI 助手  
**审核**: ___________  
**日期**: 2026-03-29  
**版本**: V1.0
