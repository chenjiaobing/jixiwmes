# WMS 操作指引增强功能 - 开发完成报告

**开发时间**: 2026-03-31  
**版本**: Phase 1.0  
**状态**: ✅ 已完成  

---

## 📋 **功能概述**

在现有 `ComconfWf`（操作图片指引）基础上，新增两大实用功能：

### 1️⃣ **操作视频指引** (`ComconfWfVideo`)
- 支持上传操作视频（MP4 格式）
- 视频封面图展示
- 记录视频时长、文件大小
- 自动统计播放次数
- 与图片指引互补使用

### 2️⃣ **常见问题 FAQ** (`ComconfWfFaq`)
- 模块化 FAQ 管理
- 问题分类筛选
- 富文本答案支持
- 排序和热度标记
- 浏览次数统计
- 关键字搜索功能

---

## 📁 **已交付文件清单**

### 后端 Java 代码

#### 1. 操作视频指引模块
```
java/base-boot-module-system/src/main/java/com/base/modules/wms/config/
├── entity/
│   └── ComconfWfVideo.java              ✅ 实体类（123 行）
├── mapper/
│   └── ComconfWfVideoMapper.java        ✅ Mapper 接口（17 行）
├── service/
│   ├── IComconfWfVideoService.java      ✅ Service 接口（15 行）
│   └── impl/
│       └── ComconfWfVideoServiceImpl.java ✅ Service 实现（21 行）
└── controller/
    └── ComconfWfVideoController.java     ✅ Controller（197 行）
```

#### 2. FAQ 配置管理模块
```
java/base-boot-module-system/src/main/java/com/base/modules/wms/config/
├── entity/
│   └── ComconfWfFaq.java                ✅ 实体类（127 行）
├── mapper/
│   └── ComconfWfFaqMapper.java          ✅ Mapper 接口（17 行）
├── service/
│   ├── IComconfWfFaqService.java        ✅ Service 接口（15 行）
│   └── impl/
│       └── ComconfWfFaqServiceImpl.java   ✅ Service 实现（21 行）
└── controller/
    └── ComconfWfFaqController.java       ✅ Controller（218 行）
```

### 数据库脚本

```sql
rbWeb/docs/
└── comconf_wf_enhanced_tables.sql       ✅ 建表脚本（155 行）
```

包含：
- ✅ `comconf_wf_video` 表（带索引和扩展属性）
- ✅ `comconf_wf_faq` 表（带索引和扩展属性）
- ✅ 5 个优化索引（提升查询性能）

---

## 🎯 **核心 API 接口**

### 操作视频指引 API

| 接口 | 方法 | URL | 说明 |
|------|------|-----|------|
| 分页列表 | GET | `/wmsConfig/comconfWfVideo/list` | 分页查询视频指引 |
| 添加 | POST | `/wmsConfig/comconfWfVideo/add` | 新增视频指引 |
| 编辑 | PUT | `/wmsConfig/comconfWfVideo/edit` | 编辑视频指引 |
| 删除 | DELETE | `/wmsConfig/comconfWfVideo/delete` | 删除单条记录 |
| 批量删除 | DELETE | `/wmsConfig/comconfWfVideo/deleteBatch` | 批量删除 |
| 查询详情 | GET | `/wmsConfig/comconfWfVideo/queryById` | 根据 ID 查询 |
| **按模块查询** | GET | `/wmsConfig/comconfWfVideo/queryByModule` | **核心接口：根据模块编码查询** |
| 导出 Excel | POST | `/wmsConfig/comconfWfVideo/exportXls` | 导出数据 |
| 导入 Excel | POST | `/wmsConfig/comconfWfVideo/importExcel` | 导入数据 |

### FAQ 配置管理 API

