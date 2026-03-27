<template>
  <a-table
    rowKey="id"
    size="middle"
    bordered
    height="195px"
    :loading="loading"
    :columns="columns"
    :dataSource="dataSource"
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

  </a-table>
</template>

<script>
  import { getAction } from '@api/manage'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'

  export default {
    name: 'BaseContainerTypeSubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
        description: '盛具子表内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('盛具编码'),
            align: 'center',
            dataIndex: 'containerNo',
          },
          {
            title: this.$t('电子标签ID'),
            align: 'center',
            dataIndex: 'rfid',
          },
          {
            title: this.$t('是否有效'),
            align: 'center',
            // dataIndex: 'isActive_dictText'
            dataIndex: 'isActive'
          },
                    {
            title: this.$t('是否使用'),
            align: 'center',
            // dataIndex: 'isUse_dictText'
            dataIndex: 'isUse'
          },
          {
            title: this.$t('启用时间'),
            align: 'center',
            dataIndex: 'startDate',
          },
          {
            title: this.$t('价格'),
            align: 'center',
            dataIndex: 'price',
          },
          {
            title: this.$t('盛具类型'),
            align: 'center',
            dataIndex: 'containerType',
          },
          {
            title: this.$t('定位ID'),
            align: 'center',
            dataIndex: 'gpsId',
          },
          {
            title: this.$t('备注'),
            align: 'center',
            dataIndex: 'remark',
          },
        ],
        url: {
          listByMainId: '/base/baseContainer/queryBaseContainerTypeByMainId',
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
          id: record.containerType
        }).then((res) => {
          if (res.success) {
            this.dataSource = res.result.records
            console.log(this.dataSource,'我是盛具子表的数据')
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
