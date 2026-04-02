<template>
  <e-table
    headingCode="BusiOmInfoSubTable"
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

  </e-table>
</template>

<script>
  import { getAction } from '@api/manage'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'

  export default {
    name: 'BusiOmInfoSubTable',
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
        description: '出库明细表内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('出库单号'),
            align: 'center',
            dataIndex: 'omNo',
          },
          {
            title: this.$t('是否已生成发料'),
            align: 'center',
            dataIndex: 'isGenerate_dictText',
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
            title: this.$t('计划数量'),
            align: 'center',
            dataIndex: 'planNum',
          },
          {
            title: this.$t('已生成数量'),
            align: 'center',
            dataIndex: 'genNum',
          },
          {
            title: this.$t('供应商代码'),
            align: 'center',
            dataIndex: 'suplyCode',
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'suplyName',
          },
          {
            title: this.$t('生产日期'),
            align: 'center',
            dataIndex: 'batchNo',
          },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'unit',
          },
          {
            title: this.$t('完成数量'),
            align: 'center',
            dataIndex: 'completeNum',
          },
          {
            title: this.$t('状态'),
            align: 'center',
            dataIndex: 'status',
          },
          {
            title: this.$t('行项目号'),
            align: 'center',
            dataIndex: 'lineItemNo',
          },
          {
            title: this.$t('库存唯一编号'),
            align: 'center',
            dataIndex: 'uniqueNo',
          },
          {
            title: this.$t('关联单号'),
            align: 'center',
            dataIndex: 'linkNo',
          },
          {
            title: this.$t('binv'),
            align: 'center',
            dataIndex: 'binv',
          },
          {
            title: this.$t('物料类型'),
            align: 'center',
            dataIndex: 'imGoodsType_dictText',
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark',
          },
          {
            title: this.$t('预留项目'),
            align: 'center',
            dataIndex: 'attr2',
          },
        ],
        url: {
          listByMainId: '/busi/busiOm/queryBusiOmInfoByMainId',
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
          id: record.omNo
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
