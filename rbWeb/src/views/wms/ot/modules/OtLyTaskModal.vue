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
    <ot-ly-task-form
      ref="realForm"
      @ok="submitCallback"
      :disabled="disableSubmit"
      :flag="getFlagInfo"
    ></ot-ly-task-form>
  </j-modal>
</template>

<script>
import OtLyTaskForm from './OtLyTaskForm'
export default {
  name: 'OtLyTaskModal',
  components: {
    OtLyTaskForm
  },
  data() {
    return {
      title: '',
      width: 780,
      visible: false,
      disableSubmit: false,
      getFlagInfo: false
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
