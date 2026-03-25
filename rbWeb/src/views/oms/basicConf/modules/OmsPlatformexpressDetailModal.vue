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
    <oms-platformexpress-detail-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></oms-platformexpress-detail-form>
  </j-modal>
</template>

<script>

  import OmsPlatformexpressDetailForm from './OmsPlatformexpressDetailForm'
  export default {
    name: 'OmsPlatformexpressDetailModal',
    components: {
      OmsPlatformexpressDetailForm
    },
    data () {
      return {
        title: '',
        width: 1000,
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
