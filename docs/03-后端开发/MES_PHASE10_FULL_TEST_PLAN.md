# MES 系统 Phase 10 - 全面功能测试与优化计划

**日期**: 2026-04-02  
**阶段**: Phase 10 - 全面功能测试与优化  
**状态**: 🔄 **准备执行**

---

## 📋 **当前状态检查**

### ✅ **已完成的工作** (Phase 1-9)

| 阶段 | 内容 | 状态 |
|------|------|------|
| Phase 1 | Entity 层创建 (7 个实体类) | ✅ 完成 |
| Phase 2 | Mapper 层创建 (5 个接口) | ✅ 完成 |
| Phase 3 | Service 层创建 (10 个接口 + 实现) | ✅ 完成 |
| Phase 4 | Controller 层创建 (5 个控制器) | ✅ 完成 |
| Phase 5 | rbWeb-vue3 前端开发 (7 个页面) | ✅ 完成 |
| Phase 6 | rbWeb-vue3 剩余页面完善 | ✅ 完成 |
| Phase 7 | Service 层完整逻辑实现 | ✅ 完成 |
| Phase 8 | rbWeb (Vue2) 前端同步 (7 个页面) | ✅ 完成 |
| Phase 9 | 路由配置与启动脚本 | ✅ 完成 |

---

## 🎯 **Phase 10 执行目标**

### 目标 1: 后端服务验证 ⭐⭐⭐

**检查项**:
- [ ] System 模块编译成功
- [ ] 后端服务正常启动
- [ ] Swagger UI 可访问
- [ ] MES Controller 全部注册
- [ ] 数据库连接正常

**执行步骤**:
```bash
# 1. 编译 System 模块
cd d:\项目代码\jixiwmes\java
mvn clean install -pl base-boot-module-system -am -DskipTests

# 2. 启动后端服务
# IDEA 中运行 BaseApplication 或
cd base-boot-module-system
mvn spring-boot:run

# 3. 验证 Swagger
http://localhost:8080/swagger-ui.html
```

**预期结果**:
- ✅ 编译无错误
- ✅ 服务启动成功
- ✅ Swagger 显示 5 个 MES Controller
- ✅ 数据库连接池正常

---

### 目标 2: rbWeb (Vue2) 前端测试 ⭐⭐⭐

**检查项**:
- [ ] 前端服务启动成功
- [ ] 登录功能正常
- [ ] MES 菜单显示
- [ ] 5 个页面都能访问
- [ ] CRUD 功能测试

**执行步骤**:
```bash
# 使用启动脚本
双击 start-rbweb-frontend.bat

# 或手动启动
cd d:\项目代码\jixiwmes\rbWeb
npm run serve
```

**测试清单**:

#### 生产工单管理
- [ ] 列表加载
- [ ] 新增工单
- [ ] 编辑工单
- [ ] 删除工单
- [ ] 查询功能
- [ ] 分页功能
- [ ] 发布/关闭操作

#### 工序计划管理
- [ ] 列表加载
- [ ] 新增工序
- [ ] 编辑工序
- [ ] 工序报工
- [ ] 进度跟踪

#### 工艺路线管理
- [ ] 列表加载
- [ ] 新增路线
- [ ] 编辑路线
- [ ] 发布/停用
- [ ] 复制功能

#### 工作中心管理
- [ ] 列表加载
- [ ] 新增中心
- [ ] 编辑中心
- [ ] 产能分析
- [ ] 排班入口

#### 检验项目管理
- [ ] 列表加载
- [ ] 新增项目
- [ ] 编辑项目
- [ ] 检验标准查看
- [ ] 质量判定测试

---

### 目标 3: rbWeb-vue3 (Vue3) 前端测试 ⭐⭐⭐

**检查项**:
- [ ] 前端服务启动成功
- [ ] 登录功能正常
- [ ] MES 菜单显示
- [ ] 5 个页面都能访问
- [ ] 与 Vue2 功能一致

**执行步骤**:
```bash
# 使用启动脚本
双击 start-rbweb-vue3-frontend.bat

# 或手动启动
cd d:\项目代码\jixiwmes\rbWeb-vue3
npm run dev
```

**测试清单**: 同 rbWeb (Vue2)

---

### 目标 4: Bug 修复与优化 ⭐⭐

**可能的问题**:

#### 问题类型 A: 路由无法访问
**症状**: 404 Page Not Found  
**排查**:
- 检查路由文件导入
- 检查 router/index.js 注册
- 清除浏览器缓存

#### 问题类型 B: 接口 404
**症状**: API 返回 404  
**排查**:
- 检查 Gateway 路由配置
- 检查 Controller 的 RequestMapping
- 检查后端服务状态

#### 问题类型 C: 跨域问题
**症状**: CORS 错误  
**排查**:
- 检查后端 CORS 配置
- 检查前端代理配置

#### 问题类型 D: 数据不显示
**症状**: 列表为空  
**排查**:
- 检查数据库是否有数据
- 检查 SQL 查询条件
- 检查接口返回格式

---

### 目标 5: 性能优化 ⭐⭐

**优化方向**:

