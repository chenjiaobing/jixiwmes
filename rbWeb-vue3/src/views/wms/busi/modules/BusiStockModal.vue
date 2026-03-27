<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit1} }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <busi-stock-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :status="status"></busi-stock-form>
  </j-modal>
</template>

<script>
import BusiStockForm from './BusiStockForm'
export default {
  name: 'BusiStockModal',
  components: {
    BusiStockForm
  },
  data() {
    return {
      title: '',
      width: 780,
      visible: false,
      disableSubmit: false,
      disableSubmit1: false,
      status: 1
    }
  },
  methods: {
    add() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.add()
      })
    },
    edit(record) {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.edit(record)
      })
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.$refs.realForm.submitForm()
    },
    submitCallback() {
      this.$emit('ok')
      this.visible = false
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>
