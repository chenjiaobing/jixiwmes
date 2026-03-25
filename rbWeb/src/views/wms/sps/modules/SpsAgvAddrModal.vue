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
    <sps-agv-addr-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></sps-agv-addr-form>
  </j-modal>
</template>

<script>

  import SpsAgvAddrForm from './SpsAgvAddrForm'
  export default {
    name: 'SpsAgvAddrModal',
    components: {
      SpsAgvAddrForm
    },
    data () {
      return {
        title: '',
        width: 1024,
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
