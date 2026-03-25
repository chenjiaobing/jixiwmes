<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="1200"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <!-- <oms-sale-orders-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"/> -->
    <OmsOrderSeperForm ref="realForm" @ok="submitCallback" :disabled="disableSubmit" />
  </j-modal>
</template>

<script>

//   import OmsSaleOrdersForm from './OmsSaleOrdersForm'
  import OmsOrderSeperForm from './OmsOrderSeperForm'
  export default {
    name: 'OmsOrderSeperModel',
    components: {
    //   OmsSaleOrdersForm,
      OmsOrderSeperForm
    },
    data() {
      return {
        title: '',
        width: 800,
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
      show(e) {
        this.visible = true
      },
      close () {
        this.$emit('close')
        this.$refs.realForm.close()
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
