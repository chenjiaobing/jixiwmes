<template>
  <j-modal
    :maskClosable="false"
    :width="1080"
    dialogClass="isFixHeight"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :disabled="true"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <busi-im-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :status="status"/>
  </j-modal>
</template>

<script>
  import BusiImForm from './BusiImDsfForm'
  export default {
    name: 'BusiImModal',
    components: {
      BusiImForm
    },
    data() {
      return {
        title: '',
        visible: false,
        disableSubmit: false,
        status: 0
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
