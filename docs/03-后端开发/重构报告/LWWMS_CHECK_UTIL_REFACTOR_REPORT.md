# LWWmsCheckUtil.java 重构执行报告

**生成日期**: 2026-03-29  
**文件大小**: 6,861 行  
**方法数量**: 73 个  
**重构状态**: 🟡 进行中

---

## 📊 问题分析

### 关键指标

| 指标 | 数值 | 标准 | 状态 |
|------|------|------|------|
| 总行数 | 6,861 | <500 | ❌ 超标 13 倍 |
| 方法数 | 73 | <20 | ❌ 超标 3.6 倍 |
| >100 行方法 | 22 | 0 | ❌ 严重超标 |
| >50 行方法 | 33 | <5 | ❌ 严重超标 |
| 最大方法 | 850 行 | <50 | ❌ 超标 17 倍 |

### TOP 10 需要重构的方法

| 排名 | 方法名 | 行数 | 类型 | 优先级 |
|------|--------|------|------|--------|
| 1 | beforeSavecheck | 850 | void | 🔴 P0 |
| 2 | SXxiajiabaocun | 409 | String | 🔴 P0 |
| 3 | SXkunbaobaocun | 396 | String | 🔴 P0 |
| 4 | SXkucunzhuanyi | 354 | String | 🔴 P0 |
| 5 | SXPBDYmaitou | 294 | String | 🟠 P1 |
| 6 | om | 216 | String | 🟠 P1 |
| 7 | SXliHuoBaoCun | 216 | String | 🟠 P1 |
| 8 | SXchongxinshangjia | 198 | String | 🟠 P1 |
| 9 | updateStockSx | 179 | void | 🟡 P2 |
| 10 | updateStock | 167 | void | 🟡 P2 |

---

## 🎯 重构策略

### 阶段一：拆分 beforeSavecheck 方法（P0）

**当前状态**: 850 行，包含大量条件分支和验证逻辑

**拆分方案**:

```java
// 原始代码结构
public void beforeSavecheck(ApiEntity apiEntity) {
    // 850 行代码混合了以下功能：
    // 1. 拆包验证 (TASK_TYPE_CHAIBAO) - ~300 行
    // 2. 移库验证 (TASK_TYPE_YIKU) - ~300 行
    // 3. 综合功能验证 (TASK_TYPE_XTZH) - ~200 行
    // 4. 其他验证 - ~50 行
}
```

**重构后结构**:

```java
// 主类（精简到 100 行以内）
public class LWWmsCheckMain {
    
    @Autowired
    private ChaiBaoValidator chaiBaoValidator;
    
    @Autowired
    private YiKuValidator yiKuValidator;
    
    @Autowired
    private ZongHeValidator zongHeValidator;
    
    public void beforeSavecheck(ApiEntity apiEntity) {
        String listType = apiEntity.getListType();
        
        if (CommonConstantLW.TASK_TYPE_CHAIBAO.equals(listType) ||
            CommonConstantLW.TASK_TYPE_ZMCHAIBAO.equals(listType)) {
            chaiBaoValidator.validate(apiEntity);
        }
        
        if (TASK_TYPE_YIKU.equals(listType) || ...) {
            yiKuValidator.validate(apiEntity);
        }
        
        if (TASK_TYPE_XTZH.equals(listType)) {
            zongHeValidator.validate(apiEntity);
        }
    }
}

// 拆包验证器 (~300 行)
@Component
public class ChaiBaoValidator {
    public String validate(ApiEntity apiEntity, LoginUser login) {
        // 拆包专用验证逻辑
    }
}

// 移库验证器 (~300 行)
@Component
public class YiKuValidator {
    public String validate(ApiEntity apiEntity, LoginUser login) {
        // 移库专用验证逻辑
    }
}

// 综合功能验证器 (~200 行)
@Component
public class ZongHeValidator {
    public String validate(ApiEntity apiEntity, LoginUser login) {
        // 综合功能验证逻辑
    }
}
```

**执行步骤**:

1. ✅ 已创建 validators 目录
2. ⏳ 创建 3 个 Validator 类
3. ⏳ 逐步迁移验证逻辑
4. ⏳ 修改原方法为委托模式
5. ⏳ 单元测试验证

---

### 阶段二：拆分"保存"相关方法（P1）

这些方法都是各种保存操作，可以按业务类型分组：

| 方法组 | 包含方法 | 总行数 | 新类名 |
|--------|----------|--------|--------|
| 下架保存 | SXxiajiabaocun, SXxiajiatuihui | ~550 行 | XiaJiaService |
| 困包处理 | SXkunbaobaocun, SXkunbaojiekun | ~540 行 | KunBaoService |
| 库存转移 | SXkucunzhuanyi | ~350 行 | KuCunTransferService |
| PB 打印 | SXPBDYmaitou, SXPBDYchabanbiaoq | ~430 行 | PbPrintService |
| 装车保存 | SXzhuangchebaocun | ~165 行 | ZhuangCheService |
| 重新上架 | SXchongxinshangjia | ~200 行 | ReShelveService |

