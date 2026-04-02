# MES 系统开发 - Phase 10 执行指南

**日期**: 2026-04-02  
**阶段**: Phase 10 - 全面功能测试与优化  
**状态**: 🚀 **立即执行**

---

## 🎯 **快速启动**

### 方式 A: 使用 PowerShell 脚本 ⭐⭐⭐ (推荐)

```powershell
# 在项目根目录执行
.\mes-full-test.ps1
```

**交互式菜单**:
```
请选择要启动的服务:
1. 仅启动后端服务
2. 启动 rbWeb (Vue2) 前端
3. 启动 rbWeb-vue3 (Vue3) 前端
4. 同时启动后端 + rbWeb (Vue2)
5. 同时启动后端 + rbWeb-vue3 (Vue3)
6. 同时启动所有服务 (后端 + Vue2 + Vue3)
```

**推荐选择**: `6` (同时启动所有服务)

---

### 方式 B: 使用批处理脚本

```bash
# 启动 rbWeb (Vue2)
双击 start-rbweb-frontend.bat

# 启动 rbWeb-vue3 (Vue3)
双击 start-rbweb-vue3-frontend.bat
```

---

### 方式 C: 手动启动

```bash
# 1. 启动后端
cd java\base-boot-module-system
mvn spring-boot:run

# 2. 启动 rbWeb (Vue2)
cd rbWeb
npm run serve

# 3. 启动 rbWeb-vue3 (Vue3)
cd rbWeb-vue3
npm run dev
```

---

## 📋 **测试流程**

### Step 1: 验证服务启动 ✅

**后端验证**:
```
访问：http://localhost:8080/swagger-ui.html
检查：显示 5 个 MES Controller
```

**rbWeb (Vue2) 验证**:
```
访问：http://localhost:3000
登录系统
检查：左侧菜单显示 "MES 生产管理"
```

**rbWeb-vue3 (Vue3) 验证**:
```
访问：http://localhost:5173
登录系统
检查：左侧菜单显示 "MES 生产管理"
```

---

### Step 2: 功能测试 🔍

#### 测试 1: 生产工单管理

```
路径：/wms/mes/productionOrder
测试内容:
☐ 列表加载正常
☐ 新增工单成功
☐ 编辑工单成功
☐ 删除工单成功
☐ 查询功能正常
☐ 分页功能正常
☐ 发布/关闭操作正常
```

#### 测试 2: 工序计划管理

```
路径：/wms/mes/operationPlan
测试内容:
☐ 列表加载正常
☐ 新增工序成功
☐ 编辑工序成功
☐ 工序报工正常
☐ 进度跟踪正常
```

#### 测试 3: 工艺路线管理

```
路径：/wms/mes/processRoute
测试内容:
☐ 列表加载正常
☐ 新增路线成功
☐ 编辑路线成功
☐ 发布/停用操作正常
☐ 复制功能正常
```

#### 测试 4: 工作中心管理

```
路径：/wms/mes/workCenter
测试内容:
☐ 列表加载正常
☐ 新增中心成功
☐ 编辑中心成功
☐ 产能分析正常
☐ 排班入口正常
```

#### 测试 5: 检验项目管理

```
路径：/wms/mes/inspectionItem
测试内容:
☐ 列表加载正常
☐ 新增项目成功
☐ 编辑项目成功
☐ 检验标准查看正常
☐ 质量判定测试正常
```

---

### Step 3: 记录 Bug 🐛

**Bug 记录模板**:

```markdown
### Bug #001
- **标题**: [简短描述]
- **模块**: [生产工单/工序计划/工艺路线/工作中心/检验项目]
- **严重程度**: [P0/P1/P2/P3]
- **复现步骤**:
  1. ...
  2. ...
  3. ...
- **预期结果**: ...
- **实际结果**: ...
- **截图**: [如有]
- **环境**: [rbWeb/rbWeb-vue3]
```

---

## 🔧 **常见问题快速解决**

### 问题 1: 前端编译错误

**错误**: `Module not found: Can't resolve '@/views/wms/mes/xxx`

**解决**:
```bash
# 清理并重装依赖
rm -rf node_modules package-lock.json
npm install --registry=https://registry.npmmirror.com
npm run serve
```

---

### 问题 2: 后端接口 404

**错误**: `GET http://localhost:8080/wms/mes/xxx/list 404`

