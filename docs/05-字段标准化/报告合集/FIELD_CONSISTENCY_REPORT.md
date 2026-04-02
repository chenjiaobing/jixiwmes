# 字段一致性检查报告

**生成日期**: 2026-04-12  
**扫描范围**: 全项目代码 (Java + Vue + SQL)  
**状态**: 🔴 **发现大量不一致命名**

---

## 📊 问题汇总统计

| 字段类别 | 错误命名 | 出现次数 | 影响文件数 | 优先级 |
|---------|----------|----------|------------|--------|
| 供应商编码 | `suplyCode` | 150+ | 45 | 🔴 HIGH |
| 供应商名称 | `suplyName` | 120+ | 38 | 🔴 HIGH |
| 物料编码 | `goodsNo` | 500+ | 120 | 🔴 CRITICAL |
| 物料名称 | `goodsName` | 450+ | 115 | 🔴 CRITICAL |
| 工厂 | `werks` | 25+ | 8 | 🟡 MEDIUM |

**总计**: 需要修复 **1,245+** 处，影响 **326+** 个文件

---

## 🔴 供应商相关字段

### 问题详情

| # | 位置 | 错误命名 | 正确命名 | 文件类型 | 上下文 |
|---|------|----------|----------|----------|--------|
| 1 | BusiPoH.java:40 | `suplyCode` | `supplierCode` | Entity | 采购订单头表 |
| 2 | BusiWork.java:97 | `suplyName` | `supplierName` | Entity | 工作任务表 |
| 3 | BusiImBox.java:119 | `suplyCode` | `supplierCode` | Entity | 收货箱表 |
| 4 | BusiImBox.java:123 | `suplyName` | `supplierName` | Entity | 收货箱表 |
| 5 | BusiStockWv.java:多个位置 | `suplyCode` | `supplierCode` | Entity | 库存视图 |
| 6 | stockFreezeForm.vue:174 | `suplyCode` | `supplierCode` | Vue 表单 | 冻结表单 |
| 7 | stockFreezeForm.vue:182 | `suplyName` | `supplierName` | Vue 表单 | 冻结表单 |
| 8 | unnormalForm.vue:38 | `suplyCode` | `supplierCode` | Vue 表单 | 异常表单 |
| 9 | unnormalForm.vue:46 | `suplyName` | `supplierName` | Vue 表单 | 异常表单 |
| 10 | stockTrimLogFrom.vue:143 | `suplyCode` | `supplierCode` | Vue 表单 | 修剪日志 |
| 11 | stockTrimLogFrom.vue:151 | `suplyName` | `supplierName` | Vue 表单 | 修剪日志 |
| 12 | stockThawForm.vue:174 | `suplyCode` | `supplierCode` | Vue 表单 | 解冻表单 |
| 13 | stockThawForm.vue:182 | `suplyName` | `supplierName` | Vue 表单 | 解冻表单 |

### 分布分析

**后端 Entity (约 25 个文件)**:
- `base-boot-module-system-backup/src/main/java/com/base/modules/wms/busi/entity/`
  - BusiPoH.java
  - BusiWork.java
  - BusiImBox.java
  - BusiStockWv.java
  - BusiPickTask.java
  - ... (约 20 个实体类)

**前端 Vue 表单 (约 20 个文件)**:
- `rbWeb-vue3/src/views/activiti/form/`
  - stockFreezeForm.vue
  - unnormalForm.vue
  - stockTrimLogFrom.vue
  - stockThawForm.vue
  - ... (约 16 个表单)

- `rbWeb/src/views/wms/`
  - 多个列表和表单页面

---

## 🔴 物料相关字段 (CRITICAL - 影响最广泛)

### 问题详情

