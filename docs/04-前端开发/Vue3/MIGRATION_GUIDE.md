# WMS 代码迁移实施指南

## 📋 迁移目标

将 `base-boot-module-system` 中的 WMS 相关代码迁移到新创建的微服务模块中。

---

## 🗺️ 现有代码结构分析

### 1. WMS 代码分布

```
base-boot-module-system/
└── src/main/java/com/base/modules/
    ├── wms/                          # 主要 WMS 业务代码
    │   ├── base/                     # 基础数据 (33 个实体)
    │   │   ├── controller/ (24 items)
    │   │   ├── entity/ (33 items)    ✅ 需要迁移
    │   │   ├── mapper/ (34 items)    ✅ 需要迁移
    │   │   ├── service/ (35 items)   ✅ 需要迁移
    │   │   └── vo/ (9 items)         ✅ 需要迁移
    │   │
    │   ├── busi/                     # 业务操作
    │   │   ├── controller/ 
    │   │   ├── entity/
    │   │   ├── mapper/
    │   │   ├── service/
    │   │   └── vo/
    │   │
    │   ├── config/                   # 配置管理
    │   ├── print/                    # 打印服务
    │   ├── aps/                      # APS 排程
    │   ├── ot/                       # OT 物流
    │   ├── bms/                      # BMS 计费
    │   ├── cont/                     # 合同管理
    │   ├── di/                       # DI 接口
    │   ├── sps/                      # SPS 排序
    │   ├── pz/                       # PZ 电子标签
    │   ├── comconf/                  # 公共配置
    │   ├── dataCenter/               # 数据中心
    │   ├── importpage/               # 导入页面
    │   ├── report/                   # 报表
    │   ├── util/                     # 工具类 (29 个)
    │   └── aspect/                   # 切面
    │
    └── lwwms/                        # LW WMS 相关
        ├── LWWmsUtil.java            ✅ 工具类
        ├── data/                     # 数据同步
        ├── document/                 # 单据
        ├── pda/                      # PDA
        ├── pdaapi/                   # PDA API
        └── push/                     # 推送
```

### 2. 迁移优先级

#### Phase 1: 基础数据服务 (本周完成)
**目标服务**: `base-cloud-wms-basic`

**迁移范围**:
- ✅ `wms/base/entity/*` - 基础数据实体类
- ✅ `wms/base/mapper/*` - 基础数据 Mapper
- ✅ `wms/base/service/*` - 基础数据 Service
- ✅ `wms/base/controller/*` - 基础数据 Controller
- ✅ `wms/base/vo/*` - 基础数据 VO

**涉及文件数**: 约 135 个文件

#### Phase 2: 入库服务 (第 2 周)
**目标服务**: `base-cloud-wms-inbound`

**迁移范围**:
- `wms/busi/entity/*` - 入库相关实体
- `wms/busi/mapper/*` - 入库相关 Mapper
- `wms/busi/service/*` - 入库相关 Service
- `wms/busi/controller/*` - 入库相关 Controller
- `lwwms/document/*` - 单据相关

#### Phase 3: 出库服务 (第 3 周)
**目标服务**: `base-cloud-wms-outbound`

**迁移范围**:
- `wms/busi/entity/*` - 出库相关实体
- `wms/busi/mapper/*` - 出库相关 Mapper  
- `wms/busi/service/*` - 出库相关 Service
- `wms/busi/controller/*` - 出库相关 Controller

#### Phase 4: 库存服务 (第 4 周)
**目标服务**: `base-cloud-wms-inventory`

**迁移范围**:
- `wms/busi/entity/*` - 库存相关实体
- `wms/busi/mapper/*` - 库存相关 Mapper
- `wms/busi/service/*` - 库存相关 Service
- `wms/busi/controller/*` - 库存相关 Controller

#### Phase 5: PDA 服务 (第 5 周)
**目标服务**: `base-cloud-wms-pda`

**迁移范围**:
- `lwwms/pda/*`
- `lwwms/pdaapi/*`
- `wms/busi/pdaapi/*`

#### Phase 6: 打印服务 (第 6 周)
**目标服务**: `base-cloud-wms-print`

**迁移范围**:
- `wms/print/*`

