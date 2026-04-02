# MES 模块架构重构与基础数据合并 - 详细方案

**日期**: 2026-03-29  
**状态**: 🔄 **准备执行**  

---

## 📊 当前问题分析

### 问题 1: 目录结构错误（架构问题）

**当前错误的目录结构**:
```
base-boot-module-system/
└── src/main/java/com/base/modules/
    └── system/                    ← System 模块
        ├── controller/
        ├── entity/
        ├── mapper/
        └── mes/                   ❌ MES 被错误地放在 system 下
            ├── controller/        → com.base.modules.system.mes.controller
            ├── domain/            → com.base.modules.system.mes.domain
            ├── mapper/            → com.base.modules.system.mes.mapper
            └── service/           → com.base.modules.system.mes.service
```

**正确的目标目录结构**:
```
base-boot-module-system/
└── src/main/java/com/base/modules/
    ├── system/                    ← System 模块（保留）
    │   ├── controller/
    │   ├── entity/
    │   └── ...
    ├── wms/                       ← WMS 模块（平级）
    │   ├── base/                  → WMS 基础数据
    │   │   ├── controller/
    │   │   ├── entity/
    │   │   └── ...
    │   ├── inbound/
    │   └── outbound/
    └── mes/                       ✅ MES 模块（应与 WMS 平级）
        ├── controller/            → com.base.modules.mes.controller
        ├── domain/                → com.base.modules.mes.domain
        ├── mapper/                → com.base.modules.mes.mapper
        └── service/               → com.base.modules.mes.service
```

### 问题 2: BaseBom 实体重复但功能不同

**WMS 的 BaseBom**:
- 包路径：`com.base.modules.wms.base.entity.BaseBom`
- 表名：`base_bom`
- 职责：**BOM 母件管理**（仓储物流视角）
- 关键字段：
  ```java
  private String id;                    // ASSIGN_ID 主键
  private String seq;                   // 序号
  private String version;               // 版本号
  private String motherNo1;             // 母件号 1
  private String wholeZhName;           // 总成中文名称
  private String unit;                  // 单位
  private String assemblyType;          // BOM 类型
  private Date actStartDate;            // 有效开始时间
  private String aufnr;                 // 生产订单号
  ```

**MES 的 BaseBom**:
- 包路径：`com.base.modules.system.mes.domain.BaseBom`
- 表名：`base_bom` (同一张表！)
- 职责：**产品 BOM 关系**（生产制造视角）
- 关键字段:
  ```java
  private Long bomId;                   // AUTO 自增主键
  private Long itemId;                  // 物料产品 ID
  private Long bomItemId;               // BOM 物料 ID
  private String bomItemCode;           // BOM 物料编码
  private String bomItemName;           // BOM 物料名称
  private BigDecimal quantity;          // 物料使用比例
  private String enableFlag;            // 是否启用
  ```

**关键发现**:
1. **两个 BaseBom 映射到同一张数据库表 `base_bom`**
2. **主键策略不同**: WMS 用 ASSIGN_ID，MES 用 AUTO 自增
3. **字段完全不同**: 几乎没有重叠字段
4. **业务语义不同**: WMS 管理 BOM 版本，MES 管理 BOM 子项关系

### 问题 3: Controller 冲突

**WMS BaseBomController**:
- 位置：`com.base.modules.wms.base.controller.BaseBomController`
- Bean 名称：`baseBomController`
- API 路径：`/wms/base/bom/**`

**MES BaseBomController**:
- 位置：`com.base.modules.system.mes.controller.BaseBomController`
- Bean 名称：`mesBaseBomController` (已修复)
- API 路径：`/mes/md/bom/**`

---

## 🎯 重构方案设计

### 方案 A: 完全分离（推荐）⭐

**核心思路**: 
- WMS 和 MES 各自管理自己的 BOM 视图
- 通过不同的表或字段区分
- 保持现状，明确职责边界

**优点**:
- ✅ 改动最小
- ✅ 职责清晰
- ✅ 互不干扰

**缺点**:
- ❌ 数据可能不一致
- ❌ 需要协调两张表的关系

### 方案 B: 统一实体，分离视图

**核心思路**:
- 统一到一个 BaseBom 实体
- 通过继承或组合扩展各自特有字段
- WMS 管理母件，MES 管理子项关系

**实施步骤**:
1. 扩展 WMS 的 BaseBom，添加 MES 特有字段
2. 删除 MES 的 BaseBom 实体
3. MES 使用 WMS 的 BaseBom，通过@One/Many 扩展关系

**优点**:
- ✅ 数据统一
- ✅ 避免冗余

**缺点**:
- ❌ 改动较大
- ❌ 需要调整数据库表结构

---

## 📋 推荐方案：方案 A（完全分离）+ 架构调整

