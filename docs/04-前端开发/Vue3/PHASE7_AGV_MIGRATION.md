# 🤖 Phase 7 AGV 服务迁移实施指南

## 🎯 迁移目标

将 `base-boot-module-system` 中的 WMS AGV 调度功能代码迁移到 `base-cloud-wms-agv` 微服务模块。

---

## 📊 迁移范围分析

### AGV 服务核心文件

#### Entity 实体类（预计约 8-15 个）

**AGV 相关**:
- `BusiAgvTask.java` - AGV 任务
- `BusiAgvDevice.java` - AGV 设备
- `BusiAgvPath.java` - AGV 路径
- `BusiAgvStation.java` - AGV 站点
- 其他 AGV 相关实体

**基础数据** (需要从 base-cloud-wms-basic 引用):
- `BaseBin.java` - 仓位
- `BaseWarehouse.java` - 仓库

**库存数据** (需要从 base-cloud-wms-inventory 引用):
- `BusiStock.java` - 库存信息

#### Mapper 接口（预计约 8-15 个）
- `BusiAgvTaskMapper.java`
- `BusiAgvDeviceMapper.java`
- `BusiAgvPathMapper.java`
- 其他 AGV 相关 Mapper

#### Service 接口和实现（预计约 15-30 个）
- `IBusiAgvTaskService.java` / `BusiAgvTaskServiceImpl.java`
- `IBusiAgvDeviceService.java` / `BusiAgvDeviceServiceImpl.java`
- 其他 AGV 相关 Service

#### Controller（预计约 5-12 个）
- `BusiAgvTaskController.java` - AGV 任务管理
- `BusiAgvDeviceController.java` - AGV 设备管理
- `BusiAgvPathController.java` - AGV 路径管理
- 其他 AGV 相关 Controller

#### VO 对象（预计约 5-10 个）
- `BusiAgvTaskPage.java` - AGV 任务分页视图
- `BusiAgvDeviceStatus.java` - AGV 设备状态
- 其他 AGV 相关 VO

---

## 🚀 迁移步骤

### Step 1: 复制源代码文件

**方法一：使用批处理脚本（推荐）**

双击运行：
```
D:\项目代码\jixiwmes\java\migrate-wms-agv.bat
```

**方法二：手动复制**

```bash
# 源目录
D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\agv

# 目标目录
D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-agv\src\main\java\com\base\boot\basecloud\wms\agv
```

**复制以下文件夹**:
- `entity/` → AGV 相关实体类
- `mapper/` → AGV 相关 Mapper
- `service/` → AGV 相关 Service
- `controller/` → AGV 相关 Controller
- `vo/` → AGV 相关 VO

---

### Step 2: 包路径替换

**在 IDEA 中执行**:

1. **打开项目**: `base-cloud-module`

2. **按 Ctrl+Shift+R** 打开全局替换

3. **第一次替换**（Java 文件）:
   ```
   查找 (Regex): com\.base\.modules\.wms\.agv
   替换为：com.base.boot.basecloud.wms.agv
   范围：base-cloud-wms-agv/src/main/java
   点击：Replace All
   ```

4. **第二次替换**（特定导入）:
   ```
   查找 (Regex): import com\.base\.modules\.wms\.agv
   替换为：import com.base.boot.basecloud.wms.agv
   范围：base-cloud-wms-agv/src/main/java
   点击：Replace All
   ```

5. **验证替换结果**:
   - 打开 `BusiAgvTask.java` 检查 package 是否正确
   - 应该是：`package com.base.boot.basecloud.wms.agv.entity;`

---

### Step 3: 依赖调整

**修改 pom.xml**

在 `base-cloud-wms-agv/pom.xml` 中添加依赖：

```xml
<!-- Base Cloud WMS Basic -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- Base Cloud WMS Inventory -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-inventory</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- Netty - TCP 通信 -->
<dependency>
    <groupId>io.netty</groupId>
    <artifactId>netty-all</artifactId>
    <version>4.1.79.Final</version>
</dependency>

<!-- MQTT - 消息队列通信 -->
<dependency>
    <groupId>org.eclipse.paho</groupId>
    <artifactId>org.eclipse.paho.client.mqttv3</artifactId>
    <version>1.2.5</version>
</dependency>

<!-- WebSocket - 实时推送 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>
```

---

### Step 4: 编译验证

**运行 Maven 编译**:

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module

mvn clean package -pl base-cloud-wms-agv -am -DskipTests
```

**预期时间**: 8-15 分钟（依赖较多）

**预期结果**:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  8-15 minutes
```

---

## 🔧 特殊注意事项

### AGV 服务的特殊性

1. **实时通信要求高**
   - 需要保持与 AGV 设备的长连接
   - 建议使用 Netty 作为通信框架

2. **并发控制复杂**
   - 多 AGV 协同作业
   - 需要实现交通管制和路径规划

3. **状态同步频繁**
   - 实时监控 AGV 位置和状态
   - 使用 WebSocket 推送给前端

4. **安全要求严格**
   - AGV 避障和急停逻辑
   - 电量管理和自动充电

---

## ⏱️ 预计时间

| 任务 | 预计时间 | 实际用时 |
|------|----------|----------|
| 文件复制 | 3 分钟 | - |
| 包路径替换 | 5 分钟 | - |
| 依赖调整 | 5 分钟 | - |
| Maven 编译 | 15 分钟 | - |
| **总计** | **28 分钟** | - |

---

**文档版本**: v1.0  
**创建日期**: 2026-03-29  
**状态**: 准备就绪，等待执行
