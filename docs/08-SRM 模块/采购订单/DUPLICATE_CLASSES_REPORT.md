# base-boot-base-core 重复类检查与合并报告

**日期**: 2026-04-01  
**任务**: 检查并合并项目内的重复类  
**状态**: ⏳ **分析完成，等待执行**

---

## 📊 **重复类统计**

**总文件数**: ~500+ Java 文件  
**重复类数**: **38 个类** (有重复)  
**需处理**: 约 19 组重复

---

## 🔍 **重复类详细清单**

### 第 1 组：核心工具类

#### 1. Result.java (2 个) ⭐⭐⭐
- **位置 A**: `com.base.common.api.vo.Result` 
- **位置 B**: `org.jeecg.common.api.vo.Result`
- **策略**: **保留 com.base 版本，删除 org.jeecg 版本**
- **原因**: 统一包路径，使用新版本

#### 2. BaseController.java (2 个) ⭐⭐
- **位置 A**: `com.base.common.core.controller.BaseController`
- **位置 B**: `com.base.common.system.base.controller.BaseController`
- **策略**: **比较差异后合并**
- **检查**: 方法签名、字段、功能差异

#### 3. BaseEntity.java (2 个) ⭐⭐
- **位置 A**: `com.base.common.core.domain.BaseEntity`
- **位置 B**: `com.base.common.system.base.entity.BaseEntity`
- **策略**: **比较差异后合并**

---

### 第 2 组：常量与枚举

#### 4. CommonConstant.java (2 个) ⭐⭐⭐
- **位置 A**: `com.base.common.constant.CommonConstant`
- **位置 B**: `org.jeecg.common.constant.CommonConstant`
- **策略**: **保留 com.base 版本**

#### 5. CgformEnum.java (2 个) ⭐
- **位置 A**: `com.base.common.constant.enums.CgformEnum`
- **位置 B**: `org.jeecg.common.constant.enums.CgformEnum`
- **策略**: **保留 com.base 版本**

#### 6. SysRole.java (2 个) ⭐⭐
- **位置 A**: `com.base.common.core.domain.entity.SysRole`
- **位置 B**: `org.jeecg.modules.base.entity.SysRole`
- **策略**: **比较实体类字段，合并差异**

---

### 第 3 组：用户与安全

#### 7. LoginUser.java (2 个) ⭐⭐⭐
- **位置 A**: `com.base.common.core.domain.model.LoginUser`
- **位置 B**: `org.jeecg.common.system.vo.LoginUser`
- **策略**: **重要！仔细比较字段和方法**
- **影响**: 涉及 getSupplierCodes() 等方法

#### 8. OnlineAuth.java (2 个)
- **位置 A**: `com.base.common.aspect.annotation.OnlineAuth`
- **位置 B**: `org.jeecg.common.aspect.annotation.OnlineAuth`
- **策略**: **保留 com.base 版本**

#### 9. OnlineAuthDTO.java (2 个)
- **位置 A**: `com.base.common.api.dto.OnlineAuthDTO`
- **位置 B**: `org.jeecg.common.api.dto.OnlineAuthDTO`
- **策略**: **保留 com.base 版本**

---

### 第 4 组：查询相关

#### 10. QueryRuleEnum.java (3 个) ⭐⭐⭐
- **位置 A**: `com.base.common.system.query.QueryRuleEnum`
- **位置 B**: `com.base.common.util.superSearch.QueryRuleEnum`
- **位置 C**: `org.jeecg.common.system.query.QueryRuleEnum`
- **策略**: **三个版本比较，保留最完善的**

#### 11. QueryCondition.java (2 个)
- **位置 A**: `com.base.common.system.query.QueryCondition`
- **位置 B**: `org.jeecg.common.system.query.QueryCondition`
- **策略**: **保留 com.base 版本**

#### 12. QueryGenerator.java (2 个)
- **位置 A**: `com.base.common.system.query.QueryGenerator`
- **位置 B**: `org.jeecg.common.system.query.QueryGenerator`
- **策略**: **比较后合并**

#### 13. MatchTypeEnum.java (2 个)
- **位置 A**: `com.base.common.system.query.MatchTypeEnum`
- **位置 B**: `org.jeecg.common.system.query.MatchTypeEnum`
- **策略**: **保留 com.base 版本**

---

### 第 5 组：工具类

#### 14. DateUtils.java (3 个) ⭐⭐⭐
- **位置 A**: `com.base.common.util.DateUtils`
- **位置 B**: `com.base.common.util.utils.DateUtils`
- **位置 C**: `org.jeecg.common.util.DateUtils`
- **策略**: **三个版本比较，功能可能不同**

#### 15. HttpUtils.java (3 个) ⭐⭐
- **位置 A**: `com.base.common.util.HttpUtils`
- **位置 B**: `com.base.common.util.utils.http.HttpUtils`
- **位置 C**: `com.base.config.sign.util.HttpUtils`
- **策略**: **检查用途，可能不是重复**

#### 16. BeanUtils.java (2 个)
- **位置 A**: `com.base.common.system.util.BeanUtils`
- **位置 B**: `com.base.common.util.utils.bean.BeanUtils`
- **策略**: **可能都是包装类，保留一个**

#### 17. BarcodeUtil.java (2 个)
- **位置 A**: `com.base.common.util.BarcodeUtil`
- **位置 B**: `com.base.common.util.utils.barcode.BarcodeUtil`
- **策略**: **保留 com.base.common.util 版本**

#### 18. FileUtils.java (2 个)
- **位置 A**: `com.base.common.util.FileUtils`
- **位置 B**: `com.base.common.util.utils.file.FileUtils`
- **策略**: **检查功能差异**

