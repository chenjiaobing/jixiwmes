# 供应商模块 (sup) 联调测试清单

**日期**: 2026-04-01  
**阶段**: Phase 4 - 联调测试  
**状态**: ⏳ **待执行**

---

## 📋 **测试环境准备**

### 1. 数据库配置 ✅

- [ ] 执行数据库迁移脚本：`V20260401__create_sup_module_tables.sql`
- [ ] 验证表结构创建成功
- [ ] 插入测试数据
- [ ] 检查 Flyway 版本控制

**SQL 执行命令**:
```bash
mysql -u username -p database_name < V20260401__create_sup_module_tables.sql
```

### 2. 后端服务 ✅

- [ ] 启动 Nacos 注册中心
- [ ] 启动 System 模块 (包含 sup 模块)
- [ ] 检查端口是否正常 (默认 8080)
- [ ] 查看日志无报错

**启动命令**:
```bash
cd java/base-boot-module-system
mvn clean install -DskipTests
java -jar target/base-boot-module-system-1.0.0.jar
```

### 3. 前端服务 ✅

- [ ] 安装依赖：`npm install`
- [ ] 配置 API 代理：`vue.config.js`
- [ ] 启动开发服务器：`npm run serve`
- [ ] 访问地址：`http://localhost:8080`

**前端启动**:
```bash
cd rbWeb-vue3
npm install
npm run serve
```

---

## 🔧 **接口联调测试**

### 1. 供应商管理接口

#### 1.1 查询供应商列表
- **接口**: `GET /wms/sup/supplierInfo/list`
- **参数**: 
  ```json
  {
    "supplierCode": "SUP001",
    "supplierName": "某某",
    "creditLevel": "AAA",
    "pageNo": 1,
    "pageSize": 10
  }
  ```
- **预期结果**: 返回分页数据，包含供应商列表
- **前端调用**: `SupSupplierList.vue` - `loadData()`
- **测试状态**: ⏳ 待测试

#### 1.2 新增供应商
- **接口**: `POST /wms/sup/supplierInfo/add`
- **请求体**:
  ```json
  {
    "supplierCode": "SUP004",
    "supplierName": "测试供应商 D",
    "contactPerson": "赵六",
    "contactPhone": "13800138004",
    "email": "zhaoliu@test.com",
    "address": "测试地址",
    "status": "ACTIVE"
  }
  ```
- **预期结果**: 创建成功，返回 ID
- **前端调用**: `SupSupplierList.vue` - `handleSubmit()`
- **测试状态**: ⏳ 待测试

#### 1.3 编辑供应商
- **接口**: `PUT /wms/sup/supplierInfo/edit`
- **请求体**: 包含 `id` 的完整供应商数据
- **预期结果**: 更新成功
- **前端调用**: `SupSupplierList.vue` - `handleSubmit()`
- **测试状态**: ⏳ 待测试

#### 1.4 删除供应商
- **接口**: `DELETE /wms/sup/supplierInfo/delete`
- **参数**: `{ id: "1001" }`
- **预期结果**: 删除成功
- **前端调用**: `SupSupplierList.vue` - `handleDelete()`
- **测试状态**: ⏳ 待测试

#### 1.5 信用评估
- **接口**: `GET /wms/sup/credit/assess`
- **参数**: `{ supplierCode: "SUP001" }`
- **预期结果**: 返回评估结果 (信用等级、分数)
- **前端调用**: `SupSupplierList.vue` - `handleCreditAssess()`
- **测试状态**: ⏳ 待测试

---

### 2. 交货计划接口

#### 2.1 查询交货计划列表
- **接口**: `GET /wms/sup/deliverySchedule/list`
- **参数**: 
  ```json
  {
    "supplierCode": "SUP001",
    "deliveryNo": "DN202604001",
    "status": "PLANNED",
    "pageNo": 1,
    "pageSize": 10
  }
  ```
- **预期结果**: 返回分页数据
- **前端调用**: `SupDeliverySchedule.vue` - `loadData()`
- **测试状态**: ⏳ 待测试

#### 2.2 创建交货计划
- **接口**: `POST /wms/sup/deliverySchedule/create`
- **请求体**:
  ```json
  {
    "supplierCode": "SUP001",
    "deliveryNo": "DN202604002",
    "planDeliveryDate": "2026-04-10",
    "warehouseCode": "WH001"
  }
  ```
