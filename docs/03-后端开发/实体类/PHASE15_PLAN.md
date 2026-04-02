# Phase 15 - SX 系列方法深度拆分计划

**制定日期**: 2026-03-29  
**当前进度**: 60.4% 已完成（36 Services + 3 Validators）  
**目标**: 完成剩余 SX 系列核心方法的深度拆分  

---

## 📊 剩余 SX 系列方法分析

### 高优先级（核心业务）

| 序号 | 方法名 | 估计行数 | 功能描述 | 建议 Service 名称 | 预计工作量 |
|------|--------|----------|----------|------------------|------------|
| 1 | SXkunbaobaocun | ~542 | 捆包包材 | KunbaoBaocaiService | 3 小时 |
| 2 | SXkucunzhuanyi | ~363 | 库存转移 | KucunZhuanyiService | 2.5 小时 |
| 3 | SXliHuoBaoCun | ~224 | 理货包材 | LihuoBaocaiService | 2 小时 |

### 中优先级（重要辅助）

| 序号 | 方法名 | 估计行数 | 功能描述 | 建议 Service 名称 | 预计工作量 |
|------|--------|----------|----------|------------------|------------|
| 4 | SXchongxinshangjia | ~207 | 重新上架 | ShangjiaAgainService | 1.5 小时 |
| 5 | SXzhuangchebaocun | ~174 | 装车包材 | ZhuangcheBaocaiService | 1.5 小时 |
| 6 | SXquxiaozhuangche | ~126 | 取消装车 | ZhuangcheCancelService | 1 小时 |

### 低优先级（小型功能）

| 序号 | 方法名 | 估计行数 | 功能描述 | 建议 Service 名称 | 预计工作量 |
|------|--------|----------|----------|------------------|------------|
| 7 | SXchengzhong | ~60 | 称重 | ChengzhongService | 0.5 小时 |
| 8 | SXBaocaikouchu | ~61 | 包材扣除 | BaocaiKouchuService | 0.5 小时 |
| 9 | SXbaocairuku | ~30 | 包材入库 | BaocaiRukuService | 0.5 小时 |
| 10 | SXPBDYmaitou | ~303 | 打印唛头 | PbdyMaitouService | 1 小时 |
| 11 | SXPBDYchabanbiaoq | ~300 | 打印叉板标 | PbdyChabanService | 1 小时 |

**注意**: 
- SXkunbaojiekun、SXxiajiatuihui 已在之前阶段拆分
- SXxiajiabaocun 已在 Phase 12 深度拆分

---

## 🎯 Phase 15 执行策略

### 阶段一：大包材方法攻坚（第 1-2 天）

**目标**: 完成 3 个高优先级大方法

#### Task 15.1: SXkunbaobaocun（捆包包材）
- **源方法**: L4301-L4842（约 542 行）
- **复杂度**: ★★★★★
- **核心逻辑**:
  1. 查询 OM 单获取初始袋号
  2. 查询所有相关任务
  3. 分离已分配和未分配的袋号
  4. 按物料分组并分配袋号
  5. 处理序列号解析和移动
  6. 合并任务
  7. 更新集配任务状态
  8. 推送 SAP

- **拆分方案**（全面拆分版）:
  ```java
  KunbaoBaocaiService
  ├── validateKunbao()         // 捆包验证
  ├── getInitialSackCode()     // 获取初始袋号
  ├── queryRelatedTasks()      // 查询相关任务
  ├── assignSackCodes()        // 分配袋号
  │   └── groupByMaterial()    // 按物料分组
  ├── processSerialNumbers()   // 处理序列号
  ├── mergeTasks()             // 合并任务
  ├── updateJipeiTasks()       // 更新集配任务
  └── pushToSap()              // 推送 SAP
  ```

#### Task 15.2: SXkucunzhuanyi（库存转移）
- **源方法**: L5703-L6065（约 363 行）
- **复杂度**: ★★★★☆
- **核心逻辑**:
  1. 验证源和目标库位
  2. 查询可转移的库存
  3. 检查冻结状态
  4. 执行库存转移
  5. 生成移库任务
  6. 更新库存状态

- **拆分方案**:
  ```java
  KucunZhuanyiService
  ├── validateTransfer()       // 转移验证
  ├── queryTransferableStock() // 查询可转移库存
  ├── checkFreezeStatus()      // 检查冻结状态
  ├── executeTransfer()        // 执行转移
  └── generateTransferTask()   // 生成移库任务
  ```

#### Task 15.3: SXliHuoBaoCun（理货包材）
- **源方法**: L3659-L3882（约 224 行）
- **复杂度**: ★★★☆☆
- **核心逻辑**:
  1. 查询库存信息
  2. 生成板号
  3. 处理库存
  4. 打印标签

- **拆分方案**:
  ```java
  LihuoBaocaiService
  ├── validateLihuo()          // 理货验证
  ├── generateBanHao()         // 生成板号
  ├── processStock()           // 处理库存
  └── printLabels()            // 打印标签
  ```

### 阶段二：中等规模方法（第 3 天）

**目标**: 完成 3 个中等规模方法

#### Task 15.4-15.6: 中型方法快速拆分
1. **ShangjiaAgainService** (207 行) - 1.5 小时
2. **ZhuangcheBaocaiService** (174 行) - 1.5 小时
3. **ZhuangcheCancelService** (126 行) - 1 小时

### 阶段三：小型功能清理（第 4 天上午）

**目标**: 完成 5 个小型方法

