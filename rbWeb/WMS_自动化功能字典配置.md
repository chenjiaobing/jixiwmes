# WMS 自动化功能字典配置清单

## 📋 配置说明

本文档列出所有需要在系统后台配置的字典项，请系统管理员按此配置。

---

## 1. automation_rule_type（自动化规则类型）

**字典编码**: `automation_rule_type`  
**字典名称**: 自动化规则类型  
**用途**: 用于 BaseYukuConfList 区分不同类型的自动化规则

| 序号 | 字典文本 | 字典值 | 说明 | 默认启用 |
|-----|---------|--------|------|---------|
| 1 | 需求预测规则 | FORECAST | 配置需求预测相关参数 | ✅ |
| 2 | 计划自动审核规则 | AUTO_AUDIT | 配置计划自动审核阈值 | ✅ |
| 3 | 库存水位规则 | STOCK_LEVEL | 配置安全库存上下限 | ✅ |

**SQL 脚本**:
```sql
-- 插入字典主表
INSERT INTO sys_dict (dict_code, dict_name, del_flag, create_by, create_time) 
VALUES ('automation_rule_type', '自动化规则类型', 0, 'admin', NOW());

-- 插入字典子项
SET @dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'automation_rule_type');

INSERT INTO sys_dict_item (dict_id, item_text, item_value, item_sort, del_flag, create_by, create_time) 
VALUES 
  (@dict_id, '需求预测规则', 'FORECAST', 1, 0, 'admin', NOW()),
  (@dict_id, '计划自动审核规则', 'AUTO_AUDIT', 2, 0, 'admin', NOW()),
  (@dict_id, '库存水位规则', 'STOCK_LEVEL', 3, 0, 'admin', NOW());
```

---

## 2. forecast_cycle（预测周期）

**字典编码**: `forecast_cycle`  
**字典名称**: 预测周期  
**用途**: 配置需求预测的执行周期

| 序号 | 字典文本 | 字典值 | 说明 | 推荐场景 |
|-----|---------|--------|------|---------|
| 1 | 每日 | DAILY | 每天执行一次预测 | 高周转物料 |
| 2 | 每周 | WEEKLY | 每周执行一次预测 | 常规物料 ⭐推荐 |
| 3 | 每月 | MONTHLY | 每月执行一次预测 | 低值易耗品 |
| 4 | 每季度 | QUARTERLY | 每季度执行一次预测 | 长周期物料 |

**SQL 脚本**:
```sql
INSERT INTO sys_dict (dict_code, dict_name, del_flag, create_by, create_time) 
VALUES ('forecast_cycle', '预测周期', 0, 'admin', NOW());

SET @dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'forecast_cycle');

INSERT INTO sys_dict_item (dict_id, item_text, item_value, item_sort, del_flag, create_by, create_time) 
VALUES 
  (@dict_id, '每日', 'DAILY', 1, 0, 'admin', NOW()),
  (@dict_id, '每周', 'WEEKLY', 2, 0, 'admin', NOW()),
  (@dict_id, '每月', 'MONTHLY', 3, 0, 'admin', NOW()),
  (@dict_id, '每季度', 'QUARTERLY', 4, 0, 'admin', NOW());
```

---

## 3. forecast_algorithm（预测算法）

**字典编码**: `forecast_algorithm`  
**字典名称**: 预测算法  
**用途**: 配置需求预测使用的算法模型

| 序号 | 字典文本 | 字典值 | 算法说明 | 适用场景 |
|-----|---------|--------|---------|---------|
| 1 | 移动平均法 | MOVING_AVG | 简单平均历史数据 | 需求稳定的物料 |
| 2 | 加权平均法 | WEIGHTED_AVG | 近期数据权重更高 | 有趋势的物料 |
| 3 | 指数平滑法 | EXPONENTIAL | 指数加权平滑 ⭐推荐 | 大多数物料 |
| 4 | 季节性调整 | SEASONAL | 考虑季节性因素 | 季节性明显的物料 |

