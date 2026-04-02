# BMS 模块迁移 - 快速执行指南

**版本**: V1.0  
**执行时间**: 2026-03-30  
**预计耗时**: 30 分钟  

---

## 🚀 立即执行清单

### 第一步：执行数据库脚本（5 分钟）⭐⭐⭐⭐⭐

#### 选择一种方式执行

**方式 1：MySQL Workbench（推荐）**
```
1. 打开 MySQL Workbench
2. 连接到数据库
3. File → Open SQL Script
4. 选择文件：d:\项目代码\jixiwmes\java\base-boot-module-system\db\bms_cost_tables.sql
5. 点击 Execute (⚡图标)
6. 查看 Output 窗口确认执行成功
```

**方式 2：命令行**
```bash
mysql -u root -p jixiwmes < "d:\项目代码\jixiwmes\java\base-boot-module-system\db\bms_cost_tables.sql"
```

**方式 3：Navicat**
```
1. 连接数据库
2. 右键 jixiwmes 数据库
3. 运行 SQL 文件
4. 选择 bms_cost_tables.sql
5. 开始
```

#### 验证执行结果

```sql
-- 在 MySQL 中执行
SHOW TABLES LIKE 'bms_%';

-- 应显示 6 个表
bms_cost
bms_cost_detail
bms_cost_source
bms_cost_rule_h
bms_cost_rule_i
bms_cost_type

-- 验证基础数据
SELECT type_code, type_name FROM bms_cost_type;

-- 应显示 6 条费用类型
```

---

### 第二步：验证后端代码（5 分钟）⭐⭐⭐⭐

#### 检查代码目录

打开文件资源管理器，访问：
```
d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\bms
```

确认以下文件夹存在：
- ✅ controller/
- ✅ entity/
- ✅ mapper/
- ✅ service/
- ✅ vo/

#### 编译验证

在项目根目录执行：
```bash
cd d:\项目代码\jixiwmes\java
mvn clean compile -pl base-boot-module-system -am
```

**预期结果**：
```
[INFO] BUILD SUCCESS
[INFO] Total time:  XX seconds
```

---

### 第三步：配置前端菜单（10 分钟）⭐⭐⭐⭐

#### 编辑路由配置

打开文件：`rbWeb/src/router/index.js`

在路由数组中添加：
```javascript
{
  path: '/bms',
  name: 'BMS 计费管理',
  component: Layout,
  redirect: '/bms/cost/list',
  meta: { title: 'BMS 计费管理', icon: 'money' },
  children: [
    {
      path: 'cost/list',
      name: '计费管理',
      component: () => import('@/views/bms/CostList'),
      meta: { title: '计费管理', icon: 'list' }
    },
    {
      path: 'costSource/list',
      name: '计费来源',
      component: () => import('@/views/bms/CostSourceList'),
      meta: { title: '计费来源', icon: 'source' }
    },
    {
      path: 'costRule/list',
      name: '计费规则',
      component: () => import('@/views/bms/CostRuleList'),
      meta: { title: '计费规则', icon: 'rule' }
    },
    {
      path: 'costType/list',
      name: '费用类型',
      component: () => import('@/views/bms/CostTypeList'),
      meta: { title: '费用类型', icon: 'type' }
    }
  ]
}
```

#### 创建前端组件目录

在命令行执行：
```bash
cd d:\项目代码\jixiwmes\rbWeb\src\views
mkdir bms
cd bms
echo "待开发" > CostList.vue
echo "待开发" > CostSourceList.vue
echo "待开发" > CostRuleList.vue
echo "待开发" > CostTypeList.vue
```

---

### 第四步：重启服务（5 分钟）⭐⭐⭐⭐

#### 重启后端服务

```bash
# 停止现有服务
# Ctrl+C 或关闭进程

# 重新启动
cd d:\项目代码\jixiwmes\java
mvn spring-boot:run -pl base-boot-module-system
```

或者使用 IDE：
1. 在 IDEA 中找到 Application 启动类
2. 点击 Stop 按钮
3. 点击 Run 按钮

#### 验证服务启动

