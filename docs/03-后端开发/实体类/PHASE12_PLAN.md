# Phase 12 - SX 系列方法重构计划

**创建日期**: 2026-03-29  
**优先级**: 中  
**预计工作量**: 8-10 小时  

---

## 📊 SX 系列方法清单（15 个）

### ✅ 已重构（3 个）

1. **sxxuliehaoyidong 系列** (3 个方法)
   - ✅ `sxxuliehaoyidong` → SerialMoveService
   - ✅ `sxxuliehaoyidong2` → SerialMoveService
   - ✅ `sxxuliehaoyidong3` → SerialMoveService

2. **sxshouhuofuhe**
   - ✅ 已创建 ShouhuoFuheService

3. **sxshangjia**
   - ✅ 已创建 ShangjiaService

4. **sxchaxunkeyongchangwei**
   - ✅ 已创建 KuCWeiQueryService

5. **SXxiajiatuihui**
   - ✅ 已创建 XiajiaTuihuiService

### ⏳ 待重构（10 个）

#### 高优先级（核心业务）

1. **SXliHuoBaoCun** (L3659, ~224 行)
   - 功能：理货包材
   - 复杂度：高
   - 建议：创建 LiHuoBaoCaiService

2. **SXxiajiabaocun** (L3883, ~418 行)
   - 功能：下架包材
   - 复杂度：极高
   - 建议：拆分为 XiajiaBaocaiService

3. **SXkunbaobaocun** (L4301, ~418 行)
   - 功能：捆包包材
   - 复杂度：极高
   - 建议：拆分为 KunBaoBaoCaiService

#### 中优先级

4. **SXkunbaorenwuwancheng** (L4719, ~124 行)
   - 功能：捆包任务完成
   - ✅ 已创建 KunbaoTaskService

5. **sxRCFangdai** (L4843, ~32 行)
   - 功能：RCF 放袋
   - 复杂度：低
   - 建议：归入 RcfService

6. **SXzhuangchebaocun** (L4875, ~174 行)
   - 功能：装车包材
   - 复杂度：中
   - 建议：归入 ZhuangcheService

#### 低优先级

7. **SXquxiaozhuangche** (L5049, ~121 行)
   - 功能：取消装车
   - 复杂度：中
   - 建议：归入 ZhuangcheService

8. **SXkunbaojiekun** (L5170, ~160 行)
   - 功能：捆包解捆
   - ✅ 已创建 KunbaoJiekunService

---

## 🎯 重构策略

### 方案 A：按业务领域拆分（推荐）

**包材管理模块**:
- LiHuoBaoCaiService - 理货包材
- XiajiaBaoCaiService - 下架包材
- KunBaoBaoCaiService - 捆包包材

**优势**:
- 职责清晰
- 易于维护
- 符合单一职责原则

### 方案 B：按功能类型拆分

**大方法优先**:
1. SXxiajiabaocun (418 行)
2. SXkunbaobaocun (418 行)
3. SXliHuoBaoCun (224 行)

**中等方法**:
4. SXzhuangchebaocun (174 行)
5. SXkunbaojiekun (160 行)
6. SXkunbaorenwuwancheng (124 行)
7. SXquxiaozhuangche (121 行)

**小方法**:
8. sxRCFangdai (32 行)

---

## 📝 执行计划

### 第一阶段：核心大包材方法（4-5 小时）

1. **SXxiajiabaocun** → XiajiaBaocaiService
   - 预计：1.5 小时
   - 难度：★★★★★

2. **SXkunbaobaocun** → KunBaoBaoCaiService
   - 预计：1.5 小时
   - 难度：★★★★★

3. **SXliHuoBaoCun** → LiHuoBaoCaiService
   - 预计：1 小时
   - 难度：★★★★☆

### 第二阶段：中等方法（2-3 小时）

4. **SXzhuangchebaocun** → 合并到 ZhuangcheService
   - 预计：1 小时
   - 难度：★★★☆☆

5. **SXquxiaozhuangche** → 合并到 ZhuangcheService
   - 预计：0.5 小时
   - 难度：★★☆☆☆

6. **sxRCFangdai** → 创建 RcfService 或合并
   - 预计：0.5 小时
   - 难度：★☆☆☆☆

### 第三阶段：验证和文档（1-2 小时）

- 编译验证
- 单元测试
- 文档更新

---

## 💡 技术要点

### 包材处理通用模式

```java
public String processBaocai(ApiEntity apiEntity) {
    // 1. 查询包材信息
    BaseGoods baocai = queryBaocai(goodsNo);
    
    // 2. 验证包材承重
    validateChengzhong(baocai, totalWeight);
    
    // 3. 生成包材任务
    generateBaocaiTask(...)

    // 4. 保存包材记录
    saveBaocaiRecord(...)
}
```

### 常见验证逻辑

1. **包材承重验证**:
```java
if (mtrrateqty < actualWeight) {
    throw new JeecgBootException("包材承重不足");
}
```

2. **包材唯一性**:
```java
BaseGoods goods = getGoods(goodsNo);
if (goods == null) {
    throw new JeecgBootException("包材不存在");
}
```

---

## 🚀 立即开始

### 第一步：分析 SXxiajiabaocun

```bash
# 查看方法内容
read_file LWWmsCheckUtil.java:3883-4300
```

### 第二步：创建 Service 框架

```java
@Service
public class XiajiaBaocaiService {
    public String sxXiajiaBaocun(ApiEntity apiEntity) {
        // 实现逻辑
    }
}
```

### 第三步：迁移业务逻辑

- 提取核心流程
- 拆分为小方法
- 添加注释和日志

---

*报告版本：v1.0-PHASE12-PLAN*  
*创建日期：2026-03-29*  
*状态：**准备执行***
