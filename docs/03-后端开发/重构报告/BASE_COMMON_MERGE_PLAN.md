# base-common 模块合并方案

**日期**: 2026-04-01  
**任务**: 将 base-common合并到 base-boot-base-core  
**策略**: 功能菜单合并，代码迁移，依赖整合

---

## 📊 **模块结构分析**

### base-common (源模块)
```
base-common/
└── src/main/java/com/base/common/
    ├── annotation/      (7 items)  - 注解
    ├── config/          (2 items)  - 配置
    ├── constant/        (5 items)  - 常量
    ├── core/            (5 items)  - 核心类
    ├── enums/           (9 items)  - 枚举
    ├── exception/       (9 items)  - 异常
    ├── filter/          (4 items)  - 过滤器
    ├── utils/           (24 items) - 工具类
    └── xss/             (2 items)  - XSS 防护
```

### base-boot-base-core (目标模块)
```
base-boot-base-core/
└── src/main/java/com/base/common/
    ├── api/             (5 items)  - API 接口
    ├── aspect/          (8 items)  - 切面
    ├── constant/        (17 items) - 常量
    ├── es/              (2 items)  - ES 相关
    ├── excel/           (7 items)  - Excel
    ├── exception/       (2 items)  - 异常
    ├── handler/         (1 item)   - 处理器
    ├── system/          (4 items)  - 系统
    └── util/            (48 items) - 工具类
```

---

## 🎯 **合并策略**

### 1. 包路径映射
```
base-common.*  →  base-boot-base-core.*

com.base.common.annotation/*  →  保持原路径
com.base.common.config/*      →  保持原路径
com.base.common.constant/*    →  合并到 existing constant/
com.base.common.core/*        →  保持原路径
com.base.common.enums/*       →  保持原路径
com.base.common.exception/*   →  合并到 existing exception/
com.base.common.filter/*      →  保持原路径
com.base.common.utils/*       →  合并到 existing util/ (注意：utils→util)
com.base.common.xss/*         →  保持原路径
```

### 2. 功能菜单合并

#### constant/ (常量)
- **base-common**: 5 items
- **base-boot-base-core**: 17 items
- **策略**: 全部保留，检查重复

#### exception/ (异常)
- **base-common**: 9 items
- **base-boot-base-core**: 2 items
- **策略**: 全部保留，按功能分类

#### utils/ → util/ (工具类)
- **base-common**: 24 items (utils)
- **base-boot-base-core**: 48 items (util)
- **策略**: 
  - 重命名 utils 目录为 util
  - 检查相同功能的工具类
  - 合并或重命名冲突文件

### 3. 依赖整合

需要将 base-common 的 pom.xml 依赖添加到 base-boot-base-core 中:
- spring-context-support
- spring-web
- spring-security
- commons-lang3
- jackson-databind
- fastjson
- poi-ooxml
- pagehelper-spring-boot-starter
- 等...

---

## 📝 **执行步骤**

### Phase 1: 源代码迁移 ⭐⭐⭐
1. ✅ 复制 annotation/ → base-boot-base-core/src/main/java/com/base/common/
2. ✅ 复制 config/ → base-boot-base-core/src/main/java/com/base/common/
3. ✅ 复制 constant/ → 合并到 base-boot-base-core/src/main/java/com/base/common/constant/
4. ✅ 复制 core/ → base-boot-base-core/src/main/java/com/base/common/
5. ✅ 复制 enums/ → base-boot-base-core/src/main/java/com/base/common/
6. ✅ 复制 exception/ → 合并到 base-boot-base-core/src/main/java/com/base/common/exception/
7. ✅ 复制 filter/ → base-boot-base-core/src/main/java/com/base/common/
8. ✅ 复制 utils/ → 合并到 base-boot-base-core/src/main/java/com/base/common/util/
9. ✅ 复制 xss/ → base-boot-base-core/src/main/java/com/base/common/

### Phase 2: 依赖整合 ⭐⭐
1. 读取 base-common/pom.xml
2. 提取所有 dependencies
3. 添加到 base-boot-base-core/pom.xml
4. 解决版本冲突

### Phase 3: 包路径修正 ⭐⭐
1. 检查是否有引用 base-common 模块的代码
2. 更新 import 语句 (如果需要)
3. 验证包路径正确性

### Phase 4: 清理 ⭐
1. 从父 pom.xml 移除 base-common 模块注册
2. 删除 base-common 目录
3. 验证编译

---

## ⚠️ **注意事项**

1. **utils vs util**: 
   - base-common 使用 `utils` (复数)
   - base-boot-base-core 使用 `util` (单数)
   - 需要统一为 `util`

2. **相同功能判断**:
   - 检查类名是否相同
   - 检查方法签名是否相似
   - 保留功能更完善的版本

3. **依赖版本**:
   - 如果目标模块已有相同依赖但版本不同
   - 优先使用新版本或父 POM 管理的版本

4. **编译验证**:
   - 每个阶段完成后执行编译验证
   - 确保没有引入新错误

---

## 📈 **预期成果**

- ✅ base-common 所有功能整合到 base-boot-base-core
- ✅ 无功能缺失
- ✅ 无编译错误
- ✅ 删除 base-common 模块
- ✅ 更新所有引用

---

**报告版本**: v1.0  
**编制日期**: 2026-04-01  
**状态**: ⏳ **准备执行**
