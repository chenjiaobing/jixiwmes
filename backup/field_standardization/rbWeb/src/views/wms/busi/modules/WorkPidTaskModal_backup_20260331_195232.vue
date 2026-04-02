<template>
    <j-modal
      :title="title"
      :width="width"
      :visible="visible"
      :maskClosable="false"
      switchFullscreen
      @ok="handleOk"
      :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
      @cancel="close"
    >
    <a-table headingCode="BusiWorkList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :loading="disableSubmit"
        :columns="columns"
        :dataSource="list"
      >
      <template slot="input" slot-scope="text, record">
        <input type="number" require=true name="" id="" v-model="record.query01">
        </template>
    </a-table>
    </j-modal>
  </template>

  <script>
  import { getAction,postAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

  export default {
    name: 'WorkPidTaskModal',
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        title: '生成配料单',
        width: 1200,
        visible: false,
        disableSubmit: false,
        list: {},
        columns:[
          {
            title: this.$t('ID'),
            align: 'center',
            dataIndex: 'id',
          },
          {
            title: this.$t('加工编号'),
            align: 'center',
            dataIndex: 'workNo',
          },
          {
            title: this.$t('加工件号'),
            align: 'center',
            dataIndex: 'workGoodsNo',
          },
          {
            title: this.$t('件号名称'),
            align: 'center',
            dataIndex: 'goodsName',
          },
          {
            title: this.$t('加工数量'),
            align: 'center',
            dataIndex: 'planNum',
          },
          {
            title: this.$t('未配料数量'),
            align: 'center',
            dataIndex: 'clearNum',
          },
          {
            title: this.$t('本次配料数量'),
            align: 'center',
            dataIndex: 'query01',

            scopedSlots: { customRender: 'input' },
          },
        ]
      }
    },
    methods: {
      show(e) {
        this.visible = true
        this.list=[];
        this.list = JSON.parse(JSON.stringify(e))
      },
      handleOk(){
          this.Ids = []
          let i = 0
          this.list.map((item,index)=>{
            if(!item.query01 || (Number(item.query01) > Number(item.wqPlanNum))){
                i = item.id
            }
          })
          if(i != 0){
            return this.$message.error("本次配料数量不能大于未配料数量")
          }
          this.list.forEach((item) => {
            let choseId = {
              id: item.id,
              query01:item.query01,
              query02:item.clearNum
            }
            this.Ids.push(choseId)
          })
        var that = this
        that.$confirm({
          title: this.$t('确认操作'),
          content: this.$t('是否生成配料任务?'),
          onOk: function() {
            that.disableSubmit = true
            postAction(`/busi/busiWork/BatchPld`, {
              list01: that.Ids,
              sourceType: 'PLD'
            }).then((res) => {
              if (res.success) {
                that.disableSubmit = false
                that.$message.success(res.message)
                that.$emit("ok")
                that.visible = false;
              } else {
                that.disableSubmit = false
                that.$message.error(res.message)
              }
            })
          }
        })


      },
      close() {
        this.list = {}
        this.visible = false
      },
    }
  }
  </script>

  <style lang="less" scoped>
  </style>