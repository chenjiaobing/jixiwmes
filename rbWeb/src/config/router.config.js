import { UserLayout, TabLayout, RouteView, BlankLayout, PageView } from '@/components/layouts'

/**
 * 走菜单，走权限控制
 * @type {[null,null]}
 */
export const asyncRouterMap = [

  {
    path: '/',
    name: 'dashboard',
    component: TabLayout,
    meta: { title: '首页' },
    redirect: '/test/home',
    children: []
  },
  {
    path: '*', redirect: '/404', hidden: true
  }
]

/**
 * 基础路由
 * @type { *[] }
 */
export const constantRouterMap = [
  {
    path: '/user',
    component: UserLayout,
    redirect: '/user/login',
    hidden: true,
    children: [
      {
        path: 'login',
        name: 'login',
        component: () => import(/* webpackChunkName: "user" */ '@/views/user/Login.vue')
      },

      {
        path: 'register',
        name: 'register',
        component: () => import(/* webpackChunkName: "user" */ '@/views/user/register/Register.vue')
      },
      {
        path: 'register-result',
        name: 'registerResult',
        component: () => import(/* webpackChunkName: "user" */ '@/views/user/register/RegisterResult.vue')
      },
      {
        path: 'alteration',
        name: 'alteration',
        component: () => import(/* webpackChunkName: "user" */ '@/views/user/alteration/Alteration.vue')
      }
    ]
  },

  {
    path: '/test',
    component: BlankLayout,
    redirect: '/test/home',
    children: [
      {
        path: 'home',
        name: 'TestHome',
        component: () => import('@/views/Home.vue')
      },
      {
        path: 'cesium',
        name: 'cesium',
        component: () => import('@/extends/cesium/CesiumDemo.vue')
      }
    ]
  },
  {
    path: '/404',
    component: () => import(/* webpackChunkName: "fail" */ '@/views/exception/404.vue')
  },
  {
    path: '/modeling',
    name: 'modeling',
    component: () => import(/* webpackChunkName: "user" */ '@/views/wms/modeling/modeling.vue')
  },
  // WMS 高级分析功能
  {
    path: '/wms-analysis',
    name: 'wmsAnalysis',
    component: () => import('@/views/wms/analysis/DemandForecastAnalysis.vue')
  },
  {
    path: '/wms-analysis/stock-health',
    name: 'stockHealthAnalysis',
    component: () => import('@/views/wms/analysis/StockHealthScoreAnalysis.vue')
  },
  {
    path: '/wms-analysis/comprehensive',
    name: 'comprehensiveAnalysis',
    component: () => import('@/views/wms/analysis/ComprehensiveAnalysis.vue')
  },
  {
    path: '/wms-analysis/batch-trace',
    name: 'batchTraceAnalysis',
    component: () => import('@/views/wms/analysis/BatchTraceAnalysis.vue')
  },
  {
    path: '/wms-analysis/device-utilization',
    name: 'deviceUtilizationAnalysis',
    component: () => import('@/views/wms/analysis/DeviceUtilizationAnalysis.vue')
  },
  {
    path: '/wms-analysis/transport-route',
    name: 'transportRouteOptimization',
    component: () => import('@/views/wms/analysis/TransportRouteOptimization.vue')
  },
  {
    path: '/wms-analysis/package-optimization',
    name: 'packageOptimization',
    component: () => import('@/views/wms/analysis/PackageOptimization.vue')
  },
  {
    path: '/CallBack',
    name: 'CallBack',
    component: () => import(/* webpackChunkName: "user" */ '@/views/oms/log/CallBack.vue')
  }
]