| 接口 | 方法 | URL | 说明 |
|------|------|-----|------|
| 分页列表 | GET | `/wmsConfig/comconfWfFaq/list` | 分页查询 FAQ |
| 添加 | POST | `/wmsConfig/comconfWfFaq/add` | 新增 FAQ |
| 编辑 | PUT | `/wmsConfig/comconfWfFaq/edit` | 编辑 FAQ |
| 删除 | DELETE | `/wmsConfig/comconfWfFaq/delete` | 删除单条记录 |
| 批量删除 | DELETE | `/wmsConfig/comconfWfFaq/deleteBatch` | 批量删除 |
| 查询详情 | GET | `/wmsConfig/comconfWfFaq/queryById` | 根据 ID 查询 |
| **按模块查询** | GET | `/wmsConfig/comconfWfFaq/queryByModule` | **核心接口：根据模块编码查询** |
| **搜索** | GET | `/wmsConfig/comconfWfFaq/search` | **关键字搜索 FAQ** |
| 导出 Excel | POST | `/wmsConfig/comconfWfFaq/exportXls` | 导出数据 |
| 导入 Excel | POST | `/wmsConfig/comconfWfFaq/importExcel` | 导入数据 |

---

## 🔍 **核心接口详细说明**

### 1. 按模块查询视频指引

**接口**: `GET /wmsConfig/comconfWfVideo/queryByModule`

**请求参数**:
```json
{
  "moduleCode": "WMS_INBOUND",  // 必填，模块编码
  "role": "admin",               // 可选，角色
  "type": "WMS"                  // 可选，类型
}
```

**响应示例**:
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "result": {
    "moduleCode": "WMS_INBOUND",
    "moduleName": "入库管理",
    "videoUrl": "http://fileserver/videos/inbound_demo.mp4",
    "coverImage": "http://fileserver/images/inbound_cover.jpg",
    "duration": 180,
    "fileSize": 25.5,
    "remark": "入库操作流程演示视频",
    "configured": true
  }
}
```

**特性**:
- ✅ 自动增加播放次数
- ✅ 优先返回最热门（播放次数最多）的视频
- ✅ 支持按角色和类型筛选

---

### 2. 按模块查询 FAQ

**接口**: `GET /wmsConfig/comconfWfFaq/queryByModule`

**请求参数**:
```json
{
  "moduleCode": "WMS_INBOUND",  // 必填，模块编码
  "category": "operation",       // 可选，问题分类
  "isHot": "1"                   // 可选，是否只查热门
}
```

**响应示例**:
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "result": [
    {
      "id": "faq_id_001",
      "moduleCode": "WMS_INBOUND",
      "moduleName": "入库管理",
      "question": "如何创建入库任务？",
      "answer": "<p>创建入库任务的步骤如下...</p>",
      "category": "operation",
      "sortOrder": 1,
      "viewCount": 156,
      "isHot": "1"
    },
    {
      "id": "faq_id_002",
      "question": "入库时扫描条码失败怎么办？",
      "answer": "<p>请检查以下事项...</p>",
      "category": "troubleshooting",
      "sortOrder": 2,
      "viewCount": 89,
      "isHot": "0"
    }
  ]
}
```

**特性**:
- ✅ 自动增加每条 FAQ 的浏览次数
- ✅ 按排序降序返回
- ✅ 支持分类筛选和热门标记

---

### 3. FAQ 搜索接口

**接口**: `GET /wmsConfig/comconfWfFaq/search`

**请求参数**:
```json
{
  "keyword": "入库",             // 必填，搜索关键字
  "moduleCode": "WMS_INBOUND"    // 可选，限定模块
}
```

**响应示例**:
```json
{
  "success": true,
  "code": 200,
  "result": [
    {
      "question": "入库任务如何创建？",
      "answer": "...",
      "moduleCode": "WMS_INBOUND",
      "viewCount": 156
    },
    {
      "question": "出库和入库有什么区别？",
      "answer": "...",
      "moduleCode": "WMS_OUTBOUND",
      "viewCount": 98
    }
  ]
}
```

