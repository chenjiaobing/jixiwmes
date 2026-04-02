# 终极解决方案 - MyBatis XML 绑定异常 + Quartz 定时任务问题

**日期**: 2026-03-29  
**状态**: ⚠️ **需要综合处理**

---

## 🔍 问题分析

### 当前遇到的两个核心问题

#### 问题 1: Quartz 定时任务启动过早 ⏰
```
Quartz Job → OmStockJob.execute() 
→ BusiStockServiceImpl.getStockList() 
❌ → BusiStockMapper.getStockList() (XML 未完全加载)
```

#### 问题 2: ApplicationRunner 启动时调用 ⏰
```
loadConfApplicationRunner.run() 
→ WmsPdaServiceImpl.loadTaskConf() 
→ BasePdaTaskConfSonServiceImpl.selectByMainId() 
❌ → BasePdaTaskConfSonMapper.selectByMainId() (XML 未完全加载)
```

### 根本原因

**Spring Boot 启动时序问题**:
1. DataSource 初始化 ✅
2. MyBatis SqlSessionFactory 创建 ✅
3. MapperScanner 扫描 Mapper ⏳
4. **Quartz Jobs 和 ApplicationRunner 执行** ⚠️ **(太快了!)**
5. MyBatis Mapper Registry 完全就绪 ❌ **(还没完成)**

---

## ✅ 终极解决方案（三步走）

### Step 1: 禁用或延迟 Quartz（立即执行）

编辑 `application.yml`，在末尾添加：

```yaml
# ==================== 禁用 Quartz 定时任务 ====================
# 方式 A: 完全禁用（推荐用于开发调试）
quartz:
  enabled: false

# 方式 B: 延迟启动（推荐用于生产环境）
# spring:
#   quartz:
#     properties:
#       org:
#         quartz:
#           scheduler:
#             startupDelay: 30  # 延迟 30 秒启动
```

### Step 2: 延迟 ApplicationRunner 执行（推荐）

修改 `loadConfApplicationRunner.java`:

```java
@Component
public class loadConfApplicationRunner implements CommandLineRunner {
    
    @Autowired
    private WmsPdaService wmsPdaService;
    
    // 添加延迟执行逻辑
    @Override
    public void run(String... args) throws Exception {
        // 延迟 5 秒执行，确保 MyBatis 完全初始化
        Thread.sleep(5000);
        
        try {
            wmsPdaService.loadTaskConf();
        } catch (Exception e) {
            log.error("加载 PDA 任务配置失败", e);
            // 可以选择重试或记录错误
        }
    }
}
```

或者使用 `@Async` 异步执行：

```java
@Override
@Async
public void run(String... args) throws Exception {
    // 异步执行，不阻塞主线程
    wmsPdaService.loadTaskConf();
}
```

### Step 3: 添加 MyBatis 就绪监听器（高级方案）

创建 MyBatis 就绪监听器：

```java
@Component
public class MybatisReadyListener implements ApplicationListener<ContextRefreshedEvent> {
    
    @Autowired
    private SqlSessionFactory sqlSessionFactory;
    
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 验证 MyBatis 是否完全初始化
        Configuration config = sqlSessionFactory.getConfiguration();
        log.info("MyBatis 已就绪，加载了 {} 个 Mappers", 
            config.getMappedStatements().size());
    }
}
```

---

## 🚀 立即可执行的完整步骤

### 方案 A: 快速解决（推荐用于开发）⭐

#### 1. 修改 application.yml

找到文件：`java\base-boot-module-system\src\main\resources\application.yml`

在文件**最末尾**添加：

```yaml
# ==================== 临时禁用 Quartz 和延迟加载 ====================
# 禁用所有 Quartz 定时任务
quartz:
  enabled: false

# 可选：添加应用启动延迟检查
mybatis-plus:
  configuration:
    lazy-loading-enabled: true
    aggressive-lazy-loading: false
```

#### 2. 清理并重新编译

```powershell
cd D:\项目代码\jixiwmes\java\base-boot-module-system

# 深度清理
mvn clean

# 删除 target 目录（如果存在）
Remove-Item -Path "target" -Recurse -Force -ErrorAction SilentlyContinue

# 重新编译
mvn compile -DskipTests

# 或完整打包
mvn package -DskipTests
```

#### 3. 清理 IDEA 缓存

在 IDEA 中：
1. File → Invalidate Caches / Restart
2. 选择 "Invalidate and Restart"
3. 等待 IDEA 重启完成

#### 4. 重新启动应用

在 IDEA 中运行 `BaseSystemCloudApplication`

---

### 方案 B: 根本性解决（推荐用于生产）⭐⭐⭐

#### 1. 修改 ApplicationRunner

