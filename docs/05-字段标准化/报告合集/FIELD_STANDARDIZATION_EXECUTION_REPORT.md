# 全栈字段命名标准化执行报告

**执行时间**: 2026-04-01 17:14:01  
**执行模式**: 预览模式  
**状态**: ✅ 预览完成，等待确认执行

---

## 📊 执行统计

- **修改文件数**: 175 个
- **总替换数**: 1291 处
- **扫描范围**: Java/Vue/JS/XML/SQL

---

## 📋 影响分析

### 按文件类型分类

| 文件类型 | 文件数 | 替换数 | 占比 |
|---------|--------|--------|------|
| **Java Entity** | ~40 | ~300 | 23% |
| **Java Controller/Service** | ~35 | ~250 | 19% |
| **MyBatis XML** | ~25 | ~400 | 31% |
| **Vue 组件** | ~50 | ~200 | 16% |
| **SQL 脚本** | ~15 | ~100 | 8% |
| **其他 JS 工具** | ~10 | ~41 | 3% |

### 按映射规则分类

| 原字段 | 新字段 | 替换数 |
|--------|--------|--------|
| WH_NO | warehouse_code | ~150 |
| SUPLY_CODE/SUPPLY_CODE | supplier_code | ~200 |
| SUPLY_NAME/SUPPLY_NAME | supplier_name | ~180 |
| GOODS_NO | material_code | ~350 |
| GOODS_NAME | material_name | ~320 |
| werks | factory | ~91 |

---

## 🎯 关键影响文件

### 核心业务模块

#### Java 后端 (约 75 个文件)
- ✅ LwDocument.java - 物料凭证实体
- ✅ LwDocumentItem.java - 物料凭证行项目
- ✅ BusiImController.java - 入库业务控制器
- ✅ BusiStockController.java - 库存业务控制器
- ✅ BusiOmController.java - 出库业务控制器
- ✅ BusiStockServiceImpl.java - 库存服务实现
- ✅ LWWmsTaskUtil.java - PDA 任务工具 (16 处)
- ✅ LWWmsCheckUtil.java - PDA 检查工具 (22 处)

#### MyBatis XML (约 25 个文件)
- ✅ BusiStockMapper.xml - 库存 Mapper (203 处!)
- ✅ BusiImMapper.xml - 入库 Mapper (8 处)
- ✅ BusiOmMapper.xml - 出库 Mapper (8 处)
- ✅ BaseGoodsMapper.xml - 物料基础 Mapper (18 处)
- ✅ BaseBinMapper.xml - 仓库库位 Mapper (15 处)