- **预期结果**: 创建成功
- **前端调用**: `SupDeliverySchedule.vue` - `handleSubmit()`
- **测试状态**: ⏳ 待测试

#### 2.3 确认交货
- **接口**: `POST /wms/sup/deliverySchedule/confirm`
- **请求体**:
  ```json
  {
    "deliveryNo": "DN202604001",
    "actualQty": 100,
    "passQty": 98,
    "rejectQty": 2
  }
  ```
- **预期结果**: 确认成功，更新状态为 COMPLETED
- **前端调用**: `SupDeliverySchedule.vue` - `handleConfirmSubmit()`
- **测试状态**: ⏳ 待测试

#### 2.4 取消交货计划
- **接口**: `POST /wms/sup/deliverySchedule/cancel`
- **请求体**:
  ```json
  {
    "scheduleId": "3001",
    "cancelReason": "用户主动取消"
  }
  ```
- **预期结果**: 取消成功，状态变为 CANCELLED
- **前端调用**: `SupDeliverySchedule.vue` - `handleCancel()`
- **测试状态**: ⏳ 待测试

---

### 3. 对账管理接口

#### 3.1 查询对账单列表
- **接口**: `GET /wms/sup/reconciliation/list`
- **参数**: 
  ```json
  {
    "supplierCode": "SUP001",
    "reconciliationNo": "RN202604001",
    "status": "PENDING",
    "pageNo": 1,
    "pageSize": 10
  }
  ```
- **预期结果**: 返回分页数据
- **前端调用**: `SupReconciliation.vue` - `loadData()`
- **测试状态**: ⏳ 待测试

#### 3.2 创建对账单
- **接口**: `POST /wms/sup/reconciliation/create`
- **请求体**:
  ```json
  {
    "supplierCode": "SUP001",
    "reconciliationNo": "RN202604002",
    "startDate": "2026-04-01",
    "endDate": "2026-04-30",
    "totalAmount": 100000.00
  }
  ```
- **预期结果**: 创建成功
- **前端调用**: `SupReconciliation.vue` - `handleSubmit()`
- **测试状态**: ⏳ 待测试

#### 3.3 确认对账
- **接口**: `POST /wms/sup/reconciliation/confirm`
- **请求体**:
  ```json
  {
    "reconciliationId": "4001",
    "confirmBy": "admin",
    "confirmDate": "2026-04-05"
  }
  ```
- **预期结果**: 确认成功，状态变为 CONFIRMED
- **前端调用**: `SupReconciliation.vue` - `handleConfirm()`
- **测试状态**: ⏳ 待测试

#### 3.4 批量生成对账单
- **接口**: `POST /wms/sup/reconciliation/batchGenerate`
- **请求体**:
  ```json
  {
    "supplierCodes": ["SUP001", "SUP002", "SUP003"],
    "yearMonth": "2026-04"
  }
  ```
- **预期结果**: 批量生成成功
- **前端调用**: `SupReconciliation.vue` - `handleBatchGenerate()`
- **测试状态**: ⏳ 待测试

---

## 🖥️ **前端功能测试**

### 1. 供应商管理页面

#### 1.1 页面加载
- [ ] 页面正常渲染
- [ ] 表格数据显示正确
- [ ] 分页控件正常
- [ ] 查询条件显示正常

#### 1.2 查询功能
- [ ] 输入供应商编码查询
- [ ] 输入供应商名称查询
- [ ] 选择信用等级查询
- [ ] 重置查询条件

#### 1.3 新增功能
- [ ] 点击新增按钮打开弹窗
- [ ] 表单验证正常
- [ ] 提交成功刷新列表
- [ ] 取消操作关闭弹窗

#### 1.4 编辑功能
- [ ] 点击编辑打开弹窗
- [ ] 表单回显数据正确
- [ ] 修改后保存成功
- [ ] 列表数据更新

#### 1.5 删除功能
- [ ] 单行删除确认提示
- [ ] 删除成功刷新列表
- [ ] 批量删除功能正常

#### 1.6 信用评估
- [ ] 点击信用评估按钮
- [ ] 确认对话框显示
- [ ] 评估结果显示正确
- [ ] 信用等级颜色更新

#### 1.7 导出功能
- [ ] 点击导出 Excel
- [ ] 文件下载成功
- [ ] 数据格式正确

---

### 2. 交货计划页面

