<template>
  <e-table
    rowKey="id"
    headingCode="BusiProcessInfoSubtable"
    size="small"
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
  name: 'BusiProcessInfoSubTable',
  mixins: [JeecgListMixin],
  props: {
    record: {
      type: Object,
      default: null,
    }
  },
  data() {
    return {
      description: '工艺详细内嵌列表',
      disableMixinCreated: true,
      loading: false,
      dataSource: [],
      columns: [

        {
          title: this.$t('订单号'),
          align: 'center',
          dataIndex: 'query01',
        },
        {
          title: this.$t('工序'),
          align: 'center',
          dataIndex: 'query02',
        },
        {
          title: this.$t('工厂'),
          align:"center",
          dataIndex: 'query03'
        },
        {
          title: this.$t('工作中心'),
          align:"center",
          dataIndex: 'query04'
        },
        {
          title: this.$t('工作中心描述'),
          align: 'center',
          dataIndex: 'query05',
        },
        {
          title: this.$t('数量'),
          align: 'center',
          dataIndex: 'query06',
        },
        {
          title: this.$t('二维码'),
          align: 'center',
          dataIndex: 'query07',
        },
        // {
        //   title: this.$t('工序'),
        //   align: 'center',
        //   dataIndex: 'query08',
        // },
        // {
        //   title: this.$t('工序'),
        //   align: 'center',
        //   dataIndex: 'query09',
        // },
        // {
        //   title: this.$t('工序'),
        //   align: 'center',
        //   dataIndex: 'query10',
        // },
      ],
      url: {
        listByMainId: '/busi/busiWork/queryBusiProcessInfoByMainId',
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
        id: record.workNo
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
