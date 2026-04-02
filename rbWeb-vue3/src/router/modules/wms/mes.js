/**
 * MES 生产管理模块路由配置 - rbWeb-vue3 (Vue 3)
 * 
 * @author AI Assistant
 * @date 2026-04-02
 */

const RouteView = () => import('@/layouts/RouteView')

export default {
  path: '/wms/mes',
  name: 'wms_mes',
  redirect: '/wms/mes/productionOrder',
  component: RouteView,
  meta: { 
    title: 'MES 生产管理', 
    icon: 'appstore', 
    showSubmenu: true,
    order: 50
  },
  children: [
    // 生产工单管理
    {
      path: '/wms/mes/productionOrder',
      name: 'MesProductionOrderList',
      component: () => import('@/views/wms/mes/MesProductionOrderList.vue'),
      meta: { 
        title: '生产工单',
        icon: 'file-text',
        keepAlive: true
      }
    },
    
    // 工序计划管理
    {
      path: '/wms/mes/operationPlan',
      name: 'MesOperationPlanList',
      component: () => import('@/views/wms/mes/MesOperationPlanList.vue'),
      meta: { 
        title: '工序计划',
        icon: 'schedule',
        keepAlive: true
      }
    },
    
    // 工艺路线管理
    {
      path: '/wms/mes/processRoute',
      name: 'MesProcessRouteList',
      component: () => import('@/views/wms/mes/MesProcessRouteList.vue'),
      meta: { 
        title: '工艺路线',
        icon: 'sitemap',
        keepAlive: true
      }
    },
    
    // 工作中心管理
    {
      path: '/wms/mes/workCenter',
      name: 'MesWorkCenterList',
      component: () => import('@/views/wms/mes/MesWorkCenterList.vue'),
      meta: { 
        title: '工作中心',
        icon: 'home',
        keepAlive: true
      }
    },
    
    // 检验项目管理
    {
      path: '/wms/mes/inspectionItem',
      name: 'MesInspectionItemList',
      component: () => import('@/views/wms/mes/MesInspectionItemList.vue'),
      meta: { 
        title: '检验项目',
        icon: 'check-square',
        keepAlive: true
      }
    }
  ]
}
