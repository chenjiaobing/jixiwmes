<template>
  <a-popover
    trigger="click"
    placement="bottomRight"
    :autoAdjustOverflow="true"
    :arrowPointAtCenter="true"
    overlayClassName="header-notice-wrapper"
    @visibleChange="handleHoverChange"
    :overlayStyle="{ width: '350px', top: '50px' }">
    <template slot="content">
      <a-spin :spinning="loadding">
        <a-tabs>
          <a-tab-pane :tab="msg1Title" key="1">
            <!--<a-list>
              <a-list-item>
                <a-list-item-meta title="你收到了 14 份新周报" description="一年前">
                  <a-avatar style="background-color: white" slot="avatar" src="https://gw.alipayobjects.com/zos/rmsportal/ThXAXghbEsBCCSDihZxY.png"/>
                </a-list-item-meta>
              </a-list-item>
              <a-list-item>
                <a-list-item-meta title="你推荐的 IT大牛 已通过第三轮面试" description="一年前">
                  <a-avatar style="background-color: white" slot="avatar" src="https://gw.alipayobjects.com/zos/rmsportal/OKJXDXrmkNshAMvwtvhu.png"/>
                </a-list-item-meta>
              </a-list-item>
              <a-list-item>
                <a-list-item-meta title="这种模板可以区分多种通知类型" description="一年前">
                  <a-avatar style="background-color: white" slot="avatar" src="https://gw.alipayobjects.com/zos/rmsportal/kISTdvpyTAhtGxpovNWd.png"/>
                </a-list-item-meta>
              </a-list-item>
            </a-list>-->
            <a-list>
              <a-list-item :key="index" v-for="(record, index) in announcement1">
                <div style="margin-left: 5%;width: 80%">
                  <p><a @click="showAnnouncement(record)">{{ record.titile }}</a></p>
                  <p style="color: rgba(0,0,0,.45);margin-bottom: 0px">{{ record.createTime }} {{ $t('发布') }}</p>
                </div>
                <div style="text-align: right">
                  <a-tag @click="showAnnouncement(record)" v-if="record.priority === 'L'" color="blue">{{ $t('一般消息') }}</a-tag>
                  <a-tag @click="showAnnouncement(record)" v-if="record.priority === 'M'" color="orange">{{ $t('重要消息') }}</a-tag>
                  <a-tag @click="showAnnouncement(record)" v-if="record.priority === 'H'" color="red">{{ $t('紧急消息') }}</a-tag>
                </div>
              </a-list-item>
              <div style="margin-top: 5px;text-align: center">
                <a-button @click="toMyAnnouncement()" type="dashed" block>{{ $t('查看更多') }}</a-button>
              </div>
            </a-list>
          </a-tab-pane>
          <a-tab-pane :tab="msg2Title" key="2">
            <a-list>
              <a-list-item :key="index" v-for="(record, index) in announcement2">
                <div style="margin-left: 5%;width: 80%">
                  <p><a @click="showAnnouncement(record)">{{ record.titile }}</a></p>
                  <p style="color: rgba(0,0,0,.45);margin-bottom: 0px">{{ record.createTime }} {{ $t('发布') }}</p>
                </div>
                <div style="text-align: right">
                  <a-tag @click="showAnnouncement(record)" v-if="record.priority === 'L'" color="blue">{{ $t('一般消息') }}</a-tag>
                  <a-tag @click="showAnnouncement(record)" v-if="record.priority === 'M'" color="orange">{{ $t('重要消息') }}</a-tag>
                  <a-tag @click="showAnnouncement(record)" v-if="record.priority === 'H'" color="red">{{ $t('紧急消息') }}</a-tag>
                </div>
              </a-list-item>
              <div style="margin-top: 5px;text-align: center">
                <a-button @click="toMyAnnouncement()" type="dashed" block>{{ $t('查看更多') }}</a-button>
              </div>
            </a-list>
          </a-tab-pane>
        </a-tabs>
      </a-spin>
    </template>
    <span @click="fetchNotice" class="header-notice">
      <a-badge :count="msgTotal">
        <a-icon style="font-size: 16px; padding: 4px" type="bell" />
      </a-badge>
    </span>
    <show-announcement ref="ShowAnnouncement" @ok="modalFormOk"></show-announcement>
    <dynamic-notice ref="showDynamNotice" :path="openPath" :formData="formData"/>
  </a-popover>
</template>

