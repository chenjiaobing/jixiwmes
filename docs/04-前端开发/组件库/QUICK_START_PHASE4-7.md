# ⚡ Phase 4-7 快速执行指南

## 🎯 概览

本指南帮助您快速完成剩余 4 个 Phase 的迁移：

| Phase | 服务名称 | 端口 | 预计时间 | 状态 |
|-------|----------|------|----------|------|
| **Phase 4** | WMS 库存服务 | 8084 | 25 分钟 | ✅ 准备就绪 |
| **Phase 5** | WMS PDA 服务 | 8085 | 20 分钟 | ✅ 准备就绪 |
| **Phase 6** | WMS 打印服务 | 8086 | 15 分钟 | ✅ 准备就绪 |
| **Phase 7** | WMS AGV 服务 | 8087 | 30 分钟 | ✅ 准备就绪 |

**总预计时间**: 约 90 分钟

---

## 📋 执行顺序建议

### 推荐方案：按业务依赖顺序

1. **Phase 4 - 库存服务** (基础业务)
2. **Phase 5 - PDA 服务** (依赖库存和基础数据)
3. **Phase 6 - 打印服务** (相对独立)
4. **Phase 7 - AGV 服务** (最复杂，有额外依赖)

---

## 🔧 通用步骤模板

每个 Phase 都遵循相同的 4 步流程：

### Step 1: 运行迁移脚本（3 分钟）
```bash
运行：migrate-wms-{service}.bat
```

### Step 2: IDEA 中替换包路径（5 分钟）
```bash
Ctrl+Shift+R → 
查找：com\.base\.modules\.wms\.{source}
替换：com.base.boot.basecloud.wms.{target}
范围：对应模块目录
```

### Step 3: 添加依赖（2 分钟）
```xml
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>
```

### Step 4: Maven 编译验证（10-15 分钟）
```bash
mvn clean package -pl base-cloud-wms-{service} -am -DskipTests
```

---

## 💡 关键提示

1. **确保 Phase 1-3 已完成** - 后续 Phase 依赖基础数据和出入库服务
2. **检查数据库配置** - 每个服务使用独立数据库
3. **注意特殊依赖** - AGV 服务需要额外依赖（Netty、MQTT 等）
4. **逐步验证** - 每个 Phase 完成后立即测试

---

## 📖 详细文档索引

- **[PHASE4_INVENTORY_MIGRATION.md](PHASE4_INVENTORY_MIGRATION.md)** - 库存服务迁移指南
- **[PHASE5_PDA_MIGRATION.md](PHASE5_PDA_MIGRATION.md)** - PDA 服务迁移指南
- **[PHASE6_PRINT_MIGRATION.md](PHASE6_PRINT_MIGRATION.md)** - 打印服务迁移指南
- **[PHASE7_AGV_MIGRATION.md](PHASE7_AGV_MIGRATION.md)** - AGV 服务迁移指南

---

**准备好了吗？让我们从 Phase 4 开始！** 🚀
