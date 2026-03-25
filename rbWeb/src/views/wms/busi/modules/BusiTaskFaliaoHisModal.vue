<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <busi-task-faliao-his-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></busi-task-faliao-his-form>
  </j-modal>
</template>

<script>
import BusiTaskFaliaoHisForm from './BusiTaskFaliaoHisForm'
export default {
  name: 'BusiTaskFaliaoHisModal',
  components: {
    BusiTaskFaliaoHisForm
  },
  data() {
    return {
      title: '',
      width: 900,
      visible: false,
      disableSubmit: false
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
