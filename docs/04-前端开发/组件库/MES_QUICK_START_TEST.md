# MES 系统测试 - 快速启动手册

**日期**: 2026-04-02  
**状态**: 🚀 **立即可用**

---

## ⚡ **超简单三步启动**

### 步骤 1️⃣: 打开三个 PowerShell 窗口

分别打开三个 PowerShell 窗口，我们将分别启动:
1. 后端服务
2. rbWeb (Vue2) 前端
3. rbWeb-vue3 (Vue3) 前端

---

### 步骤 2️⃣: 在第一个窗口启动后端

```powershell
# 复制粘贴以下命令到第一个 PowerShell 窗口
cd d:\项目代码\jixiwmes\java\base-boot-module-system
mvn spring-boot:run
```

**预期输出**:
```
  ____                 _         __  __             _        _ 
 / ___|  ___  __ _  __| | _   _ | \/  | __ _ _ __ | |_ __ _| |
 \___ \ / _ \/ _` |/ _` || | | || |\/| |/ _` | '_ \| __/ _` | |
  ___) |  __/ (_| | (_| || |_| || |  | | (_| | | | | || (_| | |
 |____/ \___|\__,_|\__,_| \__, ||_|  |_|\__,_|_| |_|\__\__,_|_|
                          |___/

✅ 后端服务启动成功!
📌 Swagger UI: http://localhost:8080/swagger-ui.html
```

---

### 步骤 3️⃣: 在第二个窗口启动 rbWeb (Vue2)

```powershell
# 复制粘贴以下命令到第二个 PowerShell 窗口
cd d:\项目代码\jixiwmes\rbWeb
npm run serve
```

**预期输出**:
```
App running at:
  ➜  Local:   http://localhost:3000/
  ➜  Network: http://192.168.x.x:3000/

✅ rbWeb (Vue2) 启动成功!
📌 访问地址：http://localhost:3000
```

---

### 步骤 4️⃣: 在第三个窗口启动 rbWeb-vue3 (Vue3)

```powershell
# 复制粘贴以下命令到第三个 PowerShell 窗口
cd d:\项目代码\jixiwmes\rbWeb-vue3
npm run dev
```

**预期输出**:
```
VITE v4.x.x  ready in xxx ms

➜  Local:   http://localhost:5173/
➜  Network: use --host to expose

✅ rbWeb-vue3 (Vue3) 启动成功!
📌 访问地址：http://localhost:5173
```

---

## 🎯 **开始测试**

### 1. 验证服务启动 ✅

**后端验证**:
```
浏览器访问：http://localhost:8080/swagger-ui.html
检查点：显示 5 个 MES Controller
- MesProductionOrderController
- MesOperationPlanController
- MesProcessRouteController
- MesWorkCenterController
- MesInspectionItemController
```

**rbWeb (Vue2) 验证**:
```
浏览器访问：http://localhost:3000
登录系统后，检查左侧菜单:
✅ MES 生产管理
  ├─ 生产工单
  ├─ 工序计划
  ├─ 工艺路线
  ├─ 工作中心
  └─ 检验项目
```

**rbWeb-vue3 (Vue3) 验证**:
```
浏览器访问：http://localhost:5173
登录系统后，检查左侧菜单:
✅ MES 生产管理
  ├─ 生产工单
  ├─ 工序计划
  ├─ 工艺路线
  ├─ 工作中心
  └─ 检验项目
```

---

### 2. 功能测试清单 🔍

#### ✅ 生产工单管理

**访问地址**:
- rbWeb: http://localhost:3000/wms/mes/productionOrder
- rbWeb-vue3: http://localhost:5173/wms/mes/productionOrder

**测试内容**:
- [ ] 列表正常加载
- [ ] 点击"新建生产工单"按钮
- [ ] 填写表单并提交
- [ ] 列表中显示新工单
- [ ] 编辑工单功能
- [ ] 删除工单功能
- [ ] 查询功能
- [ ] 分页功能

---

#### ✅ 工序计划管理

**访问地址**:
- rbWeb: http://localhost:3000/wms/mes/operationPlan
- rbWeb-vue3: http://localhost:5173/wms/mes/operationPlan

**测试内容**:
- [ ] 列表正常加载
- [ ] 新增工序计划
- [ ] 编辑工序计划
- [ ] 工序报工功能
- [ ] 进度跟踪

---

#### ✅ 工艺路线管理

**访问地址**:
- rbWeb: http://localhost:3000/wms/mes/processRoute
- rbWeb-vue3: http://localhost:5173/wms/mes/processRoute

**测试内容**:
- [ ] 列表正常加载
- [ ] 新增工艺路线
- [ ] 编辑工艺路线
- [ ] 发布/停用操作
- [ ] 复制功能

---

#### ✅ 工作中心管理

**访问地址**:
- rbWeb: http://localhost:3000/wms/mes/workCenter
- rbWeb-vue3: http://localhost:5173/wms/mes/workCenter

**测试内容**:
- [ ] 列表正常加载
- [ ] 新增工作中心
- [ ] 编辑工作中心
- [ ] 产能分析功能
- [ ] 排班入口

---

#### ✅ 检验项目管理

**访问地址**:
- rbWeb: http://localhost:3000/wms/mes/inspectionItem
- rbWeb-vue3: http://localhost:5173/wms/mes/inspectionItem

**测试内容**:
- [ ] 列表正常加载
- [ ] 新增检验项目
- [ ] 编辑检验项目
- [ ] 检验标准查看
- [ ] 质量判定测试

---

## 🐛 **常见问题快速解决**

### 问题 1: 后端编译失败

**错误**: `Compilation failure`

**解决**:
```powershell
# 清理并重新编译
cd d:\项目代码\jixiwmes\java
mvn clean install -pl base-boot-module-system -am -DskipTests
```

---

### 问题 2: 前端依赖缺失

**错误**: `Module not found`

**解决**:
```powershell
# rbWeb (Vue2)
cd d:\项目代码\jixiwmes\rbWeb
rmdir /s /q node_modules
del package-lock.json
npm install --registry=https://registry.npmmirror.com
npm run serve

# rbWeb-vue3 (Vue3)
cd d:\项目代码\jixiwmes\rbWeb-vue3
rmdir /s /q node_modules
del package-lock.json
npm install --registry=https://registry.npmmirror.com
npm run dev
```

---

### 问题 3: 端口被占用

**错误**: `Port 3000 is already in use`

**解决**:
```powershell
# 查找占用端口的进程
netstat -ano | findstr :3000

# 杀死进程 (假设 PID 是 12345)
taskkill /F /PID 12345

# 或者使用其他端口
npm run serve -- --port 3001
```

---

### 问题 4: 数据库连接失败

**错误**: `Communications link failure`

**解决**:
```powershell
# 检查 MySQL 服务
net start mysql

# 验证数据库配置
# 查看 java\base-boot-module-system\src\main\resources\application-dev.yml
# 确认数据库连接信息正确
```

---

## 📊 **测试报告模板**

### 测试结果汇总

| 模块 | rbWeb (Vue2) | rbWeb-vue3 (Vue3) |
|------|--------------|-------------------|
| 生产工单 | ☐ 通过 ☐ 失败 | ☐ 通过 ☐ 失败 |
| 工序计划 | ☐ 通过 ☐ 失败 | ☐ 通过 ☐ 失败 |
| 工艺路线 | ☐ 通过 ☐ 失败 | ☐ 通过 ☐ 失败 |
| 工作中心 | ☐ 通过 ☐ 失败 | ☐ 通过 ☐ 失败 |
| 检验项目 | ☐ 通过 ☐ 失败 | ☐ 通过 ☐ 失败 |

---

### Bug 记录

**Bug #001**:
```
标题：[简短描述]
模块：[生产工单/工序计划/工艺路线/工作中心/检验项目]
环境：[rbWeb/rbWeb-vue3]
严重程度：[P0/P1/P2/P3]
复现步骤：
1. ...
2. ...
预期结果：...
实际结果：...
```

---

## 📞 **文档索引**

### 核心文档
- 📄 [Phase 10 详细测试计划](file://d:/项目代码/jixiwmes/java/MES_PHASE10_FULL_TEST_PLAN.md)
- 📄 [Phase 10 执行指南](file://d:/项目代码/jixiwmes/java/MES_PHASE10_EXECUTION_GUIDE.md)
- 📄 [Phase 9 测试指南](file://d:/项目代码/jixiwmes/java/MES_PHASE9_ROUTE_CONFIG_AND_TEST_GUIDE.md)

### 源代码
- 📂 [rbWeb 源码](file://d:/项目代码/jixiwmes/rbWeb/src/views/wms/mes/)
- 📂 [rbWeb-vue3 源码](file://d:/项目代码/jixiwmes/rbWeb-vue3/src/views/wms/mes/)
- 📂 [后端 Controller](file://d:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms/mes/controller/)

---

## 🎉 **开始测试!**

**立即执行**:
1. 打开三个 PowerShell 窗口
2. 分别执行上述启动命令
3. 访问对应的地址
4. 按照测试清单逐项测试
5. 记录测试结果和 Bug

**祝测试顺利!** ✨

---

**版本**: v1.0  
**日期**: 2026-04-02  
**状态**: 🚀 **立即可用**
