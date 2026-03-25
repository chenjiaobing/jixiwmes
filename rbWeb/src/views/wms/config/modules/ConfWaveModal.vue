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
    <conf-wave-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></conf-wave-form>
  </j-modal>
</template>

<script>
import ConfWaveForm from './ConfWaveForm'
export default {
  name: 'ConfWaveModal',
  components: {
    ConfWaveForm
  },
  data() {
    return {
      title: '波次',
      width: 950,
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
    submitCallback(e) {
      this.$emit('ok', e)
      this.visible = false
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>
