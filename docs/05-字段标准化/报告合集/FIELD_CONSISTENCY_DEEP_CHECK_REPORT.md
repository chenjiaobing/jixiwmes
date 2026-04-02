# 全栈字段一致性深度检查报告

**生成时间**: 2026-03-31 20:11:46
**扫描范围**: 前端 (rbWeb, rbWeb-vue3) + 后端 (Java 所有模块)

## 📊 统计汇总

- **总问题数**: 214
- **涉及文件数**: 201

### 按问题类型分类

- **InconsistentStyle**: 214 处

### 按字段分类 (Top 20)

| 旧字段 | 出现次数 | 应改为 |
|--------|----------|--------|
| whNo, wh_no | 187 | 统一风格 |
| GOODS_NO, goods_no | 10 | 统一风格 |
| goods_name, GOODS_NAME | 6 | 统一风格 |
| WH_NO, whNo, wh_no | 5 | 统一风格 |
| whNo, WH_NO | 2 | 统一风格 |
| warehouse_code, warehouseCode | 2 | 统一风格 |
| factory, FACTORY | 1 | 统一风格 |
| WH_NO, wh_no | 1 | 统一风格 |

### 按项目分类


## 📋 详细问题清单


## 🔧 修复建议

### 高优先级 (必须修复)

✅ 无高优先级问题

### 中优先级 (建议修复)

共 214 处命名风格不一致:

建议统一使用 camelCase (小驼峰) 命名法:
- Java/JavaScript: `supplierCode`, `materialCode`
- 数据库：`supplier_code`, `material_code`
- 常量：`SUPPLIER_CODE`, `MATERIAL_CODE`

### 自动化修复工具

可以使用以下脚本批量修复:

```bash
# 前端代码修复
cd d:/项目代码/jixiwmes
python java/batch_rename_fields.py

# 后端 Java 代码修复
python java/batch_rename_java_fields.py
```

## ✅ 下一步行动

1. ⭐⭐⭐⭐⭐ 优先修复非标准字段 (`suplyCode`, `goodsNo` 等)
2. ⭐⭐⭐ 统一命名风格 (camelCase vs snake_case)
3. ⭐⭐ 更新数据库字段名 (执行 SQL 脚本)
4. ⭐⭐ 验证编译和运行

---
**报告生成完成**
