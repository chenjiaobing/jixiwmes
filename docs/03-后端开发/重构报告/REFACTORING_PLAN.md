# 🔧 WMS 工具类完整重构方案

## 📊 总体架构设计原则

### 微服务拆分原则

1. **单一职责** - 每个微服务只负责一个业务域
2. **数据独立** - 每个微服务有自己的数据库
3. **服务间调用** - 通过 OpenFeign REST API 互相调用
4. **禁止跨库查询** - 不允许直接访问其他微服务的数据库
5. **公共 API** - Entity、DTO、VO 放在 api 模块中共享

---

## 🔍 问题工具类深度分析

### 1. WmsStockUtil (库存工具类)

#### 当前问题

**依赖的业务模块**:
```java
// ❌ 直接依赖 busi 模块（应该在 inventory 服务）
import com.base.boot.basecloud.wms.basic.busi.entity.BusiStock;
import com.base.boot.basecloud.wms.basic.busi.entity.BusiTaskIm;
import com.base.boot.basecloud.wms.basic.busi.service.IBusiStockService;
import com.base.boot.basecloud.wms.basic.busi.service.IBusiTaskImService;
import com.base.boot.basecloud.wms.basic.busi.webapi.entity.BusiStockWv;
import com.base.boot.basecloud.wms.basic.busi.webapi.service.IBusiStockWvService;

// ❌ 依赖 config 模块（应该在 basic 服务）
import com.base.boot.basecloud.wms.basic.config.entity.ConfStorType;
```

**核心功能**:
- 库存查询 (`getStock`)
- 生成库存唯一号 (`getUniqueNo`)
- 库存操作相关方法

#### 重构方案

**方案 A: 移动到 inventory 服务**（推荐）

**步骤**:
1. 将整个 `WmsStockUtil.java` 移动到 `base-cloud-wms-inventory`
2. 修改包路径：`com.base.boot.basecloud.wms.basic.util` → `com.base.boot.basecloud.wms.inventory.util`
3. 在 inventory 服务的 pom.xml 中添加必要依赖
4. 其他服务通过 Feign Client 调用

**目标位置**:
```
base-cloud-wms-inventory/
└── src/main/java/com/base/boot/basecloud/wms/inventory/util/
    └── WmsStockUtil.java
```

**使用方式**（其他服务）:
```java
// 在 basic/inbound/outbound 服务中
@Component
public interface WmsStockFeignClient {
    @GetMapping("/api/stock/query")
    List<BusiStockWv> getStock(@RequestParam String whNo, @RequestParam String binNo);
}

// 使用时
@Autowired
private WmsStockFeignClient wmsStockClient;

List<BusiStockWv> stocks = wmsStockClient.getStock("WH001", "BIN001");
```

---

### 2. WmsGoodsUtil (物料工具类)

#### 当前问题

**依赖的外部模块**:
```java
// ❌ 依赖 Hl 模块（华立定制，应该移除或抽象）
import com.base.modules.Hl.entity.Equipment;
import com.base.modules.Hl.entity.VHlBinGoodsStock;
import com.base.modules.Hl.service.EquipmentService;
import com.base.modules.Hl.service.IHlBinGoodsStockService;

// ❌ 依赖 quartz 模块（定时任务，应该移除）
import com.base.modules.quartz.entity.QuartzJob;
import com.base.modules.quartz.service.IQuartzJobService;

// ❌ 依赖 system 模块（系统管理，应该通过 local-api）
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysDictItemService;

// ❌ 依赖 busi 模块（出入库业务）
import com.base.boot.basecloud.wms.basic.busi.entity.*;
import com.base.boot.basecloud.wms.basic.busi.service.*;
import com.base.boot.basecloud.wms.basic.busi.controller.BusiStockController;
```

**核心功能**:
- 物料基础信息查询
- BOM 相关操作
- 供应商管理
- 字典翻译
- 库存相关（应该移到 WmsStockUtil）

#### 重构方案

