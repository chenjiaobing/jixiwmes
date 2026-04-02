# Vue 3 迁移检查清单

## 第一阶段：基础设置 ✅

- [x] 创建独立项目目录 `rbWeb-vue3`
- [x] 复制源代码并清理 node_modules
- [x] 更新 package.json 依赖
- [x] 创建 Vite 配置文件
- [x] 更新环境变量前缀（VUE_APP_ → VITE_）
- [x] 创建 TypeScript 配置文件
- [x] 更新 index.html 为 Vite 格式
- [x] 更新 .gitignore

## 第二阶段：核心代码重构 ✅

### 入口文件 (main.js)
- [x] 将 `import Vue from 'vue'` 改为 `import { createApp } from 'vue'`
- [x] 将 `new Vue()` 改为 `createApp(App)`
- [x] 将 `Vue.use()` 改为 `app.use()`
- [x] 将 `Vue.prototype.*` 改为 `app.config.globalProperties.*`
- [x] 移除 `Vue.config.productionTip = false`
- [x] 更新插件使用方式
- [x] 调整 mounted 初始化逻辑

### 路由 (router/index.js)
- [x] 导入方式从默认导出改为命名导出
- [x] 使用 `createRouter` 替代 `new Router()`
- [x] 使用 `createWebHistory` 替代 `mode: 'history'`
- [x] 更新 `scrollBehavior` API

### 状态管理 (store/index.js)
- [x] 导入方式从 `import Vuex from 'vuex'` 改为 `import { createStore } from 'vuex'`
- [x] 使用 `createStore` 替代 `new Vuex.Store()`
- [x] 移除不必要的空 state、mutations、actions

### 路由守卫 (permission.js)
- [x] 移除 `import Vue from 'vue'`
- [x] 将 `beforeEach((to, from, next) => {})` 改为 `beforeEach(async (to, from) => {})`
- [x] 将 `next()` 调用改为返回值模式
- [x] 将 `router.addRoutes()` 改为 `router.addRoute()`
- [x] 更新 Storage 访问方式

## 第三阶段：组件兼容性检查 ⏳

### 需要手动检查的组件

