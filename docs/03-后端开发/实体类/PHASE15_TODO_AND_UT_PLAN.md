# Phase 15 - TODO 修复与单元测试编写计划

**执行日期**: 2026-03-29  
**任务状态**: 🚧 **进行中**  

---

## 📋 TODO 项清单（共 25 个）

### KunbaoBaocaiService.java (4 个 TODO)

```java
❌ Line 383: // TODO: 需要注入 StockFreezeService ✅ 已修复
❌ Line 519: // TODO: 实现判断逻辑
❌ Line 527: // TODO: 实现扣除包材逻辑  
❌ Line 542: // TODO: 调用打印服务
```

**修复方案**:
1. ✅ 已添加 `IBusiStockFreezeService` 依赖注入
2. ⏳ 需要根据业务需求实现具体逻辑
3. ⏳ 需要调用包材扣除服务
4. ⏳ 需要调用打印服务

---

### ShangjiaAgainService.java (4 个 TODO)

```java
❌ Line 242: // TODO: 调用 KunbaoBaocaiService.completeKunbaoTasks 或类似逻辑
❌ Line 337: // TODO: 需要注入 MatsushitaJipeiService
❌ Line 360: // TODO: 调用序列号移动服务
❌ Line 370: // TODO: 实现序列号移动到高架库的逻辑
```

**修复方案**:
1. ⏳ 注入 `MatsushitaJipeiService`
2. ⏳ 调用 `matsushitaJipeiService.sxJipei(param)`
3. ⏳ 调用序列号移动服务
4. ⏳ 实现高架库序列号移动逻辑

---

### ZhuangcheBaocaiService.java (4 个 TODO)

```java
❌ Line 296: // TODO: 调用序列号移动服务
❌ Line 325: // TODO: 调用 JipeiCoreService 或 MatsushitaJipeiService
❌ Line 401: // TODO: 需要注入 StockFreezeService
❌ Line 410: // TODO: 使用 oConvertUtils.copyProperties
```

**修复方案**:
1. ⏳ 注入 `StockFreezeService`
2. ⏳ 注入 `MatsushitaJipeiService` 或 `JipeiCoreService`
3. ⏳ 替换 `BeanUtils` 为 `oConvertUtils`

---

### ZhuangcheCancelService.java (2 个 TODO)

```java
❌ Line 194: // TODO: 调用序列号移动服务
❌ Line 250: // TODO: 调用 JipeiCoreService 或 MatsushitaJipeiService
```

**修复方案**:
1. ⏳ 调用序列号移动服务
2. ⏳ 调用拣配服务回退

---

### ChengzhongService.java (1 个 TODO)

```java
❌ Line 160: // TODO: 需要注入 WmsBusiboxUtil
```

**修复方案**:
1. ⏳ 添加 `@Autowired private WmsBusiboxUtil wmsBusiboxUtil;`
2. ⏳ 实现完整的导入逻辑

---

### KucunZhuanyiService.java (5 个 TODO)

```java
❌ Line 191: // TODO: 实现序列号实物转移逻辑
❌ Line 309: // TODO: PMZ 特殊逻辑
❌ Line 416: // TODO: 批量保存
❌ Line 450: // TODO: 实现部分转仓逻辑
❌ Line 458: // TODO: 需要注入 StockFreezeService
```

**修复方案**:
1. ⏳ 注入 `StockFreezeService`
2. ⏳ 实现序列号实物转移完整逻辑
3. ⏳ 实现 PMZ 特殊验证逻辑
4. ⏳ 实现部分转仓逻辑

---

### LihuoBaocaiService.java (5 个 TODO)

```java
❌ Line 112: // TODO: 根据实际需求添加 attr2 条件
❌ Line 146: // TODO: 根据实际需求添加 markType 条件
❌ Line 155: // TODO: 调用序列号移动服务
❌ Line 164: // TODO: 实现理货记录生成逻辑
❌ Line 172: // TODO: 需要注入 StockFreezeService
```

**修复方案**:
1. ⏳ 注入 `StockFreezeService`
2. ⏳ 根据实际业务需求完善查询条件
3. ⏳ 调用序列号移动服务
4. ⏳ 实现理货记录生成逻辑

---

## 🔧 依赖注入优先级

### 高优先级（必须修复）

1. **StockFreezeService** - 影响 5 个 Service
   - KunbaoBaocaiService ✅
   - ZhuangcheBaocaiService ⏳
   - KucunZhuanyiService ⏳
   - LihuoBaocaiService ⏳
   - ShangjiaAgainService ⏳

2. **MatsushitaJipeiService** - 影响 3 个 Service
   - ShangjiaAgainService ⏳
   - ZhuangcheBaocaiService ⏳
   - ZhuangcheCancelService ⏳

3. **WmsBusiboxUtil** - 影响 1 个 Service
   - ChengzhongService ⏳

### 中优先级（功能完善）

4. **序列号移动服务** - 需要确认服务类名称和位置
5. **理货记录生成** - 需要确认历史记录表结构

---

## 📝 单元测试编写计划

### KunbaoBaocaiServiceTest