**分拆策略**:

**Part 1: 纯物料功能** → 保留在 basic 服务
```java
// 保留的功能:
- 物料基本信息查询
- 供应商管理
- BOM 基础操作
- 单位转换

// 删除的依赖:
- 移除 Hl 模块引用
- 移除 quartz 模块引用
- 移除 busi 模块引用
- 移除 stock 相关方法
```

**Part 2: 字典翻译功能** → 使用 base-system-local-api
```java
// 已有依赖，保持不变
@Autowired
private ISysDictService sysDictService;
@Autowired
private ISysDictItemService sysDictItemService;
```

**Part 3: 库存相关功能** → 移动到 WmsStockUtil
```java
// 移动到 inventory 服务
- 所有涉及 BusiStock 的操作
- 所有涉及 BusiStockWv 的操作
```

**实施步骤**:
1. 创建新的 `WmsMaterialUtil.java`（只保留物料功能）
2. 将库存相关方法剪切到 `WmsStockUtil.java`
3. 移除 Hl 和 quartz 的依赖
4. 更新引用这些工具类的 Controller 和 Service

---

### 3. WmsCheckUtil (校验工具类)

#### 当前问题

**依赖的业务模块**:
```java
// ❌ 依赖 busi 模块（出入库业务）
import com.base.boot.basecloud.wms.basic.busi.entity.*;
import com.base.boot.basecloud.wms.basic.busi.service.*;
import com.base.boot.basecloud.wms.basic.busi.vo.BusiImPage;

// ❌ 依赖 config 模块（配置管理）
import com.base.boot.basecloud.wms.basic.config.entity.ConfMatStorTypeMarked;
import com.base.boot.basecloud.wms.basic.config.entity.ConfWh;
import com.base.boot.basecloud.wms.basic.config.service.*;

// ❌ 依赖 system 模块
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysRoleService;
```

**核心功能**:
- 入库单校验 (`dataInterFaceCheck` for YGZLTB)
- 出库单校验
- 仓库校验
- 物料校验
- 计划单校验

#### 重构方案

**按业务域拆分**:

**Part 1: 入库校验** → 移动到 inbound 服务
```java
// 移动的方法:
- dataInterFaceCheck for "YGZLTB" (员工指令)
- dataInterFaceCheck for "IM" (入库)
- 所有涉及 BusiIm, BusiPo 的校验

// 目标位置:
base-cloud-wms-inbound/src/main/java/com/base/boot/basecloud/wms/inbound/util/WmsInboundCheckUtil.java
```

**Part 2: 出库校验** → 移动到 outbound 服务
```java
// 移动的方法:
- dataInterFaceCheck for "OM" (出库)
- 所有涉及 BusiOm 的校验

// 目标位置:
base-cloud-wms-outbound/src/main/java/com/base/boot/basecloud/wms/outbound/util/WmsOutboundCheckUtil.java
```

**Part 3: 基础数据校验** → 保留在 basic 服务
```java
// 保留的方法:
- 仓库校验
- 物料校验
- 供应商校验
- 字典相关校验

// 重命名:
WmsBasicCheckUtil.java
```

---

### 4. WmsRedisUtil (Redis 缓存工具类)

#### 当前问题

**依赖的业务模块**:
```java
// ❌ 依赖 config 模块（配置管理）
import com.base.boot.basecloud.wms.basic.config.entity.*;
import com.base.boot.basecloud.wms.basic.config.service.*;

// ❌ 依赖 schedule 模块（排班）
import com.base.boot.basecloud.wms.basic.base.service.IBaseScheduleInfoService;

// ❌ 缺少 redisson 依赖
// 原代码使用了 RedisUtil，但部分功能需要分布式锁
```

**核心功能**:
- 配置表缓存查询 (`queryConfTableType`)
- Redis 键生成规则
- 缓存预热
- 分布式锁（需要添加 redisson）

#### 重构方案

**方案：保留在 basic 服务，增强功能**