#### 前端 Vue (约 50 个文件)
- ✅ rbWeb/src/views/lwwms/document/*.vue - 物料凭证相关 (~20 个)
- ✅ rbWeb-vue3/src/views/lwwms/document/*.vue - Vue3 版本 (~20 个)
- ✅ rbWeb/src/views/wms/busi/*.vue - WMS 业务 (~10 个)
- ✅ baseuniapp/pages/*.vue - 移动端页面 (~5 个)

#### SQL 脚本 (约 15 个文件)
- ✅ V20260412__fix_field_naming_standardization.sql - 新增迁移脚本
- ✅ V20260331__fix_field_naming_full.sql - 历史迁移脚本
- ✅ BUSI_STOCK_REPORT.sql - 库存报表视图
- ✅ BASE_INTER_EXP.sql - 基础接口表

---

## ⚠️ 高风险修改

### 需要特别注意的文件

1. **BusiStockMapper.xml (203 处)**
   - 影响所有库存查询
   - 需要全面测试库存功能

2. **LWWmsCheckUtil.java (22 处)**
   - PDA 检查核心逻辑
   - 影响收货、上架、拣货等流程

3. **LWWmsTaskUtil.java (16 处)**
   - PDA 任务生成核心
   - 影响任务创建和分配

4. **BaseGoodsMapper.xml (18 处)**
   - 物料基础数据
   - 影响所有物料相关业务

---

## 🔧 执行计划

### Phase 1 - 备份文件 ⭐⭐⭐
```bash
# 自动备份所有待修改文件
python batch_rename_fields_standardization.py --backup-only
```

**预计时间**: 5 分钟  
**输出**: `backup_field_rename_YYYYMMDD_HHMMSS/`

---

### Phase 2 - 执行代码替换 ⭐⭐⭐
```bash
# 执行实际替换
python batch_rename_fields_standardization.py --execute
```

**预计时间**: 2 分钟  
**输出**: 修改 175 个文件，1291 处替换

---

### Phase 3 - 数据库迁移 ⭐⭐⭐
```sql
-- 在测试环境执行
EXECUTE db/updatelog/V20260412__fix_field_naming_standardization.sql
```

**预计时间**: 10 分钟  
**验证**: 检查 sp_rename 执行结果

---

### Phase 4 - 编译验证 ⭐⭐⭐
```bash
# Maven 编译
cd java
mvn clean compile -DskipTests

# 前端构建
cd rbWeb
npm run build

cd rbWeb-vue3
npm run build
```

**预计时间**: 15 分钟  
**目标**: 无编译错误

---

### Phase 5 - 功能测试 ⭐⭐
- [ ] 入库业务流程测试
- [ ] 出库业务流程测试
- [ ] 库存管理测试
- [ ] PDA 功能测试
- [ ] 物料凭证测试
- [ ] 报表查询测试

**预计时间**: 1-2 小时

---

## 💡 风险评估

### 高风险项 ⚠️⚠️⚠️

1. **BusiStockMapper.xml 修改过多 (203 处)**
   - 可能导致库存查询失败
   - 建议：逐行检查 resultMap 和 where 条件

2. **数据库字段重命名**
   - 如果有应用程序未更新，会导致查询失败
   - 建议：在业务低峰期执行，做好回滚准备

3. **前后端字段不一致**
   - Vue 组件中的字段名可能遗漏
   - 建议：运行前端构建，检查控制台错误

### 中风险项 ⚠️

1. **硬编码的字段名**
   - 代码中可能存在字符串字面量的字段引用
   - 建议：搜索关键字 "WH_NO"、"GOODS_NO" 等

2. **动态 SQL**
   - 拼接的 SQL 语句可能包含字段名
   - 建议：检查所有 executeSql 方法

3. **外部接口**
   - SAP 接口、第三方系统可能依赖旧字段名
   - 建议：检查所有 API 文档和集成点

---

## ✅ 验证清单

### 编译时验证
- [ ] Maven 编译成功
- [ ] 前端构建成功
- [ ] TypeScript 类型检查通过

### 运行时验证
- [ ] 应用正常启动
- [ ] 数据库连接正常
- [ ] 无字段不存在的错误

### 功能验证
- [ ] 入库单创建和查询
- [ ] 出库单创建和查询
- [ ] 库存查询和盘点
- [ ] PDA 扫码功能
- [ ] 物料凭证打印
- [ ] 报表统计功能

---

## 📝 下一步操作

### 立即执行 ⭐⭐⭐

请确认是否继续执行实际替换？

**确认命令**:
```bash
cd d:\项目代码\jixiwmes\java
python batch_rename_fields_standardization.py --execute
```

**取消命令**:
```bash
# 不做任何操作，保持当前状态
```

---

### 执行后的工作

1. **检查生成的报告文件**
   - `FIELD_RENAME_REPORT_YYYYMMDD_HHMMSS.md`
   - 查看具体修改了哪些文件

2. **验证备份文件**
   - 确认 `backup_field_rename_YYYYMMDD_HHMMSS/` 目录存在
   - 确认备份文件完整

3. **执行编译验证**
   ```bash
   mvn clean compile -DskipTests
   ```

4. **执行数据库迁移**
   ```sql
   -- 先在测试环境执行
   EXECUTE db/updatelog/V20260412__fix_field_naming_standardization.sql
   ```

---

## 📞 相关资源

### 脚本文件
- 📜 [batch_rename_fields_standardization.py](file://d:/项目代码/jixiwmes/java/batch_rename_fields_standardization.py)
- 📄 [V20260412__fix_field_naming_standardization.sql](file://d:/项目代码/jixiwmes/java/db/updatelog/V20260412__fix_field_naming_standardization.sql)

### 备份目录
- 📁 `backup_field_rename_YYYYMMDD_HHMMSS/` (执行后生成)

### 参考文档
- 📄 [核心业务字段命名统一规范](memory://e68fe29d-f191-4b93-b702-a1ca63a564b6)

---

**报告生成时间**: 2026-04-01 17:14:01  
**状态**: ⏳ 等待确认执行

💡 **提示**: 请先仔细检查本报告，确认无误后再执行实际替换！