1. **首屏加载优化**
   - 路由懒加载
   - 组件按需加载
   - CDN 加速

2. **列表性能优化**
   - 虚拟滚动
   - 分页大小调整
   - 防抖节流

3. **接口性能优化**
   - 添加索引
   - 缓存热点数据
   - 批量查询

---

## 📊 **测试用例详细设计**

### 测试用例 TC-MES-001: 生产工单全流程

**前置条件**:
- 后端服务已启动
- 前端服务已启动
- 已登录系统

**测试步骤**:
1. 访问 `/wms/mes/productionOrder`
2. 点击"新建生产工单"
3. 填写表单:
   ```
   工单编码：MO-20260402-001
   产品名称：测试产品 A
   产品编码：P001
   计划数量：100
   计划开始日期：2026-04-05
   计划结束日期：2026-04-10
   ```
4. 点击"确定"提交
5. 验证列表中显示新工单
6. 选中新工单，点击"编辑"
7. 修改计划数量为 150
8. 点击"确定"保存
9. 验证数据已更新
10. 选中工单，点击"删除"
11. 确认删除
12. 验证列表不再显示

**预期结果**:
- ✅ 步骤 4: 提示"添加成功"
- ✅ 步骤 5: 列表显示新工单
- ✅ 步骤 8: 提示"编辑成功"
- ✅ 步骤 9: 数量更新为 150
- ✅ 步骤 11: 提示"删除成功"
- ✅ 步骤 12: 列表不再显示

**通过标准**: 所有预期结果都符合

---

### 测试用例 TC-MES-002: 工艺路线发布流程

**测试步骤**:
1. 访问 `/wms/mes/processRoute`
2. 新建工艺路线:
   ```
   工艺路线编码：RT-20260402-001
   工艺路线名称：测试工艺路线
   产品编码：P001
   版本：V1.0
   ```
3. 保存后状态应为"草稿"
4. 选中该路线，点击"发布"
5. 确认发布操作
6. 验证状态变为"生效"
7. 再次选中，验证"停用"按钮可用
8. 点击"停用"并确认
9. 验证状态变为"停用"

**预期结果**:
- ✅ 步骤 3: 状态显示"草稿"
- ✅ 步骤 6: 状态显示"生效"
- ✅ 步骤 7: "停用"按钮可用
- ✅ 步骤 9: 状态显示"停用"

---

### 测试用例 TC-MES-003: 工作中心产能分析

**测试步骤**:
1. 访问 `/wms/mes/workCenter`
2. 选择一个已有工作中心
3. 点击"产能分析"按钮
4. 查看弹窗中的数据:
   - 理论产能
   - 实际负荷
   - 负荷率
   - 状态指示

**预期结果**:
- ✅ 弹窗正常打开
- ✅ 数据显示完整
- ✅ 负荷率进度条颜色正确:
  - >90%: 红色 (exception)
  - >70%: 绿色 (normal)
  - <70%: 蓝色 (默认)

---

### 测试用例 TC-MES-004: 检验项目质量判定

**测试步骤**:
1. 访问 `/wms/mes/inspectionItem`
2. 选择一个检验项目
3. 点击"判定测试"
4. 输入实测值
5. 点击"判定"
6. 查看判定结果

**测试数据**:
```
检验项目：尺寸 - 长度
标准值：10.0
上限值：10.5
下限值：9.5

测试 1: 实测值 10.0 → 应合格 ✓
测试 2: 实测值 10.6 → 应不合格 ✗
测试 3: 实测值 9.4 → 应不合格 ✗
```

**预期结果**:
- ✅ 弹窗正常打开
- ✅ 判定逻辑正确
- ✅ 实时显示结果
- ✅ 结果标签颜色正确 (合格绿色，不合格红色)

---

## 🔧 **常见问题快速排查指南**

### 问题 1: 前端启动失败

**错误信息**:
```
ERROR  Failed to compile with X errors
Module not found: Error: Can't resolve '@/views/wms/mes/xxx'
```

**解决方案**:
```bash
# 1. 检查文件是否存在
dir rbWeb\src\views\wms\mes\

# 2. 清理 node_modules
rmdir /s /q node_modules
del package-lock.json

# 3. 重新安装依赖
npm install --registry=https://registry.npmmirror.com

# 4. 重新启动
npm run serve
```

---

### 问题 2: 后端接口 404

**错误信息**:
```
GET http://localhost:8080/wms/mes/processRoute/list 404 (Not Found)
```

**解决方案**:
```yaml
# 1. 检查 Gateway 路由配置
# application.yml 或 bootstrap.yml
spring:
  cloud:
    gateway:
      routes:
        - id: system-service
          uri: lb://system-service
          predicates:
            - Path=/system/**,/wms/**
```

---

### 问题 3: 数据库连接失败

**错误信息**:
```
com.mysql.jdbc.exceptions.jdbc4.CommunicationsException: Communications link failure
```

**解决方案**:
```yaml
# 1. 检查数据库配置
# application-dev.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_db?useUnicode=true&characterEncoding=utf-8
    username: root
    password: your_password
    
# 2. 确保 MySQL 服务已启动
net start mysql

# 3. 检查数据库是否存在
mysql -u root -p
show databases;
use your_db;
```

