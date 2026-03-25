<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :ok-text="title1"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <base-goods-supply-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" :flag="flag"></base-goods-supply-form>
    <busi-unnormal-modal ref="modalForm" @ok="modalFormOk"/>
  </j-modal>
</template>

<script>
import BaseGoodsSupplyForm from './BaseGoodsSupplyForm'
import BusiUnnormalModal from '../../busi/modules/BusiUnnormalModal'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
export default {
  name: 'BaseGoodsSupplyModal',
  mixins: [JeecgListMixin],
  components: {
    BaseGoodsSupplyForm,
    BusiUnnormalModal
  },
  data() {
    return {
      title: '',
      width: 780,
      visible: false,
      disableSubmit: false,
      flag: false,
      title1: '确定',
      dataObj: {},
      eachBoxNum: '',
      record: {}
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
      this.$nextTick(() => {
        this.$refs.realForm.edit(record)
      })
    },
    edit1(record, obj) {
        console.log(record, obj, '我是拿过来的数据')
        this.dataObj = obj
        this.record = record
        this.visible = true
        this.$nextTick(() => {
          this.$refs.realForm.edit(record)
        })
      },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      if (this.title1 == '下一步') {
        this.$refs.realForm.submitForm(true)
        this.$refs.modalForm.edit(this.dataObj)
        this.$refs.modalForm.title = '处理异常'
        this.$refs.modalForm.disableSubmit = false
        this.$refs.modalForm.getFlagInfo = true
      } else {
        this.$refs.realForm.submitForm()
      }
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
