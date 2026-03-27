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
    <busi-mes-join-epc-list ref="realList"></busi-mes-join-epc-list>
  </j-modal>
</template>

<script>

  import BusiMesJoinEpcList from '../BusiMesJoinEpcList'
  export default {
    name: 'BusiMesJoinEpcModalList',
    components: {
      BusiMesJoinEpcList
    },
    data () {
      return {
        title:'',
        width:1024,
        visible: false,
        disableSubmit: false,
        mainId:''
      }
    },
    methods: {
      list (record) {
        this.visible=true
        this.mainId = record.mesNo
        this.vin = record.vsnCode
        this.$nextTick(()=>{
          this.$refs.realList.mainId = this.mainId
          this.$refs.realList.loadData()
        })
      },
      close () {
        this.$emit('close');
        this.visible = false;
        this.$refs.realList.mainId = ''
        this.$refs.realList.onClearSelected()
      },
      handleOk () {
        
      },
      handleCancel () {
        this.close()
      }
    }
  }
</script>