---

### 问题 4: 页面空白无报错

**现象**: 页面加载后空白，Console 无错误

**排查步骤**:
1. 打开 Network 面板
2. 查看接口请求是否成功
3. 检查接口返回数据格式
4. 检查 Vue 组件 data 初始化
5. 检查 v-if/v-for 条件

---

## 📈 **测试报告模板**

### 测试执行记录

| 测试用例 ID | 测试用例名称 | 执行人 | 执行日期 | 结果 | 备注 |
|-------------|--------------|--------|----------|------|------|
| TC-MES-001 | 生产工单全流程 | | | ☐ 通过 ☐ 失败 | |
| TC-MES-002 | 工艺路线发布流程 | | | ☐ 通过 ☐ 失败 | |
| TC-MES-003 | 工作中心产能分析 | | | ☐ 通过 ☐ 失败 | |
| TC-MES-004 | 检验项目质量判定 | | | ☐ 通过 ☐ 失败 | |

---

### Bug 统计

| 优先级 | 数量 | 已修复 | 待修复 | 修复率 |
|--------|------|--------|--------|--------|
| P0 - 严重 | | | | |
| P1 - 高 | | | | |
| P2 - 中 | | | | |
| P3 - 低 | | | | |
| **合计** | | | | |

---

### 测试总结

**测试概况**:
- 测试用例总数: X 个
- 执行测试用例: X 个
- 通过测试用例: X 个
- 失败测试用例: X 个
- 测试通过率: XX%

**遗留问题**:
1. [问题描述] - [优先级] - [预计解决日期]
2. [问题描述] - [优先级] - [预计解决日期]

**风险评估**:
- 高风险问题: X 个
- 中风险问题: X 个
- 低风险问题: X 个

**建议**:
1. [改进建议]
2. [优化建议]

---

## 🚀 **立即开始测试**

### 步骤 1: 启动后端服务

```bash
# 方式 A: IDEA 启动
找到 com.base.BaseApplication
右键 Run 'BaseApplication'

# 方式 B: 命令行启动
cd d:\项目代码\jixiwmes\java\base-boot-module-system
mvn spring-boot:run
```

### 步骤 2: 启动 rbWeb (Vue2)

```bash
# 使用启动脚本 (推荐)
双击 start-rbweb-frontend.bat

# 或手动启动
cd d:\项目代码\jixiwmes\rbWeb
npm run serve
```

### 步骤 3: 启动 rbWeb-vue3 (Vue3)

```bash
# 使用启动脚本 (推荐)
双击 start-rbweb-vue3-frontend.bat

# 或手动启动
cd d:\项目代码\jixiwmes\rbWeb-vue3
npm run dev
```

### 步骤 4: 执行测试用例

按照上面的测试用例逐一测试，记录结果。

---

## 📞 **快速链接**

### 源代码
- 📂 [rbWeb 路由配置](file://d:/项目代码/jixiwmes/rbWeb/src/router/modules/wms/mes.js)
- 📂 [rbWeb-vue3 路由配置](file://d:/项目代码/jixiwmes/rbWeb-vue3/src/router/modules/wms/mes.js)
- 📂 [rbWeb 页面源码](file://d:/项目代码/jixiwmes/rbWeb/src/views/wms/mes/)
- 📂 [rbWeb-vue3 页面源码](file://d:/项目代码/jixiwmes/rbWeb-vue3/src/views/wms/mes/)

### 启动脚本
- 🚀 [rbWeb 启动脚本](file://d:/项目代码/jixiwmes/start-rbweb-frontend.bat)
- 🚀 [rbWeb-vue3 启动脚本](file://d:/项目代码/jixiwmes/start-rbweb-vue3-frontend.bat)

### 后端接口
- 🔌 Swagger UI: `http://localhost:8080/swagger-ui.html`
- 📄 [MesProductionOrderController](file://d:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms/mes/controller/MesProductionOrderController.java)
- 📄 [MesProcessRouteController](file://d:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms/mes/controller/MesProcessRouteController.java)
- 📄 [MesWorkCenterController](file://d:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms/mes/controller/MesWorkCenterController.java)
- 📄 [MesInspectionItemController](file://d:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms/mes/controller/MesInspectionItemController.java)

### 相关文档
- 📄 [Phase 9 测试指南](file://d:/项目代码/jixiwmes/java/MES_PHASE9_ROUTE_CONFIG_AND_TEST_GUIDE.md)
- 📄 [Phase 8 完成报告](file://d:/项目代码/jixiwmes/java/MES_PHASE8_VUE2_SYNC_COMPLETE_REPORT.md)
- 📄 [Phase 7 完成报告](file://d:/项目代码/jixiwmes/java/MES_PHASE7_COMPLETE_REPORT.md)

---

**报告版本**: v1.0  
**编制日期**: 2026-04-02  
**状态**: 🔄 **准备执行 Phase 10 全面功能测试与优化**

**下一步**: 启动服务并开始全面测试! 💪🚀
