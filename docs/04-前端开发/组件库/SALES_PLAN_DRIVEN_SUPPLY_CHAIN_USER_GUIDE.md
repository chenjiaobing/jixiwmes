# 销售计划驱动的生产与供应链联动 - 使用指南

## 📖 快速开始

### 1. 数据库初始化

首先执行数据库扩展脚本:

```sql
-- 执行路径：java/db/updatelog/
V20260331__extend_sales_plan_fields.sql
```

该脚本会:
- ✅ 扩展 7 个核心表的字段 (29 个新字段)
- ✅ 创建销售计划关联表 (可选)
- ✅ 幂等性设计，可重复执行

---

## 🎯 核心功能使用

### 功能一：销售计划管理

#### 创建销售计划

通过现有的日计划表 (`busi_day_plan`) 作为销售计划载体:

```json
POST /busi/busiDayPlan/add
Content-Type: application/json

{
  "partCode": "P001",           // 产品编码
  "partName": "智能手机 X1",     // 产品名称
  "num": 1000,                  // 计划数量
  "needTime": "2026-04-30",     // 交付日期
  "whCusCode": "C001",          // 客户代码
  "status": "0"                 // 状态：未下达
}
```

**关键字段说明**:
- `partCode`: 销售的产品编码
- `num`: 销售计划总数
- `needTime`: 客户要求的交付日期
- `status`: "0"-未排程，"1"-已排程

---

### 功能二：智能排程生成

#### API: 根据销售计划生成生产排程

```http
POST /busi/busiDayPlan/generateSchedule
Content-Type: application/x-www-form-urlencoded

salesPlanNo=SP20260331001&scheduleType=DAILY
```

**参数说明**:
- `salesPlanNo`: 销售计划号 (必填)
- `scheduleType`: 排程类型 (可选，默认 DAILY)
  - `DAILY` - 日排程
  - `WEEKLY` - 周排程
  - `MONTHLY` - 月排程

**返回示例**:
```json
{
  "success": true,
  "message": "成功生成 30 条排程记录",
  "data": [
    {
      "id": "1234567890",
      "salesPlanNo": "SP20260331001",
      "scheduleType": "DAILY",
      "proDate": "2026-04-01",
      "num": 33,
      "status": "0",
      "mrpStatus": 0,
      "shortageFlag": 0
    }
    // ...更多排程记录
  ]
}
```

**业务逻辑**:
1. 系统读取销售计划的总数量和交付日期
2. 计算总生产天数 = 交付日期 - 当前日期
3. 每日产量 = 总数量 ÷ 总天数 (向上取整)
4. 生成 N 条日排程记录，每条对应一天的产量

---

### 功能三：MRP 物料需求运算

#### API: 执行 MRP 运算

```http
POST /busi/busiDayPlan/executeMRP
Content-Type: application/x-www-form-urlencoded

dayPlanId=1234567890
```

**参数说明**:
- `dayPlanId`: 日排程 ID (必填)

**返回示例**:
```json
{
  "success": true,
  "message": "MRP 运算完成",
  "data": {
    "planId": "1234567890",
    "calculateTime": "2026-03-31 10:30:00",
    "status": 0,
    "shortageTotal": 2,
    "shortages": [
      {
        "materialCode": "M001",
        "materialName": "芯片 IC",
        "specification": "IC-2026",
        "unit": "个",
        "requiredQty": 1000,
        "availableQty": 800,
        "shortageQty": 200,
        "type": "RAW",
        "suggestStrategy": "PURCHASE"
      },
      {
        "materialCode": "S001",
        "materialName": "半成品 A",
        "specification": "SEMI-A",
        "unit": "个",
        "requiredQty": 500,
        "availableQty": 300,
        "shortageQty": 200,
        "type": "SEMI",
        "suggestStrategy": "PRODUCED"
      }
    ]
  }
}
```

**运算逻辑**:
1. 读取排程的生产数量和产品编码
2. 查询 BOM 清单，获取物料组成
3. 递归展开 BOM，计算各层物料需求
4. 查询可用库存 (现有库存 + 在途 - 已分配)
5. 计算净需求 = 毛需求 - 可用库存
6. 生成缺料报告，区分原材料 (需采购) 和半成品 (需生产)

---

### 功能四：排程下达

#### API: 下达生产排程

```http
POST /busi/busiDayPlan/releaseSchedule
Content-Type: application/x-www-form-urlencoded

dayPlanId=1234567890
```

