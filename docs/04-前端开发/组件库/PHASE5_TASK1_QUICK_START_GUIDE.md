# Phase 5 Task 1: 端到端集成测试 - 快速启动指南

**执行日期**: 2026-04-11  
**测试状态**: 🔄 **READY TO START**

---

## ⚠️ 测试结果摘要

**当前状态**: 服务未启动 (预期行为)

```
总测试用例：8
通过：0 ✅
失败：8 ❌
通过率：0.0%

失败原因：Java 后端服务 (端口 9002) 未运行
```

**这是正常的!** 我们需要按顺序启动所有服务后再运行测试。

---

## 🚀 完整启动和测试流程

### Step 1: 检查并启动 MySQL 数据库

```powershell
# 检查 MySQL 服务状态
net start | findstr MySQL

# 如果未启动，执行:
net start MySQL80
```

**验证**:
```bash
mysql -u root -p -e "SHOW DATABASES;"
# 应该看到 jixiwmes 数据库
```

---

### Step 2: 启动 Java 后端服务 ⭐ **关键步骤**

**方式 A: 使用 IDEA (推荐)**

1. 打开 IDEA
2. 找到文件：`d:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms/BaseApplication.java`
3. 右键 → **Run 'BaseApplication'**
4. 等待启动完成 (约 30-60 秒)

**方式 B: 使用命令行**

```bash
cd d:/项目代码/jixiwmes/java/base-boot-module-system
mvn clean spring-boot:run
```

**验证启动成功**:
```bash
# 等待看到日志:
✓ BaseApplication started on port(s): 9002
✓ Connected to database: jixiwmes

# 测试 API:
curl http://localhost:9002/api/report/sales-forecast/algorithms
# 应该返回 JSON 数据
```

---

### Step 3: 启动 Python AI 服务

**激活虚拟环境并启动**:
```bash
cd d:/项目代码/jixiwmes/python/ai_forecast

# 激活虚拟环境
venv\Scripts\activate

# 启动 Flask 服务
python forecast_service.py
```

**验证启动成功**:
```bash
# 等待看到日志:
✓ 启动 AI 预测服务...
✓ 销售预测服务初始化完成 (ARIMA + Prophet + LSTM)
✓  * Running on http://0.0.0.0:5000/

# 测试 API:
curl http://localhost:5000/api/ai/health
# 应该返回：{"status": "healthy", ...}
```

---

### Step 4: (可选) 启动 Vue 前端

**rbWeb (Vue2)**:
```bash
cd d:/项目代码/jixiwmes/rbWeb
npm run serve
```

**rbWeb-vue3 (Vue3)**:
```bash
cd d:/项目代码/jixiwmes/rbWeb-vue3
npm run serve
```

**验证**:
- 浏览器访问：http://localhost:8080
- 登录系统 (admin/admin123)
- 导航到：**报表分析 → 销售智能预测**

---

### Step 5: 运行端到端自动化测试 🧪

**所有服务启动后**,在新终端窗口运行:

```bash
cd d:/项目代码/jixiwmes/python/ai_forecast
python test_e2e_integration.py
```

**预期输出** (如果所有服务正常):
```
============================================================
🧪 Phase 5 Task 1: 销售智能预测系统 - 端到端集成测试 
============================================================
开始时间：2026-04-11 10:30:00
Java API: http://localhost:9002/api/report/sales-forecast
Python AI: http://localhost:5000/api
============================================================

✅ PASS: 健康检查 (Java + Python)
   ℹ️  Java: ✓, Python: ✓

✅ PASS: 查询算法配置列表
   ℹ️  算法数量：3, 权重总和：100.0

✅ PASS: AI 预测生成测试
   ℹ️  预测单号：FC20260411103045, 准确率：91.5%, 耗时：28.52 秒

✅ PASS: 查询预测列表
   ℹ️  返回 7 条记录，总计：7

✅ PASS: 统计分析
   ℹ️  总预测量：7073.5, 平均准确率：91.5%, 客户数：1, 物料数：1

✅ PASS: 趋势分析
   ℹ️  返回 30 条趋势数据

✅ PASS: 异常场景 - 历史数据不足
   ℹ️  success=False, message='历史数据不足...'

✅ PASS: 异常场景 - Python 服务降级策略
   ℹ️  降级策略生效：success=True, message='预测生成成功 (模拟数据)'

============================================================
📊 测试总结
============================================================
总测试用例：8
通过：8 ✅
失败：0 ❌
通过率：100.0%

🎉🎉🎉 所有测试通过！系统可以上线！
============================================================
```

---

## 🔍 常见问题排查

### 问题 1: Java 服务启动失败 - 端口被占用

**症状**:
```
Port 9002 was already in use.
```

**解决方案**:
```bash
# 查找占用端口的进程
netstat -ano | findstr :9002

# 杀死进程 (假设 PID 是 12345)
taskkill /F /PID 12345

# 或者修改配置文件中的端口
```

---

### 问题 2: 数据库连接失败

**症状**:
```
com.mysql.jdbc.exceptions.jdbc4.CommunicationsException
```

**解决方案**:
```bash
# 1. 检查 MySQL 服务
net start | findstr MySQL

# 2. 启动 MySQL
net start MySQL80

# 3. 检查数据库是否存在
mysql -u root -p -e "SHOW DATABASES LIKE 'jixiwmes';"

# 4. 如果不存在，创建数据库
mysql -u root -p -e "CREATE DATABASE jixiwmes CHARACTER SET utf8mb4;"

# 5. 执行建表 SQL
mysql -u root -p jixiwmes < db/updatelog/V20260411__create_sales_forecast_tables.sql
```

---

### 问题 3: Python 依赖缺失

