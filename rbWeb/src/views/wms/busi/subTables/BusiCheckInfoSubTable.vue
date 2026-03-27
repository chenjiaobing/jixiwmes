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
    name: 'BusiCheckInfoSubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
        description: '检验明细内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('检验单号'),
            align: 'center',
            dataIndex: 'checkNo',
          },
          {
            title: this.$t('检验项目'),
            align: 'center',
            dataIndex: 'checkItem_dictText',
          },
          {
            title: this.$t('不良描述'),
            align: 'center',
            dataIndex: 'ngDesc',
          },
          {
            title: this.$t('不良数量'),
            align: 'center',
            dataIndex: 'ngNum',
          },
          {
            title: this.$t('检验人'),
            align: 'center',
            dataIndex: 'checkUser',
          },
          {
            title: this.$t('检验时间'),
            align: 'center',
            dataIndex: 'chexkTime',
          },
          {
            title: this.$t('附件ID'),
            align: 'center',
            dataIndex: 'fileId',
          },
          {
            title: this.$t('关联单号'),
            align: 'center',
            dataIndex: 'linkNo',
          },
          {
            title: this.$t('关联类型'),
            align: 'center',
            dataIndex: 'linkType_dictText',
          },
          {
            title: this.$t('关联行项目号'),
            align: 'center',
            dataIndex: 'linkLineItemNo',
          },
        ],
        url: {
          listByMainId: '/busi/busiCheckLog/queryBusiCheckInfoByMainId',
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
          id: record.checkNo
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