#### 19. MinioUtil.java (2 个)
- **位置 A**: `com.base.common.util.MinioUtil`
- **位置 B**: `com.base.common.util.utils.file.MinioUtil`
- **策略**: **检查功能差异**

---

### 第 6 组：配置类

#### 20. MinioConfig.java (2 个) ⭐⭐
- **位置 A**: `com.base.common.config.MinioConfig`
- **位置 B**: `com.base.config oss.MinioConfig`
- **策略**: **可能配置不同，需比较**

---

### 第 7 组：VO 和 Model

#### 21. ComboModel.java (2 个)
- **位置 A**: `com.base.common.system.vo.ComboModel`
- **位置 B**: `org.jeecg.common.system.vo.ComboModel`
- **策略**: **保留 com.base 版本**

---

### 第 8 组：其他工具

#### 22. BrowserUtils.java (2 个)
- **位置 A**: `com.base.common.util.BrowserUtils`
- **位置 B**: `org.jeecg.common.util.BrowserUtils`
- **策略**: **保留 com.base 版本**

#### 23. IPUtils.java (2 个)
- **位置 A**: `com.base.common.util.IPUtils`
- **位置 B**: `com.base.common.util.utils.ip.IpUtils` (注意大小写)
- **策略**: **检查是否同一类**

#### 24. oConvertUtils.java (2 个)
- **位置 A**: `com.base.common.util.oConvertUtils`
- **位置 B**: `org.jeecg.common.util.oConvertUtils`
- **策略**: **保留 com.base 版本**

#### 25. TokenUtils.java (2 个)
- **位置 A**: `com.base.common.util.TokenUtils`
- **位置 B**: `org.jeecg.common.util.TokenUtils`
- **策略**: **保留 com.base 版本**

#### 26. UUIDGenerator.java (2 个)
- **位置 A**: `com.base.common.util.UUIDGenerator`
- **位置 B**: `org.jeecg.common.util.UUIDGenerator`
- **策略**: **保留 com.base 版本**

---

### 第 9 组：动态数据源工具

#### 27. DataSourceCachePool.java (2 个)
- **位置 A**: `com.base.common.util.dynamic.db.DataSourceCachePool`
- **位置 B**: `org.jeecg.common.util.dynamic.db.DataSourceCachePool`
- **策略**: **保留 com.base 版本**

#### 28. DbTypeUtils.java (2 个)
- **位置 A**: `com.base.common.util.dynamic.db.DbTypeUtils`
- **位置 B**: `org.jeecg.common.util.dynamic.db.DbTypeUtils`
- **策略**: **保留 com.base 版本**

#### 29. DynamicDBUtil.java (2 个)
- **位置 A**: `com.base.common.util.dynamic.db.DynamicDBUtil`
- **位置 B**: `org.jeecg.common.util.dynamic.db.DynamicDBUtil`
- **策略**: **保留 com.base 版本**

#### 30. FreemarkerParseFactory.java (2 个)
- **位置 A**: `com.base.common.util.dynamic.db.FreemarkerParseFactory`
- **位置 B**: `org.jeecg.common.util.dynamic.db.FreemarkerParseFactory`
- **策略**: **保留 com.base 版本**

---

### 第 10 组：字符串工具

#### 31. StringUtils.java (2 个) ⭐⭐⭐
- **位置 A**: `com.base.common.util.utils.StringUtils`
- **位置 B**: `com.base.common.utils.StringUtils` (注意 utils vs util)
- **策略**: **重要工具类，仔细比较**

---

## 📝 **合并策略**

### 优先级分类

#### P0 - 高优先级 (影响编译) ⭐⭐⭐
1. **Result.java** - 核心返回类型
2. **LoginUser.java** - 涉及 getSupplierCodes() 问题
3. **QueryRuleEnum.java** - 3 个版本
4. **DateUtils.java** - 3 个版本
5. **StringUtils.java** - 核心工具类

#### P1 - 中优先级 (功能相关) ⭐⭐
1. **BaseController.java**
2. **BaseEntity.java**
3. **SysRole.java**
4. **MinioConfig.java**
5. **HttpUtils.java** (3 个)

#### P2 - 低优先级 (可直接删除) ⭐
- 其他 VO、DTO、常量类等

---

## 🔧 **执行计划**

### Phase 1: 检查差异 ⭐⭐⭐
对每个重复类:
1. 读取两个文件内容
2. 比较代码差异
3. 判断是否完全相同
4. 记录差异点

### Phase 2: 合并或删除 ⭐⭐⭐
**无差异**:
- ✅ 直接删除旧版本 (org.jeecg 包)
- ✅ 保留新版本 (com.base 包)

**有差异**:
- ✅ 合成功能更完善的版本
- ✅ 或创建新文件整合双方功能

### Phase 3: 验证 ⭐⭐
1. 编译验证
2. 检查引用是否正确
3. 修复 import 语句

---

## 💡 **建议方案**

### 快速方案 (推荐) ⭐⭐⭐

**步骤**:
1. 优先处理 P0 高优先级的 5 个类
2. 对于 org.jeecg 包的类，直接删除
3. 保留 com.base 包的所有类
4. 编译验证

**预计工时**: 1-2 小时

### 完整方案 ⭐⭐

**步骤**:
1. 逐个检查所有 38 个重复类
2. 详细比较代码差异
3. 智能合并每个类
4. 全面测试

**预计工时**: 4-8 小时

---

## 📈 **预期成果**

- ✅ 消除 38 个重复类
- ✅ 统一包路径规范
- ✅ 解决潜在的类冲突
- ✅ 提高代码可维护性

---

**报告版本**: v1.0  
**编制日期**: 2026-04-01  
**状态**: ⏳ **分析完成，等待执行指令**

🎉 **重复类识别完成!** 请选择执行方案! 💪✨