**目标结构**:

```
com.base.modules.lwwms.pdaapi.services
├── XiaJiaService.java      (下架服务)
├── KunBaoService.java      (困包服务)
├── KuCunTransferService.java (库存转移服务)
├── PbPrintService.java     (PB 打印服务)
├── ZhuangCheService.java   (装车服务)
└── ReShelveService.java    (重新上架服务)
```

---

### 阶段三：提取工具方法（P2）

将通用工具方法提取为 Util 类：

```java
// 现有 Util 已经很多，考虑创建：
// 1. LWWmsValidationHelper - 验证辅助类
// 2. LWWmsDataQueryHelper - 数据查询辅助类
```

---

## 📋 执行清单

### Day 1: beforeSavecheck 拆分

- [x] Step 1: 创建 validators 包
- [ ] Step 2: 创建 ChaiBaoValidator
  - [ ] 复制 beforeSavecheck 中拆包相关代码
  - [ ] 提取为独立方法
  - [ ] 添加依赖注入
  - [ ] 编写测试
- [ ] Step 3: 创建 YiKuValidator
  - [ ] 复制移库相关代码
  - [ ] 提取验证逻辑
  - [ ] 集成测试
- [ ] Step 4: 创建 ZongHeValidator
  - [ ] 复制综合功能代码
  - [ ] 简化验证流程
- [ ] Step 5: 重构 beforeSavecheck
  - [ ] 改为委托给 3 个 Validator
  - [ ] 删除重复代码
  - [ ] Maven 编译验证
- [ ] Step 6: 回归测试
  - [ ] 所有 PDA 接口测试
  - [ ] 性能基准测试

**预计时间**: 6-8 小时

---

### Day 2: 保存方法拆分

- [ ] Step 1: 创建 services 包
- [ ] Step 2: 实现 XiaJiaService (~550 行)
- [ ] Step 3: 实现 KunBaoService (~540 行)
- [ ] Step 4: 实现 KuCunTransferService (~350 行)
- [ ] Step 5: 实现 PbPrintService (~430 行)
- [ ] Step 6: 实现其他 Service
- [ ] Step 7: 修改原方法为委托调用
- [ ] Step 8: 完整回归测试

**预计时间**: 8-10 小时

---

### Day 3: 优化与测试

- [ ] 代码审查
- [ ] 性能优化
- [ ] 补充单元测试
- [ ] 文档更新
- [ ] Git 提交

---

## 🛠️ 技术要点

### 1. 保持事务一致性

```java
// 使用 Spring 的 @Transactional
@Service
@Transactional(rollbackFor = Exception.class)
public class ChaiBaoValidator {
    // ...
}
```

### 2. 依赖注入方式

```java
// 推荐：构造器注入（不可变，易测试）
@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ChaiBaoValidator {
    private final IBusiStockWvService stockService;
    private final IBaseBinService binService;
    // ...
}
```

### 3. 避免循环依赖

```java
// 使用 @Lazy 注解
@Autowired
@Lazy
private LWWmsCheckMain mainChecker;
```

### 4. 保持日志输出一致

```java
@Slf4j
@Component
public class ChaiBaoValidator {
    // 保持原有日志格式
    log.info("拆包验证开始：{}", apiEntity.getQuery27());
}
```

---

## ✅ 验收标准

### 代码质量

- [ ] 每个类 < 500 行
- [ ] 每个方法 < 50 行
- [ ] 圈复杂度 < 10
- [ ] 无重复代码

### 功能验证

- [ ] 所有 API 正常响应
- [ ] 业务流程正确
- [ ] 错误提示一致
- [ ] 性能无下降

### 测试覆盖

- [ ] 单元测试通过率 100%
- [ ] 集成测试通过
- [ ] 代码覆盖率 > 70%

---

## 📊 进度追踪

### 总体进度

```
[████░░░░░░░░░░░░░░░░] 10% 完成
├── 分析阶段 ✅ 100%
├── beforeSavecheck 拆分 🟡 10%
├── 保存方法拆分 ⏳ 0%
├── 工具方法提取 ⏳ 0%
└── 测试验证 ⏳ 0%
```

### 今日目标

- [x] 完成分析报告
- [x] 创建基础目录结构
- [ ] 拆分 beforeSavecheck 方法
- [ ] 编写单元测试

---

## 🚨 风险点

### 高风险

1. **业务逻辑改变** 
   - 风险：拆分导致行为不一致
   - 对策：逐行对比，保持逻辑完全一致

2. **测试不充分**
   - 风险：遗漏边界情况
   - 对策：先补测试再重构

3. **进度延期**
   - 风险：工作量超出预期
   - 对策：分阶段交付，优先 P0

---

*文档版本：v1.0-REFACTOR-EXEC*  
*创建日期：2026-03-29*  
*下次更新：今天下班前*

**🎯 立即行动：开始拆分 beforeSavecheck 方法！**
