import { filterObj } from '@/utils/util'
import { deleteAction, downFile, getAction } from '@/api/manage'
import Vue from 'vue'
import { ACCESS_TOKEN } from '@/store/mutation-types'
import JEllipsis from '@/components/jeecg/JEllipsis'

export const activitiMixin = {
  components: {
    JEllipsis
  },
  data() {
    return {
      // token header
      tokenHeader: { 'X-Access-Token': Vue.ls.get(ACCESS_TOKEN) }
    }
  },
  computed: {
    /* todo 所有的流程表单，组件化注册，在此维护 */
    allFormComponent: function() {
      return [
          {
            text: '示例表单',
            routeName: '@/views/activiti/form/demoForm',
            component: () => import('@/views/activiti/form/demoForm'),
            businessTable: 'test_demo'
          },
          {
            text: '综合盘点表单',
            routeName: '@/views/activiti/form/pandianForm',
            component: () => import('@/views/activiti/form/pandianForm'),
            businessTable: 'busi_pandian_cmpre'
          },
          {
            text: '设备维修表单',
            routeName: '@/views/activiti/form/otMacForm',
            component: () => import('@/views/activiti/form/otMacForm'),
            businessTable: 'ot_mac_task'
          },
          {
            text: '费用详情表单',
            routeName: '@/views/activiti/form/costDetailForm',
            component: () => import('@/views/activiti/form/costDetailForm'),
            businessTable: 'bms_cost_detail'
          },
          {
            text: '冻结库存表单',
            routeName: '@/views/activiti/form/stockFreezeForm',
            component: () => import('@/views/activiti/form/stockFreezeForm'),
            businessTable: 'busi_stock_freeze'
          },
          {
            text: '解冻库存表单',
            routeName: '@/views/activiti/form/stockThawForm',
            component: () => import('@/views/activiti/form/stockThawForm'),
            businessTable: 'busi_stock_freeze'
          },
          {
            text: '异常信息表单',
            routeName: '@/views/activiti/form/unnormalForm',
            component: () => import('@/views/activiti/form/unnormalForm'),
            businessTable: 'busi_unnormal'
          },
          {
            text: '合同管理表单',
            routeName: '@/views/activiti/form/contractForm',
            component: () => import('@/views/activiti/form/contractForm'),
            businessTable: 'cont_main'
          },
          {
            text: '盘点任务表单',
            routeName: '@/views/activiti/form/busipandianForm',
            component: () => import('@/views/activiti/form/busipandianForm'),
            businessTable: 'busi_task_pandian'
          },
          {
            text: '授权人管理表',
            routeName: '@/views/activiti/form/authManaForm',
            component: () => import('@/views/activiti/form/authManaForm'),
            businessTable: 'base_auth_mana'
          },
          {
            text: '入库信息表单',
            routeName: '@/views/activiti/form/imForm',
            component: () => import('@/views/activiti/form/imForm'),
            businessTable: 'busi_im'
          },
          {
            text: '供应商附件',
            routeName: '@/views/activiti/form/supplyFileForm',
            component: () => import('@/views/activiti/form/supplyFileForm'),
            businessTable: 'base_supply_file'
          },
          {
            text: '调账记录',
            routeName: '@/views/activiti/form/stockTrimLogFrom',
            component: () => import('@/views/activiti/form/stockTrimLogFrom'),
            businessTable: 'busi_stock_trim_log'
          }
      ]
    },
    historicDetail: function () {
      return () => import('@/views/activiti/historicDetail')
    }
  },
  methods: {
    getFormComponent(routeName) {
      return _.find(this.allFormComponent, { routeName }) || {}
    },
    millsToTime(mills) {
      if (!mills) {
        return ''
      }
      const s = mills / 1000
      if (s < 60) {
        return s.toFixed(0) + ' 秒'
      }
      const m = s / 60
      if (m < 60) {
        return m.toFixed(0) + ' 分钟'
      }
      const h = m / 60
      if (h < 24) {
        return h.toFixed(0) + ' 小时'
      }
      const d = h / 24
      if (d < 30) {
        return d.toFixed(0) + ' 天'
      }
      const month = d / 30
      if (month < 12) {
        return month.toFixed(0) + ' 个月'
      }
      const year = month / 12
      return year.toFixed(0) + ' 年'
    },
    handleTableChange(pagination, filters, sorter) {
      // 分页、排序、筛选变化时触发
      // TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field
        this.isorter.order = sorter.order == 'ascend' ? 'asc' : 'desc'
      }
      this.ipagination = pagination
      // this.loadData();
    },
    // 根据key 获取流程定义数据
    getProcessDefByKey(key) {
      let procDef = null
      const newestProcessList = JSON.parse(window.sessionStorage.getItem('newestProcessList'))
      newestProcessList.forEach(function(item) {
        if (item.processKey === key) {
          procDef = item
        }
      })
      return procDef
    }
  }

}