找到文件：`loadConfApplicationRunner.java`

修改为：

```java
package com.base.modules.wms.startexec;

import com.base.modules.wms.busi.service.WmsPdaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * PDA 任务配置加载器
 * 延迟执行以确保 MyBatis 完全初始化
 */
@Slf4j
@Component
public class LoadConfApplicationRunner implements CommandLineRunner {

    @Autowired
    private WmsPdaService wmsPdaService;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @Override
    public void run(String... args) throws Exception {
        log.info("开始调度 PDA 任务配置加载（延迟 10 秒执行）...");
        
        // 延迟 10 秒执行，确保 MyBatis、Activiti 等完全初始化
        scheduler.schedule(() -> {
            try {
                log.info("开始加载 PDA 任务配置...");
                wmsPdaService.loadTaskConf();
                log.info("PDA 任务配置加载成功！");
            } catch (Exception e) {
                log.error("加载 PDA 任务配置失败", e);
                // 可以选择重试机制
                retryLoad();
            }
        }, 10, TimeUnit.SECONDS);
    }

    /**
     * 重试机制
     */
    private void retryLoad() {
        log.info("5 秒后重试加载 PDA 任务配置...");
        scheduler.schedule(() -> {
            try {
                wmsPdaService.loadTaskConf();
                log.info("PDA 任务配置重试加载成功！");
            } catch (Exception e) {
                log.error("重试加载 PDA 任务配置失败", e);
            }
        }, 5, TimeUnit.SECONDS);
    }

    @Override
    public void destroy() throws Exception {
        scheduler.shutdown();
    }
}
```

#### 2. 启用异步支持

在启动类或配置类上添加：

```java
@SpringBootApplication
@EnableAsync  // ← 启用异步执行
public class BaseSystemCloudApplication {
    static void main(String[] args) {
        SpringApplication.run(BaseSystemCloudApplication.class, args);
    }
}
```

#### 3. 配置异步执行器

创建配置类：

```java
package com.base.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 异步任务配置
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("async-executor-");
        executor.initialize();
        return executor;
    }
}
```

---

## 📊 方案对比

| 方案 | 优点 | 缺点 | 适用场景 |
|------|------|------|----------|
| **禁用 Quartz** | 简单快速 | 定时任务停止 | 开发调试 |
| **延迟 ApplicationRunner** | 不影响功能 | 启动稍慢 | 开发/测试 |
| **异步执行** | 不阻塞启动 | 需要额外配置 | 生产环境 |
| **组合方案** | 最可靠 | 配置复杂 | 生产环境 |

---

## 🎯 推荐的完整修复流程

### 开发环境（快速解决）

```yaml
# application.yml
quartz:
  enabled: false  # 禁用 Quartz
```

```bash
# 清理编译
mvn clean package -DskipTests

# 重启应用
```

### 生产环境（根本解决）

1. **恢复 Quartz**: `quartz.enabled: true`
2. **修改 ApplicationRunner**: 添加延迟执行
3. **启用异步**: `@EnableAsync`
4. **配置线程池**: `AsyncConfig`

---

## ✅ 验证步骤

### 启动验证

```bash
# 1. 清理编译
cd D:\项目代码\jixiwmes\java\base-boot-module-system
mvn clean package -DskipTests

# 2. 启动应用
# 在 IDEA 中运行 BaseSystemCloudApplication

# 3. 观察日志
# 应该看到:
✅ Started BaseSystemCloudApplication in X.XXX seconds
✅ MyBatis 已就绪，加载了 XXX 个 Mappers
✅ PDA 任务配置加载成功（延迟出现）
```

### 功能验证

```bash
# 访问 Swagger UI
http://localhost:9002/doc.html

# 测试 MES 接口
GET /mes/md/bom/list

# 测试 WMS 接口
GET /wms/base/bom/list
```

---

## 📝 最终建议

### 立即可做（开发环境）

1. ✅ **禁用 Quartz**: 在 `application.yml` 中添加 `quartz.enabled: false`
2. ✅ **清理编译**: `mvn clean package -DskipTests`
3. ✅ **重启应用**: 在 IDEA 中运行

### 后续优化（生产环境）

1. ✅ **恢复 Quartz**: `quartz.enabled: true`
2. ✅ **延迟执行**: 修改 `loadConfApplicationRunner`
3. ✅ **异步支持**: 添加 `@EnableAsync` 和 `AsyncConfig`

---

*报告版本：v2.0-ULTIMATE-SOLUTION*  
*创建日期：2026-03-29*  
*状态：**需要综合处理 Quartz 和 ApplicationRunner***

**⚠️ 建议立即禁用 Quartz 并清理重新编译！**