**Step 1: 添加 redisson 依赖**
```xml
<!-- 在 base-cloud-wms-basic/pom.xml 中添加 -->
<dependency>
    <groupId>org.redisson</groupId>
    <artifactId>redisson</artifactId>
    <version>3.17.6</version>
</dependency>
```

**Step 2: 重构为通用缓存工具**
```java
// 移除具体业务实体的缓存操作
// 改为通用的缓存模板方法

@Component
public class WmsRedisUtil {
    
    @Autowired
    private RedisUtil redisUtil;
    
    @Autowired
    private RedissonClient redissonClient; // 新增
    
    // 通用方法：查询并缓存
    public <T> T queryAndCache(String key, Callable<T> loader, int expireMinutes) {
        // 1. 先查缓存
        T obj = (T) redisUtil.get(key);
        if (obj != null) {
            return obj;
        }
        
        // 2. 查数据库
        try {
            obj = loader.call();
            if (obj != null) {
                redisUtil.set(key, obj, expireMinutes);
            }
        } catch (Exception e) {
            log.error("缓存加载失败", e);
        }
        
        return obj;
    }
    
    // 通用方法：带分布式锁的缓存查询
    public <T> T queryWithLock(String key, Callable<T> loader) {
        RLock lock = redissonClient.getLock("lock:" + key);
        lock.lock();
        try {
            return queryAndCache(key, loader, 30);
        } finally {
            lock.unlock();
        }
    }
}
```

**Step 3: 业务配置缓存下沉**
```java
// 将特定业务的缓存操作移到对应服务

// 在 basic 服务创建:
base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/util/WmsConfigCacheUtil.java
// 专门处理配置表的缓存

// 在 inbound/outbound/inventory 服务各自创建:
// 处理各自业务的缓存
```

---

## 📋 完整重构实施计划

### Phase R1: 准备工作（10 分钟）

1. **添加 redisson 依赖**
   ```bash
   # 编辑 base-cloud-wms-basic/pom.xml
   mvn install -pl base-cloud-wms-basic -am -DskipTests
   ```

2. **创建目标目录结构**
   ```
   base-cloud-wms-inventory/src/main/java/.../util/
   base-cloud-wms-inbound/src/main/java/.../util/
   base-cloud-wms-outbound/src/main/java/.../util/
   ```

### Phase R2: 重构 WmsRedisUtil（15 分钟）

1. 简化为通用缓存工具
2. 添加 redisson 支持
3. 移除具体业务缓存逻辑
4. 测试编译

### Phase R3: 重构 WmsStockUtil（20 分钟）

1. 移动到 inventory 服务
2. 修改包路径
3. 创建 Feign Client 接口
4. 更新引用点

### Phase R4: 重构 WmsGoodsUtil（30 分钟）

1. 拆分为 WmsMaterialUtil
2. 移除 Hl/quartz 依赖
3. 移动库存相关方法到 WmsStockUtil
4. 更新引用点

### Phase R5: 重构 WmsCheckUtil（30 分钟）

1. 拆分为 3 个工具类:
   - WmsInboundCheckUtil (inbound)
   - WmsOutboundCheckUtil (outbound)
   - WmsBasicCheckUtil (basic)
2. 按功能分配方法
3. 更新所有引用点

### Phase R6: 验证与测试（20 分钟）

1. 编译所有模块
2. 运行单元测试
3. 检查循环依赖
4. 性能测试

---

## 🎯 重构后的架构

### 理想的微服务架构

