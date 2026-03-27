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
    <busi-task-yueku-his-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></busi-task-yueku-his-form>
  </j-modal>
</template>

<script>
import BusiTaskYuekuHisForm from './BusiTaskYuekuHisForm'
export default {
  name: 'BusiTaskYuekuModal',
  components: {
    BusiTaskYuekuHisForm
  },
  data() {
    return {
      title: '',
      width: 1000,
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
    edit(record) {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.edit(record)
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
