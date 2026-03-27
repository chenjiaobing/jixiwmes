<template>
  <e-table
    rowKey="id"
    headingCode="BusiWorkLogInfoSubtable"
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
    name: 'BusiWorkLogInfoSubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
        description: '工单操作记录内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [

          {
            title: this.$t('加工编号'),
            align: 'center',
            dataIndex: 'workNo',
          },
          {
            title: this.$t('工序名称'),
            align: 'center',
            dataIndex: 'workSeqName',
          },
          {
            title: this.$t('开始操作类型'),
            align:"center",
            dataIndex: 'workBeginType'
          },
          {
            title: this.$t('结束操作类型'),
            align:"center",
            dataIndex: 'workEndType'
          },
          {
            title: this.$t('机台编号'),
            align: 'center',
            dataIndex: 'macNo',
          },
          {
            title: this.$t('机器储位'),
            align: 'center',
            dataIndex: 'macBin',
          },
          {
            title: this.$t('开始操作时间'),
            align: 'center',
            dataIndex: 'workBeginTime',
          },
          {
            title: this.$t('结束操作时间'),
            align: 'center',
            dataIndex: 'workEndTime',
          },
          {
            title: this.$t('操作人'),
            align: 'center',
            dataIndex: 'workUserName',
          },
          {
            title: this.$t('良品数量'),
            align: 'center',
            dataIndex: 'query19',
          },
          {
            title: this.$t('不良品数量'),
            align: 'center',
            dataIndex: 'query20',
          },
          {
            title: this.$t('预留项目1'),
            align: 'center',
            dataIndex: 'query11',
          },
          {
            title: this.$t('预留项目2'),
            align: 'center',
            dataIndex: 'query12',
          },
          {
            title: this.$t('预留项目3'),
            align: 'center',
            dataIndex: 'query13',
          },
        ],
        url: {
          listByMainId: '/busi/busiWork/queryBusiWorkLogInfoByMainId',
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
