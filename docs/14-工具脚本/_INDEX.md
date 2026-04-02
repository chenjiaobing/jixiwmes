# 🛠️ 项目脚本工具索引

**最后更新**: 2026-04-01  
**脚本总数**: 87 个  
**状态**: ✅ 已完成分类整理

---

## 📂 脚本分类

### 文档处理 (40+ 个)
自动化文档分类、整理、生成的 Python 脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [smart_classify_documents](./文档处理/smart_classify_documents.py) | Python | 智能文档分类主脚本 |
| [generate_category_indexes](./文档处理/generate_category_indexes.py) | Python | 批量生成分类索引 |
| [classify_scripts](./文档处理/classify_scripts.py) | Python | 脚本文件分类工具 |
| [auto_replace_phase1](./文档处理/auto_replace_phase1.py) | Python | 批量替换 Phase1 |
| [auto_replace_phase2](./文档处理/auto_replace_phase2.py) | Python | 批量替换 Phase2 |
| [auto_replace_phase3](./文档处理/auto_replace_phase3.py) | Python | 批量替换 Phase3 |
| [auto_replace_phase4](./文档处理/auto_replace_phase4.py) | Python | 批量替换 Phase4 |
| [batch-replace-imports](./文档处理/batch-replace-imports.py) | Python | 批量替换导入 |
| [batch_fix_getter_setter](./文档处理/batch_fix_getter_setter.py) | Python | 修复 getter/setter |
| [cleanup_basic_busi](./文档处理/cleanup_basic_busi.py) | Python | 清理基本业务类 |
| [comment_complex_utils](./文档处理/comment_complex_utils.py) | Python | 注释复杂工具类 |
| [copy_busi_to_basic](./文档处理/copy_busi_to_basic.py) | Python | 复制 busi 到 basic |
| [copy_entity_to_api](./文档处理/copy_entity_to_api.py) | Python | 复制实体到 API |
| [fix_all_and_rebuild](./文档处理/fix_all_and_rebuild.py) | Python | 修复所有并重建 |
| ...等 | ... | ...其他文档处理脚本 |

---

### Maven 编译 (10+ 个)
Maven 编译、构建相关的批处理和 PowerShell 脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [build-available-modules](../11-部署运维/CI-CD/build-available-modules.bat) | 批处理 | 构建可用模块 |
| [compile-wms-basic](../11-部署运维/CI-CD/compile-wms-basic.bat) | 批处理 | 编译 WMS 基础模块 |
| ...等 | ... | ...更多编译脚本 |

---

### 字段标准化 (10+ 个)
字段重命名、标准化相关的脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [batch_rename_fields](../../05-字段标准化/脚本工具/batch_rename_fields.py) | Python | 批量重命名字段 |
| [batch_rename_fields_standardization](../../05-字段标准化/脚本工具/batch_rename_fields_standardization.py) | Python | 字段标准化重命名 |
| [batch_rename_java_fields](../../05-字段标准化/脚本工具/batch_rename_java_fields.py) | Python | Java 字段批量重命名 |
| [complete_field_standardization](../../05-字段标准化/脚本工具/complete_field_standardization.py) | Python | 完成字段标准化 |
| [deep_sync_field_standardization](../../05-字段标准化/脚本工具/deep_sync_field_standardization.py) | Python | 深度同步字段标准化 |
| [ultra_deep_field_check](../../05-字段标准化/脚本工具/ultra_deep_field_check.py) | Python | 超深字段检查 |
| [unify_field_naming_style](../../05-字段标准化/脚本工具/unify_field_naming_style.py) | Python | 统一字段命名风格 |

---

### Python 服务 (5 个)
AI 预测、机器学习相关的 Python 服务

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [arima_model](../../10-AI 与预测/Python 服务/arima_model.py) | Python | ARIMA 预测模型 |
| [forecast_service](../../10-AI 与预测/Python 服务/forecast_service.py) | Python | 预测服务 |
| [lstm_model](../../10-AI 与预测/Python 服务/lstm_model.py) | Python | LSTM 深度学习模型 |
| [prophet_model](../../10-AI 与预测/Python 服务/prophet_model.py) | Python | Prophet 预测模型 |
| [test_e2e_integration](../../10-AI 与预测/Python 服务/test_e2e_integration.py) | Python | E2E 集成测试 |

---

### CI-CD (10+ 个)
持续集成、持续部署相关的自动化脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [auto-replace-package-phase1](../11-部署运维/CI-CD/auto-replace-package-phase1.bat) | 批处理 | 自动替换包名 Phase1 |
| [check-package-replace](../11-部署运维/CI-CD/check-package-replace.bat) | 批处理 | 检查包替换 |
| [manual-replace-guide](../11-部署运维/CI-CD/manual-replace-guide.bat) | 批处理 | 手动替换指南 |
| [auto-replace-package-phase1](../11-部署运维/CI-CD/auto-replace-package-phase1.ps1) | PowerShell | 自动替换包名 (PS) |
| [update-package-path](../11-部署运维/CI-CD/update-package-path.ps1) | PowerShell | 更新包路径 |
| ...等 | ... | ...更多 CI/CD 脚本 |

---

### 故障排查 (2 个)
测试、诊断相关的脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [phase2_integration_test](./故障排查/phase2_integration_test.py) | Python | Phase2 集成测试 |
| [diagnose](./故障排查/diagnose.ps1) | PowerShell | 诊断工具 |

---