#### 2.1 页面加载
- [ ] 页面正常渲染
- [ ] 表格数据显示正确
- [ ] 状态徽章颜色正确

#### 2.2 查询功能
- [ ] 供应商编码查询
- [ ] 交货单号查询
- [ ] 状态筛选

#### 2.3 创建交货计划
- [ ] 日期选择器正常
- [ ] 表单验证通过
- [ ] 创建成功

#### 2.4 确认交货
- [ ] 弹窗显示正常
- [ ] 三个数量输入框
- [ ] 数量验证逻辑
- [ ] 确认成功刷新

#### 2.5 取消操作
- [ ] 取消确认提示
- [ ] 状态更新正确

---

### 3. 对账管理页面

#### 3.1 页面加载
- [ ] 金额格式化显示
- [ ] 状态显示正确

#### 3.2 批量生成
- [ ] Prompt 输入框显示
- [ ] 年月格式验证
- [ ] 批量生成成功

#### 3.3 导出报表
- [ ] 新窗口打开报表
- [ ] 数据完整性

---

## 🐛 **Bug 追踪清单**

| 编号 | 问题描述 | 严重程度 | 状态 | 负责人 | 备注 |
|------|---------|---------|------|--------|------|
| BUG001 | 待发现 | 🔴 严重/🟡 一般/🟢 轻微 | ⏳ 待处理/✅ 已修复 | - | - |

---

## 📊 **性能测试**

### 1. 接口响应时间

| 接口 | 目标 (<ms) | 实测 (ms) | 状态 |
|------|-----------|----------|------|
| 供应商列表查询 | 500 | - | ⏳ 待测试 |
| 信用评估 | 1000 | - | ⏳ 待测试 |
| 交货计划查询 | 500 | - | ⏳ 待测试 |
| 对账单查询 | 500 | - | ⏳ 待测试 |

### 2. 页面加载时间

| 页面 | 目标 (<ms) | 实测 (ms) | 状态 |
|------|-----------|----------|------|
| 供应商列表页 | 1000 | - | ⏳ 待测试 |
| 交货计划页 | 1000 | - | ⏳ 待测试 |
| 对账管理页 | 1000 | - | ⏳ 待测试 |

---

## ✅ **验收标准**

### 功能完整性
- [ ] 所有 CRUD 操作正常
- [ ] 查询功能准确
- [ ] 数据验证有效
- [ ] 错误处理友好

### 用户体验
- [ ] 界面美观统一
- [ ] 操作流程顺畅
- [ ] 提示信息清晰
- [ ] 交互反馈及时

### 数据准确性
- [ ] 数据库读写正确
- [ ] 计算逻辑准确
- [ ] 状态流转正确
- [ ] 关联数据一致

### 系统稳定性
- [ ] 无崩溃性错误
- [ ] 异常处理完善
- [ ] 日志记录完整
- [ ] 资源释放正常

---

## 📝 **测试报告模板**

### 测试概况
- 测试时间：YYYY-MM-DD HH:mm - YYYY-MM-DD HH:mm
- 测试人员：XXX
- 测试环境：开发环境/测试环境
- 测试版本：v1.0

### 测试结果
- 总用例数：XX
- 通过用例：XX
- 失败用例：XX
- 阻塞用例：XX
- 通过率：XX%

### 缺陷统计
- 严重缺陷：X 个
- 一般缺陷：X 个
- 轻微缺陷：X 个
- 总计：X 个

### 风险评估
- 高风险：X 项
- 中风险：X 项
- 低风险：X 项

### 测试结论
- [ ] 通过，可以发布
- [ ] 有条件通过，需修复 X 个问题
- [ ] 不通过，需要重新测试

---

## 🚀 **下一步行动**

1. **执行数据库迁移** (优先级：高)
   - 执行 SQL 脚本
   - 验证数据

2. **启动后端服务** (优先级：高)
   - 编译打包
   - 启动应用

3. **启动前端服务** (优先级：高)
   - 安装依赖
   - 启动开发服务器

4. **执行联调测试** (优先级：高)
   - 逐项测试接口
   - 记录测试结果

5. **修复 Bug** (优先级：中)
   - 按优先级修复
   - 回归测试

6. **性能优化** (优先级：低)
   - 慢查询优化
   - 前端优化

---

**文档版本**: v1.0  
**编制日期**: 2026-04-01  
**状态**: ⏳ **准备开始联调测试** 🔍✅
