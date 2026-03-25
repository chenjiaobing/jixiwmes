<template>
  <a-modal
    :title="currTitle"
    :width="450"
    :visible="visible"
    :closable="false"
    :mask-closable="closable">
    <template #footer>
      <a-button v-if="closable" @click="close">关闭</a-button>
      <a-button type="primary" @click="departOk">确认</a-button>
    </template>

    <a-form>
      <a-form-item
        :label-col="{span:4}"
        :wrapper-col="{span:20}"
        style="margin-bottom:10px"
        :validate-status="validate_status">
        <a-tooltip placement="topLeft" >
          <template #title>
            <span>您隶属于多部门，请选择当前所在部门</span>
          </template>
          <a-avatar style="backgroundColor:#87d068" icon="gold" />
        </a-tooltip>
        <a-select v-model:value="departSelected" :class="{'valid-error':validate_status=='error'}" placeholder="请选择登录部门" style="margin-left:10px;width: 80%">
          <a-icon slot="suffixIcon" type="gold" />
          <a-select-option
            v-for="d in departList"
            :key="d.id"
            :value="d.orgCode">
            {{ d.departName }}
          </a-select-option>
        </a-select>
      </a-form-item>
    </a-form>

  </a-modal>

</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getAction, putAction } from '@/api/manage'
import { useUserStore } from '@/stores/user'
import { USER_INFO } from '@/store/mutation-types'

const userStore = useUserStore()

// 定义props
const props = defineProps({
  title: {
    type: String,
    default: '部门选择',
    required: false
  },
  closable: {
    type: Boolean,
    default: false,
    required: false
  },
  username: {
    type: String,
    default: '',
    required: false
  }
})

// 响应式数据
const currTitle = ref(props.title)
const visible = ref(false)
const departList = ref([])
const departSelected = ref('')
const validate_status = ref('')
const currDepartName = ref('')

// 监听username变化
watch(() => props.username, (val) => {
  if (val) {
    loadDepartList()
  }
})

// 方法定义
const loadDepartList = async () => {
  const url = '/sys/user/getCurrentUserDeparts'
  currDepartName.value = ''
  try {
    const res = await getAction(url)
    if (res.success) {
      const departs = res.result.list
      const orgCode = res.result.orgCode
      if (departs && departs.length > 0) {
        for (const i of departs) {
          if (i.orgCode == orgCode) {
            currDepartName.value = i.departName
            break
          }
        }
      }
      departSelected.value = orgCode
      departList.value = departs
      if (currDepartName.value) {
        currTitle.value = '部门切换（当前部门 : ' + currDepartName.value + '）'
      }
    }
  } catch (error) {
    console.error('加载部门列表失败:', error)
  }
}

const close = () => {
  departClear()
}

const departOk = async () => {
  if (!departSelected.value) {
    validate_status.value = 'error'
    return false
  }
  const obj = {
    orgCode: departSelected.value,
    username: props.username
  }
  try {
    const res = await putAction('/sys/selectDepart', obj)
    if (res.success) {
      const userInfo = res.result.userInfo
      // 使用localStorage替代Vue.ls
      localStorage.setItem(USER_INFO, JSON.stringify(userInfo))
      // 使用Pinia的store替代Vuex
      userStore.setUserInfo(userInfo)
      departClear()
    }
  } catch (error) {
    console.error('部门切换失败:', error)
  }
}

const show = async () => {
  await loadDepartList()
  visible.value = true
  if (!departList.value || departList.value.length <= 0) {
    message.warning('您尚未设置部门信息!')
    departClear()
  }
}

const departClear = () => {
  departList.value = []
  departSelected.value = ''
  visible.value = false
  validate_status.value = ''
  currDepartName.value = ''
}

// 暴露方法给父组件
const emit = defineEmits(['close'])
expose({
  show
})
</script>
<style scoped>
  .valid-error .ant-select-selection__placeholder {
    color: #f5222d;
  }
</style>