**SQL 脚本**:
```sql
INSERT INTO sys_dict (dict_code, dict_name, del_flag, create_by, create_time) 
VALUES ('forecast_algorithm', '预测算法', 0, 'admin', NOW());

SET @dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'forecast_algorithm');

INSERT INTO sys_dict_item (dict_id, item_text, item_value, item_sort, del_flag, create_by, create_time) 
VALUES 
  (@dict_id, '移动平均法', 'MOVING_AVG', 1, 0, 'admin', NOW()),
  (@dict_id, '加权平均法', 'WEIGHTED_AVG', 2, 0, 'admin', NOW()),
  (@dict_id, '指数平滑法', 'EXPONENTIAL', 3, 0, 'admin', NOW()),
  (@dict_id, '季节性调整', 'SEASONAL', 4, 0, 'admin', NOW());
```

---

## 4. stock_status（库存状态）

**字典编码**: `stock_status`  
**字典名称**: 库存状态  
**用途**: BusiStockList 库存状态筛选

| 序号 | 字典文本 | 字典值 | 颜色标识 | 说明 |
|-----|---------|--------|---------|------|
| 1 | 正常 | NORMAL | 🟢 绿色 | 库存处于合理范围 |
| 2 | 接近警戒线 | NEAR_WARNING | 🟠 橙色 | 库存偏低但未达警戒线 |
| 3 | 严重缺货 | LOW_STOCK | 🔴 红色 | 低于安全库存 |
| 4 | 超储 | OVER_STOCK | 🔵 蓝色 | 超过最高库存上限 |

**SQL 脚本**:
```sql
INSERT INTO sys_dict (dict_code, dict_name, del_flag, create_by, create_time) 
VALUES ('stock_status', '库存状态', 0, 'admin', NOW());

SET @dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'stock_status');

INSERT INTO sys_dict_item (dict_id, item_text, item_value, item_sort, del_flag, create_by, create_time) 
VALUES 
  (@dict_id, '正常', 'NORMAL', 1, 0, 'admin', NOW()),
  (@dict_id, '接近警戒线', 'NEAR_WARNING', 2, 0, 'admin', NOW()),
  (@dict_id, '严重缺货', 'LOW_STOCK', 3, 0, 'admin', NOW()),
  (@dict_id, '超储', 'OVER_STOCK', 4, 0, 'admin', NOW());
```

---

## 5. audit_status（审核状态）- 可选

**字典编码**: `audit_status`  
**字典名称**: 审核状态  
**用途**: BusiPlanList 计划审核状态显示

| 序号 | 字典文本 | 字典值 | 说明 |
|-----|---------|--------|------|
| 1 | 未审核 | PENDING | 待审核状态 |
| 2 | 自动审核通过 | AUTO_AUDITED | 系统自动审核 |
| 3 | 人工审核通过 | MANUAL_AUDITED | 人工审核通过 |
| 4 | 已驳回 | REJECTED | 审核被驳回 |

**SQL 脚本**:
```sql
INSERT INTO sys_dict (dict_code, dict_name, del_flag, create_by, create_time) 
VALUES ('audit_status', '审核状态', 0, 'admin', NOW());

SET @dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'audit_status');

INSERT INTO sys_dict_item (dict_id, item_text, item_value, item_sort, del_flag, create_by, create_time) 
VALUES 
  (@dict_id, '未审核', 'PENDING', 1, 0, 'admin', NOW()),
  (@dict_id, '自动审核通过', 'AUTO_AUDITED', 2, 0, 'admin', NOW()),
  (@dict_id, '人工审核通过', 'MANUAL_AUDITED', 3, 0, 'admin', NOW()),
  (@dict_id, '已驳回', 'REJECTED', 4, 0, 'admin', NOW());
```

---

## 6. task_type（任务类型）- 可选

**字典编码**: `task_type`  
**字典名称**: 定时任务类型  
**用途**: QuartzJobList 定时任务分类

| 序号 | 字典文本 | 字典值 | 对应 Job 类名 |
|-----|---------|--------|--------------|
| 1 | 需求预测 | DEMAND_FORECAST | com.base.modules.quartz.job.DemandForecastJob |
| 2 | 库存健康度分析 | STOCK_HEALTH | com.base.modules.quartz.job.StockHealthJob |
| 3 | 库存预警检查 | STOCK_WARNING | com.base.modules.quartz.job.StockWarningCheckJob |
| 4 | 自动补货 | AUTO_REPLENISH | com.base.modules.quartz.job.AutoReplenishJob |

