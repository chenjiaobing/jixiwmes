<template>
  <j-modal
    :maskClosable="false"
    :width="880"
    :visible="visible"
    switchFullscreen
    dialogClass="isFixHeight"
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel">
    <base-user-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"/>
  </j-modal>
</template>

<script>
  import BaseUserForm from './BaseUserForm'
  export default {
    name: 'BaseUserModal',
    components: {
      BaseUserForm
    },
    data() {
      return {
        title: '',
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
          if (!record.selectedRole) { // 如果返回的值为空，为了不让它显示一个空块，将空值改为undefined
            record.selectedRole = undefined
          }
          this.$refs.realForm.edit(record)
        })
      },
      close () {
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
