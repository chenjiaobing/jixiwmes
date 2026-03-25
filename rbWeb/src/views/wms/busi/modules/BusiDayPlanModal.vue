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
    <busi-day-plan-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></busi-day-plan-form>
  </j-modal>
</template>

<script>
import BusiDayPlanForm from './BusiDayPlanForm'
export default {
  name: 'BusiDayPlanModal',
  components: {
    BusiDayPlanForm
  },
  data() {
    return {
      title: '',
      width: 980,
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
      //  console.log(5555)
      if (!record.arriDate) {
        console.log(record, 33333)
        let today = new Date()
        const dd = String(today.getDate()).padStart(2, '0')
        const mm = String(today.getMonth() + 1).padStart(2, '0')
        const yyyy = today.getFullYear()
        today = `${yyyy}-${mm}-${dd} 00:00:00`
        record.arriDate = today
      }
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
