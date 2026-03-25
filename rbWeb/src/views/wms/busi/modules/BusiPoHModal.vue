<template>
  <j-modal
    :maskClosable="false"
    :width="1080"
    :visible="visible"
    dialogClass="isFixHeight"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <busi-po-h-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :status="status" :activeAdd="activeAdd"/>
  </j-modal>
</template>

<script>
  import BusiPoHForm from './BusiPoHForm'
  export default {
    name: 'BusiPoHModal',
    components: {
      BusiPoHForm
    },
    data() {
      return {
        title: '',
        visible: false,
        disableSubmit: false,
        status: '',
        activeAdd: null
      }
    },
    methods: {
      add () {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.add()
          this.activeAdd = false
        })
      },
      edit (record) {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.edit(record)
          this.activeAdd = true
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
