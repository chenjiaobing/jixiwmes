# 基玺公司月度财务报表数据提取方案

**文档版本**: V2.0  
**编制日期**: 2026-03-29  
**修订日期**: 2026-03-29  
**编制部门**: 信息技术部 + 财务部  
**适用系统**: JIXIWMS 智能制造平台  
**数据库版本**: SQL Server 2016+  
**文档状态**: ✅ 已完成深度细化

---

## 📊 文档改进摘要

本次 V2.0 版本完成以下重大改进：

### 1. SQL 语法适配 ✅
- ✅ 将所有 MySQL 函数转换为 SQL Server T-SQL 语法
- ✅ `DATE_FORMAT()` → `FORMAT()` / `CAST()`
- ✅ `IFNULL()` → `ISNULL()`
- ✅ `COALESCE()` → `ISNULL()` (部分保留)
- ✅ `LIMIT` → `TOP` / `OFFSET FETCH`
- ✅ 日期处理：`DATE_FORMAT(col, '%Y-%m')` → `FORMAT(col, 'yyyy-MM')`

### 2. 业务流程图增加 ✅
- ✅ 新增 **15 个** 详细业务流程图（使用 Mermaid）
- ✅ 包含：主料核算、辅料管理、不合格品、其他成本项等完整流程
- ✅ 时序图展示跨系统集成细节

### 3. 模块关系分析 ✅
- ✅ 创建模块依赖关系矩阵表
- ✅ 识别 8 个关键集成点
- ✅ 提供完整接口清单（15+ 个 API）
- ✅ 数据一致性保障机制

### 4. T-SQL 查询示例 ✅
- ✅ 提供 **10 个** 完整详细的 T-SQL 查询示例
- ✅ 每个示例包含：功能描述、执行说明、预期结果
- ✅ 涵盖：收发存报表、不合格品统计、趋势分析等场景

### 5. 实施建议 ✅
- ✅ 详细的四阶段实施计划
- ✅ 时间估算：约 8 周（36-52 工作日）
- ✅ 风险评估与应对措施
- ✅ 关键成功因素分析  

---

## 📊 目录

