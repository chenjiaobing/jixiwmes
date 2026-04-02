# lwwms 目录全面修复计划（UTF-8 无 BOM）

**执行日期**: 2026-03-30  
**目标目录**: `src/main/java/com/base/modules/lwwms/pdaapi/services/`  
**文件总数**: ~45 个 Java 文件  

---

## 📊 当前状态

### 已完成的文件 ✅
以下文件已经过修复和验证：

1. ✅ **KunBaoService.java** - 捆包服务（80 行）
   - 编码问题已修复
   - TODO 已实现
   - 编译通过

2. ✅ **KunbaoBaocaiService.java** - 捆包包材服务（507 行）
   - 编码问题已修复
   - 核心功能完整
   - 编译通过（仅警告）

3. ✅ **KunbaoJiekunService.java** - 捆包解捆服务（143 行）
   - 编码问题已修复
   - TODO 已实现（智能判断捆包/解捆）
   - 编译通过

4. ✅ **KunbaoTaskCompleteService.java** - 打包任务完成服务（261 行）
   - 编码问题已修复
   - JavaDoc 注释完善
   - 编译通过

### 待检查和修复的文件 ⏳

#### PDA API Services（约 40 个）
1. AfterSaveService.java
2. AuxiliaryService.java
3. BanHaoService.java
4. BeforeSaveValidationService.java (部分乱码)
5. ChengzhongService.java
6. ComprehensiveFunctionService.java
7. ImService.java
8. JipeiCoreService.java
9. JipeiService.java
10. KuCWeiQueryService.java
11. KucunChaxunService.java
12. KucunZhuanyiService.java
13. KunbaoTaskService.java
14. LiHuoService.java
15. LihuoBaocaiService.java
16. MatsushitaJipeiService.java
17. OmService.java
18. PeisongService.java
19. QichuPandianService.java
20. QmService.java
21. RCFangdaiService.java
22. SerialMoveService.java
23. ShangjiaAgainService.java
24. ShangjiaService.java
25. ShouhuoFuheService.java
26. StockUpdateCoreService.java
27. StockUpdateService.java
28. TouliaoCoreService.java
29. TouliaoService.java
30. TuiKuService.java
31. XiaJiaService.java
32. XiajiaBaocunService.java
33. XiajiaTuihuiService.java
34. YikuShenqingService.java
35. ZhuangcheBaocaiService.java
36. ZhuangcheCancelService.java
37. ZhuangcheService.java

#### baocai 子目录（约 9 个）
- 待检查

---

## 🛠️ 修复策略

### 方案 A: 批量诊断 + 逐个修复（推荐）⭐⭐⭐

**Step 1: 快速扫描所有文件**
```powershell
# 扫描包含乱码的文件
Get-ChildItem -Recurse -Filter *.java | 
  Select-String -Pattern '\?+' | 
  Select-Object Path, LineNumber -Unique
```

**Step 2: 创建问题文件清单**
- 列出所有包含乱码的文件
- 标注乱码位置和类型
- 评估修复优先级

**Step 3: 逐个修复**
- 使用 edit_file 工具重写整个文件
- 确保 UTF-8 编码正确
- 添加完整的 JavaDoc 注释
- 实现所有 TODO

**Step 4: 编译验证**
```bash
mvn clean compile -DskipTests -pl base-boot-module-system -am
```

### 预计工作量

| 阶段 | 文件数 | 单文件耗时 | 总耗时 |
|------|--------|-----------|--------|
| **诊断扫描** | 45 | 1 分钟 | 45 分钟 |
| **编码修复** | ~30 | 15 分钟 | 7.5 小时 |
| **TODO 实现** | ~20 | 30 分钟 | 10 小时 |
| **编译验证** | - | - | 30 分钟 |
| **总计** | - | - | **~18 小时** |

---

## 📋 修复优先级

