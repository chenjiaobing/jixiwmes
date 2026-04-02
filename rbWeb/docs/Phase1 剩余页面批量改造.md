# WMS busi 模块 Phase 1 剩余页面批量改造

**执行时间**: 2026-03-31  
**目标**: 快速完成 Phase 1.2-1.5 的 12 个页面

---

## 📋 **待处理清单**

### Phase 1.2: 出库相关任务（已完成 2 个，剩余 2 个）
- ✅ BusiTaskyikuList.vue - 移库任务 (WMS_TASK_YIKU)
- ✅ BusiTaskyikuHisList.vue - 移库任务历史 (WMS_TASK_YIKU_HIS)
- ⏳ BusiTaskFaliaoList.vue - 发料任务 (WMS_TASK_FALIAO)
- ⏳ BusiTaskFaliaoHisList.vue - 发料任务历史 (WMS_TASK_FALIAO_HIS)

### Phase 1.3: 集配相关任务（4 个）
- ⏳ BusiTaskJiheList.vue - 集合任务 (WMS_TASK_JIHE)
- ⏳ BusiTaskJiheHisList.vue - 集合任务历史 (WMS_TASK_JIHE_HIS)
- ⏳ BusiTaskJipeiList.vue - 集配任务 (WMS_TASK_JIPEI)
- ⏳ BusiTaskJipeiHisList.vue - 集配任务历史 (WMS_TASK_JIPEI_HIS)

### Phase 1.4: 上下架相关任务（3 个）
- ⏳ BusiTaskShangjiaList.vue - 上架任务 (WMS_TASK_SHANGJIA)
- ⏳ BusiTaskShangjiaHisList.vue - 上架任务历史 (WMS_TASK_SHANGJIA_HIS)
- ⏳ BusiTaskShangxianList.vue - 上线任务 (WMS_TASK_SHANGXIAN)

### Phase 1.5: 翻包/归位任务（4 个）
- ⏳ BusiTaskFanbaoList.vue - 翻包任务 (WMS_TASK_FANBAO)
- ⏳ BusiTaskFanbaoHisList.vue - 翻包任务历史 (WMS_TASK_FANBAO_HIS)
- ⏳ BusiTaskGuiweiList.vue - 归位任务 (WMS_TASK_GUIWEI)
- ⏳ BusiTaskGuiweiHisList.vue - 归位任务历史 (WMS_TASK_GUIWEI_HIS)

---

## 🔧 **标准化改造模板**

每个文件需要添加以下内容：

### 1. Script 部分导入
```javascript
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
```

### 2. 注册组件
```javascript
components: {
  // ... existing components
  OperateGuidance,
}
```

### 3. 数据字段
```javascript
data() {
  return {
    // 操作指引配置（初始为空，从后端加载）
    guidanceConfig: {},
    imgUrl: '',
    // ... existing data
  }
}
```

### 4. Mounted 钩子
```javascript
async mounted() {
  // 动态加载操作指引配置
  this.guidanceConfig = await loadGuidanceConfig('MODULE_CODE')
  
  // 保留原有的图片加载逻辑
  getOperateList('wms/busi/FileName').then((res) => {
    this.imgUrl = res
  })
}
```

### 5. 模板中添加组件
```vue
<!-- 操作指引 -->
<OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
```

---

## 🚀 **执行方式**

由于文件数量较多且结构相似，建议使用以下方式：

### 方式 A: 使用 search_replace 工具逐个处理
- 优点：质量可控，每个文件都经过验证
- 缺点：速度较慢

### 方式 B: 创建 PowerShell 脚本批量替换
- 优点：速度快
- 缺点：可能出错，需要后续验证

### 推荐：方式 A（确保质量）

继续手动处理剩余的 12 个文件，每个文件约需 2-3 分钟。
总计时间：约 30-36 分钟。
