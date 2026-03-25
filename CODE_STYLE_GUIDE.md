# 代码风格指南

本指南旨在统一 baseuniapp 和 rbWeb 两个项目的代码结构和命名约定，确保代码风格一致，提高代码可维护性和可读性。

## 1. 目录结构

### 1.1 项目根目录结构

#### baseuniapp (uni-app 项目)
```
baseuniapp/
├── api/             # API 接口定义
├── common/          # 通用工具和服务
│   ├── router/      # 路由配置
│   ├── service/     # 服务层
│   ├── util/        # 工具函数
├── components/      # 组件
├── locale/          # 国际化资源
├── pages/           # 页面
├── plugin/          # 插件
├── static/          # 静态资源
├── store/           # 状态管理
├── utils/           # 工具函数
├── uview-ui/        # UI 库
├── App.vue          # 应用入口
├── main.js          # 主文件
├── manifest.json    # 应用配置
├── package.json     # 项目配置
├── pages.json       # 页面配置
└── uni.scss         # 全局样式
```

#### rbWeb (Vue 3 + Vite 项目)
```
rbWeb/
├── public/          # 公共静态资源
├── src/             # 源代码
│   ├── api/         # API 接口定义
│   ├── assets/      # 资源文件
│   ├── components/  # 组件
│   ├── config/      # 配置
│   ├── mixins/      # 混入
│   ├── router/      # 路由配置
│   ├── store/       # 状态管理 (Pinia)
│   ├── stores/      # 状态管理 (新 Pinia 结构)
│   ├── styles/      # 样式
│   ├── types/       # TypeScript 类型定义
│   ├── utils/       # 工具函数
│   ├── views/       # 页面
│   ├── App.vue      # 应用入口
│   ├── main.js      # 主文件
│   └── permission.js # 权限控制
├── .env             # 环境变量
├── package.json     # 项目配置
├── tsconfig.json    # TypeScript 配置
└── vite.config.js   # Vite 配置
```

## 2. 命名约定

### 2.1 文件命名

#### 通用规则
- **组件文件**：使用 PascalCase（大驼峰）命名，如 `MyComponent.vue`
- **工具文件**：使用 camelCase（小驼峰）命名，如 `utils.js`
- **页面文件**：使用 kebab-case（短横线分隔）命名，如 `user-list.vue`
- **目录命名**：使用 kebab-case（短横线分隔）命名，如 `user-management`

#### 特例
- **uni-app 页面**：由于 uni-app 框架限制，页面文件可保持原有的命名方式
- **配置文件**：使用小写命名，如 `config.js`、`router.js`

### 2.2 变量命名

#### 通用规则
- **局部变量**：使用 camelCase（小驼峰），如 `userName`
- **常量**：使用 UPPER_SNAKE_CASE（大写蛇形），如 `MAX_LENGTH`
- **组件 props**：使用 camelCase（小驼峰），如 `userName`
- **计算属性**：使用 camelCase（小驼峰），如 `fullName`

### 2.3 函数命名

#### 通用规则
- **普通函数**：使用 camelCase（小驼峰），如 `getUserData()`
- **方法**：使用 camelCase（小驼峰），如 `submitForm()`
- **事件处理函数**：使用 `handle` 前缀，如 `handleClick()`
- **生命周期函数**：使用框架默认命名，如 `created()`、`mounted()`

### 2.4 组件命名

#### 通用规则
- **组件名称**：使用 PascalCase（大驼峰），如 `MyComponent`
- **组件标签**：在模板中使用 kebab-case（短横线分隔），如 `<my-component></my-component>`
- **组件文件名**：与组件名称保持一致，使用 PascalCase，如 `MyComponent.vue`

## 3. 代码风格

### 3.1 缩进和格式

- **缩进**：使用 2 个空格进行缩进
- **换行**：每行代码长度不超过 100 个字符
- **空格**：在操作符前后添加空格，如 `const a = b + c`
- **分号**：使用分号结尾
- **大括号**：使用 K&R 风格，即左大括号与语句在同一行

### 3.2 Vue 组件结构

