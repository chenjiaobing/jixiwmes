<template>
  <a-table
    rowKey="id"
    size="middle"
    bordered
    :loading="loading"
    :columns="columns"
    :dataSource="dataSource"
    :pagination="false"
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

  </a-table>
</template>

<script>
  import { getAction } from '@api/manage'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'

  export default {
    name: 'BusiPoISubTable',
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
        description: '采购订单详情内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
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
            title: this.$t('订单数量'),
            align: 'center',
            dataIndex: 'poNum',
          },
          // {
          //   title: this.$t('单位'),
          //   align: 'center',
          //   dataIndex: 'unit',
          // },
          {
            title: this.$t('批次'),
            align: 'center',
            dataIndex: 'batchNo',
          },
          // {
          //   title: this.$t('是否退货'),
          //   align: 'center',
          //   dataIndex: 'isReturn_dictText'
          // },
          // {
          //   title: this.$t('状态'),
          //   align: 'center',
          //   dataIndex: 'status_dictText'
          // },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark',
          },
        ],
        url: {
          listByMainId: '/busi/busiPoH/queryBusiPoIByMainId',
        },
      }
    },
    watch: {
      record: {
        immediate: true,
        handler() {
          if (this.record != null) {
            this.loadData(this.record)
          }
        }
      }
    },
    methods: {

      loadData(record) {
        this.loading = true
        this.dataSource = []
        getAction(this.url.listByMainId, {
          id: record.poNo
        }).then((res) => {
          if (res.success) {
            this.dataSource = res.result.records
          }
        }).finally(() => {
          this.loading = false
        })
      },

    },
  }
</script>

<style scoped>

</style>