<script setup>
  import { ref, computed, onMounted, onUnmounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { notification } from 'ant-design-vue'
  import { getAction, putAction } from '@/api/manage'
  import ShowAnnouncement from './ShowAnnouncement.vue'
  import { useUserStore } from '@/stores/user'
  import DynamicNotice from './DynamicNotice.vue'

  // 获取store实例和router
  const userStore = useUserStore()
  const router = useRouter()

  // 使用ref创建响应式数据
  const loadding = ref(false)
  const hovered = ref(false)
  const announcement1 = ref([])
  const announcement2 = ref([])
  const msg1Count = ref('0')
  const msg2Count = ref('0')
  const msg1Title = ref('通知(0)')
  const msg2Title = ref('')
  const stopTimer = ref(false)
  const websock = ref(null)
  const lockReconnect = ref(false)
  const heartCheck = ref(null)
  const formData = ref({})
  const openPath = ref('')
  
  // 组件引用
  const showDynamNotice = ref(null)
  const showAnnouncementRef = ref(null)

  // 定义URL常量
  const url = {
    listCementByUser: '/sys/annountCement/listByUser',
    editCementSend: '/sys/sysAnnouncementSend/editByAnntIdAndUserId',
    queryById: '/sys/annountCement/queryById'
  }

  // 计算属性
  const msgTotal = computed(() => {
    return parseInt(msg1Count.value) + parseInt(msg2Count.value)
  })

  // 方法定义
  const loadData = () => {
    try {
      // 获取系统消息的逻辑已注释
    } catch (err) {
      stopTimer.value = true
      console.log('通知异常', err)
    }
  }

  const fetchNotice = () => {
    if (loadding.value) {
      loadding.value = false
      return
    }
    loadding.value = true
    setTimeout(() => {
      loadding.value = false
    }, 200)
  }

  const showAnnouncement = (record) => {
    putAction(url.editCementSend, { anntId: record.id }).then((res) => {
      if (res.success) {
        loadData()
      }
    })
    hovered.value = false
    if (record.openType === 'component') {
      openPath.value = record.openPage
      formData.value = { id: record.busId }
      showDynamNotice.value.detail(record.openPage)
    } else {
      showAnnouncementRef.value.detail(record)
    }
  }

  const toMyAnnouncement = () => {
    router.push({
      path: '/isps/userAnnouncement'
    })
  }

  const modalFormOk = () => {
    // 模态框确认回调
  }

  const handleHoverChange = (visible) => {
    hovered.value = visible
  }

  const initWebSocket = () => {
    // WebSocket与普通的请求所用协议有所不同，ws等同于http，wss等同于https
    const userId = userStore.userInfo.id
    const url = window._CONFIG.domianURL.replace('https://', 'wss://').replace('http://', 'ws://') + '/websocket/' + userId
    websock.value = new WebSocket(url)
    websock.value.onopen = websocketOnopen
    websock.value.onerror = websocketOnerror
    websock.value.onmessage = websocketOnmessage
    websock.value.onclose = websocketOnclose
  }

  const websocketOnopen = () => {
    // WebSocket连接成功
  }

  const websocketOnerror = (e) => {
    console.log('WebSocket连接发生错误')
    reconnect()
  }

  const websocketOnmessage = (e) => {
    console.log('-----接收消息-------', e.data)
    const data = JSON.parse(e.data) // 解析对象
    if (data.cmd == 'topic') {
      // 系统通知
      loadData()
    } else if (data.cmd == 'user') {
      // 用户消息
      loadData()
    }
  }

  const websocketOnclose = (e) => {
    console.log('connection closed (' + e + ')')
    if (e) {
      console.log('connection closed (' + e.code + ')')
    }
    reconnect()
  }

  const websocketSend = (text) => {
    try {
      websock.value.send(text)
    } catch (err) {
      console.log('send failed (' + err.code + ')')
    }
  }

  const openNotification = (data) => {
    const text = data.msgTxt
    const key = `open${Date.now()}`
    notification.open({
      message: '消息提醒',
      placement: 'bottomRight',
      description: text,
      key
    })
  }

  const reconnect = () => {
    if (lockReconnect.value) return
    lockReconnect.value = true
    // 没连接上会一直重连，设置延迟避免请求过多
    setTimeout(() => {
      console.info('尝试重连...')
      initWebSocket()
      lockReconnect.value = false
    }, 5000)
  }

  const heartCheckFun = () => {
    // 心跳检测,每20s心跳一次
    heartCheck.value = {
      timeout: 20000,
      timeoutObj: null,
      serverTimeoutObj: null,
      reset: function() {
        clearTimeout(this.timeoutObj)
        return this
      },
      start: function() {
        const self = this
        this.timeoutObj = setTimeout(function() {
          // 这里发送一个心跳，后端收到后，返回一个心跳消息，
          // onmessage拿到返回的心跳就说明连接正常
          websocketSend('HeartBeat')
          console.info('客户端发送心跳')
        }, this.timeout)
      }
    }
  }

  const showDetail = (key, data) => {
    notification.close(key)
    const id = data.msgId
    getAction(url.queryById, { id }).then((res) => {
      if (res.success) {
        const record = res.result
        showAnnouncement(record)
      }
    })
  }

  // 生命周期钩子
  onMounted(() => {
    // 初始化逻辑已注释
  })

  onUnmounted(() => {
    if (websock.value) {
      websock.value.close()
    }
  })
</script>

<style lang="css">
  .header-notice-wrapper {
    top: 50px !important;
  }
</style>
<style lang="less">
  .header-notice{
    display: inline-block;
    transition: all 0.3s;

    span {
      vertical-align: initial;
    }
  }
  ::v-deep .ant-tabs-nav-scroll{
    display: flex;
    justify-content: center;
  }
</style>
