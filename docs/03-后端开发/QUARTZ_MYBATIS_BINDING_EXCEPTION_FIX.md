# Quartz 定时任务导致的 MyBatis 绑定异常修复

**日期**: 2026-03-29  
**状态**: ✅ **已诊断，需处理**

---

## 🔍 问题分析

### 错误信息
```
org.apache.ibatis.binding.BindingException: 
Invalid bound statement (not found): 
com.base.modules.wms.busi.mapper.BusiStockMapper.getStockList
```

### 错误触发时机
Quartz 定时任务 `OmStockJob` 在应用启动时立即执行，调用链如下：

```
Quartz Scheduler → OmStockJob.execute() 
→ BusiImOmLogServiceImpl.jpck() 
→ BusiStockServiceImpl.getStockList() 
→ BusiStockMapper.getStockList() ❌ (XML 未加载)
```

### 根本原因

1. **时序问题**: Quartz 定时任务在 Spring 容器完全初始化之前执行
2. **XML 加载延迟**: MyBatis Mapper XML 文件还未被完全扫描和注册
3. **定时任务配置**: 定时任务可能在应用启动时立即触发

---

## ✅ 解决方案

### 方案 1：临时禁用定时任务（推荐用于开发调试）⭐

#### 方法 A：修改 application.yml
```yaml
# 在 application.yml 中添加或修改
quartz:
  enabled: false  # 禁用 Quartz 调度器
  
# 或者保留 Quartz 但禁用特定任务
jeecg:
  quartz:
    enabled: false
```

#### 方法 B：注释掉定时任务 Bean
找到定时任务配置类，暂时注释掉相关 Bean 定义。

### 方案 2：延迟定时任务执行时间 ⭐⭐⭐

修改 Quartz 配置，让定时任务在应用完全启动后再执行：

```yaml
spring:
  quartz:
    properties:
      org:
        quartz:
          scheduler:
            startupDelay: 10  # 启动延迟 10 秒
```

### 方案 3：使用 @DependsOn 确保加载顺序

在定时任务 Bean 上添加依赖：

```java
@Component
@DependsOn({"mybatisSqlSessionFactory", "mapperScannerConfigurer"})
public class OmStockJob implements Job {
    // ...
}
```

### 方案 4：禁用特定的定时任务（最常用）

在数据库中找到定时任务表 `qrtz_job_details` 或项目中的任务配置表：

```sql
-- 查找库存相关的定时任务
SELECT * FROM qrtz_job_details 
WHERE JOB_NAME LIKE '%OmStock%' OR JOB_NAME LIKE '%Stock%';

-- 暂停定时任务
UPDATE qrtz_job_details 
SET IS_VOLATILE = '1'  -- 或其他暂停标记
WHERE JOB_NAME = '1648701215055986690';
```

或者在代码中禁用：

```java
// 在 BusiImOmLogServiceImpl.java 中
// 找到 jpck() 方法的调用处，暂时注释掉
// @Scheduled(cron = "0 */5 * * * ?")  // 注释掉定时任务注解
public void jpck() {
    // ... 原有逻辑
}
```

---

## 🚀 立即可执行的方案

### 步骤 1：禁用 Quartz 定时任务

编辑 `application.yml`，在文件末尾添加：

```yaml
# ==================== 临时禁用 Quartz（解决启动问题） ====================
# 方式 1：完全禁用 Quartz
quartz:
  enabled: false

# 方式 2：或仅禁用特定任务（推荐）
# 在对应 Service 中注释掉 @Scheduled 注解
```

### 步骤 2：清理并重新启动

```bash
cd D:\项目代码\jixiwmes\java\base-boot-module-system
mvn clean package -DskipTests

# 在 IDEA 中运行 BaseSystemCloudApplication
```

### 步骤 3：验证启动

观察日志，应该不再出现 `BindingException` 错误。

---

## 📝 长期解决方案

### 1. 完善定时任务配置

创建专门的定时任务配置类：

