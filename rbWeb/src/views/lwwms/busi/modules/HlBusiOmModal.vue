<template>
  <j-modal
    :maskClosable="false"
    :width="1080"
    dialogClass="isFixHeight"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <hl-busi-om-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :flag="flag"/>
  </j-modal>
</template>

<script>
  import HlBusiOmForm from './HlBusiOmForm'
  export default {
    name: 'HlBusiOmModal',
    components: {
      HlBusiOmForm
    },
    data() {
      return {
        title: '',
        visible: false,
        disableSubmit: false,
        omType: false,
        flag: 0
      }
    },
    methods: {
      add () {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.add()
          this.$refs.realForm.omType = this.omType
          this.$refs.realForm.isDisabled = false
        })
      },
      edit (record) {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.edit(record)
          this.$refs.realForm.omType = this.omType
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
