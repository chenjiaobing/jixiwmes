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
    <oms-goods-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"/>
  </j-modal>
</template>

<script>
  import { changeUnit } from '@/utils/util'
  import OmsGoodsForm from './OmsGoodsForm'

  export default {
    name: 'OmsGoodsModal',
    components: {
      OmsGoodsForm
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
      close () {
        this.$emit('close')
        this.visible = false
      },
      handleOk () {
        this.$refs.realForm.handleOk2()
        // 单位换算
        const model = this.$refs.realForm.model
        // model.omsLongs = 200

        // 单位换算
        const lengthUnit = this.$store.state.app.lengthUnit
        const weightUnit = this.$store.state.app.weightUnit
        changeUnit(model.omsLongs, lengthUnit, 'CM').then((res) => {
          console.log(res, 'ok')
          model.omsLongs = res
        })
        // changeUnit(model.omsWidths,lengthUnit,'cm').then((res) => {
        //   model.omsWidths = res
        // })
        // changeUnit(model.omsHeighs,lengthUnit,'cm').then((res) => {
        //   model.omsHeighs = res
        // })
        // changeUnit(model.omsSuttle,weightUnit,'kg').then((res) => {
        //   model.omsSuttle = res
        // })
        // console.log(this.$refs.realForm.model,99999)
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