#### 高优先级（复杂业务组件）
- [ ] src/views 下的所有页面组件
- [ ] src/components/jeecg/JEditableTable.vue
- [ ] src/components/jeecg/JVxeTable/*
- [ ] src/components/ETable/ETable.vue

#### 中优先级（通用组件）
- [ ] src/components/jeecg 下其他组件
- [ ] src/components/dict 组件
- [ ] src/components/print 组件

#### 低优先级（简单展示组件）
- [ ] 其他纯展示组件可暂时保持 Options API

### 组件检查要点

#### 1. 生命周期钩子
- [ ] `beforeDestroy` → `beforeUnmount`
- [ ] `destroyed` → `unmounted`

#### 2. Props 验证
- [ ] `type: Object` 是否需要改为 `type: [Object, Array]`
- [ ] `default: () => {}` 是否正确

#### 3. 事件处理
- [ ] 是否使用了 `$on`, `$off`, `$once`（需移除或安装 mitt）
- [ ] `$emit` 是否有返回值依赖

#### 4. 插槽语法
- [ ] `slot="name"` → `v-slot:name` 或 `#name`
- [ ] 作用域插槽是否正确

#### 5. Refs 访问
- [ ] `this.$refs.xxx` → 考虑使用 `ref()` 或 `useTemplateRef()`

#### 6. 监听器
- [ ] `$listeners` → 使用 `useAttrs()` 替代

#### 7. 子组件访问
- [ ] `$children` → 使用 `ref` 或查询 API

#### 8. 过滤器
- [ ] 模板中的 `{{ value | filter }}` → 改为函数调用
- [ ] 全局过滤器 → 改为全局函数

## 第四阶段：第三方库验证 ⏳

### 已确认兼容
- [x] ant-design-vue@4.0.0
- [x] vxe-table@4.3.0
- [x] vuedraggable@4.1.0
- [x] vue-i18n@9.8.0
- [x] echarts@5.4.1
- [x] dayjs@1.11.7
- [x] axios@0.26.1

### 需要测试
- [ ] @jeecg/antd-online-mini - 表单组件
- [ ] viser-vue - 图表库（建议替换）
- [ ] vue-photo-preview - 图片预览
- [ ] vue-pdf - PDF 查看
- [ ] vue-cropper - 图片裁剪
- [ ] vue-area-linkage - 省市区联动

### 可能需要替换
- [ ] viser-vue → ECharts / AntV G2Plot
- [ ] element-ui（如果使用）→ element-plus

## 第五阶段：功能测试 ⏳

### 核心流程测试
- [ ] 登录/登出
- [ ] 权限路由动态加载
- [ ] 菜单导航
- [ ] 面包屑导航
- [ ] 标签页导航

### 表单功能测试
- [ ] JEditableTable 编辑表格
- [ ] JFormContainer 表单容器
- [ ] JInput 输入框
- [ ] JSelectMultiple 多选
- [ ] JDate 日期选择
- [ ] JUpload 文件上传

### 数据展示测试
- [ ] ETable 表格
- [ ] JVxeTable 表格
- [ ] JTreeTable 树形表格
- [ ] JPopup 弹窗
- [ ] JModal 模态框

### 图表功能测试
- [ ] ECharts 图表展示
- [ ] Viser-Vue 图表（如有问题需标记）

### 工具功能测试
- [ ] 打印功能（vue-print-nb-jeecg）
- [ ] 图片预览（v-viewer）
- [ ] 二维码生成（vue-qr）
- [ ] 条形码生成（jsbarcode）
- [ ] 富文本编辑器（tinymce）
- [ ] Markdown 编辑器

### 国际化测试
- [ ] 中文语言切换
- [ ] 英文语言切换
- [ ] 字典翻译

## 第六阶段：性能测试 ⏳

### 构建性能
- [ ] 开发服务器启动时间 < 5 秒
- [ ] 热更新响应时间 < 1 秒
- [ ] 生产构建时间记录
- [ ] 构建产物大小分析

### 运行性能
- [ ] 首屏加载时间 < 3 秒
- [ ] 路由切换流畅无卡顿
- [ ] 大数据表格渲染性能
- [ ] 内存占用监控
- [ ] CPU 占用监控

### Lighthouse 评分
- [ ] Performance > 90
- [ ] Accessibility > 90
- [ ] Best Practices > 90
- [ ] SEO > 90

## 第七阶段：浏览器兼容性测试 ⏳

### 桌面浏览器
- [ ] Chrome 90+
- [ ] Firefox 90+
- [ ] Safari 14+
- [ ] Edge 90+
- [ ] IE11（如需支持）

### 移动端（可选）
- [ ] iOS Safari 14+
- [ ] Android Chrome 90+

## 第八阶段：代码质量 ⏳

### ESLint 检查
- [ ] 运行 `npm run lint` 无错误
- [ ] 警告在可接受范围内

### TypeScript 检查（如启用）
- [ ] 无类型错误
- [ ] 关键模块有类型定义

### 代码审查
- [ ] 关键组件代码审查
- [ ] 性能瓶颈排查
- [ ] 安全隐患排查

## 第九阶段：文档更新 ⏳

- [x] README_VUE3.md - 项目说明文档
- [ ] 迁移指南文档
- [ ] 已知问题列表
- [ ] 性能对比报告
- [ ] 开发规范文档

## 第十阶段：部署准备 ⏳

### 环境配置
- [ ] 开发环境配置正确
- [ ] 测试环境配置正确
- [ ] 生产环境配置正确

### 构建验证
- [ ] 开发环境构建成功
- [ ] 测试环境构建成功
- [ ] 生产环境构建成功
- [ ] 构建产物验证无误

### 部署测试
- [ ] 本地预览测试
- [ ] 测试环境部署
- [ ] 生产环境预发布

## 回滚方案

如果迁移过程中遇到无法解决的问题，需要准备回滚方案：

1. **Git 分支管理**
   - 保留原 rbWeb 项目的完整备份
   - 使用独立的 git 分支管理 vue3 迁移

2. **并行运行**
   - 两个项目可以同时存在
   - 通过不同端口区分（rbWeb: 3001, rbWeb-vue3: 3000）

3. **逐步迁移**
   - 优先迁移核心功能
   - 非核心功能可以延后
   - 遇到问题及时回退

## 里程碑

- [ ] **Phase 1**: 基础设置完成（✅ 已完成）
- [ ] **Phase 2**: 核心代码重构完成（⏳ 进行中）
- [ ] **Phase 3**: 组件兼容性检查完成
- [ ] **Phase 4**: 第三方库验证完成
- [ ] **Phase 5**: 功能测试通过
- [ ] **Phase 6**: 性能测试达标
- [ ] **Phase 7**: 浏览器兼容性测试通过
- [ ] **Phase 8**: 代码质量检查通过
- [ ] **Phase 9**: 文档完善
- [ ] **Phase 10**: 成功部署上线

---

**最后更新**: 2026-03-26
