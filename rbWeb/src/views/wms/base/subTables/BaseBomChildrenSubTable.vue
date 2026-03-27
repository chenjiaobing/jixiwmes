<template>
  <a-table
    rowKey="id"
    size="middle"
    bordered
    :loading="loading"
    :columns="columns"
    :dataSource="dataSource"
    :pagination="true"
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
    name: 'BaseBomChildrenSubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
        description: 'BOM子件管理内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('序号'),
            align: 'center',
            dataIndex: 'seq',
          },
          // {
          //   title: this.$t('母件号1'),
          //   align: 'center',
          //   dataIndex: 'motherNo1',
          // },
          // {
          //   title: this.$t('母件号2'),
          //   align: 'center',
          //   dataIndex: 'motherNo2',
          // },
          // {
          //   title: this.$t('母件号3'),
          //   align: 'center',
          //   dataIndex: 'motherNo3',
          // },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'sonNo1',
          },
          {
            title: this.$t('物料中文名'),
            align: 'center',
            dataIndex: 'goodsZhName',
          },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'unit',
          },
          {
            title: this.$t('供应商编码'),
            align: 'center',
            dataIndex: 'zjSupplyNo'
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'zjSupply',
          },
          {
            title: this.$t('数量'),
            align: 'center',
            dataIndex: 'bomNum',
          },
          {
            title: this.$t('替代料1'),
            align: 'center',
            dataIndex: 'sonNo2',
          },
          {
            title: this.$t('替代料2'),
            align: 'center',
            dataIndex: 'sonNo3',
          },
          // {
          //   title: this.$t('物料英文名'),
          //   align: 'center',
          //   dataIndex: 'goodsEnName',
          // },
        ],
        url: {
          listByMainId: '/base/baseBom/queryBaseBomChildrenByMainId',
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
          id: record.seq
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
