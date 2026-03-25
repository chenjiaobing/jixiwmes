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
    cancelText="关闭">
    <busi-gd-scan-log-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></busi-gd-scan-log-form>
  </j-modal>
</template>
<script>
  import BusiGdScanLogForm from './BusiGdScanLogForm'
  export default {
    name: 'BusiGdScanLogModal',
    components: {
      BusiGdScanLogForm
    },
    data () {
      return {
        title: '',
        width: 780,
        visible: false,
        disableSubmit: false
      }
    },
    methods: {
      add () {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.add()
        })
      },
      edit (record) {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.edit(record)
        })
      },
      close () {
        this.$emit('close')
        this.visible = false
      },
      handleOk () {
        this.$refs.realForm.submitForm()
      },
      submitCallback() {
        this.$emit('ok')
        this.visible = false
      },
      handleCancel () {
        this.close()
      }
    }
  }
</script>
