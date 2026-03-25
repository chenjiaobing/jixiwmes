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
    <busi-attch-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></busi-attch-form>
  </j-modal>
</template>

<script>
import BusiAttchForm from './BusiAttchForm'
export default {
  name: 'BusiAttchModal',
  components: {
    BusiAttchForm
  },
  data() {
    return {
      title: '',
      width: 780,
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
    edit(record, type) {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.edit(record, type)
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
