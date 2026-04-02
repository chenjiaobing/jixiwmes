# JIXIWMS 系统模块关联关系与报表维度详解

**文档版本**: V1.0  
**创建日期**: 2026-03-29  
**适用系统**: JIXIWMS 智能制造平台  

---

## 📊 目录

1. [系统模块全景图](#1-系统模块全景图)
2. [WMS 模块详细架构](#2-wms 模块详细架构)
3. [跨模块业务流程](#3-跨模块业务流程)
4. [数据流向分析](#4-数据流向分析)
5. [报表维度细化](#5-报表维度细化)
6. [关键集成点详解](#6-关键集成点详解)

---

## 1. 系统模块全景图

### 1.1 微服务模块组织架构图

```mermaid
graph TB
    subgraph "前端应用层"
        A1[RBWeb - Vue.js<br/>PC 端管理]
        A2[UniApp<br/>移动端]
        A3[PDA 手持终端]
    end
    
    subgraph "网关层"
        G1[Spring Cloud Gateway<br/>路由/认证/限流]
    end
    
    subgraph "业务中台"
        B1[WMS 微服务群]
        B2[MES 微服务群]
        B3[BMS 微服务群]
        B4[PDA API 微服务]
    end
    
    subgraph "数据层"
        D1[(SQL Server<br/>业务数据库)]
        D2[(Redis<br/>缓存)]
        D3[(Activiti<br/>工作流引擎)]
    end
    
    subgraph "外部系统"
        E1[SAP ERP]
        E2[企业微信]
        E3[第三方物流]
    end
    
    A1 --> G1
    A2 --> G1
    A3 --> G1
    
    G1 --> B1
    G1 --> B2
    G1 --> B3
    G1 --> B4
    
    B1 --> D1
    B2 --> D1
    B3 --> D1
    B4 --> D1
    
    B1 --> D2
    B2 --> D2
    
    B1 --> D3
    B2 --> D3
    
    B1 <--> E1
    B3 <--> E1
    B4 <--> E2
    B1 <--> E3
```

### 1.2 WMS 微服务群详细架构

```mermaid
graph TB
    subgraph "WMS 核心服务"
        WMS1[base-cloud-wms-basic<br/>基础服务]
        WMS2[base-cloud-wms-inbound<br/>入库服务]
        WMS3[base-cloud-wms-outbound<br/>出库服务]
        WMS4[base-cloud-wms-inventory<br/>库存服务]
    end
    
    subgraph "WMS 支撑服务"
        WMS5[base-cloud-wms-busi-api<br/>公共 API]
        WMS6[base-cloud-wms-pdaapi<br/>PDA 接口]
        WMS7[base-cloud-wms-config<br/>配置服务]
    end
    
    subgraph "业务实体"
        E1[BusiIm<br/>入库单]
        E2[BusiOm<br/>出库单]
        E3[BusiStock<br/>库存表]
        E4[BusiPandian<br/>盘点]
    end
    
    WMS1 --> WMS5
    WMS2 --> WMS5
    WMS3 --> WMS5
    WMS4 --> WMS5
    
    WMS2 --> E1
    WMS3 --> E2
    WMS4 --> E3
    WMS1 --> E4
    
    style WMS5 fill:#90EE90
    style E1 fill:#87CEEB
    style E2 fill:#87CEEB
    style E3 fill:#FFB6C1
```

---

## 2. WMS 模块详细架构

### 2.1 入库模块（Inbound）架构

```mermaid
graph LR
    subgraph "Controller 层"
        C1[BusiImController<br/>入库单控制]
        C2[BusiPoController<br/>采购订单控制]
        C3[BusiShouhuoController<br/>收货控制]
    end
    
    subgraph "Service 层"
        S1[IBusiImService<br/>入库服务接口]
        S2[BusiImServiceImpl<br/>入库服务实现]
        S3[IBusiPoService<br/>采购服务接口]
    end
    
    subgraph "Mapper 层"
        M1[BusiImMapper<br/>入库 Mapper]
        M2[BusiPoMapper<br/>采购 Mapper]
    end
    
    subgraph "Entity 层"
        E1[BusiIm<br/>入库主表]
        E2[BusiImInfo<br/>入库明细]
        E3[BusiPo<br/>采购订单]
    end
    
    C1 --> S1
    C2 --> S3
    C3 --> S1
    
    S1 --> M1
    S3 --> M2
    
    M1 --> E1
    M1 --> E2
    M2 --> E3
    
    style E1 fill:#FFE4B5
    style E2 fill:#FFE4B5
    style E3 fill:#E6E6FA
```

### 2.2 出库模块（Outbound）架构

```mermaid
graph TB
    subgraph "业务入口"
        A1[销售出库]
        A2[生产领料]
        A3[调拨出库]
        A4[其他出库]
    end
    
    subgraph "Controller"
        C1[BusiOmController]
        C2[BusiSaleController]
    end
    
    subgraph "Service"
        S1[IBusiOmService]
        S2[BusiOmServiceImpl]
        S3[库存扣减逻辑]
        S4[BMS 费用推送]
    end
    
    subgraph "Data"
        D1[busi_om<br/>出库主表]
        D2[busi_om_info<br/>出库明细]
        D3[busi_stock<br/>库存表]
        D4[bms_cost<br/>计费表]
    end
    
    A1 --> C1
    A2 --> C1
    A3 --> C1
    A4 --> C1
    
    C1 --> S1
    S1 --> S2
    S2 --> S3
    S2 --> S4
    
    S2 --> D1
    S2 --> D2
    S3 --> D3
    S4 --> D4
    
    style D1 fill:#98FB98
    style D3 fill:#FFB6C1
    style D4 fill:#FFD700
```

### 2.3 库存模块（Inventory）架构

```mermaid
graph TB
    subgraph "核心功能"
        F1[实时库存查询]
        F2[库存分配]
        F3[库存锁定]
        F4[库存调整]
        F5[库存盘点]
    end
    
    subgraph "服务层"
        S1[IBusiStockService]
        S2[BusiStockServiceImpl]
        S3[库存计算引擎]
        S4[可用量检查 ATP]
    end
    
    subgraph "数据层"
        D1[busi_stock<br/>实时库存]
        D2[busi_stock_his<br/>库存历史]
        D3[busi_allocation<br/>库存分配]
        D4[busi_lock<br/>库存锁定]
    end
    
    F1 --> S1
    F2 --> S1
    F3 --> S1
    F4 --> S1
    F5 --> S1
    
    S1 --> S2
    S2 --> S3
    S2 --> S4
    
    S2 --> D1
    S2 --> D2
    S3 --> D3
    S3 --> D4
    
    style D1 fill:#FF69B4
    style D2 fill:#DDA0DD
```

---

## 3. 跨模块业务流程

### 3.1 采购到入库完整流程（泳道图）

```mermaid
sequenceDiagram
    participant 采购员 as 采购员
    participant MES as MES 系统
    participant WMS as WMS 系统
    participant IQC as IQC 检验
    participant 仓库 as 仓库管理员
    participant BMS as BMS 系统
    participant 财务 as 财务系统
    
    采购员->>MES: 创建采购订单
    MES->>WMS: 同步采购订单 (API)
    WMS->>WMS: 生成 busi_po
    
    仓库->>WMS: 到货登记
    WMS->>IQC: 发送检验通知
    IQC->>WMS: 录入检验结果
    
    alt 检验合格
        仓库->>WMS: 入库确认
        WMS->>WMS: 更新 busi_im.status='YWC'
        WMS->>WMS: 增加 busi_stock 库存
        WMS->>BMS: 触发应付暂估
        BMS->>财务: 生成会计凭证
    else 检验不合格
        IQC->>WMS: 标记不合格
        WMS->>WMS: 冻结库存
        WMS->>采购员：发送退货通知
    end
```

### 3.2 生产领料到成本归集流程

```mermaid
graph TB
    subgraph "MES 系统"
        M1[工单下达] --> M2[配料请求]
        M2 --> M3[完工报工]
        M3 --> M4[成本计算]
    end
    
    subgraph "WMS 系统"
        W1[接收配料请求] --> W2[库存查询]
        W2 --> W3[生成拣货任务]
        W3 --> W4[出库确认]
        W4 --> W5[扣减库存]
    end
    
    subgraph "BMS 系统"
        B1[接收出库数据] --> B2[匹配计费规则]
        B2 --> B3[计算材料成本]
        B3 --> B4[归集到工单]
        B4 --> B5[计入生产成本]
    end
    
    M2 --> W1
    W4 --> B1
    B5 --> M4
    
    style W5 fill:#FF69B4
    style B5 fill:#FFD700
```

### 3.3 销售出库到收款流程

```mermaid
stateDiagram-v2
    [*] --> 销售订单创建
    销售订单创建 --> 信用审核中
    信用审核中 --> 待发货：审核通过
    信用审核中 --> 订单取消：审核拒绝
    
    待发货 --> 配货中：发货通知
    配货中 --> 待出库：配货完成
    待出库 --> 已出库：WMS 出库确认
    
    已出库 --> 开票申请：客户签收
    开票申请 --> 已开票：财务开票
    已开票 --> 应收账款确认
    
    应收账款确认 --> 已收款：客户付款
    已收款 --> [*]
    
    note right of 已出库
        WMS 动作:
        - 生成 busi_om
        - 扣减 busi_stock
        - 推送 BMS 计费
    end note
    
    note right of 应收账款确认
        BMS 动作:
        - 确认销售收入
        - 结转销售成本
        - 生成凭证
    end note
```

---

## 4. 数据流向分析

### 4.1 入库数据流

```mermaid
graph LR
    A[供应商送货] --> B[busi_po<br/>采购订单]
    B --> C[busi_shouhuo<br/>收货记录]
    C --> D{IQC 检验}
    
    D -->|合格 | E[busi_im<br/>入库主表]
    D -->|不合格 | F[busi_defective<br/>不合格品]
    
    E --> G[busi_im_info<br/>入库明细]
    G --> H[busi_stock<br/>库存增加]
    H --> I[bms_cost<br/>应付暂估]
    
    style E fill:#98FB98
    style H fill:#FF69B4
    style I fill:#FFD700
```

### 4.2 出库数据流

```mermaid
graph TB
    A[出库需求] --> B{出库类型}
    
    B -->|销售出库 | C[busi_sale<br/>销售订单]
    B -->|生产领用 | D[busi_day_plan<br/>生产计划]
    B -->|调拨出库 | E[busi_diaobo<br/>调拨单]
    
    C --> F[busi_om<br/>出库主表]
    D --> F
    E --> F
    
    F --> G[busi_om_info<br/>出库明细]
    G --> H[busi_stock<br/>库存扣减]
    H --> I[bms_cost<br/>成本结转]
    
    style F fill:#87CEEB
    style H fill:#FF69B4
    style I fill:#FFD700
```

### 4.3 库存状态流转

```mermaid
stateDiagram-v2
    [*] --> 在库可用：入库确认
    在库可用 --> 已分配：库存分配
    已分配 --> 锁定中：需要质检
    锁定中 --> 在库可用：质检合格
    锁定中 --> 不合格品：质检不合格
    
    在库可用 --> 出库过账：出库确认
    已分配 --> 出库过账：拣货完成
    
    不合格品 --> 退货：退回供应商
    不合格品 --> 报废：报废处理
    不合格品 --> 返修：返工处理
    
    在库可用 --> 盘点差异：盘点发现
    盘点差异 --> 在库可用：调整完成
    
    note right of 在库可用
        状态：正常
        可自由使用
    end note
    
    note right of 已分配
        状态：预占
        等待出库
    end note
    
    note right of 锁定中
        状态：冻结
        禁止移动
    end note
```

---

## 5. 报表维度细化

### 5.1 主料收发存报表（增强版）

#### 5.1.1 报表结构

| 维度分类 | 字段名称 | 数据类型 | 来源表 | 说明 |
|---------|---------|---------|--------|------|
| **基础信息** | 物料件号 | NVARCHAR(50) | base_goods | 物料编码 |
| | 物料名称 | NVARCHAR(200) | base_goods | 物料描述 |
| | 规格型号 | NVARCHAR(100) | base_goods | 规格参数 |
| | 物料组 | NVARCHAR(50) | base_goods | MAIN_MATERIAL 等 |
| | 计量单位 | NVARCHAR(20) | base_goods | PCS/KG/M 等 |
| **供应商维度** | 供应商代码 | NVARCHAR(50) | base_supply | 供应商编码 |
| | 供应商名称 | NVARCHAR(200) | base_supply | 供应商全称 |
| | 供应商地区 | NVARCHAR(100) | base_supply | 省份/城市 |
| | 供应商等级 | NVARCHAR(20) | base_supply | A/B/C 级 |
| **仓库维度** | 仓库编号 | NVARCHAR(50) | conf_wh | 仓库编码 |
| | 仓库名称 | NVARCHAR(200) | conf_wh | 仓库描述 |
| | 库区编号 | NVARCHAR(50) | conf_storage | 库区编码 |
| | 库位编号 | NVARCHAR(50) | busi_stock | 具体库位 |
| **期初数据** | 期初数量 | DECIMAL(18,4) | busi_stock | 月初第一天 |
| | 期初单价 | DECIMAL(18,4) | busi_stock | 加权平均 |
| | 期初金额 | DECIMAL(18,4) | 计算 | 数量×单价 |
| **入库数据** | 入库数量 | DECIMAL(18,4) | busi_im_info | 本月累计 |
| | 入库单价 | DECIMAL(18,4) | busi_im_info | 采购价 |
| | 入库金额 | DECIMAL(18,4) | 计算 | 含税金额 |
| | 入库单数 | INT | busi_im | 单据数量 |
| | 检验合格率 | DECIMAL(5,2) | busi_check | 百分比 |
| **出库数据** | 出库数量 | DECIMAL(18,4) | busi_om_info | 本月累计 |
| | 出库单价 | DECIMAL(18,4) | busi_stock | 移动加权 |
| | 出库金额 | DECIMAL(18,4) | 计算 | 结转成本 |
| | 出库单数 | INT | busi_om | 单据数量 |
| | 其中：生产领用 | DECIMAL(18,4) | busi_om | 按类型统计 |
| | 其中：销售出库 | DECIMAL(18,4) | busi_om | 按类型统计 |
| | 其中：其他出库 | DECIMAL(18,4) | busi_om | 按类型统计 |
| **期末数据** | 期末数量 | DECIMAL(18,4) | busi_stock | 月末最后 |
| | 期末单价 | DECIMAL(18,4) | busi_stock | 最新单价 |
| | 期末金额 | DECIMAL(18,4) | 计算 | 库存金额 |
| | 库龄天数 | INT | 计算 | 最早入库至今 |
| | 周转天数 | DECIMAL(6,2) | 计算 | 存货周转 |
| **质量信息** | 不合格数量 | DECIMAL(18,4) | busi_stock | 冻结库存 |
| | 不合格率 | DECIMAL(5,2) | 计算 | 百分比 |
| | 退货数量 | DECIMAL(18,4) | busi_om | 退回供应商 |
| | 返修数量 | DECIMAL(18,4) | busi_defective | 返工处理 |
| | 报废数量 | DECIMAL(18,4) | busi_defective | 报废损失 |
| **财务信息** | 暂估金额 | DECIMAL(18,4) | bms_cost | 应付暂估 |
| | 已结算金额 | DECIMAL(18,4) | bms_cost | 已开票 |
| | 差异金额 | DECIMAL(18,4) | 计算 | 暂估 -结算 |
| | 跌价准备 | DECIMAL(18,4) | 财务表 | 存货减值 |
| **业务信息** | 关联工单数 | INT | busi_day_plan | 生产领用 |
| | 关联订单数 | INT | busi_sale | 销售出库 |
| | 最后一次入库 | DATETIME | busi_im | 时间戳 |
| | 最后一次出库 | DATETIME | busi_om | 时间戳 |

#### 5.1.2 T-SQL 查询示例（增强版）

```sql
-- =============================================
-- 报表名称：主料收发存平衡表（增强版）
-- 功能描述：包含供应商、仓库、质量、财务等多维度分析
-- 执行说明：支持参数化查询，可按多个维度筛选
-- =============================================
DECLARE @StartDate DATE = '2026-03-01';
DECLARE @EndDate DATE = '2026-03-31';
DECLARE @Warehouse NVARCHAR(50) = NULL;  -- 可选仓库筛选
DECLARE @MaterialGroup NVARCHAR(50) = NULL;  -- 可选物料组筛选

WITH OpeningStock AS (
    -- 期初库存（上月末）
    SELECT 
        bst.goods_no,
        bst.suply_code,
        bst.wh_no,
        bst.storage_code,
        SUM(bst.stock_num) AS opening_qty,
        AVG(ISNULL(bst.avg_price, 0)) AS opening_price,
        SUM(bst.stock_num * ISNULL(bst.avg_price, 0)) AS opening_amount
    FROM busi_stock bst
    WHERE CAST(bst.create_time AS DATE) <= DATEADD(DAY, -1, @StartDate)
    GROUP BY bst.goods_no, bst.suply_code, bst.wh_no, bst.storage_code
),
Incoming AS (
    -- 本期入库（分供应商、仓库）
    SELECT 
        bii.goods_no,
        bi.suply_code,
        bi.wh_no,
        COUNT(DISTINCT bi.im_no) AS im_count,
        SUM(bii.stock_num) AS incoming_qty,
        AVG(ISNULL(bii.buy_price, 0)) AS incoming_price,
        SUM(bii.stock_num * ISNULL(bii.buy_price, 0)) AS incoming_amount,
        SUM(CASE WHEN bc.check_result = 'PASS' THEN bii.stock_num ELSE 0 END) AS pass_qty,
        SUM(CASE WHEN bc.check_result = 'FAIL' THEN bii.stock_num ELSE 0 END) AS fail_qty
    FROM busi_im bi
    INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
    LEFT JOIN busi_check bc ON bi.im_no = bc.im_no
    WHERE CAST(bi.create_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bi.status = 'YWC'
      AND (@Warehouse IS NULL OR bi.wh_no = @Warehouse)
    GROUP BY bii.goods_no, bi.suply_code, bi.wh_no
),
Outgoing AS (
    -- 本期出库（分出库类型、部门）
    SELECT 
        boi.goods_no,
        bo.wh_no,
        bo.need_dept,
        bo.out_type,  -- 出库类型
        COUNT(DISTINCT bo.om_no) AS om_count,
        SUM(boi.stock_num) AS outgoing_qty,
        AVG(ISNULL(boi.price, 0)) AS outgoing_price,
        SUM(boi.stock_num * ISNULL(boi.price, 0)) AS outgoing_amount,
        SUM(CASE WHEN bo.out_type = '生产领用' THEN boi.stock_num ELSE 0 END) AS prod_use_qty,
        SUM(CASE WHEN bo.out_type = '销售出库' THEN boi.stock_num ELSE 0 END) AS sale_out_qty
    FROM busi_om bo
    INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
    WHERE CAST(bo.plan_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bo.status = 'YWC'
      AND (@Warehouse IS NULL OR bo.wh_no = @Warehouse)
    GROUP BY boi.goods_no, bo.wh_no, bo.need_dept, bo.out_type
),
Defective AS (
    -- 不合格品统计
    SELECT 
        goods_no,
        suply_code,
        wh_no,
        SUM(stock_num) AS defective_qty,
        SUM(stock_num * ISNULL(avg_price, 0)) AS defective_amount,
        attr2 AS disposition  -- 处置方式
    FROM busi_stock
    WHERE freeze_status = 'FROZEN' OR use_type = 'DEFECTIVE'
      AND CAST(create_time AS DATE) BETWEEN @StartDate AND @EndDate
    GROUP BY goods_no, suply_code, wh_no, attr2
),
ClosingStock AS (
    -- 期末库存
    SELECT 
        bst.goods_no,
        bst.suply_code,
        bst.wh_no,
        bst.storage_code,
        SUM(bst.stock_num) AS closing_qty,
        AVG(ISNULL(bst.avg_price, 0)) AS closing_price,
        SUM(bst.stock_num * ISNULL(bst.avg_price, 0)) AS closing_amount,
        DATEDIFF(DAY, MIN(bst.create_time), @EndDate) AS max_age_days  -- 最大库龄
    FROM busi_stock bst
    WHERE CAST(bst.create_time AS DATE) <= @EndDate
      AND (@Warehouse IS NULL OR bst.wh_no = @Warehouse)
    GROUP BY bst.goods_no, bst.suply_code, bst.wh_no, bst.storage_code
),
BMSCost AS (
    -- BMS 计费数据
    SELECT 
        bc.goods_no,
        bc.wh_no,
        SUM(ISNULL(bc.amount, 0)) AS cost_amount,
        SUM(CASE WHEN bc.status = 'SETTLED' THEN ISNULL(bc.amount, 0) ELSE 0 END) AS settled_amount,
        SUM(CASE WHEN bc.status = 'PENDING' THEN ISNULL(bc.amount, 0) ELSE 0 END) AS pending_amount
    FROM bms_cost bc
    WHERE CAST(bc.cost_date AS DATE) BETWEEN @StartDate AND @EndDate
    GROUP BY bc.goods_no, bc.wh_no
)
SELECT 
    -- 基础信息
    bg.goods_no AS material_no,
    bg.goods_name AS material_name,
    bg.specification AS spec_model,
    bg.goods_group AS material_group,
    bg.unit AS unit,
    
    -- 供应商信息
    bs.supply_no AS supplier_code,
    bs.supply_zh_name AS supplier_name,
    bs.province AS supplier_province,
    bs.grade AS supplier_grade,
    
    -- 仓库信息
    cw.wh_name AS warehouse_name,
    cs.storage_name AS storage_name,
    os.storage_code AS location_code,
    
    -- 期初数据
    ISNULL(os.opening_qty, 0) AS opening_qty,
    ISNULL(os.opening_price, 0) AS opening_price,
    ISNULL(os.opening_amount, 0) AS opening_amount,
    
    -- 入库数据
    ISNULL(inc.incoming_qty, 0) AS incoming_qty,
    ISNULL(inc.incoming_price, 0) AS incoming_price,
    ISNULL(inc.incoming_amount, 0) AS incoming_amount,
    ISNULL(inc.im_count, 0) AS im_count,
    CASE WHEN ISNULL(inc.incoming_qty, 0) > 0 
         THEN ISNULL(inc.pass_qty, 0) * 100.0 / inc.incoming_qty 
         ELSE 0 END AS pass_rate,
    
    -- 出库数据
    ISNULL(outg.outgoing_qty, 0) AS outgoing_qty,
    ISNULL(outg.outgoing_price, 0) AS outgoing_price,
    ISNULL(outg.outgoing_amount, 0) AS outgoing_amount,
    ISNULL(outg.om_count, 0) AS om_count,
    ISNULL(outg.prod_use_qty, 0) AS prod_use_qty,
    ISNULL(outg.sale_out_qty, 0) AS sale_out_qty,
    
    -- 期末数据
    ISNULL(cs.closing_qty, 0) AS closing_qty,
    ISNULL(cs.closing_price, 0) AS closing_price,
    ISNULL(cs.closing_amount, 0) AS closing_amount,
    ISNULL(cs.max_age_days, 0) AS aging_days,
    
    -- 质量信息
    ISNULL(def.defective_qty, 0) AS defective_qty,
    CASE WHEN ISNULL(inc.incoming_qty, 0) > 0 
         THEN ISNULL(def.defective_qty, 0) * 100.0 / inc.incoming_qty 
         ELSE 0 END AS defective_rate,
    ISNULL(def.disposition, '待处理') AS disposition,
    
    -- 财务信息
    ISNULL(bc.cost_amount, 0) AS total_cost,
    ISNULL(bc.settled_amount, 0) AS settled_amount,
    ISNULL(bc.pending_amount, 0) AS pending_amount,
    ISNULL(os.opening_amount, 0) + ISNULL(inc.incoming_amount, 0) 
        - ISNULL(outg.outgoing_amount, 0) - ISNULL(cs.closing_amount, 0) AS variance,
    
    -- 周转分析
    CASE WHEN ISNULL(outg.outgoing_qty, 0) > 0 
         THEN ISNULL(cs.closing_qty, 0) * 30.0 / outg.outgoing_qty 
         ELSE NULL END AS turnover_days

FROM base_goods bg
LEFT JOIN OpeningStock os ON bg.goods_no = os.goods_no
LEFT JOIN Incoming inc ON bg.goods_no = inc.goods_no AND os.suply_code = inc.suply_code
LEFT JOIN Outgoing outg ON bg.goods_no = outg.goods_no AND os.wh_no = outg.wh_no
LEFT JOIN Defective def ON bg.goods_no = def.goods_no
LEFT JOIN ClosingStock cs ON bg.goods_no = cs.goods_no
LEFT JOIN BMSCost bc ON bg.goods_no = bc.goods_no
LEFT JOIN base_supply bs ON os.suply_code = bs.supply_no
LEFT JOIN conf_wh cw ON os.wh_no = cw.wh_no
LEFT JOIN conf_storage cs ON os.storage_code = cs.storage_code

WHERE (@MaterialGroup IS NULL OR bg.goods_group = @MaterialGroup)
  AND (ISNULL(os.opening_qty, 0) + ISNULL(inc.incoming_qty, 0) 
       + ISNULL(outg.outgoing_qty, 0) + ISNULL(cs.closing_qty, 0)) > 0

ORDER BY bg.goods_no, supplier_name, warehouse_name;
```

### 5.2 辅料费用分摊报表（增强版）

| 维度 | 字段 | 说明 | 数据来源 |
|------|------|------|---------|
| **部门维度** | 部门代码 | 成本中心编码 | sys_depart |
| | 部门名称 | 成本中心名称 | sys_depart |
| | 部门负责人 | 部门主管 | sys_user |
| | 部门类别 | 生产/管理/销售 | sys_depart |
| **物料维度** | 物料分类 | AUXILIARY 等 | base_goods |
| | 领用数量 | 本月累计 | busi_om |
| | 领用金额 | 金额合计 | busi_om |
| **分摊维度** | 分摊比例 | 按人数/产量 | 计算 |
| | 分摊金额 | 实际分摊 | 计算 |
| | 预算金额 | 年初预算 | 预算表 |
| | 差异率 | (实际 - 预算)/预算 | 计算 |

### 5.3 不合格品损失报表（增强版）

| 维度 | 字段 | 数据类型 | 说明 |
|------|------|---------|------|
| **基本信息** | 不合格品编号 | NVARCHAR(50) | 唯一标识 |
| | 发生日期 | DATE | 发现日期 |
| | 发现工序 | NVARCHAR(100) | IQC/IPQC/OQC |
| **物料信息** | 物料件号 | NVARCHAR(50) | 物料编码 |
| | 供应商 | NVARCHAR(200) | 供应商名称 |
| | 批次号 | NVARCHAR(50) | 生产批次 |
| **损失信息** | 不合格数量 | DECIMAL(18,4) | 损失数量 |
| | 单位成本 | DECIMAL(18,4) | 加权平均 |
| | 直接损失 | DECIMAL(18,4) | 物料成本 |
| | 返修工时 | DECIMAL(10,2) | 小时 |
| | 返修成本 | DECIMAL(18,4) | 人工 + 制造费用 |
| | 总损失 | DECIMAL(18,4) | 合计 |
| **原因分析** | 不合格原因 | NVARCHAR(500) | 详细描述 |
| | 根本原因 | NVARCHAR(200) | 5Why 分析 |
| | 责任部门 | NVARCHAR(100) | 责任归属 |
| | 责任供应商 | NVARCHAR(200) | 外部责任 |
| **处置信息** | 处置方式 | NVARCHAR(50) | RETURN/REWORK/SCRAP |
| | 处置日期 | DATE | 完成日期 |
| | 处置状态 | NVARCHAR(20) | PENDING/COMPLETED |
| | 回收金额 | DECIMAL(18,4) | 残值回收 |
| **改进措施** | CAPA 编号 | NVARCHAR(50) | 纠正预防措施 |
| | 完成日期 | DATE | 措施完成 |
| | 效果验证 | NVARCHAR(500) | 验证结果 |

---

## 6. 关键集成点详解

### 6.1 WMS → BMS 计费集成

#### 6.1.1 集成架构图

```mermaid
graph TB
    subgraph "WMS 系统"
        W1[入库单 busi_im] --> W2[事件发布器]
        W3[出库单 busi_om] --> W2
        W2 --> W4[RabbitMQ]
    end
    
    subgraph "消息队列"
        W4 --> M1[cost_calculation_queue]
        M1 --> M2[死信队列 DLX]
    end
    
    subgraph "BMS 系统"
        M1 --> B1[计费监听器]
        B1 --> B2[规则引擎]
        B2 --> B3{规则匹配}
        B3 -->|成功 | B4[生成 bms_cost]
        B3 -->|失败 | B5[重试机制]
        B5 --> B1
        B4 --> B6[财务凭证]
    end
    
    subgraph "监控告警"
        B7[异常监控] --> B8[邮件通知]
        B7 --> B9[企业微信]
    end
    
    B5 --> B7
```

#### 6.1.2 接口定义

**请求参数**（WMS → BMS）:
```json
{
  "source_type": "INBOUND",  // INBOUND/OUTBOUND
  "source_no": "IM202603001",
  "source_date": "2026-03-15 10:30:00",
  "warehouse": "RAW_MAT",
  "supplier": "SUP001",
  "items": [
    {
      "goods_no": "MAT001",
      "goods_name": "原料 A",
      "qty": 100.00,
      "unit": "PCS",
      "buy_price": 10.50,
      "amount": 1050.00,
      "cost_type": "MATERIAL_COST"
    }
  ],
  "extra_params": {
    "im_no": "IM202603001",
    "po_no": "PO202603001",
    "check_result": "PASS"
  }
}
```

**响应格式**（BMS → WMS）:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "cost_no": "COST20260315001",
    "status": "SUCCESS",
    "amount": 1050.00,
    "created_time": "2026-03-15 10:31:00"
  },
  "trace_id": "TRACE-20260315-001"
}
```

### 6.2 MES → WMS 配料集成

#### 6.2.1 时序图

```mermaid
sequenceDiagram
    participant MES as MES 系统
    participant Gateway as API 网关
    participant WMS as WMS 系统
    participant Redis as Redis 缓存
    participant DB as SQL Server
    
    MES->>Gateway: POST /api/wms/prepare-materials
    Note over MES,Gateway: 超时设置：30 秒
    
    Gateway->>WMS: 路由转发
    WMS->>DB: 查询库存 busi_stock
    DB-->>WMS: 返回库存数据
    
    WMS->>Redis: 查询库位映射
    Redis-->>WMS: 返回库位信息
    
    WMS->>WMS: 库存分配逻辑
    alt 库存充足
        WMS->>DB: 锁定库存 UPDATE
        WMS->>DB: 生成拣货任务
        WMS-->>Gateway: 返回成功
        Gateway-->>MES: {code: 200}
    else 库存不足
        WMS-->>Gateway: 返回缺货
        Gateway-->>MES: {code: 400, msg: "库存不足"}
    end
```

#### 6.2.2 数据库事务边界

```sql
-- WMS 侧的配料事务处理
BEGIN TRANSACTION TryPrepareMaterials

BEGIN TRY
    -- 1. 查询并锁定库存（使用 UPDLOCK）
    SELECT 
        id, goods_no, stock_num, storage_code
    FROM busi_stock WITH (UPDLOCK)
    WHERE goods_no = 'MAT001'
      AND wh_no = 'RAW_MAT'
      AND stock_num >= 100
    ORDER BY create_time;
    
    -- 2. 更新库存状态（锁定）
    UPDATE busi_stock
    SET lock_status = 'LOCKED',
        lock_qty = 100,
        update_time = GETDATE()
    WHERE id IN (SELECT id FROM #TempSelectedStock);
    
    -- 3. 生成拣货任务
    INSERT INTO busi_picking_task 
    (task_no, work_order_no, goods_no, qty, status)
    VALUES 
    ('PICK20260315001', 'MO202603001', 'MAT001', 100, 'PENDING');
    
    COMMIT TRANSACTION TryPrepareMaterials;
    
    RETURN 0;  -- 成功
END TRY
BEGIN CATCH
    ROLLBACK TRANSACTION TryPrepareMaterials;
    
    -- 记录错误日志
    INSERT INTO sys_error_log 
    (error_msg, stack_trace, create_time)
    VALUES 
    (ERROR_MESSAGE(), ERROR_LINE(), GETDATE());
    
    RETURN -1;  -- 失败
END CATCH
```

### 6.3 数据一致性保障机制

#### 6.3.1 最终一致性方案

```mermaid
graph TB
    A[业务操作] --> B{本地事务}
    B -->|成功 | C[发布领域事件]
    B -->|失败 | Z[结束]
    
    C --> D[事件总线]
    D --> E[订阅者 1: BMS]
    D --> F[订阅者 2: 财务报表]
    D --> G[订阅者 3: BI 分析]
    
    E --> H{处理成功？}
    H -->|是 | I[确认事件]
    H -->|否 | J[重试队列]
    
    J --> K{重试次数<3?}
    K -->|是 | L[延迟重试]
    K -->|否 | M[死信队列]
    
    L --> E
    M --> N[人工介入]
    
    style H fill:#FFB6C1
    style M fill:#FF69B4
```

#### 6.3.2 对账 SQL

```sql
-- =============================================
-- 报表名称：WMS-BMS 数据一致性对账
-- 功能描述：每日自动对账，识别差异数据
-- 执行频率：每日凌晨 2 点执行
-- =============================================
DECLARE @CheckDate DATE = CAST(GETDATE() AS DATE) - 1;

WITH WMS_Inbound AS (
    -- WMS 入库汇总
    SELECT 
        bi.im_no,
        bii.goods_no,
        bi.suply_code,
        bi.wh_no,
        SUM(bii.stock_num) AS wms_qty,
        SUM(bii.stock_num * ISNULL(bii.buy_price, 0)) AS wms_amount
    FROM busi_im bi
    INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
    WHERE CAST(bi.create_time AS DATE) = @CheckDate
      AND bi.status = 'YWC'
    GROUP BY bi.im_no, bii.goods_no, bi.suply_code, bi.wh_no
),
BMS_Cost AS (
    -- BMS 成本汇总
    SELECT 
        bc.source_no,
        bc.goods_no,
        bc.supplier_code,
        bc.wh_no,
        SUM(bc.qty) AS bms_qty,
        SUM(bc.amount) AS bms_amount
    FROM bms_cost bc
    WHERE CAST(bc.cost_date AS DATE) = @CheckDate
      AND bc.cost_type = 'MATERIAL_IN'
      AND bc.source_type = 'INBOUND'
    GROUP BY bc.source_no, bc.goods_no, bc.supplier_code, bc.wh_no
)
SELECT 
    COALESCE(w.im_no, b.source_no) AS document_no,
    COALESCE(w.goods_no, b.goods_no) AS goods_no,
    ISNULL(w.wms_qty, 0) AS wms_qty,
    ISNULL(b.bms_qty, 0) AS bms_qty,
    ISNULL(w.wms_qty, 0) - ISNULL(b.bms_qty, 0) AS qty_variance,
    ISNULL(w.wms_amount, 0) AS wms_amount,
    ISNULL(b.bms_amount, 0) AS bms_amount,
    ISNULL(w.wms_amount, 0) - ISNULL(b.bms_amount, 0) AS amount_variance,
    CASE 
        WHEN ABS(ISNULL(w.wms_qty, 0) - ISNULL(b.bms_qty, 0)) > 0.01 
             OR ABS(ISNULL(w.wms_amount, 0) - ISNULL(b.bms_amount, 0)) > 0.01
        THEN 'DIFFERENCE'
        ELSE 'MATCHED'
    END AS check_status,
    GETDATE() AS check_time
FROM WMS_Inbound w
FULL OUTER JOIN BMS_Cost b 
    ON w.im_no = b.source_no 
    AND w.goods_no = b.goods_no
WHERE ABS(ISNULL(w.wms_qty, 0) - ISNULL(b.bms_qty, 0)) > 0.01
   OR ABS(ISNULL(w.wms_amount, 0) - ISNULL(b.bms_amount, 0)) > 0.01
   OR w.im_no IS NULL
   OR b.source_no IS NULL
ORDER BY qty_variance DESC, amount_variance DESC;
```

---

## 附录：实施检查清单

### A. 数据初始化检查

- [ ] 基础数据完整性验证（物料、供应商、仓库）
- [ ] 物料组分类正确性检查
- [ ] 仓库库位映射关系确认
- [ ] BMS 计费规则配置
- [ ] 用户权限角色分配

### B. 接口联调测试

- [ ] WMS 入库→BMS 计费接口测试
- [ ] MES 配料→WMS 出库接口测试
- [ ] PDA 扫码入库压力测试
- [ ] 异常场景容错测试
- [ ] 性能测试（并发 100+ TPS）

### C. 报表验证

- [ ] 收发存报表数据准确性验证
- [ ] 不合格品报表完整性检查
- [ ] 费用分摊报表合理性确认
- [ ] 趋势分析图表正确性验证
- [ ] Excel 导出功能测试

---

**文档结束**
