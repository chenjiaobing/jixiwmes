# MES 模块合并到 System - 快速完成指南

**日期**: 2026-03-29  
**当前状态**: 🔄 **代码已迁移，待完成配置整合**  

---

## ✅ 已完成的工作

### Phase R1: 准备与备份 ✓
- ✅ 分析了两个模块的结构
- ✅ 创建了完整备份（`base-boot-module-mes-backup`、`base-boot-module-system-backup`）

### Phase R2: 代码迁移 ✓
- ✅ 创建了 MES 子目录结构
- ✅ 复制了所有 Java 源代码文件到 `system/mes/` 目录
  - Controller: 12 个文件 → `system/mes/controller/`
  - Domain: 19 个文件 → `system/mes/domain/`
  - Mapper: 10 个文件 → `system/mes/mapper/`
  - Service: 24 个文件 → `system/mes/service/`
  - 其他工具类：~30 个文件

---

## ⏳ 待完成的工作（需要手动处理）

### Task 1: 批量修改包路径

**目标**: 将所有迁移文件的包路径从 `com.base.modules.system.mes.*` 改为 `com.base.modules.system.mes.*`

**需要修改的文件**（约 89 个 Java 文件）:

```bash
# 在以下目录中搜索和替换：
D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\system\mes\
```

**替换规则**:
1. **package 声明**:
   ```java
   // 原路径
   package com.base.modules.system.mes.controller;
   
   // 新路径
   package com.base.modules.system.mes.controller;
   ```

2. **import 语句** (MES 模块内部引用):
   ```java
   // 原来
   import com.base.modules.system.mes.domain.ProWorkorder;
   import com.base.modules.system.mes.service.IProWorkorderService;
   
   // 修改为
   import com.base.modules.system.mes.domain.ProWorkorder;
   import com.base.modules.system.mes.service.IProWorkorderService;
   ```

**推荐工具**: 使用 IDEA 的 **Replace in Path** 功能（Ctrl+Shift+R）

**操作步骤**:
1. 打开 IDEA
2. 按 `Ctrl+Shift+R` 打开全局替换
3. 搜索范围：`D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\system\mes`
4. 替换:
   - Find: `com.base.modules.system.mes.`
   - Replace: `com.base.modules.system.mes.`
5. 点击 "Replace All"

---

### Task 2: 统一 Controller Bean 名称

**目标**: 为所有 Controller 添加显式 Bean 名称，避免与 WMS 模块冲突

**需要修改的文件**: `system/mes/controller/*.java` (12 个文件)

**修改示例**:
```java
// 修改前
@Api(tags = "生产工单管理")
@RestController
@RequestMapping("/mes/workorder")
public class ProWorkorderController extends BaseController {

// 修改后
@Api(tags = "生产工单管理")
@RestController("mesProWorkorderController")
@RequestMapping("/mes/workorder")
public class ProWorkorderController extends BaseController {
```

**完整的 Bean 名称列表**:
| Controller 类名 | Bean 名称 |
|----------------|-----------|
| AdvancedApsController | mesAdvancedApsController |
| ApsScheduleController | mesApsScheduleController |
| BaseBomController | mesBaseBomController |
| BaseBomCostController | mesBaseBomCostController |
| BomWorkflowController | mesBomWorkflowController |
| EquipmentMaintenanceController | mesEquipmentMaintenanceController |
| MesAnalysisController | mesMesAnalysisController |
| ProFeedbackController | mesProFeedbackController |
| ProTaskController | mesProTaskController |
| ProWorkorderController | mesProWorkorderController |
| ProductionTraceabilityController | mesProductionTraceabilityController |
| QualityManagementController | mesQualityManagementController |

---

### Task 3: 迁移 MyBatis XML 文件

**源目录**: 
```
D:\项目代码\jixiwmes\java\base-boot-module-mes\src\main\resources\mapper\
```

**目标目录**:
```
D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\resources\mapper\mes\
```

**操作步骤**:
1. 创建目标目录
2. 复制所有 `*.xml` 文件
3. 检查 XML 中的 namespace 是否需要调整

---

### Task 4: 迁移数据库脚本

**源目录**:
```
D:\项目代码\jixiwmes\java\base-boot-module-mes\db\
```

**目标位置**:
```
D:\项目代码\jixiwmes\java\base-boot-module-system\db\mes\
```

**SQL 脚本清单**:
- mes_base_bom.sql
- mes_pro_workorder.sql
- mes_pro_task.sql
- mes_quality_inspection.sql
- 等 9 个 SQL 文件

---

### Task 5: 整合 Maven 依赖

**文件**: `base-boot-module-system/pom.xml`

**需要添加的 MES 特有依赖**:

