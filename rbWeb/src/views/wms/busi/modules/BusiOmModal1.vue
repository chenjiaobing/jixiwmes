<template>
  <j-modal
    :title="$t('订单详情')"
    :maskClosable="false"
    :width="1280"
    dialogClass="isFixHeight"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <busi-om-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :flag="flag"/>
  </j-modal>
</template>

<script>
  import BusiOmForm from './BusiOmForm1'
  export default {
    name: 'BusiOmModal',
    components: {
      BusiOmForm
    },
    data() {
      return {
        title: '',
        visible: false,
        disableSubmit: false,
        omType: false,
        flag: 0
      }
    },
    methods: {
      // add () {
      //   this.visible=true
      //   this.$nextTick(()=>{
      //     // this.$refs.realForm.add();
      //     this.$refs.realForm.omType = this.omType;
      //   })
      // },
      details (record) {
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.detail(record)
          this.$refs.realForm.omType = this.omType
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
