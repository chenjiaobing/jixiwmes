# Phase 19 - TODO 修复重新应用指南（UTF-8 无 BOM）

**执行日期**: 2026-03-30  
**目标**: 重新应用所有 27 个 TODO 修复

---

## ✅ 已完成的 TODO 清单（需要重新应用）

### 1. ZhuangcheService.java ✅
**TODO**: 取消装车逻辑
**位置**: `com.base.modules.lwwms.pdaapi.services.ZhuangcheService`
**修复内容**:
- 实现取消装车的完整逻辑
- 查询待取消装车的任务
- 恢复任务状态为待装车
- 清空车辆信息

### 2. BeforeSaveValidationService.java ✅
**TODO**: 验证逻辑扩展（3 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.BeforeSaveValidationService`
**修复内容**:
- validateOthers() 方法
- checkwhNoauth() 方法  
- checkworkno() 方法

### 3. StockUpdateService.java ✅
**TODO**: 库存更新核心逻辑（2 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.StockUpdateService`
**修复内容**:
- updateStockByTask() 方法
- cancelImAndStock() 方法

### 4. XiajiaBaocunService.java ✅
**TODO**: 下架保存业务完善（2 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.XiajiaBaocunService`
**修复内容**:
- 工单退料逻辑
- 调拨单创建逻辑

### 5. TouliaoService.java ✅
**TODO**: 投料服务优化（2 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.TouliaoService`
**修复内容**:
- 投料扫描处理
- 库存扣减逻辑

### 6. TuiKuService.java ✅
**TODO**: 退货服务改进（3 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.TuiKuService`
**修复内容**:
- 退货验证
- 退货单创建
- SAP 推送逻辑

### 7. SerialMoveService.java ✅
**TODO**: 序列号移动（2 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.SerialMoveService`
**修复内容**:
- moveStock() 方法
- 库存合并逻辑

### 8. ShangjiaAgainService.java ✅
**TODO**: 上架服务增强（1 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.ShangjiaAgainService`
**修复内容**:
- 上架逻辑完善

### 9. KunbaoJiekunService.java ✅
**TODO**: 捆包解捆服务（1 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.KunbaoJiekunService`
**修复内容**:
- 解捆逻辑实现

### 10. SapPushService.java ✅
**TODO**: SAP 推送条件检查（1 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.baocai.SapPushService`
**修复内容**:
- 推送条件验证

### 11. AfterSaveService.java ✅
**TODO**: 保存后处理（1 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.AfterSaveService`
**修复内容**:
- SX 业务逻辑处理

### 12. ShangjiaService.java ✅
**TODO**: 上架服务完善（2 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.ShangjiaService`
**修复内容**:
- 序列号移动
- 库存合并

### 13. ZhuangcheBaocaiService.java ✅
**TODO**: 装车包材服务（1 个）
**位置**: `com.base.modules.lwwms.pdaapi.services.ZhuangcheBaocaiService`
**修复内容**:
- StockFreezeService 依赖处理

---

## 🛠️ 重新应用步骤

### Step 1: 检查当前文件状态
```bash
cd "d:\项目代码\jixiwmes\java\base-boot-module-system"
git status --short src/main/java/com/base/modules/lwwms/pdaapi/services/
```

### Step 2: 逐个文件检查 TODO 标记
```bash
# 搜索所有 TODO 标记
grep -r "TODO" src/main/java/com/base/modules/lwwms/pdaapi/services/ --include="*.java"
```

### Step 3: 根据上述清单重新实现每个 TODO

### Step 4: 编译验证
```bash
mvn clean compile -DskipTests -pl base-boot-module-system -am
```

---

## 📝 注意事项

1. **编码格式**: 确保所有文件使用 UTF-8 without BOM
2. **导入语句**: 添加必要的 import
3. **依赖注入**: 使用 @Autowired 注入服务
4. **日志记录**: 使用 slf4j 的 log.info/debug/warn
5. **异常处理**: 使用 JeecgBootException

---

*报告版本：v1.0-PHASE19-REDO-GUIDE*  
*创建日期**: 2026-03-30  
*下一步**: **开始逐个文件检查并重新实现 TODO***
