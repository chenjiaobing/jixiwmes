# LWWmsCheckUtil.java Phase 6+ 重构计划

**创建日期**: 2026-03-29  
**文件路径**: `java/base-boot-module-system/src/main/java/com/base/modules/lwwms/pdaapi/LWWmsCheckUtil.java`

---

## 📊 当前状态分析

### 已完成拆分（Phase 1-5）✅

**已移除的方法**:
- ✅ beforeSavecheck (850 行) → 拆分为 3 个 Validator
- ✅ afterSave (~500 行) → AfterSaveService
- ✅ tuiku (~50 行) → TuiKuService
- ✅ banhao (~100 行) → BanHaoService
- ✅ xiajia (~400 行) → XiaJiaService
- ✅ sxlihuobaocun (~700 行) → LiHuoService
- ✅ sxkunbaobaocun (~540 行) → KunBaoService

### 待拆分方法分析

#### 1. **QM 相关方法** (预计 300+ 行)

**方法列表**:
- `qmsave(ApiEntity apiEntity)` - 146 行
- `qcpd(ApiEntity apiEntity)` - 13 行

**建议**: 创建 `QmService.java`

#### 2. **IM 相关方法** (预计 200+ 行)

**方法列表**:
- `imAct(ApiEntity apiEntity)` - 84 行

**建议**: 创建 `ImService.java` 或合并到现有服务

#### 3. **OM 相关方法** (预计 300+ 行)

**方法列表**:
- `om(ApiEntity apiEntity)` - 218 行

**建议**: 创建 `OmService.java`

#### 4. **库存更新方法** (预计 400+ 行)

**方法列表**:
- `updateStock(...)` - 185 行
- `updateStockSx(...)` - 265 行

**建议**: 创建 `StockUpdateService.java`

#### 5. **配送相关方法** (预计 200+ 行)

**方法列表**:
- `jipei(ApiEntity apiEntity)` - 168 行
- `SXjipei(ApiEntity apiEntity)` - 106 行

**建议**: 创建 `PeisongService.java`

#### 6. **序列号移动方法** (预计 500+ 行)

**方法列表**:
- `sxxuliehaoyidong(...)` - 47 行
- `sxxuliehaoyidong2(...)` - 35 行
- `sxxuliehaoyidong3(...)` - 47 行

**建议**: 创建 `SerialMoveService.java`

#### 7. **收货复合方法** (预计 100+ 行)

**方法列表**:
- `sxshouhuofuhe(ApiEntity apiEntity)` - 43 行

**建议**: 创建 `ShouhuoFuheService.java`

#### 8. **上架方法** (预计 200+ 行)

**方法列表**:
- `sxshangjia(ApiEntity apiEntity)` - 164 行

**建议**: 创建 `ShangjiaService.java`

#### 9. **查询可用库位** (预计 150+ 行)

**方法列表**:
- `sxchaxunkeyongchangwei(String query02)` - 125 行

**建议**: 创建 `KuCWeiQueryService.java`

#### 10. **下架报存方法** (预计 400+ 行)

**方法列表**:
- `SXxiajiabaocun(ApiEntity apiEntity)` - 418 行

**建议**: 创建 `XiajiaBaocunService.java`

#### 11. **捆包任务完成** (预计 200+ 行)

**方法列表**:
- `SXkunbaorenwuwancheng(...)` - 124 行

**建议**: 创建 `KunbaoTaskService.java`

#### 12. **容材放贷方法** (预计 50+ 行)

**方法列表**:
- `sxRCFangdai(ApiEntity apiEntity)` - 32 行

**建议**: 合并到相关服务

#### 13. **装车报存方法** (预计 200+ 行)

**方法列表**:
- `SXzhuangchebaocun(ApiEntity apiEntity)` - 174 行
- `SXquxiaozhuangche(ApiEntity apiEntity)` - 156 行

**建议**: 创建 `ZhuangcheService.java`

#### 14. **捆包解捆方法** (预计 200+ 行)

**方法列表**:
- `SXkunbaojiekun(ApiEntity apiEntity)` - 160 行

**建议**: 创建 `KunbaoJiekunService.java`

#### 15. **下架退回方法** (预计 200+ 行)

**方法列表**:
- `SXxiajiatuihui(ApiEntity apiEntity)` - 150 行

**建议**: 创建 `XiajiaTuihuiService.java`

---

## 🎯 Phase 6 优先级排序

### 高优先级（核心业务）⭐⭐⭐⭐⭐

1. **StockUpdateService** - 库存更新是核心功能
2. **XiajiaBaocunService** - 下架报存使用频繁
3. **ShangjiaService** - 上架业务
4. **ZhuangcheService** - 装车业务

