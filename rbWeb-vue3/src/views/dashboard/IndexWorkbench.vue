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
      <div class="title1" v-show="PROJECT_TYPE == 'BDT'">
        <span>{{ $t('仓库作业情况') }}</span>
      </div>
      <a-row :gutter="20" v-if="PROJECT_TYPE == 'BDT'">
        <a-col :span="14">
          <a-card class="card4">
            <!-- <div style="float:right">
              <a-range-picker @change="onChangeDate" style="width:400px" format="YYYY-MM-DD">
                <a-icon slot="suffixIcon" type="calendar" />
              </a-range-picker>
            </div> -->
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
                    <!-- <img :src="item.query01" width="52px" height="52px" /> -->
                    <div :class="index == 0 ? 'cutsItem cuts0':index == 3 ? 'cutsItem cuts0':'cutsItem cuts1'">
                      <span>{{ item.funName }}</span>
                      <span class="ellipsis">...</span>
                    </div>
                  </div>
                </a-col>
              </a-row>
            </a-card>
            <!-- 快接入口end -->
            <!-- <a-card class="card" style="height: 600px; margin-bottom: 0px">
                  <div class="title">{{ $t('monitor') }}</div>
                  <a-row :gutter="2">
                    <a-col :span="24" v-for="(item, index) in upcoming" :key="index">
                      <div class="zk" @click="goVideoMonitoring(item.query03)">
                        <img :src="item.query01" width="52px" height="52px" />
                      </div>
                    </a-col>
                  </a-row>
                </a-card> -->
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
              <a-tabs v-model="type" @change="getTzTask(type)">
                <a-tab-pane :key="item.value" v-for="item in TzTaskArr">
                  <template v-slot:tab>
<p  class="magPr">
                    {{ item.title }}
                    <span v-if="totalAll[item.mag] ? totalAll[item.mag] != 0 : false">{{ totalAll[item.mag] }}</span>
                  </p>
</template>
                  <div>
                    <div class="taskItemLisat">
                      <a-card class="Card4" hoverable v-for="(v, i) in notice" :key="i">
                        <a-card-meta :title="$t(v.processName)" class="cardMeta">
                          <template v-slot:avatar>
<a-avatar  :src="v.imgUrl" />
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
            <!-- <a-card class="card" style="height: 600px; margin-bottom: 0px">
                  <div class="title">{{ $t('monitor') }}</div>
                  <a-row :gutter="2">
                    <a-col :span="24" v-for="(item, index) in upcoming" :key="index">
                      <div class="zk" @click="goVideoMonitoring(item.query03)">
                        <img :src="item.query01" width="52px" height="52px" />
                      </div>
                    </a-col>
                  </a-row>
                </a-card> -->
          </div>
        </a-col>
      </a-row>
    </div>
    <a-modal :title="lcModa.title" v-model="lcModa.visible" :footer="null" :maskClosable="false" width="80%">
      <component
        :disabled="lcModa.disabled"
        v-if="lcModa.visible"
        :is="lcModa.formComponent"
        :processData="lcModa.processData"
        :isNew="lcModa.isNew"
        :task="true"
        @passTask="() => passTask(lcModa.processData)"
        @backTask="() => backTask(lcModa.processData)"
        @close=";(lcModa.visible = false), (lcModa.disabled = false)"
      >
      </component>
    </a-modal>
    <a-modal :title="modalTaskTitle" v-model="modalTaskVisible" :mask-closable="false" :width="500">
      <div v-if="modalTaskVisible">
        <a-form ref="form" :model="form" :label-width="85" :rules="formValidate">
          <a-form-item label="审批意见" prop="reason">
            <a-input type="textarea" v-model="form.comment" :rows="1" />
          </a-form-item>
          <a-form-item label="下一审批人" prop="assignees" v-show="showAssign" :error="error">
            <a-select v-model="form.assignees" placeholder="请选择" allowClear mode="multiple" :loading="userLoading">
              <a-select-option v-for="(item, i) in assigneeList" :key="i" :value="item.username">{{
                item.realname
              }}</a-select-option>
            </a-select>
          </a-form-item>
          <a-form-item label="下一审批人" v-show="isGateway">
            <span>分支网关处暂不支持自定义选择下一审批人，将发送给下一节点所有人</span>
          </a-form-item>
          <div v-show="form.type == 1">
            <a-form-item label="驳回至">
              <a-select v-model="form.backTaskKey" :loading="backLoading" @change="changeBackTask">
                <a-select-option v-for="(item, i) in backList" :key="i" :value="item.key">{{
                  item.name
                }}</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="指定原节点审批人" prop="assignees" v-show="form.backTaskKey != -1" :error="error">
              <a-select v-model="form.assignees" placeholder="请选择" allowClear mode="multiple" :loading="userLoading">
                <a-select-option v-for="(item, i) in assigneeList" :key="i" :value="item.username">{{
                  item.realname
                }}</a-select-option>
              </a-select>
            </a-form-item>
          </div>
          <a-form-item label="选择委托人" prop="userId" :error="error" v-show="form.type == 2">
            <JSelectUserByDep v-model="form.userId" :multi="false"></JSelectUserByDep>
          </a-form-item>
        </a-form>
      </div>
      <template v-slot:footer>
