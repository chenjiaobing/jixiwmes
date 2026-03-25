<template>
  <j-modal
    :maskClosable="false"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <BusiDayPlanForm2 ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></BusiDayPlanForm2>
  </j-modal>
</template>

<script>
import BusiDayPlanForm2 from './BusiDayPlanForm2'
export default {
  name: 'BusiDayPlanModal',
  components: {
    BusiDayPlanForm2
  },
  data() {
    return {
      title: '',
      width: 1100,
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
      console.log(record, 33333)
      let today = new Date()
      const dd = String(today.getDate()).padStart(2, '0')
      const mm = String(today.getMonth() + 1).padStart(2, '0')
      const yyyy = today.getFullYear()
      today = `${yyyy}-${mm}-${dd} 00:00:00`
      record.arriDate = today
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