### 中优先级（重要业务）⭐⭐⭐⭐

5. **PeisongService** - 配送相关
6. **SerialMoveService** - 序列号移动
7. **KunbaoJiekunService** - 捆包解捆
8. **XiajiaTuihuiService** - 下架退回

### 低优先级（辅助功能）⭐⭐⭐

9. **QmService** - 质量管理
10. **ImService** - IM 相关
11. **OmService** - OM 相关
12. **KuCWeiQueryService** - 库位查询
13. **ShouhuoFuheService** - 收货复核
14. **KunbaoTaskService** - 捆包任务

---

## 📝 Phase 6 执行计划

### 第一步：创建 StockUpdateService ⭐⭐⭐⭐⭐

**源方法**:
- `updateStock(...)` - 185 行
- `updateStockSx(...)` - 265 行

**目标文件**: `src/main/java/com/base/modules/lwwms/pdaapi/services/StockUpdateService.java`

**预计代码量**: ~500 行

### 第二步：创建 XiajiaBaocunService ⭐⭐⭐⭐⭐

**源方法**:
- `SXxiajiabaocun(ApiEntity apiEntity)` - 418 行

**目标文件**: `src/main/java/com/base/modules/lwwms/pdaapi/services/XiajiaBaocunService.java`

**预计代码量**: ~450 行

### 第三步：创建 ShangjiaService ⭐⭐⭐⭐⭐

**源方法**:
- `sxshangjia(ApiEntity apiEntity)` - 164 行

**目标文件**: `src/main/java/com/base/modules/lwwms/pdaapi/services/ShangjiaService.java`

**预计代码量**: ~200 行

### 第四步：创建 ZhuangcheService ⭐⭐⭐⭐

**源方法**:
- `SXzhuangchebaocun(ApiEntity apiEntity)` - 174 行
- `SXquxiaozhuangche(ApiEntity apiEntity)` - 156 行

**目标文件**: `src/main/java/com/base/modules/lwwms/pdaapi/services/ZhuangcheService.java`

**预计代码量**: ~350 行

---

## 📈 预期收益

### 代码简化

| 指标 | 当前 | 重构后 | 改进 |
|------|------|--------|------|
| **LWWmsCheckUtil 行数** | ~6,000 行 | ~1,000 行 | **83%↓** |
| **最大方法行数** | 850 行 | 500 行 | **41%↓** |
| **类数量** | 1 个 | 15+ 个 | **职责分离** |

### 可维护性提升

- ✅ **单一职责**: 每个 Service 只负责一个业务领域
- ✅ **易于测试**: 小类更容易编写单元测试
- ✅ **代码复用**: 公共服务可以被多个地方调用
- ✅ **团队协作**: 多人可以并行开发不同 Service

---

## ⏱️ 时间估算

### Phase 6（高优先级）- 预计 4 小时

- StockUpdateService: 1 小时
- XiajiaBaocunService: 1 小时
- ShangjiaService: 30 分钟
- ZhuangcheService: 30 分钟
- 编译验证和修复：1 小时

### Phase 7（中优先级）- 预计 3 小时

- PeisongService: 30 分钟
- SerialMoveService: 1 小时
- KunbaoJiekunService: 30 分钟
- XiajiaTuihuiService: 30 分钟
- 编译验证和修复：30 分钟

### Phase 8（低优先级）- 预计 2 小时

- QmService、ImService、OmService 等：1 小时
- 编译验证和修复：1 小时

**总计**: **9 小时**（分 3 个阶段）

---

## 🎯 成功标准

- [ ] 所有新方法 100% 编译通过
- [ ] 原有方法正确删除
- [ ] Maven 编译无错误
- [ ] 代码注释完整
- [ ] 遵循项目代码规范

---

## 📞 获取帮助

### 相关文件

- [LWWmsCheckUtil.java](src/main/java/com/base/modules/lwwms/pdaapi/LWWmsCheckUtil.java)
- [LiHuoService.java](src/main/java/com/base/modules/lwwms/pdaapi/services/LiHuoService.java)
- [KunBaoService.java](src/main/java/com/base/modules/lwwms/pdaapi/services/KunBaoService.java)

### 参考文档

- [PHASE5_ALL_FIXED_FINAL_REPORT.md](./PHASE5_ALL_FIXED_FINAL_REPORT.md)
- [FINAL_REFACTOR_SUMMARY.md](./FINAL_REFACTOR_SUMMARY.md)

---

*计划版本：v1.0-PHASE6-PLAN*  
*创建日期：2026-03-29*  
*状态：**待执行***