<div >
        <a-button type="text" @click="modalTaskVisible = false">取消</a-button>
        <a-button type="primary" :loading="submitLoading" @click="handelSubmit">提交</a-button>
      </div>
</template>
    </a-modal>
    <!-- <Ywatermark :info="Ywatermarkdata"></Ywatermark> -->
  </div>
</template>

<script>
import { activitiMixin } from '@/views/activiti/mixins/activitiMixin'
import MyEcharts from './component/myEcharts'
import JSelectUserByDep from '@/components/jeecgbiz/JSelectUserByDep'
// import Ywatermark from '@/components/Ywatermark/Ywatermark'
import { getAction, getFileAccessHttpUrl } from '@api/manage'
import { mapGetters } from 'vuex'

export default {
  name: 'IndexWorkbench',
  mixins: [activitiMixin],
  components: {
    JSelectUserByDep,
    MyEcharts,
    // Ywatermark
  },
  data() {
    return {
      Ywatermarkdata:'',
      TzTaskArr: [
        {
          title: this.$t('异常任务'),
          value: '异常任务',
          imgUrl: require('@assets/abnormal.png'),
          mag: 'ycrw',
        },
        {
          title: this.$t('综合盘点'),
          value: '综合盘点',
          imgUrl: require('@assets/pandian.png'),
          mag: 'zhpd',
        },
        {
          title: this.$t('调账审批'),
          value: '调账审批',
          imgUrl: require('@assets/bill.png'),
          mag: 'tzsp',
        },
        {
          title: this.$t('库存冻结'),
          value: '库存冻结',
          imgUrl: require('@assets/frozen.png'),
          mag: 'kcdj',
        },

        {
          title: this.$t('解冻库存'),
          value: '解冻库存',
          imgUrl: require('@assets/unfreeze.png'),
          mag: 'jdkc',
        },
        {
          title: this.$t('设备维修'),
          value: '设备维修',
          imgUrl: require('@assets/repair.png'),
          mag: 'sbwx',
        },
        {
          title: this.$t('收货任务完成'),
          value: '收货任务完成',
          imgUrl: require('@assets/receive.png'),
          mag: 'shrwwc',
        },
        {
          title: this.$t('授权人管理'),
          value: '授权人管理',
          imgUrl: require('@assets/authorize.png'),
          mag: 'sqrgl',
        },
        {
          title: this.$t('账单管理'),
          value: '账单管理',
          imgUrl: require('@assets/billmanagement.png'),
          mag: 'zdgl',
        },{
          title: this.$t('供应商附件'),
          value: '供应商附件',
          imgUrl: require('@assets/supply.png'),
          mag: 'gysfj',
        },
        {
          title: this.$t('合同管理'),
          value: '合同管理',
          imgUrl: require('@assets/contract.png'),
          mag: 'htgl',
        },
      ],
      interval: null,
      value1: '10000',
      pagination: {
        current: 1,
        total: 1,
        pageSize: 500,
      },
      totalAll: {},
      loadingData: true,
      openSearch: true,
      openTip: true,
      loading: true, // 表单加载状态
      modalTaskVisible: false,
      userLoading: false,
      backLoading: false,
      selectCount: 0, // 多选计数
      selectList: [], // 多选数据
      assigneeList: [],
      backList: [
        {
          key: '-1',
          name: '发起人',
        },
      ],
      error: '',
      showAssign: false,
      searchForm: {
        // 搜索框对应data对象
        name: '',
      },
      modalTaskTitle: '',
      modalTitle: '', // 添加或编辑标题
      form: {
        id: '',
        userId: '',
        procInstId: '',
        comment: '',
        type: 0,
        assignees: [],
        backTaskKey: '-1',
        sendMessage: true,
        sendSms: false,
        sendEmail: false,
      },
      formValidate: {
        // 表单验证规则
      },
      submitLoading: false, // 添加或编辑提交状态
      data: [], // 表单数据
      total: 0, // 表单数据总数
      dictPriority: [],
      isGateway: false,
      lcModa: {
        title: '',
        disabled: false,
        visible: false,
        formComponent: null,
        isNew: false,
      },
      url: {
        todoList: '/actTask/todoList',
        pass: '/actTask/pass',
        back: '/actTask/back',
        backToTask: '/actTask/backToTask',
        delegate: '/actTask/delegate',
        getNextNode: '/activiti_process/getNextNode',
        getNode: '/activiti_process/getNode/',
        getBackList: '/actTask/getBackList/',
        passAll: '/actTask/passAll/',
        backAll: '/actTask/backAll/',
      },
      /*历史*/
      modalLsVisible: false,
      procInstId: '',
      activeKey: '1',
      color: [
        ['#2677FB', '#6096F0'],
        ['#F16F35', '#F89C5E'],
        ['#48BB8C', '#56C597'],
        ['#1BCDD3', '#6096F0'],
        ['#635EF1', '#8682EA'],
        ['#2AABDC', '#53C5EE'],
      ],
      objMsg: {},
      userInfo: {},
      notice: [],
      shortcut: [],
      upcoming: [],
      waitDone: [],
      module: [],
      msg: {},
      allMsgList: [],
      sysMsgList: [],
      imgs: {
        10: require('@assets/10.png'),
        20: require('@assets/20.png'),
        30: require('@assets/30.png'),
        40: require('@assets/40.png'),
        50: require('@assets/50.png'),
        60: require('@assets/60.png'),
        70: require('@assets/70.png'),
        80: require('@assets/80.png'),
        90: require('@assets/90.png'),
        100: require('@assets/100.png'),
        110: require('@assets/110.png'),
        120: require('@assets/120.png'),
        130: require('@assets/130.png'),
        140: require('@assets/140.png'),
        150: require('@assets/150.png'),
        160: require('@assets/160.png'),
        170: require('@assets/170.png'),
        180: require('@assets/180.png'),
        190: require('@assets/190.png'),
        200: require('@assets/200.png'),
        210: require('@assets/210.png'),
        220: require('@assets/220.png'),
        230: require('@assets/230.png'),
        240: require('@assets/240.png'),
        250: require('@assets/250.png'),
        260: require('@assets/260.png'),
        270: require('@assets/270.png'),
        280: require('@assets/280.png'),
        290: require('@assets/290.png'),
        300: require('@assets/300.png'),
        310: require('@assets/310.png'),
      },
      imgs1: {
        abnormal: require('@assets/abnormal.png'),
        authorize: require('@assets/authorize.png'),
        bill: require('@assets/bill.png'),
        billmanagement: require('@assets/billmanagement.png'),
        contract: require('@assets/contract.png'),
        frozen: require('@assets/frozen.png'),
        pandian: require('@assets/pandian.png'),
        receive: require('@assets/receive.png'),
        repair: require('@assets/repair.png'),
        supply: require('@assets/supply.png'),
        unfreeze: require('@assets/unfreeze.png'),
      },
      imgtype: '',
      item1: '',
      type: '异常任务',
    }
  },
  computed: {
    routeUrl: function () {
      // console.log(111, this.$route)
      return this.$route.path
    },
  },
  watch: {
    routeUrl: {
      handler(newVal) {
        console.log(1111111, this.$route)
        if (newVal !== '/dashboard/analysis') {
          clearInterval(this.interval)
        }
      },
    },
  },
  created() {this.getMoreMsg()
    this.getModuleList()},
  mounted() {
    if(PROJECT_TYPE != 'BDT') {
      this.getList()
      this.setNewInterval()
    }
    this.userInfo = this.$store.getters.userInfo
    // this.getdate()
  },
  methods: {
    // getdate() {
    //   if(this.timer) {
    //     clearInterval(this.timer)
    //   }
    //   this.timer = setInterval(() => {
    //     var now = new Date();
    //     var year = now.getFullYear(); //获取完整的年份(4位,1970-????)
    //     var month = now.getMonth() + 1; //获取当前月份(0-11,0代表1月)
    //     var day = now.getDate(); //获取当前日(1-31)
    //     var hour = now.getHours(); //获取当前小时数(0-23)
    //     var minute = now.getMinutes(); //获取当前分钟数(0-59)
    //     var second = now.getSeconds(); //获取当前秒数(0-59)
    //     if(second < 10) {
    //       second = "0" + second
    //     }
    //     var time = year + '/' + month + '/' + day + '-' + hour + ':' + minute + ':' + second;
    //     this.Ywatermarkdata = this.userInfo.username + "-" + this.userInfo.realname  + "-" + time
    //     this.getdate()
    //   }, 1000)
    // },
    // onChangeDate(e) {
    //   console.log(e)
    // },
    clearSelectAll() {
      this.$refs.table.selectAll(false)
    },
    /*审批提交的方法*/
    handelSubmit() {
      console.log('提交')
      this.submitLoading = true
      var formData = Object.assign({}, this.form)
      formData.assignees = formData.assignees.join(',')
      formData.sendMessage = true
      if (formData.type == 0) {
        // 通过
        if (this.showAssign && formData.assignees.length < 1) {
          this.$message.error('请至少选择一个审批人')
          this.submitLoading = false
          return
        } else {
          this.error = ''
        }
        this.postFormAction(this.url.pass, formData).then((res) => {
          this.submitLoading = false
          if (res.success) {
            this.lcModa.visible = false
            this.$message.success(this.$t('操作成功'))
            this.modalTaskVisible = false
            this.getList()
          }else{
            this.$message.error(this.$t(res.message))
          }
        })
      } else if (formData.type == 1) {
        // 驳回
        if (formData.backTaskKey == '-1') {
          // 驳回至发起人
          this.postFormAction(this.url.back, formData).then((res) => {
            this.submitLoading = false
            if (res.success) {
              this.lcModa.visible = false
              this.$message.success(this.$t('操作成功'))
              this.modalTaskVisible = false
              this.getList()
            }
          })
        } else {
          // 自定义驳回
          if (formData.backTaskKey != '-1' && formData.assignees.length < 1) {
            this.$message.error('请至少选择一个审批人')
            this.submitLoading = false
            return
          } else {
            this.error = ''
          }
          this.postFormAction(this.url.backToTask, formData).then((res) => {
            this.submitLoading = false
            if (res.success) {
              this.lcModa.visible = false
              this.$message.success(this.$t('操作成功'))
              this.modalTaskVisible = false
              this.getList()
            }
          })
        }
      } else if (formData.type == 2) {
        // 委托
        if (!formData.userId) {
          this.$message.error('请选择一委托人')
          this.submitLoading = false
          return
        } else {
          this.error = ''
        }
        this.postFormAction(this.url.delegate, formData).then((res) => {
          this.submitLoading = false
          if (res.success) {
            this.$message.success(this.$t('操作成功'))
            this.modalTaskVisible = false
            this.getList()
          }
        })
      }
    },
    detail(r) {
      console.log(r, '我是流程详情')
      if (!r.routeName) {
        this.$message.warning('该流程信息未配置表单，请联系开发人员！')
        return
      }
      this.lcModa.disabled = true
      this.lcModa.title = '查看流程业务信息：' + r.processName
      this.lcModa.formComponent = this.getFormComponent(r.routeName).component
      this.lcModa.processData = r
      this.lcModa.isNew = false
      this.lcModa.visible = true
    },
    passTask(v) {
      this.modalTaskTitle = '审批通过'
      this.form.id = v.id
      this.form.procInstId = v.procInstId
      this.form.priority = v.priority
      this.form.type = 0
      this.modalTaskVisible = true
      this.userLoading = true
      this.getAction(this.url.getNextNode, {
        procDefId: v.procDefId,
        currActId: v.key,
        procInstId: v.procInstId,
      }).then((res) => {
        this.userLoading = false
        if (res.success) {
          if (res.result.type == 4) {
            this.isGateway = true
            this.showAssign = false
            this.error = ''
            return
          }
          this.isGateway = false
          if (res.result.users && res.result.users.length > 0) {
            this.error = ''
            this.assigneeList = res.result.users
            console.log(this.assigneeList)
            // 默认勾选
            let ids = []
            res.result.users.forEach((e) => {
              ids.push(e.username)
            })
            this.form.assignees = ids
            this.showAssign = true
          } else {
            this.form.assignees = []
            this.showAssign = false
          }
        }
      })
    },
    changeBackTask(v) {
      if (v == '-1') {
        return
      }
      this.userLoading = true
      this.getAction(this.url.getNode + v).then((res) => {
        this.userLoading = false
        if (res.success) {
          if (res.result.users && res.result.users.length > 0) {
            this.assigneeList = res.result.users
            // 默认勾选
            let ids = []
            res.result.users.forEach((e) => {
              ids.push(e.username)
            })
            this.form.assignees = ids
          }
        }
      })
    },
    backTask(v) {
      this.modalTaskTitle = '审批驳回'
      this.form.id = v.id
      this.form.procInstId = v.procInstId
      this.form.procDefId = v.procDefId
      this.form.priority = v.priority
      this.form.type = 1
      this.showAssign = false
      this.modalTaskVisible = true
      // 获取可驳回节点
      this.backList = [
        {
          key: '-1',
          name: '发起人',
        },
      ]
      this.form.backTaskKey = '-1'
      this.backLoading = true
      this.getAction(this.url.getBackList + v.procInstId).then((res) => {
        this.backLoading = false
        if (res.success) {
          res.result.forEach((e) => {
            this.backList.push(e)
          })
        }
      })
    },
    delegateTask(v) {
      this.modalTaskTitle = '委托他人代办'
      this.form.id = v.id
      this.form.procInstId = v.procInstId
      this.form.type = 2
      this.showAssign = false
      this.modalTaskVisible = true
    },
    history(v) {
      if (!v.procInstId) {
        this.$message.error('流程实例ID不存在')
        return
      }
      this.procInstId = v.procInstId
      this.modalLsVisible = true
    },
    passAll() {
      if (this.selectCount <= 0) {
        this.$message.warning('您还未选择要通过的数据')
        return
      }
      // 批量通过
      this.modalVisible = true
      this.$confirm({
        title: '确认通过',
        content: '您确认要通过所选的 ' + this.selectCount + ' 条数据? 注意：将默认分配给节点设定的所有可审批用户',
        loading: true,
        onOk: () => {
          let ids = ''
          this.selectList.forEach(function (e) {
            ids += e.id + ','
          })
          ids = ids.substring(0, ids.length - 1)
          this.postFormAction(this.url.passAll, { ids: ids }).then((res) => {
            if (res.success) {
              this.$message.success(this.$t('操作成功'))
              this.modalVisible = false
              this.clearSelectAll()
              this.getList()
            }
          })
        },
      })
    },
    backAll() {
      if (this.selectCount <= 0) {
        this.$message.warning('您还未选择要驳回的数据')
        return
      }
      // 批量驳回
      this.modalVisible = true
      this.$confirm({
        title: '确认驳回',
        content: '您确认要驳回所选的 ' + this.selectCount + ' 条数据? 注意：所有流程将驳回至发起人',
        loading: true,
        onOk: () => {
          let procInstIds = ''
          this.selectList.forEach(function (e) {
            procInstIds += e.procInstId + ','
          })
          procInstIds = procInstIds.substring(0, procInstIds.length - 1)
          this.postFormAction(this.url.backAll, { procInstIds: procInstIds }).then((res) => {
            if (res.success) {
              this.$message.success(this.$t('操作成功'))
              this.modalVisible = false
              this.clearSelectAll()
              this.getList()
            }
          })
        },
      })
    },
    getMyAnnouncementSend() {
      getAction('/sys/sysAnnouncementSend/getMyAnnouncementSend', {
        readFlag: 0,
        msgCategory: 2,
      }).then((res) => {
        if (res.success) {
          this.allMsgList = []
          this.sysMsgList = []
          let arr = res.result.records
          // console.log(arr,'我是数据')
          arr.forEach((item) => {
            this.sysMsgList.push(item)
          })
        }
      })

      getAction('/sys/sysAnnouncementSend/getMyAnnouncementSend', {
        // readFlag:0,
        msgCategory: 1,
      }).then((res) => {
        if (res.success) {
          this.allMsgList = []
          let arr = res.result.records
          arr.forEach((item) => {
            this.allMsgList.push(item)
          })
        }
      })
      // getAction('/sys/sysAnnouncementSend/getMyAnnouncementSend',{
      //   // msgCategory:0
      // }).then((res =>{
      //   if (res.success) {
      //     console.log(res.result,'我是通知2')
      //     this.msg.allMsgList = res.result.records
      //   }
      // }))
    },
    getModuleList() {
      getAction('/comconf/comconfModfunAs/getusermodulelist', {}).then((res) => {
        if (res.success) {
          this.module = []
          this.shortcut = []
          this.upcoming = []
          // console.log(res.result,'获取到数据了')
          let arr = res.result
          arr.forEach((item) => {
            if (item.funType == 'tongji') {
              // item = {
              //   ...item,
              //   query01:Math.ceil(Math.random()*1000),
              //   query02:'Pcs',
              //   query03:Math.ceil(Math.random()*1000),
              //   query04:'Pcs',
              // }
              this.module.push(item)
            }
            // console.log(this.module,'我是module')
            if (item.funType == 'anniu') {
              this.shortcut.push(item)
            }
            // console.log(this.shortcut,'我是按钮')
            if (item.funType == 'lianjie') {
              this.upcoming.push(item)
            }
            // console.log(this.upcoming,'我是视频')
          })
        }
      })
    },
    ...mapGetters(['avatar']),
    getAvatar() {
      return getFileAccessHttpUrl(this.avatar())
    },
    getTzTask(name) {
      this.type = name
      this.loadingData = true
      this.notice = []
      this.getMoreMsg()
    },
    getMoreMsg(page, pageSize) {
      if (page && this.pagination.current != page) {
        this.pagination.current = page
      }
      if (pageSize) {
        this.pagination.pageSize = pageSize
      }
      getAction('/actTask/todoListTotal', {
        // mainId: this.objMsg.id,
        proDefId: this.type,
        pageSize: this.pagination.pageSize,
        pageNo: this.pagination.current,
        // column: 'createTime',
        // order: 'desc',
      }).then((res) => {
        if (res.success) {
          this.totalAll = res.result
          // console.log(this.totalAll, 'qqqqqq')
        }
      })

      getAction('/actTask/todoListPage', {
        // mainId: this.objMsg.id,
        proDefId: this.type,
        pageSize: this.pagination.pageSize,
        pageNo: this.pagination.current,
        // column: 'createTime',
        // order: 'desc',
      }).then((res) => {
        if (res.success) {
          this.notice = []
          this.notice = [...this.notice, ...res.result.records]
          // console.log(this.notice, '我是notice')
          this.notice.forEach((item) => {
            if (item.processName == '调账审批') {
              item.imgUrl = this.imgs1.bill
            }
            if (item.processName == '冻结库存' || item.processName == '库存冻结') {
              item.imgUrl = this.imgs1.frozen
            }
            if (item.processName == '供应商附件') {
              item.imgUrl = this.imgs1.supply
            }
            if (item.processName == '合同管理') {
              item.imgUrl = this.imgs1.contract
            }
            if (item.processName == '解冻库存') {
              item.imgUrl = this.imgs1.unfreeze
            }
            if (item.processName == '设备维修') {
              item.imgUrl = this.imgs1.repair
            }
            if (item.processName == '收货任务完成') {
              item.imgUrl = this.imgs1.receive
            }
            if (item.processName == '授权人管理') {
              item.imgUrl = this.imgs1.authorize
            }
            if (item.processName == '异常任务') {
              item.imgUrl = this.imgs1.abnormal
            }
            if (item.processName == '账单管理') {
              item.imgUrl = this.imgs1.billmanagement
            }
            if (item.processName == '综合盘点') {
              item.imgUrl = this.imgs1.pandian
            }
          })
          // if(this.notice.length <=6) {
          //   this.waitDone = this.notice
          // }else{
          //   this.waitDone = this.notice.slice(0,6)
          // }
          this.pagination.total = res.result.total
          this.loadingData = false
        } else {
          this.$message.error(res.message)
          this.loadingData = false
        }
      })
    },
    setNewInterval() {
      if (this.interval) {
        clearInterval(this.interval)
      }
      this.interval = setInterval(() => {
        if (this.$route.path !== '/dashboard/analysis') {
          clearInterval(this.interval)
        } else {
          this.getList()
        }
      }, Number(this.value1))
    },
    goPage(url) {
      this.$router.push('/' + url)
    },
    getList() {
      let that = this
      // this.pagination.current = 1
      // this.pagination.total = 0
      this.getMoreMsg()
      this.getModuleList()
      this.getMyAnnouncementSend()
    },
    goRoute(url, urlType) {
      if (urlType === '01') {
        this.$router.replace(url)
      } else {
        window.open(url)
      }
    },
    goVideoMonitoring(url) {
      window.open(url)
    },
    conversionTime(time) {
      let nowTime = new Date().getTime()
      let publishTime = new Date(time).getTime()
      let timeStamp = nowTime - publishTime
      // 总秒数
      let second = Math.floor(timeStamp / 1000)
      // 分钟
      let min = Math.floor(second / 60)
      // 小时
      let hour = Math.floor(min / 60)
      // 天数
      let day = Math.floor(hour / 24)
      if (min <= 1) {
        return '刚刚'
      } else if (1 < min && min < 60) {
        return min + '分钟前'
      } else if (60 <= min && min < 1440) {
        return hour + '小时前'
      } else if (1440 <= min && min < 10080) {
        return day + '天前'
      } else {
        return time
      }
    },
    showMore() {
      this.$refs.modalForm.show()
    },
  },
  beforeUnmount() {
    clearInterval(this.interval)
  },
}
</script>

<style lang="less" scoped>
.test {
  width: 100%;
  height: 100%;
}

.left-box {
  .ant-tabs-tab-active p {
    color: #1ae4cc;
  }
  :deep(.ant-tabs-ink-bar {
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

    // .split-line {
    //   width: 1px;
    //   height: 30px;
    //   background: #d8d8d8;
    // }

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
  // }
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

// .title:before {
//   content: '';
//   position: absolute;
//   left: -10px;
//   top: 8px;
//   width: 2px;
//   height: 28px;
//   background: #1890ff;
// }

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

        :deep(button {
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
  // i{
  //   background: transparent;
  // }
}
.cuts0 {
  background-color: #1ae4cc;
}
.cuts1 {
  background-color: #6066ff;
}
</style>

