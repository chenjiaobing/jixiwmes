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
    :cancelText="$t('关闭')">
    <busi-stock-trim-log-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></busi-stock-trim-log-form>
  </j-modal>
</template>

<script>

  import BusiStockTrimLogForm from './BusiStockTrimLogForm'
  export default {
    name: 'BusiStockTrimLogModal',
    components: {
      BusiStockTrimLogForm
    },
    data () {
      return {
        title: '',
        width: 1040,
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