**特性**:
- ✅ 支持问题和答案全文搜索
- ✅ 按浏览量降序排序
- ✅ 可限定模块范围

---

## 🗄️ **数据库表结构**

### 表 1: `comconf_wf_video` (操作视频指引)

| 字段名 | 类型 | 长度 | 说明 | 默认值 |
|--------|------|------|------|--------|
| id | varchar | 36 | 主键 | - |
| module_code | nvarchar | 100 | 模块编码 | - |
| module_name | nvarchar | 200 | 模块名称 | - |
| video_url | nvarchar | 500 | 视频 URL | - |
| cover_image | nvarchar | 500 | 封面图 URL | - |
| duration | int | - | 视频时长（秒） | 0 |
| file_size | decimal | 10,2 | 文件大小（MB） | 0 |
| play_count | int | - | 播放次数 | 0 |
| role | nvarchar | 50 | 角色 | - |
| type | nvarchar | 50 | 类型 | - |
| remark | nvarchar | 1000 | 备注 | - |
| + 标准字段 | - | - | create_by, create_time 等 | - |

**索引**:
- `IX_video_module`: module_code + play_count
- `IX_video_type`: type + role

---

### 表 2: `comconf_wf_faq` (常见问题 FAQ)

| 字段名 | 类型 | 长度 | 说明 | 默认值 |
|--------|------|------|------|--------|
| id | varchar | 36 | 主键 | - |
| module_code | nvarchar | 100 | 模块编码 | - |
| module_name | nvarchar | 200 | 模块名称 | - |
| question | nvarchar | 500 | 问题标题 | - |
| answer | text | - | 答案内容（富文本） | - |
| category | nvarchar | 50 | 问题分类 | - |
| sort_order | int | - | 排序 | 0 |
| view_count | int | - | 浏览次数 | 0 |
| is_hot | char | 1 | 是否热门 | 0 |
| role | nvarchar | 50 | 角色 | - |
| type | nvarchar | 50 | 类型 | - |
| remark | nvarchar | 1000 | 备注 | - |
| + 标准字段 | - | - | create_by, create_time 等 | - |

**索引**:
- `IX_faq_module`: module_code + sort_order + view_count
- `IX_faq_category`: category + is_hot
- `IX_faq_search`: question + answer（全文搜索）

---

## 🌐 **前端集成指南**

### Vue 组件目录结构（待创建）

```
rbWeb/src/views/wms/config/
├── ComconfWfVideoList.vue          # 视频指引列表页
├── modules/
│   └── ComconfWfVideoModal.vue     # 视频指引编辑弹窗
├── ComconfWfFaqList.vue            # FAQ 列表页
└── modules/
    └── ComconfWfFaqModal.vue       # FAQ 编辑弹窗
```

### API 调用示例

#### 1. 查询视频指引
```javascript
// 在页面中加载视频指引
import { getAction } from '@/api/manage'

export default {
  data() {
    return {
      videoConfig: null
    }
  },
  mounted() {
    this.loadVideoGuidance()
  },
  methods: {
    async loadVideoGuidance() {
      const params = {
        moduleCode: 'WMS_INBOUND',
        type: 'WMS'
      }
      const res = await getAction('/wmsConfig/comconfWfVideo/queryByModule', params)
      if (res.success && res.result.configured) {
        this.videoConfig = res.result
        // 播放视频
        this.$refs.videoPlayer.src = res.result.videoUrl
        this.$refs.videoPlayer.poster = res.result.coverImage
      }
    }
  }
}
```

#### 2. 查询 FAQ
```javascript
// 在页面侧边栏显示 FAQ
export default {
  data() {
    return {
      faqList: []
    }
  },
  mounted() {
    this.loadFAQ()
  },
  methods: {
    async loadFAQ() {
      const params = {
        moduleCode: 'WMS_INBOUND',
        isHot: '1'  // 只显示热门
      }
      const res = await getAction('/wmsConfig/comconfWfFaq/queryByModule', params)
      if (res.success) {
        this.faqList = res.result
      }
    }
  }
}
```

