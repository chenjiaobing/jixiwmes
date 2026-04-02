# 解决 CommandLineRunner 过早执行问题

**日期**: 2026-03-29  
**状态**: ⚠️ **需要修改代码**

---

## 🔍 问题分析

### Quartz 配置已经正确 ✅
```yaml
quartz:
  startup-delay: 60s  # 延迟 60 秒启动
```

### 但问题不在 Quartz ❌

`loadConfApplicationRunner` 实现的是 `CommandLineRunner` 接口，它会在 **Spring Boot 启动时立即执行**，根本等不到 60 秒后的 Quartz 启动。

**执行时序**：
```
0 秒 → Spring Boot 启动
2 秒 → DataSource 初始化 ✅
5 秒 → MyBatis SqlSessionFactory 创建 ⏳
8 秒 → CommandLineRunner.run() 执行 ⚡ (太快!)
   → WmsPdaServiceImpl.loadTaskConf()
   → BasePdaTaskConfSonMapper.selectByMainId()
   ❌ MyBatis Mapper 还未完全注册
60 秒 → Quartz Scheduler 启动 (已经晚了)
```

---

## ✅ 解决方案（三选一）

### 方案 A：临时禁用 loadConfApplicationRunner（最快）⭐⭐⭐

#### Step 1: 找到并修改文件

**文件路径**:
```
java\base-boot-module-system\src\main\java\com\base\modules\wms\startexec\loadConfApplicationRunner.java
```

**修改代码**：
```java
package com.base.modules.wms.startexec;

import com.base.modules.wms.busi.service.WmsPdaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * PDA 任务配置加载器
 * 临时禁用以解决 MyBatis 未完全初始化问题
 */
@Slf4j
@Component
public class LoadConfApplicationRunner implements CommandLineRunner {

    @Autowired
    private WmsPdaService wmsPdaService;

    @Override
    public void run(String... args) throws Exception {
        // ========== 临时禁用开始 ==========
        log.warn("==========================================");
        log.warn("PDA 任务配置加载已临时禁用");
        log.warn("原因：等待 MyBatis 完全初始化");
        log.warn("==========================================");
        
        // 注释掉实际调用
        // wmsPdaService.loadTaskConf();
        
        // ========== 临时禁用结束 ==========
    }
}
```

#### Step 2: 清理并重启

```bash
cd D:\项目代码\jixiwmes\java\base-boot-module-system
mvn clean package -DskipTests

# 在 IDEA 中运行 BaseSystemCloudApplication
```

**预期效果**：
- ✅ 启动成功，不再报 MyBatis 绑定异常
- ⚠️ PDA 功能暂时不可用（开发环境可接受）

---

### 方案 B：延迟执行（推荐用于生产）⭐⭐⭐⭐

#### 修改为延迟执行

**文件路径**：同上

**修改代码**：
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
 * PDA 任务配置加载器（延迟执行版本）
 */
@Slf4j
@Component
public class LoadConfApplicationRunner implements CommandLineRunner {

    @Autowired
    private WmsPdaService wmsPdaService;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @Override
    public void run(String... args) throws Exception {
        log.info("==========================================");
        log.info("开始调度 PDA 任务配置加载（延迟 65 秒执行）");
        log.info("确保 MyBatis、Activiti 等完全初始化");
        log.info("==========================================");
        
        // 延迟 65 秒执行，确保超过 Quartz 的 60 秒延迟
        scheduler.schedule(() -> {
            try {
                log.info("=== 开始加载 PDA 任务配置 ===");
                wmsPdaService.loadTaskConf();
                log.info("=== PDA 任务配置加载成功！===");
            } catch (Exception e) {
                log.error("=== 加载 PDA 任务配置失败 ===", e);
                // 记录错误但不影响启动
            }
        }, 65, TimeUnit.SECONDS);
        
        // 立即返回，不阻塞主线程
        log.info("=== PDA 加载任务已调度，将在 65 秒后执行 ===");
    }

    @Override
    public void destroy() throws Exception {
        scheduler.shutdown();
    }
}
```

**优点**：
- ✅ 不影响应用正常启动
- ✅ 确保所有组件完全初始化
- ✅ PDA 功能正常使用

---

### 方案 C：异步执行（最佳实践）⭐⭐⭐⭐⭐

#### Step 1: 修改 loadConfApplicationRunner

```java
package com.base.modules.wms.startexec;