```xml
<!-- KTG-MES Common (新增) -->
<dependency>
    <groupId>com.base</groupId>
    <artifactId>ktg-common</artifactId>
    <version>3.8.2</version>
</dependency>

<!-- Hutool 工具类（版本升级） -->
<dependency>
    <groupId>cn.hutool</groupId>
    <artifactId>hutool-core</artifactId>
    <version>5.8.16</version>
</dependency>

<!-- Guava（新增） -->
<dependency>
    <groupId>com.google.guava</groupId>
    <artifactId>guava</artifactId>
    <version>31.1-jre</version>
</dependency>

<!-- BeanUtils（新增） -->
<dependency>
    <groupId>commons-beanutils</groupId>
    <artifactId>commons-beanutils</artifactId>
    <version>1.9.4</version>
</dependency>

<!-- IO 工具（新增） -->
<dependency>
    <groupId>commons-io</groupId>
    <artifactId>commons-io</artifactId>
    <version>2.11.0</version>
</dependency>

<!-- Excel 处理（新增） -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>4.1.2</version>
</dependency>

<!-- Redisson（新增） -->
<dependency>
    <groupId>org.redisson</groupId>
    <artifactId>redisson</artifactId>
    <version>3.17.1</version>
</dependency>

<!-- WebSocket（新增） -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- Quartz 定时任务（新增） -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-quartz</artifactId>
</dependency>
```

**注意**: Activiti 依赖已经在 System 模块中存在（版本 2.2.0），无需重复添加。

---

### Task 6: 更新 Nacos 配置

**文件**: `base-dev-mssql.yaml` (在 Nacos 控制台中)

**需要确认的配置项**:

```yaml
mybatis-plus:
  mapper-locations: |
    classpath*:org/jeecg/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/system/mes/mapper/**/*.xml  # ← 新增

type-aliases-package: com.base.modules.system.mes.domain,com.base.modules.**.domain  # ← 已包含

mes:
  production:
    default-factory-code: FACTORY001
    default-workshop-code: WORKSHOP001
    workorder-timeout: 120
  quality:
    default-inspection-plan: PLAN001
  equipment:
    default-maintenance-plan: MAINT_PLAN001
```

---

## 🚀 验证步骤

### Step 1: 编译验证

```bash
cd D:\项目代码\jixiwmes\java\base-boot-module-system
mvn clean compile
```

**预期结果**: BUILD SUCCESS

**常见问题**:
1. **找不到符号**: 检查 import 语句是否都已更新
2. **循环依赖**: 检查是否有跨模块的循环引用
3. **版本冲突**: 检查 Maven 依赖树

### Step 2: 启动测试

在 IDEA 中启动 `BaseSystemCloudApplication` 或对应的微服务启动类

**观察日志**:
- ✅ 没有 Bean 定义冲突
- ✅ MES 相关的 Controller 成功映射
- ✅ MyBatis Mapper 成功加载
- ✅ 应用正常启动

### Step 3: API 测试

访问 Swagger UI: `http://localhost:9001/doc.html`

**检查接口文档**:
- ✅ 生产工单管理 (`/mes/workorder/**`)
- ✅ 质量管理 (`/mes/quality/**`)
- ✅ APS 排程 (`/mes/aps/**`)
- ✅ BOM 管理 (`/mes/md/bom/**`)
- ✅ 设备维护 (`/mes/equipment/maintenance/**`)

---

## 📊 工作量估算

| 任务 | 预计时间 | 难度 |
|------|---------|------|
| 批量修改包路径 | 15 分钟 | ⭐ |
| 统一 Bean 命名 | 10 分钟 | ⭐ |
| 迁移 XML 文件 | 5 分钟 | ⭐ |
| 迁移 SQL 脚本 | 5 分钟 | ⭐ |
| 整合 Maven 依赖 | 20 分钟 | ⭐⭐ |
| 更新 Nacos 配置 | 10 分钟 | ⭐⭐ |
| 编译验证 | 10 分钟 | ⭐⭐⭐ |
| 启动测试 | 15 分钟 | ⭐⭐⭐ |
| **总计** | **90 分钟** | - |

---

## ⚠️ 注意事项

1. **备份！备份！备份！**
   - 已在 `base-boot-module-mes-backup` 和 `base-boot-module-system-backup` 备份
   
2. **使用 IDEA 的重构功能**
   - Refactor → Rename Package (更安全)
   - Replace in Path (批量替换)
   
3. **逐步验证**
   - 每完成一个任务就编译一次
   - 不要一次性改完再验证

4. **保持 API 路径不变**
   - `@RequestMapping("/mes/workorder")` 保持不变
   - 只改包路径和 Bean 名称

---

## 📚 相关文档

- [MES_MERGE_REPORT.md](file://d:\项目代码\jixiwmes\java\MES_MERGE_REPORT.md) - 详细合并报告
- [MES_BEAN_CONFLICT_FIX.md](file://d:\项目代码\jixiwmes\java\MES_BEAN_CONFLICT_FIX.md) - Bean 名称冲突修复
- [MES_GATEWAY_ROUTE_CHECK.md](file://d:\项目代码\jixiwmes\java\MES_GATEWAY_ROUTE_CHECK.md) - Gateway 路由检查

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*状态：代码已迁移，待完成配置整合*

**🎯 下一步：按照本指南逐项完成配置整合工作！**
