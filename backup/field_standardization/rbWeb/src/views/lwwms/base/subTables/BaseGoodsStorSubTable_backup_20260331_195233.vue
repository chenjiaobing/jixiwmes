<template>
  <e-table
    rowKey="id"
        headingCode="BaseGoodsStorSubTable"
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
    name: 'BaseGoodsStorSubTable',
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
        description: '物料仓储数据(子)内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: '物料名称',
            align: 'center',
            dataIndex: 'goodsName',
          },
          {
            title: '物料件号',
            align: 'center',
            dataIndex: 'goodsNo',
          },
          {
            title: '存储类型',
            align: 'center',
            dataIndex: 'goodsStorTypeNo_dictText'
          },
          {
            title: '仓位编码',
            align: 'center',
            dataIndex: 'goodsBinNo_dictText'
          },
          {
            title: '库存',
            align: 'center',
            dataIndex: 'goodsStock',
          },
          {
            title: '仓储附件',
            align: 'center',
            dataIndex: 'goodsFileId',
          },
          {
            title: '库存上限',
            align: 'center',
            dataIndex: 'maxStock',
          },
          {
            title: '库存下限',
            align: 'center',
            dataIndex: 'minStock',
          },
          {
            title: '控制数量',
            align: 'center',
            dataIndex: 'controlNum',
          },
          {
            title: '补充数量',
            align: 'center',
            dataIndex: 'repNum',
          },
        ],
        url: {
          listByMainId: '/base/baseGoods/queryBaseGoodsStorByMainId',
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
          id: record.goodsNo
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
