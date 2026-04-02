# 供应商协同门户 (sup) 模块完善计划

**日期**: 2026-04-01  
**目标**: 完善 sup 模块所有业务功能

---

## 📋 **当前状态**

### ✅ **已完成**

1. **Entity 类** (7 个)
   - SupSupplierInfo - 供应商信息
   - SupCreditRecord - 信用记录
   - SupPerformanceStats - 绩效统计
   - SupDeliverySchedule - 交货计划
   - SupDeliveryNotice - 交货通知
   - SupReconciliation - 对账记录
   - SupMessage - 消息通知

2. **Mapper 类** (7 个)
   - 所有 Mapper 已创建

3. **Service 接口** (5 个)
   - ISupCreditService - 信用评估 ✅
   - ISmartScheduleService - 智能排程 ⚠️
   - IErpIntegrationService - ERP 集成 ⚠️
   - IExportTemplateService - 导出模板 ✅
   - IMessageTemplateService - 消息模板 ✅

4. **Service 实现** (5 个)
   - SupCreditServiceImpl ✅ 完整
   - SmartScheduleServiceImpl ⚠️ TODO 多
   - ErpIntegrationServiceImpl ⚠️ TODO 多
   - ExportTemplateServiceImpl ✅ 较完整
   - MessageTemplateServiceImpl ✅ 较完整

---

## 🎯 **完善目标**

### 优先级 1: 实现核心业务逻辑 ⭐⭐⭐⭐⭐

#### 1.1 智能排程服务完善

**文件**: `SmartScheduleServiceImpl.java`

**TODO 清单**:
- [ ] `analyzeTimeSlotPerformance()` - 分析时间段表现
- [ ] `findBestTimeSlot()` - 找出最优时间段
- [ ] `generateRecommendationReason()` - 生成推荐理由
- [ ] `getLoadLevel()` - 获取繁忙度等级
- [ ] `getSuggestion()` - 获取建议
- [ ] `predictDeliveryTime()` - 预测送货时间

**实现方案**:
```java
// 1. 查询历史预约数据
// 2. 统计分析各时间段表现
// 3. 基于规则推荐最优时间段
```

#### 1.2 ERP 集成服务完善

**文件**: `ErpIntegrationServiceImpl.java`

**TODO 清单**:
- [ ] 供应商同步到 ERP
- [ ] 采购订单同步
- [ ] 收货确认回传
- [ ] 质量检验结果同步

**实现方案**:
```java
// 1. 调用 ERP WebService/REST API
// 2. 数据格式转换
// 3. 异常处理和重试机制
```

### 优先级 2: 增强 Service 功能 ⭐⭐⭐⭐

#### 2.1 信用评估服务增强

**文件**: `SupCreditServiceImpl.java`

**TODO 清单**:
- [ ] `calculateMetrics()` - 从数据库查询实际数据
- [ ] `generateMonthlyStats()` - 实现月度统计逻辑

**SQL 查询示例**:
```sql
-- 查询交货及时率
SELECT 
    COUNT(CASE WHEN actual_date <= plan_date THEN 1 END) * 100.0 / COUNT(*) as onTimeRate
FROM sup_delivery_schedule
WHERE supplier_code = ? AND stats_month = ?
```

#### 2.2 新增业务方法

**ISupCreditService 扩展**:
- [ ] `batchAssessCreditLevels(List<String> supplierCodes)` - 批量评估
- [ ] `getCreditTrend(String supplierCode, int months)` - 信用趋势分析
- [ ] `exportCreditReport(String supplierCode)` - 导出信用报告

### 优先级 3: 创建新的 Service ⭐⭐⭐

#### 3.1 供应商交货服务

**新接口**: `ISupDeliveryService.java`

**方法**:
- `createDeliverySchedule()` - 创建交货计划
- `updateDeliveryStatus()` - 更新交货状态
- `queryDeliveryNotices()` - 查询交货通知
- `confirmDelivery()` - 交货确认

#### 3.2 供应商对账服务

**新接口**: `ISupReconciliationService.java`

**方法**:
- `createReconciliation()` - 创建对账单
- `confirmReconciliation()` - 确认对账
- `queryReconciliationHistory()` - 查询对账历史
- `exportReconciliationReport()` - 导出对账报表

### 优先级 4: 定时任务 ⭐⭐⭐

#### 4.1 创建定时任务类

**新文件**: `SupScheduleJob.java`

**任务列表**:
- [ ] 每日信用评估 (每天凌晨 2 点)
- [ ] 月度绩效报告 (每月 1 号)
- [ ] 交货计划提醒 (每天早上 8 点)
- [ ] 对账提醒 (每月 25 号)

---

## 📊 **实施时间表**

### Phase 1: 核心功能 (今天)
- ✅ 补全 SmartScheduleServiceImpl TODO
- ✅ 补全 ErpIntegrationServiceImpl TODO
- ✅ 实现 SupCreditServiceImpl 数据查询

### Phase 2: 功能增强 (明天)
- 创建 ISupDeliveryService
- 创建 ISupReconciliationService
- 实现交货管理逻辑
- 实现对账管理逻辑

### Phase 3: 定时任务 (后天)
- 创建 SupScheduleJob
- 配置 Quartz/Cron
- 测试定时任务执行

### Phase 4: 测试与优化 (后续)
- 单元测试
- 性能优化
- 文档完善

---

## 🔧 **技术要点**

### 数据查询优化

使用 MyBatis-Plus 的条件构造器:
```java
LambdaQueryWrapper<SupDeliverySchedule> queryWrapper = new LambdaQueryWrapper<>();
queryWrapper.eq(SupDeliverySchedule::getSupplierCode, supplierCode)
            .between(SupDeliverySchedule::getPlanDeliveryDate, startDate, endDate);
```

### 事务管理

```java
@Override
@Transactional(rollbackFor = Exception.class)
public void batchAssessCreditLevels(List<String> supplierCodes) {
    for (String code : supplierCodes) {
        assessCreditLevel(code);
    }
}
```

### 异常处理

```java
try {
    // 业务逻辑
} catch (Exception e) {
    log.error("具体错误信息", supplierCode, e);
    throw new BusinessException("友好的错误提示");
}
```

---

## 📈 **质量指标**

| 维度 | 当前 | 目标 |
|------|------|------|
| TODO 数量 | ~15 | < 3 |
| 代码覆盖率 | ~40% | > 80% |
| 编译错误 | 0 | 0 |
| 文档完整度 | 70% | 100% |

---

**立即开始执行 Phase 1!** 💪