**SQL 脚本**:
```sql
INSERT INTO sys_dict (dict_code, dict_name, del_flag, create_by, create_time) 
VALUES ('task_type', '定时任务类型', 0, 'admin', NOW());

SET @dict_id = (SELECT id FROM sys_dict WHERE dict_code = 'task_type');

INSERT INTO sys_dict_item (dict_id, item_text, item_value, item_sort, del_flag, create_by, create_time) 
VALUES 
  (@dict_id, '需求预测', 'DEMAND_FORECAST', 1, 0, 'admin', NOW()),
  (@dict_id, '库存健康度分析', 'STOCK_HEALTH', 2, 0, 'admin', NOW()),
  (@dict_id, '库存预警检查', 'STOCK_WARNING', 3, 0, 'admin', NOW()),
  (@dict_id, '自动补货', 'AUTO_REPLENISH', 4, 0, 'admin', NOW());
```

---

## 🎯 快速配置步骤

### 方式一：通过管理后台配置（推荐）

1. 登录系统管理后台
2. 进入 **系统管理** → **字典管理**
3. 点击 **新增字典**
4. 按上述配置填写 `字典编码`、` 字典名称`
5. 保存后，点击 **字典项** 按钮添加子项
6. 依次添加所有字典

### 方式二：通过 SQL 脚本配置

1. 复制上面的 SQL 脚本
2. 在数据库管理工具中执行
3. 刷新系统缓存（如有）
4. 验证字典是否生效

### 方式三：批量导入（大量字典时）

使用 JeecgBoot 的字典导入功能：
1. 下载字典导入模板
2. 按格式填写字典数据
3. 上传 Excel 文件
4. 确认导入结果

---

## ✅ 验证配置

配置完成后，请按以下步骤验证：

### 1. 验证字典是否生效

访问 BaseYukuConfList 页面：
- [ ] 「规则类型」下拉框能正常显示选项
- [ ] 选项文本与配置一致

访问 BusiStockList 页面：
- [ ] 「库存状态」下拉框能正常显示选项
- [ ] 选择不同状态能正确筛选数据

### 2. 验证前端映射

打开浏览器控制台，执行：
```javascript
// 验证字典是否加载
console.log('字典数据:', window._CONFIG.dict)
```

### 3. 常见问题排查

**问题 1: 下拉框为空**
- 检查字典编码是否正确（区分大小写）
- 检查字典项是否已添加
- 清除浏览器缓存

**问题 2: 字典值不匹配**
- 确认前端代码中的字典值与配置一致
- 检查 dictCode 属性是否正确

**问题 3: 排序不正确**
- 调整字典项的 `item_sort` 字段
- 重新加载页面

---

## 📝 配置记录表

| 字典编码 | 配置日期 | 配置人 | 状态 | 备注 |
|---------|---------|--------|------|------|
| automation_rule_type | | | ⏳ 待配置 | |
| forecast_cycle | | | ⏳ 待配置 | |
| forecast_algorithm | | | ⏳ 待配置 | |
| stock_status | | | ⏳ 待配置 | |
| audit_status | | | ⬜ 可选 | |
| task_type | | | ⬜ 可选 | |

---

## 🔧 维护说明

### 字典项新增

当需要新增字典项时：
1. 评估是否必须新增
2. 优先复用现有字典项
3. 确需新增时，按规范添加
4. 更新本文档

### 字典项修改

修改字典项注意：
1. 不要修改已有数据的字典值（item_value）
2. 可以修改字典文本（item_text）
3. 修改后需要测试影响范围

### 字典项删除

删除字典项前：
1. 确认无业务数据引用
2. 备份要删除的数据
3. 使用逻辑删除（del_flag=1）

---

## 📞 支持联系

- **配置咨询**: 系统管理员
- **技术支持**: 开发团队
- **文档维护**: 项目经理

---

**最后更新**: 2026-03-18  
**版本**: v1.0  
**下次审查**: 根据实际使用情况定期更新