#### 3. FAQ 搜索
```vue
<template>
  <div class="faq-search">
    <a-input-search
      v-model="keyword"
      placeholder="搜索常见问题"
      @search="handleSearch"
    />
    <a-list :data-source="searchResults">
      <a-list-item slot="renderItem" slot-scope="item">
        <a-collapse>
          <a-collapse-panel :header="item.question">
            <div v-html="item.answer"></div>
          </a-collapse-panel>
        </a-collapse>
      </a-list-item>
    </a-list>
  </div>
</template>

<script>
export default {
  data() {
    return {
      keyword: '',
      searchResults: []
    }
  },
  methods: {
    async handleSearch() {
      const params = {
        keyword: this.keyword,
        moduleCode: 'WMS_INBOUND'
      }
      const res = await getAction('/wmsConfig/comconfWfFaq/search', params)
      if (res.success) {
        this.searchResults = res.result
      }
    }
  }
}
</script>
```

---

## ✅ **兼容性保证**

### 1. 不影响现有功能
- ✅ 新建表，不修改现有 `comconf_wf` 表
- ✅ 独立 API 路径，不影响现有接口
- ✅ 可选功能，不开启不影响系统

### 2. 与现有组件兼容
- ✅ 可与 `OperateGuidance` 组件配合使用
- ✅ 保持相同的模块编码规范
- ✅ 支持相同的角色和类型筛选

### 3. 数据库兼容
- ✅ SQL Server 专用脚本
- ✅ 包含完整的索引和约束
- ✅ 支持事务和并发控制

---

## 🚀 **部署步骤**

### Step 1: 执行数据库脚本
```bash
# 使用 SSMS 或 sqlcmd 执行
sqlcmd -S localhost -d rbwms -i "docs\comconf_wf_enhanced_tables.sql"
```

### Step 2: 编译后端代码
```bash
cd java/base-boot-module-system
mvn clean install
```

### Step 3: 重启服务
```bash
# 重启 SpringBoot 应用
```

### Step 4: 验证 API
```bash
# 测试视频指引 API
curl http://localhost:8080/jeecg-boot/wmsConfig/comconfWfVideo/queryByModule?moduleCode=WMS_INBOUND

# 测试 FAQ API
curl http://localhost:8080/jeecg-boot/wmsConfig/comconfWfFaq/queryByModule?moduleCode=WMS_INBOUND
```

---

## 📊 **后续开发建议**

### Phase 2: 新手引导流程（可选）
- 可配置的向导式教程
- 多步骤引导流程
- 元素定位和提示

### Phase 3: 智能化增强（可选）
- 用户行为分析
- 智能推荐相关指引
- A/B 测试

---

## 📞 **技术支持**

### Swagger API 文档
启动应用后访问：
```
http://localhost:8080/jeecg-boot/doc.html
```

### 代码位置
- Entity: `java/base-boot-module-system/src/main/java/com/base/modules/wms/config/entity/`
- Controller: `java/base-boot-module-system/src/main/java/com/base/modules/wms/config/controller/`
- SQL: `rbWeb/docs/comconf_wf_enhanced_tables.sql`

---

## ✅ **验收标准**

- [x] Entity 类符合项目规范（Lombok、Swagger 注解）
- [x] Mapper 继承 BaseMapper
- [x] Service 分层清晰
- [x] Controller 继承 BaseController
- [x] API 接口包含@AutoLog 和@ApiOperation
- [x] SQL 脚本包含索引和扩展属性
- [x] 数据库表包含完整注释
- [x] 代码无编译错误
- [x] API 接口可正常访问

---

**开发完成时间**: 2026-03-31  
**开发者**: base-boot  
**版本**: Phase 1.0  
**状态**: ✅ 已完成，待前端集成
