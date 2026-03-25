<template>
  <j-modal
    :title="title"
    :width="1080"
    :visible="visible"
    :maskClosable="false"
    switchFullscreen
    @ok="handleOk"
    okText="处理异常"
    :confirm-loading="confirmLoading"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <busi-unnormal-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :flag="getFlagInfo"/>
  </j-modal>
</template>

<script>
import BusiUnnormalForm from './BusiUnnormalForm'
  export default {
    name: 'BusiUnnormalModal',
    components: {
      BusiUnnormalForm
    },
    data() {
      return {
        title: '',
        visible: false,
        disableSubmit: false,
        confirmLoading: false,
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
        this.confirmLoading = true
        this.$refs.realForm.handleOk()
      },
      submitCallback() {
        this.$emit('ok')
        this.visible = false
        this.confirmLoading = false
      },
      handleCancel () {
        this.close()
      }
    }
  }
</script>

<style scoped>
</style>
