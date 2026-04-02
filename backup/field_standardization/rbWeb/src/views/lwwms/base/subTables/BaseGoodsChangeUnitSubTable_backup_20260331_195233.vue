<template>
  <e-table
        headingCode="BaseGoodsChangeUnitSubTable"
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
    name: 'BaseGoodsChangeUnitSubTable',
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
        description: '物料转换单位(子)内嵌列表',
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
            title: '原始单位',
            align: 'center',
            dataIndex: 'ysUnit',
          },
          {
            title: '转换系数',
            align: 'center',
            dataIndex: 'changeRatio',
          },
          {
            title: '转换单位',
            align: 'center',
            dataIndex: 'changeUnit_dictText'
          },
          {
            title: '长',
            align: 'center',
            dataIndex: 'longs',
          },
          {
            title: '宽',
            align: 'center',
            dataIndex: 'widths',
          },
          {
            title: '高',
            align: 'center',
            dataIndex: 'heighs',
          },
          {
            title: '净重',
            align: 'center',
            dataIndex: 'nw',
          },
          {
            title: '毛重',
            align: 'center',
            dataIndex: 'gw',
          },
          {
            title: '最大顶部负荷',
            align: 'center',
            dataIndex: 'maxLoad',
          },
          {
            title: '条码',
            align: 'center',
            dataIndex: 'barCode',
          },
        ],
        url: {
          listByMainId: '/base/baseGoods/queryBaseGoodsChangeUnitByMainId',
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