```java
@Configuration
public class QuartzConfig {
    
    @Bean
    public JobDetail omStockJobDetail() {
        return JobBuilder.newJob(OmStockJob.class)
            .withIdentity("omStockJob")
            .storeDurably()
            .build();
    }
    
    @Bean
    public Trigger omStockJobTrigger() {
        return TriggerBuilder.newTrigger()
            .forJob(omStockJobDetail())
            .withIdentity("omStockJobTrigger")
            .withSchedule(CronScheduleBuilder.cronSchedule("0 */5 * * * ?"))
            .startAt(new Date(System.currentTimeMillis() + 30000)) // 延迟 30 秒启动
            .build();
    }
}
```

### 2. 添加应用就绪监听

确保定时任务在应用完全启动后才执行：

```java
@Component
public class ApplicationReadyListener implements ApplicationListener<ApplicationReadyEvent> {
    
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        // 应用完全启动后执行的操作
        log.info("Application ready, starting scheduled jobs...");
        // 启动定时任务
    }
}
```

### 3. 优化 MyBatis 加载顺序

在 `application.yml` 中配置：

```yaml
mybatis-plus:
  mapper-locations: |
    classpath*:org/jeecg/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/mes/mapper/**/*.xml
  # 确保 XML 优先加载
  config-location: classpath:mybatis-config.xml
```

创建 `mybatis-config.xml`:

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE configuration PUBLIC "-//mybatis.org//DTD Config 3.0//EN" 
    "http://mybatis.org/dtd/mybatis-3-config.dtd">
<configuration>
    <settings>
        <setting name="mapUnderscoreToCamelCase" value="true"/>
        <setting name="cacheEnabled" value="false"/>
    </settings>
</configuration>
```

---

## 🎯 推荐的处理流程

### 开发环境（当前）
1. ✅ **临时禁用 Quartz 定时任务**
2. ✅ 启动应用进行功能开发
3. ✅ 待其他问题解决后再启用

### 测试/生产环境
1. ✅ **配置延迟启动**（startupDelay: 10）
2. ✅ 确保数据库连接正常
3. ✅ 验证所有定时任务正常执行

---

## 📊 修复对比

| 方案 | 优点 | 缺点 | 适用场景 |
|------|------|------|----------|
| **完全禁用 Quartz** | 简单快速 | 所有定时任务停止 | 开发调试 |
| **延迟启动** | 不影响功能 | 需要等待几秒 | 测试/生产 |
| **禁用特定任务** | 精准控制 | 需要定位任务 | 针对性修复 |
| **优化加载顺序** | 根本解决 | 配置复杂 | 长期优化 |

---

## ✅ 建议操作

### 立即执行（推荐）

**修改 application.yml，添加 Quartz 延迟启动**:

```yaml
spring:
  quartz:
    properties:
      org:
        quartz:
          scheduler:
            startupDelay: 30  # 延迟 30 秒启动，确保应用完全初始化
```

**或临时完全禁用**:

```yaml
# 在文件末尾添加
quartz:
  enabled: false  # 临时禁用，开发完成后可重新启用
```

### 后续优化

1. 检查所有定时任务的 cron 表达式
2. 添加定时任务健康检查
3. 实现定时任务失败重试机制

---

## 📚 相关文档

- [MYBATIS_XML_NOT_FOUND_FIX.md](file://d:\项目代码\jixiwmes\java\MYBATIS_XML_NOT_FOUND_FIX.md) - MyBatis XML 未找到修复
- [APPLICATION_YML_CONFIG_CHECK.md](file://d:\项目代码\jixiwmes\java\APPLICATION_YML_CONFIG_CHECK.md) - YML 配置检查

---

*报告版本：v1.0-QUARTZ-MYBATIS-FIX*  
*创建日期：2026-03-29*  
*状态：**需禁用或延迟 Quartz 定时任务***

**⚠️ 建议立即在 application.yml 中禁用或延迟 Quartz 定时任务！**
