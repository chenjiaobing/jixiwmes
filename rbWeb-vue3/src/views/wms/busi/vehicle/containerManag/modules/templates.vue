<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <busi-vehicle-conta-form ref="containerForm" @ok="submitCallback" :disabled="disableSubmit"></busi-vehicle-conta-form>
  </j-modal>
</template>
<script>
import busiVehicleContaForm from './index.vue'
export default {
  name: 'templatesForm',
  components: { busiVehicleContaForm },
  data() {
    return {
      title: '',
      width: 850,
      visible: false,
      disableSubmit: false,
    }
  },
  // 计算属性
  computed: {},
  watch: {},
  mounted() {},
  methods: {
    add() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.containerForm.add()
      })
    },
    edit(record) {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.containerForm.edit(record)
      })
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.$refs.containerForm.submitForm()
    },
    submitCallback() {
      this.$emit('ok')
      this.visible = false
    },
    handleCancel() {
      this.close()
    },
  },
}
</script>
<style lang="scss" scoped></style>