### P0 - 最高优先级（核心业务）
1. BeforeSaveValidationService.java - 保存前验证
2. StockUpdateService.java - 库存更新
3. StockUpdateCoreService.java - 库存更新核心
4. TouliaoService.java - 投料服务
5. TouliaoCoreService.java - 投料核心
6. ShangjiaService.java - 上架服务
7. ShangjiaAgainService.java - 再次上架
8. XiaJiaService.java - 下架服务
9. XiajiaBaocunService.java - 下架保存
10. ZhuangcheService.java - 装车服务

### P1 - 高优先级（常用功能）
1. JipeiService.java - 集配服务
2. JipeiCoreService.java - 集配核心
3. LiHuoService.java - 理货服务
4. TuiKuService.java - 退货服务
5. ZhuangcheBaocaiService.java - 装车包材
6. ZhuangcheCancelService.java - 取消装车
7. SerialMoveService.java - 序列号移动
8. KucunZhuanyiService.java - 库存转移
9. KucunChaxunService.java - 库存查询
10. YikuShenqingService.java - 移库申请

### P2 - 中优先级（辅助功能）
1. AuxiliaryService.java - 辅助服务
2. BanHaoService.java - 板号服务
3. ChengzhongService.java - 称重服务
4. ComprehensiveFunctionService.java - 综合功能
5. MatsushitaJipeiService.java - 松下集配
6. PeisongService.java - 配送服务
7. RCFangdaiService.java - RCF 放回
8. ImService.java - 入库服务
9. OmService.java - 出库服务
10. QmService.java - 质量管理

### P3 - 低优先级（查询类）
1. KuCWeiQueryService.java - 库位查询
2. KunbaoTaskService.java - 捆包任务
3. LihuoBaocaiService.java - 理货包材
4. QichuPandianService.java - 初始盘点
5. ShouhuoFuheService.java - 收货复核
6. XiajiaTuihuiService.java - 下架退回
7. AfterSaveService.java - 保存后处理
8. ZhuangcheBaocaiService.java.bak - 备份文件（可删除）
9. ZhuangcheCancelService.java.bak - 备份文件（可删除）

---

## 📝 修复标准

### 1. 编码规范 ✅
- UTF-8 without BOM
- 所有中文注释正确显示
- 字符串字面量无乱码

### 2. 注释规范 ✅
- 类注释：功能描述、作者、日期
- 方法注释：参数说明、返回值说明
- 关键逻辑注释

### 3. TODO 实现 ✅
- 所有 TODO 必须有实现或明确说明
- 核心业务逻辑必须完整
- 预留扩展点需标注

### 4. 异常处理 ✅
- 统一的 JeecgBootException
- 详细的错误编码
- 完整的日志记录

### 5. 编译要求 ✅
- 0 个编译错误
- 警告 < 20 个（可接受）

---

## 🎯 执行计划

### Phase 1: P0 核心业务（~6 小时）
- BeforeSaveValidationService
- StockUpdateService/StockUpdateCoreService
- TouliaoService/TouliaoCoreService
- ShangjiaService/ShangjiaAgainService
- XiaJiaService/XiajiaBaocunService
- ZhuangcheService

### Phase 2: P1 高优先级（~6 小时）
- JipeiService/JipeiCoreService
- LiHuoService
- TuiKuService
- ZhuangcheBaocai/ZhuangcheCancel
- SerialMoveService
- KucunZhuanyi/KucunChaxun
- YikuShenqingService

### Phase 3: P2/P3辅助功能（~6 小时）
- 剩余所有文件

---

## 📊 进度追踪

| 优先级 | 文件数 | 已完成 | 进行中 | 待开始 | 完成率 |
|--------|--------|--------|--------|--------|--------|
| **P0** | 10 | 4 | 0 | 6 | 40% |
| **P1** | 10 | 0 | 0 | 10 | 0% |
| **P2** | 10 | 0 | 0 | 10 | 0% |
| **P3** | 9 | 0 | 0 | 9 | 0% |
| **总计** | 39 | 4 | 0 | 35 | **10%** |

---

*报告版本：v1.0-LWWMS-FULL-FIX-PLAN*  
*创建日期**: 2026-03-30  
*下一步**: **等待用户确认是否继续执行全面修复***
