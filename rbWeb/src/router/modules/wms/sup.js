/**
 * 供应商协同门户 (sup) 模块路由配置 - rbWeb (Vue2)
 * 
 * @author AI Assistant
 * @date 2026-04-01
 */

const RouteView = () => import('@/layouts/RouteView')

export default {
  path: '/wms/sup',
  name: 'wms_sup',
  redirect: '/wms/sup/supplierList',
  component: RouteView,
  meta: { 
    title: '供应商协同', 
    icon: 'team', 
    showSubmenu: true,
    order: 100
  },
  children: [
    // 供应商管理
    {
      path: '/wms/sup/supplierList',
      name: 'SupSupplierList',
      component: () => import('@/views/wms/sup/SupSupplierList.vue'),
      meta: { 
        title: '供应商管理',
        icon: 'usergroup-add',
        keepAlive: true
      }
    },
    
    // 交货计划管理
    {
      path: '/wms/sup/deliverySchedule',
      name: 'SupDeliverySchedule',
      component: () => import('@/views/wms/sup/SupDeliverySchedule.vue'),
      meta: { 
        title: '交货计划',
        icon: 'schedule',
        keepAlive: true,
        hidden: true // 作为子菜单，不直接显示
      }
    },
    
    // 对账管理
    {
      path: '/wms/sup/reconciliation',
      name: 'SupReconciliation',
      component: () => import('@/views/wms/sup/SupReconciliation.vue'),
      meta: { 
        title: '对账管理',
        icon: 'file-text',
        keepAlive: true,
        hidden: true // 作为子菜单，不直接显示
      }
    },
    
    // 供应商详情
    {
      path: '/wms/sup/supplierDetail',
      name: 'SupSupplierDetail',
      component: () => import('@/views/wms/sup/SupSupplierDetail.vue'),
      meta: { 
        title: '供应商详情',
        icon: 'profile',
        keepAlive: false,
        hidden: true
      }
    }
  ]
}
