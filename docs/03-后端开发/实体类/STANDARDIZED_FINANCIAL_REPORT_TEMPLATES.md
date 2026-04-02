# JIXIWMS 标准化财务报表模板规范

**文档版本**: V2.0  
**创建日期**: 2026-03-29  
**更新日期**: 2026-03-29  
**适用系统**: JIXIWMS 智能制造平台  
**数据库版本**: SQL Server 2016+  
**编制部门**: 信息技术部 + 财务部  

---

## 📋 文档目录

1. [报表体系总览](#1-报表体系总览)
2. [RPT-001 主料收发存平衡表](#2-rpt-001-主料收发存平衡表)
3. [RPT-002 辅料费用分摊表](#3-rpt-002-辅料费用分摊表)
4. [RPT-003 不合格品损失统计表](#4-rpt-003-不合格品损失统计表)
5. [RPT-004 其他成本项明细表](#5-rpt-004-其他成本项明细表)
6. [RPT-005 库存资金占用分析表](#6-rpt-005-库存资金占用分析表)
7. [RPT-006 供应商应付暂估表](#7-rpt-006-供应商应付暂估表)
8. [RPT-007 全链路成本核算汇总总表](#8-rpt-007-全链路成本核算汇总总表) **新增**
9. [数据库视图定义](#9-数据库视图定义)
10. [示例数据](#10-示例数据)

---

## 1. 报表体系总览

### 1.1 报表分类

| 报表编号 | 报表名称 | 报表类型 | 编制频率 | 责任部门 |
|---------|---------|---------|---------|---------||
| RPT-001 | 主料收发存平衡表 | 成本核算 | 月度 | 财务部 |
| RPT-002 | 辅料费用分摊表 | 费用分摊 | 月度 | 财务部 |
| RPT-003 | 不合格品损失统计表 | 质量成本 | 月度 | 质量部 |
| RPT-004 | 其他成本项明细表 | 综合成本 | 月度 | 财务部 |
| RPT-005 | 库存资金占用分析表 | 资金管理 | 月度 | 财务部 |
| RPT-006 | 供应商应付暂估表 | 应付管理 | 月度 | 财务部 |
| **RPT-007** | **全链路成本核算汇总总表** | **综合成本分析** | **月度/季度** | **财务部 + IT 部** |

### 1.2 数据层级关系

```
报表数据
├── 基础信息层（物料、供应商、仓库）
├── 业务数据层（入库、出库、库存）
├── 财务数据层（单价、金额、成本）
└── 分析指标层（周转率、合格率、差异率）
```

### 1.3 全链路成本核算框架

```
采购 → 入库 → 生产领料 → BOM 消耗 → 成品入库 → 销售出库 → 售后换货
  ↓       ↓         ↓           ↓           ↓           ↓          ↓
采购成本  入库成本  材料成本    工料费      制造成本    销售成本   售后成本
  ↓       ↓         ↓           ↓           ↓           ↓          ↓
暂估应付  库存商品  生产成本    人工费用    库存商品    主营业务   销售费用
```

**核心集成点**：
- WMS → BMS：出入库数据触发计费
- MES → WMS：工单领料请求
- BMS → 财务：成本归集与分摊

---

## 2. RPT-001 主料收发存平衡表

### 2.1 报表基本信息

- **报表用途**: 反映主料月度收入、发出、结存情况
- **编制时间**: 次月 3 日前
- **数据来源**: WMS 出入库数据 + BMS 成本数据
- **核算方法**: 移动加权平均法

### 2.2 字段详细定义

| 序号 | 字段名称 | 英文名称 | 数据类型 | 长度/精度 | 来源表 | 字段含义 | 计算逻辑/公式 | 备注 |
|------|---------|---------|---------|----------|--------|---------|--------------|------|
| **第一部分：基础信息** |
| 1 | 行号 | ROW_NO | INT | 10 | 生成 | 报表行序号 | 自动递增 | 主键 |
| 2 | 物料件号 | MATERIAL_NO | NVARCHAR | 50 | base_goods | 物料编码 | base_goods.goods_no | 索引字段 |
| 3 | 物料名称 | MATERIAL_NAME | NVARCHAR | 200 | base_goods | 物料描述 | base_goods.goods_name | - |
| 4 | 规格型号 | SPECIFICATION | NVARCHAR | 100 | base_goods | 规格参数 | base_goods.specification | 可选 |
| 5 | 物料组 | MATERIAL_GROUP | NVARCHAR | 50 | base_goods | 物料分类 | base_goods.goods_group | MAIN_MATERIAL |
| 6 | 计量单位 | UNIT | NVARCHAR | 20 | base_goods | 基本单位 | base_goods.unit | PCS/KG/M |
| 7 | 供应商代码 | SUPPLIER_CODE | NVARCHAR | 50 | base_supply | 供应商编码 | base_supply.supply_no | 可选 |
| 8 | 供应商名称 | SUPPLIER_NAME | NVARCHAR | 200 | base_supply | 供应商全称 | base_supply.supply_zh_name | 可选 |
| 9 | 仓库编号 | WAREHOUSE_NO | NVARCHAR | 50 | conf_wh | 仓库编码 | conf_wh.wh_no | RAW_MAT 等 |
| 10 | 仓库名称 | WAREHOUSE_NAME | NVARCHAR | 200 | conf_wh | 仓库描述 | conf_wh.wh_name | - |
| 11 | 库位编号 | LOCATION_CODE | NVARCHAR | 50 | busi_stock | 存储库位 | busi_stock.storage_code | 可选 |
| **第二部分：期初数据** |
| 12 | 期初数量 | OPENING_QTY | DECIMAL | (18,4) | busi_stock | 月初库存数 | SUM(上月末 stock_num) | 上期结转 |
| 13 | 期初单价 | OPENING_PRICE | DECIMAL | (18,4) | busi_stock | 加权平均单价 | AVG(stock_num * avg_price) / SUM(stock_num) | 保留 4 位小数 |
| 14 | 期初金额 | OPENING_AMOUNT | DECIMAL | (18,2) | 计算 | 期初价值 | 期初数量 × 期初单价 | 四舍五入到分 |
| **第三部分：本期入库** |
| 15 | 入库数量 | INCOMING_QTY | DECIMAL | (18,4) | busi_im_info | 本月累计入库 | SUM(bii.stock_num) | 期间：本月 1 日 - 月末 |
| 16 | 入库单价 | INCOMING_PRICE | DECIMAL | (18,4) | busi_im_info | 采购单价 | SUM(bii.stock_num * bii.buy_price) / SUM(bii.stock_num) | 加权平均 |
| 17 | 入库金额 | INCOMING_AMOUNT | DECIMAL | (18,2) | 计算 | 入库价值 | Σ(数量×含税单价) | 含采购税 |
| 18 | 入库单数 | INCOMING_COUNT | INT | 10 | busi_im | 单据数量 | COUNT(DISTINCT bi.im_no) | 统计单数 |
| 19 | 检验合格数量 | PASS_QTY | DECIMAL | (18,4) | busi_check | 合格品数量 | SUM(CASE WHEN check_result='PASS' THEN stock_num ELSE 0 END) | IQC 检验 |
| 20 | 检验不合格数量 | FAIL_QTY | DECIMAL | (18,4) | busi_check | 不合格品数量 | SUM(CASE WHEN check_result='FAIL' THEN stock_num ELSE 0 END) | - |
| 21 | 合格率 | PASS_RATE | DECIMAL | (5,2) | 计算 | 质量指标 | 合格数量 ÷ 入库数量 × 100% | 百分比，保留 2 位 |
| **第四部分：本期出库** |
| 22 | 出库数量 | OUTGOING_QTY | DECIMAL | (18,4) | busi_om_info | 本月累计出库 | SUM(boi.stock_num) | 期间：本月 1 日 - 月末 |
| 23 | 出库单价 | OUTGOING_PRICE | DECIMAL | (18,4) | busi_stock | 移动加权单价 | 按出库时点库存单价 | 先进先出 |
| 24 | 出库金额 | OUTGOING_AMOUNT | DECIMAL | (18,2) | 计算 | 结转成本 | 出库数量 × 出库单价 | 计入生产成本 |
| 25 | 出库单数 | OUTGOING_COUNT | INT | 10 | busi_om | 单据数量 | COUNT(DISTINCT bo.om_no) | - |
| 26 | 生产领用数量 | PROD_USE_QTY | DECIMAL | (18,4) | busi_om | 生产消耗 | SUM(CASE WHEN out_type='生产领用' THEN stock_num ELSE 0 END) | 按类型统计 |
| 27 | 销售出库数量 | SALE_OUT_QTY | DECIMAL | (18,4) | busi_om | 销售发出 | SUM(CASE WHEN out_type='销售出库' THEN stock_num ELSE 0 END) | - |
| 28 | 其他出库数量 | OTHER_OUT_QTY | DECIMAL | (18,4) | busi_om | 其他发出 | SUM(CASE WHEN out_type='其他' THEN stock_num ELSE 0 END) | 调拨/报废等 |
| 29 | 需求部门 | NEED_DEPT | NVARCHAR | 100 | sys_depart | 领用部门 | bo.need_dept | 成本中心 |
| **第五部分：期末数据** |
| 30 | 期末数量 | CLOSING_QTY | DECIMAL | (18,4) | busi_stock | 月末库存数 | SUM(月末 last_day stock_num) | 平衡公式验证 |
| 31 | 期末单价 | CLOSING_PRICE | DECIMAL | (18,4) | busi_stock | 最新单价 | 最后一次入库单价 | 时点数据 |
| 32 | 期末金额 | CLOSING_AMOUNT | DECIMAL | (18,2) | 计算 | 期末价值 | 期末数量 × 期末单价 | 资产负债表 |
| 33 | 最大库龄天数 | MAX_AGING_DAYS | INT | 10 | 计算 | 最早入库至今 | DATEDIFF(DAY, MIN(create_time), 月末) | 天 |
| 34 | 周转天数 | TURNOVER_DAYS | DECIMAL | (6,2) | 计算 | 存货周转效率 | 期末数量 × 30 ÷ 出库数量 | 保留 2 位小数 |
| **第六部分：质量信息** |
| 35 | 不合格品数量 | DEFECTIVE_QTY | DECIMAL | (18,4) | busi_stock | 冻结库存 | SUM(CASE WHEN freeze_status='FROZEN' THEN stock_num ELSE 0 END) | 当前状态 |
| 36 | 不合格品金额 | DEFECTIVE_AMOUNT | DECIMAL | (18,2) | 计算 | 损失金额 | 不合格数量 × 期末单价 | 潜在损失 |
| 37 | 退货数量 | RETURN_QTY | DECIMAL | (18,4) | busi_om | 退回供应商 | SUM(attr2 LIKE '%RETURN%' ? stock_num : 0) | 处置方式 |
| 38 | 返修数量 | REWORK_QTY | DECIMAL | (18,4) | busi_defective | 返工处理 | SUM(CASE WHEN disposition='REWORK' THEN qty ELSE 0 END) | - |
| 39 | 报废数量 | SCRAP_QTY | DECIMAL | (18,4) | busi_defective | 报废损失 | SUM(CASE WHEN disposition='SCRAP' THEN qty ELSE 0 END) | 净损失 |
| 40 | 不合格率 | DEFECTIVE_RATE | DECIMAL | (5,2) | 计算 | 质量指标 | 不合格数量 ÷ 入库数量 × 100% | 百分比 |
| **第七部分：财务信息** |
| 41 | 暂估金额 | ESTIMATED_AMOUNT | DECIMAL | (18,2) | bms_cost | 应付暂估 | SUM(CASE WHEN status='PENDING' THEN amount ELSE 0 END) | 未结算 |
| 42 | 已结算金额 | SETTLED_AMOUNT | DECIMAL | (18,2) | bms_cost | 已开票金额 | SUM(CASE WHEN status='SETTLED' THEN amount ELSE 0 END) | 已付款 |
| 43 | 差异金额 | VARIANCE_AMOUNT | DECIMAL | (18,2) | 计算 | 暂估差异 | 暂估金额 - 已结算金额 | 正数=少计 |
| 44 | 跌价准备 | PROVISION_AMOUNT | DECIMAL | (18,2) | 财务表 | 存货减值 | 成本与可变现净值孰低 | 会计估计 |
| 45 | 收发存差异 | BALANCE_VARIANCE | DECIMAL | (18,2) | 计算 | 平衡验证 | 期初 + 入库 - 出库 - 期末 | 应为 0 |
| **第八部分：业务信息** |
| 46 | 关联工单数 | RELATED_WORK_ORDER | INT | 10 | busi_day_plan | 生产领用工单 | COUNT(DISTINCT plan_id) | 追溯性 |
| 47 | 关联订单数 | RELATED_SALES_ORDER | INT | 10 | busi_sale | 销售出库订单 | COUNT(DISTINCT sale_no) | - |
| 48 | 最后一次入库日期 | LAST_IN_DATE | DATETIME | - | busi_im | 最近入库时间 | MAX(bi.create_time) | 时点 |
| 49 | 最后一次出库日期 | LAST_OUT_DATE | DATETIME | - | busi_om | 最近出库时间 | MAX(bo.plan_time) | - |
| 50 | 报表月份 | REPORT_MONTH | NVARCHAR | 7 | 参数 | 会计期间 | FORMAT(GETDATE(), 'yyyy-MM') | 筛选条件 |

### 2.3 计算逻辑关系图

```
平衡公式：
期初数量 + 入库数量 - 出库数量 = 期末数量 ✓

金额平衡：
期初金额 + 入库金额 - 出库金额 = 期末金额 ± 差异

质量指标：
合格率 = 合格数量 ÷ 入库数量 × 100%
不合格率 = 不合格数量 ÷ 入库数量 × 100%

财务指标：
周转天数 = 期末数量 × 30 ÷ 出库数量
```

### 2.4 聚合规则

| 字段 | 聚合函数 | 分组依据 | 说明 |
|------|---------|---------|------|
| 数量类字段 | SUM | goods_no, suply_code, wh_no | 按物料、供应商、仓库汇总 |
| 金额类字段 | SUM | 同上 | 保持与数量一致 |
| 单价类字段 | AVG (加权) | 同上 | 加权平均计算 |
| 计数类字段 | COUNT DISTINCT | im_no, om_no | 去重计数 |
| 日期类字段 | MAX/MIN | - | 最晚/最早日期 |

### 2.5 特殊处理逻辑

#### 空值处理
```sql
-- 所有数量、金额字段使用 ISNULL 处理
ISNULL(SUM(stock_num), 0) AS total_qty

-- 单价字段处理（避免除零错误）
CASE 
    WHEN SUM(stock_num) = 0 THEN 0 
    ELSE SUM(amount) / SUM(stock_num) 
END AS avg_price
```

#### 四舍五入规则
```sql
-- 金额类：四舍五入到分（2 位小数）
ROUND(amount, 2) AS rounded_amount

-- 单价类：保留 4 位小数
ROUND(price, 4) AS unit_price

-- 百分比类：保留 2 位小数
ROUND(rate * 100, 2) AS percentage
```

#### 负数处理
```sql
-- 出库数量在计算时使用负数
CASE 
    WHEN out_type IN ('生产领用', '销售出库') THEN -1 * stock_num
    ELSE stock_num
END AS signed_qty
```

---

## 3. RPT-002 辅料费用分摊表

### 3.1 报表基本信息

- **报表用途**: 统计辅料领用并按部门分摊费用
- **编制时间**: 次月 3 日前
- **数据来源**: WMS 出库数据 + 基础数据

### 3.2 字段详细定义

| 序号 | 字段名称 | 英文名称 | 数据类型 | 长度/精度 | 来源表 | 字段含义 | 计算逻辑/公式 | 备注 |
|------|---------|---------|---------|----------|--------|---------|--------------|------|
| 1 | 部门代码 | DEPT_CODE | NVARCHAR | 50 | sys_depart | 成本中心编码 | sys_depart.id | 主键 |
| 2 | 部门名称 | DEPT_NAME | NVARCHAR | 200 | sys_depart | 部门全称 | sys_depart.dept_name | - |
| 3 | 部门负责人 | DEPT_MANAGER | NVARCHAR | 50 | sys_user | 部门主管 | sys_user.username | 可选 |
| 4 | 部门类别 | DEPT_TYPE | NVARCHAR | 50 | sys_depart | 生产/管理/销售 | sys_depart.type | 分类字段 |
| 5 | 物料代码 | MATERIAL_CODE | NVARCHAR | 50 | base_goods | 辅料编码 | base_goods.goods_no | - |
| 6 | 物料名称 | MATERIAL_NAME | NVARCHAR | 200 | base_goods | 辅料描述 | base_goods.goods_name | - |
| 7 | 物料分类 | MATERIAL_CATEGORY | NVARCHAR | 50 | base_goods | AUXILIARY 等 | base_goods.goods_group | 筛选条件 |
| 8 | 领用数量 | USE_QTY | DECIMAL | (18,4) | busi_om_info | 本月领用数 | SUM(boi.stock_num) | 期间：本月 |
| 9 | 领用单价 | USE_PRICE | DECIMAL | (18,4) | busi_om_info | 出库单价 | AVG(boi.price) | 加权平均 |
| 10 | 领用金额 | USE_AMOUNT | DECIMAL | (18,2) | 计算 | 领用价值 | 数量 × 单价 | - |
| 11 | 预算金额 | BUDGET_AMOUNT | DECIMAL | (18,2) | 预算表 | 年初预算 | budget_table.amount | 对照值 |
| 12 | 分摊比例 | ALLOCATION_RATIO | DECIMAL | (5,4) | 计算 | 分摊权重 | 部门人数÷总人数 | 保留 4 位 |
| 13 | 分摊金额 | ALLOCATED_AMOUNT | DECIMAL | (18,2) | 计算 | 实际分摊 | 总金额 × 分摊比例 | - |
| 14 | 差异额 | VARIANCE_AMOUNT | DECIMAL | (18,2) | 计算 | 预实差异 | 实际 - 预算 | 正数=超支 |
| 15 | 差异率 | VARIANCE_RATE | DECIMAL | (5,2) | 计算 | 差异百分比 | 差异额 ÷ 预算 × 100% | 百分比 |

---

## 4. RPT-003 不合格品损失统计表

### 4.1 报表基本信息

- **报表用途**: 统计不合格品数量和损失金额
- **编制时间**: 次月 5 日前
- **数据来源**: WMS 库存 + 质量检验 + BMS 成本

### 4.2 字段详细定义

| 序号 | 字段名称 | 英文名称 | 数据类型 | 长度/精度 | 来源表 | 字段含义 | 计算逻辑/公式 | 备注 |
|------|---------|---------|---------|----------|--------|---------|--------------|------|
| 1 | 不合格品编号 | DEFECTIVE_NO | NVARCHAR | 50 | busi_defective | 唯一标识 | busi_defective.defective_no | 主键 |
| 2 | 发生日期 | OCCUR_DATE | DATE | - | busi_defective | 发现日期 | CAST(create_time AS DATE) | - |
| 3 | 发现工序 | FIND_PROCESS | NVARCHAR | 100 | busi_check | 检验工序 | check_process | IQC/IPQC/OQC |
| 4 | 物料代码 | MATERIAL_CODE | NVARCHAR | 50 | base_goods | 物料编码 | base_goods.goods_no | - |
| 5 | 供应商 | SUPPLIER_NAME | NVARCHAR | 200 | base_supply | 供应商名称 | base_supply.supply_zh_name | - |
| 6 | 批次号 | BATCH_NO | NVARCHAR | 50 | busi_stock | 生产批次 | busi_stock.batch_no | 追溯 |
| 7 | 不合格数量 | DEFECTIVE_QTY | DECIMAL | (18,4) | busi_defective | 损失数量 | SUM(qty) | - |
| 8 | 单位成本 | UNIT_COST | DECIMAL | (18,4) | busi_stock | 加权平均 | AVG(avg_price) | - |
| 9 | 直接损失 | DIRECT_LOSS | DECIMAL | (18,2) | 计算 | 物料成本 | 数量 × 单位成本 | - |
| 10 | 返修工时 | REWORK_HOURS | DECIMAL | (10,2) | busi_defective | 返工时间 | SUM(rework_hour) | 小时 |
| 11 | 返修成本 | REWORK_COST | DECIMAL | (18,2) | 计算 | 返工费用 | 工时 × 工时费率 | 人工 + 制造 |
| 12 | 总损失 | TOTAL_LOSS | DECIMAL | (18,2) | 计算 | 损失合计 | 直接损失 + 返修成本 | - |
| 13 | 不合格原因 | DEFECTIVE_REASON | NVARCHAR | 500 | busi_defective | 详细描述 | defective_reason | 文本 |
| 14 | 根本原因 | ROOT_CAUSE | NVARCHAR | 200 | busi_defective | 5Why 分析 | root_cause | 深度分析 |
| 15 | 责任部门 | RESPONSIBLE_DEPT | NVARCHAR | 100 | busi_defective | 责任归属 | respons_dept | - |
| 16 | 处置方式 | DISPOSITION | NVARCHAR | 50 | busi_defective | RETURN/REWORK/SCRAP | disposition | 枚举值 |
| 17 | 处置状态 | DISPOSITION_STATUS | NVARCHAR | 20 | busi_defective | PENDING/COMPLETED | status | - |
| 18 | 回收金额 | RECOVERY_AMOUNT | DECIMAL | (18,2) | busi_defective | 残值回收 | recovery_value | 正数冲减损失 |
| 19 | 净损失 | NET_LOSS | DECIMAL | (18,2) | 计算 | 实际损失 | 总损失 - 回收金额 | - |
| 20 | CAPA 编号 | CAPA_NO | NVARCHAR | 50 | busi_defective | 纠正预防措施 | capa_no | 质量改进 |

---

## 5. RPT-004 其他成本项明细表

### 5.1 报表基本信息

- **报表用途**: 统计运输费、维修费等其他成本
- **编制时间**: 次月 5 日前
- **数据来源**: BMS 计费 + 手工录入

### 5.2 字段详细定义

| 序号 | 字段名称 | 英文名称 | 数据类型 | 长度/精度 | 来源表 | 字段含义 | 计算逻辑/公式 | 备注 |
|------|---------|---------|---------|----------|--------|---------|--------------|------|
| 1 | 费用编号 | COST_NO | NVARCHAR | 50 | bms_cost | 唯一标识 | bms_cost.cost_no | 主键 |
| 2 | 费用类型 | COST_TYPE | NVARCHAR | 50 | bms_cost_type | 运输/维修/盘点 | bms_cost.cost_type | TRANSPORT 等 |
| 3 | 费用名称 | COST_NAME | NVARCHAR | 200 | bms_cost | 费用描述 | bms_cost.cost_name | - |
| 4 | 发生日期 | COST_DATE | DATE | - | bms_cost | 费用日期 | CAST(cost_date AS DATE) | - |
| 5 | 责任部门 | RESPONSIBLE_DEPT | NVARCHAR | 100 | bms_cost | 费用承担部门 | bms_cost.dept_code | 成本中心 |
| 6 | 关联单号 | RELATED_NO | NVARCHAR | 100 | bms_cost_source | 业务单据号 | cost_so_no | 追溯 |
| 7 | 费用金额 | COST_AMOUNT | DECIMAL | (18,2) | bms_cost | 金额合计 | SUM(amount) | - |
| 8 | 税额 | TAX_AMOUNT | DECIMAL | (18,2) | bms_cost | 增值税 | amount × 税率 | 13%/6% |
| 9 | 不含税金额 | AMOUNT_WITHOUT_TAX | DECIMAL | (18,2) | 计算 | 净额 | 费用金额 ÷ (1+ 税率) | - |
| 10 | 结算状态 | SETTLEMENT_STATUS | NVARCHAR | 20 | bms_cost | PENDING/PAID | bms_cost.status | - |
| 11 | 备注 | REMARK | NVARCHAR | 500 | bms_cost | 补充说明 | bms_cost.remark | 可选 |

---

## 6. RPT-005 库存资金占用分析表

### 6.1 字段详细定义

| 序号 | 字段名称 | 英文名称 | 数据类型 | 长度/精度 | 来源表 | 计算逻辑 |
|------|---------|---------|---------|----------|--------|---------|
| 1 | 物料类别 | MATERIAL_CATEGORY | NVARCHAR | 50 | base_goods | goods_group |
| 2 | 库存数量 | STOCK_QTY | DECIMAL | (18,4) | busi_stock | SUM(stock_num) |
| 3 | 库存金额 | STOCK_AMOUNT | DECIMAL | (18,2) | 计算 | Σ(数量×单价) |
| 4 | 可用数量 | AVAILABLE_QTY | DECIMAL | (18,4) | busi_stock | SUM(CASE WHEN lock_status='FREE' THEN stock_num ELSE 0 END) |
| 5 | 可用金额 | AVAILABLE_AMOUNT | DECIMAL | (18,2) | 计算 | 可用数量 × 单价 |
| 6 | 锁定数量 | LOCKED_QTY | DECIMAL | (18,4) | busi_stock | SUM(CASE WHEN lock_status='LOCKED' THEN stock_num ELSE 0 END) |
| 7 | 冻结数量 | FROZEN_QTY | DECIMAL | (18,4) | busi_stock | SUM(CASE WHEN freeze_status='FROZEN' THEN stock_num ELSE 0 END) |
| 8 | 库龄 0-30 天 | AGING_0_30 | DECIMAL | (18,4) | 计算 | DATEDIFF ≤ 30 |
| 9 | 库龄 31-90 天 | AGING_31_90 | DECIMAL | (18,4) | 计算 | 30 < DATEDIFF ≤ 90 |
| 10 | 库龄 90 天以上 | AGING_90_PLUS | DECIMAL | (18,4) | 计算 | DATEDIFF > 90 |
| 11 | 周转率 | TURNOVER_RATIO | DECIMAL | (6,2) | 计算 | 销售成本 ÷ 平均库存 |
| 12 | 呆滞金额 | OBSOLETE_AMOUNT | DECIMAL | (18,2) | 计算 | 库龄>180 天金额 |

---

## 7. RPT-006 供应商应付暂估表

### 7.1 字段详细定义

| 序号 | 字段名称 | 英文名称 | 数据类型 | 长度/精度 | 来源表 | 计算逻辑 |
|------|---------|---------|---------|----------|--------|---------|
| 1 | 供应商代码 | SUPPLIER_CODE | NVARCHAR | 50 | base_supply | supply_no |
| 2 | 暂估总额 | TOTAL_ESTIMATED | DECIMAL | (18,2) | bms_cost | SUM(amount) WHERE status='PENDING' |
| 3 | 已结算额 | TOTAL_SETTLED | DECIMAL | (18,2) | bms_cost | SUM(amount) WHERE status='SETTLED' |
| 4 | 暂估差异 | ESTIMATED_VARIANCE | DECIMAL | (18,2) | 计算 | 暂估 - 结算 |
| 5 | 暂估账龄 0-30 天 | AGING_0_30 | DECIMAL | (18,2) | 计算 | DATEDIFF ≤ 30 |
| 6 | 暂估账龄 31-60 天 | AGING_31_60 | DECIMAL | (18,2) | 计算 | 30 < DATEDIFF ≤ 60 |
| 7 | 暂估账龄 60 天以上 | AGING_60_PLUS | DECIMAL | (18,2) | 计算 | DATEDIFF > 60 |

---

## 8. RPT-007 全链路成本核算汇总总表

### 8.1 报表基本信息

- **报表用途**: 端到端成本综合分析，覆盖从采购到售后的全价值链
- **编制时间**: 次月 5 日前（月度）、次季 10 日前（季度）
- **数据来源**: WMS + MES + BMS + 财务系统
- **核算方法**: 移动加权平均法 + 作业成本法
- **报表级别**: 公司级管理报表
- **使用对象**: CFO、财务总监、生产总监、供应链总监

### 8.2 字段详细定义（共 72 个字段）

| 序号 | 维度分类 | 字段名称 | 英文名称 | 数据类型 | 长度/精度 | 来源表 | 计算逻辑/公式 | 备注 |
|------|---------|---------|---------|---------|----------|--------|--------------|------|
| **第一部分：基础信息（8 个字段）** |
| 1 | 基础信息 | 行号 | ROW_NO | INT | 10 | 生成 | 自动递增 ROW_NUMBER() OVER (ORDER BY ...) | 主键 |
| 2 | 基础信息 | 物料件号 | MATERIAL_NO | NVARCHAR | 50 | base_goods | base_goods.goods_no | 索引 |
| 3 | 基础信息 | 物料名称 | MATERIAL_NAME | NVARCHAR | 200 | base_goods | base_goods.goods_name | - |
| 4 | 基础信息 | 规格型号 | SPECIFICATION | NVARCHAR | 100 | base_goods | base_goods.specification | 可选 |
| 5 | 基础信息 | 物料组 | MATERIAL_GROUP | NVARCHAR | 50 | base_goods | base_goods.goods_group | MAIN_MATERIAL/AUXILIARY |
| 6 | 基础信息 | 计量单位 | UNIT | NVARCHAR | 20 | base_goods | base_goods.unit | PCS/KG/M |
| 7 | 基础信息 | BOM 编号 | BOM_NO | NVARCHAR | 50 | base_bom | base_bom.bom_no | 关联 BOM |
| 8 | 基础信息 | 报表期间 | REPORT_PERIOD | NVARCHAR | 7 | 参数 | FORMAT(@EndDate, 'yyyy-MM') | 会计期间 |
| **第二部分：采购成本（8 个字段）** |
| 9 | 采购成本 | 采购订单号 | PURCHASE_ORDER_NO | NVARCHAR | 50 | busi_po | busi_po.po_no | 主键 |
| 10 | 采购成本 | 供应商代码 | SUPPLIER_CODE | NVARCHAR | 50 | base_supply | base_supply.supply_no | - |
| 11 | 采购成本 | 采购订单数量 | PO_QTY | DECIMAL | (18,4) | busi_po_info | SUM(bpi.qty) | 订单总量 |
| 12 | 采购成本 | 采购单价 | PO_UNIT_PRICE | DECIMAL | (18,4) | busi_po_info | AVG(bpi.buy_price) | 含税价 |
| 13 | 采购成本 | 采购订单金额 | PO_AMOUNT | DECIMAL | (18,2) | 计算 | Σ(数量×含税单价) | 订单总额 |
| 14 | 采购成本 | 暂估入库金额 | ESTIMATED_INBOUND | DECIMAL | (18,2) | bms_cost | SUM(CASE WHEN status='PENDING' THEN amount ELSE 0 END) | 未结算 |
| 15 | 采购成本 | 发票结算金额 | INVOICE_SETTLED | DECIMAL | (18,2) | bms_cost | SUM(CASE WHEN status='SETTLED' THEN amount ELSE 0 END) | 已开票 |
| 16 | 采购成本 | 暂估差异 | ESTIMATED_VARIANCE | DECIMAL | (18,2) | 计算 | 暂估入库 - 发票结算 | 正数=少计 |
| **第三部分：入库成本（8 个字段）** |
| 17 | 入库成本 | 入库单号 | INBOUND_NO | NVARCHAR | 50 | busi_im | busi_im.im_no | - |
| 18 | 入库成本 | 实际入库数量 | ACTUAL_IN_QTY | DECIMAL | (18,4) | busi_im_info | SUM(bii.stock_num) | 实收数量 |
| 19 | 入库成本 | 入库单价 | INBOUND_UNIT_PRICE | DECIMAL | (18,4) | busi_im_info | AVG(bii.buy_price) | 移动加权 |
| 20 | 入库成本 | 入库总金额 | INBOUND_AMOUNT | DECIMAL | (18,2) | 计算 | Σ(实收数量×单价) | 入库价值 |
| 21 | 入库成本 | 检验合格数量 | PASS_QTY | DECIMAL | (18,4) | busi_check | SUM(CASE WHEN check_result='PASS' THEN stock_num ELSE 0 END) | IQC 检验 |
| 22 | 入库成本 | 检验不合格数量 | FAIL_QTY | DECIMAL | (18,4) | busi_check | SUM(CASE WHEN check_result='FAIL' THEN stock_num ELSE 0 END) | - |
| 23 | 入库成本 | 合格率 | PASS_RATE | DECIMAL | (5,2) | 计算 | 合格数量 ÷ 实际入库 × 100% | 百分比 |
| 24 | 入库成本 | 入库差异 | INBOUND_VARIANCE | DECIMAL | (18,4) | 计算 | 实际入库 - 采购订单 | 正数=超收 |
| **第四部分：不良品与退货成本（8 个字段）** |
| 25 | 不良品 | 不合格品编号 | DEFECTIVE_NO | NVARCHAR | 50 | busi_defective | busi_defective.defective_no | - |
| 26 | 不良品 | 不合格品数量 | DEFECTIVE_QTY | DECIMAL | (18,4) | busi_defective | SUM(qty) | 损失数量 |
| 27 | 不良品 | 冻结库存金额 | FROZEN_AMOUNT | DECIMAL | (18,2) | busi_stock | SUM(CASE WHEN freeze_status='FROZEN' THEN stock_num*avg_price ELSE 0 END) | 潜在损失 |
| 28 | 不良品 | 返修数量 | REWORK_QTY | DECIMAL | (18,4) | busi_defective | SUM(CASE WHEN disposition='REWORK' THEN qty ELSE 0 END) | 返工处理 |
| 29 | 不良品 | 报废数量 | SCRAP_QTY | DECIMAL | (18,4) | busi_defective | SUM(CASE WHEN disposition='SCRAP' THEN qty ELSE 0 END) | 净损失 |
| 30 | 不良品 | 退货数量 | RETURN_QTY | DECIMAL | (18,4) | busi_defective | SUM(CASE WHEN disposition='RETURN' THEN qty ELSE 0 END) | 退供应商 |
| 31 | 不良品 | 不良品损失率 | DEFECTIVE_LOSS_RATE | DECIMAL | (5,2) | 计算 | (报废金额 + 返修成本) ÷ 入库总额 × 100% | 质量指标 |
| 32 | 不良品 | 处置完成率 | DISPOSITION_COMPLETE_RATE | DECIMAL | (5,2) | 计算 | 已完成处置 ÷ 不合格品总数 × 100% | 效率指标 |
| **第五部分：生产领料成本（8 个字段）** |
| 33 | 生产领料 | 工单编号 | WORK_ORDER_NO | NVARCHAR | 50 | busi_day_plan | busi_day_plan.plan_no | 主键 |
| 34 | 生产领料 | 领料单号 | PICKING_NO | NVARCHAR | 50 | busi_om | busi_om.om_no | - |
| 35 | 生产领料 | 计划领料数量 | PLAN_USE_QTY | DECIMAL | (18,4) | busi_day_plan | SUM(plan_qty) | 工单需求 |
| 36 | 生产领料 | 实际领料数量 | ACTUAL_USE_QTY | DECIMAL | (18,4) | busi_om_info | SUM(boi.stock_num) WHERE out_type='生产领用' | 实发数量 |
| 37 | 生产领料 | 领料单价 | USE_UNIT_PRICE | DECIMAL | (18,4) | busi_stock | AVG(bs.avg_price) | 出库时点 |
| 38 | 生产领料 | 领料总金额 | USE_AMOUNT | DECIMAL | (18,2) | 计算 | 实际数量 × 单价 | 材料成本 |
| 39 | 生产领料 | 超耗数量 | OVERUSE_QTY | DECIMAL | (18,4) | 计算 | 实际领料 - 计划领料 | 正数=超耗 |
| 40 | 生产领料 | 超耗率 | OVERUSE_RATE | DECIMAL | (5,2) | 计算 | 超耗数量 ÷ 计划领料 × 100% | 成本指标 |
| **第六部分：BOM 消耗与差异（8 个字段）** |
| 41 | BOM 消耗 | BOM 版本 | BOM_VERSION | NVARCHAR | 20 | base_bom_version | base_bom_version.version_code | V1.0 等 |
| 42 | BOM 消耗 | 标准 BOM 用量 | STANDARD_BOM_QTY | DECIMAL | (18,4) | base_bom_item | SUM(bbi.standard_qty) | 理论用量 |
| 43 | BOM 消耗 | 实际 BOM 用量 | ACTUAL_BOM_QTY | DECIMAL | (18,4) | mes_bom_record | SUM(mbr.actual_qty) | 实际消耗 |
| 44 | BOM 消耗 | BOM 用量差异 | BOM_VARIANCE_QTY | DECIMAL | (18,4) | 计算 | 实际用量 - 标准用量 | 正数=超耗 |
| 45 | BOM 消耗 | BOM 差异金额 | BOM_VARIANCE_AMOUNT | DECIMAL | (18,2) | 计算 | 用量差异 × 标准单价 | 成本影响 |
| 46 | BOM 消耗 | 材料利用率 | MATERIAL_UTILIZATION_RATE | DECIMAL | (5,2) | 计算 | 标准用量 ÷ 实际用量 × 100% | <100%=浪费 |
| 47 | BOM 消耗 | BOM 成本 | BOM_COST | DECIMAL | (18,2) | base_bom_cost | SUM(total_cost) | 标准成本 |
| 48 | BOM 消耗 | 单位 BOM 成本 | UNIT_BOM_COST | DECIMAL | (18,2) | base_bom_cost | AVG(unit_cost) | 单位产品 |
| **第七部分：工料费分摊（8 个字段）** |
| 49 | 工料费 | 人工成本 | LABOR_COST | DECIMAL | (18,2) | base_bom_cost | SUM(labor_cost) | 直接人工 |
| 50 | 工料费 | 制造费用 | MANUFACTURING_COST | DECIMAL | (18,2) | base_bom_cost | SUM(manufacturing_cost) | 间接费用 |
| 51 | 工料费 | 分摊规则 | ALLOCATION_RULE | NVARCHAR | 100 | bms_alloc_rule | bms_alloc_rule.rule_name | 工时/机时 |
| 52 | 工料费 | 分摊基数 | ALLOCATION_BASE | DECIMAL | (18,2) | bms_allocation | SUM(allocation_base) | 总工时等 |
| 53 | 工料费 | 分摊比例 | ALLOCATION_RATIO | DECIMAL | (5,4) | 计算 | 本产品工时 ÷ 总工时 | 权重 |
| 54 | 工料费 | 分摊金额 | ALLOCATED_AMOUNT | DECIMAL | (18,2) | 计算 | 总费用 × 分摊比例 | 应分摊 |
| 55 | 工料费 | 实际工时 | ACTUAL_LABOR_HOURS | DECIMAL | (10,2) | mes_work_record | SUM(actual_hours) | 小时 |
| 56 | 工料费 | 工时费率 | LABOR_RATE | DECIMAL | (18,2) | 计算 | 人工成本 ÷ 实际工时 | 元/小时 |
| **第八部分：成品入库成本（6 个字段）** |
| 57 | 成品入库 | 完工入库单号 | COMPLETION_IN_NO | NVARCHAR | 50 | busi_im | busi_im.im_no WHERE in_type='完工入库' | - |
| 58 | 成品入库 | 完工入库数量 | COMPLETION_IN_QTY | DECIMAL | (18,4) | busi_im_info | SUM(stock_num) | 产量 |
| 59 | 成品入库 | 单位制造成本 | UNIT_MANUFACTURING_COST | DECIMAL | (18,2) | 计算 | (材料 + 人工 + 制造费用) ÷ 产量 | 完全成本 |
| 60 | 成品入库 | 完工入库总金额 | COMPLETION_IN_AMOUNT | DECIMAL | (18,2) | 计算 | 完工数量 × 单位成本 | 库存增加 |
| 61 | 成品入库 | 一次合格率 | FIRST_PASS_RATE | DECIMAL | (5,2) | busi_check | SUM(CASE WHEN first_check='PASS' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) | 质量指标 |
| 62 | 成品入库 | 返工率 | REWORK_RATE | DECIMAL | (5,2) | 计算 | 返工数量 ÷ 完工总数 × 100% | - |
| **第九部分：成品出库与销售成本（6 个字段）** |
| 63 | 成品出库 | 销售订单号 | SALES_ORDER_NO | NVARCHAR | 50 | busi_sale | busi_sale.sale_no | - |
| 64 | 成品出库 | 出库单号 | OUTBOUND_NO | NVARCHAR | 50 | busi_om | busi_om.om_no | - |
| 65 | 成品出库 | 销售出库数量 | SALES_OUT_QTY | DECIMAL | (18,4) | busi_om_info | SUM(stock_num) WHERE out_type='销售出库' | 销量 |
| 66 | 成品出库 | 结转成本单价 | COGS_UNIT_PRICE | DECIMAL | (18,4) | busi_stock | AVG(avg_price) | 移动加权 |
| 67 | 成品出库 | 结转销售成本 | COGS_AMOUNT | DECIMAL | (18,2) | 计算 | 销售数量 × 结转单价 | 主营业务成本 |
| 68 | 成品出库 | 销售收入 | SALES_REVENUE | DECIMAL | (18,2) | busi_sale | SUM(sale_amount) | 不含税 |
| **第十部分：毛利分析与售后（4 个字段）** |
| 69 | 毛利分析 | 销售毛利 | GROSS_PROFIT | DECIMAL | (18,2) | 计算 | 销售收入 - 销售成本 | 毛利润 |
| 70 | 毛利分析 | 毛利率 | GROSS_PROFIT_RATE | DECIMAL | (5,2) | 计算 | 毛利 ÷ 销售收入 × 100% | 盈利指标 |
| 71 | 售后换货 | 换货数量 | EXCHANGE_QTY | DECIMAL | (18,4) | busi_after_sales | SUM(exchange_qty) | 售后换货 |
| 72 | 售后换货 | 售后成本损失 | AFTER_SALES_LOSS | DECIMAL | (18,2) | 计算 | 换货数量 × 单位成本 | 损失金额 |

### 8.3 核心平衡公式与勾稽关系

```
**库存平衡公式**：
期初库存 + 本期入库 - 本期出库 - 本期损耗 = 期末库存 ✓

**成本流转公式**：
采购成本 + 入库成本 + 生产领料 + 工料费分摊 = 成品入库成本 ✓

**损益计算公式**：
销售收入 - 销售成本 - 售后损失 = 销售毛利 ✓

**差异分析公式**：
采购暂估差异 = 暂估入库金额 - 发票结算金额
BOM 用量差异 = 实际 BOM 用量 - 标准 BOM 用量
生产超耗差异 = 实际领料数量 - 计划领料数量
```

### 8.4 跨维度分析指标

| 指标名称 | 计算公式 | 经济含义 | 预警阈值 |
|---------|---------|---------|---------|
| **材料成本占比** | 材料成本 ÷ 总制造成本 × 100% | 反映材料成本结构 | >70% 关注 |
| **不良品损失率** | (报废金额 + 返修成本) ÷ 入库总额 × 100% | 质量成本控制水平 | >5% 预警 |
| **工时效率** | 标准工时 ÷ 实际工时 × 100% | 生产效率指标 | <90% 改进 |
| **存货周转率** | 销售成本 ÷ 平均库存 × 100% | 库存管理效率 | 行业对比 |
| **采购到货及时率** | 按时到货批次 ÷ 总采购批次 × 100% | 供应商交付能力 | <95% 改进 |
| **BOM 准确率** | (1 - \|BOM 差异 \|÷标准用量) × 100% | BOM 设计准确性 | >98% 优秀 |

### 8.5 T-SQL 视图框架（完整版）

```sql
-- =============================================
-- 视图名称：VW_RPT_007_FULL_LINK_COST_SUMMARY
-- 中文名称：全链路成本核算汇总总表
-- 功能描述：端到端成本综合分析，覆盖采购到售后全价值链
-- 数据源：WMS + MES + BMS + 财务系统
-- 执行频率：月度/季度
-- 性能优化：建议创建复合索引
-- =============================================

CREATE VIEW [dbo].[VW_RPT_007_FULL_LINK_COST_SUMMARY]
AS
WITH 
-- 1. 采购成本 CTE
ProcurementCost AS (
    SELECT 
        bp.po_no,
        bp.suply_code AS supplier_code,
        bpi.goods_no,
        SUM(bpi.qty) AS po_qty,
        AVG(bpi.buy_price) AS po_unit_price,
        SUM(bpi.qty * ISNULL(bpi.buy_price, 0)) AS po_amount,
        bp.create_time AS po_date
    FROM busi_po bp
    INNER JOIN busi_po_info bpi ON bp.po_no = bpi.po_no
    WHERE CAST(bp.create_time AS DATE) BETWEEN @StartDate AND @EndDate
    GROUP BY bp.po_no, bp.suply_code, bpi.goods_no, bp.create_time
),

-- 2. 暂估与结算 CTE
EstimatedAndSettled AS (
    SELECT 
        bc.source_no,
        bc.goods_no,
        SUM(CASE WHEN bc.status = 'PENDING' THEN bc.amount ELSE 0 END) AS estimated_inbound,
        SUM(CASE WHEN bc.status = 'SETTLED' THEN bc.amount ELSE 0 END) AS invoice_settled,
        SUM(CASE WHEN bc.status = 'PENDING' THEN bc.amount ELSE 0 END) 
            - SUM(CASE WHEN bc.status = 'SETTLED' THEN bc.amount ELSE 0 END) AS estimated_variance
    FROM bms_cost bc
    WHERE CAST(bc.cost_date AS DATE) BETWEEN @StartDate AND @EndDate
      AND bc.cost_type IN ('MATERIAL_IN', 'PURCHASE_COST')
    GROUP BY bc.source_no, bc.goods_no
),

-- 3. 入库成本 CTE
InboundCost AS (
    SELECT 
        bi.im_no,
        bi.suply_code,
        bii.goods_no,
        SUM(bii.stock_num) AS actual_in_qty,
        AVG(bii.buy_price) AS inbound_unit_price,
        SUM(bii.stock_num * ISNULL(bii.buy_price, 0)) AS inbound_amount,
        SUM(CASE WHEN bc.check_result = 'PASS' THEN bii.stock_num ELSE 0 END) AS pass_qty,
        SUM(CASE WHEN bc.check_result = 'FAIL' THEN bii.stock_num ELSE 0 END) AS fail_qty
    FROM busi_im bi
    INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
    LEFT JOIN busi_check bc ON bi.im_no = bc.im_no
    WHERE CAST(bi.create_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bi.status = 'YWC'
    GROUP BY bi.im_no, bi.suply_code, bii.goods_no
),

-- 4. 不合格品损失 CTE
DefectiveLoss AS (
    SELECT 
        bd.defective_no,
        bd.goods_no,
        SUM(bd.qty) AS defective_qty,
        SUM(CASE WHEN bd.disposition = 'REWORK' THEN bd.qty ELSE 0 END) AS rework_qty,
        SUM(CASE WHEN bd.disposition = 'SCRAP' THEN bd.qty ELSE 0 END) AS scrap_qty,
        SUM(CASE WHEN bd.disposition = 'RETURN' THEN bd.qty ELSE 0 END) AS return_qty,
        AVG(bs.avg_price) AS unit_cost,
        SUM(bd.qty * ISNULL(bs.avg_price, 0)) AS loss_amount
    FROM busi_defective bd
    LEFT JOIN busi_stock bs ON bd.goods_no = bs.goods_no AND bd.batch_no = bs.batch_no
    WHERE CAST(bd.create_time AS DATE) BETWEEN @StartDate AND @EndDate
    GROUP BY bd.defective_no, bd.goods_no
),

-- 5. 生产领料 CTE
ProductionMaterial AS (
    SELECT 
        bdp.plan_no AS work_order_no,
        bo.om_no AS picking_no,
        boi.goods_no,
        SUM(bdp.plan_qty) AS plan_use_qty,
        SUM(boi.stock_num) AS actual_use_qty,
        AVG(boi.price) AS use_unit_price,
        SUM(boi.stock_num * ISNULL(boi.price, 0)) AS use_amount,
        SUM(boi.stock_num) - SUM(bdp.plan_qty) AS overuse_qty
    FROM busi_day_plan bdp
    INNER JOIN busi_om bo ON bdp.plan_no = bo.work_order_no
    INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
    WHERE CAST(bo.plan_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bo.out_type = '生产领用'
      AND bo.status = 'YWC'
    GROUP BY bdp.plan_no, bo.om_no, boi.goods_no
),

-- 6. BOM 消耗 CTE
BOMConsumption AS (
    SELECT 
        bbc.bom_id,
        bbc.item_code AS goods_no,
        bbv.version_code AS bom_version,
        SUM(bbi.standard_qty) AS standard_bom_qty,
        SUM(mbr.actual_qty) AS actual_bom_qty,
        AVG(bbc.unit_cost) AS unit_bom_cost,
        SUM(bbc.total_cost) AS bom_cost
    FROM base_bom_cost bbc
    INNER JOIN base_bom bb ON bbc.bom_id = bb.bom_id
    INNER JOIN base_bom_item bbi ON bbc.bom_id = bbi.bom_id
    INNER JOIN base_bom_version bbv ON bb.bom_id = bbv.bom_id
    LEFT JOIN mes_bom_record mbr ON bbc.bom_id = mbr.bom_id
    WHERE CAST(bbc.cost_date AS DATE) BETWEEN @StartDate AND @EndDate
    GROUP BY bbc.bom_id, bbc.item_code, bbv.version_code
),

-- 7. 工料费 CTE
LaborAndManufacturing AS (
    SELECT 
        bbc.bom_id,
        bbc.goods_no,
        SUM(bbc.labor_cost) AS labor_cost,
        SUM(bbc.manufacturing_cost) AS manufacturing_cost,
        SUM(bar.allocation_base) AS allocation_base,
        SUM(bal.allocated_amount) AS allocated_amount,
        SUM(mwr.actual_hours) AS actual_labor_hours
    FROM base_bom_cost bbc
    LEFT JOIN bms_alloc_rule bar ON bbc.bom_id = bar.bom_id
    LEFT JOIN bms_allocation bal ON bar.rule_id = bal.rule_id
    LEFT JOIN mes_work_record mwr ON bbc.bom_id = mwr.bom_id
    WHERE CAST(bbc.cost_date AS DATE) BETWEEN @StartDate AND @EndDate
    GROUP BY bbc.bom_id, bbc.goods_no
),

-- 8. 成品入库 CTE
FinishedGoodsInbound AS (
    SELECT 
        bi.im_no AS completion_in_no,
        bii.goods_no,
        SUM(bii.stock_num) AS completion_in_qty,
        AVG(bii.buy_price) AS unit_manufacturing_cost,
        SUM(bii.stock_num * ISNULL(bii.buy_price, 0)) AS completion_in_amount,
        SUM(CASE WHEN bc.first_check = 'PASS' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS first_pass_rate
    FROM busi_im bi
    INNER JOIN busi_im_info bii ON bi.im_no = bii.im_no
    LEFT JOIN busi_check bc ON bi.im_no = bc.im_no
    WHERE CAST(bi.create_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bi.in_type = '完工入库'
      AND bi.status = 'YWC'
    GROUP BY bi.im_no, bii.goods_no
),

-- 9. 销售出库 CTE
SalesOutbound AS (
    SELECT 
        bs.sale_no,
        bo.om_no AS outbound_no,
        boi.goods_no,
        SUM(boi.stock_num) AS sales_out_qty,
        AVG(boi.price) AS cogs_unit_price,
        SUM(boi.stock_num * ISNULL(boi.price, 0)) AS cogs_amount,
        SUM(bs.sale_amount) AS sales_revenue
    FROM busi_sale bs
    INNER JOIN busi_om bo ON bs.sale_no = bo.sale_no
    INNER JOIN busi_om_info boi ON bo.om_no = boi.om_no
    WHERE CAST(bo.plan_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bo.out_type = '销售出库'
      AND bo.status = 'YWC'
    GROUP BY bs.sale_no, bo.om_no, boi.goods_no
),

-- 10. 售后换货 CTE
AfterSalesExchange AS (
    SELECT 
        bas.exchange_no,
        bas.goods_no,
        SUM(bas.exchange_qty) AS exchange_qty,
        AVG(bs.avg_price) AS unit_cost,
        SUM(bas.exchange_qty * ISNULL(bs.avg_price, 0)) AS after_sales_loss
    FROM busi_after_sales bas
    LEFT JOIN busi_stock bs ON bas.goods_no = bs.goods_no
    WHERE CAST(bas.create_time AS DATE) BETWEEN @StartDate AND @EndDate
      AND bas.exchange_type = '换货'
    GROUP BY bas.exchange_no, bas.goods_no
)

-- 主查询：整合所有 CTE
SELECT 
    -- 基础信息
    ROW_NUMBER() OVER (ORDER BY bg.goods_no) AS row_no,
    bg.goods_no AS material_no,
    bg.goods_name AS material_name,
    bg.specification AS specification,
    bg.goods_group AS material_group,
    bg.unit AS unit,
    bb.bom_no,
    FORMAT(@EndDate, 'yyyy-MM') AS report_period,
    
    -- 采购成本
    pc.po_no AS purchase_order_no,
    pc.supplier_code,
    pc.po_qty,
    pc.po_unit_price,
    pc.po_amount,
    ISNULL(ea.estimated_inbound, 0) AS estimated_inbound,
    ISNULL(ea.invoice_settled, 0) AS invoice_settled,
    ISNULL(ea.estimated_variance, 0) AS estimated_variance,
    
    -- 入库成本
    ic.im_no AS inbound_no,
    ic.actual_in_qty,
    ic.inbound_unit_price,
    ic.inbound_amount,
    ic.pass_qty,
    ic.fail_qty,
    CASE WHEN ic.actual_in_qty > 0 THEN ic.pass_qty * 100.0 / ic.actual_in_qty ELSE 0 END AS pass_rate,
    ic.actual_in_qty - pc.po_qty AS inbound_variance,
    
    -- 不良品与退货
    dl.defective_no,
    dl.defective_qty,
    dl.defective_qty * ISNULL(dl.unit_cost, 0) AS frozen_amount,
    dl.rework_qty,
    dl.scrap_qty,
    dl.return_qty,
    CASE WHEN ic.inbound_amount > 0 
         THEN (dl.scrap_qty * ISNULL(dl.unit_cost, 0)) * 100.0 / ic.inbound_amount 
         ELSE 0 END AS defective_loss_rate,
    CASE WHEN dl.defective_qty > 0 
         THEN (dl.rework_qty + dl.scrap_qty + dl.return_qty) * 100.0 / dl.defective_qty 
         ELSE 0 END AS disposition_complete_rate,
    
    -- 生产领料
    pm.work_order_no,
    pm.picking_no,
    pm.plan_use_qty,
    pm.actual_use_qty,
    pm.use_unit_price,
    pm.use_amount,
    pm.overuse_qty,
    CASE WHEN pm.plan_use_qty > 0 THEN pm.overuse_qty * 100.0 / pm.plan_use_qty ELSE 0 END AS overuse_rate,
    
    -- BOM 消耗
    bc.bom_version,
    bc.standard_bom_qty,
    bc.actual_bom_qty,
    bc.actual_bom_qty - bc.standard_bom_qty AS bom_variance_qty,
    (bc.actual_bom_qty - bc.standard_bom_qty) * ISNULL(bc.unit_bom_cost, 0) AS bom_variance_amount,
    CASE WHEN bc.actual_bom_qty > 0 THEN bc.standard_bom_qty * 100.0 / bc.actual_bom_qty ELSE 0 END AS material_utilization_rate,
    bc.bom_cost,
    bc.unit_bom_cost,
    
    -- 工料费
    lam.labor_cost,
    lam.manufacturing_cost,
    lam.allocated_amount,
    lam.actual_labor_hours,
    CASE WHEN lam.actual_labor_hours > 0 THEN lam.labor_cost / lam.actual_labor_hours ELSE 0 END AS labor_rate,
    
    -- 成品入库
    fgi.completion_in_no,
    fgi.completion_in_qty,
    fgi.unit_manufacturing_cost,
    fgi.completion_in_amount,
    fgi.first_pass_rate,
    CASE WHEN fgi.completion_in_qty > 0 
         THEN (fgi.completion_in_qty - ic.pass_qty) * 100.0 / fgi.completion_in_qty 
         ELSE 0 END AS rework_rate,
    
    -- 销售出库
    so.sale_no AS sales_order_no,
    so.outbound_no,
    so.sales_out_qty,
    so.cogs_unit_price,
    so.cogs_amount,
    so.sales_revenue,
    
    -- 毛利分析与售后
    so.sales_revenue - so.cogs_amount AS gross_profit,
    CASE WHEN so.sales_revenue > 0 
         THEN (so.sales_revenue - so.cogs_amount) * 100.0 / so.sales_revenue 
         ELSE 0 END AS gross_profit_rate,
    ase.exchange_qty,
    ase.after_sales_loss

FROM base_goods bg
LEFT JOIN base_bom bb ON bg.goods_no = bb.parent_item_code
LEFT JOIN ProcurementCost pc ON bg.goods_no = pc.goods_no
LEFT JOIN EstimatedAndSettled ea ON pc.po_no = ea.source_no AND pc.goods_no = ea.goods_no
LEFT JOIN InboundCost ic ON pc.goods_no = ic.goods_no
LEFT JOIN DefectiveLoss dl ON ic.goods_no = dl.goods_no
LEFT JOIN ProductionMaterial pm ON ic.goods_no = pm.goods_no
LEFT JOIN BOMConsumption bc ON pm.goods_no = bc.goods_no
LEFT JOIN LaborAndManufacturing lam ON bc.bom_id = lam.bom_id
LEFT JOIN FinishedGoodsInbound fgi ON bc.goods_no = fgi.goods_no
LEFT JOIN SalesOutbound so ON fgi.goods_no = so.goods_no
LEFT JOIN AfterSalesExchange ase ON so.goods_no = ase.goods_no

WHERE bg.goods_group IN ('MAIN_MATERIAL', 'KEY_PARTS', 'FINISHED_GOODS')
  AND (
      ISNULL(pc.po_qty, 0) + ISNULL(ic.actual_in_qty, 0) + 
      ISNULL(pm.actual_use_qty, 0) + ISNULL(so.sales_out_qty, 0)
  ) > 0;
GO

-- 添加注释
EXECUTE sp_addextendedproperty N'MS_Description', N'全链路成本核算汇总总表', 'SCHEMA', N'dbo', 'TABLE', N'VW_RPT_007_FULL_LINK_COST_SUMMARY';
GO
```

### 8.6 示例数据

| 序号 | 物料件号 | 物料名称 | 采购金额 | 入库金额 | 生产领用 | BOM 成本 | 完工入库 | 销售成本 | 销售收入 | 毛利 | 毛利率 |
|------|---------|---------|---------|---------|---------|---------|---------|---------|---------|------|-------|
| 1 | MAT001 | 原料 A | 10,500.00 | 10,500.00 | 8,400.00 | 2,100.00 | 12,600.00 | 10,080.00 | 15,120.00 | 5,040.00 | 33.33% |
| 2 | MAT002 | 关键件 B | 25,000.00 | 24,800.00 | 20,000.00 | 5,000.00 | 30,000.00 | 24,000.00 | 36,000.00 | 12,000.00 | 33.33% |
| 3 | FIN001 | 成品 C | - | - | - | 8,000.00 | 50,000.00 | 40,000.00 | 60,000.00 | 20,000.00 | 33.33% |

**数据验证**：
- 物料 1: 采购 10,500 → 入库 10,500 → 领用 8,400 → 完工 12,600 → 销售 10,080 → 毛利 5,040 ✓
- 物料 2: 采购 25,000 → 入库 24,800 → 领用 20,000 → 完工 30,000 → 销售 24,000 → 毛利 12,000 ✓
- 成品 3: BOM 成本 8,000 → 完工 50,000 → 销售 40,000 → 毛利 20,000 ✓

---

## 9. 数据库视图定义

### 8.1 主料收发存视图

```sql
CREATE VIEW [dbo].[VW_RPT_001_MATERIAL_BALANCE] AS
SELECT 
    -- 基础信息
    bg.goods_no AS MATERIAL_NO,
    bg.goods_name AS MATERIAL_NAME,
    bg.specification AS SPECIFICATION,
    bg.goods_group AS MATERIAL_GROUP,
    bg.unit AS UNIT,
    
    bs.supply_no AS SUPPLIER_CODE,
    bs.supply_zh_name AS SUPPLIER_NAME,
    
    cw.wh_no AS WAREHOUSE_NO,
    cw.wh_name AS WAREHOUSE_NAME,
    
    -- 期初数据
    ISNULL(os.opening_qty, 0) AS OPENING_QTY,
    ISNULL(os.opening_price, 0) AS OPENING_PRICE,
    ISNULL(os.opening_amount, 0) AS OPENING_AMOUNT,
    
    -- 入库数据
    ISNULL(inc.incoming_qty, 0) AS INCOMING_QTY,
    ISNULL(inc.incoming_price, 0) AS INCOMING_PRICE,
    ISNULL(inc.incoming_amount, 0) AS INCOMING_AMOUNT,
    ISNULL(inc.incoming_count, 0) AS INCOMING_COUNT,
    ISNULL(inc.pass_qty, 0) AS PASS_QTY,
    ISNULL(inc.fail_qty, 0) AS FAIL_QTY,
    CASE 
        WHEN ISNULL(inc.incoming_qty, 0) > 0 
        THEN ISNULL(inc.pass_qty, 0) * 100.0 / inc.incoming_qty 
        ELSE 0 
    END AS PASS_RATE,
    
    -- 出库数据
    ISNULL(outg.outgoing_qty, 0) AS OUTGOING_QTY,
    ISNULL(outg.outgoing_price, 0) AS OUTGOING_PRICE,
    ISNULL(outg.outgoing_amount, 0) AS OUTGOING_AMOUNT,
    ISNULL(outg.outgoing_count, 0) AS OUTGOING_COUNT,
    ISNULL(outg.prod_use_qty, 0) AS PROD_USE_QTY,
    ISNULL(outg.sale_out_qty, 0) AS SALE_OUT_QTY,
    
    -- 期末数据
    ISNULL(cs.closing_qty, 0) AS CLOSING_QTY,
    ISNULL(cs.closing_price, 0) AS CLOSING_PRICE,
    ISNULL(cs.closing_amount, 0) AS CLOSING_AMOUNT,
    ISNULL(cs.aging_days, 0) AS MAX_AGING_DAYS,
    CASE 
        WHEN ISNULL(outg.outgoing_qty, 0) > 0 
        THEN ISNULL(cs.closing_qty, 0) * 30.0 / outg.outgoing_qty 
        ELSE NULL 
    END AS TURNOVER_DAYS,
    
    -- 质量信息
    ISNULL(def.defective_qty, 0) AS DEFECTIVE_QTY,
    CASE 
        WHEN ISNULL(inc.incoming_qty, 0) > 0 
        THEN ISNULL(def.defective_qty, 0) * 100.0 / inc.incoming_qty 
        ELSE 0 
    END AS DEFECTIVE_RATE,
    
    -- 财务信息
    ISNULL(bc.estimated_amount, 0) AS ESTIMATED_AMOUNT,
    ISNULL(bc.settled_amount, 0) AS SETTLED_AMOUNT,
    ISNULL(bc.estimated_amount, 0) - ISNULL(bc.settled_amount, 0) AS VARIANCE_AMOUNT,
    
    -- 平衡验证
    ISNULL(os.opening_qty, 0) + ISNULL(inc.incoming_qty, 0) 
        - ISNULL(outg.outgoing_qty, 0) - ISNULL(cs.closing_qty, 0) AS BALANCE_VARIANCE
    
FROM base_goods bg
LEFT JOIN (
    -- 期初库存子查询
    SELECT 
        goods_no, suply_code, wh_no, storage_code,
        SUM(stock_num) AS opening_qty,
        AVG(ISNULL(avg_price, 0)) AS opening_price,
        SUM(stock_num * ISNULL(avg_price, 0)) AS opening_amount
    FROM busi_stock
    WHERE CAST(create_time AS DATE) <= DATEADD(DAY, -1, @StartDate)
    GROUP BY goods_no, suply_code, wh_no, storage_code
) os ON bg.goods_no = os.goods_no

LEFT JOIN (
    -- 入库子查询
    SELECT 
        bii.goods_no, bi.suply_code, bi.wh_no,
        COUNT(DISTINCT bi.im_no) AS incoming_count,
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
    GROUP BY bii.goods_no, bi.suply_code, bi.wh_no
) inc ON bg.goods_no = inc.goods_no AND os.suply_code = inc.suply_code

-- ... 其他子查询类似

WHERE bg.goods_group IN ('MAIN_MATERIAL', 'KEY_PARTS');
```

---

## 10. 示例数据

### 9.1 RPT-001 主料收发存平衡表示例

| 序号 | 物料件号 | 物料名称 | 供应商 | 期初数量 | 入库数量 | 出库数量 | 期末数量 | 入库金额 | 出库金额 | 期末金额 |
|------|---------|---------|--------|---------|---------|---------|---------|---------|---------|---------|
| 1 | MAT001 | 原料 A | 供应商 A | 500.00 | 1000.00 | 1200.00 | 300.00 | 10,500.00 | 12,600.00 | 3,150.00 |
| 2 | MAT002 | 原料 B | 供应商 B | 200.00 | 800.00 | 750.00 | 250.00 | 20,000.00 | 18,750.00 | 6,250.00 |
| 3 | MAT003 | 关键件 C | 供应商 C | 1000.00 | 2000.00 | 2500.00 | 500.00 | 50,000.00 | 62,500.00 | 12,500.00 |

**平衡验证**：
- 物料 1: 500 + 1000 - 1200 = 300 ✓
- 物料 2: 200 + 800 - 750 = 250 ✓
- 物料 3: 1000 + 2000 - 2500 = 500 ✓

### 9.2 RPT-003 不合格品损失表示例

| 编号 | 物料 | 供应商 | 数量 | 单位成本 | 直接损失 | 返修工时 | 返修成本 | 总损失 | 处置方式 |
|------|------|--------|------|---------|---------|---------|---------|--------|---------|
| DF202603001 | MAT001 | 供应商 A | 50.00 | 10.50 | 525.00 | 8.00 | 200.00 | 725.00 | 返修 |
| DF202603002 | MAT002 | 供应商 B | 30.00 | 25.00 | 750.00 | 0.00 | 0.00 | 750.00 | 退货 |
| DF202603003 | MAT003 | 供应商 C | 20.00 | 25.00 | 500.00 | 12.00 | 300.00 | 800.00 | 报废 |

---

## 附录：实施检查清单

### A. 数据库开发检查

- [ ] 创建所有报表视图
- [ ] 添加必要索引
- [ ] 配置定时任务
- [ ] 测试查询性能

### B. 前端展示检查

- [ ] 表格列头对齐
- [ ] 数字格式统一
- [ ] 空值显示处理
- [ ] Excel 导出功能

### C. 数据准确性验证

- [ ] 平衡公式验证
- [ ] 抽样核对数据
- [ ] 对比手工报表
- [ ] 用户验收测试

---

**文档结束**