#### Phase 7: AGV 服务 (第 7 周)
**目标服务**: `base-cloud-wms-agv`

**迁移范围**:
- 需要从现有代码中提取 AGV 相关逻辑
- 或重新开发

---

## 🎯 Phase 1: 基础数据服务迁移详细计划

### 1.1 迁移文件清单

#### Entity 实体类 (33 个)

```
wms/base/entity/
├── BaseBin.java              # 仓位信息
├── BaseGoods.java            # 物料信息
├── BaseWarehouse.java        # 仓库信息
├── BaseSupplier.java         # 供应商信息
├── BaseCustomer.java         # 客户信息
├── BaseData.java             # 基础数据
├── BaseAuthMana.java         # 权限管理
├── BaseBom.java              # BOM 信息
├── BaseBomChildren.java      # BOM 子件
├── BaseCheckDesc.java        # 检验描述
├── BaseCheckitem.java        # 检验项目
├── BaseCustomerBin.java      # 客户仓位
├── BaseCustomerType.java     # 客户类型
├── BaseMenu.java             # 菜单
├── BasePdaTaskConf.java      # PDA 任务配置
├── BasePdaTaskConfSon.java   # PDA 任务子配置
├── BaseRole.java             # 角色
├── BaseScheduleInfo.java     # 日程信息
├── BaseStorage.java          # 储位
├── BaseSupBin.java           # 供应商仓位
├── BaseSupBinItem.java       # 供应商仓位明细
├── BaseSupply.java           # 供应商
├── BaseUser.java             # 用户
├── BaseWarehouseType.java    # 仓库类型
├── BaseYukuConf.java         # 预库配置
├── BaseZone.java             # 区域
└── ... (其他实体类)
```

#### Mapper 接口 (34 个)

```
wms/base/mapper/
├── BaseBinMapper.java
├── BaseGoodsMapper.java
├── BaseWarehouseMapper.java
├── BaseSupplierMapper.java
├── BaseCustomerMapper.java
├── BaseDataMapper.java
└── ... (其他 Mapper)
```

#### Service 接口和实现 (35 个)

```
wms/base/service/
├── IBaseBinService.java
├── IBaseBinServiceImpl.java
├── IBaseGoodsService.java
├── IBaseGoodsServiceImpl.java
├── IBaseWarehouseService.java
├── IBaseWarehouseServiceImpl.java
└── ... (其他 Service)
```

#### Controller (24 个)

```
wms/base/controller/
├── BaseBinController.java
├── BaseGoodsController.java
├── BaseWarehouseController.java
├── BaseSupplierController.java
├── BaseCustomerController.java
├── BaseDataController.java
└── ... (其他 Controller)
```

#### VO 对象 (9 个)

```
wms/base/vo/
├── KwPicDataDTO.java
└── ... (其他 VO)
```

### 1.2 包路径映射规则

**原包路径**:
```java
com.base.modules.wms.base
```

**新包路径**:
```java
com.base.boot.basecloud.wms.basic
```

**具体映射**:
```
com.base.modules.wms.base.entity    → com.base.boot.basecloud.wms.basic.entity
com.base.modules.wms.base.mapper    → com.base.boot.basecloud.wms.basic.mapper
com.base.modules.wms.base.service   → com.base.boot.basecloud.wms.basic.service
com.base.modules.wms.base.controller→ com.base.boot.basecloud.wms.basic.controller
com.base.modules.wms.base.vo        → com.base.boot.basecloud.wms.basic.vo
```

### 1.3 依赖调整

#### 原依赖
```xml
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-boot-module-system</artifactId>
    <version>2.4.6</version>
</dependency>
```

#### 新依赖
```xml
<dependencies>
    <!-- Spring Cloud Alibaba -->
    <dependency>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    </dependency>
    
    <!-- MyBatis Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-boot-starter</artifactId>
    </dependency>
    
    <!-- Druid -->
    <dependency>
        <groupId>com.alibaba</groupId>
        <artifactId>druid-spring-boot-starter</artifactId>
    </dependency>
    
    <!-- Base Core -->
    <dependency>
        <groupId>com.base.boot</groupId>
        <artifactId>base-boot-base-core</artifactId>
    </dependency>
    
    <!-- System Local API -->
    <dependency>
        <groupId>com.base.boot</groupId>
        <artifactId>base-system-local-api</artifactId>
    </dependency>
</dependencies>
```

