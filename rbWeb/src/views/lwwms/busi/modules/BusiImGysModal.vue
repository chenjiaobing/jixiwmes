<template>
  <j-modal
    :maskClosable="false"
    :width="1200"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    dialogClass="isFixHeight"
    :disabled="true"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <BusiImGysForm ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :status="status"/>
  </j-modal>
</template>

<script>
  import BusiImGysForm from './BusiImGysForm'
  export default {
    name: 'BusiImModal',
    components: {
      BusiImGysForm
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
          this.$refs.realForm.isDisabled = false
        })
      },
      edit (record) {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.edit(record)
          this.$refs.realForm.isDisabled = true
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
