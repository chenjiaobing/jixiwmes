<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="1180"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <busi-check-log-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :flag="getFlagInfo" />
  </j-modal>
</template>

<script>
  import BusiCheckLogForm from './BusiCheckLogForm'
  export default {
    name: 'BusiCheckLogModal',
    components: {
      BusiCheckLogForm
    },
    data() {
      return {
        title: '',
        visible: false,
        disableSubmit: false,
        getFlagInfo: false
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
        this.$refs.realForm.handleOk()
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

<style scoped>
</style>