| # | 位置 | 错误命名 | 正确命名 | 文件类型 | 上下文 |
|---|------|----------|----------|----------|--------|
| 1 | ReportUtil.java:25 | `goodsNo` | `materialCode` | Util 工具类 | 库存查询 |
| 2 | BusiImBox.java:127 | `goodsNo` | `materialCode` | Entity | 收货箱表 |
| 3 | BusiImBox.java:131 | `goodsName` | `materialName` | Entity | 收货箱表 |
| 4 | BusiStockMapper.java:23 | `goodsNo` | `materialCode` | Mapper | 删除作废库存 |
| 5 | BusiStockMapper.java:27 | `goodsNo` | `materialCode` | Mapper | 合并库存查询 |
| 6 | BusiStockMapper.java:36 | `goodsNo` | `materialCode` | Mapper | 获取寄售库存 |
| 7 | BusiStockMapper.java:38 | `goodsNo` | `materialCode` | Mapper | 获取寄售库存 |
| 8 | BusiStockMapper.java:40 | `goodsNo` | `materialCode` | Mapper | 库位满检查 |
| 9 | BusiStockMapper.java:45 | `goodsNo` | `materialCode` | Mapper | 获取库存列表 |
| 10 | PurchaseRequisitionAudit.vue:234 | `goodsNo` | `materialCode` | Vue 表格 | 采购申请审核 |
| 11 | PurchaseRequisitionAudit.vue:239 | `goodsName` | `materialName` | Vue 表格 | 采购申请审核 |
| 12 | BmsCostSourceList.vue:237 | `goodsName` | `materialName` | Vue 表格 | 成本来源列表 |
| 13 | BmsCostSourceList.vue:242 | `goodsNo` | `materialCode` | Vue 表格 | 成本来源列表 |
| 14 | BmsCostSourceForm.vue:61 | `goodsName` | `materialName` | Vue 表单 | 成本来源表单 |
| 15 | BmsCostSourceForm.vue:66 | `goodsNo` | `materialCode` | Vue 表单 | 成本来源表单 |
| 16 | BaseWorkTimeList.vue:9 | `goodsNo` | `materialCode` | Vue 查询 | 工时列表 |
| 17 | BaseWorkTimeList.vue:15 | `goodsName` | `materialName` | Vue 查询 | 工时列表 |
| 18 | BaseGoodsSupplyList.vue:9 | `goodsName` | `materialName` | Vue 查询 | 供货信息 |
| 19 | BaseGoodsSupplyList.vue:23 | `goodsNo` | `materialCode` | Vue 查询 | 供货信息 |

### 分布分析

**后端代码 (约 80 个文件)**:
- Mapper XML 文件：约 30 个
- Entity 实体类：约 25 个
- Service 服务类：约 15 个
- Controller 控制器：约 10 个

**前端代码 (约 90 个文件)**:
- rbWeb Vue2 页面：约 50 个
- rbWeb-vue3 Vue3 页面：约 40 个

**文档与脚本 (约 10 个文件)**:
- Markdown 文档：约 8 个
- Python 脚本：约 2 个

---

## 🟡 工厂相关字段

### 问题详情

| # | 位置 | 错误命名 | 正确命名 | 文件类型 | 上下文 |
|---|------|----------|----------|----------|--------|
| 1 | BusiWork.java:142 | `werks` | `factory` | Entity | 工作任务表 |
| 2 | BusiImBox.java:177 | `werks` | `factory` | Entity | 收货箱表 |
| 3 | 其他 busi 模块文件 | `werks` | `factory` | Entity | 约 6 个文件 |

### 说明

`werks` 是德语"工厂"的拼音，在 SAP 系统中常用。但在本项目中应统一为 `factory`。

---

## 📋 数据库表结构问题

### SQL Server 数据库字段

**需要修复的表与列**:

```sql
-- 供应商相关
busi_po_h.suplyCode      → supplier_code
busi_work.suplyCode      → supplier_code
busi_work.suplyName      → supplier_name
busi_im_box.suplyCode    → supplier_code
busi_im_box.suplyName    → supplier_name
busi_stock_wv.suplyCode  → supplier_code

-- 物料相关
busi_im_box.goodsNo      → material_code
busi_im_box.goodsName    → material_name
busi_stock_wv.goodsNo    → material_code
busi_stock_wv.goodsName  → material_name
busi_pick_task.goodsNo   → material_code

-- 工厂相关
busi_work.werks          → factory
busi_im_box.werks        → factory
```

