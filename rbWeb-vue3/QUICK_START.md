# 快速开始指南

## 前置要求

- Node.js >= 18.0.0
- npm >= 9.0.0
- 推荐使用 VSCode + Volar 插件

## 安装步骤

### 1. 安装依赖

```bash
cd rbWeb-vue3
npm run pre
```

如果遇到依赖冲突，可以尝试：

```bash
npm install --legacy-peer-deps
```

### 2. 配置环境变量

编辑 `.env.development` 文件，配置正确的 API 地址：

```bash
VITE_API_BASE_URL=http://your-api-server:9999
```

### 3. 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000 查看应用。

## 常见问题解决

### 问题 1: 启动失败 - 端口被占用

**错误信息**: `Port 3000 is already in use`

**解决方案**:
```bash
# Windows
netstat -ano | findstr :3000
taskkill /PID <进程 PID> /F

# 或者修改 vite.config.js 中的端口号
server: {
  port: 3001  // 改为其他端口
}
```

### 问题 2: Sass 编译错误

**错误信息**: `Cannot find module 'sass'`

**解决方案**:
```bash
npm install -D sass@^1.69.0
```

### 问题 3: Less 变量未定义

**错误信息**: `Variable @primary-color is undefined`

**解决方案**:
检查 `public/color.less` 文件是否存在，或在 `vite.config.js` 中注释掉相关引用。

### 问题 4: Vue 组件导入错误

**错误信息**: `Failed to resolve import "vue"`

**解决方案**:
```bash
# 清理并重新安装依赖
rm -rf node_modules package-lock.json
npm install
```

### 问题 5: 路由守卫报错

**错误信息**: `next is not defined`

**原因**: Vue Router 4 中路由守卫的用法已变更

**解决方案**:
参考 `src/permission.js` 的实现，使用返回值模式替代 `next()`。

### 问题 6: Vuex store 初始化错误

**错误信息**: `store.getters is undefined`

**解决方案**:
确保 `src/store/index.js` 使用了 `createStore` 而非 `new Vuex.Store()`。

### 问题 7: Ant Design Vue 样式丢失

**错误信息**: 组件无样式

**解决方案**:
在 `main.js` 中确保导入了样式：
```javascript
import 'ant-design-vue/dist/reset.css'
```

### 问题 8: 热更新不工作

**解决方案**:
1. 检查是否有循环依赖
2. 重启开发服务器
3. 清除缓存：`rm -rf node_modules/.vite`

## 开发技巧

### 1. 使用 Composition API

```vue
<script setup>
import { ref, computed, onMounted } from 'vue'

const count = ref(0)
const doubleCount = computed(() => count.value * 2)

onMounted(() => {
  console.log('Component mounted')
})
</script>
```

### 2. 自动导入

项目已配置自动导入，可以直接使用：
- Vue API: `ref`, `computed`, `watch` 等
- Pinia API: `defineStore`, `storeToRefs` 等
- 组件：`src/components` 下的组件自动导入

### 3. TypeScript 支持

创建 `.ts` 或 `.tsx` 文件：

```typescript
// src/types/user.ts
export interface User {
  id: number
  name: string
  email: string
}
```

### 4. 使用新的响应式 API

```javascript
import { reactive, toRefs } from 'vue'

const state = reactive({
  loading: false,
  data: null
})

// 在模板中使用
return {
  ...toRefs(state)
}
```

## 构建优化

### 1. 分析打包体积

```bash
npm install -D rollup-plugin-visualizer
```

在 `vite.config.js` 中添加：
```javascript
import { visualizer } from 'rollup-plugin-visualizer'

export default defineConfig({
  plugins: [
    visualizer({ open: true })
  ]
})
```

### 2. CDN 外部化大依赖

对于大型依赖（如 Three.js），可以考虑使用 CDN：

```javascript
// vite.config.js
export default defineConfig({
  build: {
    rollupOptions: {
      external: ['three'],
      output: {
        globals: {
          three: 'THREE'
        }
      }
    }
  }
})
```

### 3. 图片资源优化

将静态图片放在 `public` 目录，或使用 Vite 的静态资源导入：

```javascript
import logoUrl from '@/assets/logo.png'
```

## 调试技巧

### 1. Vue DevTools

安装 [Vue DevTools](https://devtools.vuejs.org/) 浏览器扩展来调试 Vue 3 应用。

### 2. 性能面板

在 Chrome DevTools 中开启 Performance 面板监控性能。

### 3. 网络请求监控

使用 Network 面板监控 API 请求，确保代理配置正确。

## 下一步

完成基础设置后，继续以下迁移工作：

1. ✅ 已完成：基础环境搭建
2. ⏳ 进行中：核心代码重构
3. 📋 待进行：组件兼容性检查
4. 📋 待进行：功能测试
5. 📋 待进行：性能优化

详细清单请参考：[MIGRATION_CHECKLIST.md](./MIGRATION_CHECKLIST.md)

---

**最后更新**: 2026-03-26