### 1.4 配置文件调整

#### 数据库连接

**原配置** (application.yml):
```yaml
spring:
  datasource:
    url: jdbc:sqlserver://${DB_HOST:localhost}:${DB_PORT:1435};DatabaseName=${DB_NAME:jixiwmes}
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
```

**新配置** (application.yml):
```yaml
spring:
  datasource:
    url: jdbc:mysql://${MYSQL_HOST:127.0.0.1}:${MYSQL_PORT:3306}/wms_basic?useUnicode=true&characterEncoding=utf8
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 1.5 迁移步骤

#### Step 1: 复制代码文件
```bash
# 创建目录结构
mkdir -p base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/entity
mkdir -p base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/mapper
mkdir -p base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/service
mkdir -p base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/controller
mkdir -p base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/vo

# 复制 Entity 文件
cp -r base-boot-module-system/src/main/java/com/base/modules/wms/base/entity/* \
      base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/entity/

# 复制 Mapper 文件
cp -r base-boot-module-system/src/main/java/com/base/modules/wms/base/mapper/* \
      base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/mapper/

# 复制 Service 文件
cp -r base-boot-module-system/src/main/java/com/base/modules/wms/base/service/* \
      base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/service/

# 复制 Controller 文件
cp -r base-boot-module-system/src/main/java/com/base/modules/wms/base/controller/* \
      base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/controller/

# 复制 VO 文件
cp -r base-boot-module-system/src/main/java/com/base/modules/wms/base/vo/* \
      base-cloud-wms-basic/src/main/java/com/base/boot/basecloud/wms/basic/vo/
```

#### Step 2: 批量修改包路径

使用 IDE 的查找替换功能，或执行以下脚本：

```bash
# 使用 sed 批量替换包路径
find base-cloud-wms-basic/src/main/java -name "*.java" -type f -exec sed -i 's/package com\.base\.modules\.wms\.base/package com.base.boot.basecloud.wms.basic/g' {} \;
find base-cloud-wms-basic/src/main/java -name "*.java" -type f -exec sed -i 's/import com\.base\.modules\.wms\.base/import com.base.boot.basecloud.wms.basic/g' {} \;
```

#### Step 3: 调整 XML Mapper

```bash
# 复制 XML 文件
cp -r base-boot-module-system/src/main/resources/mapper/wms/base/* \
      base-cloud-wms-basic/src/main/resources/mapper/

# 修改 namespace
find base-cloud-wms-basic/src/main/resources/mapper -name "*.xml" -type f -exec sed -i 's/namespace="com\.base\.modules\.wms\.base/namespace="com.base.boot.basecloud.wms.basic/g' {} \;
```

#### Step 4: 编译验证

```bash
cd base-cloud-module

# 清理编译
mvn clean

# 编译基础数据服务
mvn compile -pl base-cloud-wms-basic -am -DskipTests

# 检查编译错误
mvn package -pl base-cloud-wms-basic -am -DskipTests
```

#### Step 5: 修复编译错误

常见错误及修复：
1. **找不到符号** - 检查 import 语句
2. **方法签名不一致** - 对照原代码修复
3. **缺少依赖** - 在 pom.xml 中添加相应依赖

---

## 🔧 迁移工具和脚本

### 2.1 PowerShell 迁移脚本

```powershell
# migrate-wms-basic.ps1

$sourceBase = "D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\base"
$targetBase = "D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic"

# 创建目录
New-Item -ItemType Directory -Force -Path "$targetBase\entity"
New-Item -ItemType Directory -Force -Path "$targetBase\mapper"
New-Item -ItemType Directory -Force -Path "$targetBase\service"
New-Item -ItemType Directory -Force -Path "$targetBase\controller"
New-Item -ItemType Directory -Force -Path "$targetBase\vo"

# 复制文件
Copy-Item -Path "$sourceBase\entity\*" -Destination "$targetBase\entity\" -Recurse -Force
Copy-Item -Path "$sourceBase\mapper\*" -Destination "$targetBase\mapper\" -Recurse -Force
Copy-Item -Path "$sourceBase\service\*" -Destination "$targetBase\service\" -Recurse -Force
Copy-Item -Path "$sourceBase\controller\*" -Destination "$targetBase\controller\" -Recurse -Force
Copy-Item -Path "$sourceBase\vo\*" -Destination "$targetBase\vo\" -Recurse -Force

Write-Host "文件复制完成！" -ForegroundColor Green

# 批量替换包路径
$files = Get-ChildItem -Path $targetBase -Filter *.java -Recurse
foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    $content = $content -replace 'package com\.base\.modules\.wms\.base', 'package com.base.boot.basecloud.wms.basic'
    $content = $content -replace 'import com\.base\.modules\.wms\.base', 'import com.base.boot.basecloud.wms.basic'
    [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.Encoding]::UTF8)
}

Write-Host "包路径替换完成！" -ForegroundColor Green
```

### 2.2 Maven 编译命令

```bash
# 完整编译流程
cd D:\项目代码\jixiwmes\java\base-cloud-module

# 1. 清理
mvn clean

# 2. 安装依赖
mvn install -DskipTests

# 3. 单独编译基础服务
mvn clean package -pl base-cloud-wms-basic -am -DskipTests

# 4. 查看编译结果
dir base-cloud-wms-basic\target\*.jar
```

---

## ⚠️ 注意事项

### 1. 数据库差异

**SQL Server → MySQL 语法差异**:

| SQL Server | MySQL | 说明 |
|-----------|-------|------|
| `GETDATE()` | `NOW()` | 当前时间 |
| `ISNULL(col, val)` | `IFNULL(col, val)` | 空值处理 |
| `TOP 10` | `LIMIT 10` | 限制行数 |
| `LEN(str)` | `LENGTH(str)` | 长度函数 |
| `SUBSTRING(str, start, len)` | `SUBSTRING(str, start, len)` | 子串 (相同) |

### 2. 实体类调整

**日期类型转换**:
```java
// SQL Server (Timestamp)
private final Timestamp createTime;

// MySQL (推荐)
private final LocalDateTime createTime;
```

**字段类型调整**:
```java
// SQL Server NVARCHAR
@Column(columnDefinition = "NVARCHAR(255)")
private final String name;

// MySQL VARCHAR
@Column(length = 255)
private final String name;
```

### 3. Mapper XML 调整

**分页查询**:
```xml
<!-- SQL Server -->
SELECT TOP 10 * FROM table_name

<!-- MySQL -->
SELECT * FROM table_name LIMIT 10
```

**模糊查询**:
```xml
<!-- SQL Server -->
AND name LIKE '%' + #{name} + '%'

<!-- MySQL -->
AND name LIKE CONCAT('%', #{name}, '%')
```

---

## 📊 迁移进度跟踪

### Phase 1: 基础数据服务

| 任务 | 状态 | 完成度 | 备注 |
|------|------|--------|------|
| Entity 复制 | ⬜ | 0% | - |
| Mapper 复制 | ⬜ | 0% | - |
| Service 复制 | ⬜ | 0% | - |
| Controller 复制 | ⬜ | 0% | - |
| VO 复制 | ⬜ | 0% | - |
| 包路径修改 | ⬜ | 0% | - |
| XML 迁移 | ⬜ | 0% | - |
| 编译验证 | ⬜ | 0% | - |
| 单元测试 | ⬜ | 0% | - |

### 总体进度

```
Phase 1: 基础数据服务    [          ] 0%
Phase 2: 入库服务        [          ] 0%
Phase 3: 出库服务        [          ] 0%
Phase 4: 库存服务        [          ] 0%
Phase 5: PDA 服务        [          ] 0%
Phase 6: 打印服务        [          ] 0%
Phase 7: AGV 服务        [          ] 0%
```

---

## 🎯 下一步行动

### 立即开始 Phase 1

我将执行以下步骤：

1. ✅ **复制基础数据代码**到 base-cloud-wms-basic
2. ✅ **批量修改包路径**
3. ✅ **调整依赖关系**
4. ✅ **编译验证**
5. ✅ **修复编译错误**

**预计耗时**: 30-60 分钟

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*最后更新：2026-03-29*