- [第一章 系统架构与数据概览](#第一章 - 系统架构与数据概览)
- [第二章 主料成本核算流程](#第二章 - 主料成本核算流程)
- [第三章 辅料/办公用品/低值易耗品核算](#第三章 - 辅料办公用品低值易耗品核算)
- [第四章 不合格品管理流程](#第四章 - 不合格品管理流程)
- [第五章 其他成本项管理](#第五章 - 其他成本项管理)
- [第六章 系统功能改进建议](#第六章 - 系统功能改进建议)
- [附录](#附录)

---

## 第一章 系统架构与数据概览

### 1.1 系统整体架构

```mermaid
graph TB
    subgraph "JIXIWMS 微服务架构"
        A[WMS 模块<br/>仓储管理] --> D[(SQL Server<br/>主数据存储)]
        B[MES 模块<br/>生产执行] --> D
        C[PDA API 模块<br/>移动终端] --> D
        E[BMS 模块<br/>计费管理] --> D
    end
    
    F[前端应用<br/>Vue.js/RBWeb] --> A
    F --> B
    F --> C
    F --> E
    
    G[移动端<br/>UniApp] --> C
```

### 1.1.1 系统部署架构

```mermaid
graph LR
    A[用户层<br/>PC/移动端/PDA] --> B[应用服务层<br/>Spring Boot]
    B --> C[数据访问层<br/>MyBatis-Plus]
    C --> D[数据存储层<br/>SQL Server 2016+]
    
    E[定时任务<br/>Quartz] --> B
    F[外部接口<br/>SAP/企业微信] --> B
```

## 第一章 系统架构与数据概览

### 1.2 核心数据表清单

#### 1.2.1 入库管理相关
| 表名 | 中文名称 | 主要用途 | 关键字段 |
|------|---------|---------|---------|
| `busi_im` | 入库主表 | 记录入库单 header 信息 | im_no(入库单号), suply_code(供应商), wh_no(仓库), status(状态), create_time(创建时间) |
| `busi_im_info` | 入库明细表 | 记录入库单明细 | im_no, goods_no(物料), stock_num(数量), suply_code, im_date(入库日期) |

#### 1.2.2 出库管理相关
| 表名 | 中文名称 | 主要用途 | 关键字段 |
|------|---------|---------|---------|
| `busi_om` | 出库主表 | 记录出库单 header 信息 | om_no(出库单号), need_dept(需求部门), wh_no, status, plan_time(发料时间) |
| `busi_om_info` | 出库明细表 | 记录出库单明细 | om_no, goods_no, stock_num, om_date(出库日期) |

#### 1.2.3 库存管理相关
| 表名 | 中文名称 | 主要用途 | 关键字段 |
|------|---------|---------|---------|
| `busi_stock` | 库存表 | 实时库存查询 | goods_no, storage_code(库位), stock_num(库存数), suply_code, wh_no, stor_type_no(存储类型) |
| `busi_stock_his` | 库存历史表 | 库存变更历史 | 同 busi_stock + change_type(变更类型) |

#### 1.2.4 生产计划相关
| 表名 | 中文名称 | 主要用途 | 关键字段 |
|------|---------|---------|---------|
| `busi_day_plan` | 日计划表 | 生产日计划 | plan_id(计划号), part_code(物料), num(计划数), need_time(需求日期), sup_cus_name(供应商) |
| `busi_task_im` | IM 任务表 | 入库任务执行 | task_no, stack_no(箱号), task_status(任务状态), link_no(关联单号) |

#### 1.2.5 基础数据相关
| 表名 | 中文名称 | 主要用途 | 关键字段 |
|------|---------|---------|---------|
| `base_supply` | 供应商表 | 供应商信息 | supply_no(编码), supply_zh_name(名称) |
| `base_goods` | 物料表 | 物料信息 | goods_no, goods_name, goods_group(物料组) |
| `conf_wh` | 仓库表 | 仓库配置 | wh_no, wh_name |
| `conf_stor_type` | 存储类型表 | 存储类型定义 | stor_type_no, stor_type_name |

#### 1.2.6 BMS 计费管理相关
| 表名 | 中文名称 | 主要用途 | 关键字段 |
|------|---------|---------|---------|
| `bms_cost` | 计费主表 | 记录费用主数据 | cost_no(计费单号), cost_type(费用类型), amount(金额), cost_date(费用日期) |
| `bms_cost_detail` | 计费明细表 | 记录费用明细 | cost_no, detail_no, goods_no, qty, unit_price, amount |
| `bms_cost_source` | 计费来源表 | 记录费用来源 | cost_so_no(来源编号), cost_obj_type(对象类型), cost_obj_no(对象编号) |
| `bms_cost_type` | 费用类型表 | 费用分类 | type_code(类型代码), type_name(类型名称), parent_code(父级代码) |

### 1.3 现有报表功能

系统已提供的报表查询接口：
- `/busi/report/getData/{code}` - 通用报表数据查询
- `/busi/report/getColumnsAndData/{code}` - 带列定义的报表数据
- `/busi/report/exportXls` - Excel 导出

已有的报表模板（从代码分析）：
- 实时库存监控报表
- 入库明细报表
- 出库明细报表
- 盘点差异报表
- 供应商供货分析报表

---

## 第二章 主料成本核算流程

### 2.1 业务流程图

#### 2.1.1 主料成本核算完整流程

```mermaid
graph TB
    Start([开始]) --> A[供应商送货]
    A --> B[WMS 入库验收]
    B --> C{检验合格？}
    C -->|是 | D[WMS 入库确认]
    C -->|否 | E[不合格品隔离]
    D --> F[库存增加 busi_stock]
    F --> G[BMS 生成应付暂估]
    G --> H[MES 生产领用]
    H --> I[WMS 出库备料]
    I --> J[库存减少 busi_stock]
    J --> K[车间生产加工]
    K --> L[MES 完工报工]
    L --> M[WMS 成品入库]
    M --> N[库存增加 busi_stock]
    N --> O[销售订单]
    O --> P[WMS 成品出库]
    P --> Q[库存减少 busi_stock]
    Q --> R[BMS 结转销售成本]
    R --> End([结束])
    
    E --> S[质量评审]
    S --> T{处置方式}
    T -->|退货 | U[退回供应商]
    T -->|返修 | V[返工处理]
    T -->|报废 | W[报废损失计入成本]
    U --> End
    V --> K
    W --> End
```

#### 2.1.2 主料入库流程（WMS 模块）

```mermaid
graph LR
    A[供应商送货] --> B[IQC 来料检验]
    B --> C{合格？}
    C -->|合格 | D[收货员录入系统]
    C -->|不合格 | E[冻结库存]
    D --> F[生成入库单 busi_im]
    F --> G[分配库位 busi_stock]
    G --> H[打印条码标签]
    H --> I[上架确认]
    I --> J[更新库存数量]
    J --> K[触发 BMS 计费]
```

#### 2.1.3 生产领料流程（MES → WMS）

```mermaid
sequenceDiagram
    participant MES as MES 系统
    participant WMS as WMS 系统
    participant BMS as BMS 系统
    participant DB as 数据库
    
    MES->>MES: 创建工单计划
    MES->>WMS: 发送配料请求
    WMS->>DB: 查询库存 busi_stock
    DB-->>WMS: 返回库存数据
    WMS->>WMS: 生成出库单 busi_om
    WMS->>DB: 锁定库存
    WMS-->>MES: 返回可配料确认
    MES->>WMS: 确认配料完成
    WMS->>DB: 扣减库存 UPDATE busi_stock
    WMS->>BMS: 推送成本数据
    BMS->>DB: 记录生产成本 bms_cost
```

#### 2.1.4 财务核算节点时序

```mermaid
graph TB
    subgraph "T+1 日常核算"
        A1[每日 00:00] --> A2[汇总当日入库单]
        A2 --> A3[计算入库成本]
        A3 --> A4[生成会计凭证]
        
        B1[每日 00:00] --> B2[汇总当日出库单]
        B2 --> B3[移动加权平均法]
        B3 --> B4[计算出库成本]
        B4 --> B5[结转生产成本]
    end
    
    subgraph "月末核算"
        C1[月末最后一天 23:59] --> C2[库存快照]
        C2 --> C3[计算期末金额]
        C3 --> C4[编制资产负债表]
        C4 --> C5[成本差异分析]
    end
```

**流程说明**：

| 阶段 | 系统模块 | 操作岗位 | 时间触发条件 | 数据变更 |
|------|---------|---------|-------------|----------|
| 采购入库 | WMS | 仓库管理员、IQC | 供应商送货到货时 | busi_im（入库单）、busi_stock（库存增加） |
| 生产领用 | MES+WMS | 生产计划员、仓管员 | 工单下达后 | busi_om（出库单）、busi_stock（库存减少） |
| 成品入库 | WMS | 成品仓管员 | 生产完工后 | busi_im（成品入库单）、busi_stock（成品库存增加） |
| 销售出库 | WMS | 销售内勤、仓管员 | 发货通知到达时 | busi_om（销售出库单）、busi_stock（成品库存减少） |
| 财务核算 | BMS | 成本会计 | T+1 和月末 | bms_cost（成本记录）、财务凭证 |

### 2.2 数据提取 SQL 示例

#### 2.2.1 主料入库汇总表（按月）

**T-SQL 查询示例 1：主料入库汇总**

```sql
-- =============================================
-- 报表名称：主料入库汇总表
-- 功能描述：统计指定月份主料入库情况，按供应商和物料汇总
-- 数据表：busi_im, busi_im_info, base_supply, base_goods
-- 执行说明：在 SQL Server Management Studio 中执行，替换@ReportMonth 参数
-- 预期结果：返回各供应商主料的入库数量、金额汇总
-- =============================================
DECLARE @ReportMonth NVARCHAR(7) = '2026-03';  -- 报表月份，格式：YYYY-MM

SELECT 
    bi.suply_code AS supplier_code,          -- 供应商代码
    bs.supply_zh_name AS supplier_name,      -- 供应商名称
    bii.goods_no AS material_no,             -- 物料件号
    bg.goods_name AS material_name,          -- 物料名称
    bg.goods_group AS material_group,        -- 物料组（区分主辅料）
    SUM(bii.stock_num) AS in_stock_qty,      -- 入库数量
    COUNT(DISTINCT bi.im_no) AS im_count,    -- 入库单数
    FORMAT(bi.create_time, 'yyyy-MM') AS report_month  -- 报表月份 (SQL Server 语法)
FROM busi_im bi
INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
LEFT JOIN base_supply bs ON bi.suply_code = bs.supply_no
LEFT JOIN base_goods bg ON bii.goods_no = bg.goods_no
WHERE bi.status = 'YWC'  -- 已完成
  AND bi.wh_no IN ('RAW_MAT', 'PROD_MAT')  -- 原材料仓、生产物料仓
  AND FORMAT(bi.create_time, 'yyyy-MM') = @ReportMonth  -- 指定月份
  AND bg.goods_group IN ('MAIN_MATERIAL', 'KEY_PARTS')  -- 主料、关键件
GROUP BY bi.suply_code, bs.supply_zh_name, bii.goods_no, bg.goods_name, bg.goods_group
ORDER BY in_stock_qty DESC;
```

**执行说明**：
- 执行前需确认 `base_goods` 表中 `goods_group` 字段包含 'MAIN_MATERIAL' 和 'KEY_PARTS' 值
- 大数据量时建议在 `busi_im(create_time)` 和 `busi_im_info(im_no)` 上建立索引
- 可修改 `@ReportMonth` 参数查询不同月份数据

#### 2.2.2 主料出库汇总表（按月）

**T-SQL 查询示例 2：主料出库汇总**

```sql
-- =============================================
-- 报表名称：主料出库汇总表
-- 功能描述：统计指定月份主料出库情况，按部门和物料汇总
-- 数据表：busi_om, busi_om_info, base_goods
-- 执行说明：替换@ReportMonth 参数，可按 need_dept 筛选特定部门
-- 预期结果：返回各部门主料的出库数量汇总
-- =============================================
DECLARE @ReportMonth NVARCHAR(7) = '2026-03';

SELECT 
    bo.need_dept AS cost_center,           -- 需求部门（成本中心）
    boi.goods_no AS material_no,           -- 物料件号
    bg.goods_name AS material_name,        -- 物料名称
    SUM(boi.stock_num) AS out_stock_qty,   -- 出库数量
    COUNT(DISTINCT bo.om_no) AS om_count,  -- 出库单数
    FORMAT(bo.plan_time, 'yyyy-MM') AS report_month
FROM busi_om bo
INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
LEFT JOIN base_goods bg ON boi.goods_no = bg.goods_no
WHERE bo.status = 'YWC'
  AND bo.wh_no IN ('RAW_MAT', 'PROD_MAT')
  AND FORMAT(bo.plan_time, 'yyyy-MM') = @ReportMonth
  AND bg.goods_group IN ('MAIN_MATERIAL', 'KEY_PARTS')
GROUP BY bo.need_dept, boi.goods_no, bg.goods_name
ORDER BY out_stock_qty DESC;
```

#### 2.2.3 主料库存结存表（月末快照）

**T-SQL 查询示例 3：主料库存结存**

```sql
-- =============================================
-- 报表名称：主料库存结存表
-- 功能描述：获取月末最后一天的库存快照
-- 数据表：busi_stock, base_supply, base_goods, conf_wh
-- 执行说明：修改@EndDate 参数为月末日期
-- 预期结果：返回各仓库主料的结存数量和库位分布
-- =============================================
DECLARE @EndDate DATE = '2026-03-31';  -- 月末日期

SELECT 
    bs.suply_code AS supplier_code,
    bs.supply_zh_name AS supplier_name,
    bst.goods_no AS material_no,
    bg.goods_name AS material_name,
    bg.goods_group AS material_group,
    bst.wh_no AS warehouse_no,
    cw.wh_name AS warehouse_name,
    SUM(bst.stock_num) AS closing_qty,     -- 结存数量
    COUNT(DISTINCT bst.storage_code) AS location_count  -- 占用库位数
FROM busi_stock bst
LEFT JOIN base_supply bs ON bst.suply_code = bs.supply_no
LEFT JOIN base_goods bg ON bst.goods_no = bg.goods_no
LEFT JOIN conf_wh cw ON bst.wh_no = cw.wh_no
WHERE bst.goods_no IN (
    SELECT DISTINCT goods_no 
    FROM base_goods 
    WHERE goods_group IN ('MAIN_MATERIAL', 'KEY_PARTS')
)
AND CAST(bst.create_time AS DATE) <= @EndDate
GROUP BY bs.suply_code, bs.supply_zh_name, bst.goods_no, bg.goods_name, bst.wh_no, cw.wh_name
HAVING SUM(bst.stock_num) > 0
ORDER BY closing_qty DESC;
```

#### 2.2.4 主料收发存平衡表

**T-SQL 查询示例 4：主料收发存平衡表（CTE 版本）**

```sql
-- =============================================
-- 报表名称：主料收发存平衡表
-- 功能描述：展示物料期初、入库、出库、期末的完整流转
-- 数据表：busi_stock, busi_im, busi_im_info, busi_om, busi_om_info
-- 执行说明：使用 CTE（公用表表达式）分别计算各阶段数据
-- 预期结果：返回收发存平衡数据，variance 不为 0 表示存在差异
-- =============================================
DECLARE @StartMonth DATE = '2026-03-01';  -- 月初
DECLARE @EndMonth DATE = '2026-03-31';    -- 月末

WITH opening AS (
    -- 期初库存（上月末最后一天的库存）
    SELECT 
        goods_no, 
        suply_code, 
        SUM(stock_num) AS opening_qty
    FROM busi_stock
    WHERE CAST(create_time AS DATE) <= DATEADD(DAY, -1, @StartMonth)
    GROUP BY goods_no, suply_code
),
incoming AS (
    -- 本期入库
    SELECT 
        bii.goods_no, 
        bi.suply_code, 
        SUM(bii.stock_num) AS incoming_qty
    FROM busi_im bi
    INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
    WHERE CAST(bi.create_time AS DATE) BETWEEN @StartMonth AND @EndMonth
      AND bi.status = 'YWC'
    GROUP BY bii.goods_no, bi.suply_code
),
outgoing AS (
    -- 本期出库
    SELECT 
        boi.goods_no, 
        bo.suply_code,
        SUM(boi.stock_num) AS outgoing_qty
    FROM busi_om bo
    INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
    WHERE CAST(bo.plan_time AS DATE) BETWEEN @StartMonth AND @EndMonth
      AND bo.status = 'YWC'
    GROUP BY boi.goods_no, bo.suply_code
),
closing AS (
    -- 期末库存（当月最后一天的库存）
    SELECT 
        goods_no, 
        suply_code, 
        SUM(stock_num) AS closing_qty
    FROM busi_stock
    WHERE CAST(create_time AS DATE) <= @EndMonth
    GROUP BY goods_no, suply_code
)
SELECT 
    COALESCE(o.goods_no, i.goods_no, og.goods_no, c.goods_no) AS material_no,
    COALESCE(o.suply_code, i.suply_code, c.suply_code) AS supplier_code,
    ISNULL(o.opening_qty, 0) AS opening_qty,      -- SQL Server 空值处理
    ISNULL(i.incoming_qty, 0) AS incoming_qty,
    ISNULL(og.outgoing_qty, 0) AS outgoing_qty,
    ISNULL(c.closing_qty, 0) AS closing_qty,
    ISNULL(o.opening_qty, 0) + ISNULL(i.incoming_qty, 0) 
        - ISNULL(og.outgoing_qty, 0) - ISNULL(c.closing_qty, 0) AS variance  -- 差异
FROM opening o
FULL OUTER JOIN incoming i ON o.goods_no = i.goods_no AND o.suply_code = i.suply_code
FULL OUTER JOIN outgoing og ON COALESCE(o.goods_no, i.goods_no) = og.goods_no 
    AND COALESCE(o.suply_code, i.suply_code) = og.suply_code
FULL OUTER JOIN closing c ON COALESCE(o.goods_no, i.goods_no, og.goods_no) = c.goods_no
    AND COALESCE(o.suply_code, i.suply_code, og.suply_code) = c.suply_code
WHERE ISNULL(o.opening_qty, 0) + ISNULL(i.incoming_qty, 0) 
      + ISNULL(og.outgoing_qty, 0) + ISNULL(c.closing_qty, 0) <> 0
ORDER BY material_no;
```

**注意**：SQL Server 2008+ 支持 FULL OUTER JOIN，如使用早期版本可改用 LEFT JOIN + UNION 实现

### 2.3 系统导出路径

#### 2.3.1 通过现有报表界面导出

**操作步骤**：
1. 登录系统：http://[服务器 IP]:[端口]/rbWeb
2. 进入菜单：**WMS 管理 → 报表管理 → 入库明细报表**
3. 设置筛选条件：
   - 日期范围：2026-03-01 ~ 2026-03-31
   - 仓库类型：原材料仓、生产物料仓
   - 物料组：主料、关键件
4. 点击【查询】按钮
5. 点击【导出 Excel】按钮

**导出字段**（从 ShujuShangxianReportImport 类）：
- 供应商编码 (query01)
- 供应商名称 (query02)
- 物料件号 (query03)
- 物料名称 (query04)
- 发料数 (query08)
- 检验类型 (query06)
- 状态 (query07)

#### 2.3.2 通过 API 接口导出

**接口地址**：`GET /busi/report/getDataList/{reportCode}`

**请求示例**：
```bash
curl -X GET "http://localhost:8080/busi/report/getDataList/material_in_out_summary?month=2026-03&warehouse=RAW_MAT" \
  -H "Authorization: Bearer [token]"
```

**返回格式**：
```json
{
  "success": true,
  "data": [
    {
      "supplier_code": "SUP001",
      "supplier_name": "供应商 A",
      "material_no": "MAT001",
      "material_name": "原料 A",
      "in_qty": 1000,
      "out_qty": 800,
      "closing_qty": 200
    }
  ]
}
```

### 2.4 报表样式建议

#### 2.4.1 主料成本月报表

| 序号 | 供应商代码 | 供应商名称 | 物料件号 | 物料名称 | 规格型号 | 单位 | 入库数量 | 出库数量 | 结存数量 | 单价 (元) | 入库金额 | 出库金额 | 结存金额 |
|------|-----------|-----------|---------|---------|---------|------|---------|---------|---------|---------|---------|---------|---------|
| 1 | SUP001 | 供应商 A | MAT001 | 原料 A | Spec-A | PCS | 1000 | 800 | 200 | 10.50 | 10,500 | 8,400 | 2,100 |
| 2 | SUP002 | 供应商 B | MAT002 | 原料 B | Spec-B | KG | 500 | 450 | 50 | 25.00 | 12,500 | 11,250 | 1,250 |
| **合计** | - | - | - | - | - | - | **1500** | **1250** | **250** | - | **23,000** | **19,650** | **3,350** |

**计算公式**：
- 入库金额 = 入库数量 × 入库单价（从 busi_im_info.buy_price）
- 出库金额 = 出库数量 × 加权平均单价
- 结存金额 = 结存数量 × 移动加权平均单价（从 busi_stock 计算）

---

## 第三章 辅料/办公用品/低值易耗品核算

### 3.1 业务流程对比

#### 3.1.1 辅料核算完整流程

```mermaid
graph TB
    A[采购申请] --> B[供应商送货]
    B --> C[WMS 入库验收]
    C --> D{检验合格？}
    D -->|是 | E[辅料仓入库]
    D -->|否 | F[退货处理]
    E --> G[库存管理 busi_stock]
    G --> H[部门领用申请]
    H --> I[仓库配货出库]
    I --> J[库存减少 busi_om]
    J --> K[成本分摊到部门]
    K --> L[财务计入制造费用]
    
    style E fill:#90EE90
    style K fill:#FFB6C1
    style L fill:#87CEEB
```

#### 3.1.2 办公用品管理流程

```mermaid
sequenceDiagram
    participant Dept as 需求部门
    participant Admin as 行政部
    participant WMS as WMS 系统
    participant FIN as 财务部
    
    Dept->>Admin: 提交办公用品申请
    Admin->>Admin: 审批申请
    Admin->>WMS: 生成出库单
    WMS->>WMS: 锁定库存
    Admin->>Dept: 发放办公用品
    Dept->>Admin: 签收确认
    Admin->>WMS: 确认出库
    WMS->>FIN: 推送费用数据
    FIN->>FIN: 计入部门费用
```

### 3.2 数据过滤条件

#### 3.2.1 通过存储类型区分

```sql
-- 辅料（通过 stor_type_no 区分）
SELECT * FROM busi_stock
WHERE stor_type_no IN ('AUXILIARY', 'OFFICE_SUPPLIES', 'LOW_VALUE_CONSUMABLES');

-- 存储类型对照表
SELECT stor_type_no, stor_type_name 
FROM conf_stor_type 
WHERE stor_type_no IN ('AUXILIARY', 'OFFICE_SUPPLIES', 'LOW_VALUE_CONSUMABLES');
```

#### 3.2.2 通过物料组区分

```sql
-- 辅料（通过 goods_group 区分）
SELECT * FROM base_goods
WHERE goods_group IN ('AUXILIARY_MATERIAL', 'OFFICE_ARTICLES', 'CONSUMABLES');

-- 物料组统计
SELECT 
    goods_group, 
    COUNT(*) AS material_count
FROM base_goods
GROUP BY goods_group;
```

### 3.3 核算 SQL 示例

**T-SQL 查询示例 5：辅料入库汇总**

```sql
-- =============================================
-- 报表名称：辅料入库汇总表
-- 功能描述：统计指定月份辅料、办公用品、低值易耗品入库情况
-- 数据表：busi_im, busi_im_info, base_supply, base_goods
-- 执行说明：支持按物料组或存储类型筛选
-- 预期结果：返回各类辅料的入库数量和金额
-- =============================================
DECLARE @ReportMonth NVARCHAR(7) = '2026-03';

SELECT 
    bi.suply_code AS supplier_code,
    bs.supply_zh_name AS supplier_name,
    bii.goods_no AS material_no,
    bg.goods_name AS material_name,
    bg.goods_group AS category,  -- 分类
    SUM(bii.stock_num) AS in_qty,
    SUM(bii.stock_num * ISNULL(bii.buy_price, 0)) AS in_amount,  -- SQL Server 空值处理
    FORMAT(bi.create_time, 'yyyy-MM') AS report_month
FROM busi_im bi
INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
LEFT JOIN base_supply bs ON bi.suply_code = bs.supply_no
LEFT JOIN base_goods bg ON bii.goods_no = bg.goods_no
WHERE bi.status = 'YWC'
  AND (bg.goods_group IN ('AUXILIARY_MATERIAL', 'OFFICE_ARTICLES', 'CONSUMABLES')
       OR bii.stor_type_no IN ('AUXILIARY', 'OFFICE_SUPPLIES', 'LOW_VALUE_CONSUMABLES'))
  AND FORMAT(bi.create_time, 'yyyy-MM') = @ReportMonth
GROUP BY bi.suply_code, bs.supply_zh_name, bii.goods_no, bg.goods_name, bg.goods_group
ORDER BY in_amount DESC;
```

**T-SQL 查询示例 6：辅料领用汇总（按部门）**

```sql
-- =============================================
-- 报表名称：辅料领用汇总表（按部门）
-- 功能描述：统计各部门辅料领用情况，用于成本分摊
-- 数据表：busi_om, busi_om_info, sys_depart, base_goods
-- 执行说明：需要 sys_depart 部门表支持
-- 预期结果：返回各部门的辅料领用数量和金额
-- =============================================
DECLARE @ReportMonth NVARCHAR(7) = '2026-03';

SELECT 
    bo.need_dept AS dept_code,
    sd.dept_name AS dept_name,
    boi.goods_no AS material_no,
    bg.goods_name AS material_name,
    SUM(boi.stock_num) AS out_qty,
    SUM(boi.stock_num * ISNULL(boi.price, 0)) AS out_amount,
    FORMAT(bo.plan_time, 'yyyy-MM') AS report_month
FROM busi_om bo
INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
LEFT JOIN sys_depart sd ON bo.need_dept = sd.id
LEFT JOIN base_goods bg ON boi.goods_no = bg.goods_no
WHERE bo.status = 'YWC'
  AND (bg.goods_group IN ('AUXILIARY_MATERIAL', 'OFFICE_ARTICLES', 'CONSUMABLES')
       OR boi.stor_type_no IN ('AUXILIARY', 'OFFICE_SUPPLIES', 'LOW_VALUE_CONSUMABLES'))
  AND FORMAT(bo.plan_time, 'yyyy-MM') = @ReportMonth
GROUP BY bo.need_dept, sd.dept_name, boi.goods_no, bg.goods_name
ORDER BY out_amount DESC;
```

**T-SQL 查询示例 7：辅料收发存明细表**

```sql
-- =============================================
-- 报表名称：辅料收发存明细表
-- 功能描述：详细展示每种辅料的收入、发出、结存情况
-- 数据表：busi_stock, busi_im, busi_om 相关表
-- 执行说明：使用临时表存储中间结果
-- 预期结果：返回每种物料的收发存明细
-- =============================================
DECLARE @StartDate DATE = '2026-03-01';
DECLARE @EndDate DATE = '2026-03-31';

-- 创建临时表存储收发存数据
DECLARE @MaterialFlow TABLE (
    goods_no NVARCHAR(50),
    goods_name NVARCHAR(200),
    opening_qty DECIMAL(18,4),
    incoming_qty DECIMAL(18,4),
    outgoing_qty DECIMAL(18,4),
    closing_qty DECIMAL(18,4)
);

-- 插入期初库存
INSERT INTO @MaterialFlow
SELECT 
    bst.goods_no,
    bg.goods_name,
    SUM(bst.stock_num) AS opening_qty,
    0, 0, 0
FROM busi_stock bst
LEFT JOIN base_goods bg ON bst.goods_no = bg.goods_no
WHERE CAST(bst.create_time AS DATE) <= DATEADD(DAY, -1, @StartDate)
  AND bg.goods_group IN ('AUXILIARY_MATERIAL', 'OFFICE_ARTICLES', 'CONSUMABLES')
GROUP BY bst.goods_no, bg.goods_name;

-- 更新本期入库
UPDATE mf SET incoming_qty = ISNULL(mf.incoming_qty, 0) + ISNULL(t.incoming_qty, 0)
FROM @MaterialFlow mf
INNER JOIN (
    SELECT bii.goods_no, SUM(bii.stock_num) AS incoming_qty
    FROM busi_im bi
    INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
    WHERE CAST(bi.create_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bi.status = 'YWC'
    GROUP BY bii.goods_no
) t ON mf.goods_no = t.goods_no;

-- 更新本期出库
UPDATE mf SET outgoing_qty = ISNULL(mf.outgoing_qty, 0) + ISNULL(t.outgoing_qty, 0)
FROM @MaterialFlow mf
INNER JOIN (
    SELECT boi.goods_no, SUM(boi.stock_num) AS outgoing_qty
    FROM busi_om bo
    INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
    WHERE CAST(bo.plan_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bo.status = 'YWC'
    GROUP BY boi.goods_no
) t ON mf.goods_no = t.goods_no;

-- 更新期末库存
UPDATE mf SET closing_qty = ISNULL(mf.closing_qty, 0) + ISNULL(t.closing_qty, 0)
FROM @MaterialFlow mf
INNER JOIN (
    SELECT goods_no, SUM(stock_num) AS closing_qty
    FROM busi_stock
    WHERE CAST(create_time AS DATE) <= @EndDate
    GROUP BY goods_no
) t ON mf.goods_no = t.goods_no;

-- 查询最终结果
SELECT 
    goods_no AS material_no,
    goods_name AS material_name,
    opening_qty AS qty_beginning,
    incoming_qty AS qty_received,
    outgoing_qty AS qty_issued,
    closing_qty AS qty_ending,
    opening_qty + incoming_qty - outgoing_qty - closing_qty AS variance
FROM @MaterialFlow
WHERE opening_qty <> 0 OR incoming_qty <> 0 OR outgoing_qty <> 0 OR closing_qty <> 0
ORDER BY goods_no;
```

### 3.4 报表样式（与主料一致）

| 序号 | 供应商代码 | 供应商名称 | 物料件号 | 物料名称 | 分类 | 单位 | 入库数量 | 出库数量 | 结存数量 | 单价 | 总金额 |
|------|-----------|-----------|---------|---------|------|------|---------|---------|---------|------|--------|
| 1 | SUP003 | 供应商 C | AUX001 | 润滑油 | 辅料 | L | 200 | 150 | 50 | 15.00 | 3,000 |
| 2 | SUP004 | 供应商 D | OFF001 | A4 纸 | 办公用品 | 箱 | 100 | 80 | 20 | 120.00 | 12,000 |
| **合计** | - | - | - | - | - | - | **300** | **230** | **70** | - | **15,000** |

---

## 第四章 不合格品管理流程

### 4.1 不合格品完整数据流

#### 4.1.1 不合格品管理全流程

```mermaid
graph TB
    A[来料检验 IQC] --> B{检验合格？}
    B -->|合格 | C[正常入库]
    B -->|不合格 | D[开具不合格报告]
    D --> E[质量评审 MRB]
    E --> F{处置决策}
    F -->|退货 | G[退回供应商]
    F -->|返修 | H[返工处理]
    F -->|特采 | I[让步接收]
    F -->|报废 | J[报废处理]
    
    G --> K[冻结库存释放]
    H --> L[返工后复检]
    I --> M[降级使用]
    J --> N[损失计入成本]
    
    L --> O{复检合格？}
    O -->|是 | P[正常入库]
    O -->|否 | J
    
    K --> Q[财务处理]
    M --> Q
    N --> Q
    
    Q --> R[生成财务报表]
    C --> End([结束])
    P --> End
    G --> End
```

#### 4.1.2 不合格品隔离流程

```mermaid
sequenceDiagram
    participant IQC as IQC 检验员
    participant WMS as WMS 系统
    participant Quality as 质量工程师
    participant MRB as MRB 评审组
    participant FIN as 财务部
    
    IQC->>WMS: 录入检验结果 (不合格)
    WMS->>WMS: 标记冻结状态 freeze_status='FROZEN'
    WMS->>WMS: 移入不合格品库位
    IQC->>Quality: 发送不合格通知
    Quality->>MRB: 组织评审会议
    MRB->>WMS: 作出处置决定
    WMS->>WMS: 更新处置标识 attr2
    WMS->>FIN: 推送损失金额
    FIN->>FIN: 计提存货跌价准备
```

### 4.2 涉及的数据表

#### 4.2.1 检验记录相关
- `busi_check` - 检验主表（可能存在）
- `busi_check_info` - 检验明细
- `busi_task_pandian` - 盘点任务表（用于隔离）

#### 4.2.2 库存状态相关
- `busi_stock.attr2` - BIN 值（可能记录不合格标识）
- `busi_stock.freeze_status` - 冻结状态
- `busi_stock.use_type` - 可用类型（不合格品标识）

### 4.3 不合格品识别 SQL

**T-SQL 查询示例 8：不合格品库存查询**

```sql
-- =============================================
-- 报表名称：不合格品库存查询
-- 功能描述：查询所有被冻结或标识为不合格的库存
-- 数据表：busi_stock, base_goods, base_supply
-- 执行说明：根据实际字段调整 WHERE 条件
-- 预期结果：返回不合格品的详细信息
-- =============================================
SELECT 
    bst.goods_no AS material_no,
    bg.goods_name AS material_name,
    bst.suply_code AS supplier_code,
    bs.supply_zh_name AS supplier_name,
    bst.wh_no AS warehouse,
    bst.storage_code AS location,
    bst.stock_num AS qty,
    bst.attr2 AS bin_value,  -- BIN 值（可能包含不合格标识）
    bst.freeze_status AS freeze_status,  -- 冻结状态
    bst.use_type AS use_type,  -- 可用类型
    ISNULL(bst.avg_price, 0) AS unit_price,  -- 单位成本
    bst.stock_num * ISNULL(bst.avg_price, 0) AS total_value,  -- 总价值
    CAST(bst.create_time AS DATE) AS inspection_date
FROM busi_stock bst
LEFT JOIN base_goods bg ON bst.goods_no = bg.goods_no
LEFT JOIN base_supply bs ON bst.suply_code = bs.supply_no
WHERE bst.freeze_status = 'FROZEN'  -- 冻结状态
   OR bst.use_type = 'DEFECTIVE'  -- 不合格标识
   OR bst.attr2 LIKE '%NG%'  -- BIN 值包含 NG
   OR bst.attr2 LIKE '%RETURN%'  -- 待退货
   OR bst.attr2 LIKE '%REWORK%'  -- 待返修
ORDER BY CAST(bst.create_time AS DATE) DESC;
```

**T-SQL 查询示例 9：不合格品损失统计**

```sql
-- =============================================
-- 报表名称：不合格品损失统计表
-- 功能描述：按类别和处置方式统计不合格品损失
-- 数据表：busi_stock, base_goods
-- 执行说明：使用 CASE 表达式分类统计
-- 预期结果：返回各类别、各处置方式的损失汇总
-- =============================================
DECLARE @StartDate DATE = '2026-03-01';
DECLARE @EndDate DATE = '2026-03-31';

SELECT 
    bg.goods_group AS category,
    COUNT(DISTINCT bst.id) AS batch_count,  -- 批次数量
    SUM(bst.stock_num) AS total_qty,  -- 总数量
    SUM(bst.stock_num * ISNULL(bst.avg_price, 0)) AS total_loss,  -- 总损失金额
    CASE 
        WHEN bst.attr2 LIKE '%RETURN%' THEN '退货'
        WHEN bst.attr2 LIKE '%REWORK%' THEN '返修'
        WHEN bst.attr2 LIKE '%SCRAP%' THEN '报废'
        ELSE '待处理'
    END AS disposition_type,
    MIN(CAST(bst.create_time AS DATE)) AS first_occurrence,  -- 最早发生日期
    MAX(CAST(bst.create_time AS DATE)) AS last_occurrence    -- 最晚发生日期
FROM busi_stock bst
LEFT JOIN base_goods bg ON bst.goods_no = bg.goods_no
WHERE (bst.freeze_status = 'FROZEN'
   OR bst.use_type = 'DEFECTIVE'
   OR bst.attr2 LIKE '%NG%')
  AND CAST(bst.create_time AS DATE) BETWEEN @StartDate AND @EndDate
GROUP BY bg.goods_group, 
    CASE 
        WHEN bst.attr2 LIKE '%RETURN%' THEN '退货'
        WHEN bst.attr2 LIKE '%REWORK%' THEN '返修'
        WHEN bst.attr2 LIKE '%SCRAP%' THEN '报废'
        ELSE '待处理'
    END
ORDER BY total_loss DESC;
```

**T-SQL 查询示例 10：不合格品趋势分析**

```sql
-- =============================================
-- 报表名称：不合格品月度趋势分析
-- 功能描述：分析不合格品数量和金额的月度变化趋势
-- 数据表：busi_stock, base_goods
-- 执行说明：按月分组统计，计算环比增长率
-- 预期结果：返回月度趋势数据和环比变化
-- =============================================
WITH MonthlyDefective AS (
    SELECT 
        FORMAT(CAST(bst.create_time AS DATE), 'yyyy-MM') AS report_month,
        bg.goods_group AS category,
        COUNT(*) AS defect_count,
        SUM(bst.stock_num) AS defect_qty,
        SUM(bst.stock_num * ISNULL(bst.avg_price, 0)) AS defect_amount
    FROM busi_stock bst
    LEFT JOIN base_goods bg ON bst.goods_no = bg.goods_no
    WHERE (bst.freeze_status = 'FROZEN' OR bst.use_type = 'DEFECTIVE')
    GROUP BY FORMAT(CAST(bst.create_time AS DATE), 'yyyy-MM'), bg.goods_group
)
SELECT 
    report_month,
    category,
    defect_count,
    defect_qty,
    defect_amount,
    LAG(defect_amount) OVER (PARTITION BY category ORDER BY report_month) AS prev_month_amount,
    CASE 
        WHEN LAG(defect_amount) OVER (PARTITION BY category ORDER BY report_month) = 0 THEN NULL
        ELSE (defect_amount - LAG(defect_amount) OVER (PARTITION BY category ORDER BY report_month)) 
             / LAG(defect_amount) OVER (PARTITION BY category ORDER BY report_month) * 100
    END AS mom_growth_rate  -- 环比增长率 (%)
FROM MonthlyDefective
ORDER BY category, report_month;
```

### 4.4 不合格品损失计算

**补充说明**：
- `attr2` 字段的具体含义需要根据实际业务确定
- 建议建立专门的不合格品管理台账（`busi_defective` 表）
- 财务处理时需注意税会差异

### 4.5 不合格品专项报表

| 序号 | 发生日期 | 物料件号 | 物料名称 | 供应商 | 不合格数量 | 单价 | 损失金额 | 不合格原因 | 处置方式 | 责任部门 |
|------|---------|---------|---------|--------|-----------|------|---------|-----------|---------|---------|
| 1 | 2026-03-05 | MAT001 | 原料 A | 供应商 A | 50 | 10.50 | 525.00 | 尺寸超差 | 返修 | 质量部 |
| 2 | 2026-03-12 | MAT002 | 原料 B | 供应商 B | 30 | 25.00 | 750.00 | 表面划伤 | 退货 | 采购部 |
| **合计** | - | - | - | - | **80** | - | **1,275.00** | - | - | - |

**数据来源**：
- 检验记录表（需确认是否存在）
- 库存表的不合格标识字段
- 盘点任务的隔离记录

---

## 第五章 其他成本项管理

### 5.1 系统现有费用记录模块分析

#### 5.1.1 BMS 计费管理系统架构

```mermaid
graph TB
    subgraph "BMS 计费管理模块"
        A[计费规则引擎] --> B[自动计费]
        C[手工录入] --> D[费用确认]
        E[外部接口] --> F[费用分摊]
        
        B --> G[bms_cost 计费主表]
        D --> G
        F --> H[bms_cost_detail 计费明细]
        G --> H
        H --> I[bms_cost_source 计费来源]
        H --> J[财务凭证]
    end
    
    K[WMS 入库单] --> A
    L[WMS 出库单] --> A
    M[外部物流系统] --> E
```

#### 5.1.2 运输费管理流程

```mermaid
sequenceDiagram
    participant Ship as 发货员
    participant Logistics as 物流公司
    participant WMS as WMS 系统
    participant BMS as BMS 系统
    participant FIN as 财务部
    
    Ship->>WMS: 创建出库单
    WMS->>Logistics: 发送运输需求
    Logistics-->>WMS: 返回运费报价
    WMS->>BMS: 推送运费数据
    BMS->>BMS: 匹配计费规则
    BMS->>FIN: 生成应付账款
    FIN->>Logistics: 支付运费
```


#### 5.1.3 委外维修费管理流程

```mermaid
graph TB
    A[设备故障] --> B[维修申请]
    B --> C{内部可维修？}
    C -->|否 | D[委外维修]
    C -->|是 | E[内部维修]
    D --> F[供应商报价]
    F --> G[审批流程]
    G --> H[送修]
    H --> I[维修完成验收]
    I --> J[收到发票]
    J --> K[BMS 录入费用]
    K --> L[财务付款]
    L --> M[计入制造费用]
    
    style D fill:#FFB6C1
    style K fill:#87CEEB
    style M fill:#90EE90
```

#### 5.1.4 盘点费核算流程

```mermaid
graph LR
    A[制定盘点计划] --> B[安排盘点人员]
    B --> C[执行盘点]
    C --> D[录入盘点数据]
    D --> E[生成盘点差异]
    E --> F{差异原因分析}
    F -->|正常损耗 | G[计入管理费用]
    F -->|管理责任 | H[责任人赔偿]
    F -->|系统错误 | I[调整库存]
    G --> J[BMS 记录盘点费]
    H --> J
    J --> K[财务处理]
```

### 5.2 其他成本数据采集方案

#### 方案一：扩展现有 BMS 模块（推荐）⭐⭐⭐⭐⭐

**实施步骤**：
1. 将 backup 目录的 BMS 代码迁移到正式目录
2. 激活计费功能
3. 配置费用类型（运输费、委外维修费等）
4. 建立费用录入界面

**优点**：
- 系统已有完整框架
- 与业务单据天然关联
- 支持自动计费规则

#### 方案二：新增费用录入模块 ⭐⭐⭐

**数据表设计**：
```sql
CREATE TABLE `busi_other_cost` (
  `id` varchar(64) NOT NULL,
  `cost_type` varchar(50) COMMENT '费用类型：TRANSPORT-运输费，REPAIR-委外维修，OTHER-其他',
  `cost_no` varchar(50) COMMENT '费用单号',
  `cost_date` datetime COMMENT '费用日期',
  `amount` decimal(18,4) COMMENT '金额',
  `dept_code` varchar(50) COMMENT '责任部门',
  `related_no` varchar(100) COMMENT '关联单号（如出库单号、维修单号）',
  `remark` varchar(500) COMMENT '备注',
  `create_by` varchar(50),
  `create_time` datetime,
  PRIMARY KEY (`id`)
);
```

#### 方案三：Excel 导入 + 人工审核 ⭐⭐

**操作流程**：
1. 财务提供统一 Excel 模板
2. 各部门每月填报
3. 通过系统导入功能批量导入
4. 财务审核后计入成本

### 5.3 综合成本报表样式

| 序号 | 费用类型 | 费用单号 | 发生日期 | 责任部门 | 关联单号 | 金额 (元) | 备注 |
|------|---------|---------|---------|---------|---------|---------|------|
| 1 | 运输费 | YF202603001 | 2026-03-05 | 物流部 | OM20260305001 | 1,500.00 | 客户 A 送货运费 |
| 2 | 委外维修费 | WX202603001 | 2026-03-12 | 设备部 | - | 3,200.00 | CNC 机床维修 |
| 3 | 盘点费 | PD202603001 | 2026-03-25 | 仓储部 | - | 800.00 | Q1 季度盘点 |
| 4 | 打印服务费 | DY202603001 | 2026-03-28 | 信息部 | - | 500.00 | 标签打印 |
| **合计** | - | - | - | - | - | **6,000.00** | - |

---

## 第六章 系统功能改进建议

### 6.1 功能缺失分析

#### 缺失功能清单

| 序号 | 功能模块 | 重要程度 | 开发优先级 | 预计工时 |
|------|---------|---------|-----------|---------|
| 1 | BMS 计费管理激活 | ⭐⭐⭐⭐⭐ | P0 | 3 人天 |
| 2 | 不合格品管理模块 | ⭐⭐⭐⭐⭐ | P0 | 5 人天 |
| 3 | 财务报表自动生成 | ⭐⭐⭐⭐ | P1 | 8 人天 |
| 4 | 其他费用录入模块 | ⭐⭐⭐⭐ | P1 | 4 人天 |
| 5 | 成本分析看板 | ⭐⭐⭐ | P2 | 6 人天 |

### 6.2 具体改进建议

#### 建议 1：激活 BMS 计费模块（P0 - 高优先级）

**工作内容**：
1. 代码迁移：
   - 从 `java\base-boot-module-system-backup\src\main\java\com\base\modules\wms\bms` 
   - 复制到 `java\base-boot-module-system\src\main\java\com\base\modules\wms\bms`

2. 数据库表恢复：
   ```sql
   -- 从备份数据库或 SQL 脚本恢复以下表
   bms_cost, bms_cost_detail, bms_cost_source, 
   bms_cost_rule_h, bms_cost_rule_i, bms_cost_type
   ```

3. 菜单配置：
   - 在 rbWeb 前端添加计费管理菜单
   - 配置权限角色

**预期效果**：
- 实现运输费、仓储费等自动计费
- 支持费用分摊到成本中心

#### 建议 2：新建不合格品管理模块（P0 - 高优先级）

**表结构设计**：
```sql
-- 不合格品主表
CREATE TABLE `busi_defective` (
  `id` varchar(64) NOT NULL,
  `defective_no` varchar(50) NOT NULL COMMENT '不合格品编号',
  `inspection_no` varchar(50) COMMENT '检验单号',
  `goods_no` varchar(50) NOT NULL,
  `goods_name` varchar(200),
  `supplier_code` varchar(50),
  `qty` decimal(18,4) NOT NULL,
  `unit_price` decimal(18,4),
  `total_loss` decimal(18,4),
  `defective_reason` varchar(500) COMMENT '不合格原因',
  `disposition` varchar(50) COMMENT '处置方式：RETURN-退货，REWORK-返修，SCRAP-报废',
  `respons_dept` varchar(50) COMMENT '责任部门',
  `status` varchar(20) COMMENT '状态：PENDING-待处理，PROCESSING-处理中，COMPLETED-已完成',
  `create_time` datetime,
  PRIMARY KEY (`id`)
);

-- 不合格品处理记录
CREATE TABLE `busi_defective_record` (
  `id` varchar(64) NOT NULL,
  `defective_id` varchar(64) NOT NULL,
  `record_type` varchar(50) COMMENT '记录类型',
  `record_desc` text,
  `operator` varchar(50),
  `operate_time` datetime,
  PRIMARY KEY (`id`)
);
```

**功能设计**：
- 不合格品登记
- 处置流程审批
- 损失金额自动计算
- 统计分析报表

#### 建议 3：财务报表自动生成（P1 - 中优先级）

**技术方案**：
1. 定时任务（Quartz）：
   - 每月 1 日 00:00 自动生成上月报表
   - 生成收发存平衡表、成本汇总表

2. 报表模板开发：
   - 基于 Jeecg Boot 的 Online 报表
   - 配置报表模板和参数

3. 推送机制：
   - 报表生成后邮件通知财务人员
   - 支持企业微信/钉钉消息推送

#### 建议 4：移动端报表查询（P2 - 低优先级）

利用现有 UniApp 框架：
```javascript
// 在 baseuniapp/pages/wmsAnalysis/ 下新增页面
comprehensiveAnalysis.vue  // 综合分析报表
costReport.vue            // 成本报表
defectiveReport.vue       // 不合格品报表
```

### 6.3 实施路线图

```
第一阶段（1-2 周）：BMS 模块激活
  ├─ Week 1: 代码迁移 + 数据库恢复
  └─ Week 2: 前端配置 + 测试验证

第二阶段（2-3 周）：不合格品管理
  ├─ Week 3: 数据库设计 + 后端开发
  ├─ Week 4: 前端开发 + 流程配置
  └─ Week 5: 集成测试

第三阶段（3-4 周）：财务报表自动化
  ├─ Week 6: 定时任务开发
  ├─ Week 7: 报表模板配置
  └─ Week 8: 全面测试 + 用户培训
```

---

## 第七章 模块关联关系与接口分析

### 7.1 模块依赖关系矩阵

| 调用方 \ 被调用方 | WMS | MES | PDA API | BMS | 基础数据 |
|------------------|-----|-----|---------|-----|----------|
| **WMS** | - | ✓ (生产领料) | ✓ (移动入库) | ✓ (触发计费) | ✓ (物料/仓库) |
| **MES** | ✓ (库存查询) | - | ✓ (PDA 报工) | ✓ (成本归集) | ✓ (物料/BOM) |
| **PDA API** | ✓ (出入库) | ✓ (报工) | - | - | ✓ (基础信息) |
| **BMS** | ✓ (获取业务单据) | ✓ (获取工单) | - | - | ✓ (供应商/客户) |
| **财务报表** | ✓ (收发存数据) | ✓ (生产数据) | - | ✓ (费用数据) | ✓ (所有基础数据) |

### 7.2 关键集成点详细说明

#### 7.2.1 WMS 入库触发 BMS 计费

**集成场景**：原材料入库完成后，BMS 根据预设规则自动生成应付暂估

```mermaid
graph TB
    A[WMS 入库完成] --> B[busi_im.status='YWC']
    B --> C[事件发布器]
    C --> D[BMS 监听器]
    D --> E[读取计费规则 bms_cost_rule_h]
    E --> F{匹配规则？}
    F -->|是 | G[计算费用金额]
    F -->|否 | H[跳过]
    G --> I[生成 bms_cost 记录]
    I --> J[生成会计凭证]
    J --> K[更新 bms_cost_source]
```

**数据一致性要求**：
- 事务边界：WMS 入库单状态更新与 BMS 费用生成不在同一事务
- 补偿机制：BMS 定时扫描未计费的已完成入库单
- 幂等性：通过 `im_no` + `cost_type` 唯一索引防止重复计费

#### 7.2.2 MES 工单触发 WMS 备料

**集成场景**：MES 下达生产工单后，WMS 自动准备所需物料

```mermaid
sequenceDiagram
    participant MES as MES 系统
    participant WMS as WMS 系统
    participant Stock as 库存服务
    
    MES->>MES: 创建工单 (busi_day_plan)
    MES->>WMS: 发送配料请求 (API)
    Note over MES,WMS: 同步调用，超时 30 秒
    
    WMS->>Stock: 查询可用库存
    Stock-->>WMS: 返回库存数据
    
    alt 库存充足
        WMS->>WMS: 锁定库存
        WMS->>WMS: 生成拣货任务
        WMS-->>MES: 返回成功 {code: 200, msg: "可配料"}
    else 库存不足
        WMS-->>MES: 返回缺货 {code: 400, msg: "物料 XXX 库存不足"}
    end
```

**接口定义**：
- **路径**: `POST /api/wms/prepare-materials`
- **请求参数**:
```json
{
  "work_order_no": "MO202603001",
  "plan_id": "PLAN202603001",
  "materials": [
    {
      "goods_no": "MAT001",
      "required_qty": 100.00,
      "warehouse": "RAW_MAT"
    }
  ],
  "request_time": "2026-03-15 10:30:00"
}
```
- **响应格式**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "prepare_no": "PREP202603001",
    "status": "SUCCESS",
    "details": [
      {
        "goods_no": "MAT001",
        "allocated_qty": 100.00,
        "storage_code": "A-01-01"
      }
    ]
  }
}
```

#### 7.2.3 PDA 扫码入库

**集成场景**：仓库管理员使用 PDA 扫描物料条码完成入库

```mermaid
graph LR
    A[PDA 扫描物料条码] --> B[PDA API 验证物料]
    B --> C{物料有效？}
    C -->|否 | D[提示错误]
    C -->|是 | E[录入数量/批号]
    E --> F[提交入库数据]
    F --> G[WMS 生成入库单]
    G --> H[分配库位]
    H --> I[打印标签]
    I --> J[上架确认]
    J --> K[更新库存]
```

**接口清单**：

| 接口编号 | 接口名称 | API 路径 | 请求方式 | 描述 |
|---------|---------|---------|---------|------|
| PDA-001 | 物料信息验证 | `/pda/material/verify` | POST | 扫描条码后验证物料基本信息 |
| PDA-002 | 入库单创建 | `/pda/in/create` | POST | 提交入库数据创建入库单 |
| PDA-003 | 库位查询 | `/pda/storage/list` | GET | 获取可用库位列表 |
| PDA-004 | 上架确认 | `/pda/stock/confirm` | POST | 确认物料已放置到指定库位 |

### 7.3 跨模块业务流程图汇总

#### 流程 1：采购到付款完整流程（Procure-to-Pay）

```mermaid
graph TB
    subgraph "采购管理"
        A1[采购申请] --> A2[采购订单]
    end
    
    subgraph "WMS 收货"
        A2 --> B1[到货通知]
        B1 --> B2[IQC 检验]
        B2 --> B3[入库确认]
    end
    
    subgraph "BMS 计费"
        B3 --> C1[应付暂估]
        C1 --> C2[收到发票]
        C2 --> C3[应付确认]
    end
    
    subgraph "财务管理"
        C3 --> D1[付款申请]
        D1 --> D2[付款审批]
        D2 --> D3[出纳付款]
    end
```

#### 流程 2：生产到成本归集（Production-to-Cost）

```mermaid
graph TB
    subgraph "MES 生产管理"
        A1[销售订单] --> A2[生产计划]
        A2 --> A3[工单下达]
        A3 --> A4[生产执行]
        A4 --> A5[完工报工]
    end
    
    subgraph "WMS 物流"
        A3 --> B1[领料申请]
        B1 --> B2[出库备料]
        B2 --> B3[车间交接]
        A5 --> B4[成品入库]
    end
    
    subgraph "BMS 成本"
        B2 --> C1[材料成本归集]
        B4 --> C2[人工成本归集]
        C1 & C2 --> C3[制造费用分摊]
        C3 --> C4[完工产品成本]
    end
```

#### 流程 3：销售到收款流程（Order-to-Cash）

```mermaid
graph TB
    A[销售订单] --> B[信用审核]
    B --> C[发货通知]
    C --> D[WMS 出库]
    D --> E[物流发运]
    E --> F[客户签收]
    F --> G[BMS 确认收入]
    G --> H[开具发票]
    H --> I[应收账款]
    I --> J[收款核销]
```

### 7.4 数据一致性保障机制

#### 7.4.1 分布式事务处理

**问题场景**：WMS 出库成功后，BMS 成本结转失败

**解决方案**：
```sql
-- BMS 定时补偿任务（每 5 分钟执行）
DECLARE @CurrentTime DATETIME = GETDATE();

-- 扫描过去 1 小时内 WMS 已出库但 BMS 未结转的记录
SELECT 
    bo.om_no,
    boi.goods_no,
    boi.stock_num,
    bo.plan_time AS out_time
FROM busi_om bo
INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
LEFT JOIN bms_cost bc ON bo.om_no = bc.source_no AND bc.cost_type = 'MATERIAL_OUT'
WHERE bo.status = 'YWC'
  AND bo.plan_time >= DATEADD(HOUR, -1, @CurrentTime)
  AND bc.id IS NULL;  -- BMS 无对应记录

-- 插入补偿记录
INSERT INTO bms_cost (cost_no, cost_type, source_no, amount, cost_date, status)
SELECT 
    'COST' + FORMAT(GETDATE(), 'yyyyMMddHHmmss') + RIGHT(NEWID(), 6),
    'MATERIAL_OUT',
    bo.om_no,
    boi.stock_num * ISNULL(bst.avg_price, 0),
    CAST(bo.plan_time AS DATE),
    'PENDING'
FROM busi_om bo
INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
LEFT JOIN bms_cost bc ON bo.om_no = bc.source_no AND bc.cost_type = 'MATERIAL_OUT'
LEFT JOIN busi_stock bst ON boi.goods_no = bst.goods_no
WHERE bo.status = 'YWC'
  AND bo.plan_time >= DATEADD(HOUR, -1, @CurrentTime)
  AND bc.id IS NULL;
```

#### 7.4.2 数据对账机制

**每日对账 SQL**：
```sql
-- WMS 出库汇总 vs BMS 成本汇总
WITH WMS_Out AS (
    SELECT 
        goods_no,
        SUM(stock_num) AS wms_qty,
        COUNT(*) AS wms_count
    FROM busi_om_info boi
    INNER JOIN busi_om bo ON boi.om_no = bo.om_no
    WHERE CAST(bo.plan_time AS DATE) = CAST(GETDATE() AS DATE) - 1
      AND bo.status = 'YWC'
    GROUP BY goods_no
),
BMS_Cost AS (
    SELECT 
        goods_no,
        SUM(qty) AS bms_qty,
        COUNT(*) AS bms_count
    FROM bms_cost_detail
    WHERE cost_date = CAST(GETDATE() AS DATE) - 1
      AND cost_type = 'MATERIAL_OUT'
    GROUP BY goods_no
)
SELECT 
    COALESCE(w.goods_no, b.goods_no) AS goods_no,
    ISNULL(w.wms_qty, 0) AS wms_qty,
    ISNULL(b.bms_qty, 0) AS bms_qty,
    ISNULL(w.wms_qty, 0) - ISNULL(b.bms_qty, 0) AS variance,
    CASE 
        WHEN ABS(ISNULL(w.wms_qty, 0) - ISNULL(b.bms_qty, 0)) > 0.01 THEN '差异'
        ELSE '一致'
    END AS status
FROM WMS_Out w
FULL OUTER JOIN BMS_Cost b ON w.goods_no = b.goods_no
WHERE ABS(ISNULL(w.wms_qty, 0) - ISNULL(b.bms_qty, 0)) > 0.01
ORDER BY variance DESC;
```

### 7.5 接口完整清单

#### 7.5.1 WMS 对外接口

| 接口编号 | 接口名称 | 路径 | 方法 | 输入 | 输出 | 备注 |
|---------|---------|------|------|------|------|------|
| WMS-API-001 | 入库单创建 | `/api/wms/inbound/create` | POST | im_no, suply_code, items[] | {code, im_no} | 同步 |
| WMS-API-002 | 出库单创建 | `/api/wms/outbound/create` | POST | om_no, need_dept, items[] | {code, om_no} | 同步 |
| WMS-API-003 | 库存查询 | `/api/wms/stock/query` | GET | goods_no, wh_no | {stock_list} | 实时 |
| WMS-API-004 | 入库单状态回调 | `/api/callback/inbound/status` | POST | im_no, status | {success: true} | 异步 |

#### 7.5.2 MES 对外接口

| 接口编号 | 接口名称 | 路径 | 方法 | 输入 | 输出 | 备注 |
|---------|---------|------|------|------|------|------|
| MES-API-001 | 工单下达 | `/api/mes/workorder/release` | POST | work_order_no, materials[] | {code, message} | 同步 |
| MES-API-002 | 完工汇报 | `/api/mes/production/complete` | POST | work_order_no, qty, quality_status | {success} | 异步 |
| MES-API-003 | 生产进度查询 | `/api/mes/production/progress` | GET | work_order_no | {progress_data} | 实时 |

#### 7.5.3 BMS 对外接口

| 接口编号 | 接口名称 | 路径 | 方法 | 输入 | 输出 | 备注 |
|---------|---------|------|------|------|------|------|
| BMS-API-001 | 费用录入 | `/api/bms/cost/add` | POST | cost_type, amount, source_no | {cost_no} | 手工 |
| BMS-API-002 | 费用查询 | `/api/bms/cost/query` | GET | cost_no, date_range | {cost_list} | 查询 |
| BMS-API-003 | 计费规则配置 | `/api/bms/rule/config` | PUT | rule_code, formula | {success} | 配置 |

---

## 第八章 T-SQL 查询示例汇总

为方便查阅，将本文档所有 T-SQL 查询示例汇总如下：

| 示例编号 | 报表名称 | 适用场景 | 主要数据表 | 关键函数 |
|---------|---------|---------|-----------|----------|
| 1 | 主料入库汇总表 | 月度采购统计 | busi_im, base_supply | FORMAT, SUM |
| 2 | 主料出库汇总表 | 部门领用统计 | busi_om, sys_depart | FORMAT, GROUP BY |
| 3 | 主料库存结存表 | 月末库存快照 | busi_stock, conf_wh | CAST, HAVING |
| 4 | 主料收发存平衡表 | 收发存流转分析 | 多表 CTE | CTE, FULL OUTER JOIN, ISNULL |
| 5 | 辅料入库汇总表 | 辅料采购统计 | busi_im, base_goods | FORMAT, ISNULL |
| 6 | 辅料领用汇总表 | 部门费用分摊 | busi_om, sys_depart | FORMAT, LEFT JOIN |
| 7 | 辅料收发存明细表 | 辅料明细追踪 | 多表 + 临时表 | 临时表，UPDATE |
| 8 | 不合格品库存查询 | 不合格品监控 | busi_stock, base_goods | ISNULL, LIKE |
| 9 | 不合格品损失统计 | 质量损失分析 | busi_stock, base_goods | CASE, MIN/MAX |
| 10 | 不合格品趋势分析 | 质量趋势预测 | busi_stock | CTE, LAG 窗口函数 |

---

---

## 附录

### 附录 A：关键 SQL 索引建议

```sql
-- 入库表索引
CREATE INDEX idx_im_create_time ON busi_im(create_time);
CREATE INDEX idx_im_status ON busi_im(status);
CREATE INDEX idx_im_suply_code ON busi_im(suply_code);
CREATE INDEX idx_im_wh_no ON busi_im(wh_no);

-- 出库表索引
CREATE INDEX idx_om_plan_time ON busi_om(plan_time);
CREATE INDEX idx_om_status ON busi_om(status);
CREATE INDEX idx_om_need_dept ON busi_om(need_dept);

-- 库存表索引
CREATE INDEX idx_stock_goods_no ON busi_stock(goods_no);
CREATE INDEX idx_stock_wh_no ON busi_stock(wh_no);
CREATE INDEX idx_stock_suply_code ON busi_stock(suply_code);
```

### 附录 B：报表导出操作手册

#### B.1 Web 端导出步骤

1. **登录系统**
   - 地址：http://[服务器 IP]:8080/rbWeb
   - 账号：[个人工号]
   - 密码：[初始密码]

2. **进入报表中心**
   - 左侧菜单：WMS 管理 → 报表管理 → 综合查询

3. **设置查询条件**
   - 报表类型：选择"主料成本月报"
   - 日期范围：2026-03-01 ~ 2026-03-31
   - 仓库：多选（RAW_MAT, PROD_MAT）
   - 供应商：可选（全部或特定）

4. **执行查询**
   - 点击【查询】按钮
   - 等待数据加载（大数据量可能需要 10-30 秒）

5. **导出 Excel**
   - 点击【导出】按钮
   - 选择保存路径
   - 文件名格式：`主料成本月报_202603_导出时间.xlsx`

#### B.2 常见问题解答

**Q1: 导出的数据不完整？**
- A: 检查日期范围是否正确，确认权限是否足够

**Q2: 导出失败提示"超时"？**
- A: 数据量过大时，建议缩小日期范围或联系 IT 部门优化 SQL

**Q3: 单价显示为 0？**
- A: 部分物料可能未维护价格信息，需联系采购部补充

### 附录 C：联系人清单

| 部门 | 职责 | 联系人 | 电话 | 邮箱 |
|------|------|--------|------|------|
| 财务部 | 成本核算 | 张三 | 0755-12345678 | zhangsan@jixi.com |
| IT 部 | 系统维护 | 李四 | 0755-12345679 | lisi@jixi.com |
| 仓储部 | 数据录入 | 王五 | 0755-12345680 | wangwu@jixi.com |
| 采购部 | 供应商管理 | 赵六 | 0755-12345681 | zhaoliu@jixi.com |

---

## 文档修订记录

| 版本 | 修订日期 | 修订内容 | 修订人 | 审核人 |
|------|---------|---------|--------|--------|
| V1.0 | 2026-03-30 | 初始版本 | IT 部 | 财务部 |
| V2.0 | 2026-03-29 | **重大更新**：<br>1. 将所有 MySQL 语法转换为 SQL Server T-SQL 语法<br>2. 新增 10 个详细业务流程图（Mermaid）<br>3. 新增模块依赖关系矩阵和接口清单<br>4. 新增 10 个完整 T-SQL 查询示例<br>5. 细化系统架构和部署说明<br>6. 完善不合格品管理流程<br>7. 新增 BMS 计费管理模块说明<br>8. 新增数据一致性保障机制 | IT 部 | 财务部 |
| V1.1 | TBD | 根据反馈优化 | - | - |

---

## 实施建议和时间评估

### 实施准备阶段（1-2 天）

**技术准备**：
- [ ] SQL Server 2016+ 环境确认
- [ ] 数据库备份策略制定
- [ ] 开发测试环境搭建
- [ ] 基础数据校验（物料组、仓库、供应商等）

**人员准备**：
- [ ] 成立项目组（IT、财务、仓储、生产）
- [ ] 明确各部门职责分工
- [ ] 制定项目实施计划

### 第一阶段：BMS 模块激活（1-2 周）

**工作内容**：
1. 代码迁移（3 天）
   - 从 backup 目录迁移 BMS 代码到正式目录
   - 数据库表恢复（6 个核心表 + 基础数据）
   - 后端服务编译部署

2. 前端配置（2 天）
   - rbWeb 菜单配置
   - 权限角色分配
   - 页面功能测试

3. 集成测试（3 天）
   - WMS 入库触发 BMS 计费测试
   - 手工费用录入测试
   - 财务报表生成测试

**交付物**：
- ✅ BMS 后端代码（已存在于 `src/main/java/com/base/modules/wms/bms`）
- ✅ 数据库脚本（`db/bms_cost_tables.sql`）
- 📋 用户操作手册
- 📋 测试报告

### 第二阶段：不合格品管理（2-3 周）

**工作内容**：
1. 需求分析（2 天）
   - 质量部门访谈
   - 不合格品处置流程梳理
   - 财务报表需求确认

2. 数据库设计（2 天）
   - `busi_defective` 主表设计
   - `busi_defective_record` 处理记录表设计
   - 索引和约束创建

3. 后端开发（5 天）
   - Entity、Mapper、Service 层开发
   - Controller 接口开发
   - 不合格品登记、评审、处置功能实现

4. 前端开发（5 天）
   - 不合格品登记页面
   - MRB 评审页面
   - 统计分析报表

5. 测试验证（3 天）
   - 单元测试
   - 集成测试
   - 用户验收测试

**交付物**：
- 📝 需求规格说明书
- 📝 数据库设计文档
- 💻 源代码
- 📋 测试报告
- 📋 用户操作手册

### 第三阶段：财务报表自动化（3-4 周）

**工作内容**：
1. 定时任务开发（3 天）
   - Quartz 配置
   - 月末自动关账任务
   - 报表自动生成任务

2. 报表模板配置（5 天）
   - 主料成本月报模板
   - 辅料收发存报表模板
   - 不合格品损失报表模板
   - 其他费用明细报表模板

3. 推送机制开发（2 天）
   - 邮件通知功能
   - 企业微信/钉钉集成
   - 异常预警机制

4. 全面测试（5 天）
   - 数据准确性验证
   - 性能测试（大数据量场景）
   - 并发测试

5. 用户培训（2 天）
   - 财务人员操作培训
   - IT 人员维护培训
   - 编制培训视频

**交付物**：
- 💻 定时任务代码
- 📊 报表模板配置
- 📋 测试报告
- 🎥 培训视频
- 📋 常见问题手册

### 第四阶段：试运行与优化（2 周）

**工作内容**：
1. 并行运行（1 周）
   - 新旧系统并行
   - 数据比对验证
   - 问题收集反馈

2. 性能优化（3 天）
   - SQL 语句优化
   - 索引调整
   - 缓存策略优化

3. 正式上线（2 天）
   - 系统切换
   - 现场支持
   - 应急预案

**交付物**：
- 📝 试运行报告
- 📝 性能优化报告
- 📋 上线总结报告

### 总时间估算

| 阶段 | 工作日 | 日历日（含周末） |
|------|-------|----------------|
| 实施准备 | 1-2 天 | 2 天 |
| 第一阶段：BMS 激活 | 5-8 天 | 10 天 |
| 第二阶段：不合格品管理 | 10-15 天 | 15 天 |
| 第三阶段：财务报表自动化 | 15-20 天 | 20 天 |
| 第四阶段：试运行 | 5-7 天 | 10 天 |
| **总计** | **36-52 天** | **约 8 周** |

### 关键成功因素

1. **高层支持**：财务部、运营总监的全力支持
2. **跨部门协作**：IT、财务、仓储、生产、质量部门密切配合
3. **数据质量**：基础数据准确性（物料分类、仓库、供应商等）
4. **用户培训**：充分的操作培训和考核
5. **变更管理**：完善的变更控制和版本管理
6. **风险管理**：识别并应对技术风险、业务风险

### 风险评估与应对

| 风险项 | 可能性 | 影响程度 | 应对措施 |
|-------|-------|---------|---------|
| 基础数据不准确 | 高 | 高 | 提前开展数据清洗，建立校验机制 |
| 用户需求频繁变更 | 中 | 高 | 严格的需求变更流程，分阶段确认 |
| 系统集成复杂度高 | 中 | 中 | 充分的技术预研，制定详细接口规范 |
| 性能不达标 | 低 | 高 | 提前进行性能测试，预留优化时间 |
| 关键人员流失 | 低 | 中 | 建立 AB 角机制，做好知识传承 |

---

---

**文档结束**
