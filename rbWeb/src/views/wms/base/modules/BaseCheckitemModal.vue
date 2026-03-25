<template>
  <j-modal
    :width="780"
    :visible="visible"
    :maskClosable="false"
    switchFullscreen
    @ok="handleOk"
    dialogClass="isFixHeight"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit,} }"
    @cancel="handleCancel">
    <base-checkitem-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"/>
  </j-modal>
</template>

<script>
  import BaseCheckitemForm from './BaseCheckitemForm'
  export default {
    name: 'BaseCheckitemModal',
    components: {
      BaseCheckitemForm
    },
    data() {
      return {
        title: '',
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