**解决**:
1. 检查后端是否启动成功
2. 检查 Gateway 路由配置
3. 检查 Controller 的 RequestMapping

---

### 问题 3: 数据库连接失败

**错误**: `Communications link failure`

**解决**:
```bash
# 1. 确保 MySQL 服务运行
net start mysql

# 2. 检查数据库配置
# application-dev.yml 中的数据库连接信息

# 3. 确认数据库存在
mysql -u root -p
show databases;
```

---

### 问题 4: 页面空白

**现象**: 页面加载后空白，Console 无错误

**排查**:
1. Network 面板查看接口请求
2. 检查接口返回数据格式
3. 检查 Vue 组件 data 初始化
4. F12 Console 查看详细错误

---

## 📊 **测试报告**

### 测试统计

| 模块 | 测试用例数 | 通过 | 失败 | 通过率 |
|------|-----------|------|------|--------|
| 生产工单 | 7 | ☐ | ☐ | ☐% |
| 工序计划 | 5 | ☐ | ☐ | ☐% |
| 工艺路线 | 5 | ☐ | ☐ | ☐% |
| 工作中心 | 5 | ☐ | ☐ | ☐% |
| 检验项目 | 5 | ☐ | ☐ | ☐% |
| **合计** | **27** | ☐ | ☐ | ☐% |

---

### Bug 统计

| 优先级 | 数量 | 已修复 | 待修复 | 修复率 |
|--------|------|--------|--------|--------|
| P0 - 严重 | ☐ | ☐ | ☐ | ☐% |
| P1 - 高 | ☐ | ☐ | ☐ | ☐% |
| P2 - 中 | ☐ | ☐ | ☐ | ☐% |
| P3 - 低 | ☐ | ☐ | ☐ | ☐% |
| **合计** | **☐** | **☐** | **☐** | **☐%** |

---

## 📞 **文档索引**

### 核心文档
- 📄 [Phase 10 详细测试计划](file://d:/项目代码/jixiwmes/java/MES_PHASE10_FULL_TEST_PLAN.md) ⭐ NEW
- 📄 [Phase 9 测试指南](file://d:/项目代码/jixiwmes/java/MES_PHASE9_ROUTE_CONFIG_AND_TEST_GUIDE.md)
- 📄 [Phase 8 完成报告](file://d:/项目代码/jixiwmes/java/MES_PHASE8_VUE2_SYNC_COMPLETE_REPORT.md)
- 📄 [Phase 7 完成报告](file://d:/项目代码/jixiwmes/java/MES_PHASE7_COMPLETE_REPORT.md)

### 源代码
- 📂 [rbWeb 源码](file://d:/项目代码/jixiwmes/rbWeb/src/views/wms/mes/)
- 📂 [rbWeb-vue3 源码](file://d:/项目代码/jixiwmes/rbWeb-vue3/src/views/wms/mes/)
- 📂 [后端 Controller](file://d:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms/mes/controller/)

### 启动脚本
- 🚀 [rbWeb 启动脚本](file://d:/项目代码/jixiwmes/start-rbweb-frontend.bat)
- 🚀 [rbWeb-vue3 启动脚本](file://d:/项目代码/jixiwmes/start-rbweb-vue3-frontend.bat)
- 🚀 [PowerShell 测试脚本](file://d:/项目代码/jixiwmes/mes-full-test.ps1) ⭐ NEW

---

## 🎉 **执行清单**

### 今日任务 ☑️

- [ ] 启动所有服务
- [ ] 执行 27 个测试用例
- [ ] 记录所有 Bug
- [ ] 优先修复 P0/P1 Bug
- [ ] 编写测试报告

### 明日任务 ☑️

- [ ] 修复剩余 Bug
- [ ] 性能优化
- [ ] 用户文档编写
- [ ] 准备上线

---

## 🚀 **立即开始**

```powershell
# 在 PowerShell 中执行
.\mes-full-test.ps1

# 选择选项 6: 同时启动所有服务
# 然后按照测试流程开始测试!
```

🎉 **祝测试顺利!** ✨

---

**报告版本**: v1.0  
**编制日期**: 2026-04-02  
**状态**: 🚀 **准备执行 Phase 10 全面功能测试**

**下一步**: 运行测试脚本并开始全面测试! 💪🚀
