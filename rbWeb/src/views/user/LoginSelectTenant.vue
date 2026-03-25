<template>
  <a-modal
    :title="title"
    :width="450"
    :visible="visible"
    :closable="false"
    :maskClosable="false">

    <template slot="footer">
      <a-button type="primary" @click="selectOk">确认</a-button>
    </template>

    <a-form>
      <a-form-item v-if="isMultiTenant" :labelCol="{span:4}" :wrapperCol="{span:20}" style="margin-bottom:10px" :validate-status="validate_status1">
        <a-tooltip placement="topLeft" >
          <template slot="title">
            <span>您有多个租户，请选择登录租户</span>
          </template>
          <a-avatar style="backgroundColor:#87d068" icon="gold" />
        </a-tooltip>

        <a-select @change="handleTenantChange" :class="{'valid-error':validate_status1=='error'}" placeholder="请选择登录租户" style="margin-left:10px;width: 80%">
          <a-icon slot="suffixIcon" type="gold" />
          <a-select-option v-for="d in tenantList" :key="d.id" :value="d.id">
            {{ d.name }}
          </a-select-option>
        </a-select>
      </a-form-item>

      <a-form-item v-if="isMultiDepart" :labelCol="{span:4}" :wrapperCol="{span:20}" style="margin-bottom:10px" :validate-status="validate_status2">
        <a-tooltip placement="topLeft" >
          <template slot="title">
            <span>您有多个部门，请选择登录部门</span>
          </template>
          <a-avatar style="backgroundColor:rgb(104, 208, 203);" icon="gold" />
        </a-tooltip>

        <a-select @change="handleDepartChange" :class="{'valid-error':validate_status2=='error'}" placeholder="请选择登录部门" style="margin-left:10px;width: 80%" dropdownClassName="language-box2-langValue9">
          <a-icon slot="suffixIcon" type="gold" />
          <a-select-option v-for="d in departList" :key="d.id" :value="d.orgCode">
            {{ d.departName }}
          </a-select-option>
        </a-select>
      </a-form-item>

    </a-form>
  </a-modal>
</template>

<script setup>
import { ref, computed } from 'vue'
import { getAction, putAction } from '@/api/manage'
import { USER_INFO } from '@/store/mutation-types'
import { useUserStore } from '@/stores/user'
import { notification } from 'ant-design-vue'

// 状态管理
const userStore = useUserStore()

// 定义事件
const emit = defineEmits(['success'])

// 响应式数据
const visible = ref(false)
const isMultiDepart = ref(false)
const departList = ref([])
const isMultiTenant = ref(false)
const tenantList = ref([])
const username = ref('')
const orgCode = ref('')
const tenant_id = ref('')
const validate_status1 = ref('')
const validate_status2 = ref('')

// 计算属性
const title = computed(() => {
  if (isMultiDepart.value && isMultiTenant.value) {
    return '请选择租户和部门'
  } else if (isMultiDepart.value && !isMultiTenant.value) {
    return '请选择部门'
  } else if (!isMultiDepart.value && isMultiTenant.value) {
    return '请选择租户'
  }
})

// 清除数据
const clear = () => {
  departList.value = []
  tenantList.value = []
  visible.value = false
  validate_status1.value = ''
  validate_status2.value = ''
}

// 处理部门
const bizDepart = (loginResult) => {
  const multi_depart = loginResult.multi_depart
  // 0:无部门 1:一个部门 2:多个部门
  if (multi_depart === 0) {
    notification.warn({
      message: '提示',
      description: '您尚未归属部门,请确认账号信息',
      duration: 3
    })
    isMultiDepart.value = false
  } else if (multi_depart === 2) {
    visible.value = true
    isMultiDepart.value = true
    departList.value = loginResult.departs
  } else {
    isMultiDepart.value = false
  }
}

// 处理租户
const bizTenant = (ids) => {
  if (!ids || ids.length === 0) {
    isMultiTenant.value = false
  } else if (ids.indexOf(',') < 0) {
    tenant_id.value = ids
    isMultiTenant.value = false
  } else {
    visible.value = true
    isMultiTenant.value = true
    getAction('/sys/tenant/queryList', { ids }).then(res => {
      tenantList.value = res.result
    })
  }
}

// 显示选择框
const show = (loginResult) => {
  clear()
  bizDepart(loginResult)

  // 使用localStorage替代Vue.ls
  const user = JSON.parse(localStorage.getItem(USER_INFO))
  username.value = user.username
  const ids = user.relTenantIds
  bizTenant(ids)

  if (visible.value === false) {
    userStore.saveTenant(tenant_id.value)
    emit('success')
  }
}

// 请求失败处理
const requestFailed = (err) => {
  notification.error({
    message: '登录失败',
    description: ((err.response || {}).data || {}).message || err.message || '请求出现错误，请稍后再试',
    duration: 4
  })
}

// 部门选择处理
const departResolve = () => {
  return new Promise((resolve, reject) => {
    if (isMultiDepart.value === false) {
      resolve()
    } else {
      const obj = {
        orgCode: orgCode.value,
        username: username.value
      }
      putAction('/sys/selectDepart', obj).then(res => {
        if (res.success) {
          const userInfo = res.result.userInfo
          // 使用localStorage替代Vue.ls
          localStorage.setItem(USER_INFO, JSON.stringify(userInfo))
          userStore.info = userInfo
          resolve()
        } else {
          requestFailed(res)
          userStore.Logout()
          reject()
        }
      })
    }
  })
}

// 确认选择
const selectOk = () => {
  if (isMultiTenant.value && !tenant_id.value) {
    validate_status1.value = 'error'
    return false
  }
  if (isMultiDepart.value && !orgCode.value) {
    validate_status2.value = 'error'
    return false
  }
  departResolve().then(() => {
    userStore.saveTenant(tenant_id.value)
    emit('success')
  }).catch(() => {
    console.log('登录选择出问题')
  })
}

// 租户变化处理
const handleTenantChange = (e) => {
  validate_status1.value = ''
  tenant_id.value = e
}

// 部门变化处理
const handleDepartChange = (e) => {
  validate_status2.value = ''
  orgCode.value = e
}

// 导出方法，供父组件调用
defineExpose({
  show
})
</script>

<style>
.language-box2-langValue9{
  min-width: 270px !important;
}
</style>
