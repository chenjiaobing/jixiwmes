// 包装 @jeecg/antd-online-mini 插件以兼容 Vue 3

// 立即创建全局 Vue 模拟对象
if (!window.Vue) {
  window.Vue = {
    use: function(plugin) {
      // 空实现，因为插件会在 app.use() 中注册
    },
    component: function(name, component) {
      // 空实现
    },
    directive: function(name, directive) {
      // 空实现
    },
    filter: function(name, filter) {
      // 空实现
    }
  }
}

// 同步导入插件样式
import '@jeecg/antd-online-mini/dist/OnlineForm.css'

// 异步导入插件
import('@jeecg/antd-online-mini').then(() => {
  console.log('@jeecg/antd-online-mini 插件加载成功')
}).catch((error) => {
  console.error('@jeecg/antd-online-mini 插件加载失败:', error)
})

// 导出插件的组件
export default {
  get OnlCgformHeadList() {
    return window.OnlCgformHeadList || (() => {})
  },
  get OnlCgformCopyList() {
    return window.OnlCgformCopyList || (() => {})
  },
  get OnlCgformAutoList() {
    return window.OnlCgformAutoList || (() => {})
  },
  get OnlCgformTreeList() {
    return window.OnlCgformTreeList || (() => {})
  },
  get OnlCgformErpList() {
    return window.OnlCgformErpList || (() => {})
  },
  get OnlCgformTabList() {
    return window.OnlCgformTabList || (() => {})
  },
  get OnlCgformInnerTableList() {
    return window.OnlCgformInnerTableList || (() => {})
  },
  get OnlCgreportHeadList() {
    return window.OnlCgreportHeadList || (() => {})
  },
  get OnlCgreportAutoList() {
    return window.OnlCgreportAutoList || (() => {})
  }
}