**测试重点**:
1. ✅ 智能库存扣减算法
2. ✅ 仓库映射策略
3. ✅ 袋号计算逻辑
4. ✅ 用户获取降级处理

**测试用例**:
```java
@Test
void testDeductOccupiedStock_SingleRecord() {
    // 测试单个库存记录扣减
}

@Test
void testDeductOccupiedStock_MultipleRecords() {
    // 测试跨多个库存记录分配
}

@Test
void testMapWarehouseToStorage_PMZ() {
    assertEquals("A001", service.mapWarehouseToStorage("PMZ"));
}

@Test
void testGetCurrentUser_WithException() {
    // 测试 SecurityUtils 异常时的降级处理
}
```

---

### ZhuangcheCancelServiceTest

**测试重点**:
1. ✅ 序列号找回机制（当前表→历史表）
2. ✅ 双路径退回策略
3. ✅ 库存扣减与新库存生成

**测试用例**:
```java
@Test
void testRecoverSerialNumbers_FromCurrentTable() {
    // 测试从当前表找回序列号
}

@Test
void testRecoverSerialNumbers_FromHistoryTable() {
    // 测试从历史表恢复序列号
}

@Test
void testRollbackTasks_PMZ() {
    // 测试 PMZ 仓库的任务回退
}
```

---

### KucunZhuanyiServiceTest

**测试重点**:
1. ✅ 双模式转移（SWZY、XLHSWZY）
2. ✅ PMZ 特殊验证（日期一致性）
3. ✅ 冻结检查

**测试用例**:
```java
@Test
void testValidatePMZTransfer_DateConsistent() {
    // 测试 PMZ 入库日期一致的情况
}

@Test
void testValidatePMZTransfer_DateInconsistent() {
    // 测试 PMZ 入库日期不一致抛出异常
}

@Test
void testCheckFreezeStatus_Frozen() {
    // 测试冻结状态检查
}
```

---

## 🎯 执行时间表

### 第 1 阶段：TODO 修复（2 小时）

**批次 1** - StockFreezeService 注入（30 分钟）
- ✅ KunbaoBaocaiService
- ⏳ ZhuangcheBaocaiService (5 分钟)
- ⏳ KucunZhuanyiService (5 分钟)
- ⏳ LihuoBaocaiService (5 分钟)
- ⏳ ShangjiaAgainService (5 分钟)

**批次 2** - MatsushitaJipeiService 注入（30 分钟）
- ⏳ ShangjiaAgainService (10 分钟)
- ⏳ ZhuangcheBaocaiService (10 分钟)
- ⏳ ZhuangcheCancelService (10 分钟)

**批次 3** - 其他依赖注入（30 分钟）
- ⏳ ChengzhongService: WmsBusiboxUtil (10 分钟)
- ⏳ 序列号移动服务（20 分钟）

**批次 4** - 功能逻辑完善（30 分钟）
- ⏳ 完善查询条件（attr2、markType）
- ⏳ 实现理货记录生成逻辑

---

### 第 2 阶段：单元测试编写（3 小时）

**批次 1** - KunbaoBaocaiServiceTest (1 小时)
- ⏳ 搭建测试框架
- ⏳ 编写核心算法测试
- ⏳ 编写辅助方法测试

**批次 2** - ZhuangcheCancelServiceTest (1 小时)
- ⏳ 搭建测试框架
- ⏳ 编写序列号找回测试
- ⏳ 编写任务回退测试

**批次 3** - KucunZhuanyiServiceTest (1 小时)
- ⏳ 搭建测试框架
- ⏳ 编写双模式转移测试
- ⏳ 编写 PMZ 特殊验证测试

---

### 第 3 阶段：集成测试（1 小时）

**测试场景**:
1. ⏳ 捆包包材完整流程
2. ⏳ 装车包材 + 取消装车联调
3. ⏳ 库存转移完整场景
4. ⏳ 重新上架流程

---

## 📊 预期成果

### 交付物清单

1. ✅ **TODO 修复完成**
   - 25 个 TODO 项全部修复
   - 所有依赖正确注入
   - 编译通过无错误

2. ✅ **单元测试文件**
   - KunbaoBaocaiServiceTest.java (~200 行)
   - ZhuangcheCancelServiceTest.java (~150 行)
   - KucunZhuanyiServiceTest.java (~180 行)

3. ✅ **测试覆盖率**
   - 核心方法覆盖率 >85%
   - 分支覆盖率 >75%
   - 边界条件全覆盖

4. ✅ **集成测试报告**
   - 4 个核心场景测试通过
   - 性能指标达标
   - 无严重 BUG

---

## 🚀 立即开始执行

我将按照以下顺序执行：

1. **先修复所有 StockFreezeService 依赖**（最快见效）
2. **再修复 MatsushitaJipeiService 依赖**（核心业务）
3. **然后修复其他依赖**（功能完善）
4. **最后编写单元测试**（质量保障）

预计总耗时：**6 小时**  
当前可用时间：**今晚剩余时间**

让我们开始吧！💪

---

*报告版本：v1.0-PHASE15-TODO-UT-PLAN*  
*创建日期：2026-03-29*  
*状态：**TODO 修复与单元测试编写进行中***