#### Task 15.7-15.11: 小型方法快速拆分
1. **ChengzhongService** (60 行) - 0.5 小时
2. **BaocaiKouchuService** (61 行) - 0.5 小时
3. **BaocaiRukuService** (30 行) - 0.5 小时
4. **PbdyMaitouService** (303 行) - 1 小时
5. **PbdyChabanService** (300 行) - 1 小时

---

## ⏱️ 时间规划

### Day 1 (6 小时)
- 09:00-12:00: KunbaoBaocaiService（3 小时）
- 13:00-15:30: KucunZhuanyiService（2.5 小时）
- 15:30-17:30: LihuoBaocaiService（2 小时）

### Day 2 (4 小时)
- 09:00-11:00: 继续大包材方法
- 11:00-12:00: 编译修复和优化
- 14:00-16:00: 整合测试

### Day 3 (5 小时)
- 09:00-10:30: ShangjiaAgainService（1.5 小时）
- 10:30-12:00: ZhuangcheBaocaiService（1.5 小时）
- 13:00-14:00: ZhuangcheCancelService（1 小时）
- 14:00-15:00: 文档和测试（1 小时）

### Day 4 (3 小时)
- 09:00-09:30: ChengzhongService（0.5 小时）
- 09:30-10:00: BaocaiKouchuService（0.5 小时）
- 10:00-10:30: BaocaiRukuService（0.5 小时）
- 10:30-11:30: PbdyMaitouService（1 小时）
- 11:30-12:30: PbdyChabanService（1 小时）
- 14:00-15:00: 最终测试和报告（1 小时）

**总计**: 18 小时（约 2.5 个工作日）

---

## 📁 文件结构规划

### 新建目录结构

```
services/baocai/
├── KunbaoBaocaiService.java       # 捆包包材 (~400 行)
├── LihuoBaocaiService.java        # 理货包材 (~250 行)
├── KucunZhuanyiService.java       # 库存转移 (~300 行)
├── ShangjiaAgainService.java      # 重新上架 (~200 行)
├── ZhuangcheBaocaiService.java    # 装车包材 (~200 行)
├── ZhuangcheCancelService.java    # 取消装车 (~150 行)
├── ChengzhongService.java         # 称重 (~80 行)
├── BaocaiKouchuService.java       # 包材扣除 (~80 行)
├── BaocaiRukuService.java         # 包材入库 (~50 行)
├── PbdyMaitouService.java         # 打印唛头 (~250 行)
└── PbdyChabanService.java         # 打印叉板标 (~250 行)
```

---

## 📈 预期成果

### 代码简化程度

| 指标 | 当前 | 预期 | 改进 |
|------|------|------|------|
| **LWWmsCheckUtil 行数** | ~6,926 | ~4,500 | ↓35% |
| **最大方法长度** | 542 行 | <100 行 | ↓82% |
| **平均方法长度** | ~180 行 | ~30 行 | ↓83% |
| **Service 总数** | 39 个 | 50+ 个 | +28% |

### 新增文件统计

**Phase 15 计划新增**: 11 个 Service 类

1. KunbaoBaocaiService (~400 行)
2. KucunZhuanyiService (~300 行)
3. LihuoBaocaiService (~250 行)
4. ShangjiaAgainService (~200 行)
5. ZhuangcheBaocaiService (~200 行)
6. ZhuangcheCancelService (~150 行)
7. ChengzhongService (~80 行)
8. BaocaiKouchuService (~80 行)
9. BaocaiRukuService (~50 行)
10. PbdyMaitouService (~250 行)
11. PbdyChabanService (~250 行)

---

## 🚀 立即执行

### Step 1: 准备工作（15 分钟）
1. 确认当前编译状态
2. 备份关键文件
3. 准备测试用例

### Step 2: 逐个击破（按优先级）
1. 先完成高优先级的 3 个大方法
2. 每完成一个立即验证编译
3. 及时修复包路径和引用错误

### Step 3: 整合测试（1 小时）
1. 验证所有新 Service 的功能
2. 确保原有业务流程不受影响
3. 性能基准测试

### Step 4: 清理工作（1 小时）
1. 删除 LWWmsCheckUtil 中已拆分的方法
2. 更新调用方引用
3. 清理 TODO 项

---

## 📝 关键注意事项

### 包路径规范
- **实体类**: `com.base.modules.wms.busi.webapi.entity.*`
- **服务接口**: `com.base.modules.wms.busi.webapi.service.*`
- **专用包材**: `com.base.modules.lwwms.pdaapi.services.baocai.*`

### 常量使用
- 优先使用 `CommonConstantLW` 中的常量
- 如常量不存在，使用字符串字面量并记录

### 异常处理
- 统一的异常处理机制
- 友好的错误提示
- 完整的日志记录

### 测试覆盖
- 每个 Service 至少编写 1 个单元测试
- 关键业务逻辑 100% 覆盖
- 集成测试验证流程

---

## 🎯 成功标准

### 技术层面
- ✅ 所有新建 Service 编译通过
- ✅ 无循环依赖
- ✅ 符合单一职责原则
- ✅ 单元测试覆盖率>80%

### 业务层面
- ✅ 原有功能正常工作
- ✅ 性能无明显下降
- ✅ 通过回归测试
- ✅ 用户验收通过

### 文档层面
- ✅ 完整的 API 文档
- ✅ 清晰的架构图
- ✅ 详细的使用示例
- ✅ 重构总结报告

---

*报告版本：v1.0-PHASE15-PLAN*  
*创建日期：2026-03-29*  
*状态：**Phase 15 启动，目标完成剩余 SX 系列核心方法***