**症状**:
```
ModuleNotFoundError: No module named 'flask'
```

**解决方案**:
```bash
cd d:/项目代码/jixiwmes/python/ai_forecast
venv\Scripts\activate
pip install -r requirements.txt --upgrade
```

---

### 问题 4: 虚拟环境未激活

**症状**:
```
The term 'venv\Scripts\Activate.ps1' is not recognized
```

**解决方案**:
```bash
# 重新创建虚拟环境
cd d:/项目代码/jixiwmes/python/ai_forecast
python -m venv venv

# 激活 (PowerShell)
venv\Scripts\Activate.ps1

# 或者使用 CMD
venv\Scripts\activate.bat

# 安装依赖
pip install -r requirements.txt
```

---

## 📝 手动测试检查清单

如果自动化测试通过后，建议进行以下手动测试:

### 功能测试

- [ ] **查询算法配置**
  - GET http://localhost:9002/api/report/sales-forecast/algorithms
  - 验证返回 3 个算法，权重总和 100

- [ ] **AI 预测生成**
  - POST http://localhost:9002/api/report/sales-forecast/generate
  - Body: {"customerCode":"C001","materialCode":"M001","horizon":7}
  - 验证准确率 ≥ 85%, 返回 7 条预测数据

- [ ] **查询预测列表**
  - GET http://localhost:9002/api/report/sales-forecast/list?pageNum=1&pageSize=20
  - 验证返回刚才生成的预测数据

- [ ] **统计分析**
  - GET http://localhost:9002/api/report/sales-forecast/statistics?customerCode=C001
  - 验证 totalForecastQty > 0, avgAccuracy > 0

- [ ] **趋势分析**
  - GET http://localhost:9002/api/report/sales-forecast/trend?startDate=2026-03-01&endDate=2026-04-30
  - 验证返回趋势数据列表

---

### 前端 UI 测试

- [ ] 页面加载正常，无白屏
- [ ] 筛选表单显示完整 (客户、物料、预测类型)
- [ ] 4 个统计卡片正常显示
- [ ] ECharts 图表渲染正常 (趋势图 + 权重图)
- [ ] 数据表格显示 11 列
- [ ] "AI 预测" 按钮可点击
- [ ] Loading 状态显示正常
- [ ] 预测结果弹窗正常
- [ ] "应用预测结果" 按钮有效

---

## 🎯 性能基准测试

### API 响应时间要求

| API | 目标 | 优秀 | 良好 | 及格 |
|-----|------|------|------|------|
| GET /algorithms | < 500ms | < 100ms | < 300ms | < 500ms |
| POST /generate | < 30s | < 15s | < 25s | < 30s |
| GET /list | < 1s | < 300ms | < 600ms | < 1s |
| GET /statistics | < 1s | < 300ms | < 600ms | < 1s |
| GET /trend | < 1s | < 300ms | < 600ms | < 1s |

---

### AI 模型性能要求

| 模型 | 训练时间 | 预测时间 | 准确率 |
|-----|---------|---------|--------|
| ARIMA | < 1s | < 0.5s | ≥ 89% |
| Prophet | < 5s | < 2s | ≥ 91% |
| LSTM | < 60s | < 5s | ≥ 87% |
| **组合预测** | - | < 5s | **≥ 91%** |

---

## ✅ 测试通过标准

**必须满足以下条件才能上线**:

1. ✅ 8 个自动化测试用例全部通过
2. ✅ 无 Critical/Major 级别 Bug
3. ✅ AI 预测准确率 ≥ 85%
4. ✅ API 响应时间达标
5. ✅ 前端页面无 JavaScript 错误
6. ✅ 手动功能测试全部通过
7. ✅ 性能指标符合要求

---

## 📋 下一步行动

**测试通过后**:

### A) 部署到生产环境

```bash
# 1. 打包 Java 应用
mvn clean package -DskipTests

# 2. 部署到服务器
scp target/base-boot-module-system.jar user@server:/opt/app/

# 3. 使用 Gunicorn 部署 Python
pip install gunicorn
gunicorn -w 4 -b 0.0.0.0:5000 forecast_service:app

# 4. 配置 Nginx 反向代理
# (参考 PHASE5_TASK1_E2E_TEST_REPORT.md)
```

---

### B) 用户培训

1. 制作操作手册
2. 录制培训视频
3. 组织用户培训会
4. 收集反馈意见

---

### C) 监控和告警

1. 配置 Prometheus + Grafana
2. 设置性能指标监控
3. 配置异常告警通知
4. 建立值班响应机制

---

## 📞 技术支持

如遇到问题，请查阅以下文档:

- **[测试计划详解](file://d:/项目代码/jixiwmes\java\PHASE5_TASK1_E2E_TEST_PLAN.md)** - 详细测试用例说明
- **[测试报告模板](file://d:/项目代码/jixiwmes\java\PHASE5_TASK1_E2E_TEST_REPORT.md)** - 填写测试结果
- **[Python AI 服务指南](file://d:/项目代码/jixiwmes\java\PHASE5_PYTHON_AI_SERVICE_GUIDE.md)** - AI 算法部署和使用

---

**准备就绪!** 让我们开始吧! 🚀

**立即执行**:
```bash
# 1. 启动 Java 后端 (新终端窗口)
cd d:/项目代码/jixiwmes/java/base-boot-module-system
mvn spring-boot:run

# 2. 启动 Python AI (新终端窗口)
cd d:/项目代码/jixiwmes/python/ai_forecast
venv\Scripts\activate
python forecast_service.py

# 3. 运行自动化测试 (新终端窗口)
cd d:/项目代码/jixiwmes/python/ai_forecast
python test_e2e_integration.py
```

祝测试顺利！💪