#### 通用结构
```vue
<template>
  <!-- 模板内容 -->
</template>

<script>
// 导入语句

export default {
  name: 'ComponentName',
  props: {
    // props 定义
  },
  data() {
    return {
      // 数据
    }
  },
  computed: {
    // 计算属性
  },
  methods: {
    // 方法
  },
  mounted() {
    // 生命周期钩子
  }
}
</script>

<style scoped>
/* 样式 */
</style>
```

#### Vue 3 Composition API 结构
```vue
<template>
  <!-- 模板内容 -->
</template>

<script setup>
// 导入语句
import { ref, computed, onMounted } from 'vue'

// 响应式数据
const count = ref(0)

// 计算属性
const doubleCount = computed(() => count.value * 2)

// 方法
const increment = () => {
  count.value++
}

// 生命周期钩子
onMounted(() => {
  console.log('Component mounted')
})
</script>

<style scoped>
/* 样式 */
</style>
```

### 3.3 注释

#### 通用规则
- **单行注释**：使用 `//` 进行注释
- **多行注释**：使用 `/* */` 进行注释
- **函数注释**：使用 JSDoc 格式进行注释
- **组件注释**：在组件顶部添加组件功能说明

## 4. 框架特定最佳实践

### 4.1 uni-app 最佳实践

1. **页面生命周期**：使用 uni-app 提供的页面生命周期函数，如 `onLoad`、`onShow`
2. **API 调用**：使用 uni-app 提供的 API，如 `uni.request`、`uni.navigateTo`
3. **组件使用**：优先使用 uView UI 组件库的组件
4. **样式**：使用 uni.scss 中定义的变量和混合器
5. **跨端兼容**：使用条件编译处理不同平台的差异

### 4.2 Vue 3 + Vite 最佳实践

1. **状态管理**：使用 Pinia 进行状态管理
2. **路由**：使用 Vue Router 4 进行路由管理
3. **组件库**：使用 Ant Design Vue 组件库
4. **构建工具**：使用 Vite 进行构建和开发
5. **TypeScript**：使用 TypeScript 进行类型检查
6. **代码规范**：使用 ESLint 和 Prettier 进行代码规范检查

## 5. 代码审查标准

1. **命名规范**：检查变量、函数、组件的命名是否符合约定
2. **代码结构**：检查代码结构是否清晰，逻辑是否合理
3. **代码质量**：检查是否存在冗余代码、死代码、性能问题
4. **注释**：检查是否有必要的注释，注释是否清晰准确
5. **安全性**：检查是否存在安全隐患，如 XSS、CSRF 等

## 6. 工具配置

### 6.1 ESLint 配置

两个项目都应使用 ESLint 进行代码规范检查，配置如下：

```javascript
// .eslintrc.js
module.exports = {
  root: true,
  env: {
    node: true
  },
  extends: [
    'plugin:vue/strongly-recommended',
    '@vue/standard'
  ],
  rules: {
    'generator-star-spacing': 'off',
    'no-mixed-operators': 0,
    'vue/max-attributes-per-line': [
      2,
      {
        singleline: 5,
        multiline: 1
      }
    ],
    'vue/attribute-hyphenation': 0,
    'vue/html-self-closing': 0,
    'vue/component-name-in-template-casing': 0,
    'vue/html-closing-bracket-spacing': 0,
    'vue/singleline-html-element-content-newline': 0,
    'vue/no-unused-components': 0,
    'vue/multiline-html-element-content-newline': 0,
    'vue/no-use-v-if-with-v-for': 0,
    'vue/html-closing-bracket-newline': 0,
    'vue/no-parsing-error': 0,
    'no-tabs': 0,
    'indent': [
      'off',
      2
    ],
    'no-console': 0,
    'space-before-function-paren': 0
  }
}
```

### 6.2 Prettier 配置

两个项目都应使用 Prettier 进行代码格式化，配置如下：

```javascript
// .prettierrc
{
  "semi": true,
  "singleQuote": true,
  "trailingComma": "es5",
  "printWidth": 100,
  "tabWidth": 2,
  "useTabs": false
}
```

## 7. 总结

本指南旨在为 baseuniapp 和 rbWeb 两个项目提供统一的代码风格标准，确保代码的一致性和可维护性。所有开发人员都应遵循本指南的约定，以提高代码质量和开发效率。

随着项目的发展和技术的演进，本指南也会不断更新和完善。