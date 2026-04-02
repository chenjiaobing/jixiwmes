# 托盘码标签打印功能规范

## Why
在收货完成后，需要打印托盘码标签以便于后续的物料管理和追踪。通过实现自动打印功能，可以减少人工操作，提高工作效率，并确保标签信息的准确性和一致性。

## What Changes
- 在收货完成按钮点击时增加托盘码标签打印功能
- 实现标签数据查询逻辑（从 base_goods 表查询）
- 实现打印模板样式（60*40mm）
- 集成刚刚生成的 stackno 到标签中

## Impact
- 受影响的规范：收货流程、标签打印
- 受影响的代码：pages/taskgroup/receive/secstep.vue、相关 API 接口

## ADDED Requirements

### Requirement: 托盘码标签打印
系统 SHALL 在收货完成时自动打印托盘码标签。

#### Scenario: 收货完成触发打印
- **WHEN** 员工点击收货完成按钮
- **AND** 收货操作成功
- **THEN** 系统自动打印托盘码标签
- **AND** 标签包含托盘码和物料信息

### Requirement: 标签数据查询
系统 SHALL 从数据库查询标签所需的数据。

#### Scenario: 查询物料信息
- **WHEN** 需要打印托盘码标签
- **THEN** 系统执行 SQL 查询：`select GOODS_NO as query01,GOODS_NAME as query02 ,CREATE_TIME as query03 from base_goods where act_day <= param5 order by CREATE_TIME desc`
- **AND** 使用当前托盘码作为查询参数
- **AND** 返回物料编号、物料名称和创建时间

### Requirement: 标签打印模板
系统 SHALL 使用指定的打印模板格式打印标签。

#### Scenario: 打印标签
- **WHEN** 收货完成需要打印标签
- **THEN** 系统使用以下打印命令格式：
  - 标签尺寸：60*40mm
  - 包含条码（QR码）：显示托盘码
  - 包含文本信息：供应商、件号、名称、计划要求、盛具、需求数量、备货员、拆包地址、集配地址、线边工位、配置
  - 打印命令格式详见技术规范

### Requirement: 标签数据字段
系统 SHALL 在标签中显示以下信息：

#### Scenario: 标签字段映射
- **query01**: 物料编号（GOODS_NO）
- **query02**: 物料名称（GOODS_NAME）
- **query03**: 创建时间（CREATE_TIME）
- **query04**: 盛具
- **query05**: 供应商
- **query06**: 需求数量
- **query07**: 计划要求
- **query08**: 拆包地址
- **query09**: 集配地址
- **query10**: 线边工位
- **query11**: 备货员
- **query12**: 配置
- **stackno**: 托盘码（用于条码）

## MODIFIED Requirements

### Requirement: 收货完成流程
修改现有的收货完成流程，增加标签打印逻辑。

**修改前**：收货完成后直接返回或跳转

**修改后**：
1. 员工点击收货完成按钮
2. 系统执行收货操作
3. 收货成功后，查询标签数据
4. 生成打印命令
5. 调用打印接口打印标签
6. 返回或跳转到下一页

## REMOVED Requirements
无