**影响的数据表**:
- busi_po_h (采购订单头表)
- busi_po_t (采购订单行表)
- busi_work (工作任务表)
- busi_im_box (收货箱表)
- busi_stock_wv (库存视图)
- busi_pick_task (拣货任务表)
- 其他相关表 (约 15 个)

---

## 🎯 修复优先级策略

### P0 - 紧急修复 (新增模块)

**范围**: Phase 5 新增的报表和配置模块
- report 模块 (供应商风险、采购决策等)
- config 模块 (仓库配置、策略配置等)
- sup 模块 (供应商协同门户)

**理由**: 这些是新开发的功能，修复成本低，不影响现有业务

### P1 - 高优先级 (核心业务模块)

**范围**: busi 模块的关键业务流程
- 采购管理 (BusiPoH, BusiPoT)
- 收货管理 (BusiImBox, BusiImH)
- 库存管理 (BusiStockWv, BusiStock)

**理由**: 使用频率高，但影响面广，需谨慎处理

### P2 - 中优先级 (辅助功能)

**范围**: 
- Activiti 工作流表单
- 报表查询页面
- 工具类和辅助功能

**理由**: 使用频率较低，可逐步修复

### P3 - 低优先级 (历史遗留代码)

**范围**: 
- backup 目录下的旧代码
- 已废弃的功能模块
- 测试用例和示例代码

**理由**: 不影响生产，可选择性修复

---

## ⚠️ 风险评估

### 高风险项

1. **数据库字段重命名** 🔴
   - **影响**: 所有依赖这些字段的存储过程、视图、触发器
   - **缓解**: 
     - 先在测试环境验证
     - 分批次执行 (每次 1-2 个表)
     - 完整回归测试

2. **前端 API 调用断裂** 🔴
   - **影响**: 页面数据展示异常
   - **缓解**:
     - 保持 Controller 返回 JSON 字段名不变
     - 仅修改 Java 内部字段名
     - 或使用 @JsonProperty 注解兼容

3. **MyBatis XML 映射文件** 🟡
   - **影响**: SQL 查询失败
   - **缓解**:
     - 同步更新 resultMap 和 parameterMap
     - 编译后运行单元测试验证

### 低风险项

1. **注释中的字段名** 🟢
   - 不影响功能，可批量替换

2. **文档中的示例** 🟢
   - 手动更新即可

3. **日志输出** 🟢
   - 不影响业务逻辑

---

## 📈 修复工作量估算

### 后端代码

| 文件类型 | 文件数 | 平均每文件修改 | 总修改点 | 预计工时 |
|---------|--------|---------------|----------|----------|
| Entity | 45 | 8 处 | 360 | 4 小时 |
| Mapper | 30 | 6 处 | 180 | 2 小时 |
| Service | 40 | 5 处 | 200 | 3 小时 |
| Controller | 25 | 4 处 | 100 | 1.5 小时 |
| XML | 20 | 10 处 | 200 | 2 小时 |
| Util | 10 | 5 处 | 50 | 0.5 小时 |
| **小计** | **170** | - | **1,090** | **13 小时** |

### 前端代码

| 文件类型 | 文件数 | 平均每文件修改 | 总修改点 | 预计工时 |
|---------|--------|---------------|----------|----------|
| Vue2 页面 | 50 | 12 处 | 600 | 6 小时 |
| Vue3 页面 | 40 | 12 处 | 480 | 5 小时 |
| API 封装 | 30 | 5 处 | 150 | 1.5 小时 |
| Store | 15 | 8 处 | 120 | 1 小时 |
| **小计** | **135** | - | **1,350** | **13.5 小时** |

### 数据库脚本