### Phase 1: MES 模块独立（架构调整）

#### Step 1.1: 创建标准 MES 模块目录

**目标位置**:
```
base-boot-module-system/src/main/java/com/base/modules/mes/
├── controller/
├── domain/
├── mapper/
├── service/
│   └── impl/
├── md/              ← MES 专属基础数据扩展
├── pro/             ← 生产管理
├── qm/              ← 质量管理
├── eam/             ← 设备管理
├── aps/             ← APS 排程
└── algorithm/       ← 算法
```

#### Step 1.2: 批量迁移代码

**迁移清单**:
```bash
# 从 → 到
system/mes/controller/*  →  mes/controller/*
system/mes/domain/*      →  mes/domain/*
system/mes/mapper/*      →  mes/mapper/*
system/mes/service/*     →  mes/service/*
system/mes/algorithm/*   →  mes/algorithm/*
```

#### Step 1.3: 批量修改包路径

**替换规则**:
```java
// 搜索
package com.base.modules.system.mes.

// 替换为
package com.base.modules.mes.

// 搜索
import com.base.modules.system.mes.

// 替换为
import com.base.modules.mes.
```

### Phase 2: 基础数据职责划分

#### Step 2.1: 明确职责边界

**WMS Base 模块（基础数据管理中心）**:
- ✅ `BaseBom` - BOM 母件管理（版本、状态）
- ✅ `BaseMaterial` - 物料主数据
- ✅ `BaseWarehouse` - 仓库信息
- ✅ `BaseSupply` - 供应商信息

**MES MD 模块（制造数据扩展）**:
- ✅ `MesBomRelation` - BOM 子项关系（新增）
- ✅ `ProRoute` - 工艺路线
- ✅ `ProProcess` - 工序定义
- ✅ `BaseRouteBom` - 工艺 BOM 关联

#### Step 2.2: 重命名 MES 的 BaseBom

**当前**:
```java
package com.base.modules.system.mes.domain;

@TableName("base_bom")
public class BaseBom extends BaseEntity {
    private Long bomId;
    private Long itemId;
    private Long bomItemId;
    // ...
}
```

**修改为**:
```java
package com.base.modules.mes.md.domain;

@TableName("mes_bom_relation")  // ← 新表名
public class MesBomRelation extends BaseEntity {
    private Long bomId;
    private Long itemId;
    private Long bomItemId;
    // ...
}
```

### Phase 3: 配置文件更新

#### Step 3.1: 更新启动类

**文件**: `BaseSystemCloudApplication.java`

```java
// 修改前
@MapperScan({"org.jeecg.**.mapper", "com.base.**.mapper", "com.base.modules.system.mes.mapper"})

// 修改后
@MapperScan({"org.jeecg.**.mapper", "com.base.**.mapper", "com.base.modules.mes.mapper", "com.base.modules.wms.**.mapper"})
```

#### Step 3.2: 更新 Nacos 配置

**文件**: `base-dev-mssql.yaml`

```yaml
mybatis-plus:
  mapper-locations: |
    classpath*:org/jeecg/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/mes/mapper/**/*.xml  # ← 新路径
    classpath*:com/base/modules/wms/**/mapper/**/*.xml

type-aliases-package: |
  com.base.modules.mes.domain,
  com.base.modules.wms.base.entity,
  com.base.modules.**.domain
```

---

## ⚠️ 风险评估与回退方案

### 风险 1: 编译错误

**原因**: import 语句未完全更新

**解决**:
```bash
# 全局搜索并替换
搜索：com.base.modules.system.mes.
替换：com.base.modules.mes.
```

### 风险 2: Bean 名称冲突

**原因**: Controller 命名不规范

**预防**:
```java
@RestController("mesXxxController")  // 统一加 mes 前缀
```

### 风险 3: MyBatis Mapper 找不到

**原因**: XML namespace 未更新

**检查**:
```xml
<mapper namespace="com.base.modules.mes.mapper.XxxMapper">
```

### 回退方案

**备份位置**:
- `base-boot-module-system-backup/`

**回退步骤**:
1. 停止应用
2. 恢复备份目录
3. 恢复启动类配置
4. 重新启动

---

## 📊 工作量估算

| 任务 | 文件数 | 预计时间 |
|------|--------|---------|
| 目录迁移 | ~89 | 30 分钟 |
| 包路径修改 | ~89 | 20 分钟 |
| 配置文件更新 | ~5 | 10 分钟 |
| 编译验证 | - | 10 分钟 |
| 启动测试 | - | 10 分钟 |
| API 测试 | - | 15 分钟 |
| **总计** | **~94** | **95 分钟** |

---

*文档版本：v2.0-REFACTOR*  
*创建日期：2026-03-29*  
*状态：准备执行*
