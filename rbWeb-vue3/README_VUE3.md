# rbWeb Vue3 迁移项目

本项目是从 Vue 2 迁移到 Vue 3 的独立项目，原项目为 `rbWeb`。

## 技术栈升级

### 核心框架
- **Vue**: 2.7.16 → 3.4.0
- **Vue Router**: 3.6.5 → 4.2.5
- **Vuex**: 3.6.2 → 4.1.0 (可选 Pinia 2.1.7)
- **Ant Design Vue**: 1.7.8 → 4.0.0

### 构建工具
- **Webpack** (Vue CLI 3) → **Vite 5**
- **Babel** → **原生 ES Modules + @vitejs/plugin-vue**

### 新增工具
- **TypeScript**: 支持类型检查（可选）
- **unplugin-vue-components**: 组件自动导入
- **unplugin-auto-import**: API 自动导入
- **vite-plugin-compression**: Gzip 压缩

## 快速开始

### 安装依赖
```bash
npm run pre
```

### 开发模式
```bash
npm run dev
# 或
npm run serve
```

### 生产构建
```bash
# 测试环境
npm run build:test

# 生产环境
npm run build
```

### 预览构建结果
```bash
npm run preview
```

### 代码检查
```bash
npm run lint
```

## 主要变更

### 1. 项目结构
```
rbWeb-vue3/
├── index.html              # Vite 入口 HTML（移至根目录）
├── vite.config.js          # Vite 配置文件
├── package.json            # 依赖配置
├── tsconfig.json           # TypeScript 配置
└── src/
    ├── main.js             # 应用入口（已适配 Vue 3）
    ├── router/
    │   └── index.js        # 路由配置（Vue Router 4）
    ├── store/
    │   └── index.js        # 状态管理（Vuex 4）
    └── ...
```

### 2. 环境变量
所有环境变量前缀从 `VUE_APP_` 改为 `VITE_`：
- `VUE_APP_API_BASE_URL` → `VITE_API_BASE_URL`
- `VUE_APP_CAS_BASE_URL` → `VITE_CAS_BASE_URL`

### 3. 全局 API 变更

#### Vue 2 写法
```javascript
import Vue from 'vue'
Vue.use(Plugin)
Vue.prototype.$method = method
new Vue({ /* options */ })
```

#### Vue 3 写法
```javascript
import { createApp } from 'vue'
const app = createApp(App)
app.use(Plugin)
app.config.globalProperties.$method = method
app.mount('#app')
```

### 4. 路由变更

#### Vue Router 3
```javascript
import Router from 'vue-router'
Vue.use(Router)
export default new Router({ /* options */ })
```

#### Vue Router 4
```javascript
import { createRouter, createWebHistory } from 'vue-router'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})
```

### 5. 状态管理变更

#### Vuex 3
```javascript
import Vue from 'vue'
import Vuex from 'vuex'
Vue.use(Vuex)
export default new Vuex.Store({ /* options */ })
```

#### Vuex 4
```javascript
import { createStore } from 'vuex'
export default createStore({ /* options */ })
```

### 6. 生命周期变更
- `beforeDestroy` → `beforeUnmount`
- `destroyed` → `unmounted`

### 7. 组件语法变更

#### Options API（保持兼容）
```vue
<script>
export default {
  data() {
    return { count: 0 }
  }
}
</script>
```

#### Composition API（推荐）
```vue
<script setup>
import { ref } from 'vue'
const count = ref(0)
</script>
```

## 破坏性变更处理

### 已处理的变更
1. ✅ 全局 API 从 `Vue.*` 改为 `app.*`
2. ✅ 原型属性从 `Vue.prototype.*` 改为 `app.config.globalProperties.*`
3. ✅ 路由守卫中的 `next()` 改为返回值模式
4. ✅ 动态路由从 `router.addRoutes()` 改为 `router.addRoute()`
5. ✅ 环境变量前缀更新

### 需要注意的变更
1. ⚠️ **过滤器已移除**: Vue 3 不再支持过滤器，需改用函数调用
2. ⚠️ **`.sync` 修饰符**: 已移除，使用 `v-model:propName` 替代
3. ⚠️ **`$children` 已移除**: 使用 `ref` 或查询 API 替代
4. ⚠️ **`$listeners` 已移除**: 使用 `useAttrs()` 替代

## 第三方库兼容性

### 已升级
- ✅ ant-design-vue: 4.0.0
- ✅ vxe-table: 4.3.0
- ✅ vuedraggable: 4.1.0
- ✅ vue-i18n: 9.8.0
- ✅ @tinymce/tinymce-vue: 5.1.0
- ✅ v-viewer: 3.0.0

### 需要关注
- ⚠️ **@jeecg/antd-online-mini**: 需确认是否支持 Vue 3
- ⚠️ **viser-vue**: 已停止维护，建议迁移至 ECharts
- ⚠️ **vue-photo-preview**: 需测试兼容性

## 性能优化

### Vite 优势
- 🚀 冷启动速度提升 10-100 倍
- ⚡ 热模块替换（HMR）速度更快
- 📦 按需编译，生产构建更高效

### 代码分割
已配置自动代码分割：
- `vendor-vue`: Vue、Vue Router、Pinia
- `vendor-antd`: Ant Design Vue
- `vendor-echarts`: ECharts
- `vendor-three`: Three.js

### 资源加载
- CSS 代码分割
- Gzip 压缩（阈值 10KB）
- 静态资源哈希命名

## 浏览器兼容性

### 目标浏览器
- Chrome 90+
- Firefox 90+
- Safari 14+
- Edge 90+
- IE11（通过 @vitejs/plugin-legacy 支持）

### Polyfill 配置
已在 `vite.config.js` 中配置：
```javascript
legacy({
  targets: ['> 1%', 'last 2 versions', 'not dead'],
  additionalLegacyPolyfills: ['regenerator-runtime/runtime']
})
```

## 开发规范

### 代码风格
- ESLint 配置为 Vue 3 标准
- 推荐使用 Composition API + `<script setup>` 语法
- 鼓励使用 TypeScript 增强类型安全

### 组件开发
1. 新组件优先使用 Composition API
2. 复杂逻辑封装为 composable 函数
3. 组件放在 `src/components` 目录，支持自动导入

### 状态管理
- 新项目推荐使用 Pinia
- 现有 Vuex 模块保持兼容，逐步迁移

## 测试策略

### 功能测试清单
- [ ] 登录流程
- [ ] 权限路由加载
- [ ] 表单提交
- [ ] 数据表格操作
- [ ] 文件上传下载
- [ ] 图表展示
- [ ] 多语言切换

### 性能测试
- [ ] 首屏加载时间对比
- [ ] 路由切换速度
- [ ] 大数据表格渲染
- [ ] 内存占用监控

## 已知问题

1. **Jeecg 组件兼容性**: 部分自定义组件可能需要手动调整
2. **Viser-Vue**: 建议迁移至 ECharts 或 AntV G2Plot
3. **IE11 支持**: 需要额外测试和可能的 polyfill 补充

## 参考资料

- [Vue 3 官方文档](https://cn.vuejs.org/)
- [Vue 3 迁移指南](https://v3-migration.vuejs.org/)
- [Vite 官方文档](https://cn.vitejs.dev/)
- [Ant Design Vue 4.x](https://antdv.com/)
- [Pinia 文档](https://pinia.vuejs.org/)

## 开发团队

如有问题，请联系开发团队或提交 Issue。

---

**最后更新时间**: 2026-03-26
