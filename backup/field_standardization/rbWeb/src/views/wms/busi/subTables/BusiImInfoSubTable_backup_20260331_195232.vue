<template>
  <e-table  headingCode="BusiImInfoSubTable"
    rowKey="id"
    size="middle"
    bordered
    :loading="loading"
    :columns="columns"
    :dataSource="dataSource"
    @change="handleTableChange"
    :pagination="ipagination"
  >

    <template slot="htmlSlot" slot-scope="text">
      <div v-html="text"></div>
    </template>

    <template slot="imgSlot" slot-scope="text">
      <div style="font-size: 12px;font-style: italic;">
        <span v-if="!text">{{$t('无图片')}}</span>
        <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;"/>
      </div>
    </template>

    <template slot="fileSlot" slot-scope="text">
      <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
      <a-button
              v-else
              ghost
              type="primary"
              icon="download"
              size="small"
              @click="downloadFile(text)"
      >
        <span>{{$t('下载')}}</span>
      </a-button>
    </template>

    <template slot="action" slot-scope="text, record">
      <a-popconfirm title="确认删除吗?" @confirm="quxiaoyuyue(record.imNo,record.lineItemNo)">
        <a>{{ $t('删除行项目') }}</a>
      </a-popconfirm>
    </template>
  </e-table>
</template>

<script>
  import { getAction } from '@api/manage'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'

  export default {
    name: 'BusiImInfoSubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        description: '入库详细表内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' },
        },
          {
            title: this.$t('收货计划单号'),
            align: 'center',
            dataIndex: 'imNo',
          },
          {
            title: this.$t('采购订单号'),
            align: 'center',
            dataIndex: 'attr5',
          },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'goodsNo',
          },
          {
            title: this.$t('物料名称'),
            align: 'center',
            dataIndex: 'goodsName',
          },
          {
            title: this.$t('生产批次'),
            align: 'center',
            dataIndex: 'batchNo',
          },
          {
            title: this.$t('计划数量'),
            align: 'center',
            dataIndex: 'planNum',
          },
          {
            title: this.$t('来料类型'),
            align: 'center',
            dataIndex: 'imGoodsType_dictText',
          },
          {
            title: this.$t('每箱数量'),
            align: 'center',
            // dataIndex: 'boxNumUnit',
            dataIndex: 'boxNum',
          },
          {
            title: this.$t('物料单位'),
            align: 'center',
            dataIndex: 'unit',
          },
          {
            title: this.$t('检验类型'),
            align: 'center',
            // dataIndex: 'isSongjian_dictText',
            dataIndex: 'mianjianType_dictText',
          },
          // {
          //   title: this.$t('实际数量'),
          //   align: 'center',
          //   dataIndex: 'actNum',
          // },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark',
          },
          {
            title: this.$t('是否退货'),
            align: 'center',
            dataIndex: 'isReturn_dictText',
          },
          {
            title: this.$t('是否盛具回空'),
            align: 'center',
            dataIndex: 'isEmptyContainer_dictText',
          },
          
          // {
          //   title: this.$t('行项目号'),
          //   align: 'center',
          //   dataIndex: 'lineItemNo',
          // },
        ],
        url: {
          list: '/busi/busiIm/queryBusiImInfoByMainId1',
        },
        mainId:''
      }
    },
    watch: {
      record: {
        immediate: true,
        handler() {
          if (this.record != null) {
            this.mainId = this.record.imNo
            this.loadData(1,this.record)
          }
        }
      }
    },
    methods: {
      quxiaoyuyue(imNo,lineItemNo) {
      getAction(`/busi/busiTaskIm/updateTaskStatus`, {
        imNo: imNo,
        lineItemNo: lineItemNo
      }).then((res) => {
        if (res.success) {
          this.$emit("loadOk")
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
     loadData(arg,record) {
      if(!this.url.list){
        this.$message.error("请设置url.list属性!")
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      params.id = this.mainId
      this.loading = true
      getAction(this.url.list, params).then(res => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
     },

    },
  }
</script>

<style scoped>

</style>