观察日志，查找以下关键信息：
```
2026-03-30 XX:XX:XX INFO  - Started Application in X.XXX seconds
2026-03-30 XX:XX:XX INFO  - Mapping BmsCostController{/bms/cost}
```

---

### 第五步：功能测试（5 分钟）⭐⭐⭐⭐

#### 测试 1：访问后端接口

打开浏览器，访问：
```
http://localhost:8080/bms/cost/list
```

**预期响应**：
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": []
}
```

#### 测试 2：查询费用类型

访问：
```
http://localhost:8080/bms/costType/list
```

**预期响应**：
```json
{
  "success": true,
  "data": {
    "records": [
      {"type_code": "TRANSPORT", "type_name": "运输费"},
      {"type_code": "STORAGE", "type_name": "仓储费"},
      ...
    ]
  }
}
```

---

## ✅ 验收检查清单

完成后请勾选以下项目：

### 数据库层面
- [ ] 6 个 BMS 表创建成功
- [ ] bms_cost_type 表有 6 条基础数据
- [ ] bms_cost_rule_h 表有 2 条示例数据
- [ ] 所有表的字符集为 utf8mb4
- [ ] 所有表的引擎为 InnoDB

### 后端层面
- [ ] Maven 编译无错误
- [ ] Spring Boot 启动成功
- [ ] Controller 扫描成功
- [ ] Service 注入成功
- [ ] Mapper 接口绑定成功

### 接口层面
- [ ] GET /bms/cost/list 返回 200
- [ ] GET /bms/costType/list 返回费用类型数据
- [ ] POST /bms/cost/add 可新增记录
- [ ] DELETE /bms/cost/delete 可删除记录

### 前端层面（待开发）
- [ ] 左侧菜单显示"BMS 计费管理"
- [ ] 点击菜单可打开页面
- [ ] 列表页可显示数据
- [ ] 新增/编辑/删除功能正常

---

## 🔧 常见问题快速修复

### 问题 1：表创建失败

**错误信息**：`Table 'bms_cost' already exists`

**解决方案**：
```sql
-- 先删除旧表
DROP TABLE IF EXISTS bms_cost;
DROP TABLE IF EXISTS bms_cost_detail;
DROP TABLE IF EXISTS bms_cost_source;
DROP TABLE IF EXISTS bms_cost_rule_h;
DROP TABLE IF EXISTS bms_cost_rule_i;
DROP TABLE IF EXISTS bms_cost_type;

-- 重新执行脚本
```

---

### 问题 2：Maven 编译失败

**错误信息**：`Cannot find symbol - class BmsCost`

**解决方案**：
```bash
# 清理并重新编译
mvn clean
mvn install -DskipTests
```

---

### 问题 3：接口 404

**可能原因**：Controller 未被扫描

**解决方案**：
1. 检查启动类的@ComponentScan 是否包含 wms 包
2. 检查 BmsCostController 是否有@RestController 注解
3. 重启应用

---

### 问题 4：中文乱码

**现象**：费用类型名称显示乱码

**解决方案**：
```sql
-- 修改表字符集
ALTER TABLE bms_cost_type CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

## 📞 技术支持

如遇到问题，请提供以下信息：

1. **错误截图**
2. **错误日志**（完整堆栈）
3. **执行步骤**（详细操作过程）
4. **环境信息**（JDK 版本、MySQL 版本等）

联系方式：
- 邮箱：support@jixi.com
- 电话：0755-12345678
- 企业微信：IT 支持群

---

## 📝 执行记录

请填写实际执行情况：

| 步骤 | 计划时间 | 实际完成时间 | 执行人 | 备注 |
|------|---------|------------|--------|------|
| 数据库脚本 | 5 分钟 | : | : |  |
| 代码验证 | 5 分钟 | : | : |  |
| 前端配置 | 10 分钟 | : | : |  |
| 服务重启 | 5 分钟 | : | : |  |
| 功能测试 | 5 分钟 | : | : |  |

**总体状态**：□ 成功 □ 部分成功 □ 失败

**问题记录**：
```
在此记录遇到的问题和解决方案
```

---

**文档结束**