**业务逻辑**:
- 更新排程状态为"已下达"
- 触发下游业务逻辑 (如生成出库计划、加工单等)
- 如果缺料标志为 1，则阻止下达并提示

---

### 功能五：采购申请管理

#### 场景：MRP 运算后发现缺料

当 MRP 运算发现原材料短缺时，系统自动生成采购申请。

#### API: 根据缺料报告生成采购申请

```http
POST /busi/busiPoH/generatePurchaseRequisition
Content-Type: application/json

{
  "shortages": "[
    {
      \"materialCode\": \"M001\",
      \"materialName\": \"芯片 IC\",
      \"specification\": \"IC-2026\",
      \"unit\": \"个\",
      \"requiredQty\": 1000,
      \"availableQty\": 800,
      \"shortageQty\": 200,
      \"type\": \"RAW\",
      \"suggestStrategy\": \"PURCHASE\"
    }
  ]",
  "salesPlanNo": "SP20260331001"
}
```

**返回示例**:
```json
{
  "success": true,
  "message": "成功生成 1 个采购申请",
  "data": ["PR202603310001"]
}
```

**生成的采购申请单**:
- 采购类型：`PR` (Purchase Requisition)
- 关联销售计划：`SP20260331001`
- 状态：`0` (待审核)
- 子表包含所有需要采购的物料明细

---

#### API: 审核采购申请

```http
POST /busi/busiPoH/auditPurchaseRequisition
Content-Type: application/x-www-form-urlencoded

purchaseReqNo=PR202603310001
auditResult=PASS
auditRemark=同意采购，请尽快下单
```

**参数说明**:
- `purchaseReqNo`: 采购申请号 (必填)
- `auditResult`: 审核结果 (必填)
  - `PASS` - 审核通过
  - `REJECT` - 审核拒绝
- `auditRemark`: 审核备注 (可选)

**状态流转**:
- 审核通过：`0` → `1` (可转采购订单)
- 审核拒绝：`0` → `2` (不可转订单)

---

#### API: 采购申请转采购订单

```http
POST /busi/busiPoH/convertToPurchaseOrder
Content-Type: application/x-www-form-urlencoded

purchaseReqNo=PR202603310001
```

**返回示例**:
```json
{
  "success": true,
  "message": "转换成功",
  "data": "PO202603310001"
}
```

**生成的采购订单**:
- 采购类型：`PO` (Purchase Order)
- 关联销售计划：`SP202603310001`
- 关联采购申请：`PR202603310001`
- 状态：`1` (已审核，可直接发送给供应商)

---

## ⚙️ 定时任务配置

系统默认每 30 分钟自动执行一次排程任务。

### 配置项位置

`application.yml` 或 Nacos 配置中心:

```yaml
spring:
  quartz:
    job:
      SupplyPlanJob:
        enabled: true           # 是否启用
        cron: "0 0/30 * * * ?"  # Cron 表达式
```

### Cron 表达式说明

| 表达式 | 说明 |
|--------|------|
| `0 0/30 * * * ?` | 每 30 分钟执行一次 |
| `0 0 * * * ?` | 每小时执行一次 |
| `0 0 9 * * ?` | 每天上午 9 点执行 |
| `0 0 9 * * MON-FRI` | 工作日每天上午 9 点执行 |

### 自动排程流程

定时任务会自动:
1. 查询所有状态为"未排程"的销售计划
2. 对每个销售计划生成日排程
3. 对每个排程执行 MRP 运算
4. 如果不缺料，自动下达排程
5. 如果缺料，生成采购申请并记录日志

---

## 🔍 数据追溯查询

### 查询销售计划的全链路数据

```sql
-- 1. 查询销售计划
SELECT * FROM busi_day_plan 
WHERE id = 'SP20260331001';

-- 2. 查询关联的生产排程
SELECT * FROM busi_day_plan 
WHERE sales_plan_no = 'SP20260331001'
ORDER BY pro_date;

-- 3. 查询关联的采购申请
SELECT * FROM busi_po_h 
WHERE sales_plan_no = 'SP20260331001'
AND po_type = 'PR';

-- 4. 查询关联的采购订单
SELECT * FROM busi_po_h 
WHERE sales_plan_no = 'SP20260331001'
AND po_type = 'PO';

-- 5. 查询关联的入库单
SELECT * FROM busi_im 
WHERE sales_plan_no = 'SP20260331001';

-- 6. 查询关联的出库单
SELECT * FROM busi_om 
WHERE sales_plan_no = 'SP20260331001';
```

### 使用关联表查询 (推荐)

如果创建了 `busi_sales_plan_link` 表，可以使用:

