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
    name: 'BasePdaTaskConfSonSubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
        description: '任务配置表子内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('操作类型'),
            align: 'center',
            dataIndex: 'operType',
          },
          {
            title: this.$t('名称'),
            align: 'center',
            dataIndex: 'operName',
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark',
          },
          {
            title: this.$t('SQL'),
            align: 'center',
            dataIndex: 'querySql',
          },
          {
            title: this.$t('参数1'),
            align: 'center',
            dataIndex: 'query01',
          },
          {
            title: this.$t('参数2'),
            align: 'center',
            dataIndex: 'query02',
          },
          {
            title: this.$t('参数3'),
            align: 'center',
            dataIndex: 'query03',
          },
          {
            title: this.$t('参数4'),
            align: 'center',
            dataIndex: 'query04',
          },
          {
            title: this.$t('参数5'),
            align: 'center',
            dataIndex: 'query05',
          },
          {
            title: this.$t('参数6'),
            align: 'center',
            dataIndex: 'query06',
          },
          {
            title: this.$t('参数7'),
            align: 'center',
            dataIndex: 'query07',
          },
          {
            title: this.$t('参数8'),
            align: 'center',
            dataIndex: 'query08',
          },
          {
            title: this.$t('参数9'),
            align: 'center',
            dataIndex: 'query09',
          },
          {
            title: this.$t('参数10'),
            align: 'center',
            dataIndex: 'query10',
          },
        ],
        url: {
          listByMainId: '/base/basePdaTaskConf/queryBasePdaTaskConfSonByMainId',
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
          id: record.id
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