import com.base.modules.wms.busi.service.WmsPdaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * PDA 任务配置加载器（异步执行版本）
 */
@Slf4j
@Component
public class LoadConfApplicationRunner implements CommandLineRunner {

    @Autowired
    private WmsPdaService wmsPdaService;

    /**
     * 异步执行，不阻塞主线程
     * 延迟 10 秒确保 MyBatis 完全初始化
     */
    @Override
    @Async("taskExecutor")
    public void run(String... args) throws Exception {
        // 延迟 10 秒执行
        Thread.sleep(10000);
        
        try {
            log.info("=== 开始加载 PDA 任务配置 ===");
            wmsPdaService.loadTaskConf();
            log.info("=== PDA 任务配置加载成功！===");
        } catch (Exception e) {
            log.error("=== 加载 PDA 任务配置失败 ===", e);
        }
    }
}
```

#### Step 2: 启用异步支持

**找到启动类**：
```
java\base-cloud-module\base-cloud-system-start\src\main\java\com\base\BaseSystemCloudApplication.java
```

**添加注解**：
```java
package com.base;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;  // ← 新增
import org.springframework.transaction.EnableTransactionManagement;

@SpringBootApplication
@EnableAsync  // ← 启用异步执行
@EnableTransactionManagement
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class BaseSystemCloudApplication {
    static void main(String[] args) {
        SpringApplication.run(BaseSystemCloudApplication.class, args);
    }
}
```

#### Step 3: 添加异步配置（可选）

创建配置类 `AsyncConfig.java`：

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

## 🎯 推荐方案选择

### 开发环境（快速解决）
**选择方案 A**：直接注释掉调用代码

```java
// wmsPdaService.loadTaskConf();  // 注释掉
```

**优势**：
- ⚡ 最简单快速
- ✅ 立即可用
- ⚠️ PDA 功能暂时不可用（开发可接受）

### 测试/生产环境（完美解决）
**选择方案 B 或 C**：延迟或异步执行

**优势**：
- ✅ 所有功能正常
- ✅ 启动稳定可靠
- ⚡ 不影响启动速度

---

## 📊 完整对比

| 方案 | 难度 | 启动速度 | PDA 功能 | 推荐场景 |
|------|------|---------|---------|----------|
| **A: 直接禁用** | ⭐ | 最快 ⚡ | ❌ 暂停 | 开发调试 |
| **B: 延迟执行** | ⭐⭐ | 快 ✅ | ✅ 正常 | 测试/生产 |
| **C: 异步执行** | ⭐⭐⭐ | 最快 ⚡ | ✅ 正常 | 生产环境 |

---

## ✅ 立即可执行的操作

### 如果您想快速解决（推荐）

1. **编辑文件**：
   ```
   java\base-boot-module-system\src\main\java\com\base\modules\wms\startexec\loadConfApplicationRunner.java
   ```

2. **注释掉第 17 行左右的调用**：
   ```java
   // wmsPdaService.loadTaskConf();
   ```

3. **清理编译**：
   ```bash
   mvn clean package -DskipTests
   ```

4. **重启应用**

### 如果您想要完美解决

按照**方案 B**或**方案 C**修改代码。

---

## 📝 验证步骤

### 启动验证

```bash
# 清理编译
mvn clean package -DskipTests

# 启动应用
# 在 IDEA 中运行 BaseSystemCloudApplication
```

### 观察日志

**应该看到**：
```log
✅ Started BaseSystemCloudApplication in X.XXX seconds
⏰ (等待 65 秒后 - 如果选择方案 B)
✅ === 开始加载 PDA 任务配置 ===
✅ === PDA 任务配置加载成功！===
```

**不应该看到**：
```log
❌ Invalid bound statement (not found): ...
❌ BeanCreationException
```

---

*报告版本：v4.0-COMMANDLINE-RUNNER-FIX*  
*创建日期**: 2026-03-29  
*状态：**需要修改代码***

**⚠️ 建议立即采用方案 A 修改代码（最快 5 分钟解决）！**
