<template>
  <a-card :bordered="false" >
      <a-form layout="inline"   @keyup.enter.native="searchQuery">
        <a-form-item :label="$t('袋号')">
          <a-input :placeholder="$t('请输扫描单号')" v-model="value" ref="aInput"></a-input>
        </a-form-item>
      </a-form>
      <a-table headingCode=""
        ref="table"
        size="middle"
        :scroll="{ x: true }"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
      <template slot="action" slot-scope="text, record">
        <a @click="handleDetail(record)">{{$t('详情')}}</a>
      </template>
      </a-table>
      <div class="but">
        <a-button>{{$t('重置')}}</a-button>
        <a-button type="primary" @click="save">出库</a-button>
      </div>
  </a-card>
</template>
<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { getAction, postAction } from '@/api/manage'
export default {
name: 'BusiSortOut',
components: {},
mixins: [JeecgListMixin, mixinDevice],
data() {
  return {
    value: '',
    dataSource: [],
    url:{list: ''},
    columns: [
      {
        title: this.$t('操作'),
        dataIndex: 'action',
        align: 'center',
        fixed:'left',
        scopedSlots: { customRender: 'action' },
      },
      {
        title: this.$t('袋号'),
        align: 'center',
        dataIndex: 'scanType1',
      },
      {
        title: this.$t('面单数量'),
        align: 'center',
        dataIndex: 'scanType2',
      },
      {
        title: this.$t('总重量'),
        align: 'center',
        dataIndex: 'scanType3',
      },
    ],
  }
},
mounted() {
  this.focus()
},

methods: {
  searchQuery() { 
      //模拟数据
      if(this.value) {
        let arr = []
        arr = test.chuku
        arr.map((item,index)=>{
          if(item.scanType1 == this.value) {
            if(!this.dataSource.some(i => i.id === item.id )) {
              this.dataSource.push(item)
              this.value = ''
              this.focus()
            }
          }
        })
      }  

      // 发送请求
      // if(this.value) {
      //   getAction('',{}).then(res => {
      //     if(res.data.results.records.length > 0) {
      //       if(!this.dataSource.some(item => item.id === res.data.results.records[0].id )) {
      //         this.dataSource.push(res.data.results.records[0])
      //         this.value = ''
      //         this.focus()
      //       }
      //     }
      //   })
      // }   

  },
  focus() {
      this.$nextTick(()=>{
        this.$refs.aInput.focus()
      })
  },
  save() {
      // 模拟数据
      this.$message.success('出库完成')
      this.value = ''
      this.focus()
      this.dataSource = []

      // 保存接口
      // postAction('',{}).then(res => {
      //   if(res.success) {
      //     this.$message.success(res.message)
      //     this.value1 = ''
      //     this.value2 = ''
      //     this.focus(1)
      //     this.dataSource = []
      //   }
      // })
    
    },
}
}
</script>
<style scoped lang="less">
  @import '~@assets/less/common.less';
  .ant-table-row-cell-break-word {
    text-align: center;
  }
  ::v-deep.ant-card-Render {
    .ant-card-body {
      padding: 0;
    }
  }
  .a_tree_div{
    width: 100%;
    height: 500px;
    overflow: auto;
  }
  .but{
    width: 150px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  </style>
