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
    <oms-ecommerce-account-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></oms-ecommerce-account-form>
  </j-modal>
</template>

<script>

  import OmsEcommerceAccountForm from './OmsEcommerceAccountForm'
  export default {
    name: 'OmsEcommerceAccountModal',
    components: {
      OmsEcommerceAccountForm
    },
    data () {
      return {
        title: '',
        width: 1200,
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
        this.$refs.realForm.reset()
      },
      handleOk () {
        this.$refs.realForm.submitForm()
      },
      submitCallback() {
        this.$emit('ok')
        this.visible = false
      },
      handleCancel () {
        console.log(578979987)
        this.close()
      }
    }
  }
</script>
