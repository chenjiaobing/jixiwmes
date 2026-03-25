<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel"
    cancelText="关闭">
    <busi-mes-join-epc-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></busi-mes-join-epc-form>
  </j-modal>
</template>

<script>

  import BusiMesJoinEpcForm from './BusiMesJoinEpcForm'
  export default {
    name: 'BusiMesJoinEpcModal',
    components: {
      BusiMesJoinEpcForm
    },
    data () {
      return {
        title: '',
        width: 1024,
        visible: false,
        disableSubmit: false,
        mesNo: ''
      }
    },
    methods: {
      add () {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.add(this.mesNo, this.vin)
        })
      },
      edit (record) {
        record.mesNo = this.mesNo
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
