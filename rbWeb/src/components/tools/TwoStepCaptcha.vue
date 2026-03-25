<template>
  <!-- 两步验证 -->
  <a-modal
    centered
    :open="visible"
    @cancel="handleCancel"
    @ok="handleStepOk"
    :mask-closable="false"
  >
    <template #title>
      <div :style="{ textAlign: 'center' }">两步验证</div>
    </template>
    <template #footer>
      <div :style="{ textAlign: 'center' }">
        <a-button @click="handleCancel">返回</a-button>
        <a-button type="primary" :loading="stepLoading" @click="handleStepOk">
          继续
        </a-button>
      </div>
    </template>

    <a-spin :spinning="stepLoading">
      <a-form ref="formRef" layout="vertical">
        <div class="step-form-wrapper">
          <p style="text-align: center" v-if="!stepLoading">请在手机中打开 Google Authenticator 或两步验证 APP<br />输入 6 位动态码</p>
          <p style="text-align: center" v-else>正在验证..<br/>请稍后</p>
          <a-form-item
            :style="{ textAlign: 'center' }"
            name="stepCode"
            :rules="[{ required: true, message: '请输入 6 位动态码!', pattern: /^\d{6}$/, len: 6 }]"
          >
            <a-input
              v-model:value="stepCode"
              :style="{ textAlign: 'center' }"
              @keyup.enter="handleStepOk"
              placeholder="000000"
            />
          </a-form-item>
          <p style="text-align: center">
            <a @click="onForgeStepCode">遗失手机?</a>
          </p>
        </div>
      </a-form>
    </a-spin>
  </a-modal>
</template>

<script setup>
import { ref } from 'vue'
import { message } from 'ant-design-vue'

// 定义props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

// 定义事件
const emit = defineEmits(['success', 'cancel', 'error'])

// 响应式数据
const stepLoading = ref(false)
const formRef = ref(null)
const stepCode = ref('')

// 处理继续按钮点击
const handleStepOk = async () => {
  if (!formRef.value) return

  try {
    stepLoading.value = true
    await formRef.value.validate()

    // 模拟验证过程
    setTimeout(() => {
      stepLoading.value = false
      emit('success', { values: { stepCode: stepCode.value } })
      // 重置表单
      stepCode.value = ''
    }, 2000)
  } catch (err) {
    stepLoading.value = false
    emit('error', { err })
  }
}

// 处理取消按钮点击
const handleCancel = () => {
  emit('cancel')
  // 重置表单
  stepCode.value = ''
}

// 处理遗失手机
const onForgeStepCode = () => {
  message.info('请联系管理员重置两步验证')
}
</script>
<style lang="less">
  .step-form-wrapper {
    margin: 0 auto;
    width: 80%;
    max-width: 400px;
  }
</style>