```sql
SELECT 
  t.link_type AS 关联类型,
  t.link_no AS 关联单号,
  t.status AS 状态,
  t.create_time AS 创建时间
FROM busi_sales_plan_link t
WHERE t.sales_plan_no = 'SP20260331001'
ORDER BY t.create_time DESC;
```

**关联类型说明**:
- `SCHEDULE` - 生产排程
- `PURCHASE_REQ` - 采购申请
- `PURCHASE_ORDER` - 采购订单
- `INBOUND` - 入库单
- `OUTBOUND` - 出库单

---

## 📊 报表分析

### 销售计划执行率

```sql
SELECT 
  COUNT(*) AS 总计划数,
  SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) AS 已下达数,
  SUM(CASE WHEN mrp_status = 1 AND shortage_flag = 0 THEN 1 ELSE 0 END) AS 不缺料数,
  CAST(SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100 AS 执行率
FROM busi_day_plan
WHERE sales_plan_no IS NOT NULL;
```

### 采购及时率

```sql
SELECT 
  COUNT(*) AS 总采购数,
  SUM(CASE WHEN plan_time >= create_time THEN 1 ELSE 0 END) AS 及时到货数,
  CAST(SUM(CASE WHEN plan_time >= create_time THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100 AS 及时率
FROM busi_po_h
WHERE po_type = 'PO';
```

### 缺料统计分析

```sql
SELECT 
  material_code AS 物料编码,
  material_name AS 物料名称,
  SUM(shortage_qty) AS 总缺料数,
  COUNT(*) AS 缺料次数,
  AVG(shortage_qty) AS 平均缺料数
FROM (
  SELECT JSON_VALUE(value, '$.materialCode') AS material_code,
         JSON_VALUE(value, '$.materialName') AS material_name,
         JSON_VALUE(value, '$.shortageQty') AS shortage_qty
  FROM busi_day_plan
  CROSS APPLY STRING_SHORTAGES -- 假设有缺料 JSON 字段
  WHERE shortage_flag = 1
) AS shortage_data
GROUP BY material_code, material_name
ORDER BY 总缺料数 DESC;
```

---

## ⚠️ 注意事项

### 1. 数据一致性

- 销售计划号必须唯一，建议使用统一编号规则
- 采购申请审核后不能直接修改，需走变更流程
- 删除销售计划前需检查是否有关联的下游单据

### 2. 权限控制

建议配置以下权限:
- 销售员：创建销售计划、查看执行进度
- 计划员：生成排程、执行 MRP、下达排程
- 采购员：查看采购申请、转采购订单
- 审核员：审核采购申请

### 3. 性能优化

对于大数据量场景:
- 为 `sales_plan_no` 字段添加索引
- 定期归档已完成的销售计划
- MRP 运算采用异步处理

### 4. 异常处理

常见异常及处理:

| 异常信息 | 原因 | 解决方案 |
|---------|------|---------|
| 销售计划不存在 | 销售计划号错误 | 检查销售计划是否已创建 |
| 该排程已下达 | 重复下达 | 检查排程状态 |
| 采购申请未审核通过 | 状态不正确 | 先审核再转订单 |
| MRP 运算失败 | BOM 数据不完整 | 检查产品 BOM 配置 |

---

## 🆘 常见问题 FAQ

### Q1: 为什么定时任务没有自动执行？

**A**: 检查以下配置:
1. Quartz 是否启用：`spring.quartz.job.SupplyPlanJob.enabled=true`
2. Cron 表达式是否正确
3. 数据库中是否有状态为"0"的销售计划

### Q2: MRP 运算结果为空？

**A**: 可能原因:
1. BOM 未配置或不完整
2. 产品编码在 BOM 表中不存在
3. 库存充足，无缺料

### Q3: 采购申请无法转采购订单？

**A**: 检查:
1. 采购申请是否已审核通过 (status='1')
2. 供应商信息是否完整
3. 物料价格是否已维护

### Q4: 如何追溯完整的业务流程？

**A**: 使用 `sales_plan_no` 字段串联所有单据:
- 销售计划 → 生产排程 → MRP 运算
- 缺料报告 → 采购申请 → 采购订单 → 入库

---

## 📞 技术支持

如有问题，请联系:
- 实施顾问：张三 - zhangsan@company.com
- 技术支持：400-XXX-XXXX
- 在线文档：http://wiki.company.com/wms

---

**文档版本**: v1.0  
**最后更新**: 2026-03-31  
**适用版本**: v2026.03+
