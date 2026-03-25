<template>
  <div class="box">
    <!-- <img src="@/assets/login.png" alt="" class="test"> -->
    <div class="left-box">
      <a-row :gutter="20">
        <a-col :span="24">
          <div class="subtext2">
            <a-card v-for="(item, index) in module" :key="index" class="card1">
              <!-- <a-icon style="font-size: 16px; padding: 4px" type="bell" /> -->
              <span class="subtext">{{ item.funName }}</span>
              <div class="sub-box">
                <div class="left">
                  <a-icon style="font-size: 50px; padding: 4px" type="bell" />
                </div>
                <div class="right" v-if="index != 3 && index != 2">
                  <span class="num">{{ item.query03 }}</span>
                  <span class="sub">{{ item.query04 }}</span>
                </div>
                <div class="right" v-else>
                  <span class="nums">{{ item.query03 }}</span>
                </div>
              </div>
            </a-card>
          </div>
        </a-col>
      </a-row>
      <!-- WMS高级分析功能 -->
      <div class="title1">
        <span>WMS高级分析功能</span>
      </div>
      <a-row :gutter="20">
        <a-col :span="8">
          <a-card class="card4" @click="$router.push('/wms-analysis/stock-health')">
            <div class="analysis-card-content">
              <div class="analysis-icon">
                <a-icon type="health" style="font-size: 40px; color: #52c41a" />
              </div>
              <div class="analysis-info">
                <h4>库存健康度评分</h4>
                <p>评估库存健康状况，提供改进建议</p>
              </div>
            </div>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card class="card4" @click="$router.push('/wms-analysis')">
            <div class="analysis-card-content">
              <div class="analysis-icon">
                <a-icon type="area-chart" style="font-size: 40px; color: #1890ff" />
              </div>
              <div class="analysis-info">
                <h4>需求预测分析</h4>
                <p>基于历史数据预测未来需求</p>
              </div>
            </div>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card class="card4" @click="$router.push('/analysis/deviceUtilization/list')">
            <div class="analysis-card-content">
              <div class="analysis-icon">
                <a-icon type="api" style="font-size: 40px; color: #fa8c16" />
              </div>
              <div class="analysis-info">
                <h4>设备利用率分析</h4>
                <p>监控设备使用情况，优化设备配置</p>
              </div>
            </div>
          </a-card>
        </a-col>
      </a-row>
      <a-row :gutter="20" style="margin-top: 20px;">
        <a-col :span="8">
          <a-card class="card4" @click="$router.push('/analysis/batchTrace/list')">
            <div class="analysis-card-content">
              <div class="analysis-icon">
                <a-icon type="link" style="font-size: 40px; color: #722ed1" />
              </div>
              <div class="analysis-info">
                <h4>批次追溯分析</h4>
                <p>正向和反向追溯物料批次</p>
              </div>
            </div>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card class="card4" @click="$router.push('/analysis/transportRoute/list')">
            <div class="analysis-card-content">
              <div class="analysis-icon">
                <a-icon type="car" style="font-size: 40px; color: #eb2f96" />
              </div>
              <div class="analysis-info">
                <h4>运输路线优化</h4>
                <p>优化运输路线，降低运输成本</p>
              </div>
            </div>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card class="card4" @click="$router.push('/wms-analysis/comprehensive')">
            <div class="analysis-card-content">
              <div class="analysis-icon">
                <a-icon type="dashboard" style="font-size: 40px; color: #13c2c2" />
              </div>
              <div class="analysis-info">
                <h4>仓储综合分析</h4>
                <p>多维度分析仓储运营情况</p>
              </div>
            </div>
          </a-card>
        </a-col>
      </a-row>
      
      <!-- 原有仓库作业情况 -->
      <div class="title1" v-show="PROJECT_TYPE == 'BDT'">
        <span>{{ $t('仓库作业情况') }}</span>
      </div>
      <a-row :gutter="20" v-if="PROJECT_TYPE == 'BDT'">
        <a-col :span="14">
          <a-card class="card4">
            <MyEcharts></MyEcharts>
          </a-card>
        </a-col>
        <a-col :span="10">
          <div style="display: flex; flex-direction: column; height: 100%">
            <!-- 快捷入口start -->
            <a-card class="card" style="height: 450px; overflow-y: auto">
              <a-row>
                <a-col :span="12" v-for="(item, index) in shortcut" :key="index">
                  <div class="application-item" @click="goPage(item.query03)">
                    <div :class="index == 0 ? 'cutsItem cuts0':index == 3 ? 'cutsItem cuts0':'cutsItem cuts1'">
                      <span>{{ item.funName }}</span>
                      <span class="ellipsis">...</span>
                    </div>
                  </div>
                </a-col>
              </a-row>
            </a-card>
            <!-- 快接入口end -->
          </div>
        </a-col>
      </a-row>
      <a-row :gutter="20" v-else>
        <a-col :span="18">
          <a-card class="card3">
            <div class="title">
              <span>{{ $t('todoList') }}</span>
            </div>
            <div class="part">
              <a-tabs v-model:active-key="type" @change="getTzTask">
                <a-tab-pane v-for="item in TzTaskArr" :key="item.value">
                  <template #tab>
                    <p class="magPr">
                      {{ item.title }}
                      <span v-if="totalAll[item.mag] ? totalAll[item.mag] != 0 : false">{{ totalAll[item.mag] }}</span>
                    </p>
                  </template>
                  <div>
                    <div class="taskItemLisat">
                      <a-card class="Card4" hoverable v-for="(v, i) in notice" :key="i">
                        <a-card-meta :title="$t(v.processName)" class="cardMeta">
                          <template #avatar>
                            <a-avatar :src="v.imgUrl" />
                          </template>
                        </a-card-meta>
                        <div class="lineItem">
                          <p>{{ $t('发起人') }}：</p>
                          <p>{{ v.applyer }}</p>
                        </div>
                        <div class="lineItem">
                          <p>{{ $t('发起时间') }}：</p>
                          <p>{{ v.createTime }}</p>
                        </div>
                        <div class="button">
                          <a-button @click="detail(v)" type="primary">{{ $t('handle') }}</a-button>
                        </div>
                      </a-card>
                    </div>
                    <div>
                      <div class="nomsg" v-if="loadingData === true">
                        <a-spin />
                      </div>

                      <div class="nomsg" v-if="notice.length === 0 && loadingData === false">
                        <img src="../../assets/zwxx.png" width="200" height="200" />
                        <span>{{ $t('no-message') }}</span>
                      </div>
                    </div>
                  </div>
                </a-tab-pane>
              </a-tabs>
            </div>
          </a-card>
        </a-col>
        <!-- 右下 -->
        <a-col :span="6" style="height: 800px; padding-left: 0">
          <div style="display: flex; flex-direction: column; height: 100%">
            <!-- 快捷入口start -->
            <a-card class="card" style="height: 600px; overflow-y: auto">
              <div class="title">{{ $t('quickEntry') }}</div>
              <a-row>
                <a-col :span="24" v-for="(item, index) in shortcut" :key="index">
                  <div class="application-item" @click="goPage(item.query03)">
                    <!-- <img :src="item.query01" width="52px" height="52px" /> -->
                    <div :class="index == 0 ? 'cutsItem cuts0' : 'cutsItem cuts1'">
                      <span>{{ item.funName }}</span>
                      <span class="ellipsis">...</span>
                    </div>
                  </div>
                </a-col>
              </a-row>
            </a-card>
            <!-- 快接入口end -->
          </div>
        </a-col>
      </a-row>
    </div>
    <a-modal :title="lcModa.title" v-model:open="lcModa.open" :footer="null" :mask-closable="false" width="80%">&n
      <component
        :disabled="lcModa.disabled"
        v-if="lcModa.open"
        :is="lcModa.formComponent"
        :process-data="lcModa.processData"
        :is-new="lcModa.isNew"
        :task="true"
        @pass-task="() => passTask(lcModa.processData)"
        @back-task="() => backTask(lcModa.processData)"
        @close=";(lcModa.visible = false), (lcModa.disabled = false)"
      >
      </component>
    </a-modal>
    <a-modal :title="modalTaskTitle" v-model:open="modalTaskVisible" :mask-closable="false" :width="500">
      <div v-if="modalTaskVisible">
        <a-form ref="formRef" :model="form" :label-width="85" :rules="formValidate">
          <a-form-item label="审批意见" prop="reason">
            <a-input type="textarea" v-model:value="form.comment" :rows="1" />
          </a-form-item>
          <a-form-item label="下一审批人" prop="assignees" v-show="showAssign" :error="error">
            <a-select v-model:value="form.assignees" placeholder="请选择" allow-clear mode="multiple" :loading="userLoading">
              <a-select-option v-for="(item, i) in assigneeList" :key="i" :value="item.username">
                {{ item.realname }}
              </a-select-option>
            </a-select>
          </a-form-item>
          <a-form-item label="下一审批人" v-show="isGateway">
            <span>分支网关处暂不支持自定义选择下一审批人，将发送给下一节点所有人</span>
          </a-form-item>
          <div v-show="form.type == 1">
            <a-form-item label="驳回至">
              <a-select v-model:value="form.backTaskKey" :loading="backLoading" @change="changeBackTask">
                <a-select-option v-for="(item, i) in backList" :key="i" :value="item.key">
                  {{ item.name }}
                </a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="指定原节点审批人" prop="assignees" v-show="form.backTaskKey != -1" :error="error">
              <a-select v-model:value="form.assignees" placeholder="请选择" allow-clear mode="multiple" :loading="userLoading">
                <a-select-option v-for="(item, i) in assigneeList" :key="i" :value="item.username">
                  {{ item.realname }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </div>
          <a-form-item label="选择委托人" prop="userId" :error="error" v-show="form.type == 2">
            <JSelectUserByDep v-model:value="form.userId" :multi="false"></JSelectUserByDep>
          </a-form-item>
        </a-form>
      </div>
      <template #footer>
        <a-button type="text" @click="modalTaskVisible = false">取消</a-button>
        <a-button type="primary" :loading="submitLoading" @click="handelSubmit">提交</a-button>
      </template>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'pinia'
import { activitiMixin } from '@/views/activiti/mixins/activitiMixin'
import MyEcharts from './component/myEcharts'
import JSelectUserByDep from '@/components/jeecgbiz/JSelectUserByDep'
import { getAction, getFileAccessHttpUrl, postFormAction } from '@api/manage'

// 组件注册
const components = {
  JSelectUserByDep,
  MyEcharts
}

// 路由和状态管理
const router = useRouter()
const route = useRoute()
const store = useStore()

// 响应式数据
const Ywatermarkdata = ref('')
const indexStyle = ref(5)
const modalTaskVisible = ref(false)
const userLoading = ref(false)
const backLoading = ref(false)
const selectCount = ref(0) // 多选计数
const selectList = ref([]) // 多选数据
const assigneeList = ref([])
const backList = ref([
  {
    key: '-1',
    name: '发起人'
  }
])
const error = ref('')
const showAssign = ref(false)
const modalTaskTitle = ref('')
const modalTitle = ref('') // 添加或编辑标题
const form = ref({
  id: '',
  userId: '',
  procInstId: '',
  comment: '',
  type: 0,
  assignees: [],
  backTaskKey: '-1',
  sendMessage: true,
  sendSms: false,
  sendEmail: false
})
const formValidate = ref({
  // 表单验证规则
})
const submitLoading = ref(false) // 添加或编辑提交状态
const data = ref([]) // 表单数据
const total = ref(0) // 表单数据总数
const dictPriority = ref([])
const isGateway = ref(false)
const lcModa = ref({
  title: '',
  disabled: false,
  visible: false,
  formComponent: null,
  isNew: false,
  processData: null
})
const modalLsVisible = ref(false)
const procInstId = ref('')
const activeKey = ref('1')
const objMsg = ref({})
const userInfo = ref({})
const notice = ref([])
const shortcut = ref([])
const upcoming = ref([])
const module = ref([])
const msg = ref({})
const allMsgList = ref([])
const sysMsgList = ref([])
const imgtype = ref('')
const item1 = ref('')
const type = ref('异常任务')
const loadingData = ref(true)
const openSearch = ref(true)
const openTip = ref(true)
const loading = ref(true) // 表单加载状态
const pagination = ref({
  current: 1,
  total: 1,
  pageSize: 500
})
const totalAll = ref({})
const interval = ref(null)
const value1 = ref('10000')

// URL配置
const url = {
  todoList: '/actTask/todoList',
  pass: '/actTask/pass',
  back: '/actTask/back',
  backToTask: '/actTask/backToTask',
  delegate: '/actTask/delegate',
  getNextNode: '/activiti_process/getNextNode',
  getNode: '/activiti_process/getNode/',
  getBackList: '/actTask/getBackList/',
  passAll: '/actTask/passAll/',
  backAll: '/actTask/backAll/'
}

// 图片映射
const imgs1 = {
  abnormal: new URL('@assets/abnormal.png', import.meta.url).href,
  authorize: new URL('@assets/authorize.png', import.meta.url).href,
  bill: new URL('@assets/bill.png', import.meta.url).href,
  billmanagement: new URL('@assets/billmanagement.png', import.meta.url).href,
  contract: new URL('@assets/contract.png', import.meta.url).href,
  frozen: new URL('@assets/frozen.png', import.meta.url).href,
  pandian: new URL('@assets/pandian.png', import.meta.url).href,
  receive: new URL('@assets/receive.png', import.meta.url).href,
  repair: new URL('@assets/repair.png', import.meta.url).href,
  supply: new URL('@assets/supply.png', import.meta.url).href,
  unfreeze: new URL('@assets/unfreeze.png', import.meta.url).href
}

// 任务类型配置
const TzTaskArr = [
  {
    title: $t('异常任务'),
    value: '异常任务',
    imgUrl: new URL('@assets/abnormal.png', import.meta.url).href,
    mag: 'ycrw'
  },
  {
    title: $t('综合盘点'),
    value: '综合盘点',
    imgUrl: new URL('@assets/pandian.png', import.meta.url).href,
    mag: 'zhpd'
  },
  {
    title: $t('调账审批'),
    value: '调账审批',
    imgUrl: new URL('@assets/bill.png', import.meta.url).href,
    mag: 'tzsp'
  },
  {
    title: $t('库存冻结'),
    value: '库存冻结',
    imgUrl: new URL('@assets/frozen.png', import.meta.url).href,
    mag: 'kcdj'
  },
  {
    title: $t('解冻库存'),
    value: '解冻库存',
    imgUrl: new URL('@assets/unfreeze.png', import.meta.url).href,
    mag: 'jdkc'
  },
  {
    title: $t('设备维修'),
    value: '设备维修',
    imgUrl: new URL('@assets/repair.png', import.meta.url).href,
    mag: 'sbwx'
  },
  {
    title: $t('收货任务完成'),
    value: '收货任务完成',
    imgUrl: new URL('@assets/receive.png', import.meta.url).href,
    mag: 'shrwwc'
  },
  {
    title: $t('授权人管理'),
    value: '授权人管理',
    imgUrl: new URL('@assets/authorize.png', import.meta.url).href,
    mag: 'sqrgl'
  },
  {
    title: $t('账单管理'),
    value: '账单管理',
    imgUrl: new URL('@assets/billmanagement.png', import.meta.url).href,
    mag: 'zdgl'
  },
  {
    title: $t('供应商附件'),
    value: '供应商附件',
    imgUrl: new URL('@assets/supply.png', import.meta.url).href,
    mag: 'gysfj'
  },
  {
    title: $t('合同管理'),
    value: '合同管理',
    imgUrl: new URL('@assets/contract.png', import.meta.url).href,
    mag: 'htgl'
  }
]

// 计算属性
const routeUrl = computed(() => {
  return route.path
})

// 监听路由变化
watch(
  () => route.path,
  (newVal) => {
    console.log(1111111, route)
    if (newVal !== '/dashboard/analysis') {
      clearInterval(interval.value)
    }
  }
)

// 审批提交的方法
const handelSubmit = async () => {
  console.log('提交')
  submitLoading.value = true
  const formData = Object.assign({}, form.value)
  formData.assignees = formData.assignees.join(',')
  formData.sendMessage = true

  try {
    if (formData.type == 0) {
      // 通过
      if (showAssign.value && formData.assignees.length < 1) {
        console.error('请至少选择一个审批人')
        submitLoading.value = false
        return
      } else {
        error.value = ''
      }
      const res = await postFormAction(url.pass, formData)
      submitLoading.value = false
      if (res.success) {
        lcModa.value.visible = false
        console.success($t('操作成功'))
        modalTaskVisible.value = false
        getList()
      } else {
        console.error($t(res.message))
      }
    } else if (formData.type == 1) {
      // 驳回
      if (formData.backTaskKey == '-1') {
        // 驳回至发起人
        const res = await postFormAction(url.back, formData)
        submitLoading.value = false
        if (res.success) {
          lcModa.value.visible = false
          console.success($t('操作成功'))
          modalTaskVisible.value = false
          getList()
        }
      } else {
        // 自定义驳回
        if (formData.backTaskKey != '-1' && formData.assignees.length < 1) {
          console.error('请至少选择一个审批人')
          submitLoading.value = false
          return
        } else {
          error.value = ''
        }
        const res = await postFormAction(url.backToTask, formData)
        submitLoading.value = false
        if (res.success) {
          lcModa.value.visible = false
          console.success($t('操作成功'))
          modalTaskVisible.value = false
          getList()
        }
      }
    } else if (formData.type == 2) {
      // 委托
      if (!formData.userId) {
        console.error('请选择一委托人')
        submitLoading.value = false
        return
      } else {
        error.value = ''
      }
      const res = await postFormAction(url.delegate, formData)
      submitLoading.value = false
      if (res.success) {
        console.success($t('操作成功'))
        modalTaskVisible.value = false
        getList()
      }
    }
  } catch (error) {
    console.error('操作失败:', error)
    submitLoading.value = false
  }
}

// 查看流程详情
const detail = (r) => {
  console.log(r, '我是流程详情')
  if (!r.routeName) {
    console.warning('该流程信息未配置表单，请联系开发人员！')
    return
  }
  lcModa.value.disabled = true
  lcModa.value.title = '查看流程业务信息：' + r.processName
  lcModa.value.formComponent = getFormComponent(r.routeName).component
  lcModa.value.processData = r
  lcModa.value.isNew = false
  lcModa.value.visible = true
}

// 通过任务
const passTask = (v) => {
  modalTaskTitle.value = '审批通过'
  form.value.id = v.id
  form.value.procInstId = v.procInstId
  form.value.priority = v.priority
  form.value.type = 0
  modalTaskVisible.value = true
  userLoading.value = true

  getAction(url.getNextNode, {
    procDefId: v.procDefId,
    currActId: v.key,
    procInstId: v.procInstId
  }).then((res) => {
    userLoading.value = false
    if (res.success) {
      if (res.result.type == 4) {
        isGateway.value = true
        showAssign.value = false
        error.value = ''
        return
      }
      isGateway.value = false
      if (res.result.users && res.result.users.length > 0) {
        error.value = ''
        assigneeList.value = res.result.users
        // 默认勾选
        const ids = res.result.users.map(e => e.username)
        form.value.assignees = ids
        showAssign.value = true
      } else {
        form.value.assignees = []
        showAssign.value = false
      }
    }
  })
}

// 改变驳回任务
const changeBackTask = (v) => {
  if (v == '-1') {
    return
  }
  userLoading.value = true
  getAction(url.getNode + v).then((res) => {
    userLoading.value = false
    if (res.success) {
      if (res.result.users && res.result.users.length > 0) {
        assigneeList.value = res.result.users
        // 默认勾选
        const ids = res.result.users.map(e => e.username)
        form.value.assignees = ids
      }
    }
  })
}

// 驳回任务
const backTask = (v) => {
  modalTaskTitle.value = '审批驳回'
  form.value.id = v.id
  form.value.procInstId = v.procInstId
  form.value.procDefId = v.procDefId
  form.value.priority = v.priority
  form.value.type = 1
  showAssign.value = false
  modalTaskVisible.value = true

  // 获取可驳回节点
  backList.value = [
    {
      key: '-1',
      name: '发起人'
    }
  ]
  form.value.backTaskKey = '-1'
  backLoading.value = true

  getAction(url.getBackList + v.procInstId).then((res) => {
    backLoading.value = false
    if (res.success) {
      res.result.forEach((e) => {
        backList.value.push(e)
      })
    }
  })
}

// 委托任务
const delegateTask = (v) => {
  modalTaskTitle.value = '委托他人代办'
  form.value.id = v.id
  form.value.procInstId = v.procInstId
  form.value.type = 2
  showAssign.value = false
  modalTaskVisible.value = true
}

// 查看历史
const history = (v) => {
  if (!v.procInstId) {
    console.error('流程实例ID不存在')
    return
  }
  procInstId.value = v.procInstId
  modalLsVisible.value = true
}

// 批量通过
const passAll = () => {
  if (selectCount.value <= 0) {
    console.warning('您还未选择要通过的数据')
  }
  // 批量通过
  // 这里需要实现批量通过的逻辑
}

// 批量驳回
const backAll = () => {
  if (selectCount.value <= 0) {
    console.warning('您还未选择要驳回的数据')
  }
  // 批量驳回
  // 这里需要实现批量驳回的逻辑
}

// 获取公告
const getMyAnnouncementSend = async () => {
  try {
    // 获取系统公告
    const res1 = await getAction('/sys/sysAnnouncementSend/getMyAnnouncementSend', {
      readFlag: 0,
      msgCategory: 2
    })
    if (res1.success) {
      allMsgList.value = []
      sysMsgList.value = []
      const arr = res1.result.records
      arr.forEach((item) => {
        sysMsgList.value.push(item)
      })
    }

    // 获取业务公告
    const res2 = await getAction('/sys/sysAnnouncementSend/getMyAnnouncementSend', {
      // readFlag:0,
      msgCategory: 1
    })
    if (res2.success) {
      allMsgList.value = []
      const arr = res2.result.records
      arr.forEach((item) => {
        allMsgList.value.push(item)
      })
    }
  } catch (error) {
    console.error('获取公告失败:', error)
  }
}

// 获取模块列表
const getModuleList = async () => {
  try {
    const res = await getAction('/comconf/comconfModfunAs/getusermodulelist', {})
    if (res.success) {
      module.value = []
      shortcut.value = []
      upcoming.value = []

      const arr = res.result
      arr.forEach((item) => {
        if (item.funType == 'tongji') {
          module.value.push(item)
        }
        if (item.funType == 'anniu') {
          shortcut.value.push(item)
        }
        if (item.funType == 'lianjie') {
          upcoming.value.push(item)
        }
      })
    }
  } catch (error) {
    console.error('获取模块列表失败:', error)
  }
}

// 获取头像
const getAvatar = () => {
  // 从store获取avatar
  const avatar = store.getters.avatar
  return getFileAccessHttpUrl(avatar)
}

// 获取任务
const getTzTask = (name) => {
  type.value = name
  loadingData.value = true
  notice.value = []
  getMoreMsg()
}

// 获取更多消息
const getMoreMsg = async (page, pageSize) => {
  if (page && pagination.value.current != page) {
    pagination.value.current = page
  }
  if (pageSize) {
    pagination.value.pageSize = pageSize
  }

  try {
    // 获取任务总数
    const res1 = await getAction('/actTask/todoListTotal', {
      proDefId: type.value,
      pageSize: pagination.value.pageSize,
      pageNo: pagination.value.current
    })
    if (res1.success) {
      totalAll.value = res1.result
    }

    // 获取任务列表
    const res2 = await getAction('/actTask/todoListPage', {
      proDefId: type.value,
      pageSize: pagination.value.pageSize,
      pageNo: pagination.value.current
    })

    if (res2.success) {
      notice.value = []
      notice.value = [...notice.value, ...res2.result.records]

      // 设置图片
      notice.value.forEach((item) => {
        if (item.processName == '调账审批') {
          item.imgUrl = imgs1.bill
        }
        if (item.processName == '冻结库存' || item.processName == '库存冻结') {
          item.imgUrl = imgs1.frozen
        }
        if (item.processName == '供应商附件') {
          item.imgUrl = imgs1.supply
        }
        if (item.processName == '合同管理') {
          item.imgUrl = imgs1.contract
        }
        if (item.processName == '解冻库存') {
          item.imgUrl = imgs1.unfreeze
        }
        if (item.processName == '设备维修') {
          item.imgUrl = imgs1.repair
        }
        if (item.processName == '收货任务完成') {
          item.imgUrl = imgs1.receive
        }
        if (item.processName == '授权人管理') {
          item.imgUrl = imgs1.authorize
        }
        if (item.processName == '异常任务') {
          item.imgUrl = imgs1.abnormal
        }
        if (item.processName == '账单管理') {
          item.imgUrl = imgs1.billmanagement
        }
        if (item.processName == '综合盘点') {
          item.imgUrl = imgs1.pandian
        }
      })

      pagination.value.total = res2.result.total
      loadingData.value = false
    } else {
      console.error(res2.message)
      loadingData.value = false
    }
  } catch (error) {
    console.error('获取消息失败:', error)
    loadingData.value = false
  }
}

// 设置定时器
const setNewInterval = () => {
  if (interval.value) {
    clearInterval(interval.value)
  }
  interval.value = setInterval(() => {
    if (route.path !== '/dashboard/analysis') {
      clearInterval(interval.value)
    } else {
      getList()
    }
  }, Number(value1.value))
}

// 跳转到页面
const goPage = (url) => {
  router.push('/' + url)
}

// 获取列表
const getList = () => {
  getMoreMsg()
  getModuleList()
  getMyAnnouncementSend()
}

// 跳转到路由
const goRoute = (url, urlType) => {
  if (urlType === '01') {
    router.replace(url)
  } else {
    window.open(url)
  }
}

// 跳转到视频监控
const goVideoMonitoring = (url) => {
  window.open(url)
}

// 转换时间
const conversionTime = (time) => {
  const nowTime = new Date().getTime()
  const publishTime = new Date(time).getTime()
  const timeStamp = nowTime - publishTime

  // 总秒数
  const second = Math.floor(timeStamp / 1000)
  // 分钟
  const min = Math.floor(second / 60)
  // 小时
  const hour = Math.floor(min / 60)
  // 天数
  const day = Math.floor(hour / 24)

  if (min <= 1) {
    return '刚刚'
  } else if (min > 1 && min < 60) {
    return min + '分钟前'
  } else if (min >= 60 && min < 1440) {
    return hour + '小时前'
  } else if (min >= 1440 && min < 10080) {
    return day + '天前'
  } else {
    return time
  }
}

// 显示更多
const showMore = () => {
  // 这里需要实现显示更多的逻辑
}

// 生命周期钩子
onMounted(() => {
  if (PROJECT_TYPE != 'BDT') {
    getList()
    setNewInterval()
  }
  userInfo.value = store.getters.userInfo

  // 初始化数据
  getMoreMsg()
  getModuleList()
})

// 组件销毁前清除定时器
onBeforeUnmount(() => {
  clearInterval(interval.value)
})
</script>

<style lang="less">
.test {
  width: 100%;
  height: 100%;
}

.left-box {
  .ant-tabs-tab-active p {
    color: #1ae4cc;
  }
  ::v-deep .ant-tabs-ink-bar {
    background: #1ae4cc !important;
  }
  //border: 1px solid #eee;
  // padding: 0px 0px 0px 10px;
  .card2 {
    height: 180px;
    border-radius: 8px;
  }
  .user-box {
    display: flex;
    align-items: center;
    flex-direction: column;

    .name {
      font-size: 14px;
      color: #666666;
    }

    .customer {
      margin-bottom: 5px;
      //width: 44px;
      height: 20px;
      background: #1890ff;
      border-radius: 10px;
      font-size: 14px;
      color: #ffffff;
      margin-left: 4px;
      padding: 0 5px;
      text-align: center;
    }
  }
  .card1 {
    width: 24%;
    height: 240px;
    border-radius: 20px;
    margin-bottom: 10px;
    flex-shrink: 0;
  }
  .subtext2 {
    display: flex;
    align-items: center;
    justify-content: space-around;
    overflow: auto;
  }
  .taskItemLisat {
    height: 100%;
    display: flex;
    align-items: center;
    overflow: auto;
  }
  .Card4 {
    width: 260px;
    height: 380px;
    margin: 20px;
    border-radius: 10px;
    flex-shrink: 0;
    .lineItem {
      display: flex;
      margin: 15px 0;
      align-items: center;
      justify-content: space-between;
    }
    .button {
      margin-top: 70px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
  .cardMeta {
    border-bottom: 1px solid #e3e3e3;
    padding-bottom: 10px;
  }
  .bluecolor {
    background-color: rgb(255, 255, 255, 0.88);
  }
  .greencolor {
    background-color: rgb(255, 255, 255, 0.88);
  }
  .orangecolor {
    background-color: rgb(255, 255, 255, 0.88);
  }
  .subtext {
    font-size: 35px;
    color: #999999;
    font-weight: bold;
  }

  .sub-box {
    width: 100%;
    margin-top: 20px;
    display: flex;
    align-items: center;
    // justify-content: space-around;

    .left {
      display: flex;
      flex-direction: column;
      align-items: center;

      .num {
        font-size: 25px;
        color: #1890ff;
        // color: #fff;
      }

      .sub {
        font-size: 25px;
        color: #999999;
      }
    }

    .right {
      display: flex;
      flex-direction: column;
      align-items: start;
      margin-left: 20px;

      .num {
        font-size: 25px;
        color: #46b86c;
      }
      .nums {
        font-size: 30px;
        color: #46b86c;
      }

      .sub {
        font-size: 25px;
        color: #999999;
      }
    }
  }
}

.card {
  margin-bottom: 10px;
  border-radius: 20px;
  height: 100%;
  width: 100%;
  overflow: hidden;
}
.card3 {
  margin-bottom: 10px;
  border-radius: 20px;
  height: 600px;
  width: 100%;
}
.card4 {
  margin-bottom: 10px;
  border-radius: 20px;
  height: 450px;
  width: 100%;
}
.title1 {
    margin-left: 10px;
  margin-top: 20px;
  font-size: 30px;
  // color: #333333;
  position: relative;
}
.title {
  margin-left: 10px;
  // margin-bottom: 10px;
  font-size: 30px;
  font-weight: bold;
  // color: #333333;
  position: relative;

  .more-info {
    cursor: pointer;
    float: right;
    font-size: 14px;
    color: #1890ff;
  }
}

.application-item {
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 5px;
  margin-bottom: 5px;
  font-size: 14px;
  color: #999;

  img {
    margin-bottom: 8px;
  }

  span {
    font-size: 12px;
    min-width: 80px;
    text-align: center;
  }
}

.zk {
  margin-top: 10px;
  margin-bottom: 2px;
  width: 100%;
  height: 250px;
  background: url('../../assets/zk.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-around;

  img {
    z-index: 4;
  }

  &::before {
    content: '';
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    top: 0;
    background-color: rgba(0, 0, 0, 0.3);
    z-index: 2;
  }

  .warehouse {
    position: absolute;
    right: 0;
    top: 0;
    padding: 0 14px;
    background: linear-gradient(180deg, #59caca 0%, #3c9393 100%);
    border-radius: 0px 0px 0px 8px;
    color: #fff;
    z-index: 4;
    cursor: pointer;
  }
}

.dck {
  width: 100%;
  height: 90px;
  background: url('../../assets/dck.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-around;

  img {
    z-index: 4;
  }

  &::before {
    content: '';
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    top: 0;
    background-color: rgba(0, 0, 0, 0.3);
    z-index: 2;
  }

  .warehouse {
    position: absolute;
    right: 0;
    top: 0;
    padding: 0 14px;
    background: linear-gradient(180deg, #59caca 0%, #3c9393 100%);
    border-radius: 0px 0px 0px 8px;
    color: #fff;
    z-index: 4;
    cursor: pointer;
  }
}

.whjd {
  width: 100%;
  height: 90px;
  background: url('../../assets/whjd.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-around;

  img {
    z-index: 4;
  }

  &::before {
    content: '';
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    top: 0;
    background-color: rgba(0, 0, 0, 0.3);
    z-index: 2;
  }

  .warehouse {
    position: absolute;
    right: 0;
    top: 0;
    padding: 0 14px;
    background: linear-gradient(180deg, #59caca 0%, #3c9393 100%);
    border-radius: 0px 0px 0px 8px;
    color: #fff;
    z-index: 4;
    cursor: pointer;
  }
}

.tab-box {
  overflow-y: auto;
  height: 180px;
  // background-color: #1890ff;

  .notice-box {
    width: 100%;
    display: flex;
    height: 60px;

    .notice-content {
      margin-left: 8px;
      margin-bottom: 14px;
      width: 100%;

      .notice-row1 {
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: space-between;

        .notice-type {
          font-size: 10px;
          font-weight: bold;
          color: #666666;
          margin-top: 8px;
        }

        .notice-time {
          font-size: 8px;
          color: #999999;
          margin-top: 8px;
        }
      }

      .notice-row2 {
        width: 100%;
        border-bottom: 1px solid #eeeeee;
        margin-top: 10px;
        padding-bottom: 10px;
        font-size: 14px;
        color: #333333;
        white-space: nowrap;
        text-overflow: ellipsis;
      }
    }
  }
}

.nomsg {
  display: flex;
  align-items: center;
  flex-direction: column;
  margin-top: 100px;
  span {
    font-size: 16px;
  }
}

.part {
  // border-bottom: 1px solid #eeeeee;
  // padding: 16px 0;
  // background-color: #59caca;

  .part-item {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    flex-direction: column;

    span {
      margin-top: 8px;
      font-size: 14px;
      color: black;
    }
  }
}
.magPr {
  text-align: center;
  position: relative;
  margin: 0;
  font-size: 20px;
  span {
    position: absolute;
    top: -10px;
    right: -15px;
    min-width: 18px;
    height: 18px;
    padding: 0 5px;
    line-height: 18px;
    background: #e83c3c;
    border-radius: 9px;
    font-size: 12px;
    text-align: center;
    color: #ffffff;
  }
}
.part-msg {
  width: 100%;
  // height: 558.5px;
  height: 700px;
  overflow: auto;
  .imgcon {
    position: relative;
    width: 40px;
    height: 40px;
    border-radius: 50px;
    border: 1px solid #1196db;
    img {
      position: relative;
      width: 30px;
      height: 30px;
      left: 4px;
      top: 3px;
    }
  }
  .msg-item {
    width: 100%;
    display: flex;
    border-bottom: 1px solid #eeeeee;
    margin: 20px 0;

    .msg-content {
      margin-left: 8px;
      margin-bottom: 14px;
      width: 100%;

      .msg-row1 {
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: space-between;

        .msg-type {
          font-size: 14px;
          font-weight: bold;
          color: #666666;
        }

        .msg-time {
          font-size: 14px;
          color: #999999;
        }
      }

      .msg-row2 {
        width: 100%;
        margin-top: 10px;
        padding-bottom: 10px;
        font-size: 14px;
        color: #333333;
        display: flex;

        span {
          flex: 1;
        }

        ::v-deep button {
          width: 88px;
          // color: #1890ff;
          color: #ffffff;
          border-radius: 4px;
          // border: 1px solid #1890ff;
          background-color: rgb(69, 148, 213);
        }
      }
    }
  }
}
.cutsItem {
  position: relative;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  height: 150px;
  width: 80%;
  border-radius: 20px;
  font-weight: 700;
  margin-top: 20px;
  span {
    background: transparent;
    color: #fff;
    font-size: 26px;
  }
  .ellipsis {
    position: absolute;
    bottom: 10px;
    right: 5px;
    font-size: 50px;
  }
}
.cuts0 {
  background-color: #1ae4cc;
}
.cuts1 {
  background-color: #6066ff;
}
</style>