```
┌─────────────────────────────────────────────────────┐
│          base-cloud-wms-busi-api                    │
│   (Entity, DTO, VO - 纯数据对象，无业务逻辑)         │
└─────────────────────────────────────────────────────┘
                      ↑
         ┌────────────┼────────────┐
         ↓            ↓            ↓
┌─────────────┬─────────────┬─────────────┐
│   Basic     │  Inbound    │  Outbound   │
│  :8081      │  :8082      │  :8083      │
│             │             │             │
│ ✓ 基础数据  │ ✓ 入库业务  │ ✓ 出库业务  │
│ ✓ 配置缓存  │ ✓ 入库校验  │ ✓ 出库校验  │
│ ✓ 物料管理  │ ✓ 入库工具  │ ✓ 出库工具  │
│             │             │             │
│ util:       │ util:       │ util:       │
│ - WmsRedis  │ - WmsCheck  │ - WmsCheck  │
│ - WmsConfig │ - WmsInbound│ - WmsOutbound│
│             │             │             │
└─────────────┴─────────────┴─────────────┘
         ↓            ↓            ↓
┌─────────────┬─────────────┬─────────────┐
│  Inventory  │    PDA      │   Print     │
│  :8084      │  :8085      │  :8086      │
│             │             │             │
│ ✓ 库存管理  │ ✓ PDA 接口   │ ✓ 打印服务  │
│ ✓ 库存工具  │ ✓ 手持终端  │ ✓ 条码生成  │
│             │             │             │
│ util:       │ util:       │ util:       │
│ - WmsStock  │ - WmsPda    │ - WmsPrint  │
│             │             │             │
└─────────────┴─────────────┴─────────────┘
```

### 服务间调用关系

```java
// Inbound 服务需要调用 Inventory 服务的库存查询
@RestController
@RequestMapping("/inbound")
public class InboundController {
    
    @Autowired
    private WmsStockFeignClient wmsStockClient; // Feign 调用
    
    @PostMapping("/receive")
    public Result receive(@RequestBody BusiIm im) {
        // 1. 校验入库单
        wmsInboundCheckUtil.validate(im);
        
        // 2. 查询库存（通过 Feign）
        List<BusiStockWv> stocks = wmsStockClient.getStock(im.getWarehouseCode(), im.getBinNo());
        
        // 3. 创建入库任务
        ...
    }
}

// Feign Client 定义
@FeignClient(name = "wms-inventory", url = "${feign.client.wms-inventory}")
public interface WmsStockFeignClient {
    @GetMapping("/api/stock/query")
    List<BusiStockWv> getStock(
        @RequestParam("whNo") String whNo,
        @RequestParam("binNo") String binNo
    );
}
```

---

## ⚠️ 注意事项

### 1. 数据迁移

- 确保每个微服务有独立的数据库
- 配置好数据源连接
- 处理好分布式事务（可选 Seata）

### 2. 接口兼容性

- Feign 接口要保持向后兼容
- 使用版本号管理 API
- 做好接口文档（Swagger/Knife4j）

### 3. 性能优化

- 合理使用缓存（Redis）
- 批量查询避免 N+1 问题
- 设置合理的超时和重试机制

### 4. 监控告警

- 添加链路追踪（Sleuth + Zipkin）
- 监控服务间调用延迟
- 设置熔断降级（Sentinel）

---

## 📊 预期效果

### 重构前

- ❌ 4 个工具类耦合大量业务逻辑
- ❌ basic 模块依赖复杂，编译困难
- ❌ 违反微服务单一职责原则
- ❌ 难以维护和扩展

### 重构后

- ✅ 每个工具类职责清晰
- ✅ 各微服务独立编译、部署
- ✅ 符合微服务架构规范
- ✅ 易于维护和扩展
- ✅ 支持水平扩展

---

## 🚀 立即开始执行

**请选择您希望的重构粒度**:

**选项 A: 快速修复** (约 25 分钟)
- 临时移除 4 个工具类
- 先让 Phase 1 编译成功
- 后续逐步恢复功能

**选项 B: 完整重构** (约 2 小时)
- 按照上述方案逐步实施
- 彻底解决架构问题
- 形成标准的微服务体系

**选项 C: 分步重构** (推荐，约 60 分钟)
- 先执行 Phase R1-R2（准备 + RedisUtil）
- 验证成功后再执行 R3-R5
- 最后 Phase R6 验证

**请告诉我您的选择！** 🎯

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*状态：等待决策*
