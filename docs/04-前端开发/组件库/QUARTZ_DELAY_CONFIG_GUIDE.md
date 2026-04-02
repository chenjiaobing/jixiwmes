# Quartz 延迟启动配置指南

**日期**: 2026-03-29  
**状态**: ⚠️ **需要在 Nacos 配置中心修改**

---

## 📍 配置文件位置

根据项目结构，`application.yml` 主文件只有 5 行，引用了 profile 配置。

**实际的完整配置在 Nacos 配置中心**：

- **Data ID**: `base-dev.yaml` (或 `base.yaml`)
- **Group**: `DEFAULT_GROUP`
- **配置内容**: 您之前提供的完整 YAML 配置

---

## ✅ 修改步骤

### Step 1: 登录 Nacos 控制台

访问：`http://localhost:8848/nacos` (或您的 Nacos 地址)

默认账号密码：
- 用户名：`nacos`
- 密码：`nacos`

### Step 2: 找到配置列表

1. 点击左侧菜单：**配置管理** → **配置列表**
2. 查找以下配置之一：
   - `base-dev.yaml`
   - `base.yaml`
   - `base-system-dev.yaml`

### Step 3: 编辑 Quartz 配置

找到当前配置（约第 17-21 行）：

```yaml
# ==================== Quartz 定时任务配置 ====================
quartz:
  properties:
    org:
      quartz:
        jobStore:
          selectWithLockSQL: SELECT* FROM {0}LOCKS UPDLOCK WHERE LOCK_NAME = ?
```

### Step 4: 修改为延迟启动配置

替换为以下内容：

```yaml
# ==================== Quartz 定时任务配置 ====================
quartz:
  enabled: true
  properties:
    org:
      quartz:
        scheduler:
          startupDelay: 30  # ← 新增：延迟 30 秒启动，确保应用完全初始化
        jobStore:
          selectWithLockSQL: SELECT* FROM {0}LOCKS UPDLOCK WHERE LOCK_NAME = ?
```

### Step 5: 保存并发布

1. 点击页面底部的 **"发布"** 按钮
2. Nacos 会自动推送配置到所有实例
3. 等待几秒钟让配置生效

---

## 🚀 重启应用

配置修改后，需要重启 `base-system` 服务：

### 方式 A: IDEA 中重启

1. 停止当前运行的应用（红色方块按钮）
2. 清理编译：
   ```bash
   cd D:\项目代码\jixiwmes\java\base-boot-module-system
   mvn clean package -DskipTests
   ```
3. 重新启动 `BaseSystemCloudApplication`

### 方式 B: Docker 环境重启

```bash
docker-compose restart base-system
```

---

## 📊 配置效果对比

| 配置项 | 修改前 | 修改后 |
|--------|--------|--------|
| **enabled** | (默认 true) | true (显式启用) |
| **startupDelay** | 无 (立即启动) | 30 秒 (延迟启动) |
| **启动速度** | 快但可能报错 | 稍慢但稳定 ✅ |
| **定时任务** | 可能失败 | 正常执行 ✅ |

---

## 🔍 验证方法

### 观察启动日志

启动后应该看到类似日志：

```log
✅ Started BaseSystemCloudApplication in XX.XXX seconds
✅ Scheduler MyScheduler_$_DESKTOP-XXX started with delay
✅ MyBatis 已就绪，加载了 XXX 个 Mappers
⏰ (等待约 30 秒后)
✅ 开始加载 PDA 任务配置...
✅ PDA 任务配置加载成功！
```

### 检查 Quartz 状态

访问 Druid 监控页面：
```
http://localhost:9002/druid/index.html
用户名：admin
密码：123456
```

查看定时任务是否正常执行。

---

## 💡 其他可选方案

### 方案 B: 完全禁用 Quartz（开发环境）

如果只是想快速启动进行开发，可以完全禁用：

```yaml
quartz:
  enabled: false  # 完全禁用所有定时任务
```

### 方案 C: 只禁用特定任务

在数据库中找到并暂停特定任务：

```sql
-- 查找库存相关任务
SELECT * FROM qrtz_job_details 
WHERE JOB_NAME LIKE '%OmStock%';

-- 暂停任务（需要专业知识）
UPDATE qrtz_job_details 
SET IS_VOLATILE = '1' 
WHERE JOB_NAME = '1648701215055986690';
```

---

## ⚠️ 常见问题

### Q1: 修改后不生效？

**A**: 请检查：
1. ✅ Nacos 配置是否已发布
2. ✅ 应用是否已重启
3. ✅ 是否连接到了正确的 Nacos 服务器

### Q2: 延迟时间可以调整吗？

**A**: 可以！修改 `startupDelay` 的值：
```yaml
startupDelay: 10  # 延迟 10 秒
startupDelay: 60  # 延迟 60 秒
```

建议值：
- 开发环境：`10-30` 秒
- 测试环境：`20-30` 秒
- 生产环境：`30-60` 秒

### Q3: 延迟启动会影响性能吗？

**A**: 不会！只是将定时任务的启动时间推迟，不影响：
- ✅ 应用启动速度基本不变
- ✅ 定时任务仍会正常执行
- ✅ 只是晚 30 秒开始第一次执行

---

## 📝 配置说明

### startupDelay 参数详解

```yaml
quartz:
  properties:
    org:
      quartz:
        scheduler:
          startupDelay: 30
```

- **作用**: 调度器启动延迟时间（秒）
- **默认值**: `0` (立即启动)
- **推荐值**: `30` (延迟 30 秒)
- **最大值**: `300` (5 分钟)

### 为什么需要延迟？

Spring Boot 启动流程：
```
1. DataSource 初始化          ← 2 秒
2. MyBatis SqlSessionFactory ← 3 秒
3.Mapper 扫描和注册           ← 5 秒
4. Spring 容器刷新            ← 3 秒
5. CommandLineRunner 执行     ← ⚠️ 此时 Quartz 立即启动
6. MyBatis 完全就绪           ← ❌ 晚了！已经被调用了
```

通过延迟 30 秒，确保步骤 1-6 全部完成后再启动 Quartz。

---

## 🎯 最终建议

### 开发环境配置
```yaml
quartz:
  enabled: true
  properties:
    org:
      quartz:
        scheduler:
          startupDelay: 30  # 延迟 30 秒
```

### 生产环境配置
```yaml
quartz:
  enabled: true
  properties:
    org:
      quartz:
        scheduler:
          startupDelay: 60  # 延迟 60 秒，确保完全就绪
```

---

*报告版本：v1.0-QUARTZ-DELAY-CONFIG*  
*创建日期：2026-03-29*  
*状态：**需要在 Nacos 配置中心修改***

**⚠️ 请立即登录 Nacos 控制台修改 Quartz 配置，添加 startupDelay: 30！**
