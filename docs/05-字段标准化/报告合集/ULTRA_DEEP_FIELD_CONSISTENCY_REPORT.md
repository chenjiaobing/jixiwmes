# 全栈字段一致性超深度检查报告

**生成时间**: 2026-03-31 20:19:37
**检查范围**: Entity/XML/Vue 三层映射关系

## 📊 统计汇总

- **总问题数**: 1
- **高优先级**: 0
- **中优先级**: 1
- **扫描 Entity 类**: 6
- **扫描 XML 映射**: 0
- **扫描 Vue 组件**: 1951

### 按严重程度分类

- **🔴 HIGH (高优先级)**: 0 处
- **🟡 MEDIUM (中优先级)**: 1 处

## 🔴 高优先级问题 (必须修复)

✅ 无高优先级问题

## 🟡 中优先级问题 (建议修复)

### 1. Inconsistent_Field_Variants

- **业务概念**: warehouse.code
- **问题**: Multiple variants found: {'warehouseCode', 'whNo'}
- **涉及文件数**: 203
- **推荐标准**: warehouseCode

## 📋 Entity 与 XML 映射关系详情

### 已扫描的 Entity 类

#### ApiEntity

- **文件**: `d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\pdaapi\entity\ApiEntity.java`
- **字段数**: 33
**字段映射**:
  - `id` → `id`
  - `query01` → `query01`
  - `query02` → `query02`
  - `query03` → `query03`
  - `query04` → `query04`
  - `query05` → `query05`
  - `query06` → `query06`
  - `query07` → `query07`
  - `query08` → `query08`
  - `query09` → `query09`
  ... and 23 more

#### ApiResultEntity

- **文件**: `d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\pdaapi\entity\ApiResultEntity.java`
- **字段数**: 32
**字段映射**:
  - `id` → `id`
  - `query01` → `query01`
  - `query02` → `query02`
  - `query03` → `query03`
  - `query04` → `query04`
  - `query05` → `query05`
  - `query06` → `query06`
  - `query07` → `query07`
  - `query08` → `query08`
  - `query09` → `query09`
  ... and 22 more

#### DayinEntity

- **文件**: `d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\print\entity\DayinEntity.java`
- **字段数**: 51
**字段映射**:
  - `id` → `id`
  - `query01` → `query01`
  - `query02` → `query02`
  - `query03` → `query03`
  - `query04` → `query04`
  - `query05` → `query05`
  - `query06` → `query06`
  - `query07` → `query07`
  - `query08` → `query08`
  - `query09` → `query09`
  ... and 41 more

#### SpsApiEntity

- **文件**: `d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\sps\entity\SpsApiEntity.java`
- **字段数**: 21
**字段映射**:
  - `id` → `id`
  - `query01` → `query01`
  - `query02` → `query02`
  - `query03` → `query03`
  - `query04` → `query04`
  - `query05` → `query05`
  - `query06` → `query06`
  - `query07` → `query07`
  - `query08` → `query08`
  - `query09` → `query09`
  ... and 11 more

#### mapEntity

- **文件**: `d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\print\entity\mapEntity.java`
- **字段数**: 20
**字段映射**:
  - `query01` → `query01`
  - `query02` → `query02`
  - `query03` → `query03`
  - `query04` → `query04`
  - `query05` → `query05`
  - `query06` → `query06`
  - `query07` → `query07`
  - `query08` → `query08`
  - `query09` → `query09`
  - `query10` → `query10`
  ... and 10 more

#### wmientity

- **文件**: `d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\dataCenter\entity\wmientity.java`
- **字段数**: 99
**字段映射**:
  - `query01` → `query01`
  - `query02` → `query02`
  - `query03` → `query03`
  - `query04` → `query04`
  - `query05` → `query05`
  - `query06` → `query06`
  - `query07` → `query07`
  - `query08` → `query08`
  - `query09` → `query09`
  - `query10` → `query10`
  ... and 89 more

## 🔧 修复建议

### 针对高优先级问题

1. ⭐⭐⭐⭐⭐ 立即检查 Entity 与 XML 映射不匹配的类
2. ⭐⭐⭐⭐ 添加缺失的@Result 或@TableField 注解
3. ⭐⭐⭐ 更新相关的 CRUD 操作

### 针对中优先级问题

1. ⭐⭐⭐ 统一前端字段命名
2. ⭐⭐ 使用 TypeScript 接口定义规范字段
3. ⭐⭐ 建立字段命名文档

## ✅ 下一步行动

1. ⭐⭐⭐⭐⭐ 修复 Entity-XML 映射不匹配
2. ⭐⭐⭐⭐ 统一前端字段使用
3. ⭐⭐⭐ 编译验证
4. ⭐⭐ 端到端测试

---
**超深度检查报告生成完成**