### MES 模块 (5 个)
MES 模块相关脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [start-mes-test](./MES 模块/start-mes-test.bat) | 批处理 | 启动 MES 测试 |
| [mes-full-test](./MES 模块/mes-full-test.ps1) | PowerShell | MES 完整测试 |
| [mes-full-test-fixed](./MES 模块/mes-full-test-fixed.ps1) | PowerShell | MES 固定测试 |
| [fix-mes-controller-result](./MES 模块/fix-mes-controller-result.ps1) | PowerShell | 修复 MES Controller 返回 |
| [migrate_mes_to_system](./MES 模块/migrate_mes_to_system.ps1) | PowerShell | 迁移 MES 到 System |

---

### WMS 模块 (3 个)
WMS 模块相关脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [add_wmsgoodsutil_dependencies](./WMS 模块/add_wmsgoodsutil_dependencies.py) | Python | 添加 WmsGoodsUtil 依赖 |
| [add_matsushita_dep](./WMS 模块/add_matsushita_dep.py) | Python | 添加松下依赖 |
| [implement_function_todos](./WMS 模块/implement_function_todos.py) | Python | 实现功能 TODO |

---

### 其他脚本 (若干)
其他工具脚本

| 脚本名 | 类型 | 说明 |
|--------|------|------|
| [start-rbweb-frontend](./其他脚本/start-rbweb-frontend.bat) | 批处理 | 启动 rbWeb 前端 |
| [start-rbweb-vue3-frontend](./其他脚本/start-rbweb-vue3-frontend.bat) | 批处理 | 启动 Vue3 前端 |
| [setup-tests](./其他脚本/setup-tests.bat) | 批处理 | 设置测试 |
| [rbWeb 批量改造脚本](./其他脚本/批量改造 busi 模块.ps1) | PowerShell | 批量改造 busi 模块 |
| ...等 | ... | ...更多其他脚本 |

---

## 💡 使用说明

### 运行环境

- **Python 脚本**: 需要 Python 3.x 环境
- **批处理 (.bat)**: Windows 命令行直接运行
- **PowerShell (.ps1)**: 需要 PowerShell 环境

### 使用建议

1. **文档处理脚本**
   - 用于批量处理 Java 代码
   - 支持自动替换、修复、重构
   - 使用前请先预览确认

2. **字段标准化脚本**
   - 用于统一字段命名
   - 包含完整的报告和 SQL 生成
   - 建议按顺序执行

3. **CI-CD 脚本**
   - 用于模块迁移和包替换
   - 支持批量操作
   - 建议先备份再执行

4. **AI 预测服务**
   - 独立运行的 Python 服务
   - 需要安装相应的 ML 库
   - 提供 RESTful API

### 注意事项

1. ⚠️ **权限要求**: 运行前请确保有相应权限
2. ⚠️ **环境配置**: 部分脚本可能需要特定环境配置
3. ⚠️ **备份优先**: 重要操作前请做好备份
4. ⚠️ **预览确认**: 建议先使用预览模式查看效果
5. ⚠️ **阅读文档**: 使用前请先阅读脚本内容了解功能

---

## 🔧 快速查找

### PowerShell 搜索

```powershell
# 按文件名搜索
Get-ChildItem docs -Recurse -Filter "*fix*.py"

# 按内容搜索
Select-String -Path docs -Pattern "def main" -Include *.py
```

### VS Code 全局搜索
- `Ctrl+Shift+F` 全局搜索
- 使用 `*.py` 或 `*.bat` 或 `*.ps1` 过滤

---

## 📊 脚本统计

| 分类 | Python | 批处理 | PowerShell | 总计 |
|------|--------|--------|------------|------|
| **文档处理** | ~35 | ~2 | ~3 | ~40 |
| **字段标准化** | ~7 | - | - | 7 |
| **Python 服务** | 5 | - | 1 | 6 |
| **CI-CD** | - | ~5 | ~5 | ~10 |
| **Maven 编译** | - | ~5 | - | ~5 |
| **MES 模块** | - | 1 | 4 | 5 |
| **WMS 模块** | 3 | - | - | 3 |
| **故障排查** | 1 | - | 1 | 2 |
| **其他脚本** | - | ~3 | ~2 | ~5 |
| **总计** | **~51** | **~16** | **~16** | **~83** |

---

## 🎯 常用场景

### 场景 1: 批量修改 Java 代码

推荐工具:
1. `auto_replace_phase*.py` - 分阶段批量替换
2. `batch_fix_getter_setter.py` - 修复 getter/setter
3. `fix_all_and_rebuild.py` - 全面修复重建

---

### 场景 2: 字段标准化

推荐工具:
1. `batch_rename_fields.py` - 批量重命名
2. `deep_sync_field_standardization.py` - 深度同步
3. `unify_field_naming_style.py` - 统一风格

---

### 场景 3: 模块迁移

推荐工具:
1. `migrate-wms-*.bat` - WMS 模块迁移
2. `auto-replace-package-*.ps1` - 包名替换
3. `update-package-path.ps1` - 路径更新

---

### 场景 4: AI 预测

推荐工具:
1. `arima_model.py` - ARIMA 模型
2. `lstm_model.py` - LSTM 深度学习
3. `prophet_model.py` - Prophet 时间序列

---

## 🔙 返回目录

- [返回主索引](../_INDEX.md)
- [返回项目根目录](../../..)

---

*本文档由脚本分类工具自动生成并维护*  
*文档版本：v1.0*  
*生成时间：2026-04-01 18:20*
