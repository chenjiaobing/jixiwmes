# 项目全量文档分类整理计划

**执行时间**: 2026-04-01  
**目标**: 对项目所有 524 个 Markdown 文档进行全面分类整理  
**状态**: ⏳ 等待确认执行

---

## 📊 文档分布统计

### 总体分布

| 主目录 | 预估文档数 | 占比 | 说明 |
|--------|------------|------|------|
| **java/** | ~300+ | ~57% | Java 后端相关文档 |
| **rbWeb/** | ~100+ | ~19% | Vue2 前端相关文档 |
| **rbWeb-vue3/** | ~50+ | ~10% | Vue3 前端相关文档 |
| **baseuniapp/** | ~30+ | ~6% | 移动端 UniApp 文档 |
| **doc/** | ~17 | ~3% | 已整理的综合文档 |
| **其他根目录** | ~20+ | ~4% | 项目根目录和其他文档 |
| **.trae/specs/** | ~7 | ~1% | AI 规范文档 |
| **总计** | **~524 个** | **100%** | 完整文档体系 |

---

## 🎯 分类策略

### 方案 A: 三级分类体系 ⭐⭐⭐

建立统一的 `docs/` 目录，按以下结构组织:

```
docs/
├── 00-项目总览/
│   ├── README.md (项目主入口)
│   ├── 快速开始指南.md
│   └── 架构设计文档.md
│
├── 01-开发规范/
│   ├── 代码风格指南.md
│   ├── 命名规范.md
│   ├── Git 使用规范.md
│   └── 文档编写规范.md
│
├── 02-技术架构/
│   ├── 系统架构设计.md
│   ├── 微服务拆分.md
│   ├── 数据库设计.md
│   └── 接口规范.md
│
├── 03-后端开发 (java/)/
│   ├── SpringBoot 配置.md
│   ├── MyBatis 使用指南.md
│   ├── 实体类规范.md
│   ├── Service 层设计.md
│   ├── Controller 设计.md
│   └── 工具类使用手册.md
│
├── 04-前端开发 (rbWeb + rbWeb-vue3 + baseuniapp)/
│   ├── Vue2 开发指南/
│   ├── Vue3 开发指南/
│   ├── UniApp 移动开发/
│   ├── 组件库使用.md
│   └── 状态管理指南.md
│
├── 05-字段标准化/
│   ├── 字段命名规范.md
│   ├── 标准化报告合集/
│   └── 迁移脚本说明.md
│
├── 06-MES 模块/
│   ├── MES 架构设计.md
│   ├── 生产排程.md
│   ├── MRP 运算.md
│   └── 实施指南.md
│
├── 07-WMS 模块/
│   ├── 入库管理.md
│   ├── 出库管理.md
│   ├── 库存管理.md
│   └── PDA 操作.md
│
├── 08-SRM 模块/
│   ├── 供应商管理.md
│   ├── 采购申请.md
│   ├── 采购订单.md
│   └── 供应商协同.md
│
├── 09-报表系统/
│   ├── 销售报表.md
│   ├── 采购报表.md
│   ├── 库存报表.md
│   └── 财务报表.md
│
├── 10-AI 与预测/
│   ├── 销售预测.md
│   ├── AI 算法.md
│   └── Python 服务集成.md
│
├── 11-部署运维/
│   ├── Docker 部署.md
│   ├── Nacos 配置.md
│   ├── CI/CD流程.md
│   └── 监控告警.md
│
├── 12-问题排查/
│   ├── 常见问题 FAQ.md
│   ├── 错误码手册.md
│   └── 故障排查指南.md
│
└── 13-变更记录/
    ├── 版本发布记录.md
    ├── 数据库变更日志.md
    └── API 变更记录.md
```

---

### 方案 B: 保持现状优化 ⭐⭐

在现有 `doc/` 目录下扩展:

```
doc/
├── 综合文档/           # 现有的 5 个分类
│   ├── 字段标准化/
│   ├── MES 模块/
│   ├── 开发规范/
│   ├── 模块检查/
│   └── 操作指引/
│
├── 后端开发/          # 新增：整合 java/ 下的文档
│   ├── SpringBoot/
│   ├── MyBatis/
│   ├── 实体类/
│   └── 工具类/
│
├── 前端开发/          # 新增：整合 rbWeb 和 rbWeb-vue3 文档
│   ├── Vue2/
│   ├── Vue3/
│   └── UniApp/
│
└── 运维部署/          # 新增：部署相关文档
    ├── Docker/
    ├── Nacos/
    └── CI-CD/
```

---

### 方案 C: 分布式文档索引 ⭐⭐⭐

不移动文件，而是创建统一的文档索引:

```markdown
# 项目文档索引中心

## 📚 文档导航

### 综合文档 (doc/)
- [字段标准化](doc/字段标准化/)
- [MES 模块](doc/MES 模块/)
- [开发规范](doc/开发规范/)

### 后端文档 (java/)
- [编译指南](java/BUILD_SUCCESS_REPORT.md)
- [重构报告](java/REFACTORING_COMPLETE_REPORT.md)
- [字段标准化](java/FIELD_STANDARDIZATION_COMPLETE.md)

### 前端文档 (rbWeb/, rbWeb-vue3/)
- [Vue2 指南](rbWeb/GUIDE.md)
- [Vue3 迁移](rbWeb-vue3/MIGRATION.md)
- [UniApp](baseuniapp/README.md)

### 模块文档
- [WMS](java/WMS_GUIDE.md)
- [MES](java/MES_GUIDE.md)
- [SRM](java/SRM_GUIDE.md)
```

---

## 🔧 执行步骤 (以方案 A 为例)

### Phase 1: 创建 docs 目录结构 ⭐⭐⭐
```bash
cd d:\项目代码\jixiwmes
New-Item -ItemType Directory -Force `
  "docs/00-项目总览","docs/01-开发规范","docs/02-技术架构",`
  "docs/03-后端开发","docs/04-前端开发","docs/05-字段标准化",`
  "docs/06-MES 模块","docs/07-WMS 模块","docs/08-SRM 模块",`
  "docs/09-报表系统","docs/10-AI 与预测","docs/11-部署运维",`
  "docs/12-问题排查","docs/13-变更记录"
```

**预计时间**: 1 分钟

---

### Phase 2: 扫描并分类所有文档 ⭐⭐⭐

**自动分类规则**:

| 文件路径模式 | 目标分类 | 示例 |
|-------------|---------|------|
| `java/*BUILD*`, `java/*COMPILE*` | 03-后端开发/构建指南 | BUILD_SUCCESS_REPORT.md |
| `java/*REFACTOR*`, `java/*MERGE*` | 03-后端开发/重构报告 | REFACTORING_COMPLETE_REPORT.md |
| `java/*FIELD*`, `java/*RENAME*` | 05-字段标准化 | FIELD_STANDARDIZATION_COMPLETE.md |
| `java/*MES*` | 06-MES 模块 | MES_PHASE10_STATUS.md |
| `java/*WMS*` | 07-WMS 模块 | WMS_GUIDE.md |
| `java/*SUP*`, `java/*PURCHASE*` | 08-SRM 模块 | SUPPLIER_MODULE_COMPLETE.md |
| `java/*REPORT*`, `java/*SALES*` | 09-报表系统 | SALES_PLAN_REPORT.md |
| `java/*AI*`, `java/*PREDICT*` | 10-AI 与预测 | AI_SALES_FORECAST.md |
| `java/*DEPLOY*`, `java/*DOCKER*` | 11-部署运维 | DOCKER_DEPLOY.md |
| `rbWeb/*.md` | 04-前端开发/Vue2 | rbWeb/GUIDE.md |
| `rbWeb-vue3/*.md` | 04-前端开发/Vue3 | rbWeb-vue3/MIGRATION.md |
| `baseuniapp/*.md` | 04-前端开发/UniApp | baseuniapp/README.md |

**执行脚本**:
```python
# 智能分类脚本
import os
import shutil

def classify_document(file_path):
    """根据文件路径和名称智能分类"""
    filename = os.path.basename(file_path).upper()
    
    if 'BUILD' in filename or 'COMPILE' in filename:
        return 'docs/03-后端开发/构建指南'
    elif 'REFACTOR' in filename or 'MERGE' in filename:
        return 'docs/03-后端开发/重构报告'
    elif 'FIELD' in filename or 'RENAME' in filename:
        return 'docs/05-字段标准化'
    elif 'MES' in filename:
        return 'docs/06-MES 模块'
    # ... 更多规则
    
    return 'docs/99-其他'  # 无法分类的
```

**预计时间**: 10-15 分钟

---

### Phase 3: 移动并整理文档 ⭐⭐⭐

**批量移动**:
```bash
# 示例：移动后端构建相关文档
Get-ChildItem "java/*BUILD*.md","java/*COMPILE*.md" | 
  Move-Item -Destination "docs/03-后端开发/构建指南/"

# 移动字段标准化文档
Get-ChildItem "java/*FIELD*.md","java/*RENAME*.md" | 
  Move-Item -Destination "docs/05-字段标准化/"

# 移动 MES 相关文档
Get-ChildItem "java/*MES*.md" | 
  Move-Item -Destination "docs/06-MES 模块/"
```

**预计时间**: 5-10 分钟

---

### Phase 4: 创建文档索引 ⭐⭐⭐

在每个分类目录下创建 `_INDEX.md`:

```markdown
# 后端开发文档索引

## 📁 本目录包含

- **SpringBoot 配置**: 3 个文档
- **MyBatis 使用**: 5 个文档
- **实体类规范**: 2 个文档
- **工具类使用**: 8 个文档

## 📋 文档列表

### 构建指南
1. [BUILD_SUCCESS_REPORT.md](./BUILD_SUCCESS_REPORT.md) - Maven 编译成功报告
2. [COMPILE_GUIDE.md](./COMPILE_GUIDE.md) - 编译配置指南

### 重构报告
1. [REFACTORING_COMPLETE_REPORT.md](./REFACTORING_COMPLETE_REPORT.md) - 重构完成报告
...
```

**预计时间**: 30 分钟

---

### Phase 5: 更新引用链接 ⭐⭐

搜索项目中对旧文档路径的引用并更新:

```bash
# 查找所有 Markdown 中的相对路径引用
Select-String -Pattern "\[.*\]\(.*\.md\)" -Recurse -Include *.md

# 替换路径 (示例)
(java/docs/g) "[xxx](java/FILE.md)" -> "[xxx](../docs/03-后端开发/FILE.md)"
```

**预计时间**: 15-20 分钟

---

### Phase 6: 创建总索引文档 ⭐⭐⭐

在项目根目录创建 `DOCS_INDEX.md`:

```markdown
# 📚 项目文档中心

欢迎使用本项目文档中心！本文档索引涵盖所有技术文档。

## 🗂️ 快速导航

### 📖 新手入门
- [快速开始](docs/00-项目总览/快速开始.md)
- [架构设计](docs/02-技术架构/系统架构.md)
- [开发环境搭建](docs/00-项目总览/环境搭建.md)

### 💻 开发人员
- [后端开发](docs/03-后端开发/)
- [前端开发](docs/04-前端开发/)
- [开发规范](docs/01-开发规范/)

### 📦 模块开发
- [WMS 仓储模块](docs/07-WMS 模块/)
- [MES 生产模块](docs/06-MES 模块/)
- [SRM 采购模块](docs/08-SRM 模块/)

### 📊 报表与分析
- [销售报表](docs/09-报表系统/销售报表.md)
- [AI 预测](docs/10-AI 与预测/)

### 🚀 运维部署
- [Docker 部署](docs/11-部署运维/Docker 部署.md)
- [Nacos 配置](docs/11-部署运维/Nacos 配置.md)

### ❓ 问题排查
- [FAQ](docs/12-问题排查/常见问题.md)
- [错误码](docs/12-问题排查/错误码手册.md)

## 📊 文档统计

| 分类 | 文档数 | 最后更新 |
|------|--------|----------|
| 项目总览 | 3 | 2026-04-01 |
| 开发规范 | 5 | 2026-04-01 |
| 后端开发 | 150+ | 2026-04-01 |
| ... | ... | ... |

## 🔧 贡献指南

如何添加新文档？
1. 确定文档分类
2. 放到对应目录
3. 更新本索引

---

**文档总数**: 524 个  
**最后更新**: 2026-04-01
```

**预计时间**: 20 分钟

---

## 💡 推荐方案选择

### 方案对比

| 维度 | 方案 A<br>三级分类 | 方案 B<br>现状优化 | 方案 C<br>分布索引 |
|------|------------------|------------------|------------------|
| **整理程度** | ⭐⭐⭐ 彻底 | ⭐⭐ 中等 | ⭐ 轻量 |
| **执行难度** | ⭐⭐⭐ 复杂 | ⭐⭐ 中等 | ⭐ 简单 |
| **维护成本** | ⭐⭐⭐ 低 | ⭐⭐ 中 | ⭐ 高 |
| **查找效率** | ⭐⭐⭐ 高 | ⭐⭐ 中 | ⭐ 低 |
| **Git 影响** | ⭐⭐ 大量 rename | ⭐ 小量 move | ✅ 无影响 |
| **推荐指数** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ |

### 我的推荐：**方案 A + 方案 C 结合** ⭐⭐⭐⭐⭐

**理由**:
1. ✅ 有完整的目录结构
2. ✅ 保留原有文档位置 (用软链接或索引)
3. ✅ 最小化 Git 变动
4. ✅ 最大化查找效率

---

## ⚠️ 注意事项

### 风险控制

1. **备份优先**: 移动前备份所有文档路径映射关系
2. **Git 提交**: 分批次提交，避免一次性大量改动
3. **引用检查**: 检查代码中对文档路径的引用
4. **权限确认**: 确保有文件移动权限

### 执行建议

1. **分阶段执行**:
   - Phase 1: 先整理 doc/ (已完成)
   - Phase 2: 整理 java/ (最大头)
   - Phase 3: 整理前端 (rbWeb, rbWeb-vue3)
   - Phase 4: 整理其他

2. **测试验证**:
   - 每完成一个分类，验证文档可访问性
   - 检查是否有遗漏的文档
   - 确认索引链接正确

---

## ✅ 确认清单

请确认以下内容:

- [ ] 已了解项目共有 524 个 .md 文档
- [ ] 已理解三种分类方案的优缺点
- [ ] 已确认推荐方案 (A+C 结合)
- [ ] 同意先创建 docs 目录结构
- [ ] 同意分阶段执行整理
- [ ] 理解风险控制措施

---

**请决策**: 

**A. 执行方案 A (三级分类)** ⭐⭐⭐⭐⭐
- 最彻底的整理
- 长期维护成本最低
- 需要约 1-2 小时执行

**B. 执行方案 B (现状优化)** ⭐⭐⭐⭐
- 适中的整理程度
- 执行风险较小
- 需要约 30-60 分钟

**C. 执行方案 C (分布索引)** ⭐⭐⭐
- 最轻量级
- 不移动文件
- 只需 15-30 分钟

**D. 自定义方案**
- 提出您的具体需求

📝 **提示**: 推荐选择方案 A，虽然执行时间较长，但一劳永逸！