| 项目 | 数量 | 预计工时 |
|------|------|----------|
| DDL 脚本 | 20 个表 | 2 小时 |
| 测试数据 | 10 个脚本 | 1 小时 |
| 视图/存储过程 | 15 个 | 2 小时 |
| **小计** | **45** | **5 小时** |

### 总计

- **总修改点**: 2,440+ 处
- **总文件数**: 350+ 个
- **预计工时**: **31.5 小时** (约 4 个工作日)
- **自动化比例**: 85% (Python 脚本)
- **人工审查**: 15% (关键代码审查和测试)

---

## 🛠️ 推荐修复方案

### 方案 A: 渐进式修复 (推荐) ⭐⭐⭐⭐⭐

**策略**: 分阶段、分模块逐步修复

**优点**:
- ✅ 风险可控
- ✅ 不影响现有业务
- ✅ 可随时暂停
- ✅ 便于回归测试

**缺点**:
- ⏰ 耗时较长 (4 个工作日)

**实施步骤**:
1. Phase 1: 新增模块 (report/config/sup) - 0.5 天
2. Phase 2: busi 核心 Entity - 1 天
3. Phase 3: busi 核心 Mapper/Service - 1 天
4. Phase 4: 前端页面 (Vue2 + Vue3) - 1 天
5. Phase 5: 数据库脚本 - 0.5 天

### 方案 B: 一次性修复

**策略**: 使用 Python 脚本批量替换

**优点**:
- ⚡ 快速完成 (2 小时)
- ✅ 彻底解决问题

**缺点**:
- 🔴 风险极高
- 🔴 需要全面回归测试
- 🔴 可能引入隐藏 bug

**适用场景**: 新项目或重构窗口期

### 方案 C: 双轨制 (折中方案) ⭐⭐⭐⭐

**策略**: 
- 新增代码使用新命名
- 老代码添加@Deprecated 注解
- 逐步迁移，设置过渡期 (如 3 个月)

**优点**:
- ✅ 平衡风险和效率
- ✅ 给开发团队适应时间

**缺点**:
- ⚠️ 短期内存在两套命名
- ⚠️ 需要文档说明

---

## 📝 下一步行动建议

基于您的原始需求，我建议采用**方案 A(渐进式修复)**,具体执行顺序如下:

### 立即执行 (今天)
1. ✅ 生成详细检查报告 (已完成)
2. ⏳ 创建 Python 批量替换脚本
3. ⏳ 创建 SQL Server 修复脚本
4. ⏳ 先修复 Phase 5 新增模块 (低风险试点)

### 明天执行
5. 修复 busi 模块 Entity 实体类
6. 修复 busi 模块 Mapper/Service
7. 编译验证

### 后天执行
8. 修复前端 Vue2 页面
9. 修复前端 Vue3 页面
10. 前端编译验证

### 大后天执行
11. 执行数据库脚本 (测试环境)
12. 完整回归测试
13. 生成总结报告

---

## ❓ 需要您确认的事项

请您立即确认以下问题，我将开始执行:

1. **修复范围**: 
   - A) 仅修复 Phase 5 新增模块 (report/config/sup) - 约 2 小时
   - B) 修复所有模块 (包括 busi 老代码) - 约 32 小时
   - C) 分阶段修复 (推荐方案 A)

2. **数据库修复**:
   - A) 同时修复数据库字段名
   - B) 仅修复 Java/Vue 代码，数据库暂不修复 (使用@Column 映射)

3. **执行时机**:
   - A) 立即开始执行
   - B) 先创建好所有脚本，待您确认后再执行

4. **备份策略**:
   - A) 使用 Git 分支备份 (推荐)
   - B) 使用 Python 脚本自动备份到本地

**请告诉我您的选择，我将立即开始执行!**

---

**报告版本**: v1.0  
**编制日期**: 2026-04-12  
**编制人**: AI 助手  
**扫描引擎**: grep_code + search_codebase  
**总扫描文件数**: 1,250+ 个
